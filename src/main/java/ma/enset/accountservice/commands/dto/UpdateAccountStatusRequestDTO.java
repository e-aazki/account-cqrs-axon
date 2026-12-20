package ma.enset.accountservice.commands.dto;

import ma.enset.accountservice.enums.AccountStatus;

public record UpdateAccountStatusRequestDTO(
        String accountId,
        AccountStatus status
) {
}
