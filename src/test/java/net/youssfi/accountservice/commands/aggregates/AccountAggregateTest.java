package net.youssfi.accountservice.commands.aggregates;

import net.youssfi.accountservice.commands.commands.AddAccountCommand;
import net.youssfi.accountservice.commands.commands.CreditAccountCommand;
import net.youssfi.accountservice.commands.commands.DebitAccountCommand;
import net.youssfi.accountservice.commands.commands.UpdateAccountStatusCommand;
import net.youssfi.accountservice.enums.AccountStatus;
import net.youssfi.accountservice.events.AccountActivatedEvent;
import net.youssfi.accountservice.events.AccountCreatedEvent;
import net.youssfi.accountservice.events.AccountCreditedEvent;
import net.youssfi.accountservice.events.AccountDebitedEvent;
import net.youssfi.accountservice.events.AccountStatusUpdatedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AccountAggregateTest {

    private FixtureConfiguration<AccountAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(AccountAggregate.class);
    }

    @Test
    void shouldCreateAndActivateAccountWhenInitialBalanceIsPositive() {
        fixture.givenNoPriorActivity()
                .when(new AddAccountCommand("acc-1", 1000.0, "MAD"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(
                        new AccountCreatedEvent("acc-1", 1000.0, "MAD", AccountStatus.CREATED),
                        new AccountActivatedEvent("acc-1", AccountStatus.ACTIVATED)
                );
    }

    @Test
    void shouldRejectAccountCreationWhenInitialBalanceIsNotPositive() {
        fixture.givenNoPriorActivity()
                .when(new AddAccountCommand("acc-1", -100.0, "MAD"))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void shouldCreditActivatedAccount() {
        fixture.given(
                        new AccountCreatedEvent("acc-1", 1000.0, "MAD", AccountStatus.CREATED),
                        new AccountActivatedEvent("acc-1", AccountStatus.ACTIVATED)
                )
                .when(new CreditAccountCommand("acc-1", 500.0, "MAD"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new AccountCreditedEvent("acc-1", 500.0, "MAD"));
    }

    @Test
    void shouldDebitWhenBalanceIsSufficient() {
        fixture.given(
                        new AccountCreatedEvent("acc-1", 1000.0, "MAD", AccountStatus.CREATED),
                        new AccountActivatedEvent("acc-1", AccountStatus.ACTIVATED)
                )
                .when(new DebitAccountCommand("acc-1", 400.0, "MAD"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new AccountDebitedEvent("acc-1", 400.0, "MAD"));
    }

    @Test
    void shouldRejectDebitWhenBalanceIsInsufficient() {
        fixture.given(
                        new AccountCreatedEvent("acc-1", 300.0, "MAD", AccountStatus.CREATED),
                        new AccountActivatedEvent("acc-1", AccountStatus.ACTIVATED)
                )
                .when(new DebitAccountCommand("acc-1", 400.0, "MAD"))
                .expectException(IllegalStateException.class);
    }

    @Test
    void shouldRejectCreditOrDebitWhenAccountIsSuspended() {
        fixture.given(
                        new AccountCreatedEvent("acc-1", 1000.0, "MAD", AccountStatus.CREATED),
                        new AccountActivatedEvent("acc-1", AccountStatus.ACTIVATED),
                        new AccountStatusUpdatedEvent("acc-1", AccountStatus.SUSPENDED)
                )
                .when(new CreditAccountCommand("acc-1", 100.0, "MAD"))
                .expectException(IllegalStateException.class);
    }

    @Test
    void shouldUpdateAccountStatus() {
        fixture.given(
                        new AccountCreatedEvent("acc-1", 1000.0, "MAD", AccountStatus.CREATED),
                        new AccountActivatedEvent("acc-1", AccountStatus.ACTIVATED)
                )
                .when(new UpdateAccountStatusCommand("acc-1", AccountStatus.BLOCKED))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new AccountStatusUpdatedEvent("acc-1", AccountStatus.BLOCKED));
    }

    @Test
    void shouldRejectUpdatingToSameStatus() {
        fixture.given(
                        new AccountCreatedEvent("acc-1", 1000.0, "MAD", AccountStatus.CREATED),
                        new AccountActivatedEvent("acc-1", AccountStatus.ACTIVATED)
                )
                .when(new UpdateAccountStatusCommand("acc-1", AccountStatus.ACTIVATED))
                .expectException(IllegalStateException.class);
    }
}
