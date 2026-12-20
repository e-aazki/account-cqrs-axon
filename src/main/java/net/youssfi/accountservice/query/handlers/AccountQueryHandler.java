package net.youssfi.accountservice.query.handlers;

import net.youssfi.accountservice.query.dto.AccountStatementResponseDTO;
import net.youssfi.accountservice.query.entities.Account;
import net.youssfi.accountservice.query.entities.AccountOperation;
import net.youssfi.accountservice.query.queries.GetAccountStatementQuery;
import net.youssfi.accountservice.query.queries.GetAllAccountsQuery;
import net.youssfi.accountservice.query.queries.WatchEventQuery;
import net.youssfi.accountservice.query.repository.AccountOperationRepository;
import net.youssfi.accountservice.query.repository.AccountRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountQueryHandler {

    private final AccountRepository accountRepository;
    private final AccountOperationRepository operationRepository;

    public AccountQueryHandler(AccountRepository accountRepository, AccountOperationRepository operationRepository) {
        this.accountRepository = accountRepository;
        this.operationRepository = operationRepository;
    }

    @QueryHandler
    public List<Account> on(GetAllAccountsQuery query) {
        return accountRepository.findAll();
    }

    @QueryHandler
    public AccountStatementResponseDTO on(GetAccountStatementQuery query) {
        Account account = accountRepository.findById(query.getAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + query.getAccountId()));
        List<AccountOperation> operations = operationRepository.findByAccountId(query.getAccountId());
        return new AccountStatementResponseDTO(account, operations);
    }

    @QueryHandler
    public AccountOperation on(WatchEventQuery query) {
        return AccountOperation.builder().build();
    }
}
