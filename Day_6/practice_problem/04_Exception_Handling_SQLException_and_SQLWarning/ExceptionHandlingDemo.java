/*javac -cp "lib\*" -d "practice_problem\04_Exception_Handling_SQLException_and_SQLWarning" "practice_problem\04_Exception_Handling_SQLException_and_SQLWarning\ExceptionHandlingDemo.java"
java -cp "practice_problem\04_Exception_Handling_SQLException_and_SQLWarning;lib\*" ExceptionHandlingDemo */
import java.sql.*;

public class ExceptionHandlingDemo {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/bankdb";
        String user = "root";
        String password = "root";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {

            System.out.println("Database Connected Successfully!");

            // Create a separate table for this practical
            String createTable = "CREATE TABLE IF NOT EXISTS exception_demo (" +
                    "id INT PRIMARY KEY, " +
                    "name VARCHAR(100))";

            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(createTable);

                // Clear old records
                stmt.executeUpdate("DELETE FROM exception_demo");

                // Insert one record
                stmt.executeUpdate(
                    "INSERT INTO exception_demo VALUES (1, 'Rahul')"
                );

                System.out.println("\nRecord inserted successfully!");

                // Demonstrate SQLException using duplicate ID
                System.out.println("\n--- SQL EXCEPTION HANDLING ---");

                try {
                    stmt.executeUpdate(
                        "INSERT INTO exception_demo VALUES (1, 'Priya')"
                    );

                } catch (SQLException e) {

                    System.out.println("SQLException Occurred!");
                    System.out.println("Error Message: " + e.getMessage());
                    System.out.println("Error Code: " + e.getErrorCode());
                    System.out.println("SQL State: " + e.getSQLState());
                }

                // Demonstrate SQLWarning handling
                System.out.println("\n--- SQL WARNING HANDLING ---");

                SQLWarning warning = stmt.getWarnings();

                if (warning != null) {
                    while (warning != null) {
                        System.out.println(
                            "Warning Message: " + warning.getMessage()
                        );
                        System.out.println(
                            "Warning Code: " + warning.getErrorCode()
                        );
                        System.out.println(
                            "SQL State: " + warning.getSQLState()
                        );

                        warning = warning.getNextWarning();
                    }
                } else {
                    System.out.println("No SQL warnings reported.");
                }

                stmt.clearWarnings();

                // Display existing records
                System.out.println("\n--- FINAL RECORDS ---");

                try (ResultSet rs = stmt.executeQuery(
                        "SELECT * FROM exception_demo")) {

                    while (rs.next()) {
                        System.out.println(
                            "ID: " + rs.getInt("id") +
                            ", Name: " + rs.getString("name")
                        );
                    }
                }
            }

            System.out.println("\nPractical 4 Completed Successfully!");

        } catch (SQLException e) {

            System.out.println("Database Connection or SQL Error!");
            System.out.println("Message: " + e.getMessage());
            System.out.println("Error Code: " + e.getErrorCode());
            System.out.println("SQL State: " + e.getSQLState());
        }
    }
}
