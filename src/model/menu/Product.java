package model.menu;

import java.util.ArrayList;

import model.inventory.Item;
import model.inventory.ItemSize;

public class Product extends Item {
	private ProductType type;
	private double unitPrice;
	private double profitPercentage;
	private String imagePath; //not set yet; for later when javafx na
	private boolean isAvailable;
	private ArrayList<MaterialRequirement> neededMaterials;
	private boolean isPriceOutdated;
	
	public Product(String id, String name, String desc, int qty, ItemSize size, ProductType type, double profit, ArrayList<MaterialRequirement> neededMats) {
		super(id, name, desc, qty, size);
		this.type = type;
		this.profitPercentage = profit;
		this.isAvailable = (super.getQuantity() > 0) ? true : false; //if initial value of qty is more than 0, then sets isAvailalbe to true, false otherwise
		this.neededMaterials = neededMats;
		super.setUnitCost(computeBaseCost());
		this.unitPrice = this.computeSellingPrice();
		this.isPriceOutdated = false;
	}
	
	private double computeBaseCost() {
		double cost = 0;
		for(MaterialRequirement mat : this.neededMaterials) {
			cost += (mat.getBaseMaterial().getUnitCost() * mat.getRequiredQuantity());
		}
		return cost;
	}
	
	private double computeSellingPrice() {
		return super.getUnitCost() * (1 + this.profitPercentage / 100);
	}
	
	private boolean hasSufficientStock(int qty) {
		return (super.getQuantity() >= qty) ? true : false;
	}
	
	//GETTER METHODS
	public ArrayList<MaterialRequirement> getNeededMaterials() {
		return this.neededMaterials;
	}
	
	//SETTER METHODS
	public void setAvailability(boolean ipt) {
		this.isAvailable = (ipt == true) ? true : false;
	}
	
	//profit input should be in decimal
	private void setProfitPercentage(double profit) {
		this.profitPercentage = profit;
	}
	
	public void setPriceOutdated(boolean ipt) {
		this.isPriceOutdated = ipt;
	}
}
