package ma.enset.accountservice.commands.dto;

public record AddNewAccountRequestDTO(
        double initialBalance,
        String currency
) {
}
