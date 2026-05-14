package view;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.sales.Transaction;
import model.sales.TransactionType;

import java.util.List;

/**
 * Balance / Cash Flow Screen.
 *
 * <h3>Transaction log table</h3>
 * Displays recorded transactions in chronological order with columns:
 * ID | Date/Time | Type | Amount In | Amount Out | Balance After | Description.
 *
 * Type cell colours:
 * <ul>
 *   <li>SALE       – green</li>
 *   <li>MANUAL_IN  – blue</li>
 *   <li>MANUAL_OUT – red</li>
 *   <li>RESTOCK    – orange (automatic cash-out for base material restocking)</li>
 *   <li>CONVERSION – purple (automatic cash-out for base material → product conversion)</li>
 * </ul>
 *
 * <h3>Manual entry dialog</h3>
 * The description field is a {@link ComboBox} with preset labels so the manager
 * can pick a category quickly.  A free-text field allows entering a custom note.
 * If neither is provided, a default label is used.
 *
 * <h3>Manager vs Cashier</h3>
 * The manager sees ALL transaction types and can add manual cash entries.
 * The cashier sees SALE transactions only (their own sales activity) — the same
 * principle as the cashier inventory showing only finished products, not base
 * materials.  The screen title also changes: "Balance / Cash Flow" for manager,
 * "Sales History" for cashier.  The {@link controller.CashFlowController} performs
 * the filtering before passing the transaction list to this view.
 */
public class CashFlowView {

    /** Callback fired when the manager records a manual cash entry. */
    @FunctionalInterface
    public interface ManualEntryCallback {
        void accept(Double amount, String description, Boolean isCashIn);
    }

