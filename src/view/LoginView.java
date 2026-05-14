package view;

// for controlling spacing/padding inside layout containers
import javafx.geometry.Insets;

// for alignment constants like Pos.CENTER, Pos.CENTER_LEFT, etc.
import javafx.geometry.Pos;

// the container that holds all the UI nodes for one screen
import javafx.scene.Scene;

// all standard UI controls
import javafx.scene.control.*;

// for loading and displaying images
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

// layout containers: HBox = horizontal row, VBox = vertical column,
import javafx.scene.layout.*;

// for checking if an image file actually exists on disk
import java.io.File;




// this class builds the welcome screen and login form screen
	// both scenes bind their root layout to the scene size so they always fill the maximized window properly
public class LoginView {

    
    // initial size to create the Scene object
    public static final double WINDOW_WIDTH  = 1200;
    public static final double WINDOW_HEIGHT = 700;

    
 // this is a functional interface(shorthand for a lambda that takes a username and password String, and returns a boolean)
	// used so LoginController can pass the actual login logic without this view needing to know anything about AppSystem
    // @FunctionalInterface = this interface has exactly one method, which lets us use it as a lambda target.
    @FunctionalInterface
    public interface LoginCallback { boolean attempt(String username, String password); }

    

// Welcome Screen

    // this method builds the welcome screen
    	// onLogIn is a Runnable (runs when the button is clicked)
    	// the controller passes in (navigate to login form)
    public static Scene buildWelcomeScene(Runnable onLogIn) {

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + Styles.COLOR_PRIMARY + ";");

        // center section = vertical column holding the logo
        VBox center = new VBox(20); // 20px gap between children
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(60)); // 60px padding on all sides
        VBox logoArea = buildLogoArea(1200, 1200, "src/assets/images/polymerchism_logo.png");
        center.getChildren().add(logoArea);
        root.setCenter(center);

        // bottom section = horizontal row holding the LOG IN button
        HBox btns = new HBox();
        btns.setAlignment(Pos.CENTER); // makes the button sit in the middle horizontally
        btns.setPadding(new Insets(0, 0, 50, 0)); // 50px bottom padding so it doesn't hug the edge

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

        // hover effect: swap to purple fill when mouse enters, back to white when it leaves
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

        // when clicked, run whatever the controller passed in (navigate to login form)
        loginBtn.setOnAction(e -> onLogIn.run());
        btns.getChildren().add(loginBtn);
        root.setBottom(btns);

        Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);

        // bind the root's preferred size to the scene's actual size so it fills the window
        // without this, the layout won't automatically stretch when the window is maximized
        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());
        return scene;
    }


    
    
    
