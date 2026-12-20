package net.youssfi.accountservice.commands.dto;

public record CreditAccountRequestDTO(
        String accountId,
        double amount,
        String currency
) {
}
