package util;

import model.inventory.BaseMaterial;
import model.inventory.Item;
import model.menu.ItemSize;
import model.menu.Product;
import model.menu.ProductType;
import model.sales.Order;
import model.sales.OrderEntry;
import model.sales.Transaction;
import model.sales.TransactionType;
import model.user.Cashier;
import model.user.Manager;
import model.user.User;
import model.inventory.MaterialRequirement;

import java.io.*;
import java.net.URISyntaxException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Handles saving and loading of all application data to/from plain text files.
 *
 * File layout (relative to the project root, not the Eclipse bin/ folder):
 *   data/users.txt         – User accounts
 *   data/inventory.txt     – Base materials
 *   data/menu.txt          – Menu products with material links
 *   data/orders.txt        – Completed order headers
 *   data/order_entries.txt – Order line items
 *   data/transactions.txt  – Cash transaction log
 *
 * Eclipse launches with the working directory set to the project root, so
 * "data/" is resolved correctly at runtime. As a safety net, this class also
 * checks a path relative to the JAR/class location.
 *
 * Lines starting with '#' are treated as comments and ignored on load.
 */
public class PersistenceHandler {

    private static final DateTimeFormatter DT_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    // Data directory resolved once per instance (avoids repeated path lookups)
    private final String dataDir;

    private final String USERS_FILE;
    private final String INVENTORY_FILE;
    private final String MENU_FILE;
    private final String ORDERS_FILE;
    private final String ENTRIES_FILE;
    private final String TXNS_FILE;

    private final AppSystem system;

    public PersistenceHandler(AppSystem system) {
        this.system  = system;
        this.dataDir = resolveDataDir();

        USERS_FILE      = dataDir + "users.txt";
        INVENTORY_FILE  = dataDir + "inventory.txt";
        MENU_FILE       = dataDir + "menu.txt";
        ORDERS_FILE     = dataDir + "orders.txt";
        ENTRIES_FILE    = dataDir + "order_entries.txt";
        TXNS_FILE       = dataDir + "transactions.txt";

        ensureDataDir();
    }

    /**
     * Resolves the data directory path.
     *
     * Strategy:
     * 1. Try the working directory ("data/" next to the Eclipse project root).
     * 2. Fall back to a "data/" folder next to the running JAR/class files.
     *
     * @return Path string ending with the OS file separator, e.g. "data/"
     */
    private String resolveDataDir() {
        // Primary: working directory (Eclipse run config sets this to project root)
        File cwd = new File("data");
        if (cwd.exists() || !new File("data").getAbsoluteFile().getParentFile().getName().equals("bin")) {
            return "data" + File.separator;
        }
        // Fallback: locate relative to the class file (handles some IDE configs)
        try {
            Path jar = Paths.get(
                    PersistenceHandler.class.getProtectionDomain()
                            .getCodeSource().getLocation().toURI());
            Path projectRoot = jar.getParent(); // bin/ → project root
            if (projectRoot.getFileName().toString().equalsIgnoreCase("bin")) {
                projectRoot = projectRoot.getParent();
            }
            return projectRoot.resolve("data").toString() + File.separator;
        } catch (URISyntaxException e) {
            return "data" + File.separator;
        }
    }

    // ── Save All ──────────────────────────────────────────────────────────────

    /** Saves all application state to the data/ text files. */
    public void saveAll() {
        saveUsers();
        saveInventory();
        saveMenu();
        saveOrders();
        saveTransactions();
    }

    // ── Load All ──────────────────────────────────────────────────────────────

    /**
     * Loads all data from text files into the system.
     * Inventory (base materials) loads before menu so that product→material
     * references can be wired correctly.
     *
     * @return true if all files loaded without critical errors
     */
    public boolean loadAll() {
        boolean ok = true;
        ok &= loadUsers();
        ok &= loadInventory();   // base materials first
        ok &= loadMenu();        // products reference base materials
        ok &= loadTransactions();
        ok &= loadOrders();
        return ok;
    }

    // ── Users ─────────────────────────────────────────────────────────────────

    /** FORMAT: userId|username|password|displayName|role */
    public void saveUsers() {
        try (PrintWriter pw = writer(USERS_FILE)) {
            pw.println("# FORMAT: userId|username|password|displayName|role");
            for (User u : system.getUsers()) {
                pw.printf("%s|%s|%s|%s|%s%n",
                        u.getUserId(), u.getUsername(), u.getPassword(),
                        u.getDisplayName(), u.getRole().name());
            }
        } catch (IOException e) {
            System.err.println("[PersistenceHandler] Failed to save users: " + e.getMessage());
        }
    }

