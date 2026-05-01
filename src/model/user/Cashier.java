package model.user;

import model.inventory.Inventory;
import model.inventory.BaseMaterial;
import model.sales.Transaction;
import model.sales.Order;

public class Cashier extends User{
  //constructor
  public Cashier(String username, String password){
    super(username, password, "Cashier");
  }

  //some methods
  public void createOrder(Order order){} //mainly for the dashboard display later

  //returns change based on order total
  private double computeChange(double amountIn){
    return amountIn - Order.getOrderTotal();
  }

  public void viewInventory(){}

  
  public void transact(ArrayList<Transaction> transactions, Inventory inventory, double amount) {
    double amountOut = computeChange(amount);
    
    inventory.updateBalance(amountIn, amountOut);
    inventory.restockRetailItem(retailItem, 50);
    
    Transaction t = new Transaction(TransactionType.SALE, UserRole.CASHIER, this.getUsername(), amount, amountOut, inventory.getTotalBalance());

    transactions.add(t);
  }
}
