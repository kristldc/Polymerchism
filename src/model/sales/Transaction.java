package model.sales;

import java.time.LocalDateTime; //try for date tracking to simulate what records do
import model.user.UserRole;

public class Transaction {
    private static int counter = 1; //keeps track of id label as well

    private int transactionId;
    private LocalDateTime date;
    private TransactionType type;
    private UserRole role;
    private String username;
    private double amountIn;
    private double amountOut;
    private double runningTotal; //shouldn't be static because this is the current total after this specific transaction

    public Transaction(TransactionType type, UserRole role, String uname,
                       double in, double out, double runtotal) {
        this.transactionId = counter++;
        this.date = LocalDateTime.now();
        this.type = type;
        this.role = role;
        this.username = uname;
        this.amountIn = in;
        this.amountOut = out;
        this.runningTotal = runtotal;
    }

// GETTERS METHODS (for TableView)
    public int getTransactionId() { 
      return this.transactionId; 
    }
  
    public LocalDateTime getDate() { 
      return this.date; 
    }
  
    public TransactionType getType() { 
      return this.type; 
    }
  
    public UserRole getRole() { 
      return this.role; 
    }
  
    public String getUsername() { 
      return this.username;
    }
  
    public double getAmountIn() { 
      return this.amountIn; 
    }
  
    public double getAmountOut() { 
      return this.amountOut;
    }
  
    public double getRunningTotal() { 
      return this.runningTotal; 
    }
    
    //SETTER METHODS
    public void setDate(LocalDateTime date) {
    	this.date = date;
    }
    
    public static void setCounter(int val) {
    	counter = val;
    }
}
