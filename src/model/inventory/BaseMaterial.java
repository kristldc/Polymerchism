package model.inventory;

import model.menu.ItemSize;

public class BaseMaterial extends Item {
	private String unit;
	
	BaseMaterial(String id, String name, String desc, int qty, ItemSize size, String unit, double cost) {
		super(id, name, desc, qty, size, cost);
		this.unit = unit;
	}
}
