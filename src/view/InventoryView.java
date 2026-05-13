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

/**
 * Inventory Screen.
 *
 * <h3>Manager view</h3>
 * Two tabs inside a {@link TabPane}:
 * <ul>
 *   <li><b>Product Inventory</b> – shows all finished products with columns:
 *       Name | Category | Size | Stock Qty | Total Material Cost | Profit % | Selling Price.</li>
 *   <li><b>Base Material Inventory</b> – shows all base materials with columns:
 *       Name | Category | Description | Stock Qty | Unit Cost | Unit | Status.</li>
 * </ul>
 * Each tab has its own toolbar with:
 * <ul>
 *   <li>Search field (fires on Enter only – no live filtering).</li>
 *   <li>Category ComboBox (All / Tees / Totes / Pins, 3 categories only).</li>
 *   <li>Qty Sort button (cycles: none → ASC → DESC → none).</li>
 *   <li>Action buttons (operate on the selected table row): Edit, Delete, and —
 *       for base materials — Restock; for products — "Convert Base Material".</li>
 * </ul>
 * The toolbar receives the current {@code selectedCategory} and {@code selectedSearch}
 * values from the controller so the ComboBox and search field always reflect the
 * active filter state even after a full scene rebuild.
 *
 * <h3>Cashier view</h3>
 * Read-only single table showing Products only (no base materials).
 * Columns: Name | Category | Size | Stock Qty | Selling Price.
 *
 * <h3>Low stock</h3>
 * Rows with {@code item.isLowStock() == true} are highlighted in light red (#FFEBEE).
 * The Stock Qty cell is also rendered in bold red.
 *
 * <h3>Printing cost info bar</h3>
 * A persistent info label inside the Product tab reminds the manager that
 * printing costs (Tee ₱100 · Tote ₱100 · Pin ₱5) are deducted automatically
 * when converting base materials to products.
 *
 * <h3>Images</h3>
 * Place the following PNG files in {@code src/assets/images/}:
 * {@code abstractiontee.png}, {@code abstractionpin.png}, {@code abstractiontote.png},
 * {@code encaptee.png}, {@code encappin.png}, {@code encaptote.png},
 * {@code inheritancetee2.png}, {@code inheritancepin.png}, {@code inheritancetote.png},
 * {@code polymerchism_logo.png}, {@code logo_dashboard.png}, {@code logo_login.png}.
 */
public class InventoryView {

    // ── Callback interface ────────────────────────────────────────────────────

