package controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import model.inventory.Item;
import model.menu.Product;
import model.menu.ProductType;
import model.sales.Order;
import model.sales.OrderEntry;
import model.user.Cashier;
import util.AppSystem;
import util.SceneManager;
import view.CashierDashboardView;
import view.ReceiptView;
import view.SidebarView;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controller for the Cashier Dashboard.
 *
 * Manages the active order, product grid filtering, checkout flow, and screen navigation. 
 * VAT (5 %) is applied on the order subtotal in compute total; 
 * the cashier controller is not responsible for tax calculation.
 *
 * Order IDs are generated sequentially (e.g. ORD-001, ORD-002, …) instead of random UUIDs.
 * 
 * this is only when the Cashier logs in
 * 
 * Mix of view of customers and cashier.
 */
public class CashierDashboardController {
	// references should be final
    private final AppSystem       system;
    private final LoginController loginController;

    /** The in-progress order. Replaced by a fresh order after each checkout.*/
    private Order       activeOrder;
    /** Currently active product-type filter; null = show all. */
    private ProductType currentFilter = null;

    public CashierDashboardController(AppSystem system, LoginController loginController) {
        this.system          = system;
        this.loginController = loginController;
        startNewOrder(); // this prepares empty order
    }

    // ── Show ──────────────────────────────────────────────────────────────────

    /**
     * Builds and displays the Cashier Dashboard scene.
     * Called on initial load and after any state change (product click,
     * item removal, filter change, checkout). Does this only when the user that logged in is a cashier
     */
    public void show() {
        Cashier cashier = (Cashier) system.getCurrentUser();

        
        List<Product>    products  = getFilteredProducts();
        List<OrderEntry> entries   = activeOrder.getOrderEntries();
        double subtotal            = activeOrder.getSubtotal();
        double taxAmount           = activeOrder.getTaxAmount();
        double total               = activeOrder.computeTotal();

        // Low-stock alerts include BOTH products and base materials for the cashier
        /*Collects all low-stock items' names and put it on a list
         * */
        List<String> lowStock = system.getInventory().getLowStockItems()
                .stream().map(Item::getName).collect(Collectors.toList());
      
        /*Creates list of navigation items for the sidebar
         * .NavItem is a nested class inside SidebarView. Each holds a label annd an action
         * */
        List<SidebarView.NavItem> navItems = SidebarView.cashierNavItems(0,
                this::onSellMerch,
                this::goToInventory,
                this::goToCashFlow,
                this::onLogout);

        /*Retrieves the single shared instance of SceneManager
         * sets title and replaces the screen with a new scene built by the view [view.build()]
         * */
        SceneManager.getInstance().setTitle("Polymerchism – Cashier Dashboard");
        SceneManager.getInstance().switchTo(
                CashierDashboardView.build(
                        cashier.getDisplayName(),
                        products,
                        entries,
                        subtotal, taxAmount, total,
                        lowStock,
                        this::onProductClicked,
                        this::onRemoveEntry,
                        this::onCheckout,
                        // Product-type filter callbacks wired to sidebar buttons
                        () -> { currentFilter = null;                show(); },
                        () -> { currentFilter = ProductType.SHIRT;   show(); },
                        () -> { currentFilter = ProductType.TOTE_BAG; show(); },
                        () -> { currentFilter = ProductType.PIN;     show(); },
                        this::goToInventory,
                        navItems,
                        this::onLogout));
    }

    // ── Product Click ─────────────────────────────────────────────────────────

    /**
     * Adds the clicked product to the active order (or increments quantity if
     * already present). Shows a warning if the item is unavailable or out of stock.
     *
     * @param product Product card that was clicked
     */
    private void onProductClicked(Product product) {
        if (!product.isAvailable()) {
            showAlert(Alert.AlertType.WARNING, "This item is currently unavailable.");
            return;
        }
        if (product.getStockQuantity() <= 0) {
            showAlert(Alert.AlertType.WARNING, "This item is out of stock.");
            return;
        }

        Optional<OrderEntry> existing = activeOrder.getOrderEntries().stream()
                .filter(e -> e.getProduct().getItemId().equals(product.getItemId()))
                .findFirst();

        if (existing.isPresent()) {
            int newQty = existing.get().getQuantity() + 1;
            if (newQty > product.getStockQuantity()) {
                showAlert(Alert.AlertType.WARNING,
                        "Cannot add more. Only " + product.getStockQuantity() + " in stock.");
                return;
            }
            existing.get().setQuantity(newQty);
        } else {
            activeOrder.addEntry(new OrderEntry(product, 1, product.computeSellingPrice()));
        }
        show();
    }

    // ── Remove Entry ──────────────────────────────────────────────────────────

    /**
     * Removes an order line item by product ID.
     *
     * @param productId ID of the product to remove from the active order
     */
    private void onRemoveEntry(String productId) {
        activeOrder.removeEntry(productId);
        show();
    }

    // ── Checkout ─────────────────────────────────────────────────────────────

    /**
     * Finalises the active order:
     *   Validates the order and tendered amount.
     *   Delegates to processOrder which deducts stock, and records SALE
     *   Shows the receipt.
     *   Then starts a fresh order.
     *
     * @param amountTendered Cash amount entered by the cashier
     */
    private void onCheckout(double amountTendered) {
        if (!activeOrder.isValid()) {
            showAlert(Alert.AlertType.ERROR,
                    "Order is invalid. Check that all items are available and in stock.");
            return;
        }
        try {
            activeOrder.setAmountTendered(amountTendered);
        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, e.getMessage());
            return;
        }
        try {
            system.processOrder(activeOrder);
        } catch (IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, "Order processing failed: " + e.getMessage());
            return;
        }

        ReceiptView.show(activeOrder);
        startNewOrder();
        show();
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Navigate to the read-only inventory view. */
    private void goToInventory() {
        new InventoryController(system, loginController, this::show).show();
    }

    /**
     * Navigate to the Cash Flow screen.
     * The cashier view of Cash Flow shows only SALE transactions
     * (filtered in CashFlowController), not restocks or manual entries.
     */
    private void goToCashFlow() {
        new CashFlowController(system, loginController, this::show).show();
    }

    /** Reset filter and return to the full product grid. */
    private void onSellMerch() {
        currentFilter = null;
        show();
    }
    
    /* Resets the order on log out, and returns to welcome screen.*/
    private void onLogout() {
        system.logout();
        startNewOrder();
        loginController.showWelcome();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Creates a new empty order with the next sequential order ID.
     * Called after successful checkout and on logout.
     */
    private void startNewOrder() {
        activeOrder = new Order(
                system.nextOrderId(),
                LocalDateTime.now(),
                (Cashier) system.getCurrentUser());
    }

    /** Returns the product list filtered by currentFilter. */
    private List<Product> getFilteredProducts() {
        List<Product> all = system.getMenu().getAllProducts();
        if (currentFilter == null) return all;
        return all.stream()
                .filter(p -> p.getProductType() == currentFilter)
                .collect(Collectors.toList());
    }
    
    /* Displays alert which gets used throughout the controller to avoid too much repetition*/
    private void showAlert(Alert.AlertType type, String message) {
        Alert a = new Alert(type, message, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
