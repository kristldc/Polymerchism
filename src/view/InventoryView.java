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

/**
 * Inventory Screen.
 *
 * <h3>Manager view</h3>
 * Two tabs inside a {@link TabPane}:
 * <ul>
 *   <li><b>Product Inventory</b> (tab 0) – finished products: Name | Category | Size |
 *       Stock Qty | Total Material Cost | Profit % | Selling Price.</li>
 *   <li><b>Base Material Inventory</b> (tab 1) – raw inputs: Name | Category |
 *       Description | Stock Qty | Unit Cost | Unit | Status.</li>
 * </ul>
 *
 * <h3>Tab-persistence</h3>
 * The {@code activeTabIndex} parameter tells the view which tab to select
 * after every scene rebuild triggered by an action.  A tab-change listener
 * notifies the controller via {@code onTabChanged} so {@code activeTabIndex}
 * is always up-to-date in the controller before the next rebuild.
 *
 * Without this mechanism every {@code show()} call would reset the TabPane
 * to index 0 (Products), making it impossible to stay on the Base Material tab.
 *
 * <h3>Toolbar</h3>
 * Each tab has an independent toolbar with:
 * <ul>
 *   <li>Search field — fires on Enter only (no live filtering).</li>
 *   <li>Category ComboBox — restored from {@code selectedCategory} to preserve state.</li>
 *   <li>Qty Sort button — cycles none → ASC → DESC → none.</li>
 *   <li>Action buttons — operate on the selected row.</li>
 * </ul>
 *
 * <h3>Cashier view</h3>
 * Read-only product table: Name | Category | Size | Stock Qty | Price.
 *
 * <h3>Low stock</h3>
 * Low-stock rows are highlighted in light red (#FFEBEE).
 * The Stock Qty cell is rendered in bold red.
 *
 * <h3>Printing cost info bar</h3>
 * A persistent label in the Product tab reminds the manager that printing costs
 * (Tee ₱100 · Tote ₱100 · Pin ₱5) are recorded automatically on conversion.
 */
public class InventoryView {

    // ── Callback interface ────────────────────────────────────────────────────

    /**
     * Actions the controller handles in response to toolbar button presses.
     */
    public interface InventoryActionCallback {
        /** Manager: add a new base material. */
        void onAddBaseMaterial();
        /** Manager: edit the given item (Product or BaseMaterial). */
        void onEdit(Item item);
        /** Manager: delete the given item. */
        void onDelete(Item item);
        /** Manager: restock the given base material. */
        void onRestockMaterial(BaseMaterial material);
        /** Manager: open the Convert Base Materials screen. */
        void onConvert();
    }

    // ── Public build entry-point ──────────────────────────────────────────────

