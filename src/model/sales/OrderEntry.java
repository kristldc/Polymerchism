package model.sales;

import model.menu.Product;

public class OrderEntry {
	private Product product;
	private int quantity;
	private double unitPriceAtSale;
	
	public OrderEntry(Product product, int quantity) {
		this.product = product;
		this.quantity = quantity;
		this.unitPriceAtSale = product.getUnitPrice();
	}
	
	public void addQuantity(int qty) {
		this.quantity += qty;
	}
	
	public double getSubtotal() {
		return this.unitPriceAtSale * this.quantity;
	}
	
	//GETTERS
	public Product getProduct() {
		return this.product;
	}
	
	public int getQuantity() {
		return this.quantity;
	}
	
	public double getUnitPriceAtSale() {
		return this.unitPriceAtSale;
	}
	
	//SETTERS
	public void setQuantity(int qty) {
		this.quantity = qty;
	}
	
	public void setUnitPriceAtSale(double price) {
		this.unitPriceAtSale = price;
	}
}
