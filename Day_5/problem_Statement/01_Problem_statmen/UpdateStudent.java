
import java.sql.*;

class UpdateStudent {
    public static void main(String args[]) {
        try {
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/studentdb",
                "root", "root");

            String sql = "UPDATE students SET age=? WHERE id=?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, 23);
            ps.setInt(2, 1);

            ps.executeUpdate();

            System.out.println("Record Updated Successfully!");

            con.close();
        }
        catch(Exception e) {
            System.out.println(e);
        }
    }
}
