package net.youssfi.accountservice.commands.dto;

public record AddNewAccountRequestDTO(
        double initialBalance,
        String currency
) {
}
