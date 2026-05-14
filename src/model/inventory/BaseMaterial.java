package model.inventory;

/**
 * Represents a raw/base material used to produce retail products.
 *
 * Manager manually restocks base materials.
 * Manager manually converts base materials into sellable products.
 */
public class BaseMaterial extends Item {
    private String unit; // e.g. "piece", "print job"

    /**
     * CONSTRUCTOR
     * itemId - Unique identifier
     * name - Display name
     * category - Category (e.g. "Shirt", "Pin", "Tote Bag")
     * itemDescription - Short description
     * unitCost - Cost per unit in Pesos
     * stockQuantity - Current stock quantity
     * unit - Unit label (e.g. "piece", "print job")
     */
    public BaseMaterial(String itemId, String name, String category, String itemDescription,
                        double unitCost, int stockQuantity, String unit) {
        super(itemId, name, category, itemDescription, unitCost, stockQuantity);
        this.unit = unit;
    }

    //GETTER METHODS
    public String getUnit() { return unit; }
    
    //SETTER METHODS
    public void setUnit(String unit) { this.unit = unit; }

    @Override
    public String toString() {
        return "BaseMaterial{id='" + itemId + "', name='" + name
                + "', cost=₱" + unitCost + ", stock=" + stockQuantity + " " + unit + "}";
    }
}
