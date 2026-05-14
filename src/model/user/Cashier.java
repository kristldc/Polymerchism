package model.user;

/**
 * Represents a Cashier user in the Polymerchism system.
 * Cashiers have limited access focused on operational tasks:
 * - Manage Sales (record orders, process checkouts)
 * - Read-only access to Inventory (via dashboard alert panel)
 * - Indirect cash transaction updates through sales
 */
public class Cashier extends User {

    /**
     * Constructs a Cashier with all required fields.
     *
     * @param userId      Unique identifier for the cashier
     * @param username    Login username
     * @param password    Login password
     * @param displayName Name shown in greetings/UI
     */
    public Cashier(String userId, String username, String password, String displayName) {
        super(userId, username, password, displayName, UserRole.CASHIER);
    }

    @Override
    public String toString() {
        return "Cashier{userId='" + userId + "', username='" + username + "', displayName='" + displayName + "'}";
    }
}
