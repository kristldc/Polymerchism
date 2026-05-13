package model.user;

import model.inventory.Inventory;
import model.inventory.Item;

import java.util.ArrayList;

import model.inventory.BaseMaterial;
import model.sales.Transaction;
import model.sales.TransactionType;

public class Manager extends User{
  //constructor
  public Manager(String username, String password){
    super(username, password, UserRole.MANAGER);
  }

  //some methods that applies to both retail item and base item (but mostly applies to retail items)
  public void addItem(Item item){}
  public void updateItem(Item item){}
  public void deleteItem(Item item){}

  public void viewReports(){}
  public void manageInventory(){}

  @Override
  public void accessDashboard() {
	System.out.println("Accessing Manager Dashboa...");
  }
  
  //this method allows manager to manually update total restaurant balance
  @Override
  public void transact(ArrayList<Transaction> transactions, Inventory inventory, double amount) {
	  inventory.updateBalance(0, amount);
	  //inventory.restockBaseMaterial(baseMat, 100);
	  
	  Transaction t = new Transaction(TransactionType.MANUAL_OUT, UserRole.MANAGER, this.getUsername(), 0, amount, inventory.getTotalBalance());
	  transactions.add(t);
	  System.out.println("Manual cash out. Amount: " + amount);
  }
  
  public void transactIn(ArrayList<Transaction> transactions, Inventory inventory, double amount) {
	  inventory.updateBalance(amount, 0);
	  
	  Transaction t = new Transaction(TransactionType.MANUAL_IN, UserRole.MANAGER, this.getUsername(), amount, 0, inventory.getTotalBalance());
	  transactions.add(t);
	  System.out.println("Manual cash in. Amount: " + amount);
  }
}
