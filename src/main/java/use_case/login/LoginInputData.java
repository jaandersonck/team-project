package use_case.login;

/**
 * The Input Data for the Login Use Case.
 */
public class LoginInputData {

    private final String token;
    private final boolean stayLoggedIn;

    /**
     * Creates the input data for a login attempt.
     * @param token the GitHub API token
     * @param stayLoggedIn whether the token should be saved for future sessions
     */
    public LoginInputData(String token, boolean stayLoggedIn) {
        this.token = token;
        this.stayLoggedIn = stayLoggedIn;
    }

    /**
     * Returns the token to log in with.
     * @return the token
     */
    public String getToken() {
        return token;
    }

    /**
     * Returns whether the user chose to stay logged in.
     * @return true if the token should be saved; false otherwise
     */
    public boolean isStayLoggedIn() {
        return stayLoggedIn;
    }
}
