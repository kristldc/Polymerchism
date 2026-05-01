package model.inventory;

import java.util.ArrayList;
import model.menu.Menu;

public class Inventory {
	private ArrayList<Item> itemList;
	private double totalBalance; //cash is technically a resource to keep track of as well

	//constructor
	Inventory(){
		this.itemList = new ArrayList<>();
	}
	
	// returns list containing all objects in itemList
	private ArrayList<Item> getAllItems() { 
		return this.itemList; 
	}
	
	// returns a list containing all RetailItem objects in itemList
	public ArrayList<RetailItem> getRetailItems() {
		ArrayList<RetailItem> retailItemList = new ArrayList<>();
		
		for(Item itm: itemList) {
			if(itm instanceof RetailItem) {
				retailItemList.add((RetailItem) itm);
			}
		}
		
		return retailItemList;
	}
	
	// returns a list containing all BaseMaterial objects in itemList
	private ArrayList<BaseMaterial> getBaseMaterials() {
		ArrayList<BaseMaterial> baseMaterialList = new ArrayList<>();
		
		for(Item itm: itemList) {
			if(itm instanceof BaseMaterial) {
				baseMaterialList.add((BaseMaterial) itm);
			}
		}
		
		return baseMaterialList;
	}
	
	// creates new BaseMaterial object and adds it to itemList
	private void addNewBaseMaterial(String id, String name, String desc, int qty, ItemSize size, String unit, double cost) {
		itemList.add(new BaseMaterial(id, name, desc, qty, size, unit, cost));
	}
	
	// creates new RetailItem object and adds it to itemList
	// validation checking shall be implemented in controllers
	private void addNewRetailItem(Menu menu, String id, String name, String desc, int qty, ItemSize size, ProductType type, double profit, ArrayList<MaterialRequirement> neededMats) {
		itemList.add(new RetailItem(id, name, desc, qty, size, type, profit, neededMats));
		//update menu
		menu.updateItemList(this.getRetailItems());
	}
	
	// restocks BaseMaterial based on inputted quantity
	// inputted qty should be restricted to only positive numbers in controllers
	private void restockBaseMaterial(BaseMaterial baseMat, int qty) {
		baseMat.addStock(qty);
	}
	
	// restocks RetailItem based on current quantity of its needed materials
	private void restockRetailItem(RetailItem retailItem, int qty) {
		//check if there are enough required BaseMaterials to make RetailItem based on MaterialRequirement
		//to make one retailItm there should be enough baseMaterials as store in the neededMaterials attribute of retailItem
		ArrayList<MaterialRequirement> neededBaseMats = retailItem.getNeededMaterials();
		boolean enoughBaseMats = true;
		
		for(MaterialRequirement matReq : neededBaseMats) {
			int neededQty = matReq.getRequiredQuantity() * qty;
			int currentQty = matReq.getBaseMaterial().getQuantity();
			
			if(neededQty < currentQty) {
				System.out.println("NOT ENOUGH " + matReq.getBaseMaterial().getName() + " TO RESTOCK " + retailItem.getName());
				enoughBaseMats = false;
				//not ending for loop here to get all BaseMaterials that have insufficient quantity to restock RetailItem
			}
		}
		
		if(enoughBaseMats) {
			//go through all mat requirement again and deduct everything
			for(MaterialRequirement matReq : neededBaseMats) {
				int neededQty = matReq.getRequiredQuantity() * qty;
				BaseMaterial neededBaseMat = matReq.getBaseMaterial();
				
				neededBaseMat.deductStock(neededQty);
			}
			
			System.out.println(retailItem.getName() +" SUCCESSFULLY RESTOCKED");
		}
		else {
			System.out.println("FAILED TO RESTOCK " + retailItem.getName());
		}
	}

	//returns overall total balance
	public double getTotalBalance() {
	    return totalBalance;
		}

	//updates overall total balance
	public void updateBalance(double amountIn, double amountOut) {
		//dynammic implementation of payment/expenses with or without change
	    totalBalance += amountIn;
	    totalBalance -= amountOut;
	}
}
