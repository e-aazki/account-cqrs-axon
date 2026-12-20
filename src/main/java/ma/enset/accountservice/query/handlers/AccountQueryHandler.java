package ma.enset.accountservice.query.handlers;

import ma.enset.accountservice.query.dto.AccountStatementResponseDTO;
import ma.enset.accountservice.query.entities.Account;
import ma.enset.accountservice.query.entities.AccountOperation;
import ma.enset.accountservice.query.queries.GetAccountStatementQuery;
import ma.enset.accountservice.query.queries.GetAllAccountsQuery;
import ma.enset.accountservice.query.queries.WatchEventQuery;
import ma.enset.accountservice.query.repository.AccountOperationRepository;
import ma.enset.accountservice.query.repository.AccountRepository;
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
