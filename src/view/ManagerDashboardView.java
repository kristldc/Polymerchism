package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.control.ScrollPane;

import java.util.List;

/**
 * Manager Dashboard Scene.
 *
 * <h3>Layout</h3>
 * <pre>
 * ┌────────┬──────────────────────────────────────────────┐
 * │        │  Header (Manager Dashboard / Hello, name!)   │
 * │Sidebar ├──────────────────────────────────────────────┤
 * │        │  Stats row: Sales Today | Balance | Txns     │
 * │        ├────────────────────────┬─────────────────────┤
 * │        │  Left panel:           │  Right panel:       │
 * │        │  • Quick Actions VBox  │  Inventory Alerts   │
 * │        │  • Top Performers      │                     │
 * └────────┴────────────────────────┴─────────────────────┘
 * </pre>
 *
 * <h3>Quick Actions (replaces Quick Access)</h3>
 * Buttons go directly to the most-used <em>action</em> inside each module,
 * not to the module landing page (those are already in the sidebar):
 * <ul>
 *   <li><b>Restock Base Materials</b> → shows inline material-picker + quantity dialog</li>
 *   <li><b>Add Product</b>            → shows inline Add Product dialog</li>
 *   <li><b>Convert Materials</b>      → opens Convert screen (too complex inline)</li>
 *   <li><b>Record Cash Entry</b>      → opens Cash Flow screen</li>
 *   <li><b>Add Cashier</b>            → shows inline Add Cashier dialog</li>
 * </ul>
 *
 * <h3>Total Transactions stat</h3>
 * Counts ALL transaction types (sales + restocks + conversions + manual),
 * giving a true picture of operational activity.
 */
public class ManagerDashboardView {

    /**
     * Builds the Manager Dashboard scene.
     *
     * @param managerName        Display name for the greeting
     * @param totalSalesToday    Sum of SALE amounts for today
     * @param currentBalance     Running cash balance
     * @param totalTransactions  Count of ALL transaction records
     * @param lowStockMaterials  Base material names below low-stock threshold
     * @param lowStockProducts   Retail product names below low-stock threshold
     * @param topProduct         Name of best-selling product (or "No sales yet")
     * @param topCashier         Display name of most-active cashier
     * @param onRestockMaterials Goes to Inventory → Base Material tab (Restock shortcut)
     * @param onAddProduct       Goes to Menu Management (Add Product shortcut)
     * @param onConvert          Goes to Convert Materials screen
     * @param onRecordCash       Goes to Cash Flow (Record Entry shortcut)
     * @param onAddCashier       Goes to Users screen (Add Cashier shortcut)
     * @param onInventory        Goes to full Inventory screen (for alert panel button)
     * @param navItems           Sidebar navigation items
     * @param onLogout           Logout action
     * @return Fully built Scene
     */
    public static Scene build(
            String managerName,
            double totalSalesToday,
            double currentBalance,
            long   totalTransactions,
            List<String> lowStockMaterials,
            List<String> lowStockProducts,
            String topProduct,
            String topCashier,
            Runnable onRestockMaterials,
            Runnable onAddProduct,
            Runnable onConvert,
            Runnable onRecordCash,
            Runnable onAddCashier,
            Runnable onInventory,
            List<SidebarView.NavItem> navItems,
            Runnable onLogout
    ) {
        HBox root = new HBox();
        root.setStyle(Styles.MAIN_BG);

        VBox sidebar     = SidebarView.build(navItems, onLogout);
        VBox mainContent = new VBox(0);
        HBox.setHgrow(mainContent, Priority.ALWAYS);
        mainContent.setStyle(Styles.MAIN_BG);

        HBox header = buildHeader(managerName);

        VBox body = new VBox(16);
        body.setPadding(new Insets(20));
        // Do NOT set VGrow on body — let the ScrollPane control vertical growth.

        HBox statsRow = buildStatsRow(totalSalesToday, currentBalance, totalTransactions);

        HBox bottomRow = new HBox(16);
        // Give the bottom row a sensible minimum height so cards are usable
        bottomRow.setMinHeight(420);

        VBox leftPanel  = buildLeftPanel(
                topProduct, topCashier,
                onRestockMaterials, onAddProduct, onConvert, onRecordCash, onAddCashier);
        VBox alertPanel = buildAlertPanel(lowStockMaterials, lowStockProducts, onInventory);

        HBox.setHgrow(leftPanel,  Priority.ALWAYS);
        HBox.setHgrow(alertPanel, Priority.ALWAYS);
        bottomRow.getChildren().addAll(leftPanel, alertPanel);

        body.getChildren().addAll(statsRow, bottomRow);

        // Wrap body in a ScrollPane so all content is reachable regardless of
        // window size or the number of low-stock alerts displayed.
        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(false);           // allow vertical scroll
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setStyle("-fx-background-color:transparent;-fx-border-color:transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        mainContent.getChildren().addAll(header, scroll);
        root.getChildren().addAll(sidebar, mainContent);

        Scene scene = new Scene(root, LoginView.WINDOW_WIDTH, LoginView.WINDOW_HEIGHT);
        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());
        return scene;
    }

