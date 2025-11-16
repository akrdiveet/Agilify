package agilify;

public interface Authenticator {
    boolean validate(String username, String password);

	String getUserRole(String username);
}