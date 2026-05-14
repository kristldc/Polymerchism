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

// this class builds the Convert Base Materials → Products screen (manager-only)
	// the screen is split into three sections on the same scrollable page: Tees, Totes, Pins
	// each section has a table where the manager picks a product row, enters a qty, and clicks Produce
	// the actual conversion logic lives in the controller and AppSystem, not here
public class ConvertMaterialsView {

	
    // this method builds and returns the full Convert Materials scene
	    // products is the full list — this class splits them by type internally
	    // onConvert is a BiConsumer that takes (product, quantity) and fires when Produce is clicked
    public static Scene build(
            List<Product> products,
            BiConsumer<Product, Integer> onConvert, // called with (product, quantity) on Produce
            List<SidebarView.NavItem> navItems,
            Runnable onLogout,
            Runnable onBack
    ) {
        HBox root = new HBox();
        root.setStyle(Styles.MAIN_BG);

        VBox sidebar = SidebarView.build(navItems, onLogout);

        VBox mainContent = new VBox(0);
        HBox.setHgrow(mainContent, Priority.ALWAYS);

    // Header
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

        
        
    // Info bar 
        // permanent reminder about printing costs so the manager knows cash will be deducted
        // it stays visible the whole time as a reference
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

     // Scrollable body with three product-type sections
        // each section is a separate VBox with a heading and a table
        // body VBox holds all three sections stacked vertically
        VBox body = new VBox(24); // 24px gap between sections
        body.setPadding(new Insets(16));

        // split the products list into three groups by type
        List<Product> tees  = filter(products, ProductType.SHIRT);
        List<Product> totes = filter(products, ProductType.TOTE_BAG);
        List<Product> pins  = filter(products, ProductType.PIN);

        // only add a section if there are products of that type
        if (!tees.isEmpty())  body.getChildren().add(buildSection("👕  Tees",  tees,  onConvert));
        if (!totes.isEmpty()) body.getChildren().add(buildSection("👜  Totes", totes, onConvert));
        if (!pins.isEmpty())  body.getChildren().add(buildSection("📌  Pins",  pins,  onConvert));

        // wrap the body in a ScrollPane so it's scrollable when content overflows
        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true); // body stretches to fill the scroll pane width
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

    
    
    
    // this method creates one product-type section: a bold heading label + the table below it
    private static VBox buildSection(String sectionTitle,
                                      List<Product> products,
                                      BiConsumer<Product, Integer> onConvert) {
        VBox section = new VBox(6); // 6px gap between heading and table

        Label heading = new Label(sectionTitle);
        heading.setStyle("-fx-font-size:16px;-fx-font-weight:bold;-fx-text-fill:"
                + Styles.COLOR_ACCENT + ";");

        section.getChildren().addAll(heading, buildTable(products, onConvert));
        return section;
    }

    
    
    
    // this method builds the convert-action table for one product type
	    // columns: Product name | Size | Current Stock | Base Material needed | Can Convert? | Produce action
	    // the Produce column has a qty text field + Produce button inline per row
    @SuppressWarnings("unchecked")
    private static TableView<Product> buildTable(List<Product> products,
                                                  BiConsumer<Product, Integer> onConvert) {
        TableView<Product> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color:white;-fx-border-color:#D1B3E8;");
        table.setPlaceholder(new Label("No products in this category."));

        // shrink the table height to fit content so sections don't have lots of blank space
        // fixedCellSize × (itemCount + header row) = total height
        table.setFixedCellSize(50);
        table.prefHeightProperty().bind(
                table.fixedCellSizeProperty().multiply(
                        javafx.beans.binding.Bindings.size(table.getItems()).add(1.2)));

        // product name column
        TableColumn<Product, String> nameCol = new TableColumn<>("Product");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        nameCol.setMinWidth(180);

        // size column — N_A becomes a dash for totes and pins
        TableColumn<Product, String> sizeCol = new TableColumn<>("Size");
        sizeCol.setCellValueFactory(d -> {
            String s = d.getValue().getSize().name();
            return new SimpleStringProperty(s.equals("N_A") ? "—" : s);
        });
        sizeCol.setMinWidth(60);

        // current finished product stock
        TableColumn<Product, String> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(d -> new SimpleStringProperty(
                String.valueOf(d.getValue().getStockQuantity())));
        stockCol.setMinWidth(60);

        // base materials required per unit — shows name and current available qty
        // uses a custom cell because it displays a multi-line Label, not just a string
        TableColumn<Product, String> matsCol = new TableColumn<>("Base Material (per unit)");
        matsCol.setCellFactory(col -> new TableCell<Product, String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (!empty) {
                    Product p = getTableView().getItems().get(getIndex());
                    // build a multi-line string listing each required material and its available stock
                    StringBuilder sb = new StringBuilder();
                    p.getMaterialsNeeded().forEach(r ->
                            sb.append(r.getBaseMaterial().getName())
                              .append("  (have: ")
                              .append(r.getBaseMaterial().getStockQuantity())
                              .append(")\n"));
                    Label lbl = new Label(sb.toString().trim());
                    lbl.setStyle("-fx-font-size:11px;");
                    lbl.setWrapText(true);
                    setGraphic(lbl); // setGraphic places a Node in the cell instead of text
                    setText(null);
                } else { setGraphic(null); setText(null); }
            }
        });
        matsCol.setMinWidth(240);

        // can convert? — green ✓ if all materials have enough stock, red ✗ if not
        TableColumn<Product, String> availCol = new TableColumn<>("Can Convert?");
        availCol.setCellFactory(col -> new TableCell<Product, String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (!empty) {
                    Product p = getTableView().getItems().get(getIndex());
                    // check if every required material has enough stock for at least 1 unit
                    // allMatch returns true only if the condition holds for every element
                    // ref on Stream.allMatch: https://docs.oracle.com/en/java/se/21/docs/api/java.base/java/util/stream/Stream.html#allMatch(java.util.function.Predicate)
                    boolean canConvert = p.getMaterialsNeeded().stream().allMatch(
                            r -> r.getBaseMaterial().getStockQuantity()
                                    >= r.getRequiredQuantity());
                    Label lbl = new Label(canConvert ? "✓ Yes" : "✗ No");
                    lbl.setStyle("-fx-font-weight:bold;-fx-font-size:12px;-fx-text-fill:"
                            + (canConvert ? "#27AE60" : "#C0392B") + ";");
                    setGraphic(lbl);
                    setText(null);
                } else { setGraphic(null); setText(null); }
            }
        });
        availCol.setMinWidth(90);

        // Produce column — qty field + Produce button per row
        	// when Produce is clicked, parses qty and calls onConvert with (product, qty)
        TableColumn<Product, Void> actionCol = new TableColumn<>("Produce");
        actionCol.setMinWidth(160);
        actionCol.setCellFactory(col -> new TableCell<Product, Void>() {
            // create the qty field and button once per cell (not per update)
            private final TextField qtyField = new TextField("1");
            private final Button    btn      = new Button("Produce");
            private final HBox      box      = new HBox(8, qtyField, btn);
            {
                // instance initializer block — runs once when the cell is created
                box.setAlignment(Pos.CENTER);
                qtyField.setPrefWidth(55);
                qtyField.setStyle(Styles.TEXT_FIELD);
                btn.setStyle(Styles.BUTTON_PRIMARY);
                btn.setOnAction(e -> {
                    Product p = getTableView().getItems().get(getIndex());
                    try {
                        int qty = Integer.parseInt(qtyField.getText().trim());
                        if (qty <= 0) throw new NumberFormatException(); // must be positive
                        onConvert.accept(p, qty); // fire the controller's convert handler
                    } catch (NumberFormatException ex) {
                        new Alert(Alert.AlertType.ERROR,
                                "Enter a positive integer quantity.", ButtonType.OK)
                                .showAndWait();
                    }
                });
            }
            @Override 
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box); // hide the controls on empty rows
            }
        });

        table.getColumns().addAll(nameCol, sizeCol, stockCol, matsCol, availCol, actionCol);
        table.getItems().addAll(products);
        return table;
    }

    
    
    // this method filters the full product list to only those matching a given ProductType
    private static List<Product> filter(List<Product> all, ProductType type) {
        return all.stream()
                .filter(p -> p.getProductType() == type)
                .collect(Collectors.toList());
    }
}



// Reference on BiConsumer: https://docs.oracle.com/en/java/se/21/docs/api/java.base/java/util/function/BiConsumer.html
// Reference on ScrollPane: https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/ScrollPane.html
// Reference on fixedCellSize: https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/TableView.html
// Reference on TableCell with graphic: https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/TableCell.html
// Reference on Stream.filter: https://docs.oracle.com/en/java/se/21/docs/api/java.base/java/util/stream/Stream.html#filter(java.util.function.Predicate)
