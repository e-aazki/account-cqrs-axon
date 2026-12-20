package net.youssfi.accountservice.commands.aggregates;

import lombok.extern.slf4j.Slf4j;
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
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@Slf4j
public class AccountAggregate {

    @AggregateIdentifier
    private String accountId;
    private double balance;
    private String currency;
    private AccountStatus status;

    // Constructeur sans arguments requis par Axon Framework
    public AccountAggregate() {
    }

    @CommandHandler
    public AccountAggregate(AddAccountCommand command) {
        log.info("AddAccountCommand received for account {}", command.getId());
        if (command.getInitialBalance() <= 0) {
            throw new IllegalArgumentException("Initial balance must be positive");
        }
        AggregateLifecycle.apply(new AccountCreatedEvent(
                command.getId(),
                command.getInitialBalance(),
                command.getCurrency(),
                AccountStatus.CREATED
        ));
        AggregateLifecycle.apply(new AccountActivatedEvent(
                command.getId(),
                AccountStatus.ACTIVATED
        ));
    }

    @EventSourcingHandler
    public void on(AccountCreatedEvent event) {
        log.info("AccountCreatedEvent occurred for account {}", event.getAccountId());
        this.accountId = event.getAccountId();
        this.balance = event.getInitialBalance();
        this.currency = event.getCurrency();
        this.status = event.getStatus();
    }

    @EventSourcingHandler
    public void on(AccountActivatedEvent event) {
        log.info("AccountActivatedEvent occurred for account {}", event.getAccountId());
        this.accountId = event.getAccountId();
        this.status = event.getStatus();
    }

    @CommandHandler
    public void handle(CreditAccountCommand command) {
        log.info("CreditAccountCommand received for account {}", command.getId());
        if (this.status != AccountStatus.ACTIVATED) {
            throw new IllegalStateException("The account " + command.getId() + " is not activated");
        }
        if (command.getAmount() <= 0) {
            throw new IllegalArgumentException("Credit amount must be positive");
        }
        AggregateLifecycle.apply(new AccountCreditedEvent(
                command.getId(),
                command.getAmount(),
                command.getCurrency()
        ));
    }

    @EventSourcingHandler
    public void on(AccountCreditedEvent event) {
        log.info("AccountCreditedEvent occurred for account {}", event.getAccountId());
        this.accountId = event.getAccountId();
        this.balance = this.balance + event.getAmount();
    }

    @CommandHandler
    public void handle(DebitAccountCommand command) {
        log.info("DebitAccountCommand received for account {}", command.getId());
        if (this.status != AccountStatus.ACTIVATED) {
            throw new IllegalStateException("The account " + command.getId() + " is not activated");
        }
        if (command.getAmount() <= 0) {
            throw new IllegalArgumentException("Debit amount must be positive");
        }
        if (this.balance < command.getAmount()) {
            throw new IllegalStateException("Insufficient balance => " + this.balance);
        }
        AggregateLifecycle.apply(new AccountDebitedEvent(
                command.getId(),
                command.getAmount(),
                command.getCurrency()
        ));
    }

    @EventSourcingHandler
    public void on(AccountDebitedEvent event) {
        log.info("AccountDebitedEvent occurred for account {}", event.getAccountId());
        this.accountId = event.getAccountId();
        this.balance = this.balance - event.getAmount();
    }

    @CommandHandler
    public void handle(UpdateAccountStatusCommand command) {
        log.info("UpdateAccountStatusCommand received for account {}", command.getId());
        if (command.getStatus() == null) {
            throw new IllegalArgumentException("Account status must not be null");
        }
        if (command.getStatus() == this.status) {
            throw new IllegalStateException("The account " + command.getId() + " is already " + command.getStatus());
        }
        AggregateLifecycle.apply(new AccountStatusUpdatedEvent(
                command.getId(),
                command.getStatus()
        ));
    }

    @EventSourcingHandler
    public void on(AccountStatusUpdatedEvent event) {
        log.info("AccountStatusUpdatedEvent occurred for account {}", event.getAccountId());
        this.accountId = event.getAccountId();
        this.status = event.getStatus();
    }
}
