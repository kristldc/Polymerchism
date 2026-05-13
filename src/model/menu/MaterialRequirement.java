package model.menu;

import model.inventory.BaseMaterial;

//MATERIAL, REQUIRED QUANTITY
public class MaterialRequirement {
	private BaseMaterial material;
	private int requiredQuantity;
	
	public MaterialRequirement(BaseMaterial mat, int qty){
		this.material = mat;
		this.requiredQuantity = qty;
	}
	
	//GETTER METHODS
	// returns material of the MaterialRequirement
	public BaseMaterial getBaseMaterial() { 
		return this.material; 
	}
	
	// returns requiredQuantity of the MaterialRequirement
	public int getRequiredQuantity() {
		return this.requiredQuantity;	
	}
	
}
