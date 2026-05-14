package model.sales;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single cash transaction entry in the Balance/Cash Flow log.
 *
 * Transaction types:
 *   SALE       – cashier checkout; cash-in (balance increases)
 *   MANUAL_IN  – manager manual cash-in
 *   MANUAL_OUT – manager manual cash-out (balance decreases)
 *   RESTOCK    – auto cash-out when manager restocks a base material
 *   CONVERSION – auto cash-out when manager converts base materials to product
 */
public class Transaction {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String transactionId;
    private LocalDateTime timestamp;
    private TransactionType transactionType;
    private double amount;
    private String description;
    private String orderId; //linked order ID for SALE transactions, null for other types
    private double runningBalance; //running cash balance immediately after this transaction was applied

    /**
     * CONSTRUCTOR
     * transactionId - Unique sequential transaction identifier (e.g. TXN-001)
     * timestamp - Date/time the transaction was recorded
     * transactionType - Type of transaction
     * amount - Absolute value of the transaction (always positive)
     * description - Description shown in the cash-flow log
     * orderId - Linked Order ID for SALE type; null if other type
     * runningBalance - Cash balance after this transaction
     */
    public Transaction(String transactionId, LocalDateTime timestamp,
                       TransactionType transactionType, double amount,
                       String description, String orderId, double runningBalance) {
        this.transactionId   = transactionId;
        this.timestamp       = timestamp;
        this.transactionType = transactionType;
        this.amount          = amount;
        this.description     = description;
        this.orderId         = orderId;
        this.runningBalance  = runningBalance;
    }

    //returns true if transaction increases cash balance
    //only SALE and MANUAL_IN are cash in
    //MANUAL_OUT, RESTOCK, and CONVERSION are cash out
    public boolean isCashIn() {
        return transactionType == TransactionType.SALE
                || transactionType == TransactionType.MANUAL_IN;
    }

    //GETTERS
    public String getTransactionId() { return transactionId; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getFormattedTimestamp() { return timestamp.format(FORMATTER); }
    public TransactionType getType() { return transactionType; }
    public double getAmount() { return amount; }
    public String getDescription() { return description; }
    public String getOrderId() { return orderId; }
    public double getRunningBalance() { return runningBalance; }
    
    //SETTERS
    public void setRunningBalance(double runningBalance) { this.runningBalance = runningBalance; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return "Transaction{id='" + transactionId + "', type=" + transactionType
                + ", amount=₱" + String.format("%.2f", amount)
                + ", balance=₱" + String.format("%.2f", runningBalance)
                + ", time=" + getFormattedTimestamp() + "}";
    }
}
