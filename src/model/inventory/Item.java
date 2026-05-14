package model.inventory;

/**
 * Abstract base class for all items tracked in the inventory.
 * Subclasses include BaseMaterial and Product.
 */
public abstract class Item {
	//quantity of item considered as low stock
    protected static final int LOW_STOCK_THRESHOLD = 10;

    protected String itemId;
    protected String name;
    protected String category;
    protected String itemDescription;
    protected double unitCost;
    protected int stockQuantity;

    /**
     * CONSTRUCTOR
     * itemId - Unique identifier
     * name - Display name
     * category - Category (e.g. "Shirt", "Pin", "Tote Bag")
     * itemDescription - Short description
     * unitCost - Cost per unit in Pesos
     * stockQuantity - Current stock quantity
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

    //returns true if item is low stock, false otherwise
    public boolean isLowStock() {
        return stockQuantity < LOW_STOCK_THRESHOLD;
    }

    //deducts specified quantity from stock, throws exception if quantity is negative or exceeds availabe stock
    public void deductStock(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Cannot deduct negative quantity.");
        }
        if (quantity > stockQuantity) {
            throw new IllegalArgumentException("Insufficient stock. Available: " + stockQuantity);
        }
        this.stockQuantity -= quantity;
    }

    //adds specified quantity to stock, throws exception if quantity is negative
    public void addStock(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Cannot add negative quantity.");
        }
        this.stockQuantity += quantity;
    }

    //GETTERS
    public String getItemId() { return itemId; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getItemDescription() { return itemDescription; }
    public double getUnitCost() { return unitCost; }
    public int getStockQuantity() { return stockQuantity; }

    //SETTERS
    public void setName(String name) { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setItemDescription(String itemDescription) { this.itemDescription = itemDescription; }
    public void setUnitCost(double unitCost) { this.unitCost = unitCost; }

    //directly sets stock quantity, throws exception if quantity is negative
    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) throw new IllegalArgumentException("Stock quantity cannot be negative.");
        this.stockQuantity = stockQuantity;
    }

    @Override
    public String toString() {
        return "Item{itemId='" + itemId + "', name='" + name + "', stock=" + stockQuantity + "}";
    }
}
