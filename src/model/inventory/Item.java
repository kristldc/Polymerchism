package model.inventory;

/**
 * Abstract base class for all items tracked in the Polymerchism inventory.
 * Subclasses include BaseMaterial (raw materials like plain shirts, pins, ink)
 * and Product (sellable items in the menu).
 *
 * Low stock threshold is defined as less than 10 units.
 */
public abstract class Item {

    /** The threshold below which an item is considered low stock */
    protected static final int LOW_STOCK_THRESHOLD = 10;

    protected String itemId;
    protected String name;
    protected String category;
    protected String itemDescription;
    protected double unitCost;
    protected int stockQuantity;

    /**
     * Constructs an Item with all required fields.
     *
     * @param itemId          Unique identifier for the item
     * @param name            Display name of the item
     * @param category        Category string (e.g., "Base Material", "Retail")
     * @param itemDescription Short description of the item
     * @param unitCost        Cost per unit in Philippine Pesos
     * @param stockQuantity   Initial stock quantity
     */
    public Item(String itemId, String name, String category, String itemDescription,
                double unitCost, int stockQuantity) {
        this.itemId = itemId;
        this.name = name;
        this.category = category;
        this.itemDescription = itemDescription;
        this.unitCost = unitCost;
        this.stockQuantity = stockQuantity;
    }

    /**
     * Checks whether this item's stock quantity is below the low stock threshold.
     *
     * @return true if stock is below threshold, false otherwise
     */
    public boolean isLowStock() {
        return stockQuantity < LOW_STOCK_THRESHOLD;
    }

    /**
     * Deducts a specified quantity from stock.
     *
     * @param quantity Amount to deduct
     * @throws IllegalArgumentException if quantity is negative or exceeds available stock
     */
    public void deductStock(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Cannot deduct negative quantity.");
        }
        if (quantity > stockQuantity) {
            throw new IllegalArgumentException("Insufficient stock. Available: " + stockQuantity);
        }
        this.stockQuantity -= quantity;
    }

    /**
     * Adds a specified quantity to stock.
     *
     * @param quantity Amount to add
     * @throws IllegalArgumentException if quantity is negative
     */
    public void addStock(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Cannot add negative quantity.");
        }
        this.stockQuantity += quantity;
    }

    // --- Getters ---

    public String getItemId() { return itemId; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getItemDescription() { return itemDescription; }
    public double getUnitCost() { return unitCost; }
    public int getStockQuantity() { return stockQuantity; }

    // --- Setters ---

    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setItemDescription(String itemDescription) { this.itemDescription = itemDescription; }
    public void setUnitCost(double unitCost) { this.unitCost = unitCost; }

    /**
     * Directly sets the stock quantity. Use addStock() / deductStock() for
     * incremental changes; this setter is for bulk restores (e.g., edit dialog).
     *
     * @param stockQuantity New stock quantity (must be >= 0)
     */
    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) throw new IllegalArgumentException("Stock quantity cannot be negative.");
        this.stockQuantity = stockQuantity;
    }

    @Override
    public String toString() {
        return "Item{itemId='" + itemId + "', name='" + name + "', stock=" + stockQuantity + "}";
    }
}