    public boolean loadUsers() {
        List<String[]> rows = readRows(USERS_FILE);
        if (rows == null) return false;
        system.getUsers().clear();
        for (String[] p : rows) {
            if (p.length < 5) continue;
            String id = p[0], username = p[1], password = p[2], display = p[3], role = p[4].trim();
            if (role.equals("MANAGER")) {
                system.getUsers().add(new Manager(id, username, password, display));
            } else {
                system.getUsers().add(new Cashier(id, username, password, display));
            }
        }
        return !system.getUsers().isEmpty();
    }

    // ── Inventory (Base Materials only) ───────────────────────────────────────

    /** FORMAT: itemId|BASE|name|category|description|unitCost|stockQuantity|unit */
    public void saveInventory() {
        try (PrintWriter pw = writer(INVENTORY_FILE)) {
            pw.println("# FORMAT: itemId|BASE|name|category|description|unitCost|stockQuantity|unit");
            for (Item item : system.getInventory().getAllItems()) {
                if (item instanceof BaseMaterial) {
                    BaseMaterial m = (BaseMaterial) item;
                    pw.printf("%s|BASE|%s|%s|%s|%.2f|%d|%s%n",
                            m.getItemId(), m.getName(), m.getCategory(),
                            m.getItemDescription(), m.getUnitCost(),
                            m.getStockQuantity(), m.getUnit());
                }
            }
        } catch (IOException e) {
            System.err.println("[PersistenceHandler] Failed to save inventory: " + e.getMessage());
        }
    }

    public boolean loadInventory() {
        List<String[]> rows = readRows(INVENTORY_FILE);
        if (rows == null) return false;
        system.getInventory().getAllItems().removeIf(i -> i instanceof BaseMaterial);
        for (String[] p : rows) {
            if (p.length < 8 || !p[1].equals("BASE")) continue;
            try {
                BaseMaterial m = new BaseMaterial(
                        p[0], p[2], p[3], p[4],
                        Double.parseDouble(p[5]),
                        Integer.parseInt(p[6]),
                        p[7]);
                system.getInventory().addItem(m);
            } catch (NumberFormatException e) {
                System.err.println("[PersistenceHandler] Skipping bad inventory row: "
                        + Arrays.toString(p));
            }
        }
        return true;
    }

    // ── Menu (Products) ───────────────────────────────────────────────────────

    /**
     * FORMAT:
     *   productId|name|category|description|stockQty|theme|productType|size|
     *   imagePath|isAvailable|profitPct|mat1Id:qty,mat2Id:qty,...
     */
    public void saveMenu() {
        try (PrintWriter pw = writer(MENU_FILE)) {
            pw.println("# FORMAT: productId|name|category|description|stockQty|theme|productType|size"
                    + "|imagePath|isAvailable|profitPct|mat1Id:qty,...");
            for (Product p : system.getMenu().getAllProducts()) {
                StringBuilder mats = new StringBuilder();
                for (MaterialRequirement r : p.getMaterialsNeeded()) {
                    if (mats.length() > 0) mats.append(",");
                    mats.append(r.getBaseMaterial().getItemId())
                        .append(":")
                        .append(r.getRequiredQuantity());
                }
                pw.printf("%s|%s|%s|%s|%d|%s|%s|%s|%s|%b|%.1f|%s%n",
                        p.getItemId(), p.getName(), p.getCategory(), p.getItemDescription(),
                        p.getStockQuantity(), p.getTheme(),
                        p.getProductType().name(), p.getSize().name(),
                        p.getImagePath(), p.isAvailable(), p.getProfitPercentage(),
                        mats.toString());
            }
        } catch (IOException e) {
            System.err.println("[PersistenceHandler] Failed to save menu: " + e.getMessage());
        }
    }

    public boolean loadMenu() {
        List<String[]> rows = readRows(MENU_FILE);
        if (rows == null) return false;
        system.getMenu().getAllProducts().clear();
        system.getInventory().getAllItems().removeIf(i -> i instanceof Product);
        for (String[] p : rows) {
            if (p.length < 12) continue;
            try {
                Product prod = new Product(
                        p[0], p[1], p[2], p[3],
                        Integer.parseInt(p[4]),
                        p[5],
                        ProductType.valueOf(p[6]),
                        ItemSize.valueOf(p[7]),
                        p[8],
                        Boolean.parseBoolean(p[9]),
                        Double.parseDouble(p[10]));
                // Wire material requirements
                if (!p[11].isBlank()) {
                    for (String matEntry : p[11].split(",")) {
                        String[] parts = matEntry.split(":");
                        if (parts.length != 2) continue;
                        Item mat = system.getInventory().findById(parts[0]);
                        if (mat instanceof BaseMaterial) {
                            prod.addMaterialRequirement(
                                    new MaterialRequirement((BaseMaterial) mat,
                                            Integer.parseInt(parts[1])));
                        }
                    }
                }
                system.getMenu().addMenuItem(prod);
                system.getInventory().addItem(prod);
            } catch (Exception e) {
                System.err.println("[PersistenceHandler] Skipping bad menu row: "
                        + Arrays.toString(p));
            }
        }
        return !system.getMenu().getAllProducts().isEmpty();
    }

