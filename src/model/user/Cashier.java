package model.user;

public class Cashier extends User{
  //constructor
  public Cashier(String username, String password){
    super(username, password, "Cashier");
  }

  //some methods
  public void createOrder(Order order){}
  public void processPaymet(double amount){}

  public void viewInventory(){}
}
