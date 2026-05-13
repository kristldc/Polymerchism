package model.sales;

import model.menu.Product;

/**
 * Represents a single line item in an Order.
 * Each OrderEntry records a Product, the quantity ordered,
 * and the unit price at the time of the order (snapshot pricing).
 */
public class OrderEntry {

    private Product product;
    private int quantity;

    /** Price per unit at the time this entry was created (snapshot, not recalculated) */
    private double unitPrice;

    /**
     * Constructs an OrderEntry.
     *
     * @param product   The product being ordered
     * @param quantity  Number of units ordered
     * @param unitPrice Price per unit at time of order
     */
    public OrderEntry(Product product, int quantity, double unitPrice) {
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    /**
     * Computes the subtotal for this entry (unitPrice × quantity).
     *
     * @return Subtotal in Philippine Pesos
     */
    public double getSubtotal() {
        return unitPrice * quantity;
    }

    // --- Getters ---

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }

    // --- Setters ---

    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    @Override
    public String toString() {
        return "OrderEntry{product='" + product.getName()
                + "', qty=" + quantity
                + ", unitPrice=₱" + String.format("%.2f", unitPrice)
                + ", subtotal=₱" + String.format("%.2f", getSubtotal()) + "}";
    }
}
