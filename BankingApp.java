
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

public class BankingApp extends Application {
    private BankFileHandler fileHandler;
    private final ArrayList<BankAccount> accounts =
            new ArrayList<>();
    private final ArrayList<BankTransaction> transactions =
            new ArrayList<>();

    private BankAccount loggedInAccount;
    private Stage stage;
    private boolean balanceVisible = true;

    private Label balanceValue;
    private BorderPane dashboardRoot;

    private static final String NAVY = "#10243A";
    private static final String BLUE = "#2364AA";
    private static final String LIGHT = "#F3F6FA";
    private static final String TEXT = "#1D2B3A";
    private static final String MUTED = "#718096";

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;

        try {
            fileHandler = new BankFileHandler();
            accounts.addAll(fileHandler.loadAccounts());
            transactions.addAll(fileHandler.loadTransactions());
        } catch (IOException e) {
            showError("Could not load data files:\n" + e.getMessage());
            return;
        }

        stage.setTitle("Northstar Bank | Banking Management System");
        stage.setMinWidth(900);
        stage.setMinHeight(620);
        showLoginScreen();
        stage.show();
    }

    // ---------------- LOGIN SCREEN ----------------

    private void showLoginScreen() {
        Label logo = new Label("N");
        logo.setAlignment(Pos.CENTER);
        logo.setMinSize(60, 60);
        logo.setStyle(
                "-fx-background-color: #2E7BCF;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 18;");

        Label brand = new Label("NORTHSTAR");
        brand.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 22px;" +
                "-fx-font-weight: bold;");

        Label tagline = new Label("Banking made simple.");
        tagline.setStyle(
                "-fx-text-fill: #D5E3F2;" +
                "-fx-font-size: 15px;");

        VBox brandPanel = new VBox(18, logo, brand, tagline);
        brandPanel.setAlignment(Pos.CENTER_LEFT);
        brandPanel.setPadding(new Insets(50));
        brandPanel.setMinWidth(330);
        brandPanel.setStyle(        "-fx-background-color: linear-gradient(" +
                "to bottom right, #10243A, #174A78);");

        Label heading = new Label("Welcome back");heading.setStyle(
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT + ";");

        Label subtitle = mutedLabel(
                "Sign in to access your account");

        TextField idField = styledField("Account ID");

        PasswordField passwordField = new PasswordField();
        styleField(passwordField);
        passwordField.setPromptText("Password");

        Button loginButton = primaryButton("Sign in");
        loginButton.setMaxWidth(Double.MAX_VALUE); 
        Hyperlink createLink = new Hyperlink("Create a new account");
        createLink.setStyle("-fx-text-fill: " + BLUE + ";");

        Label footer = new Label("Educational demo only — not a real bank.");
        footer.setStyle(
                "-fx-text-fill: #8A97A6; -fx-font-size: 11px;");

        loginButton.setOnAction(e -> {
            BankAccount account = findAccount(idField.getText().trim());

            if (account == null ||
                    !account.passwordMatches(passwordField.getText())) {
                showError("Incorrect account ID or password.");
                return;
            }

            loggedInAccount = account;
            balanceVisible = true;
            showDashboard();
        });

        passwordField.setOnAction(e -> loginButton.fire());
        createLink.setOnAction(e -> showCreateAccountScreen());

        VBox form = new VBox(
                14,
                heading,
                subtitle,
                spacer(12),
                fieldLabel("ACCOUNT ID"),
                idField,
                fieldLabel("PASSWORD"),
                passwordField,
                loginButton,
                createLink,
                spacer(10),
                footer
        );

        form.setAlignment(Pos.CENTER_LEFT);
        form.setPadding(new Insets(48));
        form.setMaxWidth(520);

        VBox rightPanel = new VBox(form);
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setStyle("-fx-background-color: white;");

        HBox root = new HBox(brandPanel, rightPanel);
        HBox.setHgrow(rightPanel, Priority.ALWAYS);

        stage.setScene(new Scene(root, 960, 650));
    }

    // ---------------- CREATE ACCOUNT ----------------

    private void showCreateAccountScreen() {
        Label heading = new Label("Create your account");
        heading.setStyle(
                "-fx-font-size: 27px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT + ";");

        Label subtitle = mutedLabel(
                "Enter your details to get started.");

        TextField nameField = styledField("Full name");
        TextField idField = styledField("Choose an account ID");

        PasswordField passwordField = new PasswordField();
        styleField(passwordField);
        passwordField.setPromptText("Password (at least 6 characters)");

        PasswordField confirmField = new PasswordField();
        styleField(confirmField);
        confirmField.setPromptText("Confirm password");

        TextField depositField = styledField("Initial deposit (₹)");

        Button createButton = primaryButton("Create account");
        Button backButton = secondaryButton("Back to sign in");
        createButton.setMaxWidth(Double.MAX_VALUE);
        backButton.setMaxWidth(Double.MAX_VALUE);

        createButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            String id = idField.getText().trim();
            String password = passwordField.getText();
            String initialText = depositField.getText().trim();

            if (name.isEmpty() || id.isEmpty() ||
                    password.isEmpty() || initialText.isEmpty()) {
                showError("Please fill in every field.");
                return;    }

            if (containsSeparator(name) || containsSeparator(id)
                    || id.contains(" ")) {
                showError("Name or account ID contains unsupported characters.");
                return;
            }
    if (findAccount(id) != null) {
                showError("That account ID is already in use.");
                return;
            }

            if (password.length() < 6) {
                showError("Use a password with at least 6 characters.");
                return;
            }

            if (!password.equals(confirmField.getText())) {
                showError("The passwords do not match.");
                return;
            }

            double initialDeposit;

            try {
                initialDeposit = Double.parseDouble(initialText);

                if (!Double.isFinite(initialDeposit)
                        || initialDeposit < 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                showError("Enter a valid, non-negative initial deposit.");
                return;
            }
            BankAccount account = new BankAccount(
                    id,
                    name,
                    BankAccount.hashPassword(password),
                    initialDeposit
            );

            accounts.add(account);
            if (!saveAccounts()) {
                accounts.remove(account);
                return;
            }

            if (initialDeposit > 0) {
                transactions.add(new BankTransaction(
                        id, "DEPOSIT", initialDeposit, "Opening deposit"));
                if (!saveTransactions()) {
                    transactions.remove(transactions.size() - 1);
                }
            }

            showInfo("Account created",
                    "Your account has been created.\nAccount ID: " + id);

            showLoginScreen();
        });

        backButton.setOnAction(e -> showLoginScreen());
VBox card = new VBox(
                12,
                heading, subtitle, spacer(5),
                fieldLabel("FULL NAME"), nameField,
                fieldLabel("ACCOUNT ID"), idField,
                fieldLabel("PASSWORD"), passwordField,
                fieldLabel("CONFIRM PASSWORD"), confirmField,
                fieldLabel("INITIAL DEPOSIT"), depositField,
                createButton, backButton
        );

        card.setPadding(new Insets(32));
        card.setMaxWidth(520);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 18;" +
                "-fx-effect: dropshadow(gaussian, rgba(20,40,60,0.12), 24, 0.1, 0, 5);");

        VBox root = new VBox(card);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: " + LIGHT + ";");

        stage.setScene(new Scene(root, 800, 760));
    }

    // ---------------- DASHBOARD ----------------

    private void showDashboard() {
        dashboardRoot = new BorderPane();
        dashboardRoot.setStyle("-fx-background-color: " + LIGHT + ";");

        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(28, 16, 24, 16));
        sidebar.setPrefWidth(210);
        sidebar.setStyle("-fx-background-color: " + NAVY + ";");

        Label logo = new Label("NORTHSTAR");
        logo.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 17px;" +
                "-fx-font-weight: bold;");

        Label small = new Label("PERSONAL BANKING");
        small.setStyle("-fx-text-fill: #A7BED4; -fx-font-size: 10px;");

        VBox logoBox = new VBox(5, logo, small);
        logoBox.setPadding(new Insets(0, 0, 30, 8));

        Button overviewButton = navButton("▦   Overview");
        Button transactionsButton = navButton("↻   Transactions");
        Button profileButton = navButton("◉   My account");
        Button logoutButton = navButton("⇥   Sign out");

        Region grow = new Region();
        VBox.setVgrow(grow, Priority.ALWAYS);

        overviewButton.setOnAction(e -> renderOverview());
        transactionsButton.setOnAction(e -> renderTransactions());
        profileButton.setOnAction(e -> renderProfile());
        logoutButton.setOnAction(e -> {
            loggedInAccount = null;
            showLoginScreen();
        });

        sidebar.getChildren().addAll(
                logoBox, overviewButton, transactionsButton,
                profileButton, grow, logoutButton
        );

        dashboardRoot.setLeft(sidebar);

        HBox topbar = new HBox();
        topbar.setAlignment(Pos.CENTER_LEFT);
        topbar.setPadding(new Insets(18, 30, 18, 30));
        topbar.setSpacing(14);
        topbar.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #E5EAF0;" +
                "-fx-border-width: 0 0 1 0;");

        Label pageTitle = new Label("Personal banking");
        pageTitle.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT + ";");

        Region push = new Region();
        HBox.setHgrow(push, Priority.ALWAYS);

        VBox userInfo = new VBox(
                2, new Label(loggedInAccount.getHolderName()),
                mutedLabel("Account " + loggedInAccount.getAccountId())
        ); 
        userInfo.getChildren().get(0).setStyle(
                "-fx-font-weight: bold; -fx-text-fill: " + TEXT + ";");

        Label avatar = new Label(initials(loggedInAccount.getHolderName()));
        avatar.setAlignment(Pos.CENTER);
        avatar.setMinSize(38, 38);
        avatar.setStyle(
                "-fx-background-color: #E0ECFA;" +
                "-fx-text-fill: " + BLUE + ";" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 50;");
        topbar.getChildren().addAll(pageTitle, push, userInfo, avatar);
        dashboardRoot.setTop(topbar);
        renderOverview();
        stage.setScene(new Scene(dashboardRoot, 1100, 720));
    }

    private void renderOverview() {
        VBox content = contentBase();

        Label greeting = new Label(
                "Good to see you, " +
                loggedInAccount.getHolderName().split("\\s+")[0]);

        greeting.setStyle(
                "-fx-font-size: 25px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT + ";");

        Label subtitle = mutedLabel(
                "Here's what's happening with your money today.");

        VBox heading = new VBox(5, greeting, subtitle);

        HBox balanceCard = new HBox();
        balanceCard.setAlignment(Pos.CENTER_LEFT);
        balanceCard.setPadding(new Insets(26));
        balanceCard.setSpacing(18);
        balanceCard.setStyle(
                "-fx-background-color: linear-gradient(to right, #1D5C98, #2677B9);" +
                "-fx-background-radius: 18;");

        VBox balanceText = new VBox(9);

        Label caption = new Label("TOTAL AVAILABLE BALANCE");
        caption.setStyle(
                "-fx-text-fill: #D6E9FA;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;");

        balanceValue = new Label();
        balanceValue.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 32px;" +
                "-fx-font-weight: bold;");

        Label accountLine = new Label(
                "Account ID  •  " + loggedInAccount.getAccountId());
        accountLine.setStyle("-fx-text-fill: #E3F0FB; -fx-font-size: 12px;");

        balanceText.getChildren().addAll(caption, balanceValue, accountLine);

        Region push = new Region();
        HBox.setHgrow(push, Priority.ALWAYS);

        Button eyeButton = new Button("Show / hide");
        eyeButton.setStyle(
                "-fx-background-color: #3C83BB;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 10 14;");

        eyeButton.setOnAction(e -> {
            balanceVisible = !balanceVisible;
            updateBalanceDisplay();
        });

        balanceCard.getChildren().addAll(balanceText, push, eyeButton);
        updateBalanceDisplay();

        HBox actions = new HBox(12,
                actionCard("＋", "Deposit",
                        "Add money to your account", "#2364AA",
                        () -> askAmount("Deposit money", this::deposit)),
                actionCard("−", "Withdraw",
                        "Take money out", "#13866B",
                        () -> askAmount("Withdraw money", this::withdraw)),
                actionCard("⇄", "Transfer",
                        "Send money to an account", "#7656B5",
                        this::askTransfer)
        );

        actions.setAlignment(Pos.CENTER);
        for (javafx.scene.Node node : actions.getChildren()) {
            HBox.setHgrow(node, Priority.ALWAYS);
        }

        HBox recentHeader = new HBox();
        recentHeader.setAlignment(Pos.CENTER_LEFT);

        Label recentTitle = new Label("Recent transactions");
        recentTitle.setStyle(
                "-fx-font-size: 17px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT + ";");

        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);

        Button viewAll = secondaryButton("View all");
        viewAll.setOnAction(e -> renderTransactions());

        recentHeader.getChildren().addAll(recentTitle, gap, viewAll);

        TableView<BankTransaction> recentTable =
                makeTransactionTable();

        recentTable.setPrefHeight(220);
        recentTable.setItems(FXCollections.observableArrayList(
                transactionsForLoggedInAccount(5)));

        content.getChildren().addAll(
                heading, balanceCard, actions, recentHeader, recentTable);

        dashboardRoot.setCenter(content);
    }

    private VBox actionCard(String symbol, String title,
                            String description, String color,
                            Runnable action) {
        Label icon = new Label(symbol);
        icon.setAlignment(Pos.CENTER);
        icon.setMinSize(40, 40);
        icon.setStyle(
                "-fx-background-color: " + color + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 23px;" +
                "-fx-background-radius: 12;");

        Label name = new Label(title);
        name.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT + ";");

        Label desc = new Label(description);
        desc.setWrapText(true);
        desc.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 11px;");

        VBox card = new VBox(10, icon, name, desc);
        card.setPadding(new Insets(18));
        card.setMinHeight(145);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: #E7ECF2;" +
                "-fx-border-radius: 14;");

        card.setOnMouseClicked(e -> action.run());
        card.setCursor(javafx.scene.Cursor.HAND);

        return card;
    }

    // ---------------- TRANSACTION HISTORY ----------------

    private void renderTransactions() {
        VBox content = contentBase();

        Label title = new Label("Transaction history");
        title.setStyle(
                "-fx-font-size: 25px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT + ";");

        Label subtitle = mutedLabel(
                "Review deposits, withdrawals, and transfers.");

        TextField search = styledField("Search by type or details");
        TableView<BankTransaction> table = makeTransactionTable();

        Runnable refresh = () -> {
            String query = search.getText() == null
                    ? ""
                    : search.getText().trim().toLowerCase(Locale.ROOT);

            ArrayList<BankTransaction> filtered = new ArrayList<>();

            for (int i = transactions.size() - 1; i >= 0; i--) {
                BankTransaction t = transactions.get(i);

                boolean belongsToUser = t.getAccountId()
                        .equalsIgnoreCase(loggedInAccount.getAccountId());

                boolean matches = t.getType().toLowerCase(Locale.ROOT)
                        .contains(query)
                        || t.getDetails().toLowerCase(Locale.ROOT)
                        .contains(query);

                if (belongsToUser && (query.isEmpty() || matches)) {
                    filtered.add(t);
                }
            }

            table.setItems(FXCollections.observableArrayList(filtered));
        };

        search.textProperty().addListener(
                (obs, oldValue, newValue) -> refresh.run());

        refresh.run();

        content.getChildren().addAll(title, subtitle, search, table);
        VBox.setVgrow(table, Priority.ALWAYS);

        dashboardRoot.setCenter(content);
    }

    private ArrayList<BankTransaction> transactionsForLoggedInAccount(
            int limit) {
        ArrayList<BankTransaction> result = new ArrayList<>();

        for (int i = transactions.size() - 1;
             i >= 0 && result.size() < limit; i--) {

            BankTransaction transaction = transactions.get(i);

            if (transaction.getAccountId().equalsIgnoreCase(
                    loggedInAccount.getAccountId())) {
                result.add(transaction);
            }
        }

        return result;
    }

    private TableView<BankTransaction> makeTransactionTable() {
        TableView<BankTransaction> table = new TableView<>();
        table.setPlaceholder(new Label("No transactions yet"));
        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<BankTransaction, String> date =
                new TableColumn<>("Date & time");
        date.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getDateTime()));

        TableColumn<BankTransaction, String> type =
                new TableColumn<>("Type");
        type.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getType()));

        TableColumn<BankTransaction, String> details =
                new TableColumn<>("Details");
        details.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getDetails()));

        TableColumn<BankTransaction, String> amount =
                new TableColumn<>("Amount");
        amount.setCellValueFactory(c ->
                new SimpleStringProperty(money(c.getValue().getAmount())));

        table.getColumns().addAll(date, type, details, amount);
        table.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #E7ECF2;" +
                "-fx-border-radius: 10;");

        return table;
    }

    // ---------------- ACCOUNT PROFILE ----------------

    private void renderProfile() {
        VBox content = contentBase();

        Label title = new Label("My account");
        title.setStyle(
                "-fx-font-size: 25px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT + ";");

        VBox details = new VBox(
                18,
                profileRow("Account holder",
                        loggedInAccount.getHolderName()),
                profileRow("Account ID",
                        loggedInAccount.getAccountId()),
                profileRow("Account type", "Personal demo account"),
                profileRow("Current balance",
                        money(loggedInAccount.getBalance())),
                profileRow("Storage", "Local text files")
        );

        details.setPadding(new Insets(24));
        details.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: #E7ECF2;" +
                "-fx-border-radius: 14;");

        Label note = mutedLabel(
                "This is an educational project, not a real bank.");

        content.getChildren().addAll(title, details, note);
        dashboardRoot.setCenter(content);
    }

    private HBox profileRow(String key, String value) {
        Label left = new Label(key);
        left.setStyle("-fx-text-fill: " + MUTED + ";");

        Label right = new Label(value);
        right.setStyle(
                "-fx-text-fill: " + TEXT + ";" +
                "-fx-font-weight: bold;");

        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);

        HBox row = new HBox(left, gap, right);
        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

    // ---------------- DEPOSIT ----------------

    private void deposit(double amount) {
        if (!validAmount(amount)) {
            showError("Enter an amount greater than zero.");
            return;
        }

        double oldBalance = loggedInAccount.getBalance();

        if (oldBalance > Double.MAX_VALUE - amount) {
            showError("That amount is too large.");
            return;
        }

        loggedInAccount.setBalance(oldBalance + amount);

        if (saveAccounts()) {
            recordTransaction("DEPOSIT", amount, "Cash deposit");
            showInfo("Deposit complete",
                    money(amount) + " added to your account.");
            showDashboard();
        } else {
            loggedInAccount.setBalance(oldBalance);
        }
    }

    // ---------------- WITHDRAW ----------------

    private void withdraw(double amount) {
        if (!validAmount(amount)) {
            showError("Enter an amount greater than zero.");
            return;
        }

        double oldBalance = loggedInAccount.getBalance();

        if (amount > oldBalance) {
            showError("Insufficient balance.");
            return;
        }

        loggedInAccount.setBalance(oldBalance - amount);

        if (saveAccounts()) {
            recordTransaction("WITHDRAWAL", amount, "Cash withdrawal");
            showInfo("Withdrawal complete",
                    money(amount) + " withdrawn from your account.");
            showDashboard();
        } else {
            loggedInAccount.setBalance(oldBalance);
        }
    }

    // ---------------- TRANSFER ----------------

    private void askTransfer() {
        TextInputDialog idDialog = new TextInputDialog();
        idDialog.setTitle("Transfer money");
        idDialog.setHeaderText("Enter the recipient's account ID");
        idDialog.setContentText("Recipient account ID:");

        Optional<String> result = idDialog.showAndWait();

        if (result.isEmpty()) {
            return;
        }

        BankAccount recipient = findAccount(result.get().trim());

        if (recipient == null) {
            showError("No account found with that ID.");
            return;
        }

        if (recipient == loggedInAccount) {
            showError("You cannot transfer money to yourself.");
            return;
        }

        askAmount("Transfer money",
                amount -> transfer(recipient, amount));
    }

    private void transfer(BankAccount recipient, double amount) {
        if (!validAmount(amount)) {
            showError("Enter an amount greater than zero.");
            return;
        }

        double senderOld = loggedInAccount.getBalance();
        double recipientOld = recipient.getBalance();

        if (amount > senderOld) {
            showError("Insufficient balance.");
            return;
        }

        if (recipientOld > Double.MAX_VALUE - amount) {
            showError("Recipient balance would be too large.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm transfer");
        confirmation.setHeaderText("Transfer " + money(amount) + "?");
        confirmation.setContentText(
                "Recipient: " + recipient.getHolderName()
                        + "\nAccount ID: " + recipient.getAccountId());

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }

        loggedInAccount.setBalance(senderOld - amount);
        recipient.setBalance(recipientOld + amount);

        if (saveAccounts()) {
            recordTransaction(
                    "TRANSFER SENT",
                    amount,
                    "To " + recipient.getHolderName()
                            + " (" + recipient.getAccountId() + ")"
            );

            transactions.add(new BankTransaction(
                    recipient.getAccountId(),
                    "TRANSFER RECEIVED",
                    amount,
                    "From " + loggedInAccount.getHolderName()
                            + " (" + loggedInAccount.getAccountId() + ")"
            ));

            saveTransactions();

            showInfo("Transfer successful",
                    money(amount) + " sent to "
                            + recipient.getHolderName() + ".");

            showDashboard();
        } else {
            loggedInAccount.setBalance(senderOld);
            recipient.setBalance(recipientOld);
        }
    }

    // ---------------- INPUT AND FILE HELPERS ----------------

    private void askAmount(String title, Consumer<Double> action) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(title);
        dialog.setHeaderText(title);
        dialog.setContentText("Amount (₹):");

        Optional<String> result = dialog.showAndWait();

        if (result.isEmpty()) {
            return;
        }

        try {
            action.accept(Double.parseDouble(result.get().trim()));
        } catch (NumberFormatException e) {
            showError("Enter a valid numeric amount.");
        }
    }

    private void recordTransaction(
            String type, double amount, String details) {
        transactions.add(new BankTransaction(
                loggedInAccount.getAccountId(),
                type, amount, details));

        if (!saveTransactions()) {
            transactions.remove(transactions.size() - 1);
        }
    }

    private boolean saveAccounts() {
        try {
            fileHandler.saveAccounts(accounts);
            return true;
        } catch (IOException e) {
            showError("Could not save account records:\n" + e.getMessage());
            return false;
        }
    }

    private boolean saveTransactions() {
        try {
            fileHandler.saveTransactions(transactions);
            return true;
        } catch (IOException e) {
            showError("Could not save transaction history:\n" + e.getMessage());
            return false;
        }
    }

    private BankAccount findAccount(String id) {
        for (BankAccount account : accounts) {
            if (account.getAccountId().equalsIgnoreCase(id)) {
                return account;
            }
        }

        return null;
    }

    private boolean validAmount(double amount) {
        return Double.isFinite(amount) && amount > 0;
    }

    private boolean containsSeparator(String value) {
        return value.contains("|")
                || value.contains("\n")
                || value.contains("\r");
    }

    private void updateBalanceDisplay() {
        if (balanceValue != null && loggedInAccount != null) {
            balanceValue.setText(
                    balanceVisible
                            ? money(loggedInAccount.getBalance())
                            : "₹ ••••••");
        }
    }

    private String money(double amount) {
        return String.format(Locale.US, "₹ %,.2f", amount);
    }

    private String initials(String name) {
        String[] parts = name.trim().split("\\s+");

        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase(Locale.ROOT);
        }

        return (parts[0].substring(0, 1)
                + parts[parts.length - 1].substring(0, 1))
                .toUpperCase(Locale.ROOT);
    }

    // ---------------- UI STYLING HELPERS ----------------

    private VBox contentBase() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(28, 30, 30, 30));
        content.setStyle("-fx-background-color: " + LIGHT + ";");
        return content;
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-text-fill: #5E6B79;" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;");
        return label;
    }

    private Label mutedLabel(String text) {
        Label label = new Label(text);
        label.setStyle(
                "-fx-text-fill: " + MUTED + ";" +
                "-fx-font-size: 13px;");
        return label;
    }

    private TextField styledField(String prompt) {
        TextField field = new TextField();
        styleField(field);
        field.setPromptText(prompt);
        return field;
    }

    private void styleField(TextField field) {
        field.setPrefHeight(42);
        field.setStyle(
                "-fx-background-color: #F8FAFC;" +
                "-fx-border-color: #DCE4ED;" +
                "-fx-border-radius: 8;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 0 12;" +
                "-fx-font-size: 13px;");
    }

    private Button primaryButton(String text) {
        Button button = new Button(text);
        button.setPrefHeight(44);
        button.setStyle(
                "-fx-background-color: " + BLUE + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 10 20;" +
                "-fx-cursor: hand;");
        return button;
    }

    private Button secondaryButton(String text) {
        Button button = new Button(text);
        button.setStyle(
                "-fx-background-color: white;" +
                "-fx-text-fill: " + BLUE + ";" +
                "-fx-border-color: #C9D8E8;" +
                "-fx-border-radius: 8;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 8 14;" +
                "-fx-cursor: hand;");
        return button;
    }

    private Button navButton(String text) {
        Button button = new Button(text);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(42);
        button.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #D5E0EC;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 0 12;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;");

        button.setOnMouseEntered(e -> button.setStyle(
                "-fx-background-color: #1C3A56;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 0 12;" +
                "-fx-background-radius: 8;"));

        button.setOnMouseExited(e -> button.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #D5E0EC;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 0 12;" +
                "-fx-background-radius: 8;"));

        return button;
    }

    private Region spacer(double height) {
        Region region = new Region();
        region.setMinHeight(height);
        region.setPrefHeight(height);
        return region;
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Something went wrong");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
