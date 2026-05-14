package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.io.File;

/**
 * Login flow for Polymerchism.
 *
 * <h3>Welcome Screen</h3>
 * Full-purple background with centred logo and brand name.
 * A single <b>LOG IN</b> button is centred at the bottom of the screen
 * (not bottom-right — centred horizontally as requested).
 *
 * <h3>Login Form Screen</h3>
 * Split layout: purple brand panel on the left, white form on the right.
 * Username / password fields, error feedback, and a back link.
 *
 * <h3>Full-screen</h3>
 * Both scenes bind their root's preferred width/height to the scene dimensions.
 * {@link util.SceneManager#switchTo} also re-applies {@code setMaximized(true)}
 * so every scene is always full-screen regardless of window resize events.
 *
 * <h3>Image paths</h3>
 * Place the following files in {@code src/assets/images/}:
 * {@code polymerchism_logo.png} (welcome screen),
 * {@code logo_login.png} (login form left panel and sidebar).
 */
public class LoginView {

    /** Nominal reference scene size. Actual rendered size fills the maximised window. */
    public static final double WINDOW_WIDTH  = 1200;
    public static final double WINDOW_HEIGHT = 700;

    /** Functional interface for the login attempt callback. */
    @FunctionalInterface
    public interface LoginCallback { boolean attempt(String username, String password); }

    // ── Welcome Screen ────────────────────────────────────────────────────────

