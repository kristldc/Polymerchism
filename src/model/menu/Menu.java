package model.menu;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Manages the list of all products offered.
 * Only accessible by the Manager for editing; Cashiers see products
 * as a read-only display in their dashboard.
 *
 * Handles automatic selling price recomputation when ingredient costs change.
 */
public class Menu {
    private ArrayList<Product> products; //list of all menu products (avail and unavail)

    /**
     * CONSRTUCTOR
     */
    public Menu() {
        this.products = new ArrayList<>();
    }

    //returns list of all products in menu
    public ArrayList<Product> getAllProducts() {
        return products;
    }

    //returns list of available products
    public ArrayList<Product> getAvailableProducts() {
    	ArrayList<Product> available = new ArrayList<>();
		
    	for(Product product: this.products) {
			if(product.isAvailable()) {
				available.add(product);
			}
		}
		
    	return available;
    }

    //finds items with specific type,
    //returns list of matching product
    public ArrayList<Product> getProductsByType(ProductType type) {
        ArrayList<Product> filteredProducts = new ArrayList<>();
        
        for(Product product: this.products) {
        	if(product.getProductType() == type) {
        		filteredProducts.add(product);
        	}
        }
        
        return filteredProducts;
    }

    //finds product by its ID, returns matching product or null if not found
    public Product findById(String productId) {
    	for(Product product: products) {
			if(product.getItemId().equals(productId)) {
				return product;
			}
		}
    	
		return null;
    }

    //adds new product to menu
    public void addMenuItem(Product product) {
        products.add(product);
    }

    //removes item from inventory by ID, returns true if item was found and removed, false otherwise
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

    //updates existing product in inventory, replaces product with matching ID with new item
    //returns true if product was found and updated, false otherwise
    public boolean editMenuItem(Product updatedProduct) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getItemId().equals(updatedProduct.getItemId())) {
                products.set(i, updatedProduct);
                return true;
            }
        }
        return false;
    }

    //returns total number of items in inventory
    public int getProductCount() {
        return products.size();
    }
}
