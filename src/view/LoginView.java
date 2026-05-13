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
 * Login flow: Welcome Screen → Login Form Screen.
 *
 * Welcome Screen: full purple, logo/brand centered, single LOG IN button.
 * (Sign Up removed — cashiers are added by the Manager from the dashboard.)
 *
 * Login Form: left purple panel (logo + branding), right white panel (form).
 *
 * Both scenes use Screen.getPrimary().getBounds() so they fill the window
 * regardless of the maximized size. The scene itself is 9999×9999 so it
 * always stretches edge to edge after maximization.
 */
public class LoginView {

    // Nominal reference size (used for proportions only; actual fills window)
    public static final double WINDOW_WIDTH  = 1200;
    public static final double WINDOW_HEIGHT = 700;

    @FunctionalInterface
    public interface LoginCallback { boolean attempt(String username, String password); }

    // -------------------------
    // Welcome Screen
    // -------------------------

    public static Scene buildWelcomeScene(Runnable onLogIn) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + Styles.COLOR_PRIMARY + ";");

        // Center: logo + brand
        VBox center = new VBox(20);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(60));

        VBox logoArea = buildLogoArea(1200, 1200, "src/assets/images/polymerchism_logo.png");

        center.getChildren().addAll(logoArea);
        root.setCenter(center);

        // Bottom-right: LOG IN button only
        HBox btns = new HBox();
        btns.setAlignment(Pos.BOTTOM_RIGHT);
        btns.setPadding(new Insets(0, 50, 50, 0));

        Button loginBtn = new Button("LOG IN");
        loginBtn.setStyle("-fx-background-color: white; -fx-text-fill: " + Styles.COLOR_ACCENT +
                "; -fx-font-weight: bold; -fx-background-radius: 24; " +
                "-fx-padding: 12 36 12 36; -fx-cursor: hand; -fx-font-size: 14px; -fx-min-width: 140;");
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle(
                "-fx-background-color: " + Styles.COLOR_ACCENT + "; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-background-radius: 24; -fx-padding: 12 36 12 36; " +
                "-fx-cursor: hand; -fx-font-size: 14px; -fx-min-width: 140;"));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle(
                "-fx-background-color: white; -fx-text-fill: " + Styles.COLOR_ACCENT +
                "; -fx-font-weight: bold; -fx-background-radius: 24; -fx-padding: 12 36 12 36; " +
                "-fx-cursor: hand; -fx-font-size: 14px; -fx-min-width: 140;"));
        loginBtn.setOnAction(e -> onLogIn.run());

        btns.getChildren().add(loginBtn);
        root.setBottom(btns);

        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
        // Make root fill entire scene
        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());
        return scene;
    }

    // -------------------------
    // Login Form Screen
    // -------------------------

    public static Scene buildLoginScene(LoginCallback onLogin, Runnable onBack) {
        HBox root = new HBox();
        root.setStyle("-fx-background-color: " + Styles.COLOR_PRIMARY + ";");

        // Left panel: purple branding
        VBox leftPanel = new VBox(24);
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setPadding(new Insets(60));
        leftPanel.setStyle("-fx-background-color: " + Styles.COLOR_PRIMARY + ";");
        HBox.setHgrow(leftPanel, Priority.ALWAYS);

        VBox logoArea = buildLogoArea(650, 650, "src/assets/images/logo_login.png");
        leftPanel.getChildren().addAll(logoArea);

        // Right panel: white form
        VBox rightPanel = new VBox(18);
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setPadding(new Insets(60, 70, 60, 70));
        rightPanel.setStyle("-fx-background-color: white; -fx-background-radius: 0;");
        rightPanel.setPrefWidth(440);
        rightPanel.setMinWidth(360);
        rightPanel.setMaxWidth(500);

        Label welcome = new Label("HELLO! WELCOME BACK");
        welcome.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; " +
                "-fx-text-fill: " + Styles.COLOR_ACCENT + "; -fx-font-family: 'Monospace';");

        Label subtext = new Label("Sign in to your account");
        subtext.setStyle("-fx-font-size: 12px; -fx-text-fill: #999999;");

        // Username
        Label usernameLabel = new Label("Username");
        usernameLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; " +
                "-fx-text-fill: " + Styles.COLOR_DARK_TEXT + ";");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setStyle(Styles.TEXT_FIELD);
        usernameField.setMaxWidth(Double.MAX_VALUE);

        // Password
        Label passwordLabel = new Label("Password");
        passwordLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; " +
                "-fx-text-fill: " + Styles.COLOR_DARK_TEXT + ";");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setStyle(Styles.TEXT_FIELD);
        passwordField.setMaxWidth(Double.MAX_VALUE);

        // Error label
        Label errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill: #E74C3C; -fx-font-size: 12px;");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // Login button
        Button loginBtn = new Button("Login");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setStyle("-fx-background-color: " + Styles.COLOR_ACCENT + "; " +
                "-fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold; " +
                "-fx-background-radius: 8; -fx-padding: 12; -fx-cursor: hand;");
        loginBtn.setOnAction(e -> {
            String u = usernameField.getText().trim();
            String p = passwordField.getText();
            if (u.isEmpty() || p.isEmpty()) {
                errorLabel.setText("Please enter both username and password.");
                errorLabel.setVisible(true); errorLabel.setManaged(true);
                return;
            }
            boolean ok = onLogin.attempt(u, p);
            if (!ok) {
                errorLabel.setText("Invalid username or password. Please try again.");
                errorLabel.setVisible(true); errorLabel.setManaged(true);
                passwordField.clear();
            }
        });
        passwordField.setOnAction(e -> loginBtn.fire());

        Button backBtn = new Button("← Back to Welcome");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + Styles.COLOR_PRIMARY +
                "; -fx-font-size: 12px; -fx-cursor: hand; -fx-border-color: transparent; -fx-padding: 4;");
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

    // -------------------------
    // Logo helper
    // -------------------------

    /**
     * Builds a logo area. If the image file exists, shows it; otherwise shows a styled placeholder.
     */
    public static VBox buildLogoArea(double w, double h, String imagePath) {
        VBox box = new VBox();
        box.setAlignment(Pos.CENTER);
        File imgFile = new File(imagePath);
        if (imgFile.exists()) {
            ImageView iv = new ImageView(new Image(imgFile.toURI().toString()));
            iv.setFitWidth(w); iv.setFitHeight(h);
            iv.setPreserveRatio(true);
            box.getChildren().add(iv);
        } else {
            StackPane placeholder = new StackPane();
            placeholder.setMinSize(w, h); placeholder.setMaxSize(w, h);
            placeholder.setStyle("-fx-background-color: rgba(255,255,255,0.25); -fx-background-radius: 16;");
            Label lbl = new Label("[Logo]");
            lbl.setStyle("-fx-text-fill: white; -fx-font-size: 12px;");
            placeholder.getChildren().add(lbl);
            box.getChildren().add(placeholder);
        }
        return box;
    }
}