    // ── Transactions ──────────────────────────────────────────────────────────

    /** FORMAT: txnId|timestamp|type|amount|description|orderId|runningBalance */
    public void saveTransactions() {
        try (PrintWriter pw = writer(TXNS_FILE)) {
            pw.println("# FORMAT: txnId|timestamp|type|amount|description|orderId|runningBalance");
            for (Transaction t : system.getTransactions()) {
                pw.printf("%s|%s|%s|%.2f|%s|%s|%.2f%n",
                        t.getTransactionId(),
                        t.getTimestamp().format(DT_FMT),
                        t.getType().name(),
                        t.getAmount(),
                        t.getDescription().replace("|", "/"),
                        t.getOrderId() == null ? "null" : t.getOrderId(),
                        t.getRunningBalance());
            }
        } catch (IOException e) {
            System.err.println("[PersistenceHandler] Failed to save transactions: " + e.getMessage());
        }
    }

    public boolean loadTransactions() {
        List<String[]> rows = readRows(TXNS_FILE);
        if (rows == null) return true;   // empty file is not an error
        system.getTransactions().clear();
        double lastBalance = 0;
        for (String[] p : rows) {
            if (p.length < 7) continue;
            try {
                Transaction t = new Transaction(
                        p[0],
                        LocalDateTime.parse(p[1], DT_FMT),
                        TransactionType.valueOf(p[2]),
                        Double.parseDouble(p[3]),
                        p[4],
                        p[5].equals("null") ? null : p[5],
                        Double.parseDouble(p[6]));
                system.getTransactions().add(t);
                lastBalance = t.getRunningBalance();
            } catch (Exception e) {
                System.err.println("[PersistenceHandler] Skipping bad transaction row: "
                        + Arrays.toString(p));
            }
        }
        system.setCurrentCashBalance(lastBalance);
        return true;
    }

    // ── Orders ────────────────────────────────────────────────────────────────

    /** FORMAT: orderId|timestamp|cashierUserId|totalAmount|amountTendered|changeGiven */
    public void saveOrders() {
        try (PrintWriter pw = writer(ORDERS_FILE)) {
            pw.println("# FORMAT: orderId|timestamp|cashierUserId|totalAmount|amountTendered|changeGiven");
            for (Order o : system.getOrders()) {
                pw.printf("%s|%s|%s|%.2f|%.2f|%.2f%n",
                        o.getOrderId(),
                        o.getTimestamp().format(DT_FMT),
                        o.getCashier().getUserId(),
                        o.computeTotal(),
                        o.getAmountTendered(),
                        o.getChangeGiven());
            }
        } catch (IOException e) {
            System.err.println("[PersistenceHandler] Failed to save orders: " + e.getMessage());
        }
        // Save order entries (line items)
        try (PrintWriter pw = writer(ENTRIES_FILE)) {
            pw.println("# FORMAT: orderId|productId|quantity|unitPrice");
            for (Order o : system.getOrders()) {
                for (OrderEntry e : o.getOrderEntries()) {
                    pw.printf("%s|%s|%d|%.2f%n",
                            o.getOrderId(),
                            e.getProduct().getItemId(),
                            e.getQuantity(),
                            e.getUnitPrice());
                }
            }
        } catch (IOException e) {
            System.err.println("[PersistenceHandler] Failed to save order entries: " + e.getMessage());
        }
    }

