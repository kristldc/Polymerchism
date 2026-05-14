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

    private static final double TAX_RATE = 0.05; //fixed tax rate applied to all orders

    private String orderId;
    private LocalDateTime timestamp;
    private Cashier cashier;
    private ArrayList<OrderEntry> orderEntries;
    private double amountTendered;
    private double changeGiven;

    /**
     * CONSTRUCTOR
     * orderId - Unique order identifier
     * timestamp - Date and time the order was placed
     * cashier - Cashier who processed this order
     */
    public Order(String orderId, LocalDateTime timestamp, Cashier cashier) {
        this.orderId = orderId;
        this.timestamp = timestamp;
        this.cashier = cashier;
        this.orderEntries = new ArrayList<>();
        this.amountTendered = 0.0;
        this.changeGiven = 0.0;
    }

    //returns computed subtotal of all subtotal of order entries in order before tax
    public double getSubtotal() {
    	double sum = 0;
    	
    	for(OrderEntry orderEntry: orderEntries) {
    		sum += orderEntry.getSubtotal();
    	}
    	
    	return sum;
    }

    //returns computed tax amount of order in Pesos 
    public double getTaxAmount() {
        return getSubtotal() * TAX_RATE;
    }

    //returns computed total amount of order with 5% tax in Pesos
    public double computeTotal() {
        return getSubtotal() + getTaxAmount();
    }

    //returns true if order can be processed (has at least one entry and all items r avail), false otherwise
    public boolean isValid() {
        if (orderEntries.isEmpty()) return false;
        for (OrderEntry entry : orderEntries) {
            if (!entry.getProduct().isAvailable()) return false;
            if (!entry.getProduct().hasSufficientStock(entry.getQuantity())) return false;
        }
        return true;
    }

    //adds order entry to order
    public void addEntry(OrderEntry entry) {
        orderEntries.add(entry);
    }

    //removes order entry from order by product ID
    public void removeEntry(String productId) {
        Iterator<OrderEntry> iterator = orderEntries.iterator();
        
        while(iterator.hasNext()) {
        	OrderEntry entry = iterator.next();
        	if(entry.getProduct().getItemId().equals(productId)) {
        		iterator.remove();
        	}
        }
    }

    //GETTERS
    public String getOrderId() { return orderId; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getFormattedTimestamp() { return timestamp.format(FORMATTER); } //return formatted timestamp
    public Cashier getCashier() { return cashier; }
    public ArrayList<OrderEntry> getOrderEntries() { return orderEntries; }
    public double getAmountTendered() { return amountTendered; }
    public double getChangeGiven() { return changeGiven; }
    public static double getTaxRate() { return TAX_RATE; }

    //SETTERS
    //sets amount tendered and computes change, throws exception if tendered amount is less than total
    public void setAmountTendered(double amountTendered) {
        if (amountTendered < this.computeTotal()) {
            throw new IllegalArgumentException("Tendered amount is insufficient.");
        }
        this.amountTendered = amountTendered;
        this.changeGiven = amountTendered - computeTotal();
    }

    @Override
    public String toString() {
        return "Order{orderId='" + orderId + "', cashier='" + cashier.getDisplayName()
                + "', total=₱" + String.format("%.2f", computeTotal())
                + ", entries=" + orderEntries.size() + "}";
    }
}
