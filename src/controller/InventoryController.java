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
 * Tab-persistence fix
 * manager view uses tabPane with two tabs:
 * 1. Product Inventory (index 0)
 * 2. Base Material Inventory (index 1)
 * 
 * because every action calls show(), which rebuilds/refreshes entire scene,
 * the previously active tab would always reset to index 0. To fix this, activeTabIndex is kept
 * which is updated via tab-change listener in the view, then passed back into inventoryview,build()
 * so the correct tab is re-selected on rebuild
 * 
 * Entry points
 * show() : opens on whichever tab was last active (or products if first load)
 * showMaterialsTab() : opens on base material tab (used by manager "restock" quick action)
 * 
 * Restock routing:
 * All restocks go through restockBaseMaterial as this automatically records a RESTOCK cash-out
 * 
 * NEVER call material.addStock() directly
 */
public class InventoryController {

    private final AppSystem       system;
    private final LoginController loginController;
    private final Runnable        onBack;

    // ── Per-tab filter state ──────────────────────────────────────────────────
    /*productSearch: current text for products tab, this means no search yet
     * productCategory: all means no filter/s
     * productQtySort: this means unsorted
     * repeat same to materials tab
     * */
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
     * Opens the Inventory screen and selects the Base Material Inventory tab (index 1)
     * Used by ManagerDashboard for restocking quick action
     */
    public void showMaterialsTab() {
        activeTabIndex = 1;
        show();
    }

    // ── Internal show ─────────────────────────────────────────────────────────
    /*
     * Checks if the manager is the one that logged in.
     * InventoryView shows restock buttons for manager, which are read-only for the cashier.*/
    private void showTab(int tabIndex) {
        boolean isManager = system.getCurrentUser().getRole() == UserRole.MANAGER;

        /*
         * Get filtered list for base materials and products for the two separate tables in InventoryView */
        List<Item> products  = getFilteredProducts();
        List<Item> materials = getFilteredMaterials();

        /*
         * Build Sidebar navigation depending on the roel (manager/cashier)
         * manager gets the full navigation, while cashier's is limited */
        List<SidebarView.NavItem> navItems = isManager
                ? SidebarView.managerNavItems(1,
                        () -> new ManagerDashboardController(system, loginController).show(),
                        this::show,
                        () -> new MenuController(system, loginController, this::show).show(),
                        () -> new CashFlowController(system, loginController, this::show).show(),
                        () -> new UsersController(system, loginController, this::show).show())
                : SidebarView.cashierNavItems(1, onBack, this::show,
                        () -> new CashFlowController(system, loginController, onBack).show(),
                        this::onLogout);
        
        /*
         * get/pass all inventory data, filters, and callbacks to build Inventory screen */
        SceneManager.getInstance().setTitle("Polymerchism – Inventory");
        SceneManager.getInstance().switchTo(
                InventoryView.build(
                        products, materials, isManager,
                        tabIndex,                    // ← active tab restored here
                        productSearch, productCategory,
                        materialSearch, materialCategory,
                        this::onProductSearch, this::onProductFilter, this::onProductQtySort,
                        this::onMaterialSearch, this::onMaterialFilter, this::onMaterialQtySort,
                        this::onTabChanged,          // ← tab-change listener, saves tab index when changing tab
                        buildCallbacks(isManager),	// for add, edit, delete, restock actions
                        navItems, this::onLogout, onBack));
    }

    // ── Tab-change callback ───────────────────────────────────────────────────

    /**
     * Called by the view whenever the user switches tabs.
     * Updates {@link #activeTabIndex} so the next {@link #show()} call
     * re-selects the same tab.
     *
     * @param index New tab index (0 = Products, 1 = Base Materials)
     * saves new tab index so the next show() call reopens on the same tab
     */
    private void onTabChanged(int index) {
        activeTabIndex = index;
    }

    // ── Product tab handlers ──────────────────────────────────────────────────