    /**
     * Builds the full Inventory scene.
     *
     * @param products                Filtered list of {@link Product} items
     * @param baseMaterials           Filtered list of {@link BaseMaterial} items
     * @param isManager               {@code true} for the manager view
     * @param activeTabIndex          Tab to select (0 = Products, 1 = Base Materials)
     * @param selectedProductSearch   Product search string to restore
     * @param selectedProductCategory Product category filter to restore
     * @param selectedMaterialSearch  Material search string to restore
     * @param selectedMaterialCategory Material category filter to restore
     * @param onProductSearch         Called on Enter in the product search field
     * @param onProductFilter         Called on product ComboBox change
     * @param onProductQtySort        Called on product Qty Sort button
     * @param onMaterialSearch        Called on Enter in the material search field
     * @param onMaterialFilter        Called on material ComboBox change
     * @param onMaterialQtySort       Called on material Qty Sort button
     * @param onTabChanged            Called with new tab index whenever the user switches tabs
     * @param actionCallback          Handles Edit / Delete / Restock / Add / Convert
     * @param navItems                Sidebar navigation items
     * @param onLogout                Logout button runnable
     * @param onBack                  Back button runnable
     * @return Fully built {@link Scene}
     */
    public static Scene build(
            List<Item> products,
            List<Item> baseMaterials,
            boolean isManager,
            int activeTabIndex,
            String selectedProductSearch,
            String selectedProductCategory,
            String selectedMaterialSearch,
            String selectedMaterialCategory,
            Consumer<String> onProductSearch,
            Consumer<String> onProductFilter,
            Runnable onProductQtySort,
            Consumer<String> onMaterialSearch,
            Consumer<String> onMaterialFilter,
            Runnable onMaterialQtySort,
            IntConsumer onTabChanged,            // NEW: tab-change listener
            InventoryActionCallback actionCallback,
            List<SidebarView.NavItem> navItems,
            Runnable onLogout,
            Runnable onBack
    ) {
        HBox root = new HBox();
        root.setStyle(Styles.MAIN_BG);

        VBox sidebar     = SidebarView.build(navItems, onLogout);
        VBox mainContent = new VBox(0);
        HBox.setHgrow(mainContent, Priority.ALWAYS);

        mainContent.getChildren().add(buildHeader(onBack));

        if (isManager) {
            // ── Manager: TabPane ──────────────────────────────────────────────
            TabPane tabs = new TabPane();
            tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
            VBox.setVgrow(tabs, Priority.ALWAYS);
            tabs.setStyle("-fx-background-color:" + Styles.COLOR_LIGHT_BG + ";");

            // ── Product Inventory tab (index 0) ───────────────────────────────
            TableView<Item> productTable = buildProductTable();
            productTable.getItems().setAll(products);

            HBox productToolbar = buildManagerProductToolbar(
                    productTable, selectedProductSearch, selectedProductCategory,
                    onProductSearch, onProductFilter, onProductQtySort, actionCallback);

            Label printingNote = new Label(
                    "ℹ  Printing costs are automatically recorded as Cash Out on conversion: "
                    + "Tee ₱100 · Tote ₱100 · Pin ₱5");
            printingNote.setWrapText(true);
            printingNote.setStyle(
                    "-fx-font-size:11px;-fx-text-fill:#7D3C98;"
                    + "-fx-background-color:#EDE7F6;-fx-padding:6 12 6 12;"
                    + "-fx-background-radius:0;-fx-border-color:#D1B3E8;"
                    + "-fx-border-width:0 0 1 0;");

            VBox productContent = new VBox(0, productToolbar, printingNote, productTable);
            VBox.setVgrow(productTable, Priority.ALWAYS);
            Tab productTab = new Tab("📦  Product Inventory", productContent);

            // ── Base Material Inventory tab (index 1) ─────────────────────────
            TableView<Item> materialTable = buildMaterialTable();
            materialTable.getItems().setAll(baseMaterials);

            HBox materialToolbar = buildManagerMaterialToolbar(
                    materialTable, selectedMaterialSearch, selectedMaterialCategory,
                    onMaterialSearch, onMaterialFilter, onMaterialQtySort, actionCallback);

            VBox materialContent = new VBox(0, materialToolbar, materialTable);
            VBox.setVgrow(materialTable, Priority.ALWAYS);
            Tab materialTab = new Tab("🧵  Base Material Inventory", materialContent);

            tabs.getTabs().addAll(productTab, materialTab);

            // ── Restore active tab ────────────────────────────────────────────
            // Must be done AFTER adding tabs so the selection model has items.
            if (activeTabIndex >= 0 && activeTabIndex < tabs.getTabs().size()) {
                tabs.getSelectionModel().select(activeTabIndex);
            }

            // ── Wire tab-change listener ──────────────────────────────────────
            // Tells the controller which tab is now active so it can persist
            // the choice across the next scene rebuild.
            tabs.getSelectionModel().selectedIndexProperty().addListener(
                    (obs, oldIdx, newIdx) -> onTabChanged.accept(newIdx.intValue()));

            mainContent.getChildren().add(tabs);

        } else {
            // ── Cashier: read-only product table ─────────────────────────────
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
        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());
        return scene;
    }

