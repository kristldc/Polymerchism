package controller;

//attempt at ui (to be fixed)
public class SalesController {
     private TableView<Transaction> table;
     private TableColumn<Transaction, Integer> colId;
     private TableColumn<Transaction, String> colUser;
     private TableColumn<Transaction, String> colRole;
     private TableColumn<Transaction, String> colType;
     private TableColumn<Transaction, Double> colIn;
     private TableColumn<Transaction, Double> colOut;
     private TableColumn<Transaction, Double> colTotal;

    private ObservableList<Transaction> transactionList;
    
    public void initialize() {
    
        colId.setCellValueFactory(new PropertyValueFactory<>("transactionId"));
        colUser.setCellValueFactory(new PropertyValueFactory<>("username"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colIn.setCellValueFactory(new PropertyValueFactory<>("amountIn"));
        colOut.setCellValueFactory(new PropertyValueFactory<>("amountOut"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("runningTotal"));
    
        transactionList = FXCollections.observableArrayList();
        table.setItems(transactionList);
    }

    //refresh and update display
    public void loadTransactions(ArrayList<Transaction> transactions) {
        transactionList.setAll(transactions);
    }
    
  
}
