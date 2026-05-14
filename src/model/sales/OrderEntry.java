package model.sales;

import model.menu.Product;

/**
 * Represents a single line item in an Order.
 * Each OrderEntry records a Product, the quantity ordered,
 * and the unit price at the time of the order.
 */
public class OrderEntry {
    private Product product;
    private int quantity;
    private double unitPrice; //price per unit at time entry was created

    /**
     * CONSTRUCTOR
     * product - Product being ordered
     * quantity - Number of units ordered
     * unitPrice - Price per unit at time of order
     */
    public OrderEntry(Product product, int quantity, double unitPrice) {
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    //returns computed subtotal for this entry in Pesos
    public double getSubtotal() {
        return unitPrice * quantity;
    }

    //GETTERS
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }

    //SETTERS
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