    // ── Header ────────────────────────────────────────────────────────────────

    private static HBox buildHeader(String name) {
        HBox h = new HBox();
        h.setStyle(Styles.HEADER_BG);
        h.setPadding(new Insets(14, 22, 14, 22));
        h.setAlignment(Pos.CENTER_LEFT);
        Label t = new Label("Manager Dashboard");
        t.setStyle(Styles.HEADER_TITLE);
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label g = new Label("Hello, " + name + "!");
        g.setStyle("-fx-font-size:13px;-fx-text-fill:rgba(255,255,255,0.9);");
        h.getChildren().addAll(t, sp, g);
        return h;
    }

    // ── Stats row ─────────────────────────────────────────────────────────────

    private static HBox buildStatsRow(double sales, double balance, long txns) {
        HBox row = new HBox(16);
        VBox s1 = statCard("Total Sales Today",  "₱" + String.format("%.2f", sales),  "#8E44AD");
        VBox s2 = statCard("Current Balance",    "₱" + String.format("%.2f", balance),"#6C2D8E");
        VBox s3 = statCard("Total Transactions", String.valueOf(txns),                "#9B59B6");
        for (VBox c : new VBox[]{s1, s2, s3}) HBox.setHgrow(c, Priority.ALWAYS);
        row.getChildren().addAll(s1, s2, s3);
        return row;
    }

    private static VBox statCard(String label, String value, String color) {
        VBox card = new VBox(4);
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

    // ── Left panel: Quick Actions + Top Performers ────────────────────────────

    /**
     * Builds the left panel.
     *
     * <p><b>Quick Actions</b> section uses direct-action shortcuts that do not
     * duplicate the sidebar navigation.  Each button goes straight to an action
     * inside its module rather than to the module's landing page:</p>
     * <ul>
     *   <li>📥 Restock Base Materials → opens Inventory (base material tab)</li>
     *   <li>➕ Add Product            → opens Menu Management</li>
     *   <li>🔄 Convert Materials      → opens Convert screen</li>
     *   <li>💸 Record Cash Entry      → opens Cash Flow</li>
     *   <li>👤 Add Cashier            → opens Users screen</li>
     * </ul>
     *
     * <p><b>Top Performers</b> section shows the best-selling product and the
     * top cashier based on in-memory order history.</p>
     */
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

        // ── Quick Actions ─────────────────────────────────────────────────────
        Label qaTitle = new Label("⚡  Quick Actions");
        qaTitle.setStyle(Styles.SECTION_TITLE);

        VBox btnBox = new VBox(8);
        VBox.setVgrow(btnBox, Priority.ALWAYS);

        // Buttons are distinct from sidebar items – they go directly to actions
        Button restockBtn = qaBtn("📥  Restock Base Materials",  onRestockMaterials, "#5B2182");
        Button addProdBtn = qaBtn("➕  Add Product",              onAddProduct,       "#1A5276");
        Button convertBtn = qaBtn("🔄  Convert Materials",        onConvert,          "#1E8449");
        Button cashBtn    = qaBtn("💸  Record Cash Entry",        onRecordCash,       "#884EA0");
        Button addCashBtn = qaBtn("👤  Add Cashier",              onAddCashier,       "#117A65");

        for (Button b : new Button[]{restockBtn, addProdBtn, convertBtn, cashBtn, addCashBtn}) {
            VBox.setVgrow(b, Priority.ALWAYS);
        }
        btnBox.getChildren().addAll(restockBtn, addProdBtn, convertBtn, cashBtn, addCashBtn);
        panel.getChildren().addAll(qaTitle, btnBox);

        // ── Divider ───────────────────────────────────────────────────────────
        Separator sep = new Separator();
        sep.setStyle("-fx-background-color:#E0D0F0;");
        panel.getChildren().add(sep);

        // ── Top Performers ────────────────────────────────────────────────────
        Label tpTitle = new Label("⭐  Top Performers");
        tpTitle.setStyle(Styles.SECTION_TITLE);
        panel.getChildren().add(tpTitle);

        VBox performerBox = new VBox(10);
        VBox.setVgrow(performerBox, Priority.ALWAYS);
        performerBox.getChildren().addAll(
                featureCard("🏆  Best Seller",  topProduct, "#7D3C98", "#EDE7F6"),
                featureCard("👤  Top Cashier",  topCashier, "#1A5276", "#EBF5FB"));
        panel.getChildren().add(performerBox);

        return panel;
    }

