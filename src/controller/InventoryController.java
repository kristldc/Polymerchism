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
 * <p><b>Manager view</b> – Two tabs (Product Inventory / Base Material Inventory).
 * Each tab has its own independent search/filter/sort state so that actions in
 * one tab do not accidentally redirect to the other.  The dropdown uses
 * human-readable labels ("Tees", "Totes", "Pins") which are mapped to the
 * correct category tokens before filtering:
 * <ul>
 *   <li>Product categories: "Tee", "Tote", "Pin" → labels match directly.</li>
 *   <li>Base material categories: "Shirt", "Tote", "Pin" → "Tees" maps to "shirt",
 *       "Totes" maps to "tote", "Pins" maps to "pin".</li>
 * </ul>
 * Using the same label set for both tabs avoids a confusing split UI while still
 * filtering correctly because each tab calls its own {@code categoryToken()} path.</p>
 *
 * <p><b>Cashier view</b> – Read-only single tab showing Products only.</p>
 *
 * <h3>Restock routing</h3>
 * All restocks go through {@link AppSystem#restockBaseMaterial} which records a
 * RESTOCK cash-out automatically.  Controllers must not call
 * {@code material.addStock()} directly.
 */
public class InventoryController {

    private final AppSystem      system;
    private final LoginController loginController;
    private final Runnable       onBack;

    // ── Per-tab state ──────────────────────────────────────────────────────────
    private String productSearch    = "";
    private String productCategory  = "All";
    private String productQtySort   = "";

    private String materialSearch   = "";
    private String materialCategory = "All";
    private String materialQtySort  = "";

    public InventoryController(AppSystem system, LoginController loginController, Runnable onBack) {
        this.system          = system;
        this.loginController = loginController;
        this.onBack          = onBack;
    }

    // ── Show ──────────────────────────────────────────────────────────────────

    /**
     * Builds and displays the Inventory scene.  Called on first load and after
     * every data-mutating action to refresh the tables.
     */
    public void show() {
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
                : SidebarView.cashierNavItems(onBack, this::show, this::onLogout);

        SceneManager.getInstance().setTitle("Polymerchism – Inventory");
        SceneManager.getInstance().switchTo(
                InventoryView.build(
                        products, materials, isManager,
                        productSearch, productCategory,
                        materialSearch, materialCategory,
                        this::onProductSearch, this::onProductFilter, this::onProductQtySort,
                        this::onMaterialSearch, this::onMaterialFilter, this::onMaterialQtySort,
                        buildCallbacks(isManager),
                        navItems, this::onLogout, onBack));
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
        show();
    }

    /**
     * Called when the manager picks an option in the Base Material tab dropdown.
     * Stores the label as-is; {@link #materialCategoryToken(String)} translates
     * it to the correct category string at filter time.
     *
     * Previously this method updated {@code productCategory} instead of
     * {@code materialCategory}, which caused the view to rebuild with the product
     * filter changed — making it look like the tab had jumped back to Products.
     */
    private void onMaterialFilter(String category) {
        materialCategory = category == null ? "All" : category;
        show();
    }

    private void onMaterialQtySort() {
        materialQtySort = nextSort(materialQtySort);
        show();
    }

    // ── Filter helpers ────────────────────────────────────────────────────────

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
     * Product categories in AppSystem seed data: "Tee", "Tote", "Pin".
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
     * Base material categories in AppSystem seed data: "Shirt", "Tote", "Pin".
     *
     * This is the key fix — the old code called {@code categoryToken()} for both
     * product and material tabs, which mapped "Tees" → "tee" even though base
     * material category is "Shirt" (not "Tee"), causing no results to match and
     * the dropdown appearing to do nothing (or the tab appearing to reset).
     */
    private String materialCategoryToken(String label) {
        if (label == null || label.equalsIgnoreCase("All")) return "";
        switch (label.toLowerCase()) {
            case "tees":  return "shirt";   // base material category = "Shirt"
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

    /** Cycles sort state: "" → "asc" → "desc" → "". */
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
     * Opens the Add Base Material dialog and creates a new {@link BaseMaterial}
     * with a sequential ID.  The new item is saved to inventory.txt.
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
        show();
    }

    // ── Edit ──────────────────────────────────────────────────────────────────

    /**
     * Dispatches to the correct edit dialog based on item type.
     * Products: only name and profit % are editable (selling price is computed).
     * Base materials: all fields are editable.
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
            show();
        }
    }

    // ── Delete ────────────────────────────────────────────────────────────────

    /**
     * Confirms then deletes the item.  If a base material is deleted, dependent
     * products are marked unavailable to prevent invalid sales or conversions.
     */
    private void handleDelete(Item item) {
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
            show();
        });
    }

    // ── Restock ───────────────────────────────────────────────────────────────

    /**
     * Prompts for restock quantity, shows the total cost, then calls
     * {@link AppSystem#restockBaseMaterial} which handles stock update,
     * RESTOCK transaction recording, and persistence.
     *
     * Never calls {@code material.addStock()} directly — that would bypass
     * the transaction log and the persistence save.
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
                    show();
                });
            } catch (NumberFormatException e) {
                showError("Enter a valid integer.");
            }
        });
    }

    // ── Convert ───────────────────────────────────────────────────────────────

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
