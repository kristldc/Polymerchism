package model.inventory;

import model.menu.ItemSize;

//BASE MATERIALS NEED TO BE INITIALIZED FIRST BEFORE RETAIL ITEMS SINCE THE 
//PRODUCT PRICE FOR RETAIL ITEMS ARE CALCULATED FROM THEIR COST
public abstract class Item {
	private String id;
	private String name;
	private String description;
	private double unitCost;
	private int quantity;
	private ItemSize size;
	
	private static final int lowStockQuantity = 5;
	
	//SAAN KUKUNIN ANG COSTTT
	Item(String id, String name, String desc, int qty, ItemSize size){
		this.id = id;
		this.name = name;
		this.description = desc;
		this.quantity = qty;
		this.size = size;
	}
	
	Item(String id, String name, String desc, int qty, ItemSize size, double cost){
		this.id = id;
		this.name = name;
		this.description = desc;
		this.quantity = qty;
		this.size = size;
		this.unitCost = cost;
	}
	
	private boolean isLowStock() {
		if(this.quantity <= lowStockQuantity) {
			return true;
		}
		return false;
	}
	
	private void deductStock(int qty) {
		if(qty > this.quantity) {
			System.out.println("CANT DEDUCT STOCK. QTY MORE THAT QTY OF ITEM");
			return;
		}
		this.quantity -= qty;
	}
	
	private void addStock(int qty) {
		this.quantity += qty;
	}
	
	private String getName() { return this.name;	}
	protected double getUnitCost() { return this.unitCost; }
	protected int getQuantity() { return this.quantity; }
	
	protected void setUnitCost(double cost) { this.unitCost = cost; }
}