    /**
     * Callback interface implemented by {@link controller.InventoryController}
     * to handle user actions from the toolbar buttons.
     */
    public interface InventoryActionCallback {
        /** Manager: add a new base material. */
        void onAddBaseMaterial();
        /** Manager: edit the given item (product or base material). */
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
     * @param products        Filtered list of {@link Product} items
     * @param baseMaterials   Filtered list of {@link BaseMaterial} items
     * @param isManager       {@code true} for the manager view (TabPane + write access)
     * @param selectedSearch  Current search string (used to restore the search field text)
     * @param selectedCategory Current category filter (used to restore the ComboBox selection)
     * @param onSearch        Consumer called when the user presses Enter in the search field
     * @param onFilter        Consumer called when the ComboBox selection changes
     * @param onQtySort       Runnable called when the Qty Sort button is clicked
     * @param actionCallback  Handles Edit / Delete / Restock / Add / Convert actions
     * @param navItems        Sidebar navigation items
     * @param onLogout        Runnable for the logout button
     * @param onBack          Runnable for the Back button
     * @return A fully built {@link Scene} ready to be set on the primary stage
     */
    public static Scene build(
            List<Item> products,
            List<Item> baseMaterials,
            boolean isManager,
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
            InventoryActionCallback actionCallback,
            List<SidebarView.NavItem> navItems,
            Runnable onLogout,
            Runnable onBack
    ) {
        HBox root = new HBox();
        root.setStyle(Styles.MAIN_BG);

        VBox sidebar      = SidebarView.build(navItems, onLogout);
        VBox mainContent  = new VBox(0);
        HBox.setHgrow(mainContent, Priority.ALWAYS);

        mainContent.getChildren().add(buildHeader(onBack));

        if (isManager) {
            // ── Manager: TabPane ──────────────────────────────────────────────
            TabPane tabs = new TabPane();
            tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
            VBox.setVgrow(tabs, Priority.ALWAYS);
            tabs.setStyle("-fx-background-color:" + Styles.COLOR_LIGHT_BG + ";");

            // ── Product Inventory tab ─────────────────────────────────────────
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

            // ── Base Material Inventory tab ───────────────────────────────────
            TableView<Item> materialTable = buildMaterialTable();
            materialTable.getItems().setAll(baseMaterials);

            HBox materialToolbar = buildManagerMaterialToolbar(
                    materialTable, selectedMaterialSearch, selectedMaterialCategory,
                    onMaterialSearch, onMaterialFilter, onMaterialQtySort, actionCallback);

            VBox materialContent = new VBox(0, materialToolbar, materialTable);
            VBox.setVgrow(materialTable, Priority.ALWAYS);

            Tab materialTab = new Tab("🧵  Base Material Inventory", materialContent);

            tabs.getTabs().addAll(productTab, materialTab);
            mainContent.getChildren().add(tabs);

        } else {
            // ── Cashier: read-only product table ─────────────────────────────
            HBox cashierToolbar = buildCashierToolbar(
                    selectedProductSearch, selectedProductCategory, onProductSearch, onProductFilter);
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

    /**
     * Builds the toolbar for the Product Inventory tab.
     *
     * The ComboBox is initialised to {@code selectedCategory} so it always
     * reflects the controller's state after a full scene rebuild.  Without this
     * the combo would reset to "All" on every {@code show()} call.
     */
    private static HBox buildManagerProductToolbar(
            TableView<Item> table,
            String selectedSearch,
            String selectedCategory,
            Consumer<String> onSearch,
            Consumer<String> onFilter,
            Runnable onQtySort,
            InventoryActionCallback cb) {

        HBox bar = new HBox(10);
        bar.setPadding(new Insets(10, 16, 8, 16));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-background-color:" + Styles.COLOR_LIGHT_BG + ";"
                + "-fx-border-color:#D1B3E8;-fx-border-width:0 0 1 0;");

        // Search – fires on Enter only
        TextField search = new TextField(selectedSearch);
        search.setPromptText("Search by name… (press Enter)");
        search.setStyle(Styles.TEXT_FIELD);
        search.setPrefWidth(240);
        search.setOnAction(e -> onSearch.accept(search.getText()));

        // Category filter – initialised to current selection to preserve state
        ComboBox<String> filter = new ComboBox<>();
        filter.getItems().addAll("All", "Tees", "Totes", "Pins");
        filter.setValue(selectedCategory == null || selectedCategory.isEmpty()
                ? "All" : selectedCategory);
        filter.setStyle("-fx-background-radius:6;-fx-border-radius:6;"
                + "-fx-border-color:#CE93D8;-fx-font-size:12px;");
        filter.setOnAction(e -> {
            if (filter.getValue() != null) onFilter.accept(filter.getValue());
        });

        // Qty Sort button
        Button sortBtn = new Button("↕ Qty");
        sortBtn.setStyle(Styles.BUTTON_SECONDARY);
        sortBtn.setOnAction(e -> onQtySort.run());

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        // Toolbar action buttons – operate on the selected row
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

    /**
     * Builds the toolbar for the Base Material Inventory tab.
     * Same state-preservation pattern as the product toolbar.
     */
    private static HBox buildManagerMaterialToolbar(
            TableView<Item> table,
            String selectedSearch,
            String selectedCategory,
            Consumer<String> onSearch,
            Consumer<String> onFilter,
            Runnable onQtySort,
            InventoryActionCallback cb) {

        HBox bar = new HBox(10);
        bar.setPadding(new Insets(10, 16, 8, 16));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-background-color:" + Styles.COLOR_LIGHT_BG + ";"
                + "-fx-border-color:#D1B3E8;-fx-border-width:0 0 1 0;");

        TextField search = new TextField(selectedSearch);
        search.setPromptText("Search by name… (press Enter)");
        search.setStyle(Styles.TEXT_FIELD);
        search.setPrefWidth(240);
        search.setOnAction(e -> onSearch.accept(search.getText()));

        ComboBox<String> filter = new ComboBox<>();
        filter.getItems().addAll("All", "Tees", "Totes", "Pins");
        filter.setValue(selectedCategory == null || selectedCategory.isEmpty()
                ? "All" : selectedCategory);
        filter.setStyle("-fx-background-radius:6;-fx-border-radius:6;"
                + "-fx-border-color:#CE93D8;-fx-font-size:12px;");
        filter.setOnAction(e -> {
            if (filter.getValue() != null) onFilter.accept(filter.getValue());
        });

        Button sortBtn = new Button("↕ Qty");
        sortBtn.setStyle(Styles.BUTTON_SECONDARY);
        sortBtn.setOnAction(e -> onQtySort.run());

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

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

        HBox bar = new HBox(10);
        bar.setPadding(new Insets(10, 16, 8, 16));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-background-color:" + Styles.COLOR_LIGHT_BG + ";"
                + "-fx-border-color:#D1B3E8;-fx-border-width:0 0 1 0;");

        TextField search = new TextField(selectedSearch);
        search.setPromptText("Search by name… (press Enter)");
        search.setStyle(Styles.TEXT_FIELD);
        search.setPrefWidth(240);
        search.setOnAction(e -> onSearch.accept(search.getText()));

        ComboBox<String> filter = new ComboBox<>();
        filter.getItems().addAll("All", "Tees", "Totes", "Pins");
        filter.setValue(selectedCategory == null || selectedCategory.isEmpty()
                ? "All" : selectedCategory);
        filter.setStyle("-fx-background-radius:6;-fx-border-radius:6;"
                + "-fx-border-color:#CE93D8;-fx-font-size:12px;");
        filter.setOnAction(e -> {
            if (filter.getValue() != null) onFilter.accept(filter.getValue());
        });

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label note = new Label("Read-only view");
        note.setStyle("-fx-font-size:11px;-fx-text-fill:#888;-fx-font-style:italic;");

        bar.getChildren().addAll(search, filter, sp, note);
        return bar;
    }

