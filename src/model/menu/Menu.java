package model.menu;

import java.util.ArrayList;

import model.inventory.RetailItem;

public class Menu {
	private ArrayList<RetailItem> retailItemList;
	
	Menu(){
		this.retailItemList = new ArrayList<>();
	}
	
	//SETTER METHODS
	public void updateItemList(ArrayList<RetailItem> itemList) {
		this.retailItemList = itemList;
	}
}
