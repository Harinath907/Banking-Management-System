
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class BankAccount {

    private final String accountId;
    private final String holderName;
    private final String passwordHash;
    private double balance;

    public BankAccount(String accountId, String holderName,
                       String passwordHash, double balance) {
        this.accountId = accountId;
        this.holderName = holderName;
        this.passwordHash = passwordHash;
        this.balance = balance;
    }

    public String getAccountId() {
        return accountId;
    }

    public String getHolderName() {
        return holderName;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public boolean passwordMatches(String password) {
        return passwordHash.equals(hashPassword(password));
    }

    public String toFileLine() {
        return accountId + "|" + holderName + "|"
                + passwordHash + "|" + balance;
    }

    public static BankAccount fromFileLine(String line) {
        String[] parts = line.split("\\|", -1);

        if (parts.length != 4) {
            return null;
        }

        try {
            double balance = Double.parseDouble(parts[3]);

            if (!Double.isFinite(balance) || balance < 0) {
                return null;
            }

            return new BankAccount(
                    parts[0], parts[1], parts[2], balance
            );
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    password.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
