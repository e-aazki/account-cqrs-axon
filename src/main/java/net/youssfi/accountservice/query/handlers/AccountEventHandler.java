package net.youssfi.accountservice.query.handlers;

import lombok.extern.slf4j.Slf4j;
import net.youssfi.accountservice.enums.OperationType;
import net.youssfi.accountservice.events.AccountActivatedEvent;
import net.youssfi.accountservice.events.AccountCreatedEvent;
import net.youssfi.accountservice.events.AccountCreditedEvent;
import net.youssfi.accountservice.events.AccountDebitedEvent;
import net.youssfi.accountservice.events.AccountStatusUpdatedEvent;
import net.youssfi.accountservice.query.entities.Account;
import net.youssfi.accountservice.query.entities.AccountOperation;
import net.youssfi.accountservice.query.queries.WatchEventQuery;
import net.youssfi.accountservice.query.repository.AccountOperationRepository;
import net.youssfi.accountservice.query.repository.AccountRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@Transactional
public class AccountEventHandler {

    private final AccountRepository accountRepository;
    private final AccountOperationRepository operationRepository;
    private final QueryUpdateEmitter queryUpdateEmitter;

    public AccountEventHandler(
            AccountRepository accountRepository,
            AccountOperationRepository operationRepository,
            QueryUpdateEmitter queryUpdateEmitter
    ) {
        this.accountRepository = accountRepository;
        this.operationRepository = operationRepository;
        this.queryUpdateEmitter = queryUpdateEmitter;
    }

    @EventHandler
    public void on(AccountCreatedEvent event, EventMessage<?> eventMessage) {
        log.info("Query Side -> AccountCreatedEvent received for account {}", event.getAccountId());
        Account account = Account.builder()
                .id(event.getAccountId())
                .balance(event.getInitialBalance())
                .currency(event.getCurrency())
                .status(event.getStatus())
                .createdAt(eventMessage.getTimestamp())
                .build();
        accountRepository.save(account);
    }

    @EventHandler
    public void on(AccountActivatedEvent event) {
        log.info("Query Side -> AccountActivatedEvent received for account {}", event.getAccountId());
        Account account = accountRepository.findById(event.getAccountId())
                .orElseThrow(() -> new IllegalStateException("Account not found: " + event.getAccountId()));
        account.setStatus(event.getStatus());
        accountRepository.save(account);
    }

    @EventHandler
    public void on(AccountStatusUpdatedEvent event) {
        log.info("Query Side -> AccountStatusUpdatedEvent received for account {}", event.getAccountId());
        Account account = accountRepository.findById(event.getAccountId())
                .orElseThrow(() -> new IllegalStateException("Account not found: " + event.getAccountId()));
        account.setStatus(event.getStatus());
        accountRepository.save(account);
    }

    @EventHandler
    public void on(AccountCreditedEvent event, EventMessage<?> eventMessage) {
        log.info("Query Side -> AccountCreditedEvent received for account {}", event.getAccountId());
        Account account = accountRepository.findById(event.getAccountId())
                .orElseThrow(() -> new IllegalStateException("Account not found: " + event.getAccountId()));
        account.setBalance(account.getBalance() + event.getAmount());
        Account savedAccount = accountRepository.save(account);

        AccountOperation operation = AccountOperation.builder()
                .date(eventMessage.getTimestamp())
                .amount(event.getAmount())
                .currency(event.getCurrency())
                .type(OperationType.CREDIT)
                .account(savedAccount)
                .build();
        AccountOperation savedOperation = operationRepository.save(operation);

        queryUpdateEmitter.emit(
                WatchEventQuery.class,
                query -> query.getAccountId().equals(event.getAccountId()),
                savedOperation
        );
    }

    @EventHandler
    public void on(AccountDebitedEvent event, EventMessage<?> eventMessage) {
        log.info("Query Side -> AccountDebitedEvent received for account {}", event.getAccountId());
        Account account = accountRepository.findById(event.getAccountId())
                .orElseThrow(() -> new IllegalStateException("Account not found: " + event.getAccountId()));
        account.setBalance(account.getBalance() - event.getAmount());
        Account savedAccount = accountRepository.save(account);

        AccountOperation operation = AccountOperation.builder()
                .date(eventMessage.getTimestamp())
                .amount(event.getAmount())
                .currency(event.getCurrency())
                .type(OperationType.DEBIT)
                .account(savedAccount)
                .build();
        AccountOperation savedOperation = operationRepository.save(operation);

        queryUpdateEmitter.emit(
                WatchEventQuery.class,
                query -> query.getAccountId().equals(event.getAccountId()),
                savedOperation
        );
    }
}
