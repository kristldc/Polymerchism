package view;

// this class holds all the colors and reusable style strings for the whole app like the application.css file
// instead of writing JavaFX CSS inline in every view file, we store them here as constants and just call Styles.BUTTON_PRIMARY etc.
public class Styles {

	
	
// Brand color palette 
	// hex color codes for Polymerchism's theme
	// separate constants so we can reuse them inside the style strings below

    public static final String COLOR_PRIMARY      = "#9B59B6"; // medium purple for product cards and accents
    public static final String COLOR_ACCENT       = "#6C2D8E"; // deep purple for headers and primary buttons
    public static final String COLOR_LIGHT_BG     = "#F3EAF7"; // lavender white as the main background
    public static final String COLOR_SIDEBAR      = "#A569BD"; // medium purple for the side bar background
    public static final String COLOR_WHITE        = "#FFFFFF";
    public static final String COLOR_DARK_TEXT    = "#2C2C2C"; // near-black for readable body text
    public static final String COLOR_LOW_STOCK    = "#E74C3C"; // red, used for low stock warnings
    public static final String COLOR_TABLE_HEADER = "#5B2182"; // darker purple for table column headers

        

// Layout backgrounds 

    // main content area background — light lavender white
    public static final String MAIN_BG =
            "-fx-background-color: " + COLOR_LIGHT_BG + ";";

    // top header bar — deep purple
    public static final String HEADER_BG =
            "-fx-background-color: " + COLOR_ACCENT + ";";

    // left sidebar background — medium purple
    public static final String SIDEBAR_BG =
            "-fx-background-color: " + COLOR_SIDEBAR + ";";

    
    
// Buttons
    
    // main action button — deep purple fill, white text, rounded corners
    public static final String BUTTON_PRIMARY =
            "-fx-background-color: " + COLOR_ACCENT + "; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 8; " +   // rounded corners
            "-fx-padding: 8 20 8 20; " +      // top right bottom left padding
            "-fx-cursor: hand;";              // pointer cursor on hover

    // secondary button — medium purple fill, slightly smaller
    public static final String BUTTON_SECONDARY =
            "-fx-background-color: " + COLOR_PRIMARY + "; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 12px; " +
            "-fx-background-radius: 8; " +
            "-fx-padding: 6 16 6 16; " +
            "-fx-cursor: hand;";

    // destructive/danger button — red, used for delete actions
    public static final String BUTTON_DANGER =
            "-fx-background-color: #C0392B; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 12px; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 8; " +
            "-fx-padding: 6 16 6 16; " +
            "-fx-cursor: hand;";

    // outlined back button — transparent fill, purple border and text
    public static final String BUTTON_BACK =
            "-fx-background-color: transparent; " +
            "-fx-text-fill: " + COLOR_ACCENT + "; " +
            "-fx-font-size: 12px; " +
            "-fx-border-color: " + COLOR_ACCENT + "; " +
            "-fx-border-radius: 8; " +
            "-fx-background-radius: 8; " +
            "-fx-padding: 5 14 5 14; " +
            "-fx-cursor: hand;";

        

// Sidebar nav buttons 
    
    // default sidebar nav button — transparent background, white text, left-aligned
    public static final String SIDEBAR_BUTTON =
            "-fx-background-color: transparent; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold; " +
            "-fx-alignment: CENTER-LEFT; " +  // text aligned to the left
            "-fx-padding: 10 16 10 16; " +
            "-fx-cursor: hand; " +
            "-fx-background-radius: 6;";

    // side bar nav button when the mouse is hovering over it — subtle white highlight
    public static final String SIDEBAR_BUTTON_HOVER =
            "-fx-background-color: rgba(255,255,255,0.2); " + // semi-transparent white overlay
            "-fx-text-fill: white; " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold; " +
            "-fx-alignment: CENTER-LEFT; " +
            "-fx-padding: 10 16 10 16; " +
            "-fx-cursor: hand; " +
            "-fx-background-radius: 6;";

    // sidebar nav button for the page the user is currently on — white pill, purple text, no hover effect
    public static final String SIDEBAR_BUTTON_ACTIVE =
            "-fx-background-color: rgba(255,255,255,0.92); " +
            "-fx-text-fill: " + COLOR_ACCENT + "; " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold; " +
            "-fx-alignment: CENTER-LEFT; " +
            "-fx-padding: 10 16 10 16; " +
            "-fx-cursor: default; " +
            "-fx-background-radius: 6;";

        

// Cards