    // ── Header ────────────────────────────────────────────────────────────────

    private static HBox buildHeader(Runnable onBack) {
        HBox h = new HBox(12);
        h.setStyle(Styles.HEADER_BG);
        h.setPadding(new Insets(12, 20, 12, 20));
        h.setAlignment(Pos.CENTER_LEFT);

        Button back = new Button("← Back");
        back.setStyle("-fx-background-color:rgba(255,255,255,0.2);-fx-text-fill:white;"
                + "-fx-background-radius:6;-fx-padding:5 12 5 12;-fx-cursor:hand;-fx-font-size:12px;");
        back.setOnAction(e -> onBack.run());

        Label t = new Label("Inventory");
        t.setStyle(Styles.HEADER_TITLE);
        h.getChildren().addAll(back, t);
        return h;
    }

    // ── Manager toolbar: Product tab ──────────────────────────────────────────

    private static HBox buildManagerProductToolbar(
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

        Button convertBtn = new Button("🔄  Convert Base Material");
        convertBtn.setStyle(Styles.BUTTON_PRIMARY);
        convertBtn.setOnAction(e -> cb.onConvert());

        bar.getChildren().addAll(search, filter, sortBtn, sp, editBtn, deleteBtn, convertBtn);
        return bar;
    }

    // ── Manager toolbar: Base Materials tab ───────────────────────────────────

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

