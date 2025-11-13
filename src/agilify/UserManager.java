package agilify;

public class UserManager {
	private static UserManager instance;
	private User loggedUser;
	
	private UserManager(){}
	
	public static UserManager getInstance() {
		if (instance == null) {
			instance = new UserManager();
		}
		return instance;
	}
	
	public void login(User user) {
		this.loggedUser = user;
	}
	
	public User getLoggedUser() {
		return loggedUser;
	}
	
	public void logout() {
		this.loggedUser = null;
	}
}
