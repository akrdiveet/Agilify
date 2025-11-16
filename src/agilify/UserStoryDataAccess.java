package agilify;


import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Data access object class to handle database operations
public class UserStoryDataAccess {

    public static List<UserStoryModel> listAll() {
        List<UserStoryModel> stories = new ArrayList<>();
        String sql = "SELECT * FROM UserStories";

        try (Connection conn = DBInitializer.connectToDb();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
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
                        rs.getString("Status")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return stories;
    }

}