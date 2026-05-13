package controller;

import model.inventory.Item;
import model.sales.TransactionType;
import util.AppSystem;
import util.SceneManager;
import view.ManagerDashboardView;
import view.SidebarView;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller for the Manager Dashboard.
 *
 * <p>Computes summary statistics for the three stat cards:</p>
 * <ul>
 *   <li><b>Total Sales Today</b>   – sum of SALE transactions today.</li>
 *   <li><b>Current Balance</b>      – live running cash balance.</li>
 *   <li><b>Total Transactions</b>  – ALL recorded transactions (every type).</li>
 * </ul>
 *
 * <p>Low-stock alerts are split into base materials (red) and products (orange)
 * so the dashboard can render them in colour-coded sections.</p>
 *
 * <p>Quick Access buttons are now wired and passed through to
 * {@link ManagerDashboardView#build} so the view can display them in the left panel.</p>
 */
public class ManagerDashboardController {

    private final AppSystem       system;
    private final LoginController loginController;

    public ManagerDashboardController(AppSystem system, LoginController loginController) {
        this.system          = system;
        this.loginController = loginController;
    }

    public void show() {
        String name       = system.getCurrentUser().getDisplayName();
        double salesToday = computeSalesToday();
        double balance    = system.getCurrentBalance();
        long   txns       = system.getTotalTransactionCount();

        List<String> lowMaterials = system.getInventory().getBaseMaterials().stream()
                .filter(Item::isLowStock)
                .map(Item::getName)
                .collect(Collectors.toList());

        List<String> lowProducts = system.getMenu().getAllProducts().stream()
                .filter(Item::isLowStock)
                .map(Item::getName)
                .collect(Collectors.toList());

        String topProduct = getTopSellingProduct();
        String topCashier = getTopCashier();

        List<SidebarView.NavItem> navItems = SidebarView.managerNavItems(
                this::show,
                () -> new InventoryController(system, loginController, this::show).show(),
                () -> new MenuController(system, loginController, this::show).show(),
                () -> new CashFlowController(system, loginController, this::show).show(),
                () -> new UsersController(system, loginController, this::show).show()
        );

        // Quick-access runnables (passed through to the view so buttons can be wired)
        Runnable goInventory = () -> new InventoryController(system, loginController, this::show).show();
        Runnable goMenu      = () -> new MenuController(system, loginController, this::show).show();
        Runnable goCashFlow  = () -> new CashFlowController(system, loginController, this::show).show();
        Runnable goUsers     = () -> new UsersController(system, loginController, this::show).show();
        Runnable goConvert   = () -> new ConvertMaterialsController(system, loginController, this::show).show();

        SceneManager.getInstance().setTitle("Polymerchism – Manager Dashboard");
        SceneManager.getInstance().switchTo(
                ManagerDashboardView.build(
                        name, salesToday, balance, txns,
                        lowMaterials, lowProducts,
                        topProduct, topCashier,
                        goInventory, goMenu, goCashFlow, goUsers, goConvert,
                        navItems,
                        this::onLogout
                )
        );
    }

    // ── Stats helpers ─────────────────────────────────────────────────────────

    /** Sums all SALE transactions whose timestamp falls on today's local date. */
    private double computeSalesToday() {
        LocalDate today = LocalDate.now();
        return system.getTransactions().stream()
                .filter(t -> t.getType() == TransactionType.SALE)
                .filter(t -> t.getTimestamp().toLocalDate().equals(today))
                .mapToDouble(t -> t.getAmount())
                .sum();
    }

    /**
     * Returns the name of the product that has generated the most total revenue
     * across all completed orders, or "No sales yet" if none exist.
     */
    private String getTopSellingProduct() {
        return system.getOrders().stream()
                .flatMap(o -> o.getOrderEntries().stream())
                .collect(java.util.stream.Collectors.groupingBy(
                        e -> e.getProduct().getName(),
                        java.util.stream.Collectors.summingDouble(e -> e.getSubtotal())))
                .entrySet().stream()
                .max(java.util.Map.Entry.comparingByValue())
                .map(java.util.Map.Entry::getKey)
                .orElse("No sales yet");
    }

    /**
     * Returns the display name of the cashier who has handled the most orders,
     * or "No sales yet" if no orders exist.
     */
    private String getTopCashier() {
        return system.getOrders().stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        o -> o.getCashier().getDisplayName(),
                        java.util.stream.Collectors.counting()))
                .entrySet().stream()
                .max(java.util.Map.Entry.comparingByValue())
                .map(java.util.Map.Entry::getKey)
                .orElse("No sales yet");
    }

    private void onLogout() {
        system.logout();
        loginController.showWelcome();
    }
}
