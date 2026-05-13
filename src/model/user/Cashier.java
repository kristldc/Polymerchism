package model.user;

import model.inventory.Inventory;

import java.util.ArrayList;

import model.inventory.BaseMaterial;
import model.sales.Transaction;
import model.sales.Order;

public class Cashier extends User{
  //constructor
  public Cashier(String username, String password){
    super(username, password, UserRole.CASHIER);
  }

  //some methods
  public void createOrder(Order order){} //mainly for the dashboard display later

  //returns change based on order total
  private double computeChange(double amountIn){
    return amountIn - Order.getOrderTotal();
  }

  public void viewInventory(){}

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
  }
}
