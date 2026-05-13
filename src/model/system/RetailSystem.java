package model.system;

import java.util.ArrayList;

import model.inventory.Inventory;
import model.menu.Menu;
import model.persistence.PersistenceHandler;
import model.sales.Order;
import model.sales.Transaction;
import model.sales.TransactionType;
import model.user.Cashier;
import model.user.Manager;
import model.user.User;
import model.user.UserRole;

public class RetailSystem {
	private User currentUser;
	private Inventory inventory;
	private Menu menu;
	private ArrayList<Transaction> transactions;
	private ArrayList<Order> orders;
	private ArrayList<User> users;
	private PersistenceHandler persistence;
	
	private RetailSystem() {
		this.inventory = new Inventory();
		this.menu = new Menu();
		this.transactions = new ArrayList<>();
		this.orders = new ArrayList<>();
		this.users = new ArrayList<>();
		this.persistence = new PersistenceHandler();
	}
	
	//START
	public void initialize() {
		persistence.loadAll(this);
		
		if(users.isEmpty()) { //default users if no initialized yet
			users.add(new Manager("manager", "admin123"));
			users.add(new Cashier("cashier", "cashier123"));
			persistence.saveUsers(users);
			System.out.println("Default accounts initialized.");
		}
	}
	
	//AUTH
	public boolean login(String username, String password) {
		for(User user: users) {
			if(user.getUsername().equals(username) && user.login(password)) {
				this.currentUser = user;
				System.out.println("Logged in as " + username + " (" + user.getRole() + ")");
				return true;
			}
		}
		System.out.println("Invalid credentials.");
		return false;
	}
	
	public void logout() {
		System.out.println(currentUser.getUsername() + " logged out.");
		this.currentUser = null;
	}
	
	//ORDER PROCESSING
	public boolean processOrder(Order order, double amountTendered) {
		if(!order.isValid()) {
			System.out.println("Order is empty.");
			return false;
		}
		if(amountTendered < order.getOrderTotal()) {
			System.out.println("Insufficient payment.");
			return false;
		}
		
		//deduct product stock
		boolean deducted = inventory.deductStockForOrder(order);
		if(!deducted) {
			System.out.println("Order failed: stock issue");
			return false;
		}
		
		//finalize order
		order.setAmountTendered(amountTendered);
		order.setChangeGiven(amountTendered - order.getOrderTotal());
		orders.add(order);
		
		//update balance
		inventory.updateBalance(order.getOrderTotal(), 0);
		
		//record transaction 
		Transaction t = new Transaction(TransactionType.SALE, UserRole.CASHIER, currentUser.getUsername(), order.getOrderTotal(), order.getChangeGiven(), inventory.getTotalBalance());
		transactions.add(t);
		
		//persistence
		persistence.saveOrders(orders);
		persistence.saveTransactions(transactions);
		persistence.saveInventory(inventory);
		
		System.out.println("Order processed. Change: " + order.getChangeGiven());
		return true;
	}
	
	public boolean addManualTransaction(TransactionType type, double amount, String description) {
		if(type == TransactionType.SALE) {
			System.out.println("Cannot manually add a SALE transaction.");
			return false;
		}
		
		if(type == TransactionType.MANUAL_OUT && amount > inventory.getTotalBalance()) {
			System.out.println("Insufficient balance for cashout.");
			return false;
		}
		
		if(type == TransactionType.MANUAL_IN) {
			inventory.updateBalance(amount, 0);
		}
		else {
			inventory.updateBalance(0, amount);
		}
		
		Transaction t = new Transaction(type, currentUser.getRole(), currentUser.getUsername(), type == TransactionType.MANUAL_IN ? amount: 0, type == TransactionType.MANUAL_OUT ? amount : 0, inventory.getTotalBalance());
		transactions.add(t);
		
		persistence.saveTransactions(transactions);
		persistence.saveInventory(inventory);
		
		return true;
	}
	
	//GETTERS
	
	public User getCurrentUser() {
		return this.currentUser;
	}
	
	public Inventory getInventory() {
		return this.inventory;
	}
	
	public Menu getMenu() {
		return this.menu;
	}
	
	public ArrayList<Transaction> getTransactions() {
		return this.transactions;
	}
	
	public ArrayList<Order> getOrders() {
		return this.orders;
	}
	
	public ArrayList<User> getUsers() {
		return this.users;
	}
	
	public PersistenceHandler getPersistence() {
		return this.persistence;
	}
	
	public double getCurrentBalance() {
		return inventory.getTotalBalance();
	}
	
	//SETTERS
	public void setUsers(ArrayList<User> users) {
		this.users = users;
	}
	
	public void setTransactions(ArrayList<Transaction> t) {
		this.transactions = t;
	}
	
	public void setOrders(ArrayList<Order> o) {
		this.orders = o;
	}
}
