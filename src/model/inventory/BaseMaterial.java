package model.inventory;

public class BaseMaterial extends Item {
	private String unit; //piece or print; iniisip ko pa ung necessary pa ba to
	
	//qty here is initial qty of the stock
	public BaseMaterial(String id, String name, String desc, int qty, ItemSize size, String unit, double cost) {
		super(id, name, desc, qty, size, cost);
		this.unit = unit;
	}

	public String getUnit() {
		return this.unit;
	}
}
