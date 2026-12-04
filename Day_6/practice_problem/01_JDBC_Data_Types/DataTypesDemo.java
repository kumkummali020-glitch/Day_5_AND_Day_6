
import java.sql.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.nio.charset.StandardCharsets;

public class DataTypesDemo {
/* javac -cp "lib\*" -d "practice_problem\01_JDBC_Data_Types" "practice_problem\01_JDBC_Data_Types\DataTypesDemo.java"
java -cp "practice_problem\01_JDBC_Data_Types;lib\*" DataTypesDemo */
    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/bankdb";
        String user = "root";
        String password = "root";

        String insertSQL =
            "INSERT INTO jdbc_data_types_demo " +
            "(big_number, amount, name, sql_date, created_at, active, rating, file_data) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        String selectSQL =
            "SELECT * FROM jdbc_data_types_demo ORDER BY id DESC LIMIT 1";

        try (Connection conn =
                DriverManager.getConnection(url, user, password)) {

            System.out.println("Database Connected Successfully!");

            // INSERT DATA USING JDBC SETTER METHODS

            try (PreparedStatement pstmt =
                    conn.prepareStatement(insertSQL)) {

                // INTEGER is generated automatically by MySQL
                // BIGINT
                pstmt.setLong(1, 9876543210L);

                // DECIMAL
                pstmt.setBigDecimal(2,
                    new BigDecimal("45999.50"));

                // VARCHAR
                pstmt.setString(3, "Laptop");

                // DATE
                pstmt.setDate(4,
                    Date.valueOf(LocalDate.now()));

                // TIMESTAMP
                pstmt.setTimestamp(5,
                    Timestamp.valueOf(LocalDateTime.now()));

                // BOOLEAN
                pstmt.setBoolean(6, true);

                // DOUBLE
                pstmt.setDouble(7, 4.5);

                // BLOB
                byte[] data =
                    "JDBC Practical Sample".getBytes(
                        StandardCharsets.UTF_8);

                pstmt.setBytes(8, data);

                int rows = pstmt.executeUpdate();

                System.out.println(rows + " record inserted!");
            }

            // READ DATA USING JDBC GETTER METHODS

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(selectSQL)) {

                if (rs.next()) {

                    System.out.println("\n----- RETRIEVED DATA -----");

                    // INTEGER
                    System.out.println(
                        "ID: " + rs.getInt("id"));

                    // BIGINT
                    System.out.println(
                        "Big Number: " + rs.getLong("big_number"));

                    // DECIMAL
                    System.out.println(
                        "Amount: " + rs.getBigDecimal("amount"));

                    // VARCHAR
                    System.out.println(
                        "Name: " + rs.getString("name"));

                    // DATE
                    System.out.println(
                        "Date: " + rs.getDate("sql_date"));

                    // TIMESTAMP
                    System.out.println(
                        "Timestamp: " + rs.getTimestamp("created_at"));

                    // BOOLEAN
                    System.out.println(
                        "Active: " + rs.getBoolean("active"));

                    // DOUBLE
                    System.out.println(
                        "Rating: " + rs.getDouble("rating"));

                    // BLOB
                    byte[] retrievedData =
                        rs.getBytes("file_data");

                    System.out.println(
                        "BLOB Data: " +
                        new String(retrievedData,
                            StandardCharsets.UTF_8));
                }
            }

            System.out.println(
                "\nJDBC Data Types Practical Completed!");

        } catch (SQLException e) {

            System.out.println("Database Error!");
            System.out.println("Error Code: " + e.getErrorCode());
            System.out.println("SQL State: " + e.getSQLState());
            System.out.println("Message: " + e.getMessage());

            e.printStackTrace();
        }
    }
}
