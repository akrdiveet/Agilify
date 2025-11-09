package agilify;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class SessionDAO {
    private static final String DB_PATH = java.nio.file.Paths
            .get(System.getProperty("user.dir"), "app.db").toString();
    private static final String DB_URL = "jdbc:sqlite:" + DB_PATH;

    private static String resolveTableName(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT name FROM sqlite_master WHERE type='table' AND (name='StormingSessions' OR name='Sessions') LIMIT 1");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getString(1);
        }
        try (Statement st = c.createStatement()) {
            st.execute("""
                CREATE TABLE IF NOT EXISTS StormingSessions (
                  ID INTEGER PRIMARY KEY AUTOINCREMENT,
                  Title TEXT NOT NULL,
                  Description TEXT NOT NULL,
                  Tags TEXT,
                  CreationDate DATETIME NOT NULL DEFAULT (datetime('now'))
                );
            """);
        }
        return "StormingSessions";
    }
    public static void ensureTable() {
        try (Connection c = DriverManager.getConnection(DB_URL)) {
            resolveTableName(c); // creates Stormingsessions if noting is there
        } catch (Exception e) { e.printStackTrace(); }
    }
    public static List<Session> listAll() {
        List<Session> out = new ArrayList<>();
        try (Connection c = DriverManager.getConnection(DB_URL)) {
            String table = resolveTableName(c);
            String sql = "SELECT ID, Title, Description, Tags, "
                       + (table.equals("StormingSessions") ? "CreationDate" : "CreatedDate")
                       + " AS Created FROM " + table + " ORDER BY datetime(Created) DESC, ID DESC";
            try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    out.add(new Session(
                            rs.getInt("ID"),
                            rs.getString("Title"),
                            rs.getString("Description"),
                            rs.getString("Tags"),
                            rs.getString("Created")));
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return out;
    }

    public static void update(int id, String title, String desc, String tags) {
        try (Connection c = DriverManager.getConnection(DB_URL)) {
            String table = resolveTableName(c);
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE " + table + " SET Title=?, Description=?, Tags=? WHERE ID=?")) {
                ps.setString(1, title);
                ps.setString(2, desc);
                ps.setString(3, tags);
                ps.setInt(4, id);
                ps.executeUpdate();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
    public static Session getSessionById(int id) {
        try (Connection c = DriverManager.getConnection(DB_URL)) {
            String table = resolveTableName(c);
            String dateCol = table.equals("StormingSessions") ? "CreationDate" : "CreatedDate";
            String sql = "SELECT ID, Title, Description, Tags, " + dateCol + " AS Created " +
                         "FROM " + table + " WHERE ID = ? LIMIT 1";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new Session(
                            rs.getInt("ID"),
                            rs.getString("Title"),
                            rs.getString("Description"),
                            rs.getString("Tags"),
                            rs.getString("Created")
                        );
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


  // testing here quick
    public static void insert(String title, String desc, String tags) {
        try (Connection c = DriverManager.getConnection(DB_URL)) {
            String table = resolveTableName(c);
            String dateCol = table.equals("StormingSessions") ? "CreationDate" : "CreatedDate";
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO " + table + " (Title, Description, Tags, " + dateCol + ") VALUES (?, ?, ?, datetime('now'))")) {
                ps.setString(1, title);
                ps.setString(2, desc);
                ps.setString(3, tags);
                ps.executeUpdate();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
//debug
    public static String dbPath() { return DB_PATH; }
    public static int count() {
        try (Connection c = DriverManager.getConnection(DB_URL)) {
            String table = resolveTableName(c);
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) AS n FROM " + table)) {
                return rs.next() ? rs.getInt("n") : 0;
            }
        } catch (Exception e) { return -1; }
    }
}
