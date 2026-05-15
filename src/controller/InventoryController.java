package controller;

import javafx.scene.control.*;
import model.inventory.BaseMaterial;
import model.inventory.Item;
import model.menu.Product;
import model.user.UserRole;
import util.AppSystem;
import util.PersistenceHandler;
import util.SceneManager;
import view.InventoryView;
import view.SidebarView;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller for the Inventory screen.
 *
 * <h3>Tab-persistence fix</h3>
 * The manager view uses a {@link javafx.scene.control.TabPane} with two tabs:
 * <ol>
 *   <li>Product Inventory (index 0)</li>
 *   <li>Base Material Inventory (index 1)</li>
 * </ol>
 * Because every action calls {@link #show()} which rebuilds the entire scene,
 * the previously active tab would always reset to index 0 (Products).  This is
 * fixed by keeping an {@link #activeTabIndex} field that is updated via a
 * tab-change listener wired in the view, and passed back into
 * {@link InventoryView#build} so the correct tab is re-selected on rebuild.
 *
 * <h3>Entry points</h3>
 * <ul>
 *   <li>{@link #show()}             – opens on whichever tab was last active
 *       (or Products if first load).</li>
 *   <li>{@link #showMaterialsTab()} – always opens on the Base Material tab
 *       (used by the Manager Dashboard "Restock Base Materials" quick action).</li>
 * </ul>
 *
 * <h3>Restock routing</h3>
 * All restocks go through {@link AppSystem#restockBaseMaterial} which
 * records a RESTOCK cash-out automatically.  Never call
 * {@code material.addStock()} directly.
 */
public class InventoryController {

    private final AppSystem       system;
    private final LoginController loginController;
    private final Runnable        onBack;

    // ── Per-tab filter state ──────────────────────────────────────────────────
    private String productSearch    = "";
    private String productCategory  = "All";
    private String productQtySort   = "";

    private String materialSearch   = "";
    private String materialCategory = "All";
    private String materialQtySort  = "";

    /**
     * Index of the currently active tab (0 = Products, 1 = Base Materials).
     * Persisted across {@link #show()} rebuilds so the user stays on the
     * same tab after every action.
     */
    private int activeTabIndex = 0;

    public InventoryController(AppSystem system, LoginController loginController, Runnable onBack) {
        this.system          = system;
        this.loginController = loginController;
        this.onBack          = onBack;
    }

    // ── Show ──────────────────────────────────────────────────────────────────

    /**
     * Builds and displays the Inventory scene, restoring the last active tab.
     * Called on first load and after every data-mutating action.
     */
    public void show() {
        showTab(activeTabIndex);
    }

    /**
     * Opens the Inventory screen and selects the Base Material Inventory tab
     * (index 1).  Called by the Manager Dashboard "Restock Base Materials"
     * quick action so the user lands on the correct tab without an extra click.
     */
    public void showMaterialsTab() {
        activeTabIndex = 1;
        show();
    }

    // ── Internal show ─────────────────────────────────────────────────────────

    private void showTab(int tabIndex) {
        boolean isManager = system.getCurrentUser().getRole() == UserRole.MANAGER;

        List<Item> products  = getFilteredProducts();
        List<Item> materials = getFilteredMaterials();

        List<SidebarView.NavItem> navItems = isManager
                ? SidebarView.managerNavItems(
                        () -> new ManagerDashboardController(system, loginController).show(),
                        this::show,
                        () -> new MenuController(system, loginController, this::show).show(),
                        () -> new CashFlowController(system, loginController, this::show).show(),
                        () -> new UsersController(system, loginController, this::show).show())
                : SidebarView.cashierNavItems(onBack, this::show,
                        () -> new CashFlowController(system, loginController, this::show).show(),
                        this::onLogout);

        SceneManager.getInstance().setTitle("Polymerchism – Inventory");
        SceneManager.getInstance().switchTo(
                InventoryView.build(
                        products, materials, isManager,
                        tabIndex,                    // ← active tab restored here
                        productSearch, productCategory,
                        materialSearch, materialCategory,
                        this::onProductSearch, this::onProductFilter, this::onProductQtySort,
                        this::onMaterialSearch, this::onMaterialFilter, this::onMaterialQtySort,
                        this::onTabChanged,          // ← tab-change listener
                        buildCallbacks(isManager),
                        navItems, this::onLogout, onBack));
    }

    // ── Tab-change callback ───────────────────────────────────────────────────

    /**
     * Called by the view whenever the user switches tabs.
     * Updates {@link #activeTabIndex} so the next {@link #show()} call
     * re-selects the same tab.
     *
     * @param index New tab index (0 = Products, 1 = Base Materials)
     */
    private void onTabChanged(int index) {
        activeTabIndex = index;
    }

    // ── Product tab handlers ──────────────────────────────────────────────────

    private void onProductSearch(String query) {
        productSearch = query == null ? "" : query.trim();
        show();
    }

    private void onProductFilter(String category) {
        productCategory = category == null ? "All" : category;
        show();
    }

    private void onProductQtySort() {
        productQtySort = nextSort(productQtySort);
        show();
    }

    // ── Base Material tab handlers ────────────────────────────────────────────

    private void onMaterialSearch(String query) {
        materialSearch = query == null ? "" : query.trim();
        // Keep on materials tab after search
        activeTabIndex = 1;
        show();
    }

    /**
     * Called when the manager picks a filter option in the Base Material tab.
     *
     * <p><b>Critical:</b> this must update {@code materialCategory} — NOT
     * {@code productCategory}.  Updating the wrong field caused the scene to
     * rebuild with changed product filters, making JavaFX select the first
     * matching tab (Products), which looked like the tab was jumping back.</p>
     */
    private void onMaterialFilter(String category) {
        materialCategory = category == null ? "All" : category;
        // Keep on materials tab after filter change
        activeTabIndex = 1;
        show();
    }

    private void onMaterialQtySort() {
        materialQtySort = nextSort(materialQtySort);
        // Keep on materials tab after sort
        activeTabIndex = 1;
        show();
    }

    // ── Filter helpers ────────────────────────────────────────────────────────

    private List<Item> getFilteredProducts() {
        List<Item> items = system.getInventory().getAllItems().stream()
                .filter(i -> i instanceof Product)
                .collect(Collectors.toList());

        if (!productSearch.isEmpty()) {
            String lo = productSearch.toLowerCase();
            items = items.stream()
                    .filter(i -> i.getName().toLowerCase().contains(lo))
                    .collect(Collectors.toList());
        }

        if (!productCategory.equalsIgnoreCase("All")) {
            String token = productCategoryToken(productCategory);
            if (!token.isEmpty()) {
                items = items.stream()
                        .filter(i -> i.getCategory().toLowerCase().contains(token))
                        .collect(Collectors.toList());
            }
        }

        if ("asc".equals(productQtySort)) {
            items = items.stream()
                    .sorted(Comparator.comparingInt(Item::getStockQuantity))
                    .collect(Collectors.toList());
        } else if ("desc".equals(productQtySort)) {
            items = items.stream()
                    .sorted(Comparator.comparingInt(Item::getStockQuantity).reversed())
                    .collect(Collectors.toList());
        }
        return items;
    }

    private String productCategoryToken(String label) {
        if (label == null || label.equalsIgnoreCase("All")) return "";
        switch (label.toLowerCase()) {
            case "tees":  return "tee";
            case "totes": return "tote";
            case "pins":  return "pin";
            default:      return label.toLowerCase();
        }
    }

    private List<Item> getFilteredMaterials() {
        List<Item> items = system.getInventory().getAllItems().stream()
                .filter(i -> i instanceof BaseMaterial)
                .collect(Collectors.toList());
        return applyFilters(items, materialSearch, materialCategoryToken(materialCategory), materialQtySort);
    }

    /**
     * Maps a dropdown label to a lowercase substring token for BASE MATERIAL categories.
     * Base material categories in seed data: "Shirt", "Tote", "Pin".
     *
     * "Tees" → "shirt" because base material category is "Shirt", not "Tee".
     */
    private String materialCategoryToken(String label) {
        if (label == null || label.equalsIgnoreCase("All")) return "";
        switch (label.toLowerCase()) {
            case "tees":  return "shirt";
            case "totes": return "tote";
            case "pins":  return "pin";
            default:      return label.toLowerCase();
        }
    }

    private List<Item> applyFilters(List<Item> items,
                                     String search, String catToken, String qtySort) {
        if (!search.isEmpty()) {
            String lo = search.toLowerCase();
            items = items.stream()
                    .filter(i -> i.getName().toLowerCase().contains(lo))
                    .collect(Collectors.toList());
        }
        if (!catToken.isEmpty()) {
            items = items.stream()
                    .filter(i -> i.getCategory().toLowerCase().contains(catToken))
                    .collect(Collectors.toList());
        }
        if ("asc".equals(qtySort)) {
            items = items.stream()
                    .sorted(Comparator.comparingInt(Item::getStockQuantity))
                    .collect(Collectors.toList());
        } else if ("desc".equals(qtySort)) {
            items = items.stream()
                    .sorted(Comparator.comparingInt(Item::getStockQuantity).reversed())
                    .collect(Collectors.toList());
        }
        return items;
    }

    /** Cycles sort direction: "" → "asc" → "desc" → "". */
    private String nextSort(String current) {
        switch (current) {
            case "asc":  return "desc";
            case "desc": return "";
            default:     return "asc";
        }
    }

    // ── Callbacks ─────────────────────────────────────────────────────────────

    private InventoryView.InventoryActionCallback buildCallbacks(boolean isManager) {
        if (!isManager) {
            return new InventoryView.InventoryActionCallback() {
                public void onAddBaseMaterial()                { }
                public void onEdit(Item i)                     { }
                public void onDelete(Item i)                   { }
                public void onRestockMaterial(BaseMaterial m)  { }
                public void onConvert()                        { }
            };
        }
        return new InventoryView.InventoryActionCallback() {
            public void onAddBaseMaterial()               { handleAddMaterial();  }
            public void onEdit(Item i)                    { handleEdit(i);        }
            public void onDelete(Item i)                  { handleDelete(i);      }
            public void onRestockMaterial(BaseMaterial m) { handleRestock(m);     }
            public void onConvert()                       { openConvertScreen();  }
        };
    }

    // ── Add Base Material ─────────────────────────────────────────────────────

    /**
     * Opens the Add Base Material dialog. On save, creates a new
     * {@link BaseMaterial} with a sequential ID and persists inventory.
     * After saving, stays on the Base Material tab.
     */
    private void handleAddMaterial() {
        InventoryView.BaseMaterialFormResult r = InventoryView.showBaseMaterialDialog(null);
        if (r == null) return;

        long matCount = system.getInventory().getAllItems().stream()
                .filter(i -> i instanceof BaseMaterial).count() + 1;
        String id = String.format("MAT-%03d", matCount);

        BaseMaterial m = new BaseMaterial(id, r.name, r.category, r.description,
                r.unitCost, r.stockQuantity,
                r.unit.isEmpty() ? "piece" : r.unit);

        system.getInventory().addItem(m);
        new PersistenceHandler(system).saveInventory();
        showInfo("Base Material Added", r.name + " added successfully.");
        activeTabIndex = 1;   // stay on base material tab
        show();
    }

    // ── Edit ──────────────────────────────────────────────────────────────────

    /**
     * Opens the appropriate edit dialog for the item type.
     * After saving, returns to the same tab the item came from.
     *
     * @param item Item to edit (Product or BaseMaterial)
     */
    private void handleEdit(Item item) {
        if (item instanceof Product) {
            Product product = (Product) item;
            InventoryView.ProductEditResult r = InventoryView.showProductEditDialog(product);
            if (r == null) return;
            product.setName(r.name);
            product.setProfitPercentage(r.profitPercentage);
            system.getMenu().editMenuItem(product);
            new PersistenceHandler(system).saveAll();
            showInfo("Product Updated", "Product updated successfully.");
            activeTabIndex = 0;   // stay on products tab
            show();
            return;
        }
        if (item instanceof BaseMaterial) {
            BaseMaterial m = (BaseMaterial) item;
            InventoryView.BaseMaterialFormResult r = InventoryView.showBaseMaterialDialog(m);
            if (r == null) return;
            m.setName(r.name);
            m.setCategory(r.category);
            m.setItemDescription(r.description);
            m.setUnitCost(r.unitCost);
            m.setStockQuantity(r.stockQuantity);
            m.setUnit(r.unit);
            new PersistenceHandler(system).saveInventory();
            showInfo("Material Updated", "Base material updated successfully.");
            activeTabIndex = 1;   // stay on base material tab
            show();
        }
    }

    // ── Delete ────────────────────────────────────────────────────────────────

    /**
     * Confirms then deletes the item.
     * If a base material is deleted, all products that require it are marked
     * unavailable so they cannot be sold or converted.
     *
     * @param item Item to delete
     */
    private void handleDelete(Item item) {
        int tabAfterDelete = (item instanceof BaseMaterial) ? 1 : 0;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete \"" + item.getName() + "\"?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn != ButtonType.YES) return;
            if (item instanceof BaseMaterial) {
                List<Product> affected = system.getMenu().getAllProducts().stream()
                        .filter(p -> p.getMaterialsNeeded().stream()
                                .anyMatch(req -> req.getBaseMaterial()
                                        .getItemId().equals(item.getItemId())))
                        .collect(Collectors.toList());
                affected.forEach(p -> p.setAvailability(false));
            }
            system.getInventory().removeItem(item.getItemId());
            new PersistenceHandler(system).saveAll();
            showInfo("Deleted", item.getName() + " deleted.");
            activeTabIndex = tabAfterDelete;
            show();
        });
    }

    // ── Restock ───────────────────────────────────────────────────────────────

    /**
     * Shows the restock quantity prompt for the given material, confirms the
     * total cash-out cost, then delegates to
     * {@link AppSystem#restockBaseMaterial} which handles stock update,
     * RESTOCK transaction recording, and persistence in one atomic call.
     *
     * <b>Never</b> calls {@code material.addStock()} directly — that would
     * bypass the transaction log and the persistence save.
     *
     * After restocking, stays on the Base Material tab.
     *
     * @param material Base material to restock
     */
    private void handleRestock(BaseMaterial material) {
        TextInputDialog dlg = new TextInputDialog();
        dlg.setTitle("Restock Base Material");
        dlg.setHeaderText("Restocking: " + material.getName()
                + "  (current stock: " + material.getStockQuantity() + ")");
        dlg.setContentText("Quantity to add:");
        dlg.showAndWait().ifPresent(input -> {
            try {
                int qty = Integer.parseInt(input.trim());
                if (qty <= 0) { showError("Enter a positive quantity."); return; }

                double totalCost = material.getUnitCost() * qty;
                Alert confirmDlg = new Alert(Alert.AlertType.CONFIRMATION,
                        "Restocking " + qty + " × " + material.getName()
                        + " will deduct ₱" + String.format("%.2f", totalCost)
                        + " from the cash balance.\n\nProceed?",
                        ButtonType.YES, ButtonType.NO);
                confirmDlg.setHeaderText("Confirm Restock");
                confirmDlg.showAndWait().ifPresent(btn -> {
                    if (btn != ButtonType.YES) return;
                    system.restockBaseMaterial(material, qty);
                    showInfo("Restocked",
                            qty + " unit(s) added to " + material.getName()
                            + ".\nNew stock: " + material.getStockQuantity()
                            + "\nCash out: ₱" + String.format("%.2f", totalCost));
                    activeTabIndex = 1;   // stay on base material tab
                    show();
                });
            } catch (NumberFormatException e) {
                showError("Enter a valid integer.");
            }
        });
    }

    // ── Convert ───────────────────────────────────────────────────────────────

    /** Opens the Convert Base Materials → Products screen. */
    private void openConvertScreen() {
        new ConvertMaterialsController(system, loginController, this::show).show();
    }

    // ── Logout ────────────────────────────────────────────────────────────────

    private void onLogout() {
        system.logout();
        loginController.showWelcome();
    }

    // ── Alert helpers ─────────────────────────────────────────────────────────

    private void showInfo(String title, String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        a.setTitle(title); a.setHeaderText(null); a.showAndWait();
    }

    private void showError(String message) {
        Alert a = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        a.setHeaderText(null); a.showAndWait();
    }
}
