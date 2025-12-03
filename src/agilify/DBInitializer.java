package agilify;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;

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

    //Default user creation SQL
    private static final String DEFAULT_USER_CREATION =
            "INSERT OR IGNORE INTO Users (FirstName, LastName, UserName, Role, Password) VALUES " +
                    "('John', 'Smith', 'johnsmith', 'Stakeholder', 'Stake123')," +
                    "('Cody', 'Williams', 'codywilliams', 'Product Owner', 'Product123')," +
                    "('Hayley', 'Jones', 'hayleyjones', 'Developer', 'Dev123')," +
                    "('Sarah', 'Lee', 'sarahlee', 'Scrum Master', 'Scrum123');";

    //View Default users SQL
    private static final String VIEW_DEFAULT_USERS = "SELECT * FROM Users";

    //Storming session table creation SQL
    private static final String CREATE_STORMING_SESSION_TABLE =
            "CREATE TABLE IF NOT EXISTS StormingSessions (" +
                "ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "Title TEXT NOT NULL," +
                "Description TEXT NOT NULL," +
                "Tags TEXT," +
                "CreationDate DATETIME NOT NULL);";


    //User Story table creation SQL
    private static final String CREATE_USER_STORY_TABLE =
            "CREATE TABLE IF NOT EXISTS UserStories (" +
                    "ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "Title TEXT UNIQUE NOT NULL," +
                    "Description TEXT NOT NULL," +
                    "UserAcceptanceTest TEXT," +
                    "Priority TEXT," +
                    "BusinessValue INTEGER," +
                    "EffortLevel INTEGER," +
                    "Dependencies TEXT," +
                    "Tags TEXT," +
                    "Status TEXT);";
    
    private static final String ADD_LINKED_SESSIONS_COLUMN =
    		"ALTER TABLE UserStories ADD COLUMN LinkedSessions TEXT;";

    private static final String ADD_ASSIGNEE_COLUMN =
            "ALTER TABLE UserStories ADD COLUMN Assignee INTEGER;";

    //comments table creation SQL
    private static final String  CREATE_US_COMMENTS_TABLE=
    		"CREATE TABLE IF NOT EXISTS UsComments ( ID INTEGER PRIMARY KEY AUTOINCREMENT, "
    				+ "UserStoryID INTEGER NOT NULL, "
    				+ "UserID INTEGER NOT NULL,"
    				+ "Comment TEXT NOT NULL,"
    				+ "CreationDate DATETIME NOT NULL, "
    				+ "LastUpdatedDate Datetime,"
    				+ "FOREIGN KEY(UserStoryID) REFERENCES UserStories(ID), "
    				+ "FOREIGN KEY(UserID) REFERENCES Users(ID));";

    public static Connection connectToDb() throws Exception {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDB() {

        try (Connection conn = connectToDb()) {
            var stmt = conn.createStatement();
            stmt.execute(CREATE_USER_TABLE);
            System.out.println("Database initialized successfully!");


            //Execute default user SQL and display output message
            int rowsAffected = stmt.executeUpdate(DEFAULT_USER_CREATION);
            if (rowsAffected > 0) {
                System.out.println("Default users inserted successfully.");
            } else {
                System.out.println("Default users already exist. No action taken.");
            }

            //Execute storming session table SQL
            stmt.execute(CREATE_STORMING_SESSION_TABLE);
            System.out.println("Storming session table initialized successfully!");


            //Execute User Story table SQL
            stmt.execute(CREATE_USER_STORY_TABLE);
            System.out.println("User Story table initialized successfully!");

            boolean linkedSessionsExists = false;
            try( ResultSet rs = stmt.executeQuery("PRAGMA table_info(UserStories)")){
            	while (rs.next()) {
                	if ("LinkedSessions".equalsIgnoreCase((rs.getString("name")))) {
                		linkedSessionsExists = true;
                		break;
                	}
                }
            }
            
            if (!linkedSessionsExists)
            {
            	stmt.execute(ADD_LINKED_SESSIONS_COLUMN);
            }

            boolean assigneeColumnExists = false;
            try( ResultSet rs = stmt.executeQuery("PRAGMA table_info(UserStories)")){
                while (rs.next()) {
                    if ("Assignee".equalsIgnoreCase((rs.getString("name")))) {
                        assigneeColumnExists = true;
                        break;
                    }
                }
            }

            if (!assigneeColumnExists)
            {
                stmt.execute(ADD_ASSIGNEE_COLUMN);
            }

            stmt.execute(CREATE_US_COMMENTS_TABLE);
            System.out.println("User Story Comments table initialized successfully!");

            //Print all default users
            System.out.println("\n--- Printing all users ---");
            try (ResultSet rs = stmt.executeQuery(VIEW_DEFAULT_USERS)) {
                while (rs.next()) {
                    System.out.println(
                            "ID: " + rs.getInt("ID") +
                                    ", FirstName: " + rs.getString("FirstName") +
                                    ", LastName: " + rs.getString("LastName") +
                                    ", UserName: " + rs.getString("UserName") +
                                    ", Role: " + rs.getString("Role")
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
