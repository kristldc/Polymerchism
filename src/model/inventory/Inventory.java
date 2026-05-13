package model.inventory;

import java.util.ArrayList;
import model.menu.Menu;
import model.menu.Product;
import model.menu.ProductType;
import model.sales.Order;
import model.sales.OrderEntry;
import model.menu.MaterialRequirement;

public class Inventory {
	private ArrayList<Item> itemList; //holds all items (Product + BaseMaterial)
	private double totalBalance; //cash is technically a resource to keep track of as well

	//constructor
	public Inventory(){
		this.itemList = new ArrayList<>();
	}
	
	// returns list containing all objects in itemList
	private ArrayList<Item> getAllItems() { 
		return new ArrayList<>(this.itemList); 
	}
	
	// returns a list containing all Product objects in itemList
	public ArrayList<Product> getProducts() {
		ArrayList<Product> ProductList = new ArrayList<>();
		
		for(Item item: itemList) {
			if(item instanceof Product) {
				ProductList.add((Product) item);
			}
		}
		
		return ProductList;
	}
	
	// returns a list containing all BaseMaterial objects in itemList
	public ArrayList<BaseMaterial> getBaseMaterials() {
		ArrayList<BaseMaterial> baseMaterialList = new ArrayList<>();
		
		for(Item item: itemList) {
			if(item instanceof BaseMaterial) {
				baseMaterialList.add((BaseMaterial) item);
			}
		}
		
		return baseMaterialList;
	}
	
	//finds Item by Id
	public Item findById(String id) {
		for(Item item: itemList) {
			if(item.getItemId().equals(id)) {
				return item;
			}
		}
		return null;
	}
	
	// creates new BaseMaterial object and adds it to itemList
	private boolean addBaseMaterial(String id, String name, String desc, int qty, ItemSize size, String unit, double cost) {
		if(this.findById(id) != null) {
			System.out.println("ITEM WITH ID " + id + " ALREADY EXISTS.");
			return false;
		}
		itemList.add(new BaseMaterial(id, name, desc, qty, size, unit, cost));
		return true;
	}
	
	// creates new Product object and adds it to itemList
	// validation checking shall be implemented in controllers
	private boolean addProduct(String id, String name, String desc, int qty, ItemSize size, ProductType type, double profit, ArrayList<MaterialRequirement> neededMats) {
		if(this.findById(id) != null) {
			System.out.println("ITEM WITH ID " + id + " ALREADY EXISTS.");
			return false;
		}
		itemList.add(new Product(id, name, desc, qty, size, type, profit, neededMats));
		return true;
	}
	
	public void addItem(Item item) {
		itemList.add(item);
	}
	
	//get all products that use BaseMaterial as their MaterialRequirement (search by id)
	private ArrayList<Product> getAffectProducts(String id){
		Item target = findById(id);
		if(target == null) {
			return null;
		}
		
		ArrayList<Product> affected = new ArrayList<>();
		
		if(target instanceof BaseMaterial) {
			for(Product product: getProducts()) {
				for(MaterialRequirement req: product.getNeededMaterials()) {
					if(req.getBaseMaterial().getItemId().equals(id)) {
						affected.add(product);
						break;
					}
				}
			}
		}
		return affected;
	}
	
	//remove item 
	public boolean removeItem(String id) {
		Item target = findById(id);
		if(target == null) {
			return false;
		}
		
		if(target instanceof BaseMaterial) {
			for(Product product: getProducts()) {
				for(MaterialRequirement req: product.getNeededMaterials()) {
					if(req.getBaseMaterial().getItemId().equals(id)) {
						product.setAvailability(false);
						break;
					}
				}
			}
		}
		itemList.remove(target);
		return true;
	}
	// restocks BaseMaterial based on inputted quantity
	// inputted qty should be restricted to only positive numbers in controllers
	private void restockBaseMaterial(String id, int qty) {
		Item item = findById(id);
		if(item instanceof BaseMaterial) {
			item.addStock(qty);
			System.out.println(item.getName() + " restocked by " + qty);
		}
		else {
			System.out.println("base material with id " + id + " not found.");
		}
	}
	
