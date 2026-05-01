package model.inventory;

import java.util.ArrayList;

import model.menu.ItemSize;
import model.menu.ProductType;

public class RetailItem extends Item {
	private ProductType type;
	private double unitPrice;
	private double profitPercentage;
	private String imagePath; //not set yet; for later when javafx na
	private boolean isAvailable;
	private ArrayList<MaterialRequirement> neededMaterials;
	
	RetailItem(String id, String name, String desc, int qty, ItemSize size, ProductType type, double profit, ArrayList<MaterialRequirement> neededMats) {
		super(id, name, desc, qty, size);
		this.type = type;
		this.profitPercentage = profit;
		this.isAvailable = (super.getQuantity() > 0) ? true : false;
		this.neededMaterials = neededMats;
		super.setUnitCost(computeBaseCost());
		this.unitPrice = this.computeSellingPrice();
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
	
	private void setAvailability(boolean ipt) { this.isAvailable = (ipt == true) ? true : false; }
}
