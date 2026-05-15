package view;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.inventory.BaseMaterial;
import model.inventory.Item;
import model.menu.Product;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;


// this class builds the entire Inventory screen
	// manager sees two tabs: one for finished products, one for base materials
	// cashier sees a read-only product table only (simplified view per specs)
public class InventoryView {

    // this interface defines what actions the controller can handle
	    // when the manager clicks buttons in the inventory toolbar
	    // the controller implements/provides these via lambda when calling build()
    public interface InventoryActionCallback {
        void onAddBaseMaterial();       // triggered by "+ Add Material" button
        void onEdit(Item item);         // triggered by "Edit" button on selected row
        void onDelete(Item item);       // triggered by "Delete" button on selected row
        void onRestockMaterial(BaseMaterial material); // triggered by "Restock" button
        void onConvert();               // opens the Convert Materials screen
    }

    
    
    // this method builds and returns the full inventory Scene
	    // it receives all the data and callbacks it needs from the controller
	    // the controller calls this every time the screen needs to refresh
    public static Scene build(
    		//parameters
            List<Item> products,               // filtered list of finished products
            List<Item> baseMaterials,          // filtered list of base materials
            boolean isManager,                 // true = manager view, false = cashier
            int activeTabIndex,                // which tab to restore (0=Products, 1=Materials)
            String selectedProductSearch,      // current product search text to restore
            String selectedProductCategory,    // current product filter to restore
            String selectedMaterialSearch,     // current material search text to restore
            String selectedMaterialCategory,   // current material filter to restore
            
           //called upon events 
            Consumer<String> onProductSearch,
            Consumer<String> onProductFilter,  
            Runnable onProductQtySort,     
            Consumer<String> onMaterialSearch, 
            Consumer<String> onMaterialFilter, 
            Runnable onMaterialQtySort,        
            IntConsumer onTabChanged,          
            InventoryActionCallback actionCallback, 
            
            List<SidebarView.NavItem> navItems,
            Runnable onLogout,                
            Runnable onBack                    
    ) {
    	
        HBox root = new HBox();
        root.setStyle(Styles.MAIN_BG);

        VBox sidebar     = SidebarView.build(navItems, onLogout);
        VBox mainContent = new VBox(0); // 0 = no spacing between header and content
        HBox.setHgrow(mainContent, Priority.ALWAYS); // main content expands to fill remaining width

        mainContent.getChildren().add(buildHeader(onBack));

        if (isManager) {
            // manager gets a TabPane with two tabs side by side
            TabPane tabs = new TabPane();
            tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE); // tabs can't be closed by user
            VBox.setVgrow(tabs, Priority.ALWAYS); // tabs fill the remaining vertical space
            tabs.setStyle("-fx-background-color:" + Styles.COLOR_LIGHT_BG + ";");

// Product Inventory Tab (index 0)
            TableView<Item> productTable = buildProductTable();
            productTable.getItems().setAll(products); // populate with current filtered list

            HBox productToolbar = buildManagerProductToolbar(
                    productTable, selectedProductSearch, selectedProductCategory,
                    onProductSearch, onProductFilter, onProductQtySort, actionCallback);

            // permanent info bar reminding manager that printing costs are auto-recorded
            Label printingNote = new Label(
                    "ℹ  Printing costs are automatically recorded as Cash Out on conversion: "
                    + "Tee ₱100 · Tote ₱100 · Pin ₱5");
            printingNote.setWrapText(true);
            printingNote.setStyle(
                    "-fx-font-size:11px;-fx-text-fill:#7D3C98;"
                    + "-fx-background-color:#EDE7F6;-fx-padding:6 12 6 12;"
                    + "-fx-background-radius:0;-fx-border-color:#D1B3E8;"
                    + "-fx-border-width:0 0 1 0;");

            
            // stack the toolbar, info bar, and table inside the tab
            VBox productContent = new VBox(0, productToolbar, printingNote, productTable);
            VBox.setVgrow(productTable, Priority.ALWAYS);
            Tab productTab = new Tab("📦  Product Inventory", productContent);

            
// Base Material Inventory Tab (index 1)
            TableView<Item> materialTable = buildMaterialTable();
            materialTable.getItems().setAll(baseMaterials);

            HBox materialToolbar = buildManagerMaterialToolbar(
                    materialTable, selectedMaterialSearch, selectedMaterialCategory,
                    onMaterialSearch, onMaterialFilter, onMaterialQtySort, actionCallback);

            VBox materialContent = new VBox(0, materialToolbar, materialTable);
            VBox.setVgrow(materialTable, Priority.ALWAYS);
            Tab materialTab = new Tab("🧵  Base Material Inventory", materialContent);

            tabs.getTabs().addAll(productTab, materialTab);

            // restore whichever tab was active before the scene rebuilt
            	// without this, every action would reset the view to tab 0
            if (activeTabIndex >= 0 && activeTabIndex < tabs.getTabs().size()) {
                tabs.getSelectionModel().select(activeTabIndex);
            }

            // tell the controller when the user switches tabs so it can store the index
            	// selectedIndexProperty fires whenever the active tab changes
            tabs.getSelectionModel().selectedIndexProperty().addListener(
                    (obs, oldIdx, newIdx) -> onTabChanged.accept(newIdx.intValue()));

            mainContent.getChildren().add(tabs);

        } else {
            // cashier gets a simple read-only product table with no action buttons
            HBox cashierToolbar = buildCashierToolbar(
                    selectedProductSearch, selectedProductCategory,
                    onProductSearch, onProductFilter);
            TableView<Item> productTable = buildCashierProductTable();
            productTable.getItems().setAll(products);
            VBox.setVgrow(productTable, Priority.ALWAYS);
            mainContent.getChildren().addAll(cashierToolbar, productTable);
        }