    /**
     * Builds the Cash Flow scene.
     *
     * @param transactions      Full list of transactions to display
     * @param currentBalance    Current running cash balance
     * @param isManager         {@code true} to show the manual-entry buttons
     * @param onAddManualEntry  Callback for the manual Cash In / Cash Out buttons
     * @param navItems          Sidebar navigation items
     * @param onLogout          Logout action
     * @param onBack            Back button action
     * @return Fully built Scene
     */
    public static Scene build(
            List<Transaction> transactions,
            double currentBalance,
            boolean isManager,
            ManualEntryCallback onAddManualEntry,
            List<SidebarView.NavItem> navItems,
            Runnable onLogout,
            Runnable onBack
    ) {
        HBox root = new HBox();
        root.setStyle(Styles.MAIN_BG);
        VBox sidebar     = SidebarView.build(navItems, onLogout);
        VBox mainContent = new VBox(0);
        HBox.setHgrow(mainContent, Priority.ALWAYS);

        HBox body = new HBox(16);
        body.setPadding(new Insets(16));
        VBox.setVgrow(body, Priority.ALWAYS);

        VBox tableSection = buildTableSection(transactions);
        HBox.setHgrow(tableSection, Priority.ALWAYS);

        VBox balPanel = buildBalancePanel(currentBalance, isManager, onAddManualEntry);
        balPanel.setMinWidth(260);
        balPanel.setMaxWidth(310);

        body.getChildren().addAll(tableSection, balPanel);
        mainContent.getChildren().addAll(buildHeader(onBack, isManager), body);
        root.getChildren().addAll(sidebar, mainContent);

        Scene scene = new Scene(root, LoginView.WINDOW_WIDTH, LoginView.WINDOW_HEIGHT);
        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());
        return scene;
    }

    // ── Header ────────────────────────────────────────────────────────────────

    /**
     * Builds the screen header.
     * Manager sees "Balance / Cash Flow"; cashier sees "Sales History"
     * (since the cashier view is filtered to SALE transactions only).
     *
     * @param onBack    Back button action
     * @param isManager {@code true} for the manager title variant
     */
    private static HBox buildHeader(Runnable onBack, boolean isManager) {
        HBox h = new HBox(12);
        h.setStyle(Styles.HEADER_BG);
        h.setPadding(new Insets(12, 20, 12, 20));
        h.setAlignment(Pos.CENTER_LEFT);
        Button back = new Button("← Back");
        back.setStyle("-fx-background-color:rgba(255,255,255,0.2);-fx-text-fill:white;"
                + "-fx-background-radius:6;-fx-padding:5 12 5 12;-fx-cursor:hand;");
        back.setOnAction(e -> onBack.run());
        Label t = new Label(isManager ? "Balance / Cash Flow" : "Sales History");
        t.setStyle(Styles.HEADER_TITLE);
        h.getChildren().addAll(back, t);
        return h;
    }

    // ── Transaction table ─────────────────────────────────────────────────────

    /**
     * Builds the scrollable transaction log table.
     * Colour-codes the Type column for quick identification.
     */
    @SuppressWarnings("unchecked")
    private static VBox buildTableSection(List<Transaction> transactions) {
        VBox sec = new VBox(8);
        Label lbl = new Label("Transaction Log");
        lbl.setStyle(Styles.SECTION_TITLE);

        TableView<Transaction> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color:white;-fx-border-color:#D1B3E8;");
        table.setPlaceholder(new Label("No transactions recorded yet."));
        VBox.setVgrow(table, Priority.ALWAYS);

        // ID
        TableColumn<Transaction, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTransactionId()));
        idCol.setMinWidth(80);

        // Date/Time
        TableColumn<Transaction, String> dateCol = new TableColumn<>("Date / Time");
        dateCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFormattedTimestamp()));
        dateCol.setMinWidth(140);

        // Type — colour-coded
        TableColumn<Transaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getType().name()));
        typeCol.setMinWidth(100);
        typeCol.setCellFactory(col -> new TableCell<Transaction, String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (!empty && v != null) {
                    setText(v);
                    switch (TransactionType.valueOf(v)) {
                        case SALE:       setStyle("-fx-text-fill:#27AE60;-fx-font-weight:bold;"); break;
                        case MANUAL_IN:  setStyle("-fx-text-fill:#2980B9;-fx-font-weight:bold;"); break;
                        case MANUAL_OUT: setStyle("-fx-text-fill:#C0392B;-fx-font-weight:bold;"); break;
                        case RESTOCK:    setStyle("-fx-text-fill:#D35400;-fx-font-weight:bold;"); break;
                        case CONVERSION: setStyle("-fx-text-fill:#7D3C98;-fx-font-weight:bold;"); break;
                        default:         setStyle(""); break;
                    }
                } else { setText(null); setStyle(""); }
            }
        });

        // Amount In
        TableColumn<Transaction, String> inCol = new TableColumn<>("Amount In");
        inCol.setMinWidth(100);
        inCol.setCellValueFactory(d -> {
            Transaction t = d.getValue();
            return new SimpleStringProperty(
                    t.isCashIn() ? "₱" + String.format("%.2f", t.getAmount()) : "—");
        });
        inCol.setCellFactory(col -> new TableCell<Transaction, String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (!empty && v != null) {
                    setText(v);
                    setStyle(v.equals("—") ? "-fx-text-fill:#AAAAAA;" : "-fx-text-fill:#27AE60;");
                } else { setText(null); setStyle(""); }
            }
        });

        // Amount Out
        TableColumn<Transaction, String> outCol = new TableColumn<>("Amount Out");
        outCol.setMinWidth(100);
        outCol.setCellValueFactory(d -> {
            Transaction t = d.getValue();
            return new SimpleStringProperty(
                    !t.isCashIn() ? "₱" + String.format("%.2f", t.getAmount()) : "—");
        });
        outCol.setCellFactory(col -> new TableCell<Transaction, String>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (!empty && v != null) {
                    setText(v);
                    setStyle(v.equals("—") ? "-fx-text-fill:#AAAAAA;" : "-fx-text-fill:#C0392B;");
                } else { setText(null); setStyle(""); }
            }
        });

        // Balance After
        TableColumn<Transaction, String> balCol = new TableColumn<>("Balance After");
        balCol.setCellValueFactory(d -> new SimpleStringProperty(
                "₱" + String.format("%.2f", d.getValue().getRunningBalance())));
        balCol.setMinWidth(110);

        // Description
        TableColumn<Transaction, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescription()));
        descCol.setMinWidth(200);

        table.getColumns().addAll(idCol, dateCol, typeCol, inCol, outCol, balCol, descCol);
        table.getItems().addAll(transactions);

        sec.getChildren().addAll(lbl, table);
        return sec;
    }

    // ── Balance + manual entry panel ──────────────────────────────────────────

    /**
     * Builds the right-side panel showing the current balance and,
     * for the manager, the manual Cash In / Cash Out buttons.
     */
    private static VBox buildBalancePanel(double balance, boolean isManager,
                                           ManualEntryCallback cb) {
        VBox panel = new VBox(12);
        panel.setStyle(Styles.CARD_PANEL);
        panel.setAlignment(Pos.TOP_CENTER);

        // Balance card
        VBox balCard = new VBox(4);
        balCard.setAlignment(Pos.CENTER);
        balCard.setStyle("-fx-background-color:" + Styles.COLOR_ACCENT
                + ";-fx-background-radius:10;-fx-padding:16;");
        Label balAmt = new Label("₱" + String.format("%.2f", balance));
        balAmt.setStyle("-fx-font-size:24px;-fx-font-weight:bold;-fx-text-fill:white;");
        Label balLbl = new Label("Current Balance");
        balLbl.setStyle("-fx-font-size:12px;-fx-text-fill:rgba(255,255,255,0.85);");
        balCard.getChildren().addAll(balAmt, balLbl);
        panel.getChildren().add(balCard);

        if (isManager) {
            Label manualLbl = new Label("Record Manual Entry");
            manualLbl.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:"
                    + Styles.COLOR_ACCENT + ";");
            panel.getChildren().add(manualLbl);

            Button inBtn = new Button("+ Cash In");
            inBtn.setMaxWidth(Double.MAX_VALUE);
            inBtn.setStyle("-fx-background-color:#27AE60;-fx-text-fill:white;"
                    + "-fx-font-weight:bold;-fx-background-radius:8;-fx-padding:8;-fx-cursor:hand;");
            inBtn.setOnAction(e -> showManualDialog(true, cb));

            Button outBtn = new Button("- Cash Out");
            outBtn.setMaxWidth(Double.MAX_VALUE);
            outBtn.setStyle(Styles.BUTTON_DANGER);
            outBtn.setOnAction(e -> showManualDialog(false, cb));

            panel.getChildren().addAll(inBtn, outBtn);
        }
        return panel;
    }

    // ── Manual entry dialog ───────────────────────────────────────────────────

    /**
     * Shows the manual cash entry dialog.
     *
     * <p>The description is a {@link ComboBox} with preset categories so the
     * manager can quickly classify the entry.  The manager can also type a
     * custom description in the text field below.  If both are blank, a default
     * label is used.</p>
     *
     * @param isCashIn {@code true} for Cash In; {@code false} for Cash Out
     * @param cb       Callback to invoke when the manager confirms the entry
     */
    private static void showManualDialog(boolean isCashIn, ManualEntryCallback cb) {
        Dialog<Void> dlg = new Dialog<>();
        dlg.setTitle(isCashIn ? "Record Cash In" : "Record Cash Out");
        dlg.setHeaderText(isCashIn ? "Enter cash-in details" : "Enter cash-out details");

        ButtonType save = new ButtonType("Record", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        GridPane g = new GridPane();
        g.setHgap(10); g.setVgap(10); g.setPadding(new Insets(16));

        TextField amtField = new TextField();
        amtField.setPromptText("Amount (₱)");
        amtField.setStyle(Styles.TEXT_FIELD);

        // Description dropdown with preset labels
        ComboBox<String> descCombo = new ComboBox<>();
        if (isCashIn) {
            descCombo.getItems().addAll(
                    "Capital Injection",
                    "Loan",
                    "Miscellaneous Income",
                    "Other"
            );
        } else {
            descCombo.getItems().addAll(
                    "Operating Expense",
                    "Miscellaneous Purchase",
                    "Repair / Maintenance",
                    "Utilities",
                    "Other"
            );
        }
        descCombo.setPromptText("Select category…");
        descCombo.setStyle("-fx-background-radius:6;-fx-border-radius:6;"
                + "-fx-border-color:#CE93D8;-fx-font-size:12px;");
        descCombo.setMaxWidth(Double.MAX_VALUE);

        TextField customDesc = new TextField();
        customDesc.setPromptText("Custom note (optional)");
        customDesc.setStyle(Styles.TEXT_FIELD);

        int r = 0;
        g.add(new Label("Amount (₱):"),    0, r); g.add(amtField,   1, r++);
        g.add(new Label("Category:"),      0, r); g.add(descCombo,  1, r++);
        g.add(new Label("Custom note:"),   0, r); g.add(customDesc, 1, r);

        dlg.getDialogPane().setContent(g);
        dlg.setResultConverter(btn -> {
            if (btn == save) {
                try {
                    double amount = Double.parseDouble(amtField.getText().trim());
                    if (amount <= 0) return null;

                    // Build description: custom note takes priority; fall back to combo
                    String custom  = customDesc.getText().trim();
                    String combo   = descCombo.getValue();
                    String desc;
                    if (!custom.isEmpty()) {
                        desc = custom;
                    } else if (combo != null && !combo.isEmpty() && !combo.equals("Other")) {
                        desc = combo;
                    } else {
                        desc = isCashIn ? "Manual cash-in" : "Manual cash-out";
                    }
                    cb.accept(amount, desc, isCashIn);
                } catch (NumberFormatException e) {
                    new Alert(Alert.AlertType.ERROR, "Enter a valid amount.", ButtonType.OK)
                            .showAndWait();
                }
            }
            return null;
        });
        dlg.showAndWait();
    }
}
