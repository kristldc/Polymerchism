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
    private ArrayList<Item> allItems; //list containing all inventory items (both base materials and products)

    /**
     * CONSTRUCTOR
     */
    public Inventory() {
        this.allItems = new ArrayList<>();
    }

    //returns list of all items in inventory
    public ArrayList<Item> getAllItems() {
        return allItems;
    }

    //returns list of all base materials in inventory
    public ArrayList<BaseMaterial> getBaseMaterials() {
    		ArrayList<BaseMaterial> baseMaterialList = new ArrayList<>();

		for(Item item: allItems) {
			if(item instanceof BaseMaterial) {
				baseMaterialList.add((BaseMaterial) item);
			}
		}

		return baseMaterialList;
    }

    //returns list of all low stock items
    public ArrayList<Item> getLowStockItems() {
	    	ArrayList<Item> lowStock = new ArrayList<>();
			
	    	for(Item item: this.allItems) {
				if(item.isLowStock()) {
					lowStock.add(item);
				}
			}
			
	    	return lowStock;
    }

    //finds item by its ID, returns matching item or null if not found
    public Item findById(String itemId) {
    		for(Item item: allItems) {
			if(item.getItemId().equals(itemId)) {
				return item;
			}
		}
    	
		return null;
    }

    //finds items with name containing the given search string (case-insensitive),
    //returns list of matching items
    public ArrayList<Item> findByName(String name) {
        String lower = name.toLowerCase();
        ArrayList<Item> filteredList = new ArrayList<>();
        
        for(Item item: allItems) {
	        	if(item.getName().toLowerCase().contains(lower)) {
	        		filteredList.add(item);
	        	}
        }
        
        return filteredList;
    }

    //finds items with specific category (case-insensitive),
    //returns list of matching items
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

    //adds new item to inventory
    public void addItem(Item item) {
        allItems.add(item);
    }

    //removes item from inventory by ID, returns true if item was found and removed, false otherwise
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

    //updates existing item in inventory, replaces item with matching ID with new item
    //returns true if item was found and updated, false otherwise
    public boolean updateItem(Item updatedItem) {
        for (int i = 0; i < allItems.size(); i++) {
            if (allItems.get(i).getItemId().equals(updatedItem.getItemId())) {
                allItems.set(i, updatedItem);
                return true;
            }
        }
        
        return false;
    }

    //deducts stock from multiple items given list of material requirements (used when processing order)
    //if any item has insufficient stock, exception thrown before deducting 
    public void deductStockForOrder(List<MaterialRequirement> requirements) {
    	ArrayList<String> missingItems = new ArrayList<>();
    	
        //check for items with insufficient stock
        for (MaterialRequirement req : requirements) {
            BaseMaterial mat = req.getBaseMaterial();
            if (mat.getStockQuantity() < req.getRequiredQuantity()) {
                missingItems.add(String.format("%s (Need: %d, Have: %d)", 
                	mat.getName(), req.getRequiredQuantity(), mat.getStockQuantity()));
            }
        }
        
        //if there are items with insufficient stock, throw exception
        if(!missingItems.isEmpty()) {
        	throw new IllegalArgumentException(
        		"Insufficient stock for following items: " + String.join(", ", missingItems)
            );
        }
        
        //deduct all (runs only if no insufficient stock
        for (MaterialRequirement req : requirements) {
            req.getBaseMaterial().deductStock(req.getRequiredQuantity());
        }
    }

    //returns total number of items in inventory
    public int getItemCount() {
        return allItems.size();
    }
}
