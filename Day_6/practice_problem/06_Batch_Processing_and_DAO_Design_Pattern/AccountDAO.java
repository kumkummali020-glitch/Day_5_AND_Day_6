
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    private Connection conn;

    public AccountDAO(Connection conn) {
        this.conn = conn;
    }

    // Batch insert multiple accounts
    public int[] insertAccountsBatch(List<Account> accounts)
            throws SQLException {

        String sql = "INSERT INTO batch_dao_demo " +
                "(id, name, email, balance) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (Account account : accounts) {

                pstmt.setInt(1, account.getId());
                pstmt.setString(2, account.getName());
                pstmt.setString(3, account.getEmail());
                pstmt.setBigDecimal(4, account.getBalance());

                pstmt.addBatch();
            }

            return pstmt.executeBatch();
        }
    }

    // Retrieve all accounts
    public List<Account> getAllAccounts() throws SQLException {

        List<Account> accounts = new ArrayList<>();

        String sql = "SELECT * FROM batch_dao_demo";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                Account account = new Account(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getBigDecimal("balance")
                );

                accounts.add(account);
            }
        }

        return accounts;
    }
}
