package agilify;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DBHelper {

    // checking if a user exists with given credentials
    public static boolean userExists(String username, String password) {
        String sql = "SELECT 1 FROM Users WHERE UserName = ? AND Password = ?";

        try (Connection conn = DBInitializer.connectToDb();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            ps.setString(2, password.trim());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

	public static String getUserRole(String username) {
		String sql = "SELECT Role FROM Users WHERE UserName = ?";

        try (Connection conn = DBInitializer.connectToDb();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                	return rs.getString("Role");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
		return "";
	}
}
