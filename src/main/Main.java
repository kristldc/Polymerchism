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
 * Launches the JavaFX application
 *
 * Default credentials:
 *   Manager :
 *   > username: "manager"
 *   > password: "manager123"
 *   Cashier :
 *   > username: "cashier"
 *   > password: "cashier123"
 *
 * Full-screen:
 * The stage is maximized BEFORE any scene is set so every scene root binds to
 * the full screen dimensions from the very first paint.  
 * 
 * The SceneManager also reapplies setMaximized(true) on every switchTo() call so
 * the window never shrinks between screen transitions. This means that the screen
 * is always full/maximized for every screen
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Polymerchism - Retail Management System");
        
        /* Pin the stage to full usable screen area before showing
         * so that the very first scene is already at the correct dimensions
         * when it is attached
         * */
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        primaryStage.setX(bounds.getMinX());
        primaryStage.setY(bounds.getMinY());
        primaryStage.setWidth(bounds.getWidth());
        primaryStage.setHeight(bounds.getHeight());
        primaryStage.setMaximized(true);
        primaryStage.show();

        // set stage with SceneManager (also sets min size 1200×700)
        SceneManager.getInstance().setStage(primaryStage);

        // initializes system : loads it from txt files, seed data on first run
        AppSystem system = new AppSystem();

        // starts login flow : sets the first scene on the stage
        LoginController loginController = new LoginController(system);
        loginController.showWelcome();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
