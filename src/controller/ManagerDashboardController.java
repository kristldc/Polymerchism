package controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;
import model.inventory.BaseMaterial;
import model.inventory.Item;
import model.menu.Product;
import model.sales.TransactionType;
import util.AppSystem;
import util.SceneManager;
import view.InventoryView;
import view.ManagerDashboardView;
import view.MenuView;
import view.SidebarView;
import view.UsersView;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller for the Manager Dashboard.
 *
 * <h3>Stat cards</h3>
 * <ul>
 *   <li><b>Total Sales Today</b>  – sum of SALE amounts for today's calendar date.</li>
 *   <li><b>Current Balance</b>    – live running cash balance.</li>
 *   <li><b>Total Transactions</b> – ALL transaction records (every type).</li>
 * </ul>
 *
 * <h3>Quick Actions</h3>
 * Each button is a direct shortcut that does NOT duplicate the sidebar (which
 * already navigates to module landing pages).  Instead of navigating away,
 * some actions show an inline dialog so the manager never leaves the dashboard:
 *
 * <ul>
 *   <li><b>📥 Restock Base Materials</b> – shows a two-step inline dialog
 *       (pick material → enter quantity).  On confirm calls
 *       {@link AppSystem#restockBaseMaterial} and refreshes the dashboard.
 *       If the manager needs the full inventory table they can use the sidebar.</li>
 *   <li><b>➕ Add Product</b> – shows the Add Product dialog inline.  On save,
 *       persists and refreshes the dashboard.</li>
 *   <li><b>🔄 Convert Materials</b> – navigates to the Convert Materials screen
 *       (too complex for an inline dialog).</li>
 *   <li><b>💸 Record Cash Entry</b> – navigates to the Cash Flow screen.</li>
 *   <li><b>👤 Add Cashier</b> – shows the Add Cashier dialog inline.  On save,
 *       persists and refreshes the dashboard.</li>
 * </ul>
 */
public class ManagerDashboardController {

    private final AppSystem       system;
    private final LoginController loginController;

    public ManagerDashboardController(AppSystem system, LoginController loginController) {
        this.system          = system;
        this.loginController = loginController;
    }

    // ── Show ──────────────────────────────────────────────────────────────────

    /**
     * Builds and displays the Manager Dashboard scene.
     * Computes all stat values and wires all quick-action runnables before
     * delegating layout to {@link ManagerDashboardView}.
     */
    public void show() {
        String name       = system.getCurrentUser().getDisplayName();
        double salesToday = computeSalesToday();
        double balance    = system.getCurrentBalance();
        long   txns       = system.getTotalTransactionCount();

        List<String> lowMaterials = system.getInventory().getBaseMaterials().stream()
                .filter(Item::isLowStock).map(Item::getName).collect(Collectors.toList());
        List<String> lowProducts  = system.getMenu().getAllProducts().stream()
                .filter(Item::isLowStock).map(Item::getName).collect(Collectors.toList());

        String topProduct = getTopSellingProduct();
        String topCashier = getTopCashier();

        // Sidebar — module-level navigation (distinct from quick actions)
        List<SidebarView.NavItem> navItems = SidebarView.managerNavItems(
                this::show,
                () -> new InventoryController(system, loginController, this::show).show(),
                () -> new MenuController(system, loginController, this::show).show(),
                () -> new CashFlowController(system, loginController, this::show).show(),
                () -> new UsersController(system, loginController, this::show).show());

        // ── Quick-action runnables ─────────────────────────────────────────────

        // 📥 Restock Base Materials — inline dialog, stays on dashboard
        Runnable onRestock = this::showInlineRestockDialog;

        // ➕ Add Product — inline dialog, stays on dashboard
        Runnable onAddProduct = this::showInlineAddProductDialog;

        // 🔄 Convert Materials — navigates to Convert screen (too complex inline)
        Runnable onConvert = () ->
                new ConvertMaterialsController(system, loginController, this::show).show();

        // 💸 Record Cash Entry — navigates to Cash Flow screen
        Runnable onRecordCash = () ->
                new CashFlowController(system, loginController, this::show).show();

        // 👤 Add Cashier — inline dialog, stays on dashboard
        Runnable onAddCashier = this::showInlineAddCashierDialog;

        // "→ Go to Inventory" button in the alert panel
        Runnable onInventory = () ->
                new InventoryController(system, loginController, this::show).show();

        SceneManager.getInstance().setTitle("Polymerchism – Manager Dashboard");
        SceneManager.getInstance().switchTo(
                ManagerDashboardView.build(
                        name, salesToday, balance, txns,
                        lowMaterials, lowProducts,
                        topProduct, topCashier,
                        onRestock, onAddProduct, onConvert, onRecordCash, onAddCashier,
                        onInventory,
                        navItems,
                        this::onLogout));
    }

    // ── Inline: Restock Base Materials ───────────────────────────────────────

    /**
     * Shows a two-step inline restock dialog directly on the dashboard.
     *
     * <p>Step 1 – The manager picks a base material from a {@link ChoiceDialog}
     * populated with all current base materials.</p>
     * <p>Step 2 – The manager enters a quantity.  The total cost is shown in a
     * confirmation dialog before the restock is committed.</p>
     *
     * On success, {@link AppSystem#restockBaseMaterial} is called (records a
     * RESTOCK cash-out and saves all data) and the dashboard refreshes.
     *
     * If the manager needs to see the full inventory table they can navigate
     * there via the sidebar.
     */
    private void showInlineRestockDialog() {
        List<BaseMaterial> materials = system.getInventory().getBaseMaterials();
        if (materials.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION,
                    "No base materials in inventory yet.");
            return;
        }

        // Build display names for the choice list
        List<String> names = materials.stream()
                .map(m -> m.getName() + "  (stock: " + m.getStockQuantity() + ")")
                .collect(Collectors.toList());

        javafx.scene.control.ChoiceDialog<String> pick = new javafx.scene.control.ChoiceDialog<>(
                names.get(0), names);
        pick.setTitle("Restock Base Material");
        pick.setHeaderText("Select a base material to restock:");
        pick.setContentText("Material:");

        pick.showAndWait().ifPresent(choice -> {
            // Reverse-lookup the material by matching display string
            int idx = names.indexOf(choice);
            if (idx < 0) return;
            BaseMaterial material = materials.get(idx);

            // Step 2: quantity input
            TextInputDialog qtyDlg = new TextInputDialog();
            qtyDlg.setTitle("Restock: " + material.getName());
            qtyDlg.setHeaderText("Current stock: " + material.getStockQuantity()
                    + "  |  Unit cost: ₱" + String.format("%.2f", material.getUnitCost()));
            qtyDlg.setContentText("Quantity to add:");
            qtyDlg.showAndWait().ifPresent(input -> {
                try {
                    int qty = Integer.parseInt(input.trim());
                    if (qty <= 0) { showAlert(Alert.AlertType.ERROR, "Enter a positive quantity."); return; }

                    double totalCost = material.getUnitCost() * qty;
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                            "Restocking " + qty + " × " + material.getName()
                            + "\nTotal cost: ₱" + String.format("%.2f", totalCost)
                            + " will be deducted from the cash balance.\n\nProceed?",
                            ButtonType.YES, ButtonType.NO);
                    confirm.setHeaderText("Confirm Restock");
                    confirm.showAndWait().ifPresent(btn -> {
                        if (btn != ButtonType.YES) return;
                        system.restockBaseMaterial(material, qty);
                        showAlert(Alert.AlertType.INFORMATION,
                                qty + " unit(s) added to " + material.getName()
                                + ".\nNew stock: " + material.getStockQuantity()
                                + ".\nCash out: ₱" + String.format("%.2f", totalCost));
                        show(); // refresh dashboard stats
                    });
                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.ERROR, "Enter a valid integer.");
                }
            });
        });
    }

    // ── Inline: Add Product ───────────────────────────────────────────────────

    /**
     * Shows the Add Product dialog directly on the dashboard.
     * Reuses {@link MenuView#showProductDialog(Product)} so the form is
     * identical to the one in Menu Management.
     * On save, the product is added to the menu and inventory, persisted,
     * and the dashboard refreshes.
     */
    private void showInlineAddProductDialog() {
        MenuView.MenuFormResult r = MenuView.showProductDialog(null);
        if (r == null) return;

        // Check for duplicate name
        boolean dup = system.getMenu().getAllProducts().stream()
                .anyMatch(p -> p.getName().equalsIgnoreCase(r.name));
        if (dup) {
            showAlert(Alert.AlertType.ERROR,
                    "A product named \"" + r.name + "\" already exists.");
            return;
        }

        long count = system.getMenu().getAllProducts().size() + 1;
        String id  = String.format("PRD-%03d", count);

        // MenuFormResult.imagePath is the full path string as entered in the dialog
        Product p = new Product(
                id, r.name,
                r.productType.name().replace("_", " "),
                r.theme + " themed " + r.productType.name().toLowerCase(),
                r.stockQuantity, r.theme, r.productType, r.size,
                r.imagePath.isEmpty() ? "assets/images/placeholder.png" : r.imagePath,
                r.isAvailable, r.profitPercentage);

        system.getMenu().addMenuItem(p);
        system.getInventory().addItem(p);
        new util.PersistenceHandler(system).saveAll();

        showAlert(Alert.AlertType.INFORMATION,
                "Product \"" + r.name + "\" added successfully.");
        show();
    }

    // ── Inline: Add Cashier ───────────────────────────────────────────────────

    /**
     * Shows the Add Cashier dialog directly on the dashboard.
     * Reuses {@link UsersView#showAddCashierDialog()} so the form is
     * identical to the one in User Management.
     * On save, the cashier is created with a sequential ID, persisted,
     * and the dashboard refreshes.
     */
    private void showInlineAddCashierDialog() {
        UsersView.UserFormResult r = UsersView.showAddCashierDialog();
        if (r == null) return;

        boolean dup = system.getUsers().stream()
                .anyMatch(u -> u.getUsername().equalsIgnoreCase(r.username));
        if (dup) {
            showAlert(Alert.AlertType.ERROR,
                    "Username \"" + r.username + "\" is already taken.");
            return;
        }

        model.user.Cashier cashier = new model.user.Cashier(
                system.nextUserId(), r.username, r.password, r.displayName);
        system.addCashier(cashier);

        showAlert(Alert.AlertType.INFORMATION,
                "Cashier \"" + r.displayName + "\" created successfully.");
        show();
    }

    // ── Stat helpers ──────────────────────────────────────────────────────────

    /**
     * Returns the sum of all SALE transactions whose timestamp is today.
     *
     * @return Today's total sales revenue in Philippine Pesos
     */
    private double computeSalesToday() {
        LocalDate today = LocalDate.now();
        return system.getTransactions().stream()
                .filter(t -> t.getType() == TransactionType.SALE)
                .filter(t -> t.getTimestamp().toLocalDate().equals(today))
                .mapToDouble(t -> t.getAmount())
                .sum();
    }

    /**
     * Returns the name of the product with the highest total revenue across
     * all completed orders, or "No sales yet" if none exist.
     *
     * @return Best-selling product name
     */
    private String getTopSellingProduct() {
        return system.getOrders().stream()
                .flatMap(o -> o.getOrderEntries().stream())
                .collect(Collectors.groupingBy(
                        e -> e.getProduct().getName(),
                        Collectors.summingDouble(e -> e.getSubtotal())))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("No sales yet");
    }

    /**
     * Returns the display name of the cashier who has processed the most orders,
     * or "No sales yet" if no orders exist.
     *
     * @return Top cashier display name
     */
    private String getTopCashier() {
        return system.getOrders().stream()
                .collect(Collectors.groupingBy(
                        o -> o.getCashier().getDisplayName(),
                        Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("No sales yet");
    }

    // ── Logout ────────────────────────────────────────────────────────────────

    /** Clears the current session and returns to the Welcome/Login screen. */
    private void onLogout() {
        system.logout();
        loginController.showWelcome();
    }

    // ── Alert helper ──────────────────────────────────────────────────────────

    private void showAlert(Alert.AlertType type, String message) {
        Alert a = new Alert(type, message, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
