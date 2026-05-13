package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import model.menu.Product;
import model.sales.OrderEntry;

import java.io.File;
import java.util.List;
import java.util.function.Consumer;

/**
 * Cashier Dashboard Scene.
 *
 * Layout:
 * ┌──────────┬────────────────────────────────┬──────────────────┐
 * │          │  Header: Cashier Dashboard      │                  │
 * │ Sidebar  ├────────────────────────────────┤  Active Order    │
 * │ (purple) │  Product Grid (scrollable)     │  Panel           │
 * │          │                                │  (checkout etc.) │
 * │          ├────────────────────────────────┴──────────────────┤
 * │          │  Low-stock alert strip (bottom, only if needed)   │
 * └──────────┴───────────────────────────────────────────────────┘
 *
 * Images loaded from assets/images/ if files exist; placeholder shown otherwise.
 * VAT (5%) is computed on the order TOTAL, not per item.
 */
public class CashierDashboardView {

    @FunctionalInterface public interface ProductClickCallback { void onClick(Product product); }
    @FunctionalInterface public interface CheckoutCallback { void onCheckout(double amountTendered); }

    public static Scene build(
            String cashierName,
            List<Product> products,
            List<OrderEntry> activeOrderEntries,
            double subtotal, double taxAmount, double orderTotal,
            List<String> lowStockAlerts,
            ProductClickCallback onProductClick,
            Consumer<String> onRemoveEntry,
            CheckoutCallback onCheckout,
            Runnable onAll,
            Runnable onShirts,
            Runnable onTotes,
            Runnable onPins,
            Runnable onViewInventory,
            List<SidebarView.NavItem> navItems,
            Runnable onLogout
    ) {
        HBox root = new HBox();
        root.setStyle(Styles.MAIN_BG);

        VBox sidebar = SidebarView.build(navItems, onLogout);

        VBox mainContent = new VBox(0);
        HBox.setHgrow(mainContent, Priority.ALWAYS);
        mainContent.setStyle(Styles.MAIN_BG);

        VBox header = buildHeader(
                "Cashier Dashboard",
                cashierName,
                onAll,
                onShirts,
                onTotes,
                onPins
        );

        HBox contentRow = new HBox(12);
        contentRow.setPadding(new Insets(8));
        VBox.setVgrow(contentRow, Priority.ALWAYS);

        // Product grid (left)
        ScrollPane productScroll = new ScrollPane(buildProductGrid(products, onProductClick));
        productScroll.setFitToWidth(true);
        productScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; " +
                "-fx-border-color: transparent;");
        HBox.setHgrow(productScroll, Priority.ALWAYS);
        VBox.setVgrow(productScroll, Priority.ALWAYS);

        // Order panel (right)
        VBox orderPanel = buildOrderPanel(activeOrderEntries, subtotal, taxAmount, orderTotal,
                onRemoveEntry, onCheckout);
        orderPanel.setMinWidth(270);
        orderPanel.setMaxWidth(320);

        contentRow.getChildren().addAll(productScroll, orderPanel);

        HBox alertStrip = buildLowStockStrip(lowStockAlerts, onViewInventory);

        mainContent.getChildren().addAll(header, contentRow, alertStrip);
        root.getChildren().addAll(sidebar, mainContent);

