
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class BankApp {

    private static Scanner sc = new Scanner(System.in);
    private static AccountDAO dao = new AccountDAO();

    public static void main(String[] args) {

        try (var con = DBConnection.getConnection()) {
            System.out.println("Database Connected Successfully!");
        } catch (SQLException e) {
            showError(e);
            return;
        }

        int choice;

        do {
            System.out.println("\n===== BANK ACCOUNT MANAGEMENT SYSTEM =====");
            System.out.println("1. Create New Account");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Fund Transfer");
            System.out.println("5. View Account Details");
            System.out.println("6. View All Accounts");
            System.out.println("7. Mini Statement");
            System.out.println("8. Batch Create Accounts");
            System.out.println("9. Exit");

            System.out.print("Enter choice: ");
            choice = readInt();

            try {
                switch (choice) {

                    case 1:
                        createAccount();
                        break;

                    case 2:
                        deposit();
                        break;

                    case 3:
                        withdraw();
                        break;

                    case 4:
                        transfer();
                        break;

                    case 5:
                        viewAccount();
                        break;

                    case 6:
                        dao.viewAllAccounts();
                        break;

                    case 7:
                        miniStatement();
                        break;

                    case 8:
                        batchCreate();
                        break;

                    case 9:
                        System.out.println("Thank you!");
                        break;

                    default:
                        System.out.println("Invalid choice!");
                }

            } catch (IllegalArgumentException |
                     IllegalStateException e) {

                System.out.println("Error: " + e.getMessage());

            } catch (SQLException e) {
                showError(e);
            }

        } while (choice != 9);

        sc.close();
    }

    // CREATE ACCOUNT
    private static void createAccount() throws SQLException {

        System.out.print("Enter name: ");
        String name = sc.nextLine();

        System.out.print("Enter email: ");
        String email = sc.nextLine();

        System.out.print("Enter account type (Savings/Current): ");
        String type = sc.nextLine();

        if (name.trim().isEmpty() || email.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Name and email are required."
            );
        }

        if (!type.equalsIgnoreCase("Savings") &&
            !type.equalsIgnoreCase("Current")) {
            throw new IllegalArgumentException("Invalid account type.");
        }

        System.out.print("Enter opening balance: ");
        BigDecimal balance = readAmount();

        Account a = new Account(
                name, email, balance, type,
                new Date(System.currentTimeMillis())
        );

        int id = dao.createAccount(a);

        System.out.println("Account created! ID: " + id);
    }

    // DEPOSIT
    private static void deposit() throws SQLException {

        System.out.print("Enter account ID: ");
        int id = readInt();

        System.out.print("Enter amount: ");
        BigDecimal amount = readAmount();

        dao.deposit(id, amount);

        System.out.println("Deposit successful!");
    }

    // WITHDRAW
    private static void withdraw() throws SQLException {

        System.out.print("Enter account ID: ");
        int id = readInt();

        System.out.print("Enter amount: ");
        BigDecimal amount = readAmount();

        dao.withdraw(id, amount);

        System.out.println("Withdrawal successful!");
    }

    // TRANSFER
    private static void transfer() throws SQLException {

        System.out.print("Enter sender ID: ");
        int from = readInt();

        System.out.print("Enter receiver ID: ");
        int to = readInt();

        System.out.print("Enter amount: ");
        BigDecimal amount = readAmount();

        dao.transfer(from, to, amount);
    }

    // VIEW ACCOUNT
    private static void viewAccount() throws SQLException {

        System.out.print("Enter account ID: ");
        int id = readInt();

        dao.viewAccount(id);
    }

    // MINI STATEMENT
    private static void miniStatement() throws SQLException {

        System.out.print("Enter account ID: ");
        int id = readInt();

        dao.miniStatement(id);
    }

    // BATCH CREATE
    private static void batchCreate() throws SQLException {

        System.out.print("How many accounts? ");
        int count = readInt();

        if (count <= 0 || count > 100) {
            throw new IllegalArgumentException(
                    "Enter a number between 1 and 100."
            );
        }

        List<Account> accounts = new ArrayList<>();

        for (int i = 1; i <= count; i++) {

            System.out.println("\nAccount " + i);

            System.out.print("Enter name: ");
            String name = sc.nextLine();

            System.out.print("Enter email: ");
            String email = sc.nextLine();

            System.out.print("Enter account type: ");
            String type = sc.nextLine();

            if (name.trim().isEmpty() || email.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Name and email are required."
                );
            }

            if (!type.equalsIgnoreCase("Savings") &&
                !type.equalsIgnoreCase("Current")) {
                throw new IllegalArgumentException(
                        "Invalid account type."
                );
            }

            System.out.print("Enter opening balance: ");
            BigDecimal balance = readAmount();

            accounts.add(new Account(
                    name, email, balance, type,
                    new Date(System.currentTimeMillis())
            ));
        }

        dao.batchCreateAccounts(accounts);
    }

    // INTEGER INPUT
    private static int readInt() {

        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid number: ");
            }
        }
    }

    // AMOUNT INPUT
    private static BigDecimal readAmount() {

        while (true) {
            try {
                return new BigDecimal(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid amount: ");
            }
        }
    }

    // SQL ERROR
    private static void showError(SQLException e) {

        System.out.println("\nDATABASE ERROR");

        while (e != null) {
            System.out.println("Error Code: " + e.getErrorCode());
            System.out.println("SQL State: " + e.getSQLState());
            System.out.println("Message: " + e.getMessage());

            e = e.getNextException();
        }
    }
}
