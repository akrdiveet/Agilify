package agilify;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class SaveStormingForm {

    private static final String INSERT_STORMING_SESSION_SQL =
            "INSERT INTO StormingSessions (Title, Description, Tags, CreationDate) " +
                    "VALUES (?, ?, ?, CURRENT_TIMESTAMP);";


    // Validates input and inserts a storming session into the DB.

    public static void createSession(String title, String description, String tags) throws Exception {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Session Title is required.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Session Description is required.");
        }

        try (Connection conn = DBInitializer.connectToDb();
             PreparedStatement ps = conn.prepareStatement(INSERT_STORMING_SESSION_SQL)) {

            ps.setString(1, title.trim());
            ps.setString(2, description.trim());
            ps.setString(3, (tags == null || tags.trim().isEmpty()) ? null : tags.trim());

            ps.executeUpdate();
        }
    }
}