	// restocks Product based on current quantity of its needed materials
	private boolean restockProduct(String id, int qty) {
		Item item = findById(id);
		if(!(item instanceof Product)) {
			System.out.println("Product with id " + id + " not found.");
			return false;
		}
			
		//check if there are enough required BaseMaterials to make Product based on MaterialRequirement
		//to make one retailitem there should be enough baseMaterials as store in the neededMaterials attribute of Product
		Product product = (Product) item;
		ArrayList<MaterialRequirement> neededBaseMats = product.getNeededMaterials();
		
		boolean enoughBaseMats = true;
		
		for(MaterialRequirement matReq : neededBaseMats) {
			int neededQty = matReq.getRequiredQuantity() * qty;
			int currentQty = matReq.getBaseMaterial().getQuantity();
			
			if(neededQty > currentQty) {
				System.out.println("NOT ENOUGH " + matReq.getBaseMaterial().getName() + " TO RESTOCK " + product.getName());
				enoughBaseMats = false;
				//not ending for loop here to get all BaseMaterials that have insufficient quantity to restock Product
			}
		}
		
		if(enoughBaseMats) {
			//go through all mat requirement again and deduct everything
			for(MaterialRequirement matReq : neededBaseMats) {
				int neededQty = matReq.getRequiredQuantity() * qty;
				BaseMaterial neededBaseMat = matReq.getBaseMaterial();
				
				neededBaseMat.deductStock(neededQty);
			}
			
			product.addStock(qty);
			
			System.out.println(product.getName() +" SUCCESSFULLY RESTOCKED");
			return true;
		}
		else {
			System.out.println("FAILED TO RESTOCK " + product.getName());
			return false;
		}
	}
	
	//update cost of baseMaterials and flag affected products
	public void updateBaseMaterialCost(String id, double newCost) {
		Item item = findById(id);
		if(!(item instanceof BaseMaterial)) {
			return;
		}
		
		((BaseMaterial) item).setUnitCost(newCost);
		
		//flag all products using basematerial as price-outdated
		for(Product product: this.getProducts()) {
			for(MaterialRequirement req: product.getNeededMaterials()) {
				if(req.getBaseMaterial().getItemId().equals(id)) {
					product.setPriceOutdated(true);
					break;
				}
			}
		}
		
		System.out.println("COST UPDATED. AFFECTED PRODUCTS FLAGGED AS OUTDATED.");
	}
	
	//returns low stock items
	public ArrayList<Item> getLowStockItems(){
		ArrayList<Item> lowStock = new ArrayList<>();
		for(Item item: this.itemList) {
			if(item.isLowStock()) {
				lowStock.add(item);
			}
		}
		return lowStock;
	}

	public boolean hasLowStockItems() {
		return !getLowStockItems().isEmpty();
	}
	
	public boolean deductStockForOrder(Order order) {
		//check if all entries that have sufficient stock
		for(OrderEntry entry: order.getOrderEntries()) {
			Product product = entry.getProduct();
			if(product.getQuantity() < entry.getQuantity()) {
				System.out.println("Insufficient Stock: " + product.getName() + " | Needed: " + entry.getQuantity() + " | Available: " + product.getQuantity());
				return false;
			}
		}
		
		//deduct
		for(OrderEntry entry: order.getOrderEntries()) {
			entry.getProduct().deductStock(entry.getQuantity());
			if(entry.getProduct().getQuantity() == 0) {
				entry.getProduct().setAvailability(false);
			}
		}
		
		return true;
	}
	
	//returns overall total balance
	public double getTotalBalance() {
	    return this.totalBalance;
	}

	//updates overall total balance
	public void updateBalance(double amountIn, double amountOut) {
		//dynammic implementation of payment/expenses with or without change
	    totalBalance += amountIn;
	    totalBalance -= amountOut;
	}
	
	public void setTotalBalance(double balance) {
		this.totalBalance = balance;
	}
}
