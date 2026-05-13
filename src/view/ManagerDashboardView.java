package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;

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
 * │        ├───────────────────────┬──────────────────────┤
 * │        │  Left panel:          │  Right panel:        │
 * │        │  • Quick Access VBox  │  Inventory Alerts    │
 * │        │  • Top Performers     │                      │
 * └────────┴───────────────────────┴──────────────────────┘
 * </pre>
 *
 * <p>Quick Access buttons are laid out in a {@link VBox} inside the left panel
 * so they fill the available vertical space.  Top Performer cards sit below them,
 * also stretching to fill remaining space — no dead white space.</p>
 *
 * <p>The <b>Total Transactions</b> stat card counts ALL transaction records
 * (sales + restocks + conversions + manual entries), not just sales.</p>
 */
public class ManagerDashboardView {

    /**
     * Builds the Manager Dashboard scene.
     *
     * @param managerName       Display name of the logged-in manager
     * @param totalSalesToday   Sum of all SALE amounts today
     * @param currentBalance    Current running cash balance
     * @param totalTransactions Count of ALL transaction records (all types)
     * @param lowStockMaterials Names of base materials below the low-stock threshold
     * @param lowStockProducts  Names of retail products below the low-stock threshold
     * @param topProduct        Name of the best-selling product (or "No sales yet")
     * @param topCashier        Display name of the most-active cashier
     * @param onInventory       Routes to the Inventory screen
     * @param onMenu            Routes to the Menu Management screen
     * @param onCashFlow        Routes to the Cash Flow screen
     * @param onUsers           Routes to the Users screen
     * @param onConvert         Routes to Convert Materials screen
     * @param navItems          Sidebar navigation items
     * @param onLogout          Logout action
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
            Runnable onInventory,
            Runnable onMenu,
            Runnable onCashFlow,
            Runnable onUsers,
            Runnable onConvert,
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
        VBox.setVgrow(body, Priority.ALWAYS);

        HBox statsRow = buildStatsRow(totalSalesToday, currentBalance, totalTransactions);

        HBox bottomRow = new HBox(16);
        VBox.setVgrow(bottomRow, Priority.ALWAYS);

        // Left panel: Quick Access + Top Performers stacked in a VBox
        VBox leftPanel = buildLeftPanel(
                topProduct, topCashier,
                onInventory, onMenu, onCashFlow, onUsers, onConvert);
        VBox alertPanel = buildAlertPanel(lowStockMaterials, lowStockProducts, onInventory);

        HBox.setHgrow(leftPanel,  Priority.ALWAYS);
        HBox.setHgrow(alertPanel, Priority.ALWAYS);
        bottomRow.getChildren().addAll(leftPanel, alertPanel);

        body.getChildren().addAll(statsRow, bottomRow);
        mainContent.getChildren().addAll(header, body);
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

    // ── Left panel: Quick Access + Top Performers ─────────────────────────────

    /**
     * Builds the left panel containing Quick Access buttons (full-width VBox)
     * and Top Performer cards below them.  Both sections grow to fill the
     * available vertical space so there is no dead white area.
     */
    private static VBox buildLeftPanel(
            String topProduct, String topCashier,
            Runnable onInventory, Runnable onMenu, Runnable onCashFlow,
            Runnable onUsers, Runnable onConvert) {

        VBox panel = new VBox(16);
        panel.setStyle(Styles.CARD_PANEL);
        VBox.setVgrow(panel, Priority.ALWAYS);

        // ── Quick Access section ──────────────────────────────────────────────
        Label qaTitle = new Label("⚡  Quick Access");
        qaTitle.setStyle(Styles.SECTION_TITLE);

        // Buttons in a VBox so they fill space evenly
        VBox btnBox = new VBox(10);
        VBox.setVgrow(btnBox, Priority.ALWAYS);

        Button inventoryBtn = qaBtn("📦  Inventory",         onInventory);
        Button menuBtn      = qaBtn("🍽️  Menu Management",  onMenu);
        Button cashFlowBtn  = qaBtn("💰  Cash Flow",         onCashFlow);
        Button usersBtn     = qaBtn("👤  Users",             onUsers);
        Button convertBtn   = qaBtn("🔄  Convert Materials", onConvert);

        for (Button b : new Button[]{inventoryBtn, menuBtn, cashFlowBtn, usersBtn, convertBtn}) {
            VBox.setVgrow(b, Priority.ALWAYS);
        }
        btnBox.getChildren().addAll(inventoryBtn, menuBtn, cashFlowBtn, usersBtn, convertBtn);

        panel.getChildren().addAll(qaTitle, btnBox);

        // ── Divider ───────────────────────────────────────────────────────────
        Separator sep = new Separator();
        sep.setStyle("-fx-background-color:#E0D0F0;");
        panel.getChildren().add(sep);

        // ── Top Performers section ────────────────────────────────────────────
        Label tpTitle = new Label("⭐  Top Performers");
        tpTitle.setStyle(Styles.SECTION_TITLE);
        panel.getChildren().add(tpTitle);

        VBox performerBox = new VBox(10);
        VBox.setVgrow(performerBox, Priority.ALWAYS);
        performerBox.getChildren().addAll(
                featureCard("🏆  Best Seller",  topProduct, "#7D3C98", "#EDE7F6"),
                featureCard("👤  Top Cashier",  topCashier, "#1A5276", "#EBF5FB")
        );
        panel.getChildren().add(performerBox);

        return panel;
    }

    /**
     * Quick-access button: full width, min 44px tall, primary style.
     */
    private static Button qaBtn(String label, Runnable action) {
        Button b = new Button(label);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setMinHeight(44);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setStyle(Styles.BUTTON_PRIMARY
                + "-fx-font-size:13px;-fx-padding:10 18 10 18;");
        b.setOnAction(e -> action.run());
        return b;
    }

    /**
     * Builds a single feature card with a coloured header strip and value label.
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
     * Right panel listing low-stock base materials and products in colour-coded
     * sections, or an "all OK" confirmation if nothing is low.
     */
    private static VBox buildAlertPanel(
            List<String> lowMaterials, List<String> lowProducts,
            Runnable onInventory) {

        VBox panel = new VBox(8);
        panel.setStyle(Styles.CARD_PANEL);
        VBox.setVgrow(panel, Priority.ALWAYS);

        boolean anyAlert = !lowMaterials.isEmpty() || !lowProducts.isEmpty();

        Label panelTitle = new Label(anyAlert ? "⚠  Inventory Alerts" : "✓  Inventory Status");
        panelTitle.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-text-fill:"
                + (anyAlert ? "#C0392B" : "#27AE60") + ";");
        panel.getChildren().add(panelTitle);

        if (!anyAlert) {
            Label okLbl = new Label("All stock levels are sufficient.");
            okLbl.setStyle("-fx-font-size:12px;-fx-text-fill:#555;");
            panel.getChildren().add(okLbl);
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
                sec.setStyle("-fx-font-weight:bold;-fx-font-size:12px;-fx-text-fill:#7D3C98;"
                        + "-fx-padding:6 0 0 0;");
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
