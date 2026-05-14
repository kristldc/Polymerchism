package util;

import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * Singleton that manages scene switching for the Polymerchism JavaFX application.
 *
 * <h3>Full-screen strategy</h3>
 * JavaFX does not automatically stretch scene roots to fill the maximized stage
 * unless the root is explicitly bound.  Every call to {@link #switchTo(Scene)}
 * binds the scene root's preferred width and height to the stage dimensions, then
 * re-applies {@code setMaximized(true)} so the window stays full-screen across
 * all scene transitions.
 *
 * All controllers route scene changes through this class to keep navigation logic
 * decoupled from views.
 */
public class SceneManager {

    private static SceneManager instance;

    private Stage primaryStage;
    private Scene previousScene;

    private SceneManager() {}

    public static SceneManager getInstance() {
        if (instance == null) instance = new SceneManager();
        return instance;
    }

    /**
     * Must be called once from Main before any scene switching.
     * Sets minimum window dimensions.
     */
    public void setStage(Stage stage) {
        this.primaryStage = stage;
        primaryStage.setMinWidth(1200);
        primaryStage.setMinHeight(700);
    }

    public Stage getStage() { return primaryStage; }

    /**
     * Switches to {@code newScene}, binding its root to fill the full stage
     * and restoring the maximized state.
     *
     * @param newScene The scene to display
     */
    public void switchTo(Scene newScene) {
        previousScene = primaryStage.getScene();

        // Bind root to fill the entire scene (and therefore the full stage)
        if (newScene.getRoot() instanceof Region) {
            Region root = (Region) newScene.getRoot();
            root.prefWidthProperty().bind(newScene.widthProperty());
            root.prefHeightProperty().bind(newScene.heightProperty());
        }

        primaryStage.setScene(newScene);
        fillScreen();
        primaryStage.show();
    }

    /** Returns to the previously displayed scene (one step back). */
    public void goBack() {
        if (previousScene != null) {
            Scene temp = primaryStage.getScene();
            primaryStage.setScene(previousScene);
            previousScene = temp;
            fillScreen();
            primaryStage.show();
        }
    }

    /** Forces the stage to cover the full usable screen area. */
    private void fillScreen() {
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        primaryStage.setX(bounds.getMinX());
        primaryStage.setY(bounds.getMinY());
        primaryStage.setWidth(bounds.getWidth());
        primaryStage.setHeight(bounds.getHeight());
        primaryStage.setMaximized(true);
    }

    public Scene getPreviousScene() { return previousScene; }

    public void setTitle(String title) { primaryStage.setTitle(title); }

    public double getWidth()  { return primaryStage.getWidth(); }
    public double getHeight() { return primaryStage.getHeight(); }
}