    // ── Product TableView (Manager) ───────────────────────────────────────────

    /**
     * Builds the manager-view product table.
     *
     * Columns: Name | Category | Size | Stock Qty | Total Material Cost | Profit % | Selling Price
     */
    @SuppressWarnings("unchecked")
    private static TableView<Item> buildProductTable() {
        TableView<Item> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color:white;-fx-border-color:#D1B3E8;");
        table.setPlaceholder(new Label("No products found."));

        // Name
        TableColumn<Item, String> nameCol = col("Name",
                d -> d.getName(), 160);

        // Category (Tee / Tote / Pin)
        TableColumn<Item, String> catCol = col("Category",
                d -> d.getCategory(), 70);

        // Size (S/M/L or "—" for N_A)
        TableColumn<Item, String> sizeCol = col("Size", d -> {
            if (d instanceof Product) {
                String s = ((Product) d).getSize().name();
                return s.equals("N_A") ? "—" : s;
            }
            return "—";
        }, 60);

        // Stock Qty — red+bold when low
        TableColumn<Item, String> qtyCol = col("Stock Qty",
                d -> String.valueOf(d.getStockQuantity()), 80);
        qtyCol.setCellFactory(c -> new TableCell<Item, String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                Item item = getTableView().getItems().get(getIndex());
                setStyle(item != null && item.isLowStock()
                        ? "-fx-text-fill:#C0392B;-fx-font-weight:bold;" : "");
            }
        });

        // Total Material Cost
        TableColumn<Item, String> costCol = col("Total Material Cost", d -> {
            if (d instanceof Product)
                return "₱" + String.format("%.2f", ((Product) d).computeBaseCost());
            return "—";
        }, 140);

        // Profit %
        TableColumn<Item, String> profitCol = col("Profit %", d -> {
            if (d instanceof Product)
                return String.format("%.1f%%", ((Product) d).getProfitPercentage());
            return "—";
        }, 75);

