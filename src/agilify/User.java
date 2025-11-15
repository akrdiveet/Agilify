package agilify;

public class User {
	private String username;
	private String role;
	
	public User(String username, String role) {
		this.username = username;
		this.role = role;
	}
	
	public String getUserName() {
		return username;
	}
	
	public String getRole() {
		return role;
	}

}
