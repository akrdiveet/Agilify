package agilify;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DbAuthenticator implements Authenticator {

    @Override
    public boolean validate(String username, String password) {
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            return false; // Invalid if empty
        }

        String sql = "SELECT * FROM Users WHERE UserName = ? AND Password = ?";

        try (Connection conn = DBInitializer.connectToDb();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            ps.setString(2, password.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // true if record found
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}