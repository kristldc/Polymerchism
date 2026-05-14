package view;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.user.User;

import java.util.List;

// this class builds the User Management screen (manager-only)
	// shows all registered users in a table
	// manager can add cashier accounts, edit user details, and delete cashier accounts
	// manager accounts cannot be deleted (enforced in the Delete button handler)
public class UsersView {

    // this interface defines the user management actions the controller handles
    	// the controller passes implementations of these as lambdas when calling build()
    public interface UserActionCallback {
        void onAddCashier();           // opens the Add Cashier dialog
        void onEditUser(User user);    // opens the Edit User dialog for the selected user
        void onDeleteUser(User user);  // deletes the selected user (cashier only)
    }

    
    
    // this method builds and returns the full User Management scene
    public static Scene build(
            List<User> users,                  // full list of users to display in the table
            UserActionCallback actionCallback,
            List<SidebarView.NavItem> navItems,
            Runnable onLogout,
            Runnable onBack
    ) {
        HBox root = new HBox();
        root.setStyle(Styles.MAIN_BG);
        VBox sidebar = SidebarView.build(navItems, onLogout);
        VBox mainContent = new VBox(0);
        HBox.setHgrow(mainContent, Priority.ALWAYS);

        // toolbar at the top right with the Add Cashier button
        HBox toolbar = new HBox(10);
        toolbar.setPadding(new Insets(10, 16, 8, 16));
        toolbar.setAlignment(Pos.CENTER_RIGHT); // push the button to the right
        toolbar.setStyle("-fx-background-color:" + Styles.COLOR_LIGHT_BG + ";");
        Button add = new Button("+ Add Cashier");
        add.setStyle(Styles.BUTTON_PRIMARY);
        add.setOnAction(e -> actionCallback.onAddCashier());
        toolbar.getChildren().add(add);

        // the user table takes up the rest of the screen
        TableView<User> table = buildTable(users, actionCallback);
        VBox.setVgrow(table, Priority.ALWAYS);

        mainContent.getChildren().addAll(buildHeader(onBack), toolbar, table);
        root.getChildren().addAll(sidebar, mainContent);

        Scene scene = new Scene(root, LoginView.WINDOW_WIDTH, LoginView.WINDOW_HEIGHT);
        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());
        return scene;
    }

    
    
    
    // this method builds the header for users view
    private static HBox buildHeader(Runnable onBack) {
        HBox h = new HBox(12);
        h.setStyle(Styles.HEADER_BG);
        h.setPadding(new Insets(12, 20, 12, 20));
        h.setAlignment(Pos.CENTER_LEFT);
        Button back = new Button("← Back");
        back.setStyle("-fx-background-color:rgba(255,255,255,0.2);-fx-text-fill:white;"
                + "-fx-background-radius:6;-fx-padding:5 12 5 12;-fx-cursor:hand;");
        back.setOnAction(e -> onBack.run());
        Label t = new Label("User Management");
        t.setStyle(Styles.HEADER_TITLE);
        h.getChildren().addAll(back, t);
        return h;
    }

    
    
    
    // this method builds the user table
	    // columns: User ID | Username | Display Name | Role | Actions
	    // Role cell is colour-coded: MANAGER = purple, CASHIER = lighter purple
	    // Actions column has Edit and Delete buttons per row (unlike inventory, this is fine since the list is short)
    @SuppressWarnings("unchecked")
    private static TableView<User> buildTable(List<User> users, UserActionCallback cb) {
        TableView<User> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color:white;-fx-border-color:#D1B3E8;");
        table.setPlaceholder(new Label("No users found."));

        // user ID column
        TableColumn<User, String> idCol = new TableColumn<>("User ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUserId()));
        idCol.setMinWidth(90);

        // username column (what they type at login)
        TableColumn<User, String> unCol = new TableColumn<>("Username");
        unCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUsername()));
        unCol.setMinWidth(140);

        // display name column (shown in the dashboard greeting)
        TableColumn<User, String> dnCol = new TableColumn<>("Display Name");
        dnCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDisplayName()));
        dnCol.setMinWidth(160);

        // role column with colour: MANAGER = bold purple, CASHIER = regular purple
        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRole().name()));
        roleCol.setMinWidth(100);
        roleCol.setCellFactory(col -> new TableCell<User, String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (!empty && v != null) {
                    setText(v);
                    setStyle("MANAGER".equals(v)
                            ? "-fx-text-fill:" + Styles.COLOR_ACCENT + ";-fx-font-weight:bold;"
                            : "-fx-text-fill:" + Styles.COLOR_PRIMARY + ";");
                } else { setText(null); setStyle(""); }
            }
        });

        
        // actions column: Edit and Delete buttons per row
        // Delete is blocked for manager accounts with a warning alert      
        TableColumn<User, Void> actCol = new TableColumn<>("Actions");
        actCol.setMinWidth(180);
        actCol.setCellFactory(col -> new TableCell<User, Void>() {
            private final Button editBtn = new Button("Edit");
            private final Button delBtn  = new Button("Delete");
            private final HBox box = new HBox(8, editBtn, delBtn);
            {
                // instance initializer — sets up button styles and actions when the cell is created
                box.setAlignment(Pos.CENTER);
                editBtn.setStyle(Styles.BUTTON_SECONDARY);
                delBtn.setStyle(Styles.BUTTON_DANGER);

                editBtn.setOnAction(e -> cb.onEditUser(getTableView().getItems().get(getIndex())));

                delBtn.setOnAction(e -> {
                    User u = getTableView().getItems().get(getIndex());
                    // guard clause: manager account cannot be deleted
                    if (u.getRole().name().equals("MANAGER")) {
                        new Alert(Alert.AlertType.WARNING,
                                "Cannot delete the Manager account.", ButtonType.OK)
                                .showAndWait();
                        return; // stop here, don't call the callback
                    }
                    cb.onDeleteUser(u); // safe to delete — it's a cashier account
                });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box); // hide buttons on empty rows
            }
        });

        table.getColumns().addAll(idCol, unCol, dnCol, roleCol, actCol);
        table.getItems().addAll(users);
        return table;
    }

    
   
    
