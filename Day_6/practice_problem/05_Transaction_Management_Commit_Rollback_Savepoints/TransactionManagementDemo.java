/*javac -cp "lib\*" -d "practice_problem\05_Transaction_Management_Commit_Rollback_Savepoints" "practice_problem\05_Transaction_Management_Commit_Rollback_Savepoints\TransactionManagementDemo.java"
java -cp "practice_problem\05_Transaction_Management_Commit_Rollback_Savepoints;lib\*" TransactionManagementDemo */
import java.sql.*;

public class TransactionManagementDemo {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/bankdb";
        String user = "root";
        String password = "root";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            System.out.println("Database Connected Successfully!");

            // Create a separate table for this practical
            String createTable =
                "CREATE TABLE IF NOT EXISTS transaction_demo (" +
                "id INT PRIMARY KEY, " +
                "name VARCHAR(100), " +
                "balance DECIMAL(12,2)) ENGINE=InnoDB";

            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(createTable);

                // Prepare fresh sample records
                stmt.executeUpdate("DELETE FROM transaction_demo");

                stmt.executeUpdate(
                    "INSERT INTO transaction_demo VALUES " +
                    "(1, 'Rahul', 10000.00), " +
                    "(2, 'Priya', 15000.00)"
                );
            }

            // Disable automatic commit
            conn.setAutoCommit(false);

            try (Statement stmt = conn.createStatement()) {

                // 1. Demonstrate COMMIT
                System.out.println("\n--- COMMIT DEMONSTRATION ---");

                stmt.executeUpdate(
                    "UPDATE transaction_demo " +
                    "SET balance = 11000.00 WHERE id = 1"
                );

                stmt.executeUpdate(
                    "UPDATE transaction_demo " +
                    "SET balance = 17000.00 WHERE id = 2"
                );

                conn.commit();

                System.out.println("Transaction committed successfully!");

                // 2. Demonstrate ROLLBACK
                System.out.println("\n--- ROLLBACK DEMONSTRATION ---");

                stmt.executeUpdate(
                    "UPDATE transaction_demo " +
                    "SET balance = 99999.00 WHERE id = 1"
                );

                conn.rollback();

                System.out.println("Transaction rolled back successfully!");

                // 3. Demonstrate SAVEPOINT
                System.out.println("\n--- SAVEPOINT DEMONSTRATION ---");

                stmt.executeUpdate(
                    "UPDATE transaction_demo " +
                    "SET balance = 13000.00 WHERE id = 1"
                );

                Savepoint savepoint = conn.setSavepoint("MySavepoint");

                stmt.executeUpdate(
                    "UPDATE transaction_demo " +
                    "SET balance = 25000.00 WHERE id = 2"
                );

                System.out.println("Savepoint created successfully!");

                // Roll back only the changes after savepoint
                conn.rollback(savepoint);

                System.out.println("Rolled back to savepoint!");

                // Commit the remaining changes
                conn.commit();

                System.out.println("Remaining changes committed!");

                // Display final records
                System.out.println("\n--- FINAL ACCOUNT RECORDS ---");

                try (ResultSet rs = stmt.executeQuery(
                        "SELECT * FROM transaction_demo")) {

                    while (rs.next()) {
                        System.out.println(
                            "ID: " + rs.getInt("id") +
                            ", Name: " + rs.getString("name") +
                            ", Balance: " + rs.getBigDecimal("balance")
                        );
                    }
                }

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

            System.out.println("\nPractical 5 Completed Successfully!");

        } catch (SQLException e) {

            System.out.println("Database Error!");
            System.out.println("Message: " + e.getMessage());
            System.out.println("Error Code: " + e.getErrorCode());
            System.out.println("SQL State: " + e.getSQLState());
        }
    }
}
