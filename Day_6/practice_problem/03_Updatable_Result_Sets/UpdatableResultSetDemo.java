/*javac -cp "lib\*" -d "practice_problem\03_Updatable_Result_Sets" "practice_problem\03_Updatable_Result_Sets\UpdatableResultSetDemo.java"
 java -cp "practice_problem\03_Updatable_Result_Sets;lib\*" UpdatableResultSetDemo*/
import java.sql.*;
import java.math.BigDecimal;

public class UpdatableResultSetDemo {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/bankdb";
        String user = "root";
        String password = "root";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            System.out.println("Database Connected Successfully!");

            // Create a separate demo table
            String createTable = "CREATE TABLE IF NOT EXISTS updatable_demo (" +
                    "id INT PRIMARY KEY, " +
                    "name VARCHAR(100), " +
                    "balance DECIMAL(12,2))";

            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(createTable);
            }

            // Insert fresh sample data for this practical
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("DELETE FROM updatable_demo");
                stmt.executeUpdate(
                    "INSERT INTO updatable_demo VALUES " +
                    "(1, 'Rahul', 10000.00), " +
                    "(2, 'Priya', 15000.00)"
                );
            }

            // Create an updatable ResultSet
            String sql = "SELECT id, name, balance FROM updatable_demo";

            try (Statement stmt = conn.createStatement(
                    ResultSet.TYPE_SCROLL_INSENSITIVE,
                    ResultSet.CONCUR_UPDATABLE);

                 ResultSet rs = stmt.executeQuery(sql)) {

                System.out.println("\n--- ORIGINAL RECORDS ---");

                while (rs.next()) {
                    System.out.println(
                        rs.getInt("id") + " | " +
                        rs.getString("name") + " | " +
                        rs.getBigDecimal("balance")
                    );
                }

                // Move to the first row
                rs.first();

                // Update the first row
                rs.updateBigDecimal(
                    "balance",
                    new BigDecimal("12000.00")
                );

                rs.updateRow();

                System.out.println("\nFirst record updated!");

                // Display updated records
                System.out.println("\n--- UPDATED RECORDS ---");

                rs.beforeFirst();

                while (rs.next()) {
                    System.out.println(
                        rs.getInt("id") + " | " +
                        rs.getString("name") + " | " +
                        rs.getBigDecimal("balance")
                    );
                }
            }

            System.out.println("\nPractical 3 Completed Successfully!");

        } catch (SQLException e) {
            System.out.println("Database Error!");
            System.out.println("Message: " + e.getMessage());
        }
    }
}
