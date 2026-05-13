package model.inventory;

/**
 * Represents a raw/base material used to produce retail products.
 * Examples: Plain Shirt (₱100), Button Pin (₱8), Tote Bag (₱71),
 * Screen Printing cost (₱100), Glossy Pin Printing (₱5), Tote Bag Printing (₱100).
 *
 * Manager manually restocks base materials.
 * Manager manually converts base materials into sellable (retail) products.
 */
public class BaseMaterial extends Item {

    /** Unit label for display (e.g., "piece", "print job") */
    private String unit;

    /**
     * Constructs a BaseMaterial item.
     *
     * @param itemId          Unique identifier
     * @param name            Display name (e.g., "Plain Shirt")
     * @param category        Category (e.g., "Fabric", "Printing")
     * @param itemDescription Short description
     * @param unitCost        Cost per unit in Philippine Pesos
     * @param stockQuantity   Current stock quantity
     * @param unit            Unit label ("piece", "print job", etc.)
     */
    public BaseMaterial(String itemId, String name, String category, String itemDescription,
                        double unitCost, int stockQuantity, String unit) {
        super(itemId, name, category, itemDescription, unitCost, stockQuantity);
        this.unit = unit;
    }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    @Override
    public String toString() {
        return "BaseMaterial{id='" + itemId + "', name='" + name
                + "', cost=₱" + unitCost + ", stock=" + stockQuantity + " " + unit + "}";
    }
}