    // White content card with rounded corners and a soft shadow
    public static final String CARD_PANEL =
            "-fx-background-color: white;" +
            "-fx-background-radius: 18;" +
            "-fx-border-radius: 18;" +
            "-fx-padding: 18;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.10), 12, 0, 0, 4);";
    // dropshadow(type, color, radius, spread, x-offset, y-offset)

    // Purple product card used on the cashier dashboard grid
    public static final String PRODUCT_CARD =
            "-fx-background-color: " + COLOR_PRIMARY + "; " +
            "-fx-background-radius: 12; " +
            "-fx-padding: 12; " +
            "-fx-cursor: hand;";

    // Darker purple version of the product card shown when the mouse hovers
    public static final String PRODUCT_CARD_HOVER =
            "-fx-background-color: " + COLOR_ACCENT + "; " +
            "-fx-background-radius: 12; " +
            "-fx-padding: 12; " +
            "-fx-cursor: hand;";


    
// Login screen panels 

    // white right panel on the login form screen
    public static final String LOGIN_PANEL =
            "-fx-background-color: white; " +
            "-fx-padding: 40;";

    // purple left panel on the login form screen
    public static final String LOGIN_LEFT_PANEL =
            "-fx-background-color: " + COLOR_PRIMARY + "; " +
            "-fx-alignment: CENTER;";

    

// Form inputs

    // textField style — light lavender background, purple border, padded
    public static final String TEXT_FIELD =
            "-fx-background-color: #EDE7F6; " +
            "-fx-background-radius: 6; " +
            "-fx-border-color: #CE93D8; " +
            "-fx-border-radius: 6; " +
            "-fx-padding: 8 12 8 12; " +
            "-fx-font-size: 13px;";


    
// Table

    // column header row in tables
    public static final String TABLE_HEADER =
            "-fx-background-color: " + COLOR_TABLE_HEADER + "; " +
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold;";


    
// Labels and badges

    // small red badge used to mark unavailable products ("UNAVAILABLE" tag)
    public static final String LOW_STOCK_BADGE =
            "-fx-background-color: " + COLOR_LOW_STOCK + "; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 10px; " +
            "-fx-background-radius: 4; " +
            "-fx-padding: 2 6 2 6;";

    // section titles inside cards (like "Quick Actions", "Active Order")
    public static final String SECTION_TITLE =
            "-fx-font-size: 18px; " +
            "-fx-font-weight: bold; " +
            "-fx-text-fill: " + COLOR_ACCENT + ";";

    // small grey helper text (like "Stock: 5", "Profit: 250%")
    public static final String LABEL_MUTED =
            "-fx-font-size: 11px; " +
            "-fx-text-fill: #888888;";

    // large white bold text used for screen titles in the header bar
    public static final String HEADER_TITLE =
            "-fx-font-size: 22px; " +
            "-fx-font-weight: bold; " +
            "-fx-text-fill: white;";

    // large purple bold text used for prices on product cards
    public static final String PRICE_LABEL =
            "-fx-font-size: 24px; " +
            "-fx-font-weight: bold; " +
            "-fx-text-fill: " + COLOR_ACCENT + ";";

    // purple bold text used for "Hello, [name]!" greetings
    public static final String GREETING_LABEL =
            "-fx-font-size: 16px; " +
            "-fx-font-weight: bold; " +
            "-fx-text-fill: " + COLOR_ACCENT + ";";

    // lavender purple placeholder box shown where an image should be
    public static final String IMAGE_PLACEHOLDER =
            "-fx-background-color: #D1B3E8; " +
            "-fx-background-radius: 8; " +
            "-fx-min-width: 80; " +
            "-fx-min-height: 80;";


    // private constructor so nobody can accidentally create a Styles object
    // since this class is just a holder for constants, not something to instantiate.
    private Styles() {}
}


//References for JavaFX CSS properties:
	//https://openjfx.io/javadoc/17/javafx.graphics/javafx/scene/doc-files/cssref.html
	//button styling: https://openjfx.io/javadoc/17/javafx.controls/javafx/scene/control/Button.html
	//dropshadow effect: // https://openjfx.io/javadoc/17/javafx.graphics/javafx/scene/effect/DropShadow.html

//Why not use application.css?
	//to centralize reusable styling and to maintain consistency across dynamically generated JavaFX scenes and components
