package model.inventory;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Manages all items in the Polymerchism inventory system.
 * Holds both BaseMaterial items (raw inputs) and Product items (sellable).
 * Provides search, filter, CRUD, and low-stock querying operations.
 *
 * Note: Product class is in model.menu but referenced here via Item base class.
 */
public class Inventory {

    /** Master list of all inventory items (both base materials and retail products) */
    private ArrayList<Item> allItems;

    /**
     * Constructs an empty Inventory.
     */
    public Inventory() {
        this.allItems = new ArrayList<>();
    }

    /**
     * Returns all items in inventory (base materials + retail products).
     *
     * @return Full list of items
     */
    public ArrayList<Item> getAllItems() {
        return allItems;
    }

    /**
     * Returns only BaseMaterial items from the inventory.
     *
     * @return List of BaseMaterial items
     */
    public List<BaseMaterial> getBaseMaterials() {
    	ArrayList<BaseMaterial> baseMaterialList = new ArrayList<>();

		for(Item item: allItems) {
			if(item instanceof BaseMaterial) {
				baseMaterialList.add((BaseMaterial) item);
			}
		}

		return baseMaterialList;
    }

    /**
     * Returns all items that are currently low stock (below threshold).
     *
     * @return List of low-stock items
     */
    public List<Item> getLowStockItems() {
    	ArrayList<Item> lowStock = new ArrayList<>();
		
    	for(Item item: this.allItems) {
			if(item.isLowStock()) {
				lowStock.add(item);
			}
		}
		
    	return lowStock;
    }

    /**
     * Finds an item by its unique ID.
     *
     * @param itemId The ID to search for
     * @return The matching Item, or null if not found
     */
    public Item findById(String itemId) {
    	for(Item item: allItems) {
			if(item.getItemId().equals(itemId)) {
				return item;
			}
		}
    	
		return null;
    }

    /**
     * Finds items whose name contains the given search string (case-insensitive).
     *
     * @param name Partial or full name to search
     * @return List of matching items
     */
    public List<Item> findByName(String name) {
        String lower = name.toLowerCase();
        ArrayList<Item> filteredList = new ArrayList<>();
        
        for(Item item: allItems) {
        	if(item.getName().toLowerCase().contains(lower)) {
        		filteredList.add(item);
        	}
        }
        
        return filteredList;
    }

    /**
     * Finds items matching a specific category (case-insensitive).
     *
     * @param category Category string to match
     * @return List of matching items
     */
    public List<Item> findByCategory(String category) {
        String lower = category.toLowerCase();
        ArrayList<Item> filteredItems = new ArrayList<>();
        
        for(Item item: allItems) {
        	if(item.getCategory().toLowerCase().contains(lower)) {
        		filteredItems.add(item);
        	}
        }
        
        return filteredItems;
    }

    /**
     * Adds a new item to the inventory.
     *
     * @param item Item to add
     */
    public void addItem(Item item) {
        allItems.add(item);
    }

    /**
     * Removes an item from the inventory by its ID.
     *
     * @param itemId The ID of the item to remove
     * @return true if the item was found and removed, false otherwise
     */
    public boolean removeItem(String itemId) {
        Iterator<Item> iterator = allItems.iterator();
        
        while(iterator.hasNext()) {
        	Item item = iterator.next();
        	if(item.getItemId().equals(itemId)) {
        		iterator.remove();
        		return true;
        	}
        }
        
        return false;
    }

    /**
     * Updates an existing item in inventory.
     * Replaces the item with a matching ID with the new item.
     *
     * @param updatedItem Item with updated data (must have matching itemId)
     * @return true if item was found and updated, false otherwise
     */
    public boolean updateItem(Item updatedItem) {
        for (int i = 0; i < allItems.size(); i++) {
            if (allItems.get(i).getItemId().equals(updatedItem.getItemId())) {
                allItems.set(i, updatedItem);
                return true;
            }
        }
        return false;
    }

    /**
     * Deducts stock from multiple items at once (used when processing an order).
     * If any item has insufficient stock, throws an exception before deducting anything.
     *
     * @param requirements List of material requirements to fulfill
     * @throws IllegalArgumentException if any material has insufficient stock
     */
    public void deductStockForOrder(List<MaterialRequirement> requirements) {
        // Validate all first before deducting
        for (MaterialRequirement req : requirements) {
            BaseMaterial mat = req.getBaseMaterial();
            if (mat.getStockQuantity() < req.getRequiredQuantity()) {
                throw new IllegalArgumentException(
                        "Insufficient stock for: " + mat.getName()
                                + ". Available: " + mat.getStockQuantity()
                                + ", Required: " + req.getRequiredQuantity());
            }
        }
        // Deduct all
        for (MaterialRequirement req : requirements) {
            req.getBaseMaterial().deductStock(req.getRequiredQuantity());
        }
    }

    /**
     * Returns the total number of items in inventory.
     *
     * @return Item count
     */
    public int getItemCount() {
        return allItems.size();
    }
}
