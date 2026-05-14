package main;

import controller.LoginController;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;
import util.AppSystem;
import util.SceneManager;

/**
 * Main entry point for the Polymerchism Retail Management System.
 * Launches the JavaFX application maximized (full screen from the first frame).
 *
 * Default credentials (loaded from data/users.txt on first run, then seeded):
 *   Manager  → username: "manager",  password: "manager123"
 *   Cashier  → username: "cashier",  password: "cashier123"
 *
 * <h3>Full-screen strategy</h3>
 * The stage is maximized BEFORE any scene is set so every scene root binds to
 * the full screen dimensions from the very first paint.  SceneManager also
 * re-applies {@code setMaximized(true)} on every {@code switchTo()} call so
 * the window never shrinks between screen transitions.
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Polymerchism - Retail Management System");

        // Pin stage to full usable screen area before showing so the very first
        // scene is already at the correct dimensions when it is attached.
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        primaryStage.setX(bounds.getMinX());
        primaryStage.setY(bounds.getMinY());
        primaryStage.setWidth(bounds.getWidth());
        primaryStage.setHeight(bounds.getHeight());
        primaryStage.setMaximized(true);
        primaryStage.show();

        // Register stage with SceneManager (also sets min size 1200×700)
        SceneManager.getInstance().setStage(primaryStage);

        // Initialize system — loads from txt files, falls back to seed data on first run
        AppSystem system = new AppSystem();

        // Start login flow (sets the first scene on the stage)
        LoginController loginController = new LoginController(system);
        loginController.showWelcome();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
