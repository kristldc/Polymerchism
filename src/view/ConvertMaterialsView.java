package view;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.menu.Product;
import model.menu.ProductType;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

/**
 * Convert Base Materials → Retail Products Screen (Manager-only).
 *
 * <h3>Layout</h3>
 * The screen is organised into three clearly labelled sections — one per product
 * type (Tees, Totes, Pins) — all on the same scrollable screen.  This matches
 * the requirement that conversion is "bukod bukod ang update based sa size" but
 * stays "same screen lang para clean".
 *
 * <h3>Material availability check</h3>
 * Each row shows a colour-coded availability indicator:
 * <ul>
 *   <li>Green ✓ – sufficient base materials to convert at least 1 unit</li>
 *   <li>Red ✗  – not enough base materials</li>
 * </ul>
 * This gives the manager a quick overview before clicking Produce.
 *
 * <h3>Printing cost info bar</h3>
 * A persistent banner at the top reminds the manager of the printing costs
 * that are automatically recorded as a CONVERSION cash-out:
 * Tee ₱100 · Tote ₱100 · Pin ₱5.
 *
 * <h3>No "Restock" button here</h3>
 * Products can only be added to stock through this convert screen.
 * The product inventory table in InventoryView has no restock button.
 */
public class ConvertMaterialsView {

