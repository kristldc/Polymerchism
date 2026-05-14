package model.user;

/**
 * Represents a Manager user.
 * Managers have full read and write access to all modules:
 * Sales Management, Inventory Management, Menu Management,
 * and Cash Transaction Management.
 */
public class Manager extends User {

    /**
     * CONSTRUCTOR
     * userId - Unique identifier for the manager
     * username - Login username
     * password - Login password
     * displayName - Name shown in greetings/UI
     */
    public Manager(String userId, String username, String password, String displayName) {
        super(userId, username, password, displayName, UserRole.MANAGER);
    }

    @Override
    public String toString() {
        return "Manager{userId='" + userId + "', username='" + username + "', displayName='" + displayName + "'}";
    }
}
