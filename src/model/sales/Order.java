package model.sales;

import model.user.Cashier;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * Represents a customer order processed by a Cashier.
 * An Order contains multiple OrderEntries and tracks:
 * - Total amount (with 5% tax applied)
 * - Amount tendered by the customer
 * - Change to be returned
 *
 * An Order is only valid if it has at least one OrderEntry.
 * The 5% tax is included in the total computation.
 */
public class Order {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** Fixed tax rate applied to all orders: 5% */
    private static final double TAX_RATE = 0.05;

    private String orderId;
    private LocalDateTime timestamp;
    private Cashier cashier;
    private ArrayList<OrderEntry> orderEntries;
    private double amountTendered;
    private double changeGiven;

    /**
     * Constructs an Order.
     *
     * @param orderId   Unique order identifier
     * @param timestamp Date and time the order was placed
     * @param cashier   The Cashier who processed this order
     */
    public Order(String orderId, LocalDateTime timestamp, Cashier cashier) {
        this.orderId = orderId;
        this.timestamp = timestamp;
        this.cashier = cashier;
        this.orderEntries = new ArrayList<>();
        this.amountTendered = 0.0;
        this.changeGiven = 0.0;
    }

    /**
     * Computes the subtotal before tax.
     *
     * @return Sum of all OrderEntry subtotals
     */
    public double getSubtotal() {
    	double sum = 0;
    	
    	for(OrderEntry orderEntry: orderEntries) {
    		sum += orderEntry.getSubtotal();
    	}
    	
    	return sum;
    }

    /**
     * Computes the tax amount (5% of subtotal).
     *
     * @return Tax amount in Philippine Pesos
     */
    public double getTaxAmount() {
        return getSubtotal() * TAX_RATE;
    }

    /**
     * Computes the total amount including 5% tax.
     *
     * @return Total payable amount in Philippine Pesos
     */
    public double computeTotal() {
        return getSubtotal() + getTaxAmount();
    }

    /**
     * Sets the amount tendered and computes the change.
     *
     * @param amountTendered Cash provided by the customer
     * @throws IllegalArgumentException if tendered amount is less than total
     */
    public void setAmountTendered(double amountTendered) {
        if (amountTendered < computeTotal()) {
            throw new IllegalArgumentException("Tendered amount is insufficient.");
        }
        this.amountTendered = amountTendered;
        this.changeGiven = amountTendered - computeTotal();
    }

    /**
     * Checks whether the order is valid (has at least one entry and all items are available).
     *
     * @return true if order can be processed
     */
    public boolean isValid() {
        if (orderEntries.isEmpty()) return false;
        for (OrderEntry entry : orderEntries) {
            if (!entry.getProduct().isAvailable()) return false;
            if (!entry.getProduct().hasSufficientStock(entry.getQuantity())) return false;
        }
        return true;
    }

    /**
     * Adds an OrderEntry to this order.
     *
     * @param entry OrderEntry to add
     */
    public void addEntry(OrderEntry entry) {
        orderEntries.add(entry);
    }

    /**
     * Removes an OrderEntry from this order by product ID.
     *
     * @param productId ID of the product to remove from the order
     */
    public void removeEntry(String productId) {
        Iterator<OrderEntry> iterator = orderEntries.iterator();
        
        while(iterator.hasNext()) {
        	OrderEntry entry = iterator.next();
        	if(entry.getProduct().getItemId().equals(productId)) {
        		iterator.remove();
        	}
        }
    }

    /**
     * Returns a formatted timestamp string for receipt display.
     *
     * @return Formatted timestamp (yyyy-MM-dd HH:mm:ss)
     */
    public String getFormattedTimestamp() {
        return timestamp.format(FORMATTER);
    }

    // --- Getters ---

    public String getOrderId() { return orderId; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public Cashier getCashier() { return cashier; }
    public ArrayList<OrderEntry> getOrderEntries() { return orderEntries; }
    public double getAmountTendered() { return amountTendered; }
    public double getChangeGiven() { return changeGiven; }
    public static double getTaxRate() { return TAX_RATE; }

    @Override
    public String toString() {
        return "Order{orderId='" + orderId + "', cashier='" + cashier.getDisplayName()
                + "', total=₱" + String.format("%.2f", computeTotal())
                + ", entries=" + orderEntries.size() + "}";
    }
}
