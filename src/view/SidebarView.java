package view;

// for padding and spacing
import javafx.geometry.Insets;

// for alignment constants
import javafx.geometry.Pos;

// standard controls
import javafx.scene.control.Button;
import javafx.scene.control.Label;

// layout containers
import javafx.scene.layout.*;

// for building the list of nav items
import java.util.ArrayList;
import java.util.List;



// this class builds the purple left sidebar used on every screen after login.
	// the sidebar is the same across all screens but gets different nav items depending on whether the user type
public class SidebarView {

    // NavItem represents one button in the sidebar navigation
    	// holds the button text and the action that runs when the button is clicked
    	// the controller creates a list of these and passes it to build().
    public static class NavItem {
        public final String label;    // text shown on the button
        public final Runnable action; // what happens when the button is clicked

        public NavItem(String label, Runnable action) {
            this.label  = label;
            this.action = action;
        }
    }

    

    // this method builds and returns the sidebar VBox
    	// navItems is the list of navigation buttons to show
    	// onLogout runs when the Log Out button is clicked
    public static VBox build(List<NavItem> navItems, Runnable onLogout) {

        // VBox with 4px gap between each child
        VBox sidebar = new VBox(4);
        sidebar.setStyle(Styles.SIDEBAR_BG);
        sidebar.setPrefWidth(180);
        sidebar.setMinWidth(160);
        sidebar.setPadding(new Insets(16, 8, 16, 8)); // top right bottom left
        sidebar.setAlignment(Pos.TOP_CENTER);

        
        // logo at the top of the sidebar
        	// buildLogoArea is reused from LoginView so we don't duplicate the image-loading code
        VBox logo = LoginView.buildLogoArea(200, 200, "src/assets/images/logo_login.png");
        VBox.setMargin(logo, new Insets(0, 0, 12, 0)); // 12px bottom margin below logo
        sidebar.getChildren().add(logo);

        // sep = horizontal divider between logo and nav buttons
        	//label with a bottom border instead of an actual Separator for easier styling
        Label sep = new Label();
        sep.setStyle("-fx-border-color: rgba(255,255,255,0.3); -fx-border-width: 0 0 1 0; " +
                "-fx-min-height: 1; -fx-max-height: 1;");
        sep.setMaxWidth(Double.MAX_VALUE); // stretch full width of the sidebar
        sidebar.getChildren().add(sep);
        VBox.setMargin(sep, new Insets(0, 0, 8, 0)); // 8px bottom margin below divider

        
        // loop through each nav item and create a button for it
        for (NavItem item : navItems) {
            Button btn = new Button(item.label);
            btn.setMaxWidth(Double.MAX_VALUE); // stretch button to full sidebar width
            btn.setStyle(Styles.SIDEBAR_BUTTON);

            // swap to hover style when mouse enters, back to default when it leaves
            btn.setOnMouseEntered(e -> btn.setStyle(Styles.SIDEBAR_BUTTON_HOVER));
            btn.setOnMouseExited(e ->  btn.setStyle(Styles.SIDEBAR_BUTTON));

            // eun this nav item's action when the button is clicked
            btn.setOnAction(e -> item.action.run());
            sidebar.getChildren().add(btn);
        }

        // spacer = an empty region that grows to fill all remaining vertical space
        	// pushes the Log Out button to the very bottom of the sidebar
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().add(spacer);

        // log Out button at the bottom — semi-transparent white background
        Button logoutBtn = new Button("Log Out");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        String baseStyle = "-fx-background-color: rgba(255,255,255,0.15); -fx-text-fill: white; " +
                "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 6; " +
                "-fx-padding: 8 12 8 12; -fx-cursor: hand;";
        String hoverStyle = "-fx-background-color: rgba(255,255,255,0.3); -fx-text-fill: white; " +
                "-fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 6; " +
                "-fx-padding: 8 12 8 12; -fx-cursor: hand;";
        logoutBtn.setStyle(baseStyle);
        logoutBtn.setOnMouseEntered(e -> logoutBtn.setStyle(hoverStyle));
        logoutBtn.setOnMouseExited(e ->  logoutBtn.setStyle(baseStyle));
        logoutBtn.setOnAction(e -> onLogout.run());
        sidebar.getChildren().add(logoutBtn);

        return sidebar;
    }


    // this method builds the nav item list for the Cashier sidebar
	    // three options: go to their sales dashboard, view inventory, and view their own sales history in Cash Flow
	    //  Runnable parameters = the action that runs when that nav button is clicked.
    public static List<NavItem> cashierNavItems(
            Runnable onSellMerch,
            Runnable onViewInventory,
            Runnable onCashFlow,
            Runnable onLogout   // kept for call-site compatibility, logout is handled by the build() button
    ) {
        List<NavItem> items = new ArrayList<>();
        items.add(new NavItem("Sell Merch",      onSellMerch));
        items.add(new NavItem("View Inventory",  onViewInventory));
        items.add(new NavItem("Cash Flow",       onCashFlow));
        return items;
    }


    // this method builds the nav item list for the Manager sidebar
    	// five options: their dashboard, inventory, menu, cash flow, and users
    public static List<NavItem> managerNavItems(
            Runnable onDashboard,
            Runnable onInventory,
            Runnable onMenu,
            Runnable onCashFlow,
            Runnable onUsers
    ) {
        List<NavItem> items = new ArrayList<>();
        items.add(new NavItem("Dashboard", onDashboard));
        items.add(new NavItem("Inventory", onInventory));
        items.add(new NavItem("Menu",      onMenu));
        items.add(new NavItem("Cash Flow", onCashFlow));
        items.add(new NavItem("Users",     onUsers));
        return items;
    }
}

// Reference on VGrow: https://openjfx.io/javadoc/17/javafx.graphics/javafx/scene/layout/VBox.html