        root.getChildren().addAll(sidebar, mainContent);

        Scene scene = new Scene(root, LoginView.WINDOW_WIDTH, LoginView.WINDOW_HEIGHT);
        // bind the root box to always match the window size when resized
        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());
        return scene;
    }

    
    
    
    // this method builds the purple top bar with the back button and screen title
    private static HBox buildHeader(Runnable onBack) {
        HBox h = new HBox(12); // 12px gap between children
        h.setStyle(Styles.HEADER_BG);
        h.setPadding(new Insets(12, 20, 12, 20));
        h.setAlignment(Pos.CENTER_LEFT);

        Button back = new Button("← Back");
        back.setStyle("-fx-background-color:rgba(255,255,255,0.2);-fx-text-fill:white;"
                + "-fx-background-radius:6;-fx-padding:5 12 5 12;-fx-cursor:hand;-fx-font-size:12px;");
        back.setOnAction(e -> onBack.run()); // calls whatever the controller passed as onBack

        Label t = new Label("Inventory");
        t.setStyle(Styles.HEADER_TITLE);
        h.getChildren().addAll(back, t);
        return h;
    }
    
    
    

    // this method builds manager toolbar for the Product tab
    	// has: search, category filter, qty sort, edit, delete, convert button
    	// products are only added by converting base materials
    private static HBox buildManagerProductToolbar(
            TableView<Item> table,     // reference to the table so buttons can read the selected row
            String selectedSearch,
            String selectedCategory,
            Consumer<String> onSearch,
            Consumer<String> onFilter,
            Runnable onQtySort,
            InventoryActionCallback cb) {

        HBox bar = toolbar(); // base toolbar HBox with standard padding and style

        TextField search = searchField(selectedSearch, onSearch);
        ComboBox<String> filter = categoryCombo(selectedCategory, onFilter);

        Button sortBtn = new Button("↕ Qty");
        sortBtn.setStyle(Styles.BUTTON_SECONDARY);
        sortBtn.setOnAction(e -> onQtySort.run());

        Region sp = spacer(); // pushes action buttons to the right

        // edit and delete operate on the selected row in the product table
        Button editBtn = new Button("✏  Edit");
        editBtn.setStyle(Styles.BUTTON_SECONDARY);
        editBtn.setOnAction(e -> {
            Item sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) cb.onEdit(sel);
            else showNoSelectionAlert("product");
        });

        Button deleteBtn = new Button("🗑  Delete");
        deleteBtn.setStyle(Styles.BUTTON_DANGER);
        deleteBtn.setOnAction(e -> {
            Item sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) cb.onDelete(sel);
            else showNoSelectionAlert("product");
        });

        // convert opens a separate screen for producing products from base materials
        Button convertBtn = new Button("🔄  Convert Base Material");
        convertBtn.setStyle(Styles.BUTTON_PRIMARY);
        convertBtn.setOnAction(e -> cb.onConvert());

        bar.getChildren().addAll(search, filter, sortBtn, sp, editBtn, deleteBtn, convertBtn);
        return bar;
    }

    
    
	// this method builds the manager toolbar for the Base Material tab
	    // has: search, category filter, qty sort, add, edit, delete, restock
    private static HBox buildManagerMaterialToolbar(
            TableView<Item> table,
            String selectedSearch,
            String selectedCategory,
            Consumer<String> onSearch,
            Consumer<String> onFilter,
            Runnable onQtySort,
            InventoryActionCallback cb) {

        HBox bar = toolbar();
        TextField search = searchField(selectedSearch, onSearch);
        ComboBox<String> filter = categoryCombo(selectedCategory, onFilter);

        Button sortBtn = new Button("↕ Qty");
        sortBtn.setStyle(Styles.BUTTON_SECONDARY);
        sortBtn.setOnAction(e -> onQtySort.run());

        Region sp = spacer();

        Button addBtn = new Button("+ Add Material");
        addBtn.setStyle(Styles.BUTTON_PRIMARY);
        addBtn.setOnAction(e -> cb.onAddBaseMaterial());

        Button editBtn = new Button("✏  Edit");
        editBtn.setStyle(Styles.BUTTON_SECONDARY);
        editBtn.setOnAction(e -> {
            Item sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) cb.onEdit(sel);
            else showNoSelectionAlert("base material");
        });

        Button deleteBtn = new Button("🗑  Delete");
        deleteBtn.setStyle(Styles.BUTTON_DANGER);
        deleteBtn.setOnAction(e -> {
            Item sel = table.getSelectionModel().getSelectedItem();
            if (sel != null) cb.onDelete(sel);
            else showNoSelectionAlert("base material");
        });

        // restock is only valid for BaseMaterial rows, so we check instanceof before calling
        Button restockBtn = new Button("📥  Restock");
        restockBtn.setStyle(Styles.BUTTON_PRIMARY);
        restockBtn.setOnAction(e -> {
            Item sel = table.getSelectionModel().getSelectedItem();
            if (sel instanceof BaseMaterial) cb.onRestockMaterial((BaseMaterial) sel);
            else showNoSelectionAlert("base material");
        });

        bar.getChildren().addAll(search, filter, sortBtn, sp, addBtn, editBtn, deleteBtn, restockBtn);
        return bar;
    }

    
    
    // this method build the cashier toolbar
    	// read-only: search and filter only, no action buttons, just a "Read-only view" note
    private static HBox buildCashierToolbar(
            String selectedSearch,
            String selectedCategory,
            Consumer<String> onSearch,
            Consumer<String> onFilter) {

        HBox bar = toolbar();
        bar.getChildren().addAll(
                searchField(selectedSearch, onSearch),
                categoryCombo(selectedCategory, onFilter),
                spacer(),
                labelNote("Read-only view")); // italic label on the right
        return bar;
    }

    
    
    // this method build the Product TableView (Manager) 
	    // columns: Name | Category | Size | Stock Qty | Total Material Cost | Profit % | Selling Price
	    // low-stock rows are highlighted red and the qty cell goes bold red
    @SuppressWarnings("unchecked")
    private static TableView<Item> buildProductTable() {
        TableView<Item> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); // columns fill available width
        table.setStyle("-fx-background-color:white;-fx-border-color:#D1B3E8;");
        table.setPlaceholder(new Label("No products found."));

        // name column
        TableColumn<Item, String> nameCol  = col("Name",  d -> d.getName(), 160);

        // category column (Tee, Tote, Pin)
        TableColumn<Item, String> catCol   = col("Category", d -> d.getCategory(), 70);

        // size column - shows S/M/L for shirts, dash for totes and pins
        TableColumn<Item, String> sizeCol  = col("Size", d -> {
            if (d instanceof Product) {
                String s = ((Product) d).getSize().name();
                return s.equals("N_A") ? "—" : s; // N_A means not applicable (totes/pins)
            }
            return "—";
        }, 60);

        // qty column with red highlight if stock is low
        TableColumn<Item, String> qtyCol = col("Stock Qty",
                d -> String.valueOf(d.getStockQuantity()), 80);
        qtyCol.setCellFactory(c -> lowStockQtyCell()); // custom cell renderer

        // total material cost = sum of all required base material costs per unit
        TableColumn<Item, String> costCol = col("Total Material Cost", d -> {
            if (d instanceof Product) return "₱" + String.format("%.2f", ((Product) d).computeBaseCost());
            return "—";
        }, 140);

        // profit percentage column
        TableColumn<Item, String> profitCol = col("Profit %", d -> {
            if (d instanceof Product) return String.format("%.1f%%", ((Product) d).getProfitPercentage());
            return "—";
        }, 75);

        // selling price = base cost × (1 + profit% / 100), shown in bold purple
        TableColumn<Item, String> priceCol = col("Selling Price", d -> {
            if (d instanceof Product) return "₱" + String.format("%.2f", ((Product) d).computeSellingPrice());
            return "—";
        }, 105);
        priceCol.setCellFactory(c -> boldPurpleCell());

        table.getColumns().addAll(nameCol, catCol, sizeCol, qtyCol, costCol, profitCol, priceCol);
        applyLowStockRowFactory(table); // red row background for low-stock items
        return table;
    }

    
    
    
    // this method build the Cashier Product TableView (read-only)
	    // simpler version: Name | Category | Size | Stock Qty | Price
	    // no cost or profit columns since cashiers don't need that info
    @SuppressWarnings("unchecked")
    private static TableView<Item> buildCashierProductTable() {
        TableView<Item> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color:white;-fx-border-color:#D1B3E8;");
        table.setPlaceholder(new Label("No products found."));

        TableColumn<Item, String> qtyCol = col("Stock Qty",
                d -> String.valueOf(d.getStockQuantity()), 85);
        qtyCol.setCellFactory(c -> lowStockQtyCell());

        TableColumn<Item, String> priceCol = col("Price", d -> {
            if (d instanceof Product) return "₱" + String.format("%.2f", ((Product) d).computeSellingPrice());
            return "—";
        }, 100);
        priceCol.setCellFactory(c -> boldPurpleCell());

        table.getColumns().addAll(
                col("Name",     d -> d.getName(),          200),
                col("Category", d -> d.getCategory(),       80),
                col("Size", d -> {
                    if (d instanceof Product) {
                        String s = ((Product) d).getSize().name();
                        return s.equals("N_A") ? "—" : s;
                    }
                    return "—";
                }, 60),
                qtyCol, priceCol);
        applyLowStockRowFactory(table);
        return table;
    }

    
    
    
    // this method build the Base Material TableView
	    // columns: Name | Category | Description | Stock Qty | Unit Cost | Unit | Status
	    // status column shows "⚠ LOW STOCK" in red or "✓ OK" in green
    @SuppressWarnings("unchecked")
    private static TableView<Item> buildMaterialTable() {
        TableView<Item> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color:white;-fx-border-color:#D1B3E8;");
        table.setPlaceholder(new Label("No base materials found."));

        TableColumn<Item, String> qtyCol = col("Stock Qty",
                d -> String.valueOf(d.getStockQuantity()), 80);
        qtyCol.setCellFactory(c -> lowStockQtyCell());

        // status column with custom color based on whether stock is low
        TableColumn<Item, String> statusCol = col("Status",
                d -> d.isLowStock() ? "⚠ LOW STOCK" : "✓ OK", 90);
        statusCol.setCellFactory(c -> new TableCell<Item, String>() {
            {
                tableRowProperty().addListener((obs, oldRow, newRow) -> {
                    if (newRow != null)
                        newRow.selectedProperty().addListener((obs2, was, now) -> applyStyle());
                });
            }

            private void applyStyle() {
                String v = getItem();
                if (isEmpty() || v == null) { setStyle(""); return; }
                setStyle(v.startsWith("⚠")
                        ? "-fx-text-fill:#C0392B;-fx-font-weight:bold;"
                        : "-fx-text-fill:#27AE60;-fx-font-weight:bold;");
            }

            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                applyStyle();
            }
        });

        table.getColumns().addAll(
                col("Name",        d -> d.getName(),               190),
                col("Category",    d -> d.getCategory(),            80),
                col("Description", d -> d.getItemDescription(),    190),
                qtyCol,
                col("Unit Cost",   d -> "₱" + String.format("%.2f", d.getUnitCost()), 90),
                // unit is a BaseMaterial-specific field so we cast first
                col("Unit", d -> d instanceof BaseMaterial ? ((BaseMaterial) d).getUnit() : "—", 65),
                statusCol);
        applyLowStockRowFactory(table);
        return table;
    }

    
    
    // this method build the Custom cell: low stock qty
	    // makes the qty cell bold red if the item's stock is below the threshold
	    // called as a cellFactory so it applies to every row in the table
    private static TableCell<Item, String> lowStockQtyCell() {
        return new TableCell<Item, String>() {
            {
                // re-apply this cell's own style whenever the row is selected or deselected.
                // the CSS white-text rule for selected rows overrides the inline red-bold style,
                // and updateItem is not triggered by selection changes, so we need this listener
                // to restore the correct style after deselecting.
                tableRowProperty().addListener((obs, oldRow, newRow) -> {
                    if (newRow != null)
                        newRow.selectedProperty().addListener((obs2, was, now) -> applyStyle());
                });
            }

            private void applyStyle() {
                if (isEmpty() || getItem() == null) { setStyle(""); return; }
                int idx = getIndex();
                if (idx < 0 || getTableView() == null || idx >= getTableView().getItems().size()) return;
                Item item = getTableView().getItems().get(idx);
                setStyle(item != null && item.isLowStock()
                        ? "-fx-text-fill:#C0392B;-fx-font-weight:bold;" : "");
            }

            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                applyStyle();
            }
        };
    }

    
    
    // this method build the Custom cell: bold purple
    	// used for the selling price column so it stands out
    private static TableCell<Item, String> boldPurpleCell() {
        return new TableCell<Item, String>() {
            @Override 
            protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                setStyle("-fx-font-weight:bold;-fx-text-fill:#6C2D8E;");
            }
        };
    }

    
    
    // this method build the Row factory: low stock row highlight
    	// makes the entire row background light red if stock is below threshold
    	// when selected, the row background switches to a brighter pink so the selection is visible
    	// cell text is NOT touched here — the qty cell keeps its own red bold style via lowStockQtyCell(),
    	// and selection.css handles text color for all other cells
    private static void applyLowStockRowFactory(TableView<Item> table) {
        table.setRowFactory(tv -> new TableRow<Item>() {
            {
                // re-apply style when selection state changes, not just on data change
                selectedProperty().addListener((obs, was, now) -> applyStyle());
            }

            private void applyStyle() {
                Item item = getItem();
                if (isEmpty() || item == null) { setStyle(""); return; }
                if (item.isLowStock()) {
                    setStyle(isSelected()
                            ? "-fx-background-color:#fc7e91;"  // brighter pink when selected
                            : "-fx-background-color:#FFEBEE;"); // light pink at rest
                } else {
                    setStyle(""); // let selection.css handle normal rows
                }
            }

            @Override protected void updateItem(Item item, boolean empty) {
                super.updateItem(item, empty);
                applyStyle();
            }
        });
    }

    
    
    
    // this method build the Toolbar base HBox
    	// reused by all three toolbars — gives consistent padding, spacing, and border
    private static HBox toolbar() {
        HBox bar = new HBox(10); // 10px gap between toolbar items
        bar.setPadding(new Insets(10, 16, 8, 16));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-background-color:" + Styles.COLOR_LIGHT_BG + ";"
                + "-fx-border-color:#D1B3E8;-fx-border-width:0 0 1 0;"); // thin bottom border only
        return bar;
    }

    
    
    // this method build the Search field
	    // fires onSearch only when the user presses Enter, not on every keystroke
	    // this is intentional to avoid rebuilding the scene on every character typed
    private static TextField searchField(String currentValue, Consumer<String> onSearch) {
        TextField tf = new TextField(currentValue == null ? "" : currentValue); // restore last search text
        tf.setPromptText("Search by name… (press Enter)");
        tf.setStyle(Styles.TEXT_FIELD);
        tf.setPrefWidth(240);
        tf.setOnAction(e -> onSearch.accept(tf.getText())); // fires only on Enter
        return tf;
    }

    
    
    
    // this method build the Category ComboBox
	    // pre-selects the previously chosen value so it persists across rebuilds
	    // setting the value via setValue() does NOT fire the onAction listener
	    // so this is safe — the callback only fires when the user manually picks something
    private static ComboBox<String> categoryCombo(String currentValue, Consumer<String> onFilter) {
        ComboBox<String> cb = new ComboBox<>();
        cb.getItems().addAll("All", "Tees", "Totes", "Pins");
        cb.setValue(currentValue == null || currentValue.isEmpty() ? "All" : currentValue);
        cb.setStyle("-fx-background-radius:6;-fx-border-radius:6;"
                + "-fx-border-color:#CE93D8;-fx-font-size:12px;");
        cb.setOnAction(e -> { if (cb.getValue() != null) onFilter.accept(cb.getValue()); });
        return cb;
    }

    
    
    
    // this method builds the Spacer 
	    // a Region that grows to fill available horizontal space
	    // used to push action buttons to the right side of the toolbar
    private static Region spacer() {
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        return sp;
    }

    
    
    
    // this method builds the Italic note label used in the cashier toolbar to show "Read-only view" on the right
    private static Label labelNote(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size:11px;-fx-text-fill:#888;-fx-font-style:italic;");
        return l;
    }

    
    
    
    // this method creates a TableColumn with a given title, data extractor function, and min width
    	// the Function<Item, String> extracts the display string from each row's Item object
    private static TableColumn<Item, String> col(
            String title,
            java.util.function.Function<Item, String> extractor,
            double minWidth) {
        TableColumn<Item, String> c = new TableColumn<>(title);
        // setCellValueFactory tells JavaFX how to get the string value for each cell
        c.setCellValueFactory(data -> new SimpleStringProperty(extractor.apply(data.getValue())));
        c.setMinWidth(minWidth);
        return c;
    }

    
    
    
    // this method opens a form dialog for entering base material details
    	// if existing is null, it's an "Add" dialog; otherwise it pre-fills with existing values
    public static BaseMaterialFormResult showBaseMaterialDialog(BaseMaterial existing) {
        Dialog<BaseMaterialFormResult> dlg = new Dialog<>();
        dlg.setTitle(existing == null ? "Add Base Material" : "Edit Base Material");
        dlg.setHeaderText(existing == null ? "Enter new base material details" : "Edit base material");

        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        // GridPane for the form layout (label + field pairs)
        // Reference on GridPane: https://openjfx.io/javadoc/21/javafx.graphics/javafx/scene/layout/GridPane.html
        GridPane g = new GridPane();
        g.setHgap(10); g.setVgap(10); g.setPadding(new Insets(16));

        TextField nameF = new TextField(existing != null ? existing.getName() : "");
        nameF.setPromptText("e.g., Plain White Shirt (S)");

        // category is a ComboBox instead of a free-text field so entries are consistent
        ComboBox<String> catF = new ComboBox<>();
        catF.getItems().addAll("Shirt", "Tote", "Pin");
        catF.setValue(existing != null ? existing.getCategory() : "Shirt");
        catF.setStyle("-fx-background-radius:6;-fx-border-radius:6;-fx-border-color:#CE93D8;");

        TextField descF  = new TextField(existing != null ? existing.getItemDescription() : "");
        descF.setPromptText("Short description");
        TextField costF  = new TextField(existing != null ? String.valueOf(existing.getUnitCost()) : "");
        costF.setPromptText("e.g., 100.00");
        TextField qtyF   = new TextField(existing != null ? String.valueOf(existing.getStockQuantity()) : "");
        qtyF.setPromptText("e.g., 20");
        TextField unitF  = new TextField(existing != null ? existing.getUnit() : "piece");
        unitF.setPromptText("e.g., piece");

        // add each label-field pair to the grid — row r increments for each pair
        int r = 0;
        g.add(new Label("Name:"),         0, r); g.add(nameF, 1, r++);
        g.add(new Label("Category:"),     0, r); g.add(catF,  1, r++);
        g.add(new Label("Description:"),  0, r); g.add(descF, 1, r++);
        g.add(new Label("Unit Cost (₱):"),0, r); g.add(costF, 1, r++);
        g.add(new Label("Qty:"),          0, r); g.add(qtyF,  1, r++);
        g.add(new Label("Unit:"),         0, r); g.add(unitF, 1, r);

        dlg.getDialogPane().setContent(g);

        // setResultConverter defines what to return when the user clicks Save vs Cancel
        dlg.setResultConverter(btn -> {
        	// if Save is clicked, parse the fields and return a result object
            if (btn != save) return null;
            try {
                String n = nameF.getText().trim();
                if (n.isEmpty()) return null;
                return new BaseMaterialFormResult(n, catF.getValue(), descF.getText().trim(),
                        Double.parseDouble(costF.getText().trim()),
                        Integer.parseInt(qtyF.getText().trim()),
                        unitF.getText().trim().isEmpty() ? "piece" : unitF.getText().trim());
            } catch (NumberFormatException e) { return null; } // invalid number input
        });
         // if Cancel or invalid input, return null
        return dlg.showAndWait().orElse(null); // showAndWait blocks until the dialog is closed
    }

  
    
    
    // this method only allows editing the name and profit percentage of an existing product
    	// the selling price preview updates live as the manager types the profit %
    public static ProductEditResult showProductEditDialog(Product product) {
        Dialog<ProductEditResult> dlg = new Dialog<>();
        dlg.setTitle("Edit Product");
        dlg.setHeaderText("Editing: " + product.getName());

        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        GridPane g = new GridPane();
        g.setHgap(10); g.setVgap(10); g.setPadding(new Insets(16));

        TextField nameF   = new TextField(product.getName());
        TextField profitF = new TextField(String.valueOf(product.getProfitPercentage()));
        profitF.setPromptText("e.g., 250.0");

        // live preview label: shows the computed selling price as manager types profit %
        Label computedLabel = new Label();
        computedLabel.setStyle("-fx-font-size:11px;-fx-text-fill:#888;");
        Runnable update = () -> {
            try {
                double pct   = Double.parseDouble(profitF.getText().trim());
                double price = product.computeBaseCost() * (1 + pct / 100.0);
                computedLabel.setText("→ Selling price: ₱" + String.format("%.2f", price));
            } catch (NumberFormatException ignored) { computedLabel.setText(""); }
        };
        
        // addListener fires on every keystroke in the profit field        
        profitF.textProperty().addListener((o, ov, nv) -> update.run());
        update.run(); // run once immediately to show current value

        int r = 0;
        g.add(new Label("Name:"),     0, r); g.add(nameF,         1, r++);
        g.add(new Label("Profit %:"), 0, r); g.add(profitF,       1, r++);
        g.add(new Label(""),          0, r); g.add(computedLabel, 1, r);

        dlg.getDialogPane().setContent(g);
        dlg.setResultConverter(btn -> {
            if (btn != save) return null;
            try {
                return new ProductEditResult(nameF.getText().trim(),
                        Double.parseDouble(profitF.getText().trim()));
            } catch (NumberFormatException e) { return null; }
        });
        return dlg.showAndWait().orElse(null);
    }

    
    
   // this method shows when the manager clicks Edit/Delete/Restock without selecting a row first
    private static void showNoSelectionAlert(String type) {
        Alert a = new Alert(Alert.AlertType.WARNING,
                "Please select a " + type + " row first.", ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }

    
    
    
    // this method builds the Result class: Add/Edit Base Material dialog
	    // simple data holder returned by showBaseMaterialDialog()
	    // the controller reads these fields to create or update a BaseMaterial
    public static class BaseMaterialFormResult {
        public final String name, category, description, unit;
        public final double unitCost;
        public final int    stockQuantity;
        public BaseMaterialFormResult(String name, String category, String description,
                                       double unitCost, int stockQuantity, String unit) {
            this.name = name; this.category = category; this.description = description;
            this.unitCost = unitCost; this.stockQuantity = stockQuantity; this.unit = unit;
        }
    }
    
    

   // this method holds just the name and profit % since those are the only editable product fields here
    public static class ProductEditResult {
        public final String name;
        public final double profitPercentage;
        public ProductEditResult(String name, double profitPercentage) {
            this.name = name; this.profitPercentage = profitPercentage;
        }
    }

    
    
    // Alias for backward compatibility
    	// kept so any code that still references InventoryFormResult doesn't break
    public static class InventoryFormResult extends BaseMaterialFormResult {
        public InventoryFormResult(String name, String category, String description,
                                    double unitCost, int stockQuantity, String unit) {
            super(name, category, description, unitCost, stockQuantity, unit);
        }
    }
}




//Reference on interfaces as callbacks: https://docs.oracle.com/javase/tutorial/java/IandI/createinterface.html
//Reference on ChangeListener: https://openjfx.io/javadoc/21/javafx.base/javafx/beans/value/ChangeListener.html
//Reference on TableCell: https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/TableCell.html
//Reference on setRowFactory: https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/TableView.html#setRowFactory(javafx.util.Callback)
// Reference on ComboBox: https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/ComboBox.html
// Reference on Priority.ALWAYS: https://openjfx.io/javadoc/21/javafx.graphics/javafx/scene/layout/Priority.html
// Reference on TableColumn: https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/TableColumn.html
// Reference on Dialog: https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/Dialog.html
// Reference on textProperty: https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/TextInputControl.html#textProperty()
