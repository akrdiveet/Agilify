package agilify;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.ArrayList;

public class DBHelper {

 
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

    // LOAD STORMING SESSION TITLES 
    public static List<String> getStormingSessionTitles() {
        List<String> sessions = new ArrayList<>();

        String sql = "SELECT Title FROM StormingSessions";

        try (Connection conn = DBInitializer.connectToDb();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                sessions.add(rs.getString("Title"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return sessions;  
    }

    // Create user story
    public static boolean createUserStory(
            String title,
            String description,
            String priority,
            String dependencies,
            String tags,
            String session,
            int storyPoints,
            int businessValue,
            String status
    ) {
        String sql = "INSERT INTO user_stories " +
                     "(title, description, priority, dependencies, tags, session, story_points, business_value, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBInitializer.connectToDb();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, title);
            ps.setString(2, description);
            ps.setString(3, priority);
            ps.setString(4, dependencies);
            ps.setString(5, tags);
            ps.setString(6, session);
            ps.setInt(7, storyPoints);
            ps.setInt(8, businessValue);
            ps.setString(9, status);

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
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

