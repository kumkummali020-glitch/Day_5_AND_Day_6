import java.sql.*;

class MetadataDemo {
    public static void main(String args[]) {
        try {
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/studentdb",
                "root", "root");

            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery(
                "SELECT * FROM students");

            ResultSetMetaData md = rs.getMetaData();

            int n = md.getColumnCount();

            for (int i = 1; i <= n; i++) {
                System.out.println(
                    md.getColumnName(i) + " - " +
                    md.getColumnTypeName(i)
                );
            }

            con.close();
        }
        catch (Exception e) {
            System.out.println(e);
        }
    }
}