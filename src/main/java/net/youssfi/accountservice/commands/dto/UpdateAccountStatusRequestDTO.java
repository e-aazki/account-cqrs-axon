package net.youssfi.accountservice.commands.dto;

import net.youssfi.accountservice.enums.AccountStatus;

public record UpdateAccountStatusRequestDTO(
        String accountId,
        AccountStatus status
) {
}
