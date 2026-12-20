package net.youssfi.accountservice;

import net.youssfi.accountservice.commands.commands.AddAccountCommand;
import net.youssfi.accountservice.commands.commands.CreditAccountCommand;
import net.youssfi.accountservice.commands.commands.DebitAccountCommand;
import net.youssfi.accountservice.commands.commands.UpdateAccountStatusCommand;
import net.youssfi.accountservice.enums.AccountStatus;
import net.youssfi.accountservice.enums.OperationType;
import net.youssfi.accountservice.query.dto.AccountStatementResponseDTO;
import net.youssfi.accountservice.query.entities.Account;
import net.youssfi.accountservice.query.entities.AccountOperation;
import net.youssfi.accountservice.query.queries.GetAccountStatementQuery;
import net.youssfi.accountservice.query.queries.GetAllAccountsQuery;
import net.youssfi.accountservice.query.queries.WatchEventQuery;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.queryhandling.SubscriptionQueryResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("h2")
class AccountCqrsIntegrationTest {

    @Autowired
    private CommandGateway commandGateway;

    @Autowired
    private QueryGateway queryGateway;

    @Autowired
    private EventStore eventStore;

    @Test
    void fullCqrsEventSourcingAndSseWorkflow() throws Exception {
        String accountId = UUID.randomUUID().toString();

        // 1. Creation du compte (Command Side)
        String createdId = commandGateway.sendAndWait(new AddAccountCommand(accountId, 1000.0, "MAD"));
        assertThat(createdId).isEqualTo(accountId);

        // 2. Abonnement temps reel SSE (WatchEventQuery + QueryUpdateEmitter)
        SubscriptionQueryResult<AccountOperation, AccountOperation> subscription = queryGateway.subscriptionQuery(
                new WatchEventQuery(accountId),
                ResponseTypes.instanceOf(AccountOperation.class),
                ResponseTypes.instanceOf(AccountOperation.class)
        );

        try {
            // 3. Operations de credit et debit
            commandGateway.sendAndWait(new CreditAccountCommand(accountId, 500.0, "MAD"));
            commandGateway.sendAndWait(new DebitAccountCommand(accountId, 200.0, "MAD"));

            // Verification du streaming SSE en temps reel
            StepVerifier.create(subscription.updates().take(2))
                    .assertNext(op -> {
                        assertThat(op.getType()).isEqualTo(OperationType.CREDIT);
                        assertThat(op.getAmount()).isEqualTo(500.0);
                    })
                    .assertNext(op -> {
                        assertThat(op.getType()).isEqualTo(OperationType.DEBIT);
                        assertThat(op.getAmount()).isEqualTo(200.0);
                    })
                    .expectComplete()
                    .verify(Duration.ofSeconds(10));
        } finally {
            subscription.close();
        }

        // 4. Verification du releve (Query Side)
        AccountStatementResponseDTO statement = queryGateway.query(
                new GetAccountStatementQuery(accountId),
                ResponseTypes.instanceOf(AccountStatementResponseDTO.class)
        ).get();

        assertThat(statement.account().getId()).isEqualTo(accountId);
        assertThat(statement.account().getBalance()).isEqualTo(1300.0);
        assertThat(statement.account().getStatus()).isEqualTo(AccountStatus.ACTIVATED);
        assertThat(statement.operations()).hasSize(2);

        // 5. Verification de la liste des comptes
        List<Account> allAccounts = queryGateway.query(
                new GetAllAccountsQuery(),
                ResponseTypes.multipleInstancesOf(Account.class)
        ).get();
        assertThat(allAccounts).extracting(Account::getId).contains(accountId);

        // 6. Changement de statut -> SUSPENDED puis refus d'un nouveau debit
        commandGateway.sendAndWait(new UpdateAccountStatusCommand(accountId, AccountStatus.SUSPENDED));
        assertThatThrownBy(() -> commandGateway.sendAndWait(new DebitAccountCommand(accountId, 50.0, "MAD")))
                .hasMessageContaining("not activated");

        // 7. Verification de l'historique dans l'Event Store (5 evenements)
        long eventCount = eventStore.readEvents(accountId).asStream().count();
        assertThat(eventCount).isEqualTo(5);
    }
}