    /**
     * Loads completed orders from orders.txt and order_entries.txt.
     *
     * Each order header is restored with its ID, timestamp, and cashier.
     * Line items are then re-linked to the in-memory product objects using
     * the product ID stored in order_entries.txt.  If a product ID is no
     * longer in the menu (e.g. deleted since the order was placed) the line
     * item is silently skipped — the order header is still kept for the
     * dashboard top-seller calculation.
     *
     * The tendered/change amounts are restored from the orders file so the
     * receipt history is fully accurate.
     */
    public boolean loadOrders() {
        // ── Load order headers ────────────────────────────────────────────────
        List<String[]> headerRows = readRows(ORDERS_FILE);
        if (headerRows == null) return true;   // no file yet — not an error

        java.util.Map<String, Order> orderMap = new java.util.LinkedHashMap<>();
        for (String[] p : headerRows) {
            if (p.length < 6) continue;
            try {
                String orderId      = p[0];
                LocalDateTime ts    = LocalDateTime.parse(p[1], DT_FMT);
                String cashierUserId = p[2];
                double tendered     = Double.parseDouble(p[4]);

                // Find the cashier user object
                model.user.Cashier cashier = null;
                for (model.user.User u : system.getUsers()) {
                    if (u.getUserId().equals(cashierUserId) && u instanceof model.user.Cashier) {
                        cashier = (model.user.Cashier) u;
                        break;
                    }
                }
                // If cashier was deleted, use a placeholder so the order still loads
                if (cashier == null) {
                    cashier = new model.user.Cashier(cashierUserId, "deleted", "", "(Deleted User)");
                }

                Order order = new Order(orderId, ts, cashier);
                // Tendered and change are restored after entries are loaded
                // (we store tendered; change = tendered − total, computed from entries)
                order.getOrderEntries(); // ensure list is initialised
                // Store tendered temporarily via a simple trick:
                // We'll call setAmountTendered after entries are added.
                // For now tag it with the raw value via a temp field approach.
                orderMap.put(orderId, order);
                // Keep tendered for later
                order.getOrderEntries(); // no-op; just ensuring object exists
                // Store tendered in a side map
                tenderMap.put(orderId, tendered);
            } catch (Exception e) {
                System.err.println("[PersistenceHandler] Skipping bad order row: "
                        + java.util.Arrays.toString(p));
            }
        }

        // ── Load line items ───────────────────────────────────────────────────
        List<String[]> entryRows = readRows(ENTRIES_FILE);
        if (entryRows != null) {
            for (String[] p : entryRows) {
                if (p.length < 4) continue;
                try {
                    String orderId   = p[0];
                    String productId = p[1];
                    int    qty       = Integer.parseInt(p[2]);
                    double unitPrice = Double.parseDouble(p[3]);

                    Order order = orderMap.get(orderId);
                    if (order == null) continue;

                    model.inventory.Item item = system.getInventory().findById(productId);
                    if (item instanceof model.menu.Product) {
                        order.addEntry(new OrderEntry((model.menu.Product) item, qty, unitPrice));
                    }
                } catch (Exception e) {
                    System.err.println("[PersistenceHandler] Skipping bad entry row: "
                            + java.util.Arrays.toString(p));
                }
            }
        }

        // ── Wire tendered amounts and commit to system ────────────────────────
        system.getOrders().clear();
        for (Order order : orderMap.values()) {
            Double tendered = tenderMap.get(order.getOrderId());
            if (tendered != null && !order.getOrderEntries().isEmpty()) {
                try {
                    order.setAmountTendered(tendered);
                } catch (Exception ignored) {
                    // tendered < total can happen if product costs changed; skip
                }
            }
            system.getOrders().add(order);
        }
        tenderMap.clear();
        return true;
    }

    /** Temporary storage for tendered amounts during loadOrders(). */
    private final java.util.Map<String, Double> tenderMap = new java.util.HashMap<>();

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void ensureDataDir() {
        try {
            Files.createDirectories(Paths.get(dataDir));
        } catch (IOException e) {
            System.err.println("[PersistenceHandler] Cannot create data dir '"
                    + dataDir + "': " + e.getMessage());
        }
    }

    /**
     * Opens a file for writing (truncates existing content).
     * Uses an absolute path so Eclipse run configs that shift the working
     * directory cannot redirect writes to the wrong location.
     */
    private PrintWriter writer(String path) throws IOException {
        File f = new File(path).getAbsoluteFile();
        f.getParentFile().mkdirs();          // ensure parent dirs exist
        return new PrintWriter(new BufferedWriter(new FileWriter(f, false)));
    }

    /**
     * Reads a file and returns non-comment, non-blank lines split by '|'.
     *
     * @param path File path (relative or absolute)
     * @return List of split rows, or null if the file does not exist
     */
    private List<String[]> readRows(String path) {
        File f = new File(path).getAbsoluteFile();
        if (!f.exists()) return null;
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                rows.add(line.split("\\|", -1));
            }
        } catch (IOException e) {
            System.err.println("[PersistenceHandler] Error reading '" + path + "': " + e.getMessage());
            return null;
        }
        return rows;
    }
}