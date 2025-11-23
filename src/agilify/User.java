package agilify;

public class User {
	private int id;
	private String username;
	private String role;
	
	public User(int id, String username, String role) {
		this.id = id;
		this.username = username;
		this.role = role;
	}
	
	public String getUserName() {
		return username;
	}
	
	public String getRole() {
		return role;
	}
	public int getId() {
        return id;
    }

}
