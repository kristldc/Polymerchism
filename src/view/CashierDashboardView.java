package view;

// for spacing/padding
import javafx.geometry.Insets;

// for alignment constants
import javafx.geometry.Pos;

// scene container
import javafx.scene.Scene;

// all standard UI controls (Button, Label, Alert, TextInputDialog, etc.)
import javafx.scene.control.*;

// for loading and displaying product images
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

// layout containers
import javafx.scene.layout.*;

// our data model — Product holds name, price, stock, image path, etc.
import model.menu.Product;

// OrderEntry is one line in the active order (product + quantity + unit price)
import model.sales.OrderEntry;

// for checking if the image file exists on disk
import java.io.File;

// for passing a list of products and order entries from the controller
import java.util.List;


// Consumer is a functional interface used for callbacks like "when this entry is removed, tell the controller which product ID"
// Reference: https://docs.oracle.com/javase/8/docs/api/java/util/function/Consumer.html
import java.util.function.Consumer;




// this class builds the Cashier Dashboard that cashiers use to make sales
public class CashierDashboardView {

    // ProductClickCallback is called when the cashier clicks a product card
    	// The controller receives the clicked Product and handles adding it to the order
    @FunctionalInterface public interface ProductClickCallback { void onClick(Product product); }

    
    // CheckoutCallback is called when the cashier clicks "Check Out" and enters an amount
    	// The controller receives the tendered amount and processes the order
    @FunctionalInterface public interface CheckoutCallback { void onCheckout(double amountTendered); }


    // this method builds the Cashier Dashboard scene
    	// the controller calls this and passes in everything the view needs to display
    	// the view itself doesn't fetch any data, it just shows what it's given
    public static Scene build(
    //parameters
    	//display
            String cashierName,		
            List<Product> products,
            List<OrderEntry> activeOrderEntries,
            double subtotal, double taxAmount, double orderTotal,
            List<String> lowStockAlerts,
            
        //called when certain buttons are clicked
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
        // root = horizontal row — sidebar on the left, main content on the right
        HBox root = new HBox();
        root.setStyle(Styles.MAIN_BG);

        VBox sidebar = SidebarView.build(navItems, onLogout);

        VBox mainContent = new VBox(0); // 0px gap — sections handle their own spacing
        HBox.setHgrow(mainContent, Priority.ALWAYS); // main content takes all leftover space
        mainContent.setStyle(Styles.MAIN_BG);

        // header with title, greeting, and product filter buttons
        VBox header = buildHeader("Cashier Dashboard", cashierName, onAll, onShirts, onTotes, onPins);

        // content row = product grid (left) + order panel (right)
        HBox contentRow = new HBox(12); // 12px gap between grid and panel
        contentRow.setPadding(new Insets(8));
        VBox.setVgrow(contentRow, Priority.ALWAYS); // this row fills all remaining vertical space

        // product grid = scrollable, takes all available horizontal space
        ScrollPane productScroll = new ScrollPane(buildProductGrid(products, onProductClick));
        productScroll.setFitToWidth(true); // grid fills the scroll pane's width
        productScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; " +
                "-fx-border-color: transparent;"); // hide the scroll pane's default border/background
        HBox.setHgrow(productScroll, Priority.ALWAYS);
        VBox.setVgrow(productScroll, Priority.ALWAYS);

        // order panel = fixed width on the right
        VBox orderPanel = buildOrderPanel(activeOrderEntries, subtotal, taxAmount, orderTotal,
                onRemoveEntry, onCheckout);
        orderPanel.setMinWidth(270);
        orderPanel.setMaxWidth(320);

        contentRow.getChildren().addAll(productScroll, orderPanel);

        // low stock alert strip at the very bottom (hidden if no alerts)
        HBox alertStrip = buildLowStockStrip(lowStockAlerts, onViewInventory);

        mainContent.getChildren().addAll(header, contentRow, alertStrip);
        root.getChildren().addAll(sidebar, mainContent);