    /**
     * Builds the Convert Materials scene.
     *
     * @param products  All menu products (will be split by ProductType internally)
     * @param onConvert BiConsumer called when the manager clicks Produce
     * @param navItems  Sidebar navigation items
     * @param onLogout  Logout action
     * @param onBack    Back button action
     * @return Fully built Scene
     */
    public static Scene build(
            List<Product> products,
            BiConsumer<Product, Integer> onConvert,
            List<SidebarView.NavItem> navItems,
            Runnable onLogout,
            Runnable onBack
    ) {
        HBox root = new HBox();
        root.setStyle(Styles.MAIN_BG);

        VBox sidebar = SidebarView.build(navItems, onLogout);

        VBox mainContent = new VBox(0);
        HBox.setHgrow(mainContent, Priority.ALWAYS);

        // ── Header ────────────────────────────────────────────────────────────
        HBox header = new HBox(12);
        header.setStyle(Styles.HEADER_BG);
        header.setPadding(new Insets(14, 22, 14, 22));
        header.setAlignment(Pos.CENTER_LEFT);
        Button backBtn = new Button("← Back");
        backBtn.setStyle("-fx-background-color:rgba(255,255,255,0.2);-fx-text-fill:white;"
                + "-fx-background-radius:6;-fx-padding:5 12 5 12;-fx-cursor:hand;-fx-font-size:12px;");
        backBtn.setOnAction(e -> onBack.run());
        Label titleLbl = new Label("Convert Base Materials → Products");
        titleLbl.setStyle(Styles.HEADER_TITLE);
        header.getChildren().addAll(backBtn, titleLbl);

        // ── Printing cost info bar ─────────────────────────────────────────────
        HBox infoBar = new HBox();
        infoBar.setPadding(new Insets(10, 16, 10, 16));
        infoBar.setStyle("-fx-background-color:#EDE7F6;"
                + "-fx-border-color:#CE93D8;-fx-border-width:0 0 1 0;");
        Label info = new Label(
                "ℹ  Printing costs are automatically deducted as Cash Out on each conversion:  "
                + "Tee ₱100 · Tote ₱100 · Pin ₱5.  "
                + "Base material cost is also deducted from the cash balance.");
        info.setStyle("-fx-font-size:12px;-fx-text-fill:#4A235A;");
        info.setWrapText(true);
        HBox.setHgrow(info, Priority.ALWAYS);
        infoBar.getChildren().add(info);

        // ── Scrollable body with three product-type sections ──────────────────
        VBox body = new VBox(24);
        body.setPadding(new Insets(16));

        List<Product> tees  = filter(products, ProductType.SHIRT);
        List<Product> totes = filter(products, ProductType.TOTE_BAG);
        List<Product> pins  = filter(products, ProductType.PIN);

        if (!tees.isEmpty())  body.getChildren().add(buildSection("👕  Tees",  tees,  onConvert));
        if (!totes.isEmpty()) body.getChildren().add(buildSection("👜  Totes", totes, onConvert));
        if (!pins.isEmpty())  body.getChildren().add(buildSection("📌  Pins",  pins,  onConvert));

        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:transparent;-fx-background:transparent;"
                + "-fx-border-color:transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        mainContent.getChildren().addAll(header, infoBar, scroll);
        root.getChildren().addAll(sidebar, mainContent);

        Scene scene = new Scene(root, LoginView.WINDOW_WIDTH, LoginView.WINDOW_HEIGHT);
        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());
        return scene;
    }

    // ── Section builder ───────────────────────────────────────────────────────

    /**
     * Builds a labelled section (header label + table) for one product type.
     *
     * @param sectionTitle Display title (e.g. "👕  Tees")
     * @param products     Products of this type
     * @param onConvert    BiConsumer called when Produce is clicked
     * @return VBox containing the section title and table
     */
    private static VBox buildSection(String sectionTitle,
                                      List<Product> products,
                                      BiConsumer<Product, Integer> onConvert) {
        VBox section = new VBox(6);

        Label heading = new Label(sectionTitle);
        heading.setStyle("-fx-font-size:16px;-fx-font-weight:bold;-fx-text-fill:"
                + Styles.COLOR_ACCENT + ";");

        section.getChildren().addAll(heading, buildTable(products, onConvert));
        return section;
    }

    // ── Table builder ─────────────────────────────────────────────────────────

    /**
     * Builds the convert-action table for a list of products.
     *
     * Columns:
     * <ul>
     *   <li>Product – name</li>
     *   <li>Size    – S/M/L or "—"</li>
     *   <li>Stock   – current finished product stock</li>
     *   <li>Base Material Required (per unit) – name + available quantity</li>
     *   <li>Can Convert? – green ✓ or red ✗</li>
     *   <li>Produce – qty field + Produce button</li>
     * </ul>
     *
     * @param products  Products to populate the table with
     * @param onConvert BiConsumer called with (product, quantity) on confirm
     */
    @SuppressWarnings("unchecked")
    private static TableView<Product> buildTable(List<Product> products,
                                                  BiConsumer<Product, Integer> onConvert) {
        TableView<Product> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color:white;-fx-border-color:#D1B3E8;");
        table.setPlaceholder(new Label("No products in this category."));
        // Shrink table to fit content (max 6 rows before scrolling)
        table.setFixedCellSize(50);
        table.prefHeightProperty().bind(
                table.fixedCellSizeProperty().multiply(
                        javafx.beans.binding.Bindings.size(table.getItems()).add(1.2)));

        // Product name
        TableColumn<Product, String> nameCol = new TableColumn<>("Product");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        nameCol.setMinWidth(180);

        // Size
        TableColumn<Product, String> sizeCol = new TableColumn<>("Size");
        sizeCol.setCellValueFactory(d -> {
            String s = d.getValue().getSize().name();
            return new SimpleStringProperty(s.equals("N_A") ? "—" : s);
        });
        sizeCol.setMinWidth(60);

        // Current stock
        TableColumn<Product, String> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(d -> new SimpleStringProperty(
                String.valueOf(d.getValue().getStockQuantity())));
        stockCol.setMinWidth(60);

        // Base material required (per unit) with current availability
        TableColumn<Product, String> matsCol = new TableColumn<>("Base Material (per unit)");
        matsCol.setCellFactory(col -> new TableCell<Product, String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (!empty) {
                    Product p = getTableView().getItems().get(getIndex());
                    StringBuilder sb = new StringBuilder();
                    p.getMaterialsNeeded().forEach(r ->
                            sb.append(r.getBaseMaterial().getName())
                              .append("  (have: ")
                              .append(r.getBaseMaterial().getStockQuantity())
                              .append(")\n"));
                    Label lbl = new Label(sb.toString().trim());
                    lbl.setStyle("-fx-font-size:11px;");
                    lbl.setWrapText(true);
                    setGraphic(lbl); setText(null);
                } else { setGraphic(null); setText(null); }
            }
        });
        matsCol.setMinWidth(240);

        // Can Convert?
        TableColumn<Product, String> availCol = new TableColumn<>("Can Convert?");
        availCol.setCellFactory(col -> new TableCell<Product, String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (!empty) {
                    Product p = getTableView().getItems().get(getIndex());
                    boolean canConvert = p.getMaterialsNeeded().stream().allMatch(
                            r -> r.getBaseMaterial().getStockQuantity()
                                    >= r.getRequiredQuantity());
                    Label lbl = new Label(canConvert ? "✓ Yes" : "✗ No");
                    lbl.setStyle("-fx-font-weight:bold;-fx-font-size:12px;-fx-text-fill:"
                            + (canConvert ? "#27AE60" : "#C0392B") + ";");
                    setGraphic(lbl); setText(null);
                } else { setGraphic(null); setText(null); }
            }
        });
        availCol.setMinWidth(90);

        // Produce action
        TableColumn<Product, Void> actionCol = new TableColumn<>("Produce");
        actionCol.setMinWidth(160);
        actionCol.setCellFactory(col -> new TableCell<Product, Void>() {
            private final TextField qtyField = new TextField("1");
            private final Button    btn      = new Button("Produce");
            private final HBox      box      = new HBox(8, qtyField, btn);
            {
                box.setAlignment(Pos.CENTER);
                qtyField.setPrefWidth(55);
                qtyField.setStyle(Styles.TEXT_FIELD);
                btn.setStyle(Styles.BUTTON_PRIMARY);
                btn.setOnAction(e -> {
                    Product p = getTableView().getItems().get(getIndex());
                    try {
                        int qty = Integer.parseInt(qtyField.getText().trim());
                        if (qty <= 0) throw new NumberFormatException();
                        onConvert.accept(p, qty);
                    } catch (NumberFormatException ex) {
                        new Alert(Alert.AlertType.ERROR,
                                "Enter a positive integer quantity.", ButtonType.OK)
                                .showAndWait();
                    }
                });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });

        table.getColumns().addAll(nameCol, sizeCol, stockCol, matsCol, availCol, actionCol);
        table.getItems().addAll(products);
        return table;
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private static List<Product> filter(List<Product> all, ProductType type) {
        return all.stream()
                .filter(p -> p.getProductType() == type)
                .collect(Collectors.toList());
    }
}
