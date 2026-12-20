package ma.enset.accountservice.commands.dto;

public record CreditAccountRequestDTO(
        String accountId,
        double amount,
        String currency
) {
}
