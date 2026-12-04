
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class BatchProcessingAndDAODemo {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/bankdb";
        String user = "root";
        String password = "root";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            System.out.println("Database Connected Successfully!");

            // Create a separate table for this practical
            String createTable = "CREATE TABLE IF NOT EXISTS batch_dao_demo (" +
                    "id INT PRIMARY KEY, " +
                    "name VARCHAR(100), " +
                    "email VARCHAR(100), " +
                    "balance DECIMAL(12,2)) ENGINE=InnoDB";

            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(createTable);
                stmt.executeUpdate("DELETE FROM batch_dao_demo");
            }

            // Create DAO object
            AccountDAO dao = new AccountDAO(conn);

            // Prepare account objects
            List<Account> accounts = new ArrayList<>();

            accounts.add(new Account(
                1, "Rahul", "rahul@example.com",
                new BigDecimal("10000.00")
            ));

            accounts.add(new Account(
                2, "Priya", "priya@example.com",
                new BigDecimal("15000.00")
            ));

            accounts.add(new Account(
                3, "Amit", "amit@example.com",
                new BigDecimal("12000.00")
            ));

            // Batch processing with transaction management
            System.out.println("\n--- BATCH PROCESSING ---");

            conn.setAutoCommit(false);

            try {
                int[] results = dao.insertAccountsBatch(accounts);

                conn.commit();

                System.out.println(
                    results.length + " accounts inserted successfully!"
                );

                System.out.println("Batch transaction committed!");

            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Batch failed. Transaction rolled back!");
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

            // Retrieve records using DAO
            System.out.println("\n--- DAO: DISPLAY ALL ACCOUNTS ---");

            List<Account> savedAccounts = dao.getAllAccounts();

            for (Account account : savedAccounts) {

                System.out.println(
                    "ID: " + account.getId() +
                    ", Name: " + account.getName() +
                    ", Email: " + account.getEmail() +
                    ", Balance: " + account.getBalance()
                );
            }

            System.out.println("\nPractical 6 Completed Successfully!");

        } catch (SQLException e) {

            System.out.println("Database Error!");
            System.out.println("Message: " + e.getMessage());
            System.out.println("Error Code: " + e.getErrorCode());
            System.out.println("SQL State: " + e.getSQLState());
        }
    }
}
