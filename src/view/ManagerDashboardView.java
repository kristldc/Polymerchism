package view;

// for layout containers
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;

// for UI controls (Label, Button, ScrollPane, Separator, etc.)
import javafx.scene.control.*;

// for layout panes (HBox, VBox, Region, Priority)
import javafx.scene.layout.*;
import javafx.scene.control.ScrollPane;

import java.util.List;



//this class  builds the Manager Dashboard screen
public class ManagerDashboardView {

    //this method assembles the full Manager Dashboard scene and returns it so SceneManager can swap it onto the primary stage
     	// Runnable parameters are wired in ManagerDashboardController 
    public static Scene build(
    	//parameters
            String managerName,           // shown in the greeting label top-right
            double totalSalesToday,       // sum of SALE transactions today
            double currentBalance,        // live running cash balance
            long   totalTransactions,     // count of ALL transaction types
            List<String> lowStockMaterials, // base material names below threshold
            List<String> lowStockProducts,  // retail product names below threshold
            String topProduct,            // best-selling product name (or "No sales yet")
            String topCashier,            // most-active cashier display name
            Runnable onRestockMaterials,  // opens Inventory on the Base Material tab
            Runnable onAddProduct,        // opens Menu Management (Add Product)
            Runnable onConvert,           // opens Convert Materials screen
            Runnable onRecordCash,        // opens Cash Flow screen
            Runnable onAddCashier,        // opens User Management (Add Cashier)
            Runnable onInventory,         // "Go to Inventory" button in the alert panel
            List<SidebarView.NavItem> navItems, // sidebar nav buttons
            Runnable onLogout
    ) {
    	
    	
        // root is a horizontal box: sidebar on the left, everything else on the right
        HBox root = new HBox();
        root.setStyle(Styles.MAIN_BG);

        VBox sidebar     = SidebarView.build(navItems, onLogout);
        VBox mainContent = new VBox(0); // 0 spacing — children control their own margins
        HBox.setHgrow(mainContent, Priority.ALWAYS); // mainContent fills remaining width
        mainContent.setStyle(Styles.MAIN_BG);

        HBox header = buildHeader(managerName);

        // body holds the stats row and the two-panel bottom row, with 16px gaps
        VBox body = new VBox(16);
        body.setPadding(new Insets(20));
        // don't setVgrow on body — the ScrollPane below controls vertical growth

        HBox statsRow = buildStatsRow(totalSalesToday, currentBalance, totalTransactions);

        // bottomRow holds the left panel (quick actions + top performers)
        // and the right panel (inventory alerts) side by side
        HBox bottomRow = new HBox(16);
        bottomRow.setMinHeight(420); // give the cards a usable minimum height

        VBox leftPanel  = buildLeftPanel(
                topProduct, topCashier,
                onRestockMaterials, onAddProduct, onConvert, onRecordCash, onAddCashier);
        VBox alertPanel = buildAlertPanel(lowStockMaterials, lowStockProducts, onInventory);

        // both panels grow equally to fill the row
        HBox.setHgrow(leftPanel,  Priority.ALWAYS);
        HBox.setHgrow(alertPanel, Priority.ALWAYS);
        bottomRow.getChildren().addAll(leftPanel, alertPanel);

        body.getChildren().addAll(statsRow, bottomRow);

        // wrap body in a ScrollPane so nothing gets cut off on small screens
        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);   // body stretches to fill the scroll pane width
        scroll.setFitToHeight(false); // height is scrollable — don't force-fit
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);    // no horizontal scrollbar
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setStyle("-fx-background-color:transparent;-fx-border-color:transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS); // scroll pane fills the remaining vertical space

        mainContent.getChildren().addAll(header, scroll);
        root.getChildren().addAll(sidebar, mainContent);

        // bind scene dimensions to root so everything resizes with the window
        Scene scene = new Scene(root, LoginView.WINDOW_WIDTH, LoginView.WINDOW_HEIGHT);
        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());
        return scene;
    }

    

    // this method builds the purple header bar with the screen title on the left
    	// and a greeting ("Hello, [name]!") on the right
    private static HBox buildHeader(String name) {
        HBox h = new HBox();
        h.setStyle(Styles.HEADER_BG);
        h.setPadding(new Insets(14, 22, 14, 22));
        h.setAlignment(Pos.CENTER_LEFT);

        Label t = new Label("Manager Dashboard");
        t.setStyle(Styles.HEADER_TITLE);

        // spacer pushes the greeting label all the way to the right
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label g = new Label("Hello, " + name + "!");
        g.setStyle("-fx-font-size:13px;-fx-text-fill:rgba(255,255,255,0.9);");

        h.getChildren().addAll(t, sp, g);
        return h;
    }


    // this method builds the three stat cards in a horizontal row
    	// each card shows one summary number (sales, balance, or total transactions)
    private static HBox buildStatsRow(double sales, double balance, long txns) {
        HBox row = new HBox(16);

        VBox s1 = statCard("Total Sales Today",  "₱" + String.format("%.2f", sales),  "#8E44AD");
        VBox s2 = statCard("Current Balance",    "₱" + String.format("%.2f", balance), "#6C2D8E");
        VBox s3 = statCard("Total Transactions", String.valueOf(txns),                 "#9B59B6");

        // all three cards grow equally so they share the row width evenly
        for (VBox c : new VBox[]{s1, s2, s3}) HBox.setHgrow(c, Priority.ALWAYS);
        row.getChildren().addAll(s1, s2, s3);
        return row;
    }

    
    
    // this method builds a single summary card with a large value label and a smaller descriptor label
    private static VBox statCard(String label, String value, String color) {
        VBox card = new VBox(4); // 4px gap between value and label
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color:" + color
                + ";-fx-background-radius:10;-fx-padding:16;");

        Label v = new Label(value);
        v.setStyle("-fx-font-size:22px;-fx-font-weight:bold;-fx-text-fill:white;");

        Label l = new Label(label);
        l.setStyle("-fx-font-size:11px;-fx-text-fill:rgba(255,255,255,0.85);");

        card.getChildren().addAll(v, l);
        return card;
    }


    
    
    // this method builds the left panel which has two sections stacked vertically:
    	//   1. Quick Actions — colored shortcut buttons for the most common manager tasks
    	//   2. Top Performers — feature cards showing best-selling product and top cashier
    private static VBox buildLeftPanel(
            String topProduct,
            String topCashier,
            Runnable onRestockMaterials,
            Runnable onAddProduct,
            Runnable onConvert,
            Runnable onRecordCash,
            Runnable onAddCashier) {

        VBox panel = new VBox(16);
        panel.setStyle(Styles.CARD_PANEL);
        VBox.setVgrow(panel, Priority.ALWAYS);

        
// Quick Actions section
        Label qaTitle = new Label("⚡  Quick Actions");
        qaTitle.setStyle(Styles.SECTION_TITLE);

        // btnBox holds all the action buttons with 8px gaps between them
        VBox btnBox = new VBox(8);
        VBox.setVgrow(btnBox, Priority.ALWAYS);

        // each button has its own color to visually distinguish the action type
        Button restockBtn = qaBtn("📥  Restock Base Materials",  onRestockMaterials, "#5B2182");
        Button addProdBtn = qaBtn("➕  Add Product",              onAddProduct,       "#1A5276");
        Button convertBtn = qaBtn("🔄  Convert Materials",        onConvert,          "#1E8449");
        Button cashBtn    = qaBtn("💸  Record Cash Entry",        onRecordCash,       "#884EA0");
        Button addCashBtn = qaBtn("👤  Add Cashier",              onAddCashier,       "#117A65");

        // all buttons grow vertically to fill btnBox evenly
        for (Button b : new Button[]{restockBtn, addProdBtn, convertBtn, cashBtn, addCashBtn}) {
            VBox.setVgrow(b, Priority.ALWAYS);
        }
        btnBox.getChildren().addAll(restockBtn, addProdBtn, convertBtn, cashBtn, addCashBtn);
        panel.getChildren().addAll(qaTitle, btnBox);

        // visual divider between Quick Actions and Top Performers
        Separator sep = new Separator();
        sep.setStyle("-fx-background-color:#E0D0F0;");
        panel.getChildren().add(sep);

        
// Top Performers section
        Label tpTitle = new Label("⭐  Top Performers");
        tpTitle.setStyle(Styles.SECTION_TITLE);
        panel.getChildren().add(tpTitle);

        VBox performerBox = new VBox(10);
        VBox.setVgrow(performerBox, Priority.ALWAYS);

        // two feature cards: one for best-selling product, one for top cashier
        performerBox.getChildren().addAll(
                featureCard("🏆  Best Seller", topProduct, "#7D3C98", "#EDE7F6"),
                featureCard("👤  Top Cashier", topCashier, "#1A5276", "#EBF5FB"));
        panel.getChildren().add(performerBox);

        return panel;
    }

    
    
    // this method builds a full-width colored action button for the Quick Actions section
    	// the button darkens slightly on hover using JavaFX's derive() color function
    private static Button qaBtn(String label, Runnable action, String bgColor) {
        Button b = new Button(label);
        b.setMaxWidth(Double.MAX_VALUE); // stretch to fill container width
        b.setMinHeight(44);
        b.setAlignment(Pos.CENTER_LEFT); // text left-aligned inside the button

        String base = "-fx-background-color:" + bgColor + ";"
                + "-fx-text-fill:white;"
                + "-fx-font-size:13px;-fx-font-weight:bold;"
                + "-fx-background-radius:8;"
                + "-fx-padding:10 18 10 18;"
                + "-fx-cursor:hand;";

        // hover state: derive() darkens the base color by 20%
        String hover = "-fx-background-color:derive(" + bgColor + ", -20%);"
                + "-fx-text-fill:white;"
                + "-fx-font-size:13px;-fx-font-weight:bold;"
                + "-fx-background-radius:8;"
                + "-fx-padding:10 18 10 18;"
                + "-fx-cursor:hand;";

        b.setStyle(base);
        b.setOnMouseEntered(e -> b.setStyle(hover));
        b.setOnMouseExited(e -> b.setStyle(base));
        b.setOnAction(e -> action.run());
        return b;
    }

    
    
    // this method builds a small two-part card: a colored header strip on top,
    	// and a value label on the bottom — used for Best Seller and Top Cashier
    private static VBox featureCard(String heading, String value,
                                     String headerColor, String bodyColor) {
        VBox card = new VBox(0); // no gap — header and body touch each other
        card.setStyle("-fx-background-radius:8;-fx-border-radius:8;"
                + "-fx-border-color:#D1B3E8;-fx-border-width:1;");
        VBox.setVgrow(card, Priority.ALWAYS);

        // colored header strip at the top of the card
        Label headLbl = new Label(heading);
        headLbl.setMaxWidth(Double.MAX_VALUE);
        headLbl.setStyle("-fx-background-color:" + headerColor + ";"
                + "-fx-text-fill:white;-fx-font-size:11px;-fx-font-weight:bold;"
                + "-fx-padding:6 10 6 10;-fx-background-radius:8 8 0 0;");

        // value area below the header — shows the product name or cashier name
        Label valLbl = new Label(value);
        valLbl.setMaxWidth(Double.MAX_VALUE);
        valLbl.setMaxHeight(Double.MAX_VALUE);
        valLbl.setWrapText(true); // wraps long names instead of overflowing
        valLbl.setStyle("-fx-background-color:" + bodyColor + ";"
                + "-fx-text-fill:#2C2C2C;-fx-font-size:14px;-fx-font-weight:bold;"
                + "-fx-padding:10;-fx-background-radius:0 0 8 8;");
        VBox.setVgrow(valLbl, Priority.ALWAYS);

        card.getChildren().addAll(headLbl, valLbl);
        return card;
    }


    
    // this method builds the right-side inventory alert panel
    private static VBox buildAlertPanel(
            List<String> lowMaterials,
            List<String> lowProducts,
            Runnable onInventory) {

        VBox panel = new VBox(8);
        panel.setStyle(Styles.CARD_PANEL);
        VBox.setVgrow(panel, Priority.ALWAYS);

        boolean anyAlert = !lowMaterials.isEmpty() || !lowProducts.isEmpty();

        // panel title changes color based on whether there are any alerts
        Label title = new Label(anyAlert ? "⚠  Inventory Alerts" : "✓  Inventory Status");
        title.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-text-fill:"
                + (anyAlert ? "#C0392B" : "#27AE60") + ";");
        panel.getChildren().add(title);

        
        // if nothing is low-stock, it shows a simple "all OK" message
        if (!anyAlert) {
            // everything is fine — just show a reassuring message
            Label ok = new Label("All stock levels are sufficient.");
            ok.setStyle("-fx-font-size:12px;-fx-text-fill:#555;");
            panel.getChildren().add(ok);
        
         // if there are alerts, it shows two colour-coded sections:
            // red dots  = base materials below threshold
            // orange dots = retail products below threshold
        } else {
            // wrap the alert list in a ScrollPane in case it's very long
            ScrollPane scroll = new ScrollPane();
            scroll.setFitToWidth(true);
            scroll.setStyle("-fx-background-color:transparent;-fx-border-color:transparent;");
            VBox.setVgrow(scroll, Priority.ALWAYS);

            VBox list = new VBox(6);

            // base materials section (red dots)
            if (!lowMaterials.isEmpty()) {
                Label sec = new Label("Base Materials:");
                sec.setStyle("-fx-font-weight:bold;-fx-font-size:12px;-fx-text-fill:#7D3C98;");
                list.getChildren().add(sec);
                for (String m : lowMaterials) list.getChildren().add(alertRow(m, "#E74C3C"));
            }

            // retail products section (orange dots)
            if (!lowProducts.isEmpty()) {
                Label sec = new Label("Retail Products:");
                sec.setStyle("-fx-font-weight:bold;-fx-font-size:12px;"
                        + "-fx-text-fill:#7D3C98;-fx-padding:6 0 0 0;");
                list.getChildren().add(sec);
                for (String p : lowProducts) list.getChildren().add(alertRow(p, "#E67E22"));
            }

            scroll.setContent(list);
            panel.getChildren().add(scroll);
        }

        // "Go to Inventory" button at the bottom so the manager can act on the alerts
        Button viewBtn = new Button("→ Go to Inventory");
        viewBtn.setStyle(Styles.BUTTON_SECONDARY);
        viewBtn.setOnAction(e -> onInventory.run());
        panel.getChildren().add(viewBtn);
        return panel;
    }

    
    
    // this method builds a single alert row: a colored dot + the item name
    private static HBox alertRow(String name, String dotColor) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill:" + dotColor + ";-fx-font-size:10px;");

        Label lbl = new Label(name);
        lbl.setStyle("-fx-font-size:12px;");

        row.getChildren().addAll(dot, lbl);
        return row;
    }
}

//Reference: derive() — https://docs.oracle.com/javase/8/javafx/api/javafx/scene/doc-files/cssref.html
