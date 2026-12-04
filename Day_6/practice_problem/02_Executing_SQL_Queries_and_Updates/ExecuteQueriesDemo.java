/*javac -cp "lib\*" -d "practice_problem\02_Executing_SQL_Queries_and_Updates" "practice_problem\02_Executing_SQL_Queries_and_Updates\ExecuteQueriesDemo.java"
java -cp "practice_problem\02_Executing_SQL_Queries_and_Updates;lib\*" ExecuteQueriesDemo */
import java.sql.*;

public class ExecuteQueriesDemo {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/bankdb";
        String user = "root";
        String password = "root";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            System.out.println("Database Connected Successfully!");

            // 1. executeQuery() - SELECT
            System.out.println("\n--- 1. EXECUTE QUERY ---");

            String selectSQL = "SELECT * FROM accounts";

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(selectSQL)) {

                while (rs.next()) {
                    System.out.println(
                        "ID: " + rs.getInt("account_id") +
                        ", Name: " + rs.getString("account_holder") +
                        ", Balance: " + rs.getBigDecimal("balance")
                    );
                }
            }

            // 2. executeUpdate() - INSERT
            System.out.println("\n--- 2. EXECUTE UPDATE: INSERT ---");

           String insertSQL =
    "INSERT INTO accounts " +
    "(account_holder, email, balance, account_type, created_date) " +
    "VALUES ('Amit', CONCAT('amit', UNIX_TIMESTAMP(), '@gmail.com'), " +
    "8000.00, 'Savings', CURDATE())";

            try (Statement stmt = conn.createStatement()) {
                int rows = stmt.executeUpdate(insertSQL);
                System.out.println(rows + " account inserted.");
            }

            // 3. executeUpdate() - UPDATE
            System.out.println("\n--- 3. EXECUTE UPDATE: UPDATE ---");

            String updateSQL =
                "UPDATE accounts SET balance = 12000.00 " +
                "WHERE email = 'amit@gmail.com'";

            try (Statement stmt = conn.createStatement()) {
                int rows = stmt.executeUpdate(updateSQL);
                System.out.println(rows + " account updated.");
            }

            // 4. execute() - generic SQL execution
            System.out.println("\n--- 4. EXECUTE ---");

            String genericSQL = "SELECT account_holder FROM accounts";

            try (Statement stmt = conn.createStatement()) {
                boolean hasResultSet = stmt.execute(genericSQL);

                if (hasResultSet) {
                    try (ResultSet rs = stmt.getResultSet()) {
                        while (rs.next()) {
                            System.out.println(
                                "Account Holder: " +
                                rs.getString("account_holder")
                            );
                        }
                    }
                }
            }

            System.out.println("\nPractical 2 Completed Successfully!");

        } catch (SQLException e) {
            System.out.println("Database Error!");
            System.out.println("Error Code: " + e.getErrorCode());
            System.out.println("SQL State: " + e.getSQLState());
            System.out.println("Message: " + e.getMessage());
        }
    }
}
