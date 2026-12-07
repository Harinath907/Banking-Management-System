
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BankTransaction {
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String dateTime;
    private final String accountId;
    private final String type;
    private final double amount;
    private final String details;

    public BankTransaction(String accountId, String type,
                           double amount, String details) {
        this(LocalDateTime.now().format(FORMAT),
                accountId, type, amount, details);
    }

    public BankTransaction(String dateTime, String accountId,
                           String type, double amount,
                           String details) {
        this.dateTime = dateTime;
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.details = details;
    }

    public String getDateTime() {
        return dateTime;
    }

    public String getAccountId() {
        return accountId;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getDetails() {
        return details;
    }

    public String toFileLine() {
        return safe(dateTime) + "|"
                + safe(accountId) + "|"
                + safe(type) + "|"
                + amount + "|"
                + safe(details);
    }

    public static BankTransaction fromFileLine(String line) {
        String[] parts = line.split("\\|", -1);

        if (parts.length != 5) {
            return null;
        }

        try {
            double amount = Double.parseDouble(parts[3]);

            if (!Double.isFinite(amount) || amount <= 0) {
                return null;
            }

            return new BankTransaction(
                    parts[0], parts[1], parts[2],
                    amount, parts[4]
            );
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String safe(String value) {
        return value.replace("|", "/")
                .replace("\n", " ")
                .replace("\r", " ");
    }
}
