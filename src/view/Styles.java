package view;

/**
 * Centralized inline style constants for the Polymerchism JavaFX application.
 * All views use these constants to maintain a consistent purple-themed UI
 * matching the Polymerchism brand palette.
 *
 * Primary color:   #9B59B6 (medium purple)
 * Accent color:    #6C2D8E (deep purple, for headers and buttons)
 * Light bg:        #F3EAF7 (lavender white, for content areas)
 * Sidebar:         #A569BD (medium purple, for nav sidebar)
 * White text:      #FFFFFF
 * Dark text:       #2C2C2C
 * Low stock red:   #E74C3C
 */
public class Styles {

    // --- Color Palette ---
    public static final String COLOR_PRIMARY     = "#9B59B6";
    public static final String COLOR_ACCENT      = "#6C2D8E";
    public static final String COLOR_LIGHT_BG    = "#F3EAF7";
    public static final String COLOR_SIDEBAR     = "#A569BD";
    public static final String COLOR_WHITE       = "#FFFFFF";
    public static final String COLOR_DARK_TEXT   = "#2C2C2C";
    public static final String COLOR_LOW_STOCK   = "#E74C3C";
    public static final String COLOR_TABLE_HEADER = "#5B2182";

    // --- Inline Styles ---

    /** Full-window lavender-white background */
    public static final String MAIN_BG =
            "-fx-background-color: " + COLOR_LIGHT_BG + ";";

    /** Deep purple header/navbar background */
    public static final String HEADER_BG =
            "-fx-background-color: " + COLOR_ACCENT + ";";

    /** Sidebar panel style */
    public static final String SIDEBAR_BG =
            "-fx-background-color: " + COLOR_SIDEBAR + ";";

    /** Primary action button (purple fill, white text) */
    public static final String BUTTON_PRIMARY =
            "-fx-background-color: " + COLOR_ACCENT + "; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 8; " +
            "-fx-padding: 8 20 8 20; " +
            "-fx-cursor: hand;";

    /** Secondary/outline button */
    public static final String BUTTON_SECONDARY =
            "-fx-background-color: " + COLOR_PRIMARY + "; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 12px; " +
            "-fx-background-radius: 8; " +
            "-fx-padding: 6 16 6 16; " +
            "-fx-cursor: hand;";

    /** Danger/destructive action button (red) */
    public static final String BUTTON_DANGER =
            "-fx-background-color: #C0392B; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 12px; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 8; " +
            "-fx-padding: 6 16 6 16; " +
            "-fx-cursor: hand;";

    /** Ghost/back button (no fill, purple outline) */
    public static final String BUTTON_BACK =
            "-fx-background-color: transparent; " +
            "-fx-text-fill: " + COLOR_ACCENT + "; " +
            "-fx-font-size: 12px; " +
            "-fx-border-color: " + COLOR_ACCENT + "; " +
            "-fx-border-radius: 8; " +
            "-fx-background-radius: 8; " +
            "-fx-padding: 5 14 5 14; " +
            "-fx-cursor: hand;";

    /** White sidebar nav button (for active/hover state) */
    public static final String SIDEBAR_BUTTON =
            "-fx-background-color: transparent; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold; " +
            "-fx-alignment: CENTER-LEFT; " +
            "-fx-padding: 10 16 10 16; " +
            "-fx-cursor: hand; " +
            "-fx-background-radius: 6;";

    /** Sidebar button hover highlight */
    public static final String SIDEBAR_BUTTON_HOVER =
            "-fx-background-color: rgba(255,255,255,0.2); " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 13px; " +
            "-fx-font-weight: bold; " +
            "-fx-alignment: CENTER-LEFT; " +
            "-fx-padding: 10 16 10 16; " +
            "-fx-cursor: hand; " +
            "-fx-background-radius: 6;";

    /** Standard white card panel */
    public static final String CARD_PANEL =
    	    "-fx-background-color: white;" +
    	    "-fx-background-radius: 18;" +
    	    "-fx-border-radius: 18;" +
    	    "-fx-padding: 18;" +
    	    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.10), 12, 0, 0, 4);";

    /** Purple card panel (for product cards) */
    public static final String PRODUCT_CARD =
            "-fx-background-color: " + COLOR_PRIMARY + "; " +
            "-fx-background-radius: 12; " +
            "-fx-padding: 12; " +
            "-fx-cursor: hand;";

    /** Product card on hover */
    public static final String PRODUCT_CARD_HOVER =
            "-fx-background-color: " + COLOR_ACCENT + "; " +
            "-fx-background-radius: 12; " +
            "-fx-padding: 12; " +
            "-fx-cursor: hand;";

    /** Login panel (white right half) */
    public static final String LOGIN_PANEL =
            "-fx-background-color: white; " +
            "-fx-padding: 40;";

    /** Login left panel (purple) */
    public static final String LOGIN_LEFT_PANEL =
            "-fx-background-color: " + COLOR_PRIMARY + "; " +
            "-fx-alignment: CENTER;";

    /** TextField input style */
    public static final String TEXT_FIELD =
            "-fx-background-color: #EDE7F6; " +
            "-fx-background-radius: 6; " +
            "-fx-border-color: #CE93D8; " +
            "-fx-border-radius: 6; " +
            "-fx-padding: 8 12 8 12; " +
            "-fx-font-size: 13px;";

    /** Table header row style */
    public static final String TABLE_HEADER =
            "-fx-background-color: " + COLOR_TABLE_HEADER + "; " +
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold;";

    /** Low stock badge style */
    public static final String LOW_STOCK_BADGE =
            "-fx-background-color: " + COLOR_LOW_STOCK + "; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 10px; " +
            "-fx-background-radius: 4; " +
            "-fx-padding: 2 6 2 6;";

    /** Section title label style */
    public static final String SECTION_TITLE =
            "-fx-font-size: 18px; " +
            "-fx-font-weight: bold; " +
            "-fx-text-fill: " + COLOR_ACCENT + ";";

    /** Small muted label style */
    public static final String LABEL_MUTED =
            "-fx-font-size: 11px; " +
            "-fx-text-fill: #888888;";

    /** Header title (white, large) */
    public static final String HEADER_TITLE =
            "-fx-font-size: 22px; " +
            "-fx-font-weight: bold; " +
            "-fx-text-fill: white;";

    /** Amount / price label style */
    public static final String PRICE_LABEL =
            "-fx-font-size: 24px; " +
            "-fx-font-weight: bold; " +
            "-fx-text-fill: " + COLOR_ACCENT + ";";

    /** Greeting text on dashboard */
    public static final String GREETING_LABEL =
            "-fx-font-size: 16px; " +
            "-fx-font-weight: bold; " +
            "-fx-text-fill: " + COLOR_ACCENT + ";";

    /** Image placeholder box */
    public static final String IMAGE_PLACEHOLDER =
            "-fx-background-color: #D1B3E8; " +
            "-fx-background-radius: 8; " +
            "-fx-min-width: 80; " +
            "-fx-min-height: 80;";

    // Prevent instantiation
    private Styles() {}
}
