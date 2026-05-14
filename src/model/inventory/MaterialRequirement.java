package model.inventory;

/**
 * Represents a single raw material requirement for producing a retail product.
 * Links a BaseMaterial to a required quantity needed per product unit.
 */
public class MaterialRequirement {
    private BaseMaterial baseMaterial;
    private int requiredQuantity;

    /**
     * CONSTRUCTOR
     * baseMaterial - required base material
     * requiredQuantity - required units of material needed per product
     */
    public MaterialRequirement(BaseMaterial baseMaterial, int requiredQuantity) {
        this.baseMaterial = baseMaterial;
        this.requiredQuantity = requiredQuantity;
    }

    //returns total cost of material requirement
    public double getTotalCost() {
        return baseMaterial.getUnitCost() * requiredQuantity;
    }

    //GETTERS
    public BaseMaterial getBaseMaterial() { return baseMaterial; }
    public int getRequiredQuantity() { return requiredQuantity; }
    
    //SETTERS
    public void setBaseMaterial(BaseMaterial baseMaterial) { this.baseMaterial = baseMaterial; }
    public void setRequiredQuantity(int requiredQuantity) { this.requiredQuantity = requiredQuantity; }

    @Override
    public String toString() {
        return "MaterialRequirement{material='" + baseMaterial.getName()
                + "', qty=" + requiredQuantity + "}";
    }
}
