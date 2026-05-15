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
 * Manager:
 * > shows transaction log (sale, manual_in, manual_out, restock, conversion)
 *  and provides manual cash entry=
 *  
 * Cashier:
 * > shows only SALE transactions
 * > same as to how cashier only sees product inventory and not base materials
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

        /* Cashier sees only SALE transactions — same principle as inventory showing
        // only products (not base materials) to the cashier.
        /// Manager is the only one that can add manual entries
         */
        List<Transaction> visibleTransactions = isManager
                ? system.getTransactions()
                : system.getTransactions().stream()
                        .filter(t -> t.getType() == TransactionType.SALE)
                        .collect(Collectors.toList());

        /*
         * If manager, use full manager sidebar, else if cashier, only use cashier sidebar
         * 
         * onBack() is passed 3x because cashier has three navigation items, but all goes back to the previous screen */
        List<SidebarView.NavItem> navItems = isManager
                ? SidebarView.managerNavItems(3,
                        () -> new ManagerDashboardController(system, loginController).show(),
                        () -> new InventoryController(system, loginController, this::show).show(),
                        () -> new MenuController(system, loginController, this::show).show(),
                        this::show,
                        () -> new UsersController(system, loginController, this::show).show())
                : SidebarView.cashierNavItems(2,
                        onBack,
                        () -> new InventoryController(system, loginController, onBack).show(),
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

    /*
     * Manual Entry
     * handles manual cash entry from manager:
     * > checks if valid amount, not null, not positive
     * > if there is no description, use default label
     * > if cashin is true, manual_in, if false, manual_out
     * > call appsystem to record transaction, then refresh screen*/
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
