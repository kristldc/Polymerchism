package model.user;

/**
 * Enum representing the two user roles.
 * MANAGER has full read/write access to all modules.
 * CASHIER has limited access focused on sales and cash transactions.
 */
public enum UserRole {
    MANAGER,
    CASHIER
}
