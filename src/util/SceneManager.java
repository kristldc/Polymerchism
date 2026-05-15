package util;

import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.File;

/**
 * Singleton that manages scene switching for the Polymerchism JavaFX application.
 *
 * The SceneManager also reapplies setMaximized(true) on every switchTo() call so
 * the window never shrinks between screen transitions. This means that the screen
 * is always full/maximized for every screen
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
     * This hands over the window to scenemanager
     * > stores the stage so all future scene switches may use it
     * > sets minimum window dimensions so the app can never be resized smaller
     */
    public void setStage(Stage stage) {
        this.primaryStage = stage;
        primaryStage.setMinWidth(1200);
        primaryStage.setMinHeight(700);
    }

    // stage getter returns main window (primary stage) in case any class needs access to it
    public Stage getStage() { return primaryStage; }

    /**
     * switchTo() is used by all controllers to switch scenes/change screens
     * > saves current scene into previousscene so that goBack() can return to it later
     * @param newScene The scene to display
     */
    public void switchTo(Scene newScene) {
        previousScene = primaryStage.getScene();

        // attach the global selection stylesheet to every scene so table row selection
        // colors apply consistently across all screens without needing per-table row factories
        String selectionCss = new File("src/assets/selection.css").toURI().toString();
        if (!newScene.getStylesheets().contains(selectionCss)) {
            newScene.getStylesheets().add(selectionCss);
        }

        /*
         * in general, this makes sure the new screen's layout always fills the full window size:
         * > Region : checks if root is resizable
         * > newScene.getRoot() : casts new scene to root to access sizing properties
         * > .bind() links root's width and height
         * */
        if (newScene.getRoot() instanceof Region) {
            Region root = (Region) newScene.getRoot();
            root.prefWidthProperty().bind(newScene.widthProperty());
            root.prefHeightProperty().bind(newScene.heightProperty());
        }

        /*setScene : swaps window's current scene to new scene
         *fillscreen : forces window to cover full screen
         *show : makes or keeps it visible
         **/
        primaryStage.setScene(newScene);
        fillScreen();
        primaryStage.show();
    }

    /** Returns to the previously displayed scene (one step back)
     * > this only runs if there is a previous scene saved
     * 
     *  temp : temporarily saves the current scene
     *  setscene(prev) : switch back to previous screen
     *  prev = temp : swaps so you could go forward again (if need be)
     *  fillscreen and show : for maximizing and showing window */
    public void goBack() {
        if (previousScene != null) {
            Scene temp = primaryStage.getScene();
            primaryStage.setScene(previousScene);
            previousScene = temp;
            fillScreen();
            primaryStage.show();
        }
    }

    /** Forces stage to cover the entire usable screen area
     * > get visual bounds: get monitor's usable area
     * > setx, sety : move window to top-left corner
     * > setwidth, setheight : stretch to fullscreen size
     * > setmaximized(true) : sets max flag, stays fullscreen */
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