    /**
     * Builds a full-width action button with a custom background colour.
     *
     * @param label   Button text (may include emoji)
     * @param action  Runnable executed on click
     * @param bgColor Hex colour for the button background
     * @return Styled {@link Button}
     */
    private static Button qaBtn(String label, Runnable action, String bgColor) {
        Button b = new Button(label);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setMinHeight(44);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setStyle(
                "-fx-background-color:" + bgColor + ";"
                + "-fx-text-fill:white;"
                + "-fx-font-size:13px;-fx-font-weight:bold;"
                + "-fx-background-radius:8;"
                + "-fx-padding:10 18 10 18;"
                + "-fx-cursor:hand;");
        b.setOnMouseEntered(e -> b.setStyle(
                "-fx-background-color:derive(" + bgColor + ", -20%);"
                + "-fx-text-fill:white;"
                + "-fx-font-size:13px;-fx-font-weight:bold;"
                + "-fx-background-radius:8;"
                + "-fx-padding:10 18 10 18;"
                + "-fx-cursor:hand;"));
        b.setOnMouseExited(e -> b.setStyle(
                "-fx-background-color:" + bgColor + ";"
                + "-fx-text-fill:white;"
                + "-fx-font-size:13px;-fx-font-weight:bold;"
                + "-fx-background-radius:8;"
                + "-fx-padding:10 18 10 18;"
                + "-fx-cursor:hand;"));
        b.setOnAction(e -> action.run());
        return b;
    }

    /**
     * Builds a small feature card with a coloured header strip and a value label.
     *
     * @param heading     Card title shown in the header strip
     * @param value       Value shown in the card body
     * @param headerColor Background colour of the header strip
     * @param bodyColor   Background colour of the card body
     * @return VBox card
     */
    private static VBox featureCard(String heading, String value,
                                     String headerColor, String bodyColor) {
        VBox card = new VBox(0);
        card.setStyle("-fx-background-radius:8;-fx-border-radius:8;"
                + "-fx-border-color:#D1B3E8;-fx-border-width:1;");
        VBox.setVgrow(card, Priority.ALWAYS);

        Label headLbl = new Label(heading);
        headLbl.setMaxWidth(Double.MAX_VALUE);
        headLbl.setStyle("-fx-background-color:" + headerColor + ";"
                + "-fx-text-fill:white;-fx-font-size:11px;-fx-font-weight:bold;"
                + "-fx-padding:6 10 6 10;-fx-background-radius:8 8 0 0;");

        Label valLbl = new Label(value);
        valLbl.setMaxWidth(Double.MAX_VALUE);
        valLbl.setMaxHeight(Double.MAX_VALUE);
        valLbl.setWrapText(true);
        valLbl.setStyle("-fx-background-color:" + bodyColor + ";"
                + "-fx-text-fill:#2C2C2C;-fx-font-size:14px;-fx-font-weight:bold;"
                + "-fx-padding:10;-fx-background-radius:0 0 8 8;");
        VBox.setVgrow(valLbl, Priority.ALWAYS);

        card.getChildren().addAll(headLbl, valLbl);
        return card;
    }

    // ── Inventory Alert panel ─────────────────────────────────────────────────

    /**
     * Builds the right-side panel listing low-stock items.
     * Split into two colour-coded sections: Base Materials (red) and
     * Retail Products (orange).  Shows an "all OK" message when nothing is low.
     *
     * @param lowMaterials Base material names below the low-stock threshold
     * @param lowProducts  Product names below the low-stock threshold
     * @param onInventory  Navigates to the Inventory screen
     * @return Alert panel VBox
     */
    private static VBox buildAlertPanel(
            List<String> lowMaterials,
            List<String> lowProducts,
            Runnable onInventory) {

        VBox panel = new VBox(8);
        panel.setStyle(Styles.CARD_PANEL);
        VBox.setVgrow(panel, Priority.ALWAYS);

        boolean anyAlert = !lowMaterials.isEmpty() || !lowProducts.isEmpty();

        Label title = new Label(anyAlert ? "⚠  Inventory Alerts" : "✓  Inventory Status");
        title.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-text-fill:"
                + (anyAlert ? "#C0392B" : "#27AE60") + ";");
        panel.getChildren().add(title);

        if (!anyAlert) {
            Label ok = new Label("All stock levels are sufficient.");
            ok.setStyle("-fx-font-size:12px;-fx-text-fill:#555;");
            panel.getChildren().add(ok);
        } else {
            ScrollPane scroll = new ScrollPane();
            scroll.setFitToWidth(true);
            scroll.setStyle("-fx-background-color:transparent;-fx-border-color:transparent;");
            VBox.setVgrow(scroll, Priority.ALWAYS);
            VBox list = new VBox(6);

            if (!lowMaterials.isEmpty()) {
                Label sec = new Label("Base Materials:");
                sec.setStyle("-fx-font-weight:bold;-fx-font-size:12px;-fx-text-fill:#7D3C98;");
                list.getChildren().add(sec);
                for (String m : lowMaterials) list.getChildren().add(alertRow(m, "#E74C3C"));
            }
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

        Button viewBtn = new Button("→ Go to Inventory");
        viewBtn.setStyle(Styles.BUTTON_SECONDARY);
        viewBtn.setOnAction(e -> onInventory.run());
        panel.getChildren().add(viewBtn);
        return panel;
    }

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
