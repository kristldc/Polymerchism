package model.menu;

import model.inventory.Item;
import model.inventory.MaterialRequirement;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a sellable product in the Polymerchism menu.
 * Products are composed of one or more base materials, and their
 * selling price is automatically computed from ingredient costs
 * plus a profit percentage.
 *
 * Selling Price = Base Cost × (1 + profitPercentage / 100)
 *
 * All products share the same profit percentage (default 20%, configurable per item).
 * If any ingredient's cost changes, the system recalculates the selling price.
 */
public class Product extends Item {

    /** OOP theme/design of the product (e.g., "Abstraction", "Encapsulation", "Inheritance") */
    private String theme;

    /** Type of product (SHIRT, TOTE_BAG, or PIN) */
    private ProductType productType;

    /** Size of the product (SMALL, MEDIUM, LARGE, or N_A for tote bags and pins) */
    private ItemSize size;

    /** Path to the product image resource (placeholder until actual images are added) */
    private String imagePath;

    /** Whether this product is currently available for sale */
    private boolean isAvailable;

    /** The profit margin percentage applied on top of base cost. Default: 20% */
    private double profitPercentage;

    /** List of base materials and their required quantities to make this product */
    private List<MaterialRequirement> materialsNeeded;

    /**
     * Constructs a Product.
     *
     * @param itemId           Unique identifier
     * @param name             Display name (e.g., "Abstraction Tee - Small")
     * @param category         Category string (e.g., "Shirt", "Tote Bag", "Pin")
     * @param itemDescription  Short description for display
     * @param stockQuantity    Current number of finished products in stock
     * @param theme            OOP theme of the design
     * @param productType      ProductType enum (SHIRT, TOTE_BAG, PIN)
     * @param size             ItemSize enum (SMALL/MEDIUM/LARGE/N_A)
     * @param imagePath        Relative path to product image
     * @param isAvailable      Whether this product can currently be sold
     * @param profitPercentage Profit markup percentage (e.g., 20.0 for 20%)
     */
    public Product(String itemId, String name, String category, String itemDescription,
                   int stockQuantity, String theme, ProductType productType,
                   ItemSize size, String imagePath, boolean isAvailable, double profitPercentage) {
        // unitCost is computed dynamically from materials, so pass 0.0 for now
        super(itemId, name, category, itemDescription, 0.0, stockQuantity);
        this.theme = theme;
        this.productType = productType;
        this.size = size;
        this.imagePath = imagePath;
        this.isAvailable = isAvailable;
        this.profitPercentage = profitPercentage;
        this.materialsNeeded = new ArrayList<>();
    }

    /**
     * Computes the total base (ingredient) cost of this product.
     * Sum of (unit cost × required quantity) for all materials.
     *
     * @return Total base cost in Philippine Pesos
     */
    public double computeBaseCost() {
        double total = 0.0;
        for (MaterialRequirement req : materialsNeeded) {
            total += req.getTotalCost();
        }
        return total;
    }

    /**
     * Computes the selling price based on base cost and profit percentage.
     * Formula: baseCost × (1 + profitPercentage / 100)
     *
     * @return Computed selling price in Philippine Pesos
     */
    public double computeSellingPrice() {
        return computeBaseCost() * (1 + profitPercentage / 100.0);
    }

    /**
     * Checks whether this product has sufficient stock to fulfill a given quantity.
     *
     * @param requestedQuantity Quantity requested
     * @return true if stock can accommodate the request
     */
    public boolean hasSufficientStock(int requestedQuantity) {
        return stockQuantity >= requestedQuantity;
    }

    /**
     * Sets this product's availability status.
     *
     * @param available true if product can be sold, false otherwise
     */
    public void setAvailability(boolean available) {
        this.isAvailable = available;
    }

    /**
     * Adds a material requirement to this product's recipe.
     *
     * @param req MaterialRequirement to add
     */
    public void addMaterialRequirement(MaterialRequirement req) {
        materialsNeeded.add(req);
    }

    // --- Getters ---

    public String getTheme() { return theme; }
    public ProductType getProductType() { return productType; }
    public ItemSize getSize() { return size; }
    public String getImagePath() { return imagePath; }
    public boolean isAvailable() { return isAvailable; }
    public double getProfitPercentage() { return profitPercentage; }
    public List<MaterialRequirement> getMaterialsNeeded() { return materialsNeeded; }

    // --- Setters ---

    public void setTheme(String theme) { this.theme = theme; }
    public void setProductType(ProductType productType) { this.productType = productType; }
    public void setSize(ItemSize size) { this.size = size; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public void setProfitPercentage(double profitPercentage) { this.profitPercentage = profitPercentage; }
    public void setMaterialsNeeded(List<MaterialRequirement> materialsNeeded) { this.materialsNeeded = materialsNeeded; }

    @Override
    public String toString() {
        return "Product{id='" + itemId + "', name='" + name
                + "', theme='" + theme + "', size=" + size
                + "', type=" + productType
                + ", price=₱" + String.format("%.2f", computeSellingPrice())
                + ", stock=" + stockQuantity + ", available=" + isAvailable + "}";
    }
}
