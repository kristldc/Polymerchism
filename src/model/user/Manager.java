package model.user;

import model.inventory.Inventory;
import model.inventory.BaseMaterial;
import model.sales.Transaction;

public class Manager extends User{
  //constructor
  public Manager(String username, String password){
    super(username, password, "Manager");
  }

  //some methods that applies to both retail item and base item (but mostly applies to retail items)
  public void addItem(Item item){}
  public void updateItem(Item item){}
  public void deleteItem(Item item){}

  public void viewReports(){}
  public void manageInventory(){}

  //this method allows manager to manually update total restaurant balance
  public void transact(ArrayList<Transaction> transactions, Inventory inventory, double amount) {

    // manager spends money (restocking)
    double amountOut = amount;
    double amountIn = 0;

    inventory.updateBalance(amountIn, amountOut);
    inventory.restockBaseMaterial(baseMat, 100);

    Transaction t = new Transaction(TransactionType.RESTOCK, UserRole.MANAGER, this.getUsername(), amountIn, amountOut, inventory.getTotalBalance());

    transactions.add(t);
  }
}
