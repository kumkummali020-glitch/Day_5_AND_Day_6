
import java.sql.*;
import java.util.Scanner;

public class StudentDB {

    static Scanner sc = new Scanner(System.in);

    // Main Method
    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n================================");
            System.out.println("     STUDENT MANAGEMENT SYSTEM");
            System.out.println("================================");
            System.out.println("1. Add New Student");
            System.out.println("2. View All students_management");
            System.out.println("3. Search Student");
            System.out.println("4. Update Student Details");
            System.out.println("5. Delete Student");
            System.out.println("6. Display Table Metadata");
            System.out.println("7. Exit");
            System.out.println("================================");

            choice = readInt("Enter your choice: ");

            try {
                switch (choice) {

                    case 1:
                        addStudent();
                        break;

                    case 2:
                        viewstudents_management();
                        break;

                    case 3:
                        searchStudent();
                        break;

                    case 4:
                        updateStudent();
                        break;

                    case 5:
                        deleteStudent();
                        break;

                    case 6:
                        displayMetadata();
                        break;

                    case 7:
                        System.out.println("Thank you for using Student Management System!");
                        break;

                    default:
                        System.out.println("Invalid choice! Enter 1 to 7.");
                }

            } catch (SQLException e) {
                System.out.println("Database Error: " + e.getMessage());
            }

        } while (choice != 7);

        sc.close();
    }

    // Read integer safely
    static int readInt(String message) {
        while (true) {
            System.out.print(message);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // Read marks safely
    static double readDouble(String message) {
        while (true) {
            System.out.print(message);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter valid marks.");
            }
        }
    }

    // Validate email
    static boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    // Add New Student
    static void addStudent() throws SQLException {

        System.out.println("\n--- ADD NEW STUDENT ---");

        System.out.print("Enter Name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Name cannot be empty!");
            return;
        }

        System.out.print("Enter Email: ");
        String email = sc.nextLine().trim();

        if (!isValidEmail(email)) {
            System.out.println("Invalid email format!");
            return;
        }

        int age = readInt("Enter Age: ");

        if (age <= 0) {
            System.out.println("Age must be greater than 0!");
            return;
        }

        System.out.print("Enter Course: ");
        String course = sc.nextLine().trim();

        if (course.isEmpty()) {
            System.out.println("Course cannot be empty!");
            return;
        }

        double marks = readDouble("Enter Marks: ");

        if (marks < 0 || marks > 100) {
            System.out.println("Marks must be between 0 and 100!");
            return;
        }

        String sql = "INSERT INTO students_management(name, email, age, course, marks) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, age);
            ps.setString(4, course);
            ps.setDouble(5, marks);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Student Added Successfully!");
            }
        }
    }

    // View All students_management
    static void viewstudents_management() throws SQLException {

        System.out.println("\n--- ALL students_management ---");

        String sql = "SELECT * FROM students_management";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int columns = meta.getColumnCount();

            // Dynamic column headings
            for (int i = 1; i <= columns; i++) {
                System.out.printf("| %-15s ", meta.getColumnName(i));
            }

            System.out.println("|");
            
            for (int i = 1; i <= columns; i++) {
                System.out.print("------------------");
            }

            System.out.println();

            boolean found = false;

            while (rs.next()) {
                found = true;

                for (int i = 1; i <= columns; i++) {
                    System.out.printf("| %-15s ",
                            String.valueOf(rs.getObject(i)));
                }

                System.out.println("|");
            }

            if (!found) {
                System.out.println("No student records found.");
            }
        }
    }

    // Search Student by ID or Name
    static void searchStudent() throws SQLException {

        System.out.println("\n--- SEARCH STUDENT ---");
        System.out.println("1. Search by ID");
        System.out.println("2. Search by Name");

        int option = readInt("Enter option: ");

        String sql;

        if (option == 1) {
            int id = readInt("Enter Student ID: ");

            sql = "SELECT * FROM students_management WHERE id = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {
                    displaySearchResult(rs);
                }
            }

        } else if (option == 2) {

            System.out.print("Enter Student Name: ");
            String name = sc.nextLine().trim();

            sql = "SELECT * FROM students_management WHERE name LIKE ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, "%" + name + "%");

                try (ResultSet rs = ps.executeQuery()) {
                    displaySearchResult(rs);
                }
            }

        } else {
            System.out.println("Invalid search option!");
        }
    }

    // Display Search Results
    static void displaySearchResult(ResultSet rs) throws SQLException {

        boolean found = false;

        while (rs.next()) {
            found = true;

            System.out.println("\nStudent ID: " + rs.getInt("id"));
            System.out.println("Name: " + rs.getString("name"));
            System.out.println("Email: " + rs.getString("email"));
            System.out.println("Age: " + rs.getInt("age"));
            System.out.println("Course: " + rs.getString("course"));
            System.out.println("Marks: " + rs.getDouble("marks"));
            System.out.println("-----------------------------");
        }

        if (!found) {
            System.out.println("Student not found!");
        }
    }

    // Update Student Details
    static void updateStudent() throws SQLException {

        System.out.println("\n--- UPDATE STUDENT ---");

        int id = readInt("Enter Student ID to update: ");

        System.out.print("Enter New Name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Name cannot be empty!");
            return;
        }

        System.out.print("Enter New Email: ");
        String email = sc.nextLine().trim();

        if (!isValidEmail(email)) {
            System.out.println("Invalid email format!");
            return;
        }

        int age = readInt("Enter New Age: ");

        if (age <= 0) {
            System.out.println("Age must be greater than 0!");
            return;
        }

        System.out.print("Enter New Course: ");
        String course = sc.nextLine().trim();

        if (course.isEmpty()) {
            System.out.println("Course cannot be empty!");
            return;
        }

        double marks = readDouble("Enter New Marks: ");

        if (marks < 0 || marks > 100) {
            System.out.println("Marks must be between 0 and 100!");
            return;
        }

        String sql = "UPDATE students_management SET name=?, email=?, age=?, course=?, marks=? WHERE id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, age);
            ps.setString(4, course);
            ps.setDouble(5, marks);
            ps.setInt(6, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Student Updated Successfully!");
            } else {
                System.out.println("Student ID Not Found!");
            }
        }
    }

    // Delete Student
    static void deleteStudent() throws SQLException {

        System.out.println("\n--- DELETE STUDENT ---");

        int id = readInt("Enter Student ID to delete: ");

        String sql = "DELETE FROM students_management WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Student Deleted Successfully!");
            } else {
                System.out.println("Student ID Not Found!");
            }
        }
    }

    // Display Table Metadata
    static void displayMetadata() throws SQLException {

        System.out.println("\n--- STUDENT TABLE METADATA ---");

        String sql = "SELECT * FROM students_management";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();

            int columns = meta.getColumnCount();

            System.out.println("Total Columns: " + columns);

            for (int i = 1; i <= columns; i++) {

                System.out.println("\nColumn Number: " + i);
                System.out.println("Column Name: " + meta.getColumnName(i));
                System.out.println("Column Type: " + meta.getColumnTypeName(i));
                System.out.println("Column Size: " + meta.getColumnDisplaySize(i));
            }
        }
    }
}
