package ma.enset.accountservice.query.dto;

import ma.enset.accountservice.query.entities.Account;
import ma.enset.accountservice.query.entities.AccountOperation;

import java.util.List;

public record AccountStatementResponseDTO(
        Account account,
        List<AccountOperation> operations
) {
}