        Scene scene = new Scene(root, LoginView.WINDOW_WIDTH, LoginView.WINDOW_HEIGHT);
        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());
        return scene;
    }

    // ---- Header ----
    private static VBox buildHeader(
            String title,
            String name,
            Runnable onAll,
            Runnable onShirts,
            Runnable onTotes,
            Runnable onPins
    ) {

        VBox header = new VBox(10);
        header.setStyle(Styles.HEADER_BG);
        header.setPadding(new Insets(14, 22, 14, 22));

        // TOP ROW
        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label t = new Label(title);
        t.setStyle(Styles.HEADER_TITLE);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label g = new Label("Hello, " + name + "!");
        g.setStyle("-fx-font-size: 13px; -fx-text-fill: rgba(255,255,255,0.9);");

        topRow.getChildren().addAll(t, sp, g);

        // FILTER ROW
        HBox filters = new HBox(10);
        filters.setAlignment(Pos.CENTER_LEFT);

        Button all = new Button("All");
        Button shirts = new Button("Shirts");
        Button totes = new Button("Totes");
        Button pins = new Button("Pins");

        for (Button b : List.of(all, shirts, totes, pins)) {

            b.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.15);" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 12px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-background-radius: 8;" +
                    "-fx-padding: 6 14 6 14;" +
                    "-fx-cursor: hand;"
            );

            b.setOnMouseEntered(e ->
                    b.setStyle(
                            "-fx-background-color: rgba(255,255,255,0.3);" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 12px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-background-radius: 8;" +
                            "-fx-padding: 6 14 6 14;" +
                            "-fx-cursor: hand;"
                    )
            );

            b.setOnMouseExited(e ->
                    b.setStyle(
                            "-fx-background-color: rgba(255,255,255,0.15);" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 12px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-background-radius: 8;" +
                            "-fx-padding: 6 14 6 14;" +
                            "-fx-cursor: hand;"
                    )
            );
        }

        // CALLBACKS
        all.setOnAction(e -> onAll.run());
        shirts.setOnAction(e -> onShirts.run());
        totes.setOnAction(e -> onTotes.run());
        pins.setOnAction(e -> onPins.run());

        filters.getChildren().addAll(all, shirts, totes, pins);

        header.getChildren().addAll(topRow, filters);

        return header;
    }

    // ---- Product Grid ----
    private static GridPane buildProductGrid(List<Product> products, ProductClickCallback cb) {
        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(12);
        grid.setPadding(new Insets(2));
        grid.setStyle("-fx-background-color: transparent;");
        int col = 0, row = 0, maxCols = 3;
        for (Product p : products) {
            grid.add(buildProductCard(p, cb), col, row);
            if (++col >= maxCols) { col = 0; row++; }
        }
        return grid;
    }

    private static VBox buildProductCard(Product product, ProductClickCallback cb) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(10));
        card.setPrefSize(155, 200);
        //card.setMaxSize(145, 155);

        boolean unavail = !product.isAvailable() || product.getStockQuantity() <= 0;
        if (unavail) {
            card.setStyle("-fx-background-color: #CCCCCC; -fx-background-radius: 12; -fx-opacity: 0.6;");
        } else {
            card.setStyle(Styles.PRODUCT_CARD);
            card.setOnMouseEntered(e -> card.setStyle(Styles.PRODUCT_CARD_HOVER));
            card.setOnMouseExited(e -> card.setStyle(Styles.PRODUCT_CARD));
            card.setOnMouseClicked(e -> cb.onClick(product));
        }

        // Image (load from file if exists, else placeholder)
        StackPane imgBox = new StackPane();
        imgBox.setMinSize(200,200); imgBox.setMaxSize(200,200);
        imgBox.setStyle("-fx-background-color: rgba(255,255,255,0.3); -fx-background-radius: 8;");
        File imgFile = new File(product.getImagePath());
        if (imgFile.exists()) {
            ImageView iv = new ImageView(new Image(imgFile.toURI().toString()));
            iv.setFitWidth(200); iv.setFitHeight(200); iv.setPreserveRatio(true);
            imgBox.getChildren().add(iv);
        } else {
            Label lbl = new Label("[Image]");
            lbl.setStyle("-fx-text-fill: white; -fx-font-size: 10px;");
            imgBox.getChildren().add(lbl);
        }

        Label name = new Label(product.getName());
        name.setStyle("-fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold; " +
                "-fx-wrap-text: true; -fx-text-alignment: center;");
        name.setWrapText(true);
        name.setAlignment(Pos.CENTER);
        name.setMaxWidth(Double.MAX_VALUE);
        name.setStyle(name.getStyle() + "-fx-text-alignment: center;");

        Label price = new Label("₱" + String.format("%.2f", product.computeSellingPrice()));
        price.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold;");

        Label stock = new Label("Stock: " + product.getStockQuantity());
        stock.setStyle("-fx-text-fill: rgba(255,255,255,0.8); -fx-font-size: 10px;");

        VBox textBox = new VBox(4);
        textBox.setAlignment(Pos.CENTER);
        textBox.getChildren().addAll(name, price, stock);
        
        card.getChildren().addAll(imgBox, textBox);
        if (unavail) {
            Label u = new Label("UNAVAILABLE");
            u.setStyle(Styles.LOW_STOCK_BADGE);
            card.getChildren().add(u);
        }
        
        
        return card;
    }

    // ---- Order Panel ----
    private static VBox buildOrderPanel(
            List<OrderEntry> entries, double subtotal, double taxAmount, double total,
            Consumer<String> onRemove, CheckoutCallback onCheckout) {
        VBox panel = new VBox(8);
        panel.setStyle(Styles.CARD_PANEL);
        panel.setPadding(new Insets(14));

        Label title = new Label("Active Order");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + Styles.COLOR_ACCENT + ";");
        panel.getChildren().add(title);

        // Divider
        Label sep = new Label(); sep.setMaxWidth(Double.MAX_VALUE);
        sep.setStyle("-fx-border-color: #D0C0E0; -fx-border-width: 0 0 1 0; -fx-min-height: 1;");
        panel.getChildren().add(sep);

        // Entries
        ScrollPane entryScroll = new ScrollPane();
        entryScroll.setFitToWidth(true);
        entryScroll.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        entryScroll.setMaxHeight(260);
        VBox entryBox = new VBox(6);
        if (entries.isEmpty()) {
            Label empty = new Label("No items yet.\nClick a product to add.");
            empty.setStyle("-fx-text-fill: #999999; -fx-font-size: 11px; -fx-text-alignment: center;");
            empty.setWrapText(true);
            entryBox.getChildren().add(empty);
        } else {
            for (OrderEntry e : entries) entryBox.getChildren().add(buildEntryRow(e, onRemove));
        }
        entryScroll.setContent(entryBox);
        panel.getChildren().add(entryScroll);

        Region sp = new Region(); VBox.setVgrow(sp, Priority.ALWAYS);
        panel.getChildren().add(sp);

        // Subtotal
        panel.getChildren().add(makeAmountRow("Subtotal:", subtotal, false));
        // Tax breakdown
        panel.getChildren().add(makeAmountRow("VAT (5% of subtotal):", taxAmount, false));
        // Total
        panel.getChildren().add(makeAmountRow("TOTAL:", total, true));

        // Checkout button
        Button checkoutBtn = new Button("Check Out");
        checkoutBtn.setMaxWidth(Double.MAX_VALUE);
        checkoutBtn.setStyle(Styles.BUTTON_PRIMARY);
        checkoutBtn.setDisable(entries.isEmpty());
        checkoutBtn.setOnAction(e -> {
            TextInputDialog dlg = new TextInputDialog();
            dlg.setTitle("Checkout");
            dlg.setHeaderText("Total: ₱" + String.format("%.2f", total) +
                    "  (incl. ₱" + String.format("%.2f", taxAmount) + " VAT)");
            dlg.setContentText("Amount Tendered (₱):");
            dlg.showAndWait().ifPresent(s -> {
                try { onCheckout.onCheckout(Double.parseDouble(s.trim())); }
                catch (NumberFormatException ex) {
                    new Alert(Alert.AlertType.ERROR, "Enter a valid number.", ButtonType.OK).showAndWait();
                }
            });
        });
        panel.getChildren().add(checkoutBtn);
        return panel;
    }

    private static HBox makeAmountRow(String label, double amount, boolean bold) {
        HBox row = new HBox(); row.setAlignment(Pos.CENTER_LEFT);
        Label l = new Label(label);
        l.setStyle("-fx-font-size: " + (bold ? "13" : "11") + "px;" + (bold ? "-fx-font-weight:bold;" : "") + "-fx-text-fill:" + (bold ? Styles.COLOR_ACCENT : "#666666") + ";");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Label r = new Label("₱" + String.format("%.2f", amount));
        r.setStyle("-fx-font-size: " + (bold ? "14" : "11") + "px;" + (bold ? "-fx-font-weight:bold;" : "") + "-fx-text-fill:" + (bold ? Styles.COLOR_ACCENT : "#444444") + ";");
        row.getChildren().addAll(l, sp, r);
        return row;
    }

    private static HBox buildEntryRow(OrderEntry entry, Consumer<String> onRemove) {
        HBox row = new HBox(10); row.setAlignment(Pos.CENTER_LEFT);
        StackPane thumb = new StackPane();
        thumb.setMinSize(100, 100); thumb.setMaxSize(100, 100);
        thumb.setStyle(Styles.IMAGE_PLACEHOLDER);
        File f = new File(entry.getProduct().getImagePath());
        if (f.exists()) {
            ImageView iv = new ImageView(new Image(f.toURI().toString()));
            iv.setFitWidth(100); iv.setFitHeight(100); iv.setPreserveRatio(true);
            thumb.getChildren().add(iv);
        }
        VBox info = new VBox(1);
        Label n = new Label(entry.getProduct().getName());
        n.setStyle("-fx-font-size: 10px; -fx-font-weight: bold;"); n.setMaxWidth(110); n.setWrapText(true);
        Label q = new Label("x" + entry.getQuantity() + "  ₱" + String.format("%.2f", entry.getSubtotal()));
        q.setStyle("-fx-font-size: 10px; -fx-text-fill: #555;");
        info.getChildren().addAll(n, q);
        HBox.setHgrow(info, Priority.ALWAYS);
        Button rm = new Button("✕");
        rm.setStyle("-fx-background-color:transparent;-fx-text-fill:#CC0000;-fx-font-size:11px;-fx-cursor:hand;");
        rm.setOnAction(e -> onRemove.accept(entry.getProduct().getItemId()));
        row.getChildren().addAll(thumb, info, rm);
        return row;
    }

    // ---- Low-stock strip ----
    private static HBox buildLowStockStrip(List<String> items, Runnable onView) {
        HBox strip = new HBox(8);
        strip.setPadding(new Insets(8, 16, 8, 16));
        strip.setAlignment(Pos.CENTER_LEFT);
        if (items.isEmpty()) { strip.setVisible(false); strip.setManaged(false); return strip; }
        strip.setStyle("-fx-background-color:#FCE4EC; -fx-border-color:#E57373; -fx-border-width:1 0 0 0;");
        Label icon = new Label("⚠"); icon.setStyle("-fx-text-fill:#C62828; -fx-font-size:14px;");
        Label text = new Label("Low stock: " + String.join(", ", items));
        text.setStyle("-fx-text-fill:#B71C1C; -fx-font-size:11px;"); text.setWrapText(true);
        HBox.setHgrow(text, Priority.ALWAYS);
        Button btn = new Button("View Inventory →");
        btn.setStyle("-fx-background-color:transparent;-fx-text-fill:#880E4F;-fx-font-size:11px;" +
                "-fx-cursor:hand;-fx-font-weight:bold;-fx-border-color:transparent;");
        btn.setOnAction(e -> onView.run());
        strip.getChildren().addAll(icon, text, btn);
        return strip;
    }
}
