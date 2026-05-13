package model.menu;

import java.util.ArrayList;


public class Menu {
	private ArrayList<Product> productList;
	
	public Menu(){
		this.productList = new ArrayList<>();
	}
	
	public boolean addMenuItem(Product product) {
		for(Product p: productList) {
			if(p.getItemId().equals(product.getItemId())) {
				System.out.println("PRODUCT ALREADY IN MENU.");
				return false;
			}
		}
		productList.add(product);
		return true;
	}
	
	public boolean removeMenuItem(String productId) {
		for(Product p: productList) {
			if(p.getItemId().equals(productId)) {
				productList.remove(p);
				return true;
			}
		}
		return false;
	}
	
	public boolean editMenuItem(String id, String name, String desc, double profit, ArrayList<MaterialRequirement> mats) {
		for(Product p: this.productList) {
			if(p.getItemId().equals(id)) {
				p.setName(name);
				p.setDescription(desc);
				p.setProfitPercentage(profit);
				p.setNeededMaterials(mats);
				
				p.updateSellingPrice();
				
				return true;
			}
		}
		
		System.out.println("PRODUCT NOT FOUND IN MENU.");
		return false;
	}
	
	public void computePrice(String id) {
		for(Product product: productList) {
			if(product.getItemId().equals(id)) {
				product.updateSellingPrice();
				System.out.println(product.getName() + " PRICE UPDATED TO " + product.getUnitPrice());
				return;
			}
		}
	}
	
	public void computePriceOfAllProducts() {
		for(Product product: productList) {
			product.updateSellingPrice();
		}
		System.out.println("ALL PRODUCT PRICES RECOMPUTED.");
	}
	
	public boolean changeProfitPercentage(String id, double profit) {
		for(Product product: productList) {
			if(product.getItemId().equals(id)) {
				product.setProfitPercentage(profit);
				product.updateSellingPrice();
				System.out.println(product.getName() + " PROFIT SET TO " + profit + ", PRICE IS NOW " + product.getUnitPrice());
				return true;
			}
		}
		return false;
	}
	//GETTER METHODS
	private ArrayList<Product> getAllProducts() {
		return new ArrayList<>(this.productList);
	}
	
	public ArrayList<Product> getAvailableProducts() {
		ArrayList<Product> available = new ArrayList<>();
		for(Product product: this.productList) {
			if(product.getAvailability()) {
				available.add(product);
			}
		}
		return available;
	}
	
	//SETTER METHODS
	public void updateItemList(ArrayList<Product> itemList) {
		this.productList = itemList;
	}
	
	public void loadProduct(Product product) {
		this.productList.add(product);
	}
}
