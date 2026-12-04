import java.sql.*;

class CallableDemo {
    public static void main(String args[]) {
        try {
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/studentdb",
                "root", "root");

            CallableStatement cs =
                con.prepareCall("{CALL getStudent()}");

            ResultSet rs = cs.executeQuery();

            while (rs.next()) {
                System.out.println(
                    rs.getInt(1) + " " +
                    rs.getString(2)
                );
            }

            con.close();
        }
        catch (Exception e) {
            System.out.println(e);
        }
    }
}