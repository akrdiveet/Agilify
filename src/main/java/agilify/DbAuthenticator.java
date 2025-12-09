package agilify;

// DbAuthenticator implements the Authenticator interface
// and delegates the actual DB query to DBHelper.

public class DbAuthenticator implements Authenticator {

    @Override
    public boolean validate(String username, String password) {
        // Check for null or blank inputs before calling DBHelper
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            return false;
        }

        // Use the reusable helper method for database validation
        return DBHelper.userExists(username, password);
    }

	@Override
	public String getUserRole(String username) {
		return DBHelper.getUserRole(username);
	}
}
