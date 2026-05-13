package model.inventory;

//BASE MATERIALS NEED TO BE INITIALIZED FIRST BEFORE RETAIL ITEMS SINCE THE 
//PRODUCT PRICE FOR RETAIL ITEMS ARE CALCULATED FROM THEIR COST
public abstract class Item {
	private String id;
	private String name;
	private String description;
	private double unitCost;
	private int quantity;
	private ItemSize size;
	
	private static final int lowStockQuantity = 10;
	
	//constructor w/o cost for retailItem (cost is computed separately)
	protected Item(String id, String name, String desc, int qty, ItemSize size){
		this.id = id;
		this.name = name;
		this.description = desc;
		this.quantity = qty;
		this.size = size;
	}

	//constructor w/ cost for baseItem
	Item(String id, String name, String desc, int qty, ItemSize size, double cost){
		this.id = id;
		this.name = name;
		this.description = desc;
		this.quantity = qty;
		this.size = size;
		this.unitCost = cost;
	}
	
	//returns true if item is low in stock, false otherwise
	public boolean isLowStock() {
		if(this.quantity <= lowStockQuantity) {
			return true;
		}
		return false;
	}
	
	//deduct item quantity if has sufficient quantity, prints out message otherwise
	public void deductStock(int qty) {
		if(qty > this.quantity) {
			System.out.println("CANT DEDUCT STOCK. INPUTTED QTY MORE THAT QTY OF ITEM");
			return;
		}
		this.quantity -= qty;
		
		if(this.isLowStock()) {
			//notify Manager and Cashier
		}
	}
	
	//add item quantity
	public void addStock(int qty) {
		this.quantity += qty;
	}
	
	//GETTER METHODS
	public String getName() {
		return this.name;	
	}
	
	public double getUnitCost() {
		return this.unitCost;
	}
	
	public int getQuantity() {
		return this.quantity; 
	}
	
	public String getDescription() {
		return this.description; 
	}
	
	public ItemSize getSize() {
		return this.size;
	}
	
	//SETTER METHODS
	protected void setUnitCost(double cost) {
		this.unitCost = cost; 
	}

	public Object getItemId() {
		return this.id;
	}
	
	public void setName(String name) {
		this.name = name;
	}

	public void setDescription(String desc) {
		this.description = desc;
	}
}