// Dialog entry points
    // these are static methods so the controller can call them without an instance of UsersView
    public static UserFormResult showAddCashierDialog()        { 
    	return showUserDialog(null, false); 
    	}
    
    
    public static UserFormResult showEditUserDialog(User user) { 
    	return showUserDialog(user, true);
    	}

    
    
// this method builds the Dialog: Add Cashier or Edit User
	    // null existing + isEdit=false = Add Cashier (blank form)
	    // non-null existing + isEdit=true = Edit User (pre-filled form)
	    // password field is optional in edit mode — blank means keep the current password
    private static UserFormResult showUserDialog(User existing, boolean isEdit) {
        Dialog<UserFormResult> dlg = new Dialog<>();
        dlg.setTitle(isEdit ? "Edit User" : "Add Cashier");
        dlg.setHeaderText(isEdit ? "Edit user account" : "Create new Cashier account");

        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        GridPane g = new GridPane();
        g.setHgap(10); g.setVgap(10); g.setPadding(new Insets(16));

        TextField unF  = new TextField(existing != null ? existing.getUsername() : "");
        TextField dnF  = new TextField(existing != null ? existing.getDisplayName() : "");
        PasswordField pwF = new PasswordField(); // PasswordField masks input characters

        unF.setPromptText("Login username");
        dnF.setPromptText("Display name (shown in greeting)");
        pwF.setPromptText(isEdit ? "Leave blank to keep current password" : "New password");

        g.add(new Label("Username:"),     0, 0); g.add(unF, 1, 0);
        g.add(new Label("Display Name:"), 0, 1); g.add(dnF, 1, 1);
        g.add(new Label("Password:"),     0, 2); g.add(pwF, 1, 2);

        dlg.getDialogPane().setContent(g);

        dlg.setResultConverter(btn -> {
            if (btn != save) return null;
            String u = unF.getText().trim();
            String d = dnF.getText().trim();
            String p = pwF.getText();
            // username and display name are required
            if (u.isEmpty() || d.isEmpty()) return null;
            // in Add mode, password is also required
            if (!isEdit && p.isEmpty()) return null;
            // in Edit mode, null password means "keep existing" — the controller handles this
            return new UserFormResult(u, d, p.isEmpty() ? null : p);
        });
        return dlg.showAndWait().orElse(null);
    }

    
    
    
    //this method is the data holder read by the controller after the dialog closes
    	// password is null in edit mode if the manager left the field blank (keep existing)
    public static class UserFormResult {
        public final String username, displayName, password;
        public UserFormResult(String u, String d, String p) {
            username = u;
            displayName = d;
            password = p;
        }
    }
}

// Reference on interfaces as callbacks: https://docs.oracle.com/javase/tutorial/java/IandI/createinterface.html
// Reference on Scene: https://openjfx.io/javadoc/21/javafx.graphics/javafx/scene/Scene.html
// Reference on TableCell with buttons: https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/TableCell.html
// Reference on Dialog: https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/Dialog.html
// Reference on PasswordField: https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/PasswordField.html
