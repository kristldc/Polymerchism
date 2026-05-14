package model.menu;

import model.inventory.Item;
import model.inventory.MaterialRequirement;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a sellable product in menu.
 * Products are composed of one or more base materials, and their
 * selling price is automatically computed from ingredient costs
 * plus a profit percentage.
 *
 * Selling Price = Base Cost × (1 + profitPercentage / 100)
 * If any ingredient's cost changes, the system recalculates the selling price.
 */
public class Product extends Item {
    private String theme;
    private ProductType productType;
    private ItemSize size;
    private String imagePath;
    private boolean isAvailable;
    private double profitPercentage;
    private List<MaterialRequirement> materialsNeeded; //list of base materials and required quantites to make product

    /**
     * CONSTRUCTOR
     * itemId - Unique identifier
     * name - Display name
     * category - Category (e.g., "Shirt", "Tote Bag", "Pin")
     * itemDescription - Short description for display
     * stockQuantity - Current number of products in stock
     * theme - OOP theme of the design
     * productType - ProductType enum (SHIRT, TOTE_BAG, PIN)
     * size - ItemSize enum (SMALL/MEDIUM/LARGE/N_A)
     * imagePath - Relative path to product image
     * isAvailable - Whether this product can currently be sold
     * profitPercentage - Profit markup percentage (e.g., 20.0 for 20%)
     */
    public Product(String itemId, String name, String category, String itemDescription,
                   int stockQuantity, String theme, ProductType productType,
                   ItemSize size, String imagePath, boolean isAvailable, double profitPercentage) {
        //unitCost computed dynamically from materials, so pass 0.0 for now
        super(itemId, name, category, itemDescription, 0.0, stockQuantity);
        this.theme = theme;
        this.productType = productType;
        this.size = size;
        this.imagePath = imagePath;
        this.isAvailable = isAvailable;
        this.profitPercentage = profitPercentage;
        this.materialsNeeded = new ArrayList<>();
    }

    //returns computed total base cost of product based on ingredients cost
    public double computeBaseCost() {
        double total = 0.0;
        
        for (MaterialRequirement req : materialsNeeded) {
            total += req.getTotalCost();
        }
        
        return total;
    }

    //returns computed selling price in Pesos
    public double computeSellingPrice() {
        return computeBaseCost() * (1 + profitPercentage / 100.0);
    }

    //returns true if stock has enough quantity, false otherwise
    public boolean hasSufficientStock(int requestedQuantity) {
        return stockQuantity >= requestedQuantity;
    }

    //adds material requirement to product's recipe
    public void addMaterialRequirement(MaterialRequirement req) {
        materialsNeeded.add(req);
    }

    //GETTERS
    public String getTheme() { return theme; }
    public ProductType getProductType() { return productType; }
    public ItemSize getSize() { return size; }
    public String getImagePath() { return imagePath; }
    public boolean isAvailable() { return isAvailable; }
    public double getProfitPercentage() { return profitPercentage; }
    public List<MaterialRequirement> getMaterialsNeeded() { return materialsNeeded; }

    //SETTERS
    public void setTheme(String theme) { this.theme = theme; }
    public void setProductType(ProductType productType) { this.productType = productType; }
    public void setSize(ItemSize size) { this.size = size; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public void setProfitPercentage(double profitPercentage) { this.profitPercentage = profitPercentage; }
    public void setMaterialsNeeded(List<MaterialRequirement> materialsNeeded) { this.materialsNeeded = materialsNeeded; }
    public void setAvailability(boolean available) { this.isAvailable = available; }

    @Override
    public String toString() {
        return "Product{id='" + itemId + "', name='" + name
                + "', theme='" + theme + "', size=" + size
                + "', type=" + productType
                + ", price=₱" + String.format("%.2f", computeSellingPrice())
                + ", stock=" + stockQuantity + ", available=" + isAvailable + "}";
    }
}
