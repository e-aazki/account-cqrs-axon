package net.youssfi.accountservice.query.dto;

import net.youssfi.accountservice.query.entities.Account;
import net.youssfi.accountservice.query.entities.AccountOperation;

import java.util.List;

public record AccountStatementResponseDTO(
        Account account,
        List<AccountOperation> operations
) {
}
