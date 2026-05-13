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
 *
 * {@link #isCashIn()} returns {@code true} only for SALE and MANUAL_IN.
 * All other types are cash-out (balance decreases).
 */
public class Transaction {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String           transactionId;
    private LocalDateTime    timestamp;
    private TransactionType  transactionType;
    private double           amount;
    private String           description;
    /** Linked Order ID for SALE transactions; null for all other types. */
    private String           orderId;
    /** Running cash balance immediately after this transaction was applied. */
    private double           runningBalance;

    /**
     * Constructs a Transaction.
     *
     * @param transactionId  Unique, sequential transaction identifier (e.g. TXN-001)
     * @param timestamp      Date/time the transaction was recorded
     * @param transactionType Type of transaction (see {@link TransactionType})
     * @param amount         Absolute value of the transaction (always positive)
     * @param description    Human-readable description shown in the cash-flow log
     * @param orderId        Linked Order ID for SALE type; {@code null} otherwise
     * @param runningBalance Cash balance after this transaction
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

    /** Returns a human-readable timestamp (yyyy-MM-dd HH:mm:ss). */
    public String getFormattedTimestamp() {
        return timestamp.format(FORMATTER);
    }

    /**
     * Returns {@code true} if this transaction increases the cash balance.
     * Only {@code SALE} and {@code MANUAL_IN} are cash-in;
     * {@code MANUAL_OUT}, {@code RESTOCK}, and {@code CONVERSION} are cash-out.
     */
    public boolean isCashIn() {
        return transactionType == TransactionType.SALE
                || transactionType == TransactionType.MANUAL_IN;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String          getTransactionId() { return transactionId; }
    public LocalDateTime   getTimestamp()     { return timestamp; }
    public TransactionType getType()          { return transactionType; }
    public double          getAmount()        { return amount; }
    public String          getDescription()   { return description; }
    public String          getOrderId()       { return orderId; }
    public double          getRunningBalance(){ return runningBalance; }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setRunningBalance(double runningBalance) { this.runningBalance = runningBalance; }
    public void setDescription(String description)       { this.description = description; }

    @Override
    public String toString() {
        return "Transaction{id='" + transactionId + "', type=" + transactionType
                + ", amount=₱" + String.format("%.2f", amount)
                + ", balance=₱" + String.format("%.2f", runningBalance)
                + ", time=" + getFormattedTimestamp() + "}";
    }
}
