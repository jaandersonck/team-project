package entity;

/**
 * Factory for creating User objects.
 */
public class UserFactory {

    /**
     * Creates a user from their profile info.
     * @param username the username
     * @param name the display name, or null if not public
     * @param email the user's email, or null if not public
     * @return the new user
     */
    public User create(String username, String name, String email) {
        return new User(username, name, email);
    }
}