        // Selling Price — bold purple
        TableColumn<Item, String> priceCol = col("Selling Price", d -> {
            if (d instanceof Product)
                return "₱" + String.format("%.2f", ((Product) d).computeSellingPrice());
            return "—";
        }, 105);
        priceCol.setCellFactory(c -> new TableCell<Item, String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                setStyle("-fx-font-weight:bold;-fx-text-fill:#6C2D8E;");
            }
        });

        table.getColumns().addAll(nameCol, catCol, sizeCol, qtyCol, costCol, profitCol, priceCol);
        applyLowStockRowFactory(table);
        return table;
    }

    // ── Cashier Product TableView (simplified) ────────────────────────────────

    /**
     * Builds the read-only product table for the cashier.
     * Columns: Name | Category | Size | Stock Qty | Selling Price
     * (No material cost or profit % — cashier only needs the price.)
     */
    @SuppressWarnings("unchecked")
    private static TableView<Item> buildCashierProductTable() {
        TableView<Item> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color:white;-fx-border-color:#D1B3E8;");
        table.setPlaceholder(new Label("No products found."));

        TableColumn<Item, String> nameCol = col("Name",
                d -> d.getName(), 200);

        TableColumn<Item, String> catCol = col("Category",
                d -> d.getCategory(), 80);

        TableColumn<Item, String> sizeCol = col("Size", d -> {
            if (d instanceof Product) {
                String s = ((Product) d).getSize().name();
                return s.equals("N_A") ? "—" : s;
            }
            return "—";
        }, 60);

        TableColumn<Item, String> qtyCol = col("Stock Qty",
                d -> String.valueOf(d.getStockQuantity()), 85);
        qtyCol.setCellFactory(c -> new TableCell<Item, String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                Item item = getTableView().getItems().get(getIndex());
                setStyle(item != null && item.isLowStock()
                        ? "-fx-text-fill:#C0392B;-fx-font-weight:bold;" : "");
            }
        });

        TableColumn<Item, String> priceCol = col("Price", d -> {
            if (d instanceof Product)
                return "₱" + String.format("%.2f", ((Product) d).computeSellingPrice());
            return "—";
        }, 100);
        priceCol.setCellFactory(c -> new TableCell<Item, String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                setStyle("-fx-font-weight:bold;-fx-text-fill:#6C2D8E;");
            }
        });

        table.getColumns().addAll(nameCol, catCol, sizeCol, qtyCol, priceCol);
        applyLowStockRowFactory(table);
        return table;
    }

    // ── Base Material TableView ───────────────────────────────────────────────

    /**
     * Builds the base material table.
     * Columns: Name | Category | Description | Stock Qty | Unit Cost | Unit | Status
     */
    @SuppressWarnings("unchecked")
    private static TableView<Item> buildMaterialTable() {
        TableView<Item> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color:white;-fx-border-color:#D1B3E8;");
        table.setPlaceholder(new Label("No base materials found."));

        TableColumn<Item, String> nameCol = col("Name",
                d -> d.getName(), 190);

        TableColumn<Item, String> catCol = col("Category",
                d -> d.getCategory(), 80);

        TableColumn<Item, String> descCol = col("Description",
                d -> d.getItemDescription(), 190);

        TableColumn<Item, String> qtyCol = col("Stock Qty",
                d -> String.valueOf(d.getStockQuantity()), 80);
        qtyCol.setCellFactory(c -> new TableCell<Item, String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                Item item = getTableView().getItems().get(getIndex());
                setStyle(item != null && item.isLowStock()
                        ? "-fx-text-fill:#C0392B;-fx-font-weight:bold;" : "");
            }
        });

        TableColumn<Item, String> costCol = col("Unit Cost",
                d -> "₱" + String.format("%.2f", d.getUnitCost()), 90);

        TableColumn<Item, String> unitCol = col("Unit", d -> {
            if (d instanceof BaseMaterial)
                return ((BaseMaterial) d).getUnit();
            return "—";
        }, 65);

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

        table.getColumns().addAll(nameCol, catCol, descCol, qtyCol, costCol, unitCol, statusCol);
        applyLowStockRowFactory(table);
        return table;
    }

    // ── Row factory helper ────────────────────────────────────────────────────

    /** Applies a row factory that highlights low-stock rows with a light red background. */
    private static void applyLowStockRowFactory(TableView<Item> table) {
        table.setRowFactory(tv -> new TableRow<Item>() {
            @Override protected void updateItem(Item item, boolean empty) {
                super.updateItem(item, empty);
                setStyle(!empty && item != null && item.isLowStock()
                        ? "-fx-background-color:#FFEBEE;" : "");
            }
        });
    }

    // ── Column factory helper ─────────────────────────────────────────────────

    /**
     * Creates a simple string {@link TableColumn}.
     *
     * @param title    Column header text
     * @param extractor Cell value extractor
     * @param minWidth Minimum column width
     */
    private static TableColumn<Item, String> col(
            String title,
            java.util.function.Function<Item, String> extractor,
            double minWidth
    ) {
        TableColumn<Item, String> c = new TableColumn<>(title);

        c.setCellValueFactory(data ->
                new SimpleStringProperty(
                        extractor.apply(data.getValue())
                )
        );

        c.setMinWidth(minWidth);

        return c;
    }
    // ── Dialogs ───────────────────────────────────────────────────────────────

    /**
     * Shows the Add / Edit Base Material dialog.
     *
     * @param existing Existing material for pre-population, or {@code null} for add mode
     * @return Filled {@link BaseMaterialFormResult}, or {@code null} if cancelled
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

        TextField descF = new TextField(existing != null ? existing.getItemDescription() : "");
        descF.setPromptText("Short description");

        TextField costF = new TextField(existing != null
                ? String.valueOf(existing.getUnitCost()) : "");
        costF.setPromptText("e.g., 100.00");

        TextField qtyF = new TextField(existing != null
                ? String.valueOf(existing.getStockQuantity()) : "");
        qtyF.setPromptText("e.g., 20");

        TextField unitF = new TextField(existing != null ? existing.getUnit() : "piece");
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
                return new BaseMaterialFormResult(
                        n,
                        catF.getValue(),
                        descF.getText().trim(),
                        Double.parseDouble(costF.getText().trim()),
                        Integer.parseInt(qtyF.getText().trim()),
                        unitF.getText().trim().isEmpty() ? "piece" : unitF.getText().trim());
            } catch (NumberFormatException e) {
                return null;
            }
        });
        return dlg.showAndWait().orElse(null);
    }

    /**
     * Shows the Edit Product dialog.
     * Only name and profit percentage are editable; computed selling price
     * is shown live as the manager adjusts the percentage.
     *
     * @param product Product to edit
     * @return Filled {@link ProductEditResult}, or {@code null} if cancelled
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
        Runnable updateComputed = () -> {
            try {
                double pct   = Double.parseDouble(profitF.getText().trim());
                double price = product.computeBaseCost() * (1 + pct / 100.0);
                computedLabel.setText("→ Selling price: ₱" + String.format("%.2f", price));
            } catch (NumberFormatException ignored) {
                computedLabel.setText("");
            }
        };
        profitF.textProperty().addListener((o, ov, nv) -> updateComputed.run());
        updateComputed.run();

        int r = 0;
        g.add(new Label("Name:"),      0, r); g.add(nameF,        1, r++);
        g.add(new Label("Profit %:"),  0, r); g.add(profitF,      1, r++);
        g.add(new Label(""),           0, r); g.add(computedLabel, 1, r);

        dlg.getDialogPane().setContent(g);
        dlg.setResultConverter(btn -> {
            if (btn != save) return null;
            try {
                return new ProductEditResult(
                        nameF.getText().trim(),
                        Double.parseDouble(profitF.getText().trim()));
            } catch (NumberFormatException e) {
                return null;
            }
        });
        return dlg.showAndWait().orElse(null);
    }

    // ── Alert helper ─────────────────────────────────────────────────────────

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
            this.name          = name;
            this.category      = category;
            this.description   = description;
            this.unitCost      = unitCost;
            this.stockQuantity = stockQuantity;
            this.unit          = unit;
        }
    }

    /** Data returned by the Edit Product dialog. */
    public static class ProductEditResult {
        public final String name;
        public final double profitPercentage;

        public ProductEditResult(String name, double profitPercentage) {
            this.name             = name;
            this.profitPercentage = profitPercentage;
        }
    }

    /**
     * Alias kept for backward compatibility with any code that still references
     * {@code InventoryFormResult}.
     */
    public static class InventoryFormResult extends BaseMaterialFormResult {
        public InventoryFormResult(String name, String category, String description,
                                    double unitCost, int stockQuantity, String unit) {
            super(name, category, description, unitCost, stockQuantity, unit);
        }
    }
}