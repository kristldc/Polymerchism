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



// this class builds and shows the receipt window after a successful checkout
	// it opens as a separate modal Stage (not inside the main window) so the cashier can read it clearly
	// a Stage is used instead of Alert because Alert windows are too small and crop the content
public class ReceiptView {

    private static final double RECEIPT_MIN_W = 480; // minimum window width in pixels
    private static final double RECEIPT_MIN_H = 520; // minimum window height in pixels

    
    
    // opens the receipt window for the completed order
	    // showAndWait blocks the calling thread until the receipt window is closed
	    // this means the cashier has to explicitly close it before doing anything else
    public static void show(Order order) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL); // blocks the main window while receipt is open
        stage.setTitle("Receipt – Order " + order.getOrderId());
        stage.setMinWidth(RECEIPT_MIN_W);
        stage.setMinHeight(RECEIPT_MIN_H);

        // build the receipt content and wrap it in a scroll pane so long receipts are readable
        VBox content = buildReceiptContent(order);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color:white;-fx-border-color:transparent;");

        // close button at the bottom of the window
        Button closeBtn = new Button("Close");
        closeBtn.setStyle(Styles.BUTTON_PRIMARY);
        closeBtn.setOnAction(e -> stage.close());

        HBox footer = new HBox(closeBtn);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(12));
        footer.setStyle("-fx-background-color:white;-fx-border-color:#DDDDDD;"
                + "-fx-border-width:1 0 0 0;"); // thin top border to separate from receipt content

        // BorderPane = scroll pane in center, close button footer at bottom
        BorderPane root = new BorderPane();
        root.setCenter(scroll);
        root.setBottom(footer);
        root.setStyle("-fx-background-color:white;");

        Scene scene = new Scene(root, RECEIPT_MIN_W, RECEIPT_MIN_H);
        stage.setScene(scene);
        stage.showAndWait(); // blocks until cashier closes the receipt window
    }

    
    
    
    // this method builds the POS-style receipt as a VBox of labels
    	// uses monospace font so the columns align properly (like a real receipt printer)
    private static VBox buildReceiptContent(Order order) {
        VBox box = new VBox(3); // 3px gap between each line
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

     // Item list header
        // formatted to align ITEM, QTY, and AMOUNT columns using fixed-width strings
        Label hdr = new Label(String.format("%-24s %4s  %9s", "ITEM", "QTY", "AMOUNT"));
        hdr.setStyle("-fx-font-weight:bold;-fx-font-family:monospace;-fx-font-size:11px;");
        box.getChildren().add(hdr);

    // Line items
        // each order entry gets one line: truncated product name, qty, and line subtotal
        for (OrderEntry e : order.getOrderEntries()) {
            String nm   = trunc(e.getProduct().getName(), 24); // truncate long names to 24 chars
            String line = String.format("%-24s x%-3d ₱%8.2f", nm, e.getQuantity(), e.getSubtotal());
            addLine(box, line);
        }
        addDivider(box);

     // Totals section
        double sub   = order.getSubtotal();   // sum of all line subtotals before tax
        double tax   = order.getTaxAmount();  // 5% VAT applied on the subtotal
        double total = order.computeTotal();  // subtotal + tax = amount the customer pays
        addAmountRow(box, "Subtotal:",              sub,   false);
        addAmountRow(box, "VAT (5% of subtotal):",  tax,   false);
        addAmountRow(box, "TOTAL:",                 total, true); // bold + purple for the grand total
        addDivider(box);

    // Tender and change
        addAmountRow(box, "Amount Tendered:", order.getAmountTendered(), false);
        addAmountRow(box, "Change:",          order.getChangeGiven(),    false);
        addDivider(box);

     // Footer
        addCenter(box, "Thank you for your purchase!",
                "-fx-font-size:11px;-fx-text-fill:" + Styles.COLOR_PRIMARY
                + ";-fx-font-family:monospace;");

        return box;
    }

    
    
    
// Layout helpers

    // this method adds a plain monospace label as a receipt line
    private static void addLine(VBox box, String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size:11px;-fx-font-family:monospace;");
        box.getChildren().add(l);
    }

    
    
    // this method adds a centered label wrapped in an HBox (for shop header and footer text)
    private static void addCenter(VBox box, String text, String style) {
        Label l = new Label(text);
        l.setStyle(style);
        VBox.setMargin(l, new Insets(2, 0, 2, 0)); // small top/bottom margin for breathing room
        HBox wrap = new HBox(l);
        wrap.setAlignment(Pos.CENTER); // HBox centers the label horizontally
        box.getChildren().add(wrap);
    }

    
    
    // this method adds a dashed divider line between receipt sections
    private static void addDivider(VBox box) {
        Label d = new Label("- - - - - - - - - - - - - - - - - - - - - - -");
        d.setStyle("-fx-font-size:10px;-fx-text-fill:#AAAAAA;-fx-font-family:monospace;");
        box.getChildren().add(d);
    }

    
    
    // this method adds a label-value row (like "TOTAL:   ₱500.00") with optional bold+purple for grand total
    	// uses an HBox with a spacer Region in the middle to push the amount to the right
    private static void addAmountRow(VBox box, String label, double amount, boolean bold) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);

        Label l = new Label(label);
        l.setStyle("-fx-font-size:" + (bold ? "12" : "11") + "px;"
                + (bold ? "-fx-font-weight:bold;" : "")
                + "-fx-font-family:monospace;"
                + "-fx-text-fill:" + (bold ? Styles.COLOR_ACCENT : "#444444") + ";");

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS); // fills space between label and amount

        Label r = new Label("₱" + String.format("%.2f", amount));
        r.setStyle("-fx-font-size:" + (bold ? "13" : "11") + "px;"
                + (bold ? "-fx-font-weight:bold;" : "")
                + "-fx-font-family:monospace;"
                + "-fx-text-fill:" + (bold ? Styles.COLOR_ACCENT : "#444444") + ";");

        row.getChildren().addAll(l, sp, r);
        box.getChildren().add(row);
    }

   // this method cuts a string to max characters and adds "…" if it was longer
    	// used so long product names don't overflow the receipt columns
    private static String trunc(String s, int max) {
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}


// Reference on Stage: https://openjfx.io/javadoc/21/javafx.graphics/javafx/stage/Stage.html
// Reference on Modality: https://openjfx.io/javadoc/21/javafx.graphics/javafx/stage/Modality.html
// Reference on BorderPane: https://openjfx.io/javadoc/21/javafx.graphics/javafx/scene/layout/BorderPane.html
// Reference on String.format: https://docs.oracle.com/en/java/se/21/docs/api/java.base/java/lang/String.html#format(java.lang.String,java.lang.Object...)
