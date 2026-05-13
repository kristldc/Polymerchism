package model.inventory;

/**
 * Represents a single raw material requirement for producing a retail product.
 * Links a BaseMaterial to a required quantity needed per product unit.
 *
 * Used by Product to track which base materials are consumed when
 * a sale is made or when the manager converts base materials to retail products.
 */
public class MaterialRequirement {

    private BaseMaterial baseMaterial;
    private int requiredQuantity;

    /**
     * Constructs a MaterialRequirement.
     *
     * @param baseMaterial     The base material required
     * @param requiredQuantity How many units of this material are needed per product
     */
    public MaterialRequirement(BaseMaterial baseMaterial, int requiredQuantity) {
        this.baseMaterial = baseMaterial;
        this.requiredQuantity = requiredQuantity;
    }

    /**
     * Returns the total cost contribution of this material requirement.
     *
     * @return unitCost of the material × requiredQuantity
     */
    public double getTotalCost() {
        return baseMaterial.getUnitCost() * requiredQuantity;
    }

    public BaseMaterial getBaseMaterial() { return baseMaterial; }
    public int getRequiredQuantity() { return requiredQuantity; }
    public void setBaseMaterial(BaseMaterial baseMaterial) { this.baseMaterial = baseMaterial; }
    public void setRequiredQuantity(int requiredQuantity) { this.requiredQuantity = requiredQuantity; }

    @Override
    public String toString() {
        return "MaterialRequirement{material='" + baseMaterial.getName()
                + "', qty=" + requiredQuantity + "}";
    }
}
