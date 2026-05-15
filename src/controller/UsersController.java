package controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import model.user.Cashier;
import model.user.User;
import model.user.UserRole;
import util.AppSystem;
import util.SceneManager;
import view.SidebarView;
import view.UsersView;

import java.util.List;

/**
 * Controller for the User Management screen (Manager-only).
 *
 * User IDs are generated sequentially via nextUserId()
 * (e.g. USR-003, USR-004, …) instead of random UUIDs.
 */
public class UsersController {

    private final AppSystem       system;
    private final LoginController loginController;
    private final Runnable        onBack;

    public UsersController(AppSystem system, LoginController loginController, Runnable onBack) {
        this.system          = system;
        this.loginController = loginController;
        this.onBack          = onBack;
    }

    // ── Show ──────────────────────────────────────────────────────────────────

    public void show() {
        List<SidebarView.NavItem> navItems = SidebarView.managerNavItems(4,
                () -> new ManagerDashboardController(system, loginController).show(),
                () -> new InventoryController(system, loginController, this::show).show(),
                () -> new MenuController(system, loginController, this::show).show(),
                () -> new CashFlowController(system, loginController, this::show).show(),
                this::show);

        SceneManager.getInstance().setTitle("Polymerchism – User Management");
        SceneManager.getInstance().switchTo(
                UsersView.build(system.getUsers(), buildCb(), navItems,
                        this::onLogout, onBack));
    }

    // ── Callbacks ─────────────────────────────────────────────────────────────

    private UsersView.UserActionCallback buildCb() {
        return new UsersView.UserActionCallback() {
            public void onAddCashier()        { handleAdd();       }
            public void onEditUser(User u)    { handleEdit(u);     }
            public void onDeleteUser(User u)  { handleDelete(u);   }
        };
    }

    // ── Add Cashier ───────────────────────────────────────────────────────────

    /**
     * Opens the Add Cashier dialog and, on confirmation (if existing or not), creates a new 
     * Cashier with a sequential ID (USR-003, USR-004, …).
     * 
     * .anyMatch() returns true if found match from stream
     * 
     * .equalsIgnoreCase() is for case-sensitive comparisons
     */
    private void handleAdd() {
        UsersView.UserFormResult r = UsersView.showAddCashierDialog();
        if (r == null) return;

        boolean dup = system.getUsers().stream()
                .anyMatch(u -> u.getUsername().equalsIgnoreCase(r.username));
        if (dup) {
            showAlert(Alert.AlertType.ERROR,
                    "Username \"" + r.username + "\" is already taken.");
            return;
        }

        /*
         * new Cashier object is created using sequential ID from 
         * appsystem counter and added to the system*/
        Cashier cashier = new Cashier(
                system.nextUserId(), r.username, r.password, r.displayName);
        system.addCashier(cashier);

        showAlert(Alert.AlertType.INFORMATION,
                "Cashier \"" + r.displayName + "\" created successfully.");
        show();
    }

    // ── Edit User ─────────────────────────────────────────────────────────────

    /**
     * similar to handleAdd(), but adds a .filter()
     * this excludes user to be edited from the duplicate check 
     * > if this is not done, the user will be detected as duplicate if username is not changed
     * 
     * Opens the Edit User dialog. Username, display name, and optionally
     * password can be updated. 
     * 
     * @param user User to edit
     */
    private void handleEdit(User user) {
        UsersView.UserFormResult r = UsersView.showEditUserDialog(user);
        if (r == null) return;

        boolean dup = system.getUsers().stream()
                .filter(u -> !u.getUserId().equals(user.getUserId()))
                .anyMatch(u -> u.getUsername().equalsIgnoreCase(r.username));
        if (dup) {
            showAlert(Alert.AlertType.ERROR,
                    "Username \"" + r.username + "\" is already taken.");
            return;
        }

        user.setUsername(r.username);
        user.setDisplayName(r.displayName);
        if (r.password != null && !r.password.isBlank()) {
            user.setPassword(r.password);
        }
        new util.PersistenceHandler(system).saveUsers();
        showAlert(Alert.AlertType.INFORMATION,
                "User \"" + r.displayName + "\" updated.");
        show();
    }

    // ── Delete User ───────────────────────────────────────────────────────────

    /**
     * Asks for confirmation and removes the user. The Manager account cannot
     * be deleted.
     *
     * @param user User to delete
     */
    private void handleDelete(User user) {
    
        if (user.getRole() == UserRole.MANAGER) {
            showAlert(Alert.AlertType.WARNING, "Cannot delete the Manager account.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete account for \"" + user.getDisplayName() + "\"?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                system.removeUser(user.getUserId());
                show();
            }
        });
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void onLogout() {
        system.logout();
        loginController.showWelcome();
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert a = new Alert(type, message, ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }
}