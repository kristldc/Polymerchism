package model.inventory;

public class MaterialRequirement {
	private BaseMaterial material;
	private int requiredQuantity;
	
	MaterialRequirement(BaseMaterial mat, int qty){
		this.material = mat;
		this.requiredQuantity = qty;
	}
	
	protected BaseMaterial getBaseMaterial() { return this.material; }
	
	protected int getRequiredQuantity() { return this.requiredQuantity;	}
}
