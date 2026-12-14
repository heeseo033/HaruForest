
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AccountManager {

    public static boolean register(
            String userID, String userPW, String userName) {

        if (userID == null || userID.trim().isEmpty()
                || userPW == null || userPW.isEmpty()
                || userName == null || userName.trim().isEmpty()) {
            return false;
        }

        String sql = "INSERT INTO users (username, password, display_name) "
                + "VALUES (?, ?, ?)";

        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, userID);
            pstmt.setString(2, userPW);
            pstmt.setString(3, userName);

            pstmt.executeUpdate();

            return true;

        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                return false;
            }

            e.printStackTrace();
            return false;
        }
    }

    public static String login(String id, String password) {

        String sql = "SELECT display_name FROM users "
                + "WHERE username = ? AND password = ?";

        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("display_name");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public static int getUserId(String username) {

        String sql = "SELECT user_id FROM users WHERE username = ?";

        try (Connection conn = DBconnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("user_id");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

}
