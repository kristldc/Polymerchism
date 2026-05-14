package model.user;

/**
 * Abstract base class for all users.
 */
public abstract class User {
    protected String userId;
    protected String username;
    protected String password;
    protected String displayName;
    protected UserRole role;

    /**
     * CONSTRUCTOR
     * userId - Unique identifier for user
     * username - Login username
     * password - Login password
     * displayName - Name shown in greetings/UI
     * role - UserRole enum value (MANAGER or CASHIER)
     */
    public User(String userId, String username, String password, String displayName, UserRole role) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.displayName = displayName;
        this.role = role;
    }

    //returns true if inputed password matches password of user, false otherwise
    public boolean checkPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }
    
    //GETTERS
    public UserRole getRole() { return role; }
    public String getDisplayName() { return displayName; }
    public String getUsername() { return username; }
    public String getUserId() { return userId; }
    public String getPassword() { return password; }
    
    //SETTERS
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public void setPassword(String password) { this.password = password; }
    public void setUsername(String username) { this.username = username; }

    @Override
    public String toString() {
        return "User{userId='" + userId + "', username='" + username + "', role=" + role + "}";
    }
}