    /*updates then refreshes screen for:
     * > product search text
     * > product category filter
     * 
     * cycles the product quantity sort direction and refreshes the screen */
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
    /*
     * updates the material search text, stay on the tab, then refreshes*/
    private void onMaterialSearch(String query) {
        materialSearch = query == null ? "" : query.trim();
        // Keep on materials tab after search
        activeTabIndex = 1;
        show();
    }

    /**
     * Called when the manager picks a filter option in the Base Material tab.
     * 
     * must update materialCategory and NOT productCategory, otherwise, the
     * screen rebuilds with wrong filters and snaps back to the products tab
     */
    private void onMaterialFilter(String category) {
        materialCategory = category == null ? "All" : category;
        // Keep on materials tab after filter change
        activeTabIndex = 1;
        show();
    }

    /*same as with productqtysort*/
    private void onMaterialQtySort() {
        materialQtySort = nextSort(materialQtySort);
        // Keep on materials tab after sort
        activeTabIndex = 1;
        show();
    }

    // ── Filter helpers ────────────────────────────────────────────────────────
    /*These:
     * gets all products or base materials (getFilteredProducts and getFiltered Materials)
     * and applies the current search, filters, and sort
     * */
    private List<Item> getFilteredProducts() {
        List<Item> items = system.getInventory().getAllItems().stream()
                .filter(i -> i instanceof Product)
                .collect(Collectors.toList());
        return applyFilters(items, productSearch, productCategoryToken(productCategory), productQtySort);
    }

    private List<Item> getFilteredMaterials() {
        List<Item> items = system.getInventory().getAllItems().stream()
                .filter(i -> i instanceof BaseMaterial)
                .collect(Collectors.toList());
        return applyFilters(items, materialSearch, materialCategoryToken(materialCategory), materialQtySort);
    }

    /**
     * Maps a dropdown label to a lowercase substring token for PRODUCT categories.
     * Product categories in seed data: "Tee", "Tote", "Pin".
     * 
     * example: "Tees" to "tee"
     */
    private String productCategoryToken(String label) {
        if (label == null || label.equalsIgnoreCase("All")) return "";
        switch (label.toLowerCase()) {
            case "tees":  return "tee";
            case "totes": return "tote";
            case "pins":  return "pin";
            default:      return label.toLowerCase();
        }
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

    /*
     * Applies search, category token, and qty sort to a list
     * each step is skipped if value isEmpty() aka "All" 
     * search : filter by name
     * catToken : filter by category
     * sort (asc) or sort (desc) : sort by ascending or descending*/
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

    /** Cycles sort direction: "" → "asc" → "desc" → "". 
     * "" means none, so: none → asc → desc → none*/
    private String nextSort(String current) {
        switch (current) {
            case "asc":  return "desc";
            case "desc": return "";
            default:     return "asc";
        }
    }

    // ── Callbacks ─────────────────────────────────────────────────────────────
    /*builds action callbacks for inventory screen
     * if user isCashier (aka !isManager), all actions are empty
     * if user isManager, each action is wired to its handler */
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
     * Opens the Add Base Material dialog. On save, generates a
     *  sequential ID and persists inventory.
     * After saving, stays on the Base Material tab.
     */
    private void handleAddMaterial() {
        InventoryView.BaseMaterialFormResult r = InventoryView.showBaseMaterialDialog(null);
        if (r == null) return;

        /* counts existing materials to generate the sequential ID */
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
     * Opens the appropriate edit dialog for the item type. (product or base material)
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
            
            /*
             * if deleting a base material, find all products that need it
             * and mark them unavailable */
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
     * Shows the restock quantity prompt for the given material,
     * computes and confirms the total cash-out cost, then calls
     * restockBaseMaterial() which handles stock update,
     * RESTOCK transaction recording, and persistence in one atomic call.
     *
     * NEVER call material.addStock() directly as it bypasses the transaction log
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

                /* Calculate the total cost so that the manager can confirm before deducting balance */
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
            	// shown if user typed something that is not a whole number (proper number format)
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
