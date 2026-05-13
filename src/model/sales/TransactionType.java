package model.sales;

/**
 * Enum representing the three types of cash transactions in the system.
 *
 * SALE        - Generated automatically when a cashier completes an order checkout.
 * MANUAL_IN   - Manually recorded cash inflow (e.g., restocking payment received, other income).
 * MANUAL_OUT  - Manually recorded cash outflow (e.g., manager purchasing supplies).
 */
public enum TransactionType {
    SALE,
    MANUAL_IN,
    MANUAL_OUT,
    RESTOCK,       // Auto-recorded when manager restocks base materials (cash out)
    CONVERSION     // Auto-recorded when manager converts base materials to products (cash out)
}