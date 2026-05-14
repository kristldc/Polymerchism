package model.user;

/**
 * Represents a Manager user in the Polymerchism system.
 * Managers have full read and write access to all modules:
 * Sales Management, Inventory Management, Menu Management,
 * and Cash Transaction Management.
 */
public class Manager extends User {

    /**
     * Constructs a Manager with all required fields.
     *
     * @param userId      Unique identifier for the manager
     * @param username    Login username
     * @param password    Login password
     * @param displayName Name shown in greetings/UI
     */
    public Manager(String userId, String username, String password, String displayName) {
        super(userId, username, password, displayName, UserRole.MANAGER);
    }

    @Override
    public String toString() {
        return "Manager{userId='" + userId + "', username='" + username + "', displayName='" + displayName + "'}";
    }
}
