package model.sales;

import java.time.LocalDateTime;
import java.util.ArrayList;

import model.menu.Product;

public class Order {
	private static int counter = 1;
	
	private int orderId;
	private LocalDateTime date;
	private String cashierName;
	private ArrayList<OrderEntry> orderEntries;
	private double orderTotal;
	private double amountTendered;
	private double changeGiven;
	
	public Order(String cashierName) {
		this.orderId = counter++;
		this.date = LocalDateTime.now();
		this.cashierName = cashierName;
		this.orderEntries = new ArrayList<>();
		this.orderTotal = 0;
		this.amountTendered = 0;
		this.changeGiven = 0;
	}
	
	//add product to order, if alr in order, increase quantity
	public boolean addEntry(Product product, int qty) {
		if(!product.getAvailability()) { //product unavail
			System.out.println(product.getName() + " is unavailable.");
			return false;
		}
		
		//check if product alr in order
		for(OrderEntry entry: orderEntries) {
			if(entry.getProduct().getItemId().equals(product.getItemId())) {
				entry.addQuantity(qty);
				this.computeTotal();
				return true;
			}
		}
		
		orderEntries.add(new OrderEntry(product, qty));
		this.computeTotal();
		return true;
	}
	
	public boolean removeEntry(String productId) {
		for(OrderEntry entry: orderEntries) {
			if(entry.getProduct().getItemId().equals(productId)) {
				orderEntries.remove(entry);
				this.computeTotal();
				return true;
			}
		}
		System.out.println("product not found in order");
		return false;
	} 
	
	public boolean updateEntryQuantity(String productId, int newQty) {
		if(newQty <= 0) {
			return removeEntry(productId);
		}
		
		for(OrderEntry entry: orderEntries) {
			if(entry.getProduct().getItemId().equals(productId)) {
				if(entry.getProduct().getQuantity() < newQty) {
					System.out.println("insufficient stock.");
					return false;
				}
				entry.setQuantity(newQty);
				this.computeTotal();
				return true;
			}
		}
		return false;
	}
	
	public void clearOrder() {
		orderEntries.clear();
		this.orderTotal = 0;
	}
	
	public boolean isValid() {
		return !orderEntries.isEmpty();
	}
	
	public double computeTotal() {
		double total = 0;
		for(OrderEntry entry: orderEntries) {
			total += entry.getSubtotal();
		}
		this.orderTotal = total;
		return this.orderTotal;
	}
	
	//GETTERS
	public int getOrderId() {
		return this.orderId;
	}
	
	public LocalDateTime getDate() {
		return this.date;
	}
	
	public String getCashierName() {
		return this.cashierName;
	}
	
	public ArrayList<OrderEntry> getOrderEntries() {
		return this.orderEntries;
	}
	
	public double getOrderTotal() {
		return this.orderTotal;
	}
	
	public double getAmountTendered() {
		return this.amountTendered;
	}
	
	public double getChangeGiven() {
		return this.changeGiven;
	}
	
	//SETTERS
	public void setAmountTendered(double amount) {
		this.amountTendered = amount;
	}
	
	public void setChangeGiven(double change) {
		this.changeGiven = change;
	}
	
	public void setOrderId(int id) {
		this.orderId = id;
	}
	
	public void setDate(LocalDateTime date) {
		this.date = date;
	}
	
	public static void setCounter(int val) {
		counter = val;
	}
}
