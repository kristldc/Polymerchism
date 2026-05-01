package model.user;

public class Manager extends User{
  //constructor
  public Manager(String username, String password){
    super(username, password, "Manager");
  }

  //some methods 
  public void addItem(Item item){}
  public void updateItem(Item item){}
  public void deleteItem(Item item){}

  public void viewReports(){}
  public void manageInventory(){}
}
