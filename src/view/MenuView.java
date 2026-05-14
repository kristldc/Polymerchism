package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import model.menu.ItemSize;
import model.menu.Product;
import model.menu.ProductType;

import java.io.File;
import java.util.List;
import java.util.function.Consumer;



// this class builds the Menu Management screen (manager-only)
	// shows all products as cards in a grid, each with an image, price info, and action buttons
	// manager can filter by product type, add new products, edit, delete, and toggle availability
public class MenuView {

    // this interface defines the actions the manager can trigger from the menu screen
    	// the controller provides implementations of these as lambdas when calling build()
    public interface MenuActionCallback {
        void onAdd();
        void onEdit(Product product);
        void onDelete(Product product);
        void onToggleAvailability(Product product); // switches available ↔ unavailable
    }

    
    
    
    // this method builds and returns the full Menu Management scene
    	// products is already filtered by the controller (based on the current filter selection)
    public static Scene build(
            List<Product> products,           // filtered list of products to display as cards
            Consumer<ProductType> onFilter,   // called when the type filter ComboBox changes
            MenuActionCallback actionCallback,
            List<SidebarView.NavItem> navItems,
            Runnable onLogout,
            Runnable onBack
    ) {
        HBox root = new HBox();
        root.setStyle(Styles.MAIN_BG);
        VBox sidebar = SidebarView.build(navItems, onLogout);
        VBox mainContent = new VBox(0);
        HBox.setHgrow(mainContent, Priority.ALWAYS);

        // stack the header, toolbar, and product grid vertically
        mainContent.getChildren().addAll(
                buildHeader(onBack),
                buildToolbar(onFilter, actionCallback),
                buildScrollGrid(products, actionCallback) // ScrollPane containing the card grid
        );
        root.getChildren().addAll(sidebar, mainContent);

        Scene scene = new Scene(root, LoginView.WINDOW_WIDTH, LoginView.WINDOW_HEIGHT);
        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());
        return scene;
    }


    
    
    // this method builds the menu Header 
    private static HBox buildHeader(Runnable onBack) {
        HBox h = new HBox(12);
        h.setStyle(Styles.HEADER_BG);
        h.setPadding(new Insets(12, 20, 12, 20));
        h.setAlignment(Pos.CENTER_LEFT);
        Button back = new Button("← Back");
        back.setStyle("-fx-background-color:rgba(255,255,255,0.2);-fx-text-fill:white;"
                + "-fx-background-radius:6;-fx-padding:5 12 5 12;-fx-cursor:hand;-fx-font-size:12px;");
        back.setOnAction(e -> onBack.run());
        Label t = new Label("Menu Management");
        t.setStyle(Styles.HEADER_TITLE);
        h.getChildren().addAll(back, t);
        return h;
    }

    
    
    
    // this method builds the Toolbar
	    // left side: ComboBox to filter by product type
	    // right side: Add Product button
    private static HBox buildToolbar(Consumer<ProductType> onFilter, MenuActionCallback cb) {
        HBox bar = new HBox(10);
        bar.setPadding(new Insets(10, 16, 8, 16));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-background-color:" + Styles.COLOR_LIGHT_BG + ";");

        // filter combo — "All" shows everything, others filter by type
        ComboBox<String> filter = new ComboBox<>();
        filter.getItems().addAll("All", "Shirts", "Tote Bags", "Pins");
        filter.setValue("All");
        filter.setStyle("-fx-background-radius:6;-fx-border-radius:6;-fx-border-color:#CE93D8;");
        filter.setOnAction(e -> {
            // map the selected string to a ProductType, or null for "All"
            switch (filter.getValue()) {
                case "Shirts":    onFilter.accept(ProductType.SHIRT);    break;
                case "Tote Bags": onFilter.accept(ProductType.TOTE_BAG); break;
                case "Pins":      onFilter.accept(ProductType.PIN);      break;
                default:          onFilter.accept(null); // null means show all
            }
        });

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS); // pushes Add button to the right

        Button add = new Button("+ Add Product");
        add.setStyle(Styles.BUTTON_PRIMARY);
        add.setOnAction(e -> cb.onAdd());
        bar.getChildren().addAll(filter, sp, add);
        return bar;
    }

    
    
    
    // this method lays out all product cards in a 3-column GridPane inside a ScrollPane
    private static ScrollPane buildScrollGrid(List<Product> products, MenuActionCallback cb) {
        GridPane grid = new GridPane();
        grid.setHgap(24);  // horizontal gap between cards
        grid.setVgap(24);  // vertical gap between cards
        grid.setPadding(new Insets(24));
        grid.setAlignment(Pos.TOP_CENTER);

        int col = 0;
        int row = 0;
        int maxCols = 3; // 3 cards per row

        // loop through each product and place its card in the next grid cell
        for (Product p : products) {
            VBox card = buildCard(p, cb);
            grid.add(card, col, row);
            col++;
            // wrap to next row after maxCols cards
            if (col >= maxCols) {
                col = 0;
                row++;
            }
        }

        ScrollPane sp = new ScrollPane(grid);
        sp.setFitToWidth(true); // grid stretches to fill the scroll pane width
        sp.setPannable(true);   // user can drag to pan (not just use the scrollbar)
        sp.setStyle(
                "-fx-background-color:transparent;"
                + "-fx-background:transparent;"
                + "-fx-border-color:transparent;"
        );
        VBox.setVgrow(sp, Priority.ALWAYS); // scroll pane fills remaining vertical space
        return sp;
    }

    
    
    
    //this method shows: product image, name, selling price, stock count, profit %, availability toggle, edit/delete
    	// card is a fixed-width VBox with rounded corners (from Styles.CARD_PANEL)
    private static VBox buildCard(Product product, MenuActionCallback cb) {
        VBox card = new VBox(10); // 10px gap between card children
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(18));
        card.setPrefWidth(260);
        card.setMaxWidth(260);
        card.setMinHeight(360);
        card.setStyle(Styles.CARD_PANEL);

        
        // tries to load the image from the product's imagePath on disk
        	// falls back to a "[Image]" placeholder label if the file doesn't exist
        StackPane imgBox = new StackPane();
        imgBox.setMinSize(90, 90);
        imgBox.setMaxSize(160, 160);
        imgBox.setStyle("-fx-background-color:" + Styles.COLOR_LIGHT_BG + ";-fx-background-radius:8;");
        File f = new File(product.getImagePath());
        if (f.exists()) {
            ImageView iv = new ImageView(new Image(f.toURI().toString()));
            iv.setFitWidth(150);
            iv.setFitHeight(150);
            iv.setPreserveRatio(true); // keeps aspect ratio when resizing
            imgBox.getChildren().add(iv);
        } else {
            // placeholder when image file is missing
            Label lbl = new Label("[Image]");
            lbl.setStyle("-fx-text-fill:" + Styles.COLOR_PRIMARY + ";-fx-font-size:10px;");
            imgBox.getChildren().add(lbl);
        }
        card.getChildren().add(imgBox);

        
   // Product name 
        Label name = new Label(product.getName());
        name.setAlignment(Pos.CENTER);
        name.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-wrap-text:true;"
                + "-fx-text-alignment:center;-fx-text-fill:" + Styles.COLOR_ACCENT + ";");
        name.setMaxWidth(155);
        name.setWrapText(true); // wrap long product names

  // Selling price 
        // computed from base material cost + profit %
        Label price = new Label("₱" + String.format("%.2f", product.computeSellingPrice()));
        price.setStyle(Styles.PRICE_LABEL);

  // Stock count
        Label stock = new Label("Stock: " + product.getStockQuantity());
        stock.setStyle(Styles.LABEL_MUTED);

   // Profit percentage
        Label profit = new Label("Profit: " + (int) product.getProfitPercentage() + "%");
        profit.setStyle(Styles.LABEL_MUTED);

        // center-align all info labels and make them stretch full card width
        price.setAlignment(Pos.CENTER);
        stock.setAlignment(Pos.CENTER);
        profit.setAlignment(Pos.CENTER);
        price.setMaxWidth(Double.MAX_VALUE);
        stock.setMaxWidth(Double.MAX_VALUE);
        profit.setMaxWidth(Double.MAX_VALUE);

   // Availability toggle button
        // green for available, red/faded for unavailable
        // clicking it tells the controller to flip the availability flag
        Button availBtn = new Button(product.isAvailable() ? "● Available" : "○ Unavailable");
        availBtn.setMaxWidth(Double.MAX_VALUE);
        availBtn.setStyle(product.isAvailable()
                ? "-fx-background-color:#E8F5E9;-fx-text-fill:#27AE60;-fx-background-radius:4;"
                  + "-fx-font-size:10px;-fx-cursor:hand;-fx-padding:3 6 3 6;"
                : "-fx-background-color:#FFEBEE;-fx-text-fill:#C0392B;-fx-background-radius:4;"
                  + "-fx-font-size:10px;-fx-cursor:hand;-fx-padding:3 6 3 6;");
        availBtn.setOnAction(e -> cb.onToggleAvailability(product));

   //Edit / Delete buttons
        HBox actions = new HBox(6);
        actions.setAlignment(Pos.CENTER);
        Button edit = new Button("Edit");
        edit.setStyle(Styles.BUTTON_SECONDARY);
        edit.setOnAction(e -> cb.onEdit(product));
        Button del = new Button("Delete");
        del.setStyle(Styles.BUTTON_DANGER);
        del.setOnAction(e -> cb.onDelete(product));
        actions.getChildren().addAll(edit, del);

        card.getChildren().addAll(name, price, stock, profit, availBtn, actions);
        return card;
    }

    
    
    // this method shows a form for creating a new product or editing an existing one
   		// null existing = Add mode (blank form), non-null = Edit mode (pre-filled)
    public static MenuFormResult showProductDialog(Product existing) {
        Dialog<MenuFormResult> dlg = new Dialog<>();
        dlg.setTitle(existing == null ? "Add Product" : "Edit Product");
        dlg.setHeaderText(existing == null ? "Enter product details" : "Edit product details");

        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        GridPane g = new GridPane();
        g.setHgap(10); g.setVgap(10); g.setPadding(new Insets(16));

        TextField nameF   = new TextField(existing != null ? existing.getName() : "");
        TextField themeF  = new TextField(existing != null ? existing.getTheme() : "");
        TextField profitF = new TextField(existing != null ? String.valueOf((int) existing.getProfitPercentage()) : "20");
        TextField imgF    = new TextField(existing != null ? existing.getImagePath() : "");
        TextField stockF  = new TextField(existing != null ? String.valueOf(existing.getStockQuantity()) : "0");

        nameF.setPromptText("e.g., Abstraction Tee - SMALL");
        themeF.setPromptText("e.g., Abstraction");
        profitF.setPromptText("e.g., 50");
        imgF.setPromptText("assets/images/abstractiontee.png");

        // type ComboBox — SHIRT, TOTE_BAG, or PIN
        ComboBox<String> typeC = new ComboBox<>();
        typeC.getItems().addAll("SHIRT", "TOTE_BAG", "PIN");
        typeC.setValue(existing != null ? existing.getProductType().name() : "SHIRT");

        // size ComboBox — SMALL/MEDIUM/LARGE for shirts, N_A for totes and pins
        ComboBox<String> sizeC = new ComboBox<>();
        sizeC.getItems().addAll("SMALL", "MEDIUM", "LARGE", "N_A");
        sizeC.setValue(existing != null ? existing.getSize().name() : "N_A");

        CheckBox availCB = new CheckBox("Available for sale");
        availCB.setSelected(existing == null || existing.isAvailable()); // default to available for new products

        int r = 0;
        g.add(new Label("Name:"),       0, r); g.add(nameF,   1, r++);
        g.add(new Label("Theme:"),      0, r); g.add(themeF,  1, r++);
        g.add(new Label("Type:"),       0, r); g.add(typeC,   1, r++);
        g.add(new Label("Size:"),       0, r); g.add(sizeC,   1, r++);
        g.add(new Label("Profit %:"),   0, r); g.add(profitF, 1, r++);
        g.add(new Label("Stock Qty:"),  0, r); g.add(stockF,  1, r++);
        g.add(new Label("Image Path:"), 0, r); g.add(imgF,    1, r++);
        g.add(availCB, 1, r);

        dlg.getDialogPane().setContent(g);
        dlg.setResultConverter(btn -> {
            if (btn != save) return null;
            try {
                String n = nameF.getText().trim();
                if (n.isEmpty()) return null;
                return new MenuFormResult(
                        n,
                        themeF.getText().trim(),
                        ProductType.valueOf(typeC.getValue()),   // parse enum from string
                        ItemSize.valueOf(sizeC.getValue()),      // parse enum from string
                        Double.parseDouble(profitF.getText().trim()),
                        imgF.getText().trim(),
                        Integer.parseInt(stockF.getText().trim()),
                        availCB.isSelected());
            } catch (Exception e) { return null; } // catches both NumberFormatException and IllegalArgumentException
        });
        return dlg.showAndWait().orElse(null);
    }

    // this method is the data holder that the controller reads after the dialog closes
    public static class MenuFormResult {
        public final String name, theme, imagePath;
        public final ProductType productType;
        public final ItemSize size;
        public final double profitPercentage;
        public final int stockQuantity;
        public final boolean isAvailable;

        public MenuFormResult(String name, String theme, ProductType pt, ItemSize sz,
                double profit, String img, int stock, boolean avail) {
            this.name = name;
            this.theme = theme;
            this.productType = pt;
            this.size = sz;
            this.profitPercentage = profit;
            this.imagePath = img;
            this.stockQuantity = stock;
            this.isAvailable = avail;
        }
    }
}

//Reference on interfaces: https://docs.oracle.com/javase/tutorial/java/IandI/createinterface.html
// Reference on Scene: https://openjfx.io/javadoc/21/javafx.graphics/javafx/scene/Scene.html
// Reference on ComboBox: https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/ComboBox.html
// Reference on GridPane: https://openjfx.io/javadoc/21/javafx.graphics/javafx/scene/layout/GridPane.html
// Reference on ScrollPane: https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/ScrollPane.html
// Reference on ImageView: https://openjfx.io/javadoc/21/javafx.graphics/javafx/scene/image/ImageView.html
// Reference on Dialog: https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/Dialog.html