    // ── Cashier toolbar ───────────────────────────────────────────────────────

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
                labelNote("Read-only view"));
        return bar;
    }

    // ── Product TableView (Manager) ───────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private static TableView<Item> buildProductTable() {
        TableView<Item> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color:white;-fx-border-color:#D1B3E8;");
        table.setPlaceholder(new Label("No products found."));

        TableColumn<Item, String> nameCol  = col("Name",  d -> d.getName(), 160);
        TableColumn<Item, String> catCol   = col("Category", d -> d.getCategory(), 70);
        TableColumn<Item, String> sizeCol  = col("Size", d -> {
            if (d instanceof Product) {
                String s = ((Product) d).getSize().name();
                return s.equals("N_A") ? "—" : s;
            }
            return "—";
        }, 60);

        TableColumn<Item, String> qtyCol = col("Stock Qty",
                d -> String.valueOf(d.getStockQuantity()), 80);
        qtyCol.setCellFactory(c -> lowStockQtyCell());

        TableColumn<Item, String> costCol = col("Total Material Cost", d -> {
            if (d instanceof Product) return "₱" + String.format("%.2f", ((Product) d).computeBaseCost());
            return "—";
        }, 140);

        TableColumn<Item, String> profitCol = col("Profit %", d -> {
            if (d instanceof Product) return String.format("%.1f%%", ((Product) d).getProfitPercentage());
            return "—";
        }, 75);

        TableColumn<Item, String> priceCol = col("Selling Price", d -> {
            if (d instanceof Product) return "₱" + String.format("%.2f", ((Product) d).computeSellingPrice());
            return "—";
        }, 105);
        priceCol.setCellFactory(c -> boldPurpleCell());

        table.getColumns().addAll(nameCol, catCol, sizeCol, qtyCol, costCol, profitCol, priceCol);
        applyLowStockRowFactory(table);
        return table;
    }

    // ── Cashier Product TableView ─────────────────────────────────────────────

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

    // ── Base Material TableView ───────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private static TableView<Item> buildMaterialTable() {
        TableView<Item> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color:white;-fx-border-color:#D1B3E8;");
        table.setPlaceholder(new Label("No base materials found."));

        TableColumn<Item, String> qtyCol = col("Stock Qty",
                d -> String.valueOf(d.getStockQuantity()), 80);
        qtyCol.setCellFactory(c -> lowStockQtyCell());

        TableColumn<Item, String> statusCol = col("Status",
                d -> d.isLowStock() ? "⚠ LOW STOCK" : "✓ OK", 90);
        statusCol.setCellFactory(c -> new TableCell<Item, String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                setStyle(v.startsWith("⚠")
                        ? "-fx-text-fill:#C0392B;-fx-font-weight:bold;"
                        : "-fx-text-fill:#27AE60;-fx-font-weight:bold;");
            }
        });

        table.getColumns().addAll(
                col("Name",        d -> d.getName(),               190),
                col("Category",    d -> d.getCategory(),            80),
                col("Description", d -> d.getItemDescription(),    190),
                qtyCol,
                col("Unit Cost",   d -> "₱" + String.format("%.2f", d.getUnitCost()), 90),
                col("Unit", d -> d instanceof BaseMaterial ? ((BaseMaterial) d).getUnit() : "—", 65),
                statusCol);
        applyLowStockRowFactory(table);
        return table;
    }

    // ── Cell factories ────────────────────────────────────────────────────────

    private static TableCell<Item, String> lowStockQtyCell() {
        return new TableCell<Item, String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                Item item = getTableView().getItems().get(getIndex());
                setStyle(item != null && item.isLowStock()
                        ? "-fx-text-fill:#C0392B;-fx-font-weight:bold;" : "");
            }
        };
    }

    private static TableCell<Item, String> boldPurpleCell() {
        return new TableCell<Item, String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                setStyle("-fx-font-weight:bold;-fx-text-fill:#6C2D8E;");
            }
        };
    }

    private static void applyLowStockRowFactory(TableView<Item> table) {
        table.setRowFactory(tv -> new TableRow<Item>() {
            @Override protected void updateItem(Item item, boolean empty) {
                super.updateItem(item, empty);
                setStyle(!empty && item != null && item.isLowStock()
                        ? "-fx-background-color:#FFEBEE;" : "");
            }
        });
    }

    // ── Toolbar helpers ───────────────────────────────────────────────────────

    private static HBox toolbar() {
        HBox bar = new HBox(10);
        bar.setPadding(new Insets(10, 16, 8, 16));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-background-color:" + Styles.COLOR_LIGHT_BG + ";"
                + "-fx-border-color:#D1B3E8;-fx-border-width:0 0 1 0;");
        return bar;
    }

    private static TextField searchField(String currentValue, Consumer<String> onSearch) {
        TextField tf = new TextField(currentValue == null ? "" : currentValue);
        tf.setPromptText("Search by name… (press Enter)");
        tf.setStyle(Styles.TEXT_FIELD);
        tf.setPrefWidth(240);
        tf.setOnAction(e -> onSearch.accept(tf.getText()));
        return tf;
    }

    /**
     * Builds a category ComboBox pre-selected to {@code currentValue}.
     * Setting the value programmatically does NOT fire the onAction listener,
     * so this is safe — it only fires when the user makes a choice.
     */
    private static ComboBox<String> categoryCombo(String currentValue, Consumer<String> onFilter) {
        ComboBox<String> cb = new ComboBox<>();
        cb.getItems().addAll("All", "Tees", "Totes", "Pins");
        cb.setValue(currentValue == null || currentValue.isEmpty() ? "All" : currentValue);
        cb.setStyle("-fx-background-radius:6;-fx-border-radius:6;"
                + "-fx-border-color:#CE93D8;-fx-font-size:12px;");
        cb.setOnAction(e -> { if (cb.getValue() != null) onFilter.accept(cb.getValue()); });
        return cb;
    }

    private static Region spacer() {
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        return sp;
    }

    private static Label labelNote(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size:11px;-fx-text-fill:#888;-fx-font-style:italic;");
        return l;
    }

    // ── Column helper ─────────────────────────────────────────────────────────

    private static TableColumn<Item, String> col(
            String title,
            java.util.function.Function<Item, String> extractor,
            double minWidth) {
        TableColumn<Item, String> c = new TableColumn<>(title);
        c.setCellValueFactory(data -> new SimpleStringProperty(extractor.apply(data.getValue())));
        c.setMinWidth(minWidth);
        return c;
    }

    // ── Dialogs ───────────────────────────────────────────────────────────────

    /**
     * Shows the Add / Edit Base Material dialog.
     *
     * @param existing Pre-populated values (null for add mode)
     * @return Filled result or null if cancelled
     */
    public static BaseMaterialFormResult showBaseMaterialDialog(BaseMaterial existing) {
        Dialog<BaseMaterialFormResult> dlg = new Dialog<>();
        dlg.setTitle(existing == null ? "Add Base Material" : "Edit Base Material");
        dlg.setHeaderText(existing == null ? "Enter new base material details" : "Edit base material");

        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        GridPane g = new GridPane();
        g.setHgap(10); g.setVgap(10); g.setPadding(new Insets(16));

        TextField nameF = new TextField(existing != null ? existing.getName() : "");
        nameF.setPromptText("e.g., Plain White Shirt (S)");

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

        int r = 0;
        g.add(new Label("Name:"),         0, r); g.add(nameF, 1, r++);
        g.add(new Label("Category:"),     0, r); g.add(catF,  1, r++);
        g.add(new Label("Description:"),  0, r); g.add(descF, 1, r++);
        g.add(new Label("Unit Cost (₱):"),0, r); g.add(costF, 1, r++);
        g.add(new Label("Qty:"),          0, r); g.add(qtyF,  1, r++);
        g.add(new Label("Unit:"),         0, r); g.add(unitF, 1, r);

        dlg.getDialogPane().setContent(g);
        dlg.setResultConverter(btn -> {
            if (btn != save) return null;
            try {
                String n = nameF.getText().trim();
                if (n.isEmpty()) return null;
                return new BaseMaterialFormResult(n, catF.getValue(), descF.getText().trim(),
                        Double.parseDouble(costF.getText().trim()),
                        Integer.parseInt(qtyF.getText().trim()),
                        unitF.getText().trim().isEmpty() ? "piece" : unitF.getText().trim());
            } catch (NumberFormatException e) { return null; }
        });
        return dlg.showAndWait().orElse(null);
    }

    /**
     * Shows the Edit Product dialog (name and profit % only).
     * Displays computed selling price live as the manager types.
     *
     * @param product Product to edit
     * @return Filled result or null if cancelled
     */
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

        Label computedLabel = new Label();
        computedLabel.setStyle("-fx-font-size:11px;-fx-text-fill:#888;");
        Runnable update = () -> {
            try {
                double pct   = Double.parseDouble(profitF.getText().trim());
                double price = product.computeBaseCost() * (1 + pct / 100.0);
                computedLabel.setText("→ Selling price: ₱" + String.format("%.2f", price));
            } catch (NumberFormatException ignored) { computedLabel.setText(""); }
        };
        profitF.textProperty().addListener((o, ov, nv) -> update.run());
        update.run();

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

    // ── Alert helper ──────────────────────────────────────────────────────────

    private static void showNoSelectionAlert(String type) {
        Alert a = new Alert(Alert.AlertType.WARNING,
                "Please select a " + type + " row first.", ButtonType.OK);
        a.setHeaderText(null);
        a.showAndWait();
    }

    // ── Result data classes ───────────────────────────────────────────────────

    /** Data returned by the Add / Edit Base Material dialog. */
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

    /** Data returned by the Edit Product dialog. */
    public static class ProductEditResult {
        public final String name;
        public final double profitPercentage;
        public ProductEditResult(String name, double profitPercentage) {
            this.name = name; this.profitPercentage = profitPercentage;
        }
    }

    /** Alias for backward compatibility. */
    public static class InventoryFormResult extends BaseMaterialFormResult {
        public InventoryFormResult(String name, String category, String description,
                                    double unitCost, int stockQuantity, String unit) {
            super(name, category, description, unitCost, stockQuantity, unit);
        }
    }
}
