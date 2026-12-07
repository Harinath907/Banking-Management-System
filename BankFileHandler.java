
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;

public class BankFileHandler {
    private final Path dataFolder = Paths.get("data");
    private final Path accountFile = dataFolder.resolve("accounts.txt");
    private final Path transactionFile = dataFolder.resolve("transactions.txt");

    public BankFileHandler() throws IOException {
        Files.createDirectories(dataFolder);

        if (Files.notExists(accountFile)) {
            Files.createFile(accountFile);
        }

        if (Files.notExists(transactionFile)) {
            Files.createFile(transactionFile);
        }
    }

    public ArrayList<BankAccount> loadAccounts()
            throws IOException {
        ArrayList<BankAccount> accounts = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(
                accountFile, StandardCharsets.UTF_8)) {
            String line;

            while ((line = reader.readLine()) != null) {
                BankAccount account = BankAccount.fromFileLine(line);

                if (account != null) {
                    accounts.add(account);
                }
            }
        }

        return accounts;
    }

    public void saveAccounts(ArrayList<BankAccount> accounts)
            throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(
                accountFile,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE)) {

            for (BankAccount account : accounts) {
                writer.write(account.toFileLine());
                writer.newLine();
            }
        }
    }

    public ArrayList<BankTransaction> loadTransactions()
            throws IOException {
        ArrayList<BankTransaction> transactions = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(
                transactionFile, StandardCharsets.UTF_8)) {
            String line;

            while ((line = reader.readLine()) != null) {
                BankTransaction transaction = BankTransaction.fromFileLine(line);

                if (transaction != null) {
                    transactions.add(transaction);
                }
            }
        }

        return transactions;
    }

    public void saveTransactions(
            ArrayList<BankTransaction> transactions)
            throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(
                transactionFile,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE)) {

            for (BankTransaction transaction : transactions) {
                writer.write(transaction.toFileLine());
                writer.newLine();
            }
        }
    }
}
