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
 * <p>User IDs are generated sequentially via {@link AppSystem#nextUserId()}
 * (e.g. USR-003, USR-004, …) instead of random UUIDs.</p>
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
     * Opens the Add Cashier dialog and, on confirmation, creates a new
     * {@link Cashier} with a sequential ID (USR-003, USR-004, …).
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

        // Sequential ID via AppSystem counter
        Cashier cashier = new Cashier(
                system.nextUserId(), r.username, r.password, r.displayName);
        system.addCashier(cashier);

        showAlert(Alert.AlertType.INFORMATION,
                "Cashier \"" + r.displayName + "\" created successfully.");
        show();
    }

    // ── Edit User ─────────────────────────────────────────────────────────────

    /**
     * Opens the Edit User dialog. Username, display name, and optionally
     * password can be updated. Duplicate username check excludes the user
     * being edited.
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