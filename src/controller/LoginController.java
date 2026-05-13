package controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import model.user.UserRole;
import model.user.User;
import util.AppSystem;
import util.SceneManager;
import view.LoginView;

/**
 * Controls the login flow: Welcome Screen → Login Form → Dashboard.
 * Sign Up removed. Cashiers are created by the Manager from the dashboard.
 */
public class LoginController {

    private final AppSystem system;

    public LoginController(AppSystem system) {
        this.system = system;
    }

    /** Displays the Welcome screen (entry point and post-logout destination). */
    public void showWelcome() {
        SceneManager.getInstance().setTitle("Polymerchism");
        SceneManager.getInstance().switchTo(
                LoginView.buildWelcomeScene(this::showLoginForm)
        );
    }

    /** Displays the Login Form screen. */
    private void showLoginForm() {
        SceneManager.getInstance().setTitle("Polymerchism - Login");
        SceneManager.getInstance().switchTo(
                LoginView.buildLoginScene(this::attemptLogin, this::showWelcome)
        );
    }

    /**
     * Attempts authentication. Routes to the correct dashboard on success.
     * @return true if credentials matched, false otherwise
     */
    private boolean attemptLogin(String username, String password) {
        User user = system.login(username, password);
        if (user == null) return false;

        if (user.getRole() == UserRole.MANAGER) {
            new ManagerDashboardController(system, this).show();
        } else {
            new CashierDashboardController(system, this).show();
        }
        return true;
    }
}
