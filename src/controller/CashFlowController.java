package controller;

import model.sales.TransactionType;
import model.user.UserRole;
import util.AppSystem;
import util.SceneManager;
import view.CashFlowView;
import view.SidebarView;

import java.util.List;

/**
 * Controller for Balance / Cash Flow screen.
 */
public class CashFlowController {

    private final AppSystem system;
    private final LoginController loginController;
    private final Runnable onBack;

    public CashFlowController(AppSystem system, LoginController loginController, Runnable onBack) {
        this.system=system; this.loginController=loginController; this.onBack=onBack;
    }

    public void show() {
        boolean isManager = system.getCurrentUser().getRole() == UserRole.MANAGER;

        List<SidebarView.NavItem> navItems = isManager
                ? SidebarView.managerNavItems(
                        () -> new ManagerDashboardController(system, loginController).show(),
                        () -> new InventoryController(system, loginController, this::show).show(),
                        () -> new MenuController(system, loginController, this::show).show(),
                        this::show,
                        () -> new UsersController(system, loginController, this::show).show())
                : SidebarView.cashierNavItems(onBack, onBack, onBack);

        SceneManager.getInstance().setTitle("Polymerchism - Cash Flow");
        SceneManager.getInstance().switchTo(
                CashFlowView.build(
                        system.getTransactions(), system.getCurrentBalance(),
                        isManager, this::onManualEntry,
                        navItems, this::onLogout, onBack)
        );
    }

    private void onManualEntry(Double amount, String description, Boolean isCashIn) {
        if (amount==null||amount<=0) return;
        String desc = (description==null||description.isBlank())
                ? (isCashIn?"Manual cash-in":"Manual cash-out") : description;
        system.addTransaction(isCashIn ? TransactionType.MANUAL_IN : TransactionType.MANUAL_OUT,
                amount, desc);
        show();
    }

    private void onLogout() { system.logout(); loginController.showWelcome(); }
}
