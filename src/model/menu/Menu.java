package model.menu;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

import model.inventory.Item;

/**
 * Manages the list of all products offered by Polymerchism.
 * Only accessible by the Manager for editing; Cashiers see products
 * as a read-only display in their dashboard.
 *
 * Handles automatic selling price recomputation when ingredient costs change.
 */
public class Menu {

    /** Complete list of all menu products (available and unavailable) */
    private ArrayList<Product> products;

    /**
     * Constructs an empty Menu.
     */
    public Menu() {
        this.products = new ArrayList<>();
    }

    /**
     * Returns all products in the menu regardless of availability.
     *
     * @return Full product list
     */
    public ArrayList<Product> getAllProducts() {
        return products;
    }

    /**
     * Returns only products that are currently marked as available for sale.
     *
     * @return List of available products
     */
    public ArrayList<Product> getAvailableProducts() {
    	ArrayList<Product> available = new ArrayList<>();
		
    	for(Product product: this.products) {
			if(product.isAvailable()) {
				available.add(product);
			}
		}
		
    	return available;
    }

    /**
     * Returns products filtered by product type.
     *
     * @param type ProductType to filter by (SHIRT, TOTE_BAG, PIN)
     * @return List of matching products
     */
    public List<Product> getProductsByType(ProductType type) {
        ArrayList<Product> filteredProducts = new ArrayList<>();
        
        for(Product product: this.products) {
        	if(product.getProductType() == type) {
        		filteredProducts.add(product);
        	}
        }
        
        return filteredProducts;
    }

    /**
     * Finds a product by its unique ID.
     *
     * @param productId The ID to search for
     * @return Matching Product or null
     */
    public Product findById(String productId) {
    	for(Product product: products) {
			if(product.getItemId().equals(productId)) {
				return product;
			}
		}
    	
		return null;
    }

    /**
     * Adds a new product to the menu.
     *
     * @param product Product to add
     */
    public void addMenuItem(Product product) {
        products.add(product);
    }

    /**
     * Removes a product from the menu by its ID.
     *
     * @param productId ID of the product to remove
     * @return true if product was found and removed
     */
    public boolean removeMenuItem(String productId) {
    	Iterator<Product> iterator = this.products.iterator();
        
        while(iterator.hasNext()) {
        	Product product = iterator.next();
        	if(product.getItemId().equals(productId)) {
        		iterator.remove();
        		return true;
        	}
        }
        
        return false;
    }

    /**
     * Replaces an existing product in the menu with updated data.
     *
     * @param updatedProduct Product with updated fields (must have matching itemId)
     * @return true if found and replaced, false otherwise
     */
    public boolean editMenuItem(Product updatedProduct) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getItemId().equals(updatedProduct.getItemId())) {
                products.set(i, updatedProduct);
                return true;
            }
        }
        return false;
    }

    /**
     * Recomputes selling prices for all products based on current ingredient costs.
     * This is called when a base material's unit cost is updated by the Manager.
     * Products are not modified here (computeSellingPrice() is dynamic),
     * but this method can be used to trigger UI refresh.
     *
     * @return List of all products with their current computed selling prices
     */
    public List<Product> computePriceOfAllProducts() {
        return new ArrayList<>(products);
    }

    /**
     * Returns the total number of products in the menu.
     *
     * @return Product count
     */
    public int getProductCount() {
        return products.size();
    }
}
