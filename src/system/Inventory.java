package system;

import java.util.ArrayList;

import item.BaseMaterial;
import item.Item;
import item.RetailItem;

public class Inventory {
	private ArrayList<Item> itemList;
	
	Inventory(){
		this.itemList = new ArrayList<>();
	}
	
	private ArrayList<Item> getAllItems() { return this.itemList; }
	
	private ArrayList<RetailItem> getRetailItems() {
		ArrayList<RetailItem> retailItemList = new ArrayList<>();
		
		for(Item itm: itemList) {
			if(itm instanceof RetailItem) {
				retailItemList.add((RetailItem) itm);
			}
		}
		
		return retailItemList;
	}
	
	private ArrayList<BaseMaterial> getBaseMaterials() {
		ArrayList<BaseMaterial> baseMaterialList = new ArrayList<>();
		
		for(Item itm: itemList) {
			if(itm instanceof BaseMaterial) {
				baseMaterialList.add((BaseMaterial) itm);
			}
		}
		
		return baseMaterialList;
	}
}