        Scene scene = new Scene(root, LoginView.WINDOW_WIDTH, LoginView.WINDOW_HEIGHT);
        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());
        return scene;
    }


    
    
    // this method builds the purple header bar with two rows:
	    // Row 1: screen title on the left, "Hello, [name]!" greeting on the right
	    // Row 2: filter buttons (All / Shirts / Totes / Pins)
    private static VBox buildHeader(
            String title, String name,
            Runnable onAll, Runnable onShirts, Runnable onTotes, Runnable onPins
    ) {
        VBox header = new VBox(10); // 10px gap between the two rows
        header.setStyle(Styles.HEADER_BG);
        header.setPadding(new Insets(14, 22, 14, 22));

        // top row: title + greeting
        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label t = new Label(title);
        t.setStyle(Styles.HEADER_TITLE);
        Region sp = new Region(); // empty expanding spacer — pushes the greeting to the right
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label g = new Label("Hello, " + name + "!");
        g.setStyle("-fx-font-size: 13px; -fx-text-fill: rgba(255,255,255,0.9);");
        topRow.getChildren().addAll(t, sp, g);

        // filter row: All, Shirts, Totes, Pins buttons
        HBox filters = new HBox(10); // 10px gap between buttons
        filters.setAlignment(Pos.CENTER_LEFT);

        Button all    = new Button("All");
        Button shirts = new Button("Shirts");
        Button totes  = new Button("Totes");
        Button pins   = new Button("Pins");

        // apply the same style and hover behavior to all filter buttons in a loop
        // list.of() creates an immutable list just for the loop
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
            b.setOnMouseEntered(e -> b.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.3);" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 12px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-background-radius: 8;" +
                    "-fx-padding: 6 14 6 14;" +
                    "-fx-cursor: hand;"
            ));
            b.setOnMouseExited(e -> b.setStyle(
                    "-fx-background-color: rgba(255,255,255,0.15);" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 12px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-background-radius: 8;" +
                    "-fx-padding: 6 14 6 14;" +
                    "-fx-cursor: hand;"
            ));
        }

        // wire each button to its callback
        all.setOnAction(e    -> onAll.run());
        shirts.setOnAction(e -> onShirts.run());
        totes.setOnAction(e  -> onTotes.run());
        pins.setOnAction(e   -> onPins.run());

        filters.getChildren().addAll(all, shirts, totes, pins);
        header.getChildren().addAll(topRow, filters);
        return header;
    }


    
    
    // this method builds the product grid arranged in 3 columns
    private static GridPane buildProductGrid(List<Product> products, ProductClickCallback cb) {
        GridPane grid = new GridPane();
        grid.setHgap(12); // horizontal gap between columns
        grid.setVgap(12); // vertical gap between rows
        grid.setPadding(new Insets(2));
        grid.setStyle("-fx-background-color: transparent;");

        int col = 0, row = 0, maxCols = 3; // 3 columns per row

        for (Product p : products) {
            grid.add(buildProductCard(p, cb), col, row); // place card at (col, row)
            col++;
            if (col >= maxCols) { // move to next row when we fill 3 columns
                col = 0;
                row++;
            }
        }
        return grid;
    }

    
    

    // this method builds a single product card
    	// shows: product image, name, price, stock count
    private static VBox buildProductCard(Product product, ProductClickCallback cb) {
        VBox card = new VBox(10); // 10px gap between image and text
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(10));
        card.setPrefSize(155, 200); // preferred size for each card

        boolean unavail = !product.isAvailable() || product.getStockQuantity() <= 0;

        // if the product is unavailable or out of stock, the card is grayed out and not clickable
        if (unavail) {
            // grey out unavailable/out-of-stock products — not clickable
            card.setStyle("-fx-background-color: #CCCCCC; -fx-background-radius: 12; -fx-opacity: 0.6;");
            
        } else {
            // available products: purple card with hover effect, clickable
            card.setStyle(Styles.PRODUCT_CARD);
            card.setOnMouseEntered(e -> card.setStyle(Styles.PRODUCT_CARD_HOVER));
            card.setOnMouseExited(e  -> card.setStyle(Styles.PRODUCT_CARD));
            card.setOnMouseClicked(e -> cb.onClick(product)); // tell controller which product was clicked
        }

        // image area tries to load from disk, shows placeholder if file not found
        StackPane imgBox = new StackPane(); // stackPane stacks children centered on top of each other
        imgBox.setMinSize(200, 200);
        imgBox.setMaxSize(200, 200);
        imgBox.setStyle("-fx-background-color: rgba(255,255,255,0.3); -fx-background-radius: 8;");

        File imgFile = new File(product.getImagePath());
        if (imgFile.exists()) {
            ImageView iv = new ImageView(new Image(imgFile.toURI().toString()));
            iv.setFitWidth(200); iv.setFitHeight(200);
            iv.setPreserveRatio(true); // don't stretch the image
            imgBox.getChildren().add(iv);
        } else {
            // no image file found — show a placeholder label
            Label lbl = new Label("[Image]");
            lbl.setStyle("-fx-text-fill: white; -fx-font-size: 10px;");
            imgBox.getChildren().add(lbl);
        }

        
        // product name wraps to multiple lines if too long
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

        
        // group name/price/stock into a centered text box
        VBox textBox = new VBox(4); // 4px gap
        textBox.setAlignment(Pos.CENTER);
        textBox.getChildren().addAll(name, price, stock);

        card.getChildren().addAll(imgBox, textBox);

        if (unavail) {
            // Add the red "UNAVAILABLE" badge at the bottom of the card
            Label u = new Label("UNAVAILABLE");
            u.setStyle(Styles.LOW_STOCK_BADGE);
            card.getChildren().add(u);
        }

        return card;
    }


    
    
    // this method builds the right-side active order panel
    	// shows: "Active Order" title, a scrollable list of current order entries,
    		// subtotal, VAT amount, total, and the Check Out button.
    private static VBox buildOrderPanel(
            List<OrderEntry> entries, double subtotal, double taxAmount, double total,
            Consumer<String> onRemove, CheckoutCallback onCheckout) {

        VBox panel = new VBox(8); // 8px gap between children
        panel.setStyle(Styles.CARD_PANEL);
        panel.setPadding(new Insets(14));

        Label title = new Label("Active Order");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + Styles.COLOR_ACCENT + ";");
        panel.getChildren().add(title);

        // thin horizontal divider line below the title
        Label sep = new Label();
        sep.setMaxWidth(Double.MAX_VALUE);
        sep.setStyle("-fx-border-color: #D0C0E0; -fx-border-width: 0 0 1 0; -fx-min-height: 1;");
        panel.getChildren().add(sep);

        // scrollable list of order entries
        // scrollPane wraps the entry list so it doesn't overflow the panel
        ScrollPane entryScroll = new ScrollPane();
        entryScroll.setFitToWidth(true);
        entryScroll.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        entryScroll.setMaxHeight(260); // limit height so totals are always visible

        VBox entryBox = new VBox(6); // 6px gap between entries

        if (entries.isEmpty()) {
            Label empty = new Label("No items yet.\nClick a product to add.");
            empty.setStyle("-fx-text-fill: #999999; -fx-font-size: 11px; -fx-text-alignment: center;");
            empty.setWrapText(true);
            entryBox.getChildren().add(empty);
        } else {
            for (OrderEntry e : entries) {
                entryBox.getChildren().add(buildEntryRow(e, onRemove));
            }
        }

        entryScroll.setContent(entryBox);
        panel.getChildren().add(entryScroll);

        // spacer pushes the price rows and button to the bottom of the panel
        Region sp = new Region();
        VBox.setVgrow(sp, Priority.ALWAYS);
        panel.getChildren().add(sp);

        // price breakdown rows
        panel.getChildren().add(makeAmountRow("Subtotal:", subtotal, false));
        panel.getChildren().add(makeAmountRow("VAT (5% of subtotal):", taxAmount, false));
        panel.getChildren().add(makeAmountRow("TOTAL:", total, true)); // bold = true for total row

        // check Out button — disabled if no items in the order
        Button checkoutBtn = new Button("Check Out");
        checkoutBtn.setMaxWidth(Double.MAX_VALUE);
        checkoutBtn.setStyle(Styles.BUTTON_PRIMARY);
        checkoutBtn.setDisable(entries.isEmpty()); // grey out if nothing in order

        checkoutBtn.setOnAction(e -> {
            // open a dialog for the cashier to enter the customer's tendered amount
            // TextInputDialog shows a prompt with a text field and OK/Cancel buttons
            TextInputDialog dlg = new TextInputDialog();
            dlg.setTitle("Checkout");
            dlg.setHeaderText("Total: ₱" + String.format("%.2f", total) +
                    "  (incl. ₱" + String.format("%.2f", taxAmount) + " VAT)");
            dlg.setContentText("Amount Tendered (₱):");
            // showAndWait() blocks until the dialog is dismissed
            // ifPresent() only runs if the user clicked OK (not Cancel)
            dlg.showAndWait().ifPresent(s -> {
                try {
                    onCheckout.onCheckout(Double.parseDouble(s.trim()));
                } catch (NumberFormatException ex) {
                    // user typed something that's not a number
                    new Alert(Alert.AlertType.ERROR, "Enter a valid number.", ButtonType.OK).showAndWait();
                }
            });
        });
        panel.getChildren().add(checkoutBtn);
        return panel;
    }


    
    
    // this method builds one row in the price breakdown (Subtotal / VAT / TOTAL)
    	// bold=true makes the row bigger and purple (used for the TOTAL line)
    private static HBox makeAmountRow(String label, double amount, boolean bold) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);

        Label l = new Label(label);
        l.setStyle("-fx-font-size: " + (bold ? "13" : "11") + "px;"
                + (bold ? "-fx-font-weight:bold;" : "")
                + "-fx-text-fill:" + (bold ? Styles.COLOR_ACCENT : "#666666") + ";");

        Region sp = new Region(); // spacer pushes the amount to the right
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label r = new Label("₱" + String.format("%.2f", amount));
        r.setStyle("-fx-font-size: " + (bold ? "14" : "11") + "px;"
                + (bold ? "-fx-font-weight:bold;" : "")
                + "-fx-text-fill:" + (bold ? Styles.COLOR_ACCENT : "#444444") + ";");

        row.getChildren().addAll(l, sp, r);
        return row;
    }


    
    
    // this method builds a single row in the active order list
    	// shows: product thumbnail, product name, quantity × subtotal, and a ✕ remove button
    private static HBox buildEntryRow(OrderEntry entry, Consumer<String> onRemove) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        // thumbnail image for the order entry
        StackPane thumb = new StackPane();
        thumb.setMinSize(100, 100);
        thumb.setMaxSize(100, 100);
        thumb.setStyle(Styles.IMAGE_PLACEHOLDER);

        File f = new File(entry.getProduct().getImagePath());
        if (f.exists()) {
            ImageView iv = new ImageView(new Image(f.toURI().toString()));
            iv.setFitWidth(100); iv.setFitHeight(100);
            iv.setPreserveRatio(true);
            thumb.getChildren().add(iv);
        }

        
        // product name and "x2  ₱700.00" quantity/subtotal info
        VBox info = new VBox(1);
        Label n = new Label(entry.getProduct().getName());
        n.setStyle("-fx-font-size: 10px; -fx-font-weight: bold;");
        n.setMaxWidth(110);
        n.setWrapText(true);

        Label q = new Label("x" + entry.getQuantity() + "  ₱" + String.format("%.2f", entry.getSubtotal()));
        q.setStyle("-fx-font-size: 10px; -fx-text-fill: #555;");
        info.getChildren().addAll(n, q);
        HBox.setHgrow(info, Priority.ALWAYS); // info takes leftover space, pushing ✕ to the right

        
        // remove button calls onRemove with the product ID
        // Consumer<String> onRemove: when the remove button is clicked on an entry,
        // this is called with the productId of the entry to remove.
        Button rm = new Button("✕");
        rm.setStyle("-fx-background-color:transparent;-fx-text-fill:#CC0000;-fx-font-size:11px;-fx-cursor:hand;");
        rm.setOnAction(e -> onRemove.accept(entry.getProduct().getItemId()));

        row.getChildren().addAll(thumb, info, rm);
        return row;
    }


    
    
    // this method builds the red alert strip shown at the bottom of the screen when items are low in stock
    private static HBox buildLowStockStrip(List<String> items, Runnable onView) {
        HBox strip = new HBox(8);
        strip.setPadding(new Insets(8, 16, 8, 16));
        strip.setAlignment(Pos.CENTER_LEFT);
        
        // if the list is empty, the strip is invisible and takes up no space
        if (items.isEmpty()) {
            // setVisible(false) hides the node; setManaged(false) removes it from layout
            // so it doesn't take up space when hidden
            strip.setVisible(false);
            strip.setManaged(false);
            return strip;
        }

        strip.setStyle("-fx-background-color:#FCE4EC; -fx-border-color:#E57373; -fx-border-width:1 0 0 0;");

        Label icon = new Label("⚠");
        icon.setStyle("-fx-text-fill:#C62828; -fx-font-size:14px;");

        // join all low-stock item names into a comma-separated string
        Label text = new Label("Low stock: " + String.join(", ", items));
        text.setStyle("-fx-text-fill:#B71C1C; -fx-font-size:11px;");
        text.setWrapText(true);
        HBox.setHgrow(text, Priority.ALWAYS); // text takes all leftover space

        // button to jump to the inventory screen
        Button btn = new Button("View Inventory →");
        btn.setStyle("-fx-background-color:transparent;-fx-text-fill:#880E4F;-fx-font-size:11px;" +
                "-fx-cursor:hand;-fx-font-weight:bold;-fx-border-color:transparent;");
        btn.setOnAction(e -> onView.run());

        strip.getChildren().addAll(icon, text, btn);
        return strip;
    }
}

//References:
	// https://docs.oracle.com/javase/8/docs/api/java/lang/FunctionalInterface.html
