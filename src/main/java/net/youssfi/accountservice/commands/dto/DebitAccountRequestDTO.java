package net.youssfi.accountservice.commands.dto;

public record DebitAccountRequestDTO(
        String accountId,
        double amount,
        String currency
) {
}
