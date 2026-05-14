package view;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.sales.Transaction;
import model.sales.TransactionType;

import java.util.List;

// this class builds the Cash Flow / Sales History screen
public class CashFlowView {

    // this interface defines the callback the manager uses to record a manual cash entry
    @FunctionalInterface
    public interface ManualEntryCallback {
        void accept(Double amount, String description, Boolean isCashIn);
    }

    // this method builds and returns the full Cash Flow scene
    	// the controller passes in an already-filtered list of transactions
    public static Scene build(
    	//parameters
            List<Transaction> transactions, // list to display in the table
            double currentBalance,          // shown in the balance card on the right
            boolean isManager,              // true = show manual entry buttons and all transaction types
            ManualEntryCallback onAddManualEntry, // callback for cash in/out buttons
            List<SidebarView.NavItem> navItems,
            Runnable onLogout,
            Runnable onBack
    ) {
        // root is horizontal: sidebar left, main content right
        HBox root = new HBox();
        root.setStyle(Styles.MAIN_BG);
        VBox sidebar     = SidebarView.build(navItems, onLogout);
        VBox mainContent = new VBox(0);
        HBox.setHgrow(mainContent, Priority.ALWAYS);

        // body holds the transaction table on the left and the balance panel on the right
        HBox body = new HBox(16); // 16px gap between table and balance panel
        body.setPadding(new Insets(16));
        VBox.setVgrow(body, Priority.ALWAYS);

        VBox tableSection = buildTableSection(transactions);
        HBox.setHgrow(tableSection, Priority.ALWAYS); // table section takes remaining width

        VBox balPanel = buildBalancePanel(currentBalance, isManager, onAddManualEntry);
        balPanel.setMinWidth(260);
        balPanel.setMaxWidth(310); // fixed-ish width for the right panel

        body.getChildren().addAll(tableSection, balPanel);
        mainContent.getChildren().addAll(buildHeader(onBack, isManager), body);
        root.getChildren().addAll(sidebar, mainContent);

        Scene scene = new Scene(root, LoginView.WINDOW_WIDTH, LoginView.WINDOW_HEIGHT);
        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());
        return scene;
    }

    // this method builds the conditional header
    	// since the cashier's list is already filtered to SALE type by the controller, the title is just to match what they see
    private static HBox buildHeader(Runnable onBack, boolean isManager) {
        HBox h = new HBox(12);
        h.setStyle(Styles.HEADER_BG);
        h.setPadding(new Insets(12, 20, 12, 20));
        h.setAlignment(Pos.CENTER_LEFT);

        Button back = new Button("← Back");
        back.setStyle("-fx-background-color:rgba(255,255,255,0.2);-fx-text-fill:white;"
                + "-fx-background-radius:6;-fx-padding:5 12 5 12;-fx-cursor:hand;");
        back.setOnAction(e -> onBack.run());

     // ternary condition so manager sees "Balance / Cash Flow", cashier sees "Sales History"
        Label t = new Label(isManager ? "Balance / Cash Flow" : "Sales History");
        t.setStyle(Styles.HEADER_TITLE);
        h.getChildren().addAll(back, t);
        return h;
    }

    
    

    // this method builds the scrollable transaction table with all transaction columns
    @SuppressWarnings("unchecked")
    private static VBox buildTableSection(List<Transaction> transactions) {
        VBox sec = new VBox(8); // 8px gap between title label and table
        Label lbl = new Label("Transaction Log");
        lbl.setStyle(Styles.SECTION_TITLE);

        TableView<Transaction> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color:white;-fx-border-color:#D1B3E8;");
        table.setPlaceholder(new Label("No transactions recorded yet."));
        VBox.setVgrow(table, Priority.ALWAYS);

        // ID column
        TableColumn<Transaction, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTransactionId()));
        idCol.setMinWidth(80);

        
        // Date / Time column - formatted string from the Transaction model
        TableColumn<Transaction, String> dateCol = new TableColumn<>("Date / Time");
        dateCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFormattedTimestamp()));
        dateCol.setMinWidth(140);

        
        // Type column with color per transaction type
        	// SALE = green, 
        	// MANUAL_IN = blue,
        	// MANUAL_OUT = red, 
        	// RESTOCK = orange, 
        	// CONVERSION = purple
        TableColumn<Transaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getType().name()));
        typeCol.setMinWidth(100);
        
        typeCol.setCellFactory(col -> new TableCell<Transaction, String>() {
        	
            @Override 
            protected void updateItem(String v, boolean empty) {
            	
                super.updateItem(v, empty);
                if (!empty && v != null) {
                    setText(v);
                    
                    // switch on the enum value to assign the matching color              
                    switch (TransactionType.valueOf(v)) {
                        case SALE:       setStyle("-fx-text-fill:#27AE60;-fx-font-weight:bold;"); break;
                        case MANUAL_IN:  setStyle("-fx-text-fill:#2980B9;-fx-font-weight:bold;"); break;
                        case MANUAL_OUT: setStyle("-fx-text-fill:#C0392B;-fx-font-weight:bold;"); break;
                        case RESTOCK:    setStyle("-fx-text-fill:#D35400;-fx-font-weight:bold;"); break;
                        case CONVERSION: setStyle("-fx-text-fill:#7D3C98;-fx-font-weight:bold;"); break;
                        default:         setStyle(""); break;
                    }
                } else { setText(null); setStyle(""); }
            }
        });

        
        
        // amount In column - shows the amount if it's a cash-in transaction, dash otherwise
        TableColumn<Transaction, String> inCol = new TableColumn<>("Amount In");
        inCol.setMinWidth(100);
        inCol.setCellValueFactory(d -> {
            Transaction t = d.getValue();
            return new SimpleStringProperty(
                    t.isCashIn() ? "₱" + String.format("%.2f", t.getAmount()) : "—");
        });
        
        inCol.setCellFactory(col -> new TableCell<Transaction, String>() {
            @Override 
            protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (!empty && v != null) {
                    setText(v);
                    setStyle(v.equals("—") ? "-fx-text-fill:#AAAAAA;" : "-fx-text-fill:#27AE60;");
                } else { setText(null); setStyle(""); }
            }
        });

        
        
        // amount Out column - shows the amount if it's a cash-out transaction, dash otherwise
        TableColumn<Transaction, String> outCol = new TableColumn<>("Amount Out");
        outCol.setMinWidth(100);
        outCol.setCellValueFactory(d -> {
            Transaction t = d.getValue();
            return new SimpleStringProperty(
                    !t.isCashIn() ? "₱" + String.format("%.2f", t.getAmount()) : "—");
        });
        outCol.setCellFactory(col -> new TableCell<Transaction, String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (!empty && v != null) {
                    setText(v);
                    setStyle(v.equals("—") ? "-fx-text-fill:#AAAAAA;" : "-fx-text-fill:#C0392B;");
                } else { setText(null); setStyle(""); }
            }
        });

        
        
        // running balance after each transaction
        TableColumn<Transaction, String> balCol = new TableColumn<>("Balance After");
        balCol.setCellValueFactory(d -> new SimpleStringProperty(
                "₱" + String.format("%.2f", d.getValue().getRunningBalance())));
        balCol.setMinWidth(110);

        
        
        // description column - can be long so it has a larger min width
        TableColumn<Transaction, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescription()));
        descCol.setMinWidth(200);

        table.getColumns().addAll(idCol, dateCol, typeCol, inCol, outCol, balCol, descCol);
        table.getItems().addAll(transactions); // populate the table with the passed-in list

        sec.getChildren().addAll(lbl, table);
        return sec;
    }

    
    
    
    // this method builds the balance panel which shows the current balance in a colored card
    	// manager also gets Cash In and Cash Out buttons below the balance card
    private static VBox buildBalancePanel(double balance, boolean isManager,
                                           ManualEntryCallback cb) {
        VBox panel = new VBox(12); // 12px gap between panel children
        panel.setStyle(Styles.CARD_PANEL);
        panel.setAlignment(Pos.TOP_CENTER);

        // balance card — purple box with the current balance in large white text
        VBox balCard = new VBox(4);
        balCard.setAlignment(Pos.CENTER);
        balCard.setStyle("-fx-background-color:" + Styles.COLOR_ACCENT
                + ";-fx-background-radius:10;-fx-padding:16;");
        Label balAmt = new Label("₱" + String.format("%.2f", balance));
        balAmt.setStyle("-fx-font-size:24px;-fx-font-weight:bold;-fx-text-fill:white;");
        Label balLbl = new Label("Current Balance");
        balLbl.setStyle("-fx-font-size:12px;-fx-text-fill:rgba(255,255,255,0.85);");
        balCard.getChildren().addAll(balAmt, balLbl);
        panel.getChildren().add(balCard);

        if (isManager) {
            // only the manager can record manual cash entries
            Label manualLbl = new Label("Record Manual Entry");
            manualLbl.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:"
                    + Styles.COLOR_ACCENT + ";");
            panel.getChildren().add(manualLbl);

            // green Cash In button
            Button inBtn = new Button("+ Cash In");
            inBtn.setMaxWidth(Double.MAX_VALUE); // stretch to fill panel width
            inBtn.setStyle("-fx-background-color:#27AE60;-fx-text-fill:white;"
                    + "-fx-font-weight:bold;-fx-background-radius:8;-fx-padding:8;-fx-cursor:hand;");
            inBtn.setOnAction(e -> showManualDialog(true, cb));

            // red Cash Out button
            Button outBtn = new Button("- Cash Out");
            outBtn.setMaxWidth(Double.MAX_VALUE);
            outBtn.setStyle(Styles.BUTTON_DANGER);
            outBtn.setOnAction(e -> showManualDialog(false, cb));

            panel.getChildren().addAll(inBtn, outBtn);
        }
        return panel;
    }

    
    
    
    // this method builds the manual entry dialog which opens when the manager clicks Cash In or Cash Out    
    private static void showManualDialog(boolean isCashIn, ManualEntryCallback cb) {
        Dialog<Void> dlg = new Dialog<>();
        dlg.setTitle(isCashIn ? "Record Cash In" : "Record Cash Out");
        dlg.setHeaderText(isCashIn ? "Enter cash-in details" : "Enter cash-out details");

        ButtonType save = new ButtonType("Record", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        GridPane g = new GridPane();
        g.setHgap(10); g.setVgap(10); g.setPadding(new Insets(16));

     // has an amount field, a category dropdown (preset options), and an optional custom note
        TextField amtField = new TextField();
        amtField.setPromptText("Amount (₱)");
        amtField.setStyle(Styles.TEXT_FIELD);

        // preset description categories — different options for cash in vs cash out
        ComboBox<String> descCombo = new ComboBox<>();
        // if the custom note is filled, it takes priority over the dropdown for the description
        if (isCashIn) {
            descCombo.getItems().addAll(
                    "Capital Injection",
                    "Loan",
                    "Miscellaneous Income",
                    "Other"
            );
        // if neither is provided, a default label is used so the description is never blank
        } else {
            descCombo.getItems().addAll(
                    "Operating Expense",
                    "Miscellaneous Purchase",
                    "Repair / Maintenance",
                    "Utilities",
                    "Other"
            );
        }
        descCombo.setPromptText("Select category…");
        descCombo.setStyle("-fx-background-radius:6;-fx-border-radius:6;"
                + "-fx-border-color:#CE93D8;-fx-font-size:12px;");
        descCombo.setMaxWidth(Double.MAX_VALUE);

        // optional free-text field if none of the presets fit
        TextField customDesc = new TextField();
        customDesc.setPromptText("Custom note (optional)");
        customDesc.setStyle(Styles.TEXT_FIELD);

        int r = 0;
        g.add(new Label("Amount (₱):"),    0, r); g.add(amtField,   1, r++);
        g.add(new Label("Category:"),      0, r); g.add(descCombo,  1, r++);
        g.add(new Label("Custom note:"),   0, r); g.add(customDesc, 1, r);

        dlg.getDialogPane().setContent(g);

        // result converter: builds the description and fires the callback when Record is clicked
        dlg.setResultConverter(btn -> {
            if (btn == save) {
                try {
                    double amount = Double.parseDouble(amtField.getText().trim());
                    if (amount <= 0) return null;

                    // custom note takes priority; combo value used as fallback
                    String custom  = customDesc.getText().trim();
                    String combo   = descCombo.getValue();
                    String desc;
                    if (!custom.isEmpty()) {
                        desc = custom;
                    } else if (combo != null && !combo.isEmpty() && !combo.equals("Other")) {
                        desc = combo;
                    } else {
                        desc = isCashIn ? "Manual cash-in" : "Manual cash-out"; // default fallback
                    }
                    cb.accept(amount, desc, isCashIn); // fire the callback so the controller records it
                } catch (NumberFormatException e) {
                    new Alert(Alert.AlertType.ERROR, "Enter a valid amount.", ButtonType.OK)
                            .showAndWait();
                }
            }
            return null; // Dialog<Void> so we always return null
        });
        dlg.showAndWait(); // blocks until the dialog is closed
    }
}


//References:
	// @FunctionalInterface: https://docs.oracle.com/javase/tutorial/java/javaOO/lambdaexpressions.html
   //switch: https://docs.oracle.com/javase/tutorial/java/nutsandbolts/switch.html
	// ComboBox: https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/ComboBox.html
	//Dialog: https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/Dialog.html
