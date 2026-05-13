package model.user;

import model.inventory.Inventory;

import java.util.ArrayList;

import model.sales.Transaction;
import model.sales.TransactionType;
import model.sales.Order;

public class Cashier extends User{
  //constructor
  public Cashier(String username, String password){
    super(username, password, UserRole.CASHIER);
  }
  
  public void processSale(ArrayList<Transaction> transactions, Inventory inventory, Order order, double amountTendered) {
	  double total = order.getOrderTotal();
	  double change = amountTendered - total;
	  
	  if(change < 0) {
		  System.out.println("INSUFFICIENT PAYMENT.");
		  return;
	  }
	  
	  order.setAmountTendered(amountTendered);
	  order.setChangeGiven(change);
	  
	  inventory.updateBalance(total, 0);
	  
	  Transaction t = new Transaction(TransactionType.SALE, UserRole.CASHIER, this.getUsername(), total, change, inventory.getTotalBalance());
	  transactions.add(t);
	  System.out.println("Sale processes. Total: " + total + " | Tenderd: " + amountTendered + " | Change: " + change);
  }

//  public void viewInventory(){}

  @Override
  public void accessDashboard() {
	  System.out.println("Accessing Cashier Dashboard...");
  }

  @Override
  public void transact(ArrayList<Transaction> transactions, Inventory inventory, double amount) {
//	  double amountOut = computeChange(amount);
//	    
//	  inventory.updateBalance(amountIn, amountOut);
//	  inventory.restockRetailItem(retailItem, 50);
//	    
//	  Transaction t = new Transaction(TransactionType.SALE, UserRole.CASHIER, this.getUsername(), amount, amountOut, inventory.getTotalBalance());
//
//	  transactions.add(t);
	  //processOrder dpat
  }
}
