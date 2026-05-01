package model.inventory;

//MATERIAL, REQUIRED QUANTITY
public class MaterialRequirement {
	private BaseMaterial material;
	private int requiredQuantity;
	
	MaterialRequirement(BaseMaterial mat, int qty){
		this.material = mat;
		this.requiredQuantity = qty;
	}
	
	//GETTER METHODS
	
	// returns material of the MaterialRequirement
	BaseMaterial getBaseMaterial() { 
		return this.material; 
	}
	
	// returns requiredQuantity of the MaterialRequirement
	int getRequiredQuantity() {
		return this.requiredQuantity;	
	}
}
