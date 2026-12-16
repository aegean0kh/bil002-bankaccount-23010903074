package tr.edu.sakarya.bil002.dto;

/**
 * Hesap ozet bilgilerini tasiyan veri nesnesi.
 */
public record AccountSummary(
        String accountNumber,
        double currentBalance,
        double totalDeposited,
        double totalWithdrawn,
        int transactionCount) {
}
