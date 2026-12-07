package data_access;

import use_case.login.LoginTokenDataAccessInterface;
import use_case.logout.LogoutTokenDataAccessInterface;
import use_case.restore_session.RestoreSessionTokenDataAccessInterface;

/**
 * Stores the saved token in memory, for testing without touching the real preferences store.
 */
public class InMemoryTokenDataAccessObject implements LoginTokenDataAccessInterface,
        RestoreSessionTokenDataAccessInterface, LogoutTokenDataAccessInterface {
    private String token;

    /**
     * Creates a token store that starts with the given token saved.
     * @param token the token to start with
     */
    public InMemoryTokenDataAccessObject(String token) {
        this.token = token;
    }

    /**
     * Creates a token store with no saved token.
     */
    public InMemoryTokenDataAccessObject() {
        token = "";
    }

    /**
     * Save the token in memory, replacing any previously stored token.
     * @param token the token to save
     */
    @Override
    public void save(String token) {
        this.token = token;
    }

    @Override
    public void clear() {
        this.token = "";
    }

    /**
     * Returns the currently stored token.
     * @return the stored token, or an empty string if none has been saved
     */
    public String getToken() {
        return token;
    }
}
