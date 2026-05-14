package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Reusable sidebar navigation panel used by all post-login screens.
 * Shows: logo placeholder, nav buttons, logout button at the bottom.
 */
public class SidebarView {

    public static class NavItem {
        public final String label;
        public final Runnable action;
        public NavItem(String label, Runnable action) { this.label = label; this.action = action; }
    }

    public static VBox build(List<NavItem> navItems, Runnable onLogout) {
        VBox sidebar = new VBox(4);
        sidebar.setStyle(Styles.SIDEBAR_BG);
        sidebar.setPrefWidth(180);
        sidebar.setMinWidth(160);
        sidebar.setPadding(new Insets(16, 8, 16, 8));
        sidebar.setAlignment(Pos.TOP_CENTER);

        // Logo area
        VBox logo = LoginView.buildLogoArea(200, 200, "src/assets/images/logo_login.png");
        VBox.setMargin(logo, new Insets(0, 0, 12, 0));
        sidebar.getChildren().add(logo);

        // Divider
        Label sep = new Label();
        sep.setStyle("-fx-border-color: rgba(255,255,255,0.3); -fx-border-width: 0 0 1 0; " +
                "-fx-min-height: 1; -fx-max-height: 1;");
        sep.setMaxWidth(Double.MAX_VALUE);
        sidebar.getChildren().add(sep);
        VBox.setMargin(sep, new Insets(0, 0, 8, 0));

        // Nav buttons
        for (NavItem item : navItems) {
            Button btn = new Button(item.label);
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setStyle(Styles.SIDEBAR_BUTTON);
            btn.setOnMouseEntered(e -> btn.setStyle(Styles.SIDEBAR_BUTTON_HOVER));
            btn.setOnMouseExited(e -> btn.setStyle(Styles.SIDEBAR_BUTTON));
            btn.setOnAction(e -> item.action.run());
            sidebar.getChildren().add(btn);
        }

        // Spacer
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().add(spacer);

        // Logout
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
        logoutBtn.setOnMouseExited(e -> logoutBtn.setStyle(baseStyle));
        logoutBtn.setOnAction(e -> onLogout.run());
        sidebar.getChildren().add(logoutBtn);

        return sidebar;
    }

    /**
     * Cashier sidebar navigation items.
     * Cashiers can: sell merch (dashboard), view inventory (read-only), and
     * view their own sales in Cash Flow (read-only, SALE transactions only).
     *
     * @param onSellMerch      Action for the Sell Merch (dashboard) button
     * @param onViewInventory  Action for the View Inventory (read-only) button
     * @param onCashFlow       Action for the Cash Flow (read-only) button
     * @param onLogout         Unused parameter kept for call-site compatibility;
     *                         logout is handled by the sidebar's built-in button
     */
    public static List<NavItem> cashierNavItems(
            Runnable onSellMerch,
            Runnable onViewInventory,
            Runnable onCashFlow,
            Runnable onLogout
    ) {
        List<NavItem> items = new ArrayList<>();
        items.add(new NavItem("Sell Merch",       onSellMerch));
        items.add(new NavItem("View Inventory",   onViewInventory));
        items.add(new NavItem("Cash Flow",        onCashFlow));
        return items;
    }

    /** Manager sidebar: dashboard + all modules */
    public static List<NavItem> managerNavItems(
            Runnable onDashboard, Runnable onInventory, Runnable onMenu,
            Runnable onCashFlow, Runnable onUsers) {
        List<NavItem> items = new ArrayList<>();
        items.add(new NavItem("Dashboard", onDashboard));
        items.add(new NavItem("Inventory", onInventory));
        items.add(new NavItem("Menu", onMenu));
        items.add(new NavItem("Cash Flow", onCashFlow));
        items.add(new NavItem("Users", onUsers));
        return items;
    }
}