// Login Form Screen

    // this method builds the login form screen
	    // onLogin = LoginCallback (checks the credentials and returns true/false)
	    // onBack = Runnable that goes back to the welcome screen.
    public static Scene buildLoginScene(LoginCallback onLogin, Runnable onBack) {

        HBox root = new HBox();
        root.setStyle("-fx-background-color: " + Styles.COLOR_PRIMARY + ";");

        // left panel = purple, takes up all remaining horizontal space
        VBox leftPanel = new VBox(24); // 24px gap between children
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setPadding(new Insets(60));
        leftPanel.setStyle("-fx-background-color: " + Styles.COLOR_PRIMARY + ";");
        
        // HBox.setHgrow makes this panel expand to fill leftover space
        HBox.setHgrow(leftPanel, Priority.ALWAYS); // always grow if there's extra room
        leftPanel.getChildren().add(buildLogoArea(650, 650, "src/assets/images/logo_login.png"));

        // right panel = white form, fixed width range
        VBox rightPanel = new VBox(18); // 18px gap between children
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setPadding(new Insets(60, 70, 60, 70)); // top right bottom left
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

        
   // username field and its label
        Label usernameLabel = new Label("Username");
        usernameLabel.setStyle(
                "-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:" + Styles.COLOR_DARK_TEXT + ";");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username"); // placeholder text inside the field
        usernameField.setStyle(Styles.TEXT_FIELD);
        usernameField.setMaxWidth(Double.MAX_VALUE); // stretch to fill the panel width

        
  // password field automatically hides characters with dots
        Label passwordLabel = new Label("Password");
        passwordLabel.setStyle(
                "-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:" + Styles.COLOR_DARK_TEXT + ";");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setStyle(Styles.TEXT_FIELD);
        passwordField.setMaxWidth(Double.MAX_VALUE);

        // error label = hidden by default, only shown when login fails
        // setManaged(false) removes it from layout calculation so it takes up no space when hidden
        Label errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill:#E74C3C;-fx-font-size:12px;");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // login button
        Button loginBtn = new Button("Login");
        loginBtn.setMaxWidth(Double.MAX_VALUE); // stretch full width of the panel
        loginBtn.setStyle(
                "-fx-background-color:" + Styles.COLOR_ACCENT + ";"
                + "-fx-text-fill:white;"
                + "-fx-font-size:15px;-fx-font-weight:bold;"
                + "-fx-background-radius:8;"
                + "-fx-padding:12;"
                + "-fx-cursor:hand;");
        
        
        loginBtn.setOnAction(e -> {
            String u = usernameField.getText().trim(); // trim removes leading/trailing spaces
            String p = passwordField.getText();
            
            if (u.isEmpty() || p.isEmpty()) {
                // show error if either field is blank
                errorLabel.setText("Please enter both username and password.");
                errorLabel.setVisible(true);
                errorLabel.setManaged(true);
                return; // stop here, don't attempt login
            }
            // attempt login via the callback — returns true if credentials matched
            boolean ok = onLogin.attempt(u, p);
            if (!ok) {
                errorLabel.setText("Invalid username or password. Please try again.");
                errorLabel.setVisible(true);
                errorLabel.setManaged(true);
                passwordField.clear(); // clear password field on failed attempt
            }
        });

        // pressing Enter in the password field triggers the login button
        passwordField.setOnAction(e -> loginBtn.fire());

        // back link = goes back to the welcome screen
        Button backBtn = new Button("← Back to Welcome");
        backBtn.setStyle(
                "-fx-background-color:transparent;"
                + "-fx-text-fill:" + Styles.COLOR_PRIMARY + ";"
                + "-fx-font-size:12px;-fx-cursor:hand;"
                + "-fx-border-color:transparent;-fx-padding:4;");
        backBtn.setOnAction(e -> onBack.run());

        // add all form elements to the right panel in order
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


    
// Logo helper 
    
    // this method loads the logo from the given path used by both login screens and the sidebar
    	// public static so SidebarView can call it too without duplicating code
    public static VBox buildLogoArea(double w, double h, String imagePath) {
        VBox box = new VBox();
        box.setAlignment(Pos.CENTER);

        File imgFile = new File(imagePath);
        
        // if the file exists, shows it in an ImageView scaled to fit w×h while keeping proportions
        if (imgFile.exists()) {
            // load and display the actual image
            ImageView iv = new ImageView(new Image(imgFile.toURI().toString()));
            iv.setFitWidth(w);
            iv.setFitHeight(h);
            iv.setPreserveRatio(true); // keeps the image from stretching/distorting
            box.getChildren().add(iv);
        
         // if not found, show a purple placeholder box instead
        } else {
            // Show a purple placeholder box with "[Logo]" text
            StackPane placeholder = new StackPane(); // StackPane stacks children on top of each other
            placeholder.setMinSize(Math.min(w, 120), Math.min(h, 120)); // cap size at 120px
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



//References:
	//@FunctionalInterface: https://docs.oracle.com/javase/8/docs/api/java/lang/FunctionalInterface.html
	//Runnable: https://docs.oracle.com/javase/8/docs/api/java/lang/Runnable.html
   //HboxGrow: https://openjfx.io/javadoc/17/javafx.graphics/javafx/scene/layout/HBox.html
	//ImageView: https://openjfx.io/javadoc/17/javafx.graphics/javafx/scene/image/ImageView.html
