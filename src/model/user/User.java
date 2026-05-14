package model.user;

/**
 * Abstract base class for all users in the Polymerchism system.
 * Provides common attributes and authentication behavior shared
 * between Manager and Cashier roles.
 */
public abstract class User {

    protected String userId;
    protected String username;
    protected String password;
    protected String displayName;
    protected UserRole role;

    /**
     * Constructs a User with all required fields.
     *
     * @param userId      Unique identifier for the user
     * @param username    Login username
     * @param password    Login password
     * @param displayName Name shown in greetings/UI
     * @param role        UserRole enum value (MANAGER or CASHIER)
     */
    public User(String userId, String username, String password, String displayName, UserRole role) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.displayName = displayName;
        this.role = role;
    }

    /**
     * Returns the user's role (MANAGER or CASHIER).
     *
     * @return UserRole enum value
     */
    public UserRole getRole() {
        return role;
    }

    /**
     * Returns the display name of the user (shown in greetings).
     *
     * @return Display name string
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the username used for login.
     *
     * @return Username string
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the unique user ID.
     *
     * @return User ID string
     */
    public String getUserId() {
        return userId;
    }

    /**
     * Verifies whether the provided password matches this user's password.
     *
     * @param inputPassword The password to check
     * @return true if the password matches, false otherwise
     */
    public boolean checkPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    /**
     * Sets a new display name for the user.
     *
     * @param displayName New display name
     */
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Sets a new password for the user.
     *
     * @param password New password
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Returns the stored password. Used by PersistenceHandler for serialization.
     * @return Password string
     */
    public String getPassword() { return password; }

    /**
     * Sets a new username for the user.
     *
     * @param username New username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String toString() {
        return "User{userId='" + userId + "', username='" + username + "', role=" + role + "}";
    }
}
