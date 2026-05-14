package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.sales.Order;
import model.sales.OrderEntry;

/**
 * Receipt window shown after a successful checkout.
 *
 * <h3>Why a Stage and not an Alert?</h3>
 * The previous implementation used an {@link Alert} dialog, which produced a
 * very small window that cropped the receipt content.  A dedicated
 * {@link Stage} is used instead so the window can be set to a proper size
 * and the user can resize it freely.
 *
 * <h3>Content</h3>
 * Shows a formatted POS-style receipt with:
 * <ul>
 *   <li>Shop header (POLYMERCHISM logo text + tagline)</li>
 *   <li>Cashier name, Order ID, date/time</li>
 *   <li>Itemised list (product name, qty, subtotal per line)</li>
 *   <li>Subtotal, VAT (5 % of subtotal), grand total</li>
 *   <li>Amount tendered and change</li>
 *   <li>Thank-you footer</li>
 * </ul>
 *
 * The receipt is displayed in a monospace font for alignment.
 * A "Close" button at the bottom dismisses the window.
 */
public class ReceiptView {

    /** Minimum width of the receipt window in pixels. */
    private static final double RECEIPT_MIN_W = 480;
    /** Minimum height of the receipt window in pixels. */
    private static final double RECEIPT_MIN_H = 520;

    /**
     * Opens a full receipt window for the completed order.
     * The window is modal (blocks the calling window until closed).
     *
     * @param order Completed order with tendered amount and change already set
     */
    public static void show(Order order) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Receipt – Order " + order.getOrderId());
        stage.setMinWidth(RECEIPT_MIN_W);
        stage.setMinHeight(RECEIPT_MIN_H);

        VBox content = buildReceiptContent(order);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:white;-fx-border-color:transparent;");

        Button closeBtn = new Button("Close");
        closeBtn.setStyle(Styles.BUTTON_PRIMARY);
        closeBtn.setOnAction(e -> stage.close());

        HBox footer = new HBox(closeBtn);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(12));
        footer.setStyle("-fx-background-color:white;-fx-border-color:#DDDDDD;"
                + "-fx-border-width:1 0 0 0;");

        BorderPane root = new BorderPane();
        root.setCenter(scroll);
        root.setBottom(footer);
        root.setStyle("-fx-background-color:white;");

        Scene scene = new Scene(root, RECEIPT_MIN_W, RECEIPT_MIN_H);
        stage.setScene(scene);
        stage.showAndWait();
    }

    // ── Receipt content ───────────────────────────────────────────────────────

    private static VBox buildReceiptContent(Order order) {
        VBox box = new VBox(3);
        box.setPadding(new Insets(24, 32, 16, 32));
        box.setStyle("-fx-font-family:monospace;-fx-background-color:white;");
        box.setAlignment(Pos.CENTER_LEFT);

        // Shop header
        addCenter(box, "POLYMERCHISM",
                "-fx-font-size:20px;-fx-font-weight:bold;"
                + "-fx-text-fill:" + Styles.COLOR_ACCENT + ";-fx-font-family:monospace;");
        addCenter(box, "INDULGE IN OUR JAVA-LICIOUS MERCH!",
                "-fx-font-size:9px;-fx-text-fill:#888888;-fx-font-family:monospace;");
        addDivider(box);

        // Order info
        addLine(box, "Cashier:   " + order.getCashier().getDisplayName());
        addLine(box, "Order ID:  " + order.getOrderId());
        addLine(box, "Date/Time: " + order.getFormattedTimestamp());
        addDivider(box);

        // Items header
        Label hdr = new Label(String.format("%-24s %4s  %9s", "ITEM", "QTY", "AMOUNT"));
        hdr.setStyle("-fx-font-weight:bold;-fx-font-family:monospace;-fx-font-size:11px;");
        box.getChildren().add(hdr);

        // Line items
        for (OrderEntry e : order.getOrderEntries()) {
            String nm   = trunc(e.getProduct().getName(), 24);
            String line = String.format("%-24s x%-3d ₱%8.2f", nm, e.getQuantity(), e.getSubtotal());
            addLine(box, line);
        }
        addDivider(box);

        // Totals
        double sub   = order.getSubtotal();
        double tax   = order.getTaxAmount();
        double total = order.computeTotal();
        addAmountRow(box, "Subtotal:",              sub,   false);
        addAmountRow(box, "VAT (5% of subtotal):",  tax,   false);
        addAmountRow(box, "TOTAL:",                 total, true);
        addDivider(box);
        addAmountRow(box, "Amount Tendered:", order.getAmountTendered(), false);
        addAmountRow(box, "Change:",          order.getChangeGiven(),    false);
        addDivider(box);

        addCenter(box, "Thank you for your purchase!",
                "-fx-font-size:11px;-fx-text-fill:" + Styles.COLOR_PRIMARY
                + ";-fx-font-family:monospace;");

        return box;
    }

    // ── Layout helpers ────────────────────────────────────────────────────────

    private static void addLine(VBox box, String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size:11px;-fx-font-family:monospace;");
        box.getChildren().add(l);
    }

    private static void addCenter(VBox box, String text, String style) {
        Label l = new Label(text);
        l.setStyle(style);
        VBox.setMargin(l, new Insets(2, 0, 2, 0));
        HBox wrap = new HBox(l);
        wrap.setAlignment(Pos.CENTER);
        box.getChildren().add(wrap);
    }

    private static void addDivider(VBox box) {
        Label d = new Label("- - - - - - - - - - - - - - - - - - - - - - -");
        d.setStyle("-fx-font-size:10px;-fx-text-fill:#AAAAAA;-fx-font-family:monospace;");
        box.getChildren().add(d);
    }

    private static void addAmountRow(VBox box, String label, double amount, boolean bold) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        Label l = new Label(label);
        l.setStyle("-fx-font-size:" + (bold ? "12" : "11") + "px;"
                + (bold ? "-fx-font-weight:bold;" : "")
                + "-fx-font-family:monospace;"
                + "-fx-text-fill:" + (bold ? Styles.COLOR_ACCENT : "#444444") + ";");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        Label r = new Label("₱" + String.format("%.2f", amount));
        r.setStyle("-fx-font-size:" + (bold ? "13" : "11") + "px;"
                + (bold ? "-fx-font-weight:bold;" : "")
                + "-fx-font-family:monospace;"
                + "-fx-text-fill:" + (bold ? Styles.COLOR_ACCENT : "#444444") + ";");
        row.getChildren().addAll(l, sp, r);
        box.getChildren().add(row);
    }

    private static String trunc(String s, int max) {
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}
