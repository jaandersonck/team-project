package entity;

/**
 * An entity representing a GitHub user.
 */
public class User {

    private final String username;
    private final String name;
    private final String email;

    /**
     * Creates a new user given profile info.
     * @param username the username
     * @param name the display name
     * @param email the user's email
     */
    public User(String username, String name, String email) {
        this.username = username;
        this.name = name;
        this.email = email;
    }
    
    /**
     * Returns the user's GitHub username.
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the user's display name.
     * @return the name, or null if not public
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the user's email.
     * @return the email, or null if not public
     */
    public String getEmail() {
        return email;
    }

}
