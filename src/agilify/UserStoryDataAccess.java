package agilify;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Data access object class to handle database operations
public class UserStoryDataAccess {
	// List all user stories (used by list view and dependency dropdowns)
    public static List<UserStoryModel> listAll() {
        List<UserStoryModel> stories = new ArrayList<>();
        String sql = "SELECT * FROM UserStories";

        try (Connection conn = DBInitializer.connectToDb();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
            	Integer assignee = rs.getObject("Assignee") == null ? null : rs.getInt("Assignee");
                stories.add(new UserStoryModel(
                        rs.getInt("ID"),
                        rs.getString("Title"),
                        rs.getString("Description"),
                        rs.getString("UserAcceptanceTest"),
                        rs.getString("Priority"),
                        rs.getInt("BusinessValue"),
                        rs.getInt("EffortLevel"),
                        rs.getString("Dependencies"),
                        rs.getString("Tags"),
                        rs.getString("Status"),
                        rs.getString("LinkedSessions"),
                        assignee
<<<<<<< HEAD

=======
>>>>>>> 74eb852 (TG-86: added unassigned option to menu)
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return stories;
    }

    // Find a single story by ID (used by Edit screen)
    public static UserStoryModel findById(int id) {
        String sql = "SELECT * FROM UserStories WHERE ID = " + id;

        try (Connection conn = DBInitializer.connectToDb();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
            	Integer assignee = rs.getObject("Assignee") == null ? null : rs.getInt("Assignee");
                return new UserStoryModel(
                        rs.getInt("ID"),
                        rs.getString("Title"),
                        rs.getString("Description"),
                        rs.getString("UserAcceptanceTest"),
                        rs.getString("Priority"),
                        rs.getInt("BusinessValue"),
                        rs.getInt("EffortLevel"),
                        rs.getString("Dependencies"),
                        rs.getString("Tags"),
                        rs.getString("Status"),
                        rs.getString("LinkedSessions"),
                        assignee
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Update an existing story (called from EditUserStoryUI)
    public static boolean update(UserStoryModel story) {
    	
    	String assigneeSql = (story.getAssigneeId() == null ? "NULL" : story.getAssigneeId().toString());
        String sql = String.format(
                "UPDATE UserStories SET " +
                        "Title = '%s', " +
                        "Description = '%s', " +
                        "UserAcceptanceTest = '%s', " +
                        "Priority = '%s', " +
                        "BusinessValue = %d, " +
                        "EffortLevel = %d, " +
                        "Dependencies = '%s', " +
                        "Tags = '%s', " +
                        "Status = '%s', " +
                        "LinkedSessions = '%s', " +
                        "Assignee = %s " + 
                        "WHERE ID = %d",
                escape(story.getTitle()),
                escape(story.getDescription()),
                escape(story.getUserAcceptanceTest()),
                escape(story.getPriority()),
                story.getBusinessValue(),
                story.getEffortLevel(),
                escape(story.getDependencies()),
                escape(story.getTags()),
                escape(story.getStatus()),
                escape(story.getLinkedSessions()),
                assigneeSql,
                story.getId()
        );

        try (Connection conn = DBInitializer.connectToDb();
             Statement stmt = conn.createStatement()) {

            int rows = stmt.executeUpdate(sql);
            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    private static String escape(String s) {
        return s == null ? "" : s.replace("'", "''");
    }
    
    public static List<UserStoryModel> getUserStories() {
        List<UserStoryModel> stories = new ArrayList<>();
        String sql = "SELECT * FROM UserStories";

        try (Connection conn = DBInitializer.connectToDb();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
            	Integer assignee = rs.getObject("Assignee") == null ? null : rs.getInt("Assignee");
                stories.add(new UserStoryModel(
                        rs.getInt("ID"),
                        rs.getString("Title"),
                        rs.getString("Description"),
                        rs.getString("UserAcceptanceTest"),
                        rs.getString("Priority"),
                        rs.getInt("BusinessValue"),
                        rs.getInt("EffortLevel"),
                        rs.getString("Dependencies"),
                        rs.getString("Tags"),
                        rs.getString("Status"),
                        rs.getString("LinkedSessions"),
                        assignee
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return stories;
    }
}
