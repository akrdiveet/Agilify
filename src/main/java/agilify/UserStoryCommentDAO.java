package agilify;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class UserStoryCommentDAO {

    // Insert comment; CreationDate = CURRENT_TIMESTAMP
    public static boolean insert(int storyId, int userId, String comment) {
        String sql = "INSERT INTO UsComments (UserStoryID, UserID, Comment, CreationDate) " +
                     "VALUES (?, ?, ?, CURRENT_TIMESTAMP)";
        try (Connection conn = DBInitializer.connectToDb();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, storyId);
            ps.setInt(2, userId);
            ps.setString(3, comment);
            int r = ps.executeUpdate();
            return r > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // List comments for a story (ordered newest first)
    public static List<UserStoryCommentModel> listByStoryId(int storyId) {
        List<UserStoryCommentModel> out = new ArrayList<>();
        String sql = "SELECT ID, UserStoryID, UserID, Comment, CreationDate, LastUpdatedDate " +
                     "FROM UsComments WHERE UserStoryID = ? ORDER BY CreationDate DESC";
        try (Connection conn = DBInitializer.connectToDb();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, storyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new UserStoryCommentModel(
                            rs.getInt("ID"),
                            rs.getInt("UserStoryID"),
                            rs.getInt("UserID"),
                            rs.getString("Comment"),
                            rs.getString("CreationDate"),
                            rs.getString("LastUpdatedDate")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return out;
    }

    // Update a comment text and set LastUpdatedDate = CURRENT_TIMESTAMP
    public static boolean update(int commentId, int userId, String newText) {
        String sql = "UPDATE UsComments " +
                     "SET Comment = ?, LastUpdatedDate = CURRENT_TIMESTAMP " +
                     "WHERE ID = ? AND UserID = ?";
        try (Connection conn = DBInitializer.connectToDb();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newText);
            ps.setInt(2, commentId);
            ps.setInt(3, userId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean delete(int commentId, int userId) {
        String sql = "DELETE FROM UsComments WHERE ID = ? AND UserID = ?";
        try (Connection conn = DBInitializer.connectToDb();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, commentId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}