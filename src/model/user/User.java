package model.user;

import java.util.ArrayList;
import model.inventory.Inventory;
import model.sales.Transaction;

public abstract class User {
  protected String username;
  protected String password;
  protected UserRole role;

  public User(String username, String password, UserRole role){
    this.username = username;
    this.password = password;
    this.role = role;
  }

  //getter methods
  public String getUsername(){
    return this.username;
  }

  public UserRole getRole(){
    return this.role;
  }

  //this method allows login without getting the password
  public boolean login(String inputPassword){
    return this.password.equals(inputPassword);
  }
  
  public String getPassword() {
	  return this.password;
  }

  //abstract method for the dashboard access
  public abstract void accessDashboard();

  //abstract method for transactions (could be basic or managerial)
  public abstract void transact(ArrayList<Transaction> transactions, Inventory inventory, double amount);
}
