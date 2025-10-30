package agilify;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBInitializer {
	private static final String DB_URL = "jdbc:sqlite:app.db";
	private static final String CREATE_USER_TABLE = "CREATE TABLE IF NOT EXISTS Users (\n"
			+ "    ID INTEGER PRIMARY KEY AUTOINCREMENT,"
			+ "    FirstName TEXT NOT NULL,"
			+ "    LastName TEXT NOT NULL,"
			+ "    UserName TEXT UNIQUE NOT NULL,"
			+ "    Role TEXT NOT NULL,"
			+ "    Password TEXT NOT NULL"
			+ ");";
	
	
    public static Connection connectToDb() throws Exception {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDB() {
        try (Connection conn = connectToDb()) {
            var stmt = conn.createStatement();
            stmt.execute(CREATE_USER_TABLE);
            System.out.println("Database initialized successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
