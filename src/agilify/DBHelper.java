package agilify;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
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
            String userAcceptanceTest,
            String priority,
            String dependencies,
            String tags,
            String linkedSessions,
            int effortLevel,
            int businessValue,
            String status,
            Integer assigneeId        // allow null
    ) {

        String sql =
                "INSERT INTO UserStories " +
                "(Title, Description, UserAcceptanceTest, Priority, " +
                "BusinessValue, EffortLevel, LinkedSessions, Dependencies, Tags, Status, Assignee) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBInitializer.connectToDb();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, title);
            ps.setString(2, description);
            ps.setString(3, userAcceptanceTest);
            ps.setString(4, priority);
            ps.setInt(5, businessValue);
            ps.setInt(6, effortLevel);
            ps.setString(7, linkedSessions);
            ps.setString(8, dependencies);
            ps.setString(9, tags);
            ps.setString(10, status);

            if (assigneeId == null) {
                ps.setNull(11, java.sql.Types.INTEGER);
            } else {
                ps.setInt(11, assigneeId);
            }

            return ps.executeUpdate() > 0;

        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }


    public static String getUserRole(String username) {
        String sql = "SELECT Role FROM Users WHERE UserName = ?";

        try (Connection conn = DBInitializer.connectToDb();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("Role");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "";
    }


    //STORMING SESSIONS
    public static List<StormingSessionModel> getStormingSessions() {
        List<StormingSessionModel> sessions = new ArrayList<>();
        String sql = "SELECT ID, Title, Description, Tags, CreationDate FROM StormingSessions";

        try (Connection conn = DBInitializer.connectToDb();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                LocalDateTime creationDate = null;
                try {
                    Timestamp ts = rs.getTimestamp("CreationDate");
                    if (ts != null) creationDate = ts.toLocalDateTime();
                } catch (Exception ignored) {}

                sessions.add(new StormingSessionModel(
                        rs.getInt("ID"),
                        rs.getString("Title"),
                        rs.getString("Description"),
                        rs.getString("Tags"),
                        creationDate
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return sessions;
    }


    public static StormingSessionModel getStormingSessionById(int id) {
        String sql = "SELECT ID, Title, Description, Tags, CreationDate FROM StormingSessions WHERE ID = ?";

        try (Connection conn = DBInitializer.connectToDb();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {

                    LocalDateTime creationDate = null;
                    try {
                        Timestamp ts = rs.getTimestamp("CreationDate");
                        if (ts != null) creationDate = ts.toLocalDateTime();
                    } catch (Exception ignored) {}

                    return new StormingSessionModel(
                            rs.getInt("ID"),
                            rs.getString("Title"),
                            rs.getString("Description"),
                            rs.getString("Tags"),
                            creationDate
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }


    //LOAD USER STORIES
    public static List<UserStoryModel> getUserStories() {
        List<UserStoryModel> stories = new ArrayList<>();
        String sql = "SELECT * FROM UserStories";

        try (Connection conn = DBInitializer.connectToDb();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                // Assignee may be null
                Integer assignee =
                        rs.getObject("Assignee") == null ? null : rs.getInt("Assignee");

                stories.add(new UserStoryModel(
                        rs.getInt("ID"),
                        rs.getString("Title"),
                        rs.getString("Description"),
                        rs.getString("UserAcceptanceTest"),
                        rs.getString("Priority"),
                        rs.getInt("BusinessValue"),
                        rs.getInt("EffortLevel"),
                        rs.getString("LinkedSessions"),
                        rs.getString("Dependencies"),
                        rs.getString("Tags"),
                        rs.getString("Status"),
                        assignee
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return stories;
    }


    public static UserStoryModel getUserStoryById(int id) {
        String sql = "SELECT * FROM UserStories WHERE ID = ?";

        try (Connection conn = DBInitializer.connectToDb();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    Integer assignee =
                            rs.getObject("Assignee") == null ? null : rs.getInt("Assignee");

                    return new UserStoryModel(
                            rs.getInt("ID"),
                            rs.getString("Title"),
                            rs.getString("Description"),
                            rs.getString("UserAcceptanceTest"),
                            rs.getString("Priority"),
                            rs.getInt("BusinessValue"),
                            rs.getInt("EffortLevel"),
                            rs.getString("LinkedSessions"),
                            rs.getString("Dependencies"),
                            rs.getString("Tags"),
                            rs.getString("Status"),
                            assignee
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