    /**
     * Builds the Welcome screen scene.
     *
     * <p>The LOG IN button is placed in a centred {@link HBox} at the bottom
     * of the screen so it sits in the middle of the window horizontally.</p>
     *
     * @param onLogIn Runnable executed when LOG IN is clicked
     * @return Built {@link Scene}
     */
    public static Scene buildWelcomeScene(Runnable onLogIn) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + Styles.COLOR_PRIMARY + ";");

        // Centre: logo image (fills available space, preserves ratio)
        VBox center = new VBox(20);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(60));
        VBox logoArea = buildLogoArea(1200, 1200, "src/assets/images/polymerchism_logo.png");
        center.getChildren().add(logoArea);
        root.setCenter(center);

        // Bottom: LOG IN button – centred horizontally
        HBox btns = new HBox();
        btns.setAlignment(Pos.CENTER);          // ← CENTRED (was BOTTOM_RIGHT)
        btns.setPadding(new Insets(0, 0, 50, 0));

        Button loginBtn = new Button("LOG IN");
        loginBtn.setStyle(
                "-fx-background-color: white;"
                + "-fx-text-fill: " + Styles.COLOR_ACCENT + ";"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 24;"
                + "-fx-padding: 12 36 12 36;"
                + "-fx-cursor: hand;"
                + "-fx-font-size: 14px;"
                + "-fx-min-width: 160;");
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle(
                "-fx-background-color: " + Styles.COLOR_ACCENT + ";"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 24;"
                + "-fx-padding: 12 36 12 36;"
                + "-fx-cursor: hand;"
                + "-fx-font-size: 14px;"
                + "-fx-min-width: 160;"));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle(
                "-fx-background-color: white;"
                + "-fx-text-fill: " + Styles.COLOR_ACCENT + ";"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 24;"
                + "-fx-padding: 12 36 12 36;"
                + "-fx-cursor: hand;"
                + "-fx-font-size: 14px;"
                + "-fx-min-width: 160;"));
        loginBtn.setOnAction(e -> onLogIn.run());
        btns.getChildren().add(loginBtn);
        root.setBottom(btns);

        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());
        return scene;
    }

    // ── Login Form Screen ─────────────────────────────────────────────────────

    /**
     * Builds the Login Form scene.
     *
     * <p>Left purple panel shows the brand logo; the right white panel contains
     * the username/password form, an inline error label, and a back link.</p>
     *
     * @param onLogin Callback that receives (username, password) and returns
     *                {@code true} if the credentials matched
     * @param onBack  Runnable executed when the back link is clicked
     * @return Built {@link Scene}
     */
    public static Scene buildLoginScene(LoginCallback onLogin, Runnable onBack) {
        HBox root = new HBox();
        root.setStyle("-fx-background-color: " + Styles.COLOR_PRIMARY + ";");

        // ── Left: purple branding panel ───────────────────────────────────────
        VBox leftPanel = new VBox(24);
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setPadding(new Insets(60));
        leftPanel.setStyle("-fx-background-color: " + Styles.COLOR_PRIMARY + ";");
        HBox.setHgrow(leftPanel, Priority.ALWAYS);
        leftPanel.getChildren().add(buildLogoArea(650, 650, "src/assets/images/logo_login.png"));

        // ── Right: white form panel ───────────────────────────────────────────
        VBox rightPanel = new VBox(18);
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setPadding(new Insets(60, 70, 60, 70));
        rightPanel.setStyle("-fx-background-color: white;");
        rightPanel.setPrefWidth(440);
        rightPanel.setMinWidth(360);
        rightPanel.setMaxWidth(500);

        Label welcome = new Label("HELLO! WELCOME BACK");
        welcome.setStyle(
                "-fx-font-size:20px;-fx-font-weight:bold;"
                + "-fx-text-fill:" + Styles.COLOR_ACCENT + ";"
                + "-fx-font-family:'Monospace';");

        Label subtext = new Label("Sign in to your account");
        subtext.setStyle("-fx-font-size:12px;-fx-text-fill:#999999;");

        Label usernameLabel = new Label("Username");
        usernameLabel.setStyle(
                "-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:" + Styles.COLOR_DARK_TEXT + ";");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setStyle(Styles.TEXT_FIELD);
        usernameField.setMaxWidth(Double.MAX_VALUE);

        Label passwordLabel = new Label("Password");
        passwordLabel.setStyle(
                "-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:" + Styles.COLOR_DARK_TEXT + ";");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setStyle(Styles.TEXT_FIELD);
        passwordField.setMaxWidth(Double.MAX_VALUE);

        // Inline error label (hidden until login fails)
        Label errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill:#E74C3C;-fx-font-size:12px;");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        Button loginBtn = new Button("Login");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setStyle(
                "-fx-background-color:" + Styles.COLOR_ACCENT + ";"
                + "-fx-text-fill:white;"
                + "-fx-font-size:15px;-fx-font-weight:bold;"
                + "-fx-background-radius:8;"
                + "-fx-padding:12;"
                + "-fx-cursor:hand;");
        loginBtn.setOnAction(e -> {
            String u = usernameField.getText().trim();
            String p = passwordField.getText();
            if (u.isEmpty() || p.isEmpty()) {
                errorLabel.setText("Please enter both username and password.");
                errorLabel.setVisible(true);
                errorLabel.setManaged(true);
                return;
            }
            boolean ok = onLogin.attempt(u, p);
            if (!ok) {
                errorLabel.setText("Invalid username or password. Please try again.");
                errorLabel.setVisible(true);
                errorLabel.setManaged(true);
                passwordField.clear();
            }
        });
        passwordField.setOnAction(e -> loginBtn.fire());

        Button backBtn = new Button("← Back to Welcome");
        backBtn.setStyle(
                "-fx-background-color:transparent;"
                + "-fx-text-fill:" + Styles.COLOR_PRIMARY + ";"
                + "-fx-font-size:12px;-fx-cursor:hand;"
                + "-fx-border-color:transparent;-fx-padding:4;");
        backBtn.setOnAction(e -> onBack.run());

        rightPanel.getChildren().addAll(
                welcome, subtext,
                usernameLabel, usernameField,
                passwordLabel, passwordField,
                errorLabel, loginBtn, backBtn);

        root.getChildren().addAll(leftPanel, rightPanel);
        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());
        return scene;
    }

    // ── Logo helper ───────────────────────────────────────────────────────────

    /**
     * Returns a {@link VBox} containing either an {@link ImageView} (if the
     * image file exists at {@code imagePath}) or a styled placeholder box.
     *
     * @param w         Preferred render width in pixels
     * @param h         Preferred render height in pixels
     * @param imagePath Relative path from the working directory to the image file
     * @return VBox wrapping the logo or placeholder
     */
    public static VBox buildLogoArea(double w, double h, String imagePath) {
        VBox box = new VBox();
        box.setAlignment(Pos.CENTER);
        File imgFile = new File(imagePath);
        if (imgFile.exists()) {
            ImageView iv = new ImageView(new Image(imgFile.toURI().toString()));
            iv.setFitWidth(w);
            iv.setFitHeight(h);
            iv.setPreserveRatio(true);
            box.getChildren().add(iv);
        } else {
            StackPane placeholder = new StackPane();
            placeholder.setMinSize(Math.min(w, 120), Math.min(h, 120));
            placeholder.setMaxSize(Math.min(w, 120), Math.min(h, 120));
            placeholder.setStyle(
                    "-fx-background-color:rgba(255,255,255,0.25);-fx-background-radius:16;");
            Label lbl = new Label("[Logo]");
            lbl.setStyle("-fx-text-fill:white;-fx-font-size:12px;");
            placeholder.getChildren().add(lbl);
            box.getChildren().add(placeholder);
        }
        return box;
    }
}
