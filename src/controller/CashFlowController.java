package controller;

import model.sales.Transaction;
import model.sales.TransactionType;
import model.user.UserRole;
import util.AppSystem;
import util.SceneManager;
import view.CashFlowView;
import view.SidebarView;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller for the Balance / Cash Flow screen.
 *
 * <h3>Role-based filtering</h3>
 * <ul>
 *   <li><b>Manager</b> – sees all transaction types (SALE, MANUAL_IN, MANUAL_OUT,
 *       RESTOCK, CONVERSION) and can add manual cash entries.</li>
 *   <li><b>Cashier</b> – sees only SALE transactions (their own sales activity).
 *       RESTOCK, CONVERSION, and MANUAL entries are manager-only operations and
 *       are hidden from the cashier view, analogous to how the cashier's inventory
 *       shows only products (not base materials).</li>
 * </ul>
 */
public class CashFlowController {

    private final AppSystem       system;
    private final LoginController loginController;
    private final Runnable        onBack;

    public CashFlowController(AppSystem system, LoginController loginController, Runnable onBack) {
        this.system          = system;
        this.loginController = loginController;
        this.onBack          = onBack;
    }

    public void show() {
        boolean isManager = system.getCurrentUser().getRole() == UserRole.MANAGER;

        // Cashier sees only SALE transactions — same principle as inventory showing
        // only products (not base materials) to the cashier.
        List<Transaction> visibleTransactions = isManager
                ? system.getTransactions()
                : system.getTransactions().stream()
                        .filter(t -> t.getType() == TransactionType.SALE)
                        .collect(Collectors.toList());

        List<SidebarView.NavItem> navItems = isManager
                ? SidebarView.managerNavItems(3,
                        () -> new ManagerDashboardController(system, loginController).show(),
                        () -> new InventoryController(system, loginController, this::show).show(),
                        () -> new MenuController(system, loginController, this::show).show(),
                        this::show,
                        () -> new UsersController(system, loginController, this::show).show())
                : SidebarView.cashierNavItems(2,
                        onBack,
                        () -> new InventoryController(system, loginController, this::show).show(),
                        this::show,
                        onBack);

        SceneManager.getInstance().setTitle("Polymerchism - Cash Flow");
        SceneManager.getInstance().switchTo(
                CashFlowView.build(
                        visibleTransactions, system.getCurrentBalance(),
                        isManager, this::onManualEntry,
                        navItems, this::onLogout, onBack)
        );
    }

    private void onManualEntry(Double amount, String description, Boolean isCashIn) {
        if (amount == null || amount <= 0) return;
        String desc = (description == null || description.isBlank())
                ? (isCashIn ? "Manual cash-in" : "Manual cash-out")
                : description;
        system.addTransaction(
                isCashIn ? TransactionType.MANUAL_IN : TransactionType.MANUAL_OUT,
                amount, desc);
        show();
    }

    private void onLogout() {
        system.logout();
        loginController.showWelcome();
    }
}
