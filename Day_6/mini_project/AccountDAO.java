
import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

public class AccountDAO {

    private TransactionDAO transactionDAO =
            new TransactionDAO();

    // 1. CREATE ACCOUNT
    public int createAccount(Account account)
            throws SQLException {

        if (account.getBalance() == null ||
            account.getBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Invalid opening balance."
            );
        }

        String sql = "INSERT INTO accounts " +
                "(account_holder, email, balance, account_type, created_date) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, account.getAccountHolder());
            ps.setString(2, account.getEmail());
            ps.setBigDecimal(3, account.getBalance());
            ps.setString(4, account.getAccountType());
            ps.setDate(5, account.getCreatedDate());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("Account creation failed.");
    }

    // 2. DEPOSIT MONEY
    public void deposit(int id, BigDecimal amount)
            throws SQLException {

        validateAmount(amount);

        String sql = "UPDATE accounts SET balance = balance + ? " +
                     "WHERE account_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int rows;

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setBigDecimal(1, amount);
                    ps.setInt(2, id);
                    rows = ps.executeUpdate();
                }

                if (rows == 0) {
                    throw new SQLException("Account not found.");
                }

                transactionDAO.addTransaction(
                        con, id, "CREDIT", amount, "Money deposited"
                );

                con.commit();

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // 3. WITHDRAW MONEY
    public void withdraw(int id, BigDecimal amount)
            throws SQLException {

        validateAmount(amount);

        String sql = "UPDATE accounts SET balance = balance - ? " +
                     "WHERE account_id = ? AND balance >= ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int rows;

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setBigDecimal(1, amount);
                    ps.setInt(2, id);
                    ps.setBigDecimal(3, amount);
                    rows = ps.executeUpdate();
                }

                if (rows == 0) {
                    if (!accountExists(con, id)) {
                        throw new SQLException("Account not found.");
                    }

                    throw new IllegalStateException(
                            "Insufficient balance!"
                    );
                }

                transactionDAO.addTransaction(
                        con, id, "DEBIT", amount, "Money withdrawn"
                );

                con.commit();

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // 4. FUND TRANSFER
    public void transfer(int fromId, int toId, BigDecimal amount)
            throws SQLException {

        validateAmount(amount);

        if (fromId == toId) {
            throw new IllegalArgumentException(
                    "Accounts must be different."
            );
        }

        String debitSQL = "UPDATE accounts SET balance = balance - ? " +
                "WHERE account_id = ? AND balance >= ?";

        String creditSQL = "UPDATE accounts SET balance = balance + ? " +
                "WHERE account_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int debitRows;

                try (PreparedStatement ps = con.prepareStatement(debitSQL)) {
                    ps.setBigDecimal(1, amount);
                    ps.setInt(2, fromId);
                    ps.setBigDecimal(3, amount);
                    debitRows = ps.executeUpdate();
                }

                if (debitRows == 0) {
                    if (!accountExists(con, fromId)) {
                        throw new SQLException("Sender not found.");
                    }

                    throw new IllegalStateException(
                            "Insufficient balance!"
                    );
                }

                Savepoint sp = con.setSavepoint();

                int creditRows;

                try (PreparedStatement ps = con.prepareStatement(creditSQL)) {
                    ps.setBigDecimal(1, amount);
                    ps.setInt(2, toId);
                    creditRows = ps.executeUpdate();
                }

                if (creditRows == 0) {
                    throw new SQLException("Receiver not found.");
                }

                transactionDAO.addTransaction(
                        con, fromId, "DEBIT", amount,
                        "Transfer to account " + toId
                );

                transactionDAO.addTransaction(
                        con, toId, "CREDIT", amount,
                        "Transfer from account " + fromId
                );

                con.releaseSavepoint(sp);
                con.commit();

                System.out.println("Transfer successful!");

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // 5. VIEW ACCOUNT DETAILS
    public void viewAccount(int id) throws SQLException {

        String sql = "SELECT * FROM accounts WHERE account_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println("\nACCOUNT DETAILS");

                    System.out.println("ID: " + rs.getInt("account_id"));
                    System.out.println("Name: " + rs.getString("account_holder"));
                    System.out.println("Email: " + rs.getString("email"));
                    System.out.println("Balance: " + rs.getBigDecimal("balance"));
                    System.out.println("Type: " + rs.getString("account_type"));
                    System.out.println("Date: " + rs.getDate("created_date"));

                } else {
                    System.out.println("Account not found.");
                }
            }
        }
    }

    // 6. VIEW ALL ACCOUNTS
    public void viewAllAccounts() throws SQLException {

        String sql = "SELECT * FROM accounts";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData md = rs.getMetaData();

            int columns = md.getColumnCount();

            System.out.println("\nALL ACCOUNTS");

            for (int i = 1; i <= columns; i++) {
                System.out.printf("%-20s", md.getColumnName(i));
            }

            System.out.println();

            while (rs.next()) {
                for (int i = 1; i <= columns; i++) {
                    System.out.printf("%-20s", rs.getString(i));
                }
                System.out.println();
            }
        }
    }

    // 7. MINI STATEMENT
    public void miniStatement(int id) throws SQLException {

        String sql = "SELECT * FROM transactions " +
                     "WHERE account_id = ? " +
                     "ORDER BY txn_id DESC LIMIT 5";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\nMINI STATEMENT");

                while (rs.next()) {
                    System.out.println(
                            rs.getInt("txn_id") + " | " +
                            rs.getString("txn_type") + " | " +
                            rs.getBigDecimal("amount") + " | " +
                            rs.getString("description")
                    );
                }
            }
        }
    }

    // 8. BATCH ACCOUNT CREATION
    public void batchCreateAccounts(List<Account> accounts)
            throws SQLException {

        String sql = "INSERT INTO accounts " +
                "(account_holder, email, balance, account_type, created_date) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            con.setAutoCommit(false);

            try {
                for (Account a : accounts) {

                    if (a.getBalance() == null ||
                        a.getBalance().compareTo(BigDecimal.ZERO) < 0) {
                        throw new IllegalArgumentException(
                                "Invalid opening balance."
                        );
                    }

                    ps.setString(1, a.getAccountHolder());
                    ps.setString(2, a.getEmail());
                    ps.setBigDecimal(3, a.getBalance());
                    ps.setString(4, a.getAccountType());
                    ps.setDate(5, a.getCreatedDate());

                    ps.addBatch();
                }

                int[] result = ps.executeBatch();
                con.commit();

                System.out.println(
                        result.length + " accounts created!"
                );

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // 9. UPDATABLE RESULT SET
    public void updateBalanceUsingResultSet(
            int id, BigDecimal balance) throws SQLException {

        if (balance == null ||
            balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid balance.");
        }

        String sql = "SELECT account_id, balance FROM accounts " +
                     "WHERE account_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql,
                     ResultSet.TYPE_SCROLL_SENSITIVE,
                     ResultSet.CONCUR_UPDATABLE)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    rs.updateBigDecimal("balance", balance);
                    rs.updateRow();

                    System.out.println("Balance updated!");
                } else {
                    System.out.println("Account not found.");
                }
            }
        }
    }

    private boolean accountExists(Connection con, int id)
            throws SQLException {

        String sql = "SELECT account_id FROM accounts WHERE account_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void validateAmount(BigDecimal amount) {

        if (amount == null ||
            amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero."
            );
        }
    }
}
