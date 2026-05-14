package util;

import model.inventory.BaseMaterial;
import model.inventory.Inventory;
import model.inventory.Item;
import model.inventory.MaterialRequirement;
import model.menu.ItemSize;
import model.menu.Menu;
import model.menu.Product;
import model.menu.ProductType;
import model.sales.Order;
import model.sales.OrderEntry;
import model.sales.Transaction;
import model.sales.TransactionType;
import model.user.Cashier;
import model.user.Manager;
import model.user.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Central system class for Polymerchism.
 *
 * Holds all application state and provides core business operations.
 * Data is loaded from txt files via PersistenceHandler on startup;
 * if files are missing or empty, seed data is used as fallback.
 *
 * ID naming convention (sequential, human-readable):
 *   Users        → USR-001, USR-002, …
 *   Orders       → ORD-001, ORD-002, …
 *   Transactions → TXN-001, TXN-002, …
 *   Materials    → MAT-S01 … (shirt), MAT-T01 … (tote), MAT-P01 … (pin)
 *   Products     → PRD-001 … PRD-015
 *
 * Printing costs are NOT inventory items. They are operational costs automatically
 * recorded as CONVERSION cash-out transactions when the manager converts materials.
 * Printing cost constants: Tee = ₱100, Tote = ₱100, Pin = ₱5.
 *
 * Shirt base materials are color- and size-specific:
 *   White  → Abstraction  (3 sizes)
 *   Black  → Encapsulation (3 sizes)
 *   Orange → Inheritance  (3 sizes)
 *
 * Only plain totes (white/black/orange) and plain pins (white/black/orange)
 * are tracked as base materials. Totes and pins have no size variant.
 */
public class AppSystem {

    // ── Printing cost constants (per unit converted) ──────────────────────────
    public static final double PRINTING_COST_SHIRT = 100.0;
    public static final double PRINTING_COST_TOTE  = 100.0;
    public static final double PRINTING_COST_PIN   =   5.0;

    // ── Sequential ID counters (loaded from persisted data on startup) ─────────
    private final AtomicInteger orderCounter       = new AtomicInteger(0);
    private final AtomicInteger transactionCounter = new AtomicInteger(0);
    private final AtomicInteger userCounter        = new AtomicInteger(0);
    private final AtomicInteger productCounter     = new AtomicInteger(0);

    // ── Core state ────────────────────────────────────────────────────────────
    private User currentUser;
    private final Inventory   inventory;
    private final Menu        menu;
    private final List<Transaction> transactions;
    private final List<Order>       orders;
    private final List<User>        users;
    private double currentCashBalance;

    public AppSystem() {
        this.inventory    = new Inventory();
        this.menu         = new Menu();
        this.transactions = new ArrayList<>();
        this.orders       = new ArrayList<>();
        this.users        = new ArrayList<>();
        this.currentCashBalance = 0.0;

        PersistenceHandler ph = new PersistenceHandler(this);
        ph.loadAll();

        // Detect stale / old-format seed data (old seed used MAT-001..MAT-006 with Printing category)
        boolean hasStaleData = inventory.getAllItems().stream()
                .anyMatch(i -> i instanceof BaseMaterial
                        && i.getCategory().equalsIgnoreCase("Printing"));

        if (users.isEmpty()) {
            seedData();
            ph.saveAll();
        } else if (menu.getAllProducts().isEmpty() || hasStaleData) {
            // Keep existing users; wipe and re-seed products + base materials
            inventory.getAllItems().clear();
            menu.getAllProducts().clear();
            seedProducts();
            ph.saveAll();
        }

        // Sync counters to highest existing IDs
        syncCounters();
    }

    // ── Counter helpers ───────────────────────────────────────────────────────

    /**
     * Scans loaded data to set counters above any existing IDs so new IDs
     * never collide with persisted records.
     */
    private void syncCounters() {
        for (User u : users) {
            try {
                int n = Integer.parseInt(u.getUserId().replace("USR-", ""));
                if (n > userCounter.get()) userCounter.set(n);
            } catch (NumberFormatException ignored) {}
        }
        for (Order o : orders) {
            try {
                int n = Integer.parseInt(o.getOrderId().replace("ORD-", ""));
                if (n > orderCounter.get()) orderCounter.set(n);
            } catch (NumberFormatException ignored) {}
        }
        for (Transaction t : transactions) {
            try {
                int n = Integer.parseInt(t.getTransactionId().replace("TXN-", ""));
                if (n > transactionCounter.get()) transactionCounter.set(n);
            } catch (NumberFormatException ignored) {}
        }
        for (model.inventory.Item item : inventory.getAllItems()) {
            if (item instanceof model.menu.Product) {
                try {
                    int n = Integer.parseInt(item.getItemId().replace("PRD-", ""));
                    if (n > productCounter.get()) productCounter.set(n);
                } catch (NumberFormatException ignored) {}
            }
        }
    }

    /** Generates next sequential product ID: PRD-016, PRD-017, … */
    public String nextProductId() {
        return String.format("PRD-%03d", productCounter.incrementAndGet());
    }

    /** Generates next sequential order ID: ORD-001, ORD-002, … */
    public String nextOrderId() {
        return String.format("ORD-%03d", orderCounter.incrementAndGet());
    }

    /** Generates next sequential transaction ID: TXN-001, TXN-002, … */
    private String nextTxnId() {
        return String.format("TXN-%03d", transactionCounter.incrementAndGet());
    }

    /** Generates next sequential user ID: USR-001, USR-002, … */
    public String nextUserId() {
        return String.format("USR-%03d", userCounter.incrementAndGet());
    }

    // ── Authentication ────────────────────────────────────────────────────────

    /**
     * Authenticates a user by username and password.
     *
     * @param username      Username to look up
     * @param inputPassword Plain-text password to verify
     * @return The matching User, or null if credentials are invalid
     */
    public User login(String username, String inputPassword) {
        for (User user : users) {
            if (user.getUsername().equals(username)
                    && user.checkPassword(inputPassword)) {
                this.currentUser = user;
                return user;
            }
        }
        return null;
    }

    /** Clears the current session. */
    public void logout() { this.currentUser = null; }

    public User getCurrentUser() { return currentUser; }

    // ── Order Processing ──────────────────────────────────────────────────────

    /**
     * Processes a completed and tendered order:
     * <ol>
     *   <li>Validates the order (items available, sufficient stock).</li>
     *   <li>Deducts finished product stock for each line item.</li>
     *   <li>Records a SALE transaction (includes 5 % VAT on subtotal).</li>
     *   <li>Persists all changes to disk.</li>
     * </ol>
     *
     * Note: base-material deduction occurs at convert time, not sale time.
     *
     * @param order Completed, tendered order
     * @throws IllegalArgumentException if the order is invalid
     */
    public void processOrder(Order order) {
        if (!order.isValid()) {
            throw new IllegalArgumentException(
                    "Order is invalid. Check items and stock.");
        }
        for (OrderEntry entry : order.getOrderEntries()) {
            entry.getProduct().deductStock(entry.getQuantity());
        }

        double saleAmount = order.computeTotal();
        currentCashBalance += saleAmount;

        Transaction txn = new Transaction(
                nextTxnId(),
                LocalDateTime.now(),
                TransactionType.SALE,
                saleAmount,
                "Sale – Order #" + order.getOrderId()
                        + " by " + order.getCashier().getDisplayName(),
                order.getOrderId(),
                currentCashBalance);

        transactions.add(txn);
        orders.add(order);
        new PersistenceHandler(this).saveAll();
    }

    /**
     * Records a manual cash transaction (MANUAL_IN or MANUAL_OUT).
     * Manager-only. Saves transaction log to disk immediately.
     *
     * @param type        MANUAL_IN or MANUAL_OUT
     * @param amount      Positive amount in Philippine Pesos
     * @param description Free-text description for the ledger
     */
    public void addTransaction(TransactionType type, double amount, String description) {
        if (type == TransactionType.MANUAL_IN)  currentCashBalance += amount;
        else                                     currentCashBalance -= amount;

        transactions.add(new Transaction(
                nextTxnId(), LocalDateTime.now(), type,
                amount, description, null, currentCashBalance));
        new PersistenceHandler(this).saveTransactions();
    }

    /**
     * Restocks a base material and automatically records a RESTOCK cash-out.
     * Saves full state to disk.
     *
     * @param material Base material to restock
     * @param quantity Number of units to add (must be positive)
     */
    public void restockBaseMaterial(BaseMaterial material, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");

        double cost = material.getUnitCost() * quantity;
        material.addStock(quantity);
        currentCashBalance -= cost;

        transactions.add(new Transaction(
                nextTxnId(),
                LocalDateTime.now(),
                TransactionType.RESTOCK,
                cost,
                "Restock: " + quantity + "× " + material.getName()
                        + " @ ₱" + String.format("%.2f", material.getUnitCost()) + " each",
                null,
                currentCashBalance));

        new PersistenceHandler(this).saveAll();
    }

    /**
     * Converts base materials into finished product stock and automatically
     * records a CONVERSION cash-out that includes material cost + printing cost.
     *
     * Printing costs (not tracked as inventory):
     *   Tee  ₱100 · Tote ₱100 · Pin ₱5
     *
     * @param product  Product to produce
     * @param quantity Number of units to produce
     * @throws IllegalArgumentException if any base material has insufficient stock
     */
    public void convertMaterialsToProduct(Product product, int quantity) {
        // Validate stock first
        for (MaterialRequirement req : product.getMaterialsNeeded()) {
            int needed = req.getRequiredQuantity() * quantity;
            if (req.getBaseMaterial().getStockQuantity() < needed) {
                throw new IllegalArgumentException(
                        "Not enough " + req.getBaseMaterial().getName()
                        + ". Need " + needed
                        + ", have " + req.getBaseMaterial().getStockQuantity() + ".");
            }
        }

        // Deduct materials and tally material cost
        double materialCost = 0.0;
        for (MaterialRequirement req : product.getMaterialsNeeded()) {
            int needed = req.getRequiredQuantity() * quantity;
            materialCost += req.getBaseMaterial().getUnitCost() * needed;
            req.getBaseMaterial().deductStock(needed);
        }

        // Add printing cost (operational, not from inventory)
        double printingCost = getPrintingCost(product.getProductType()) * quantity;
        double totalCost    = materialCost + printingCost;

        product.addStock(quantity);
        currentCashBalance -= totalCost;

        transactions.add(new Transaction(
                nextTxnId(),
                LocalDateTime.now(),
                TransactionType.CONVERSION,
                totalCost,
                "Convert: " + quantity + "× " + product.getName()
                        + " (materials ₱" + String.format("%.2f", materialCost)
                        + " + printing ₱" + String.format("%.2f", printingCost) + ")",
                null,
                currentCashBalance));

        new PersistenceHandler(this).saveAll();
    }

    /**
     * Returns the per-unit printing cost for a given product type.
     *
     * @param type ProductType enum value
     * @return Printing cost in Philippine Pesos
     */
    public double getPrintingCost(ProductType type) {
        switch (type) {
            case SHIRT:    return PRINTING_COST_SHIRT;
            case TOTE_BAG: return PRINTING_COST_TOTE;
            case PIN:      return PRINTING_COST_PIN;
            default:       return 0.0;
        }
    }

    // ── User Management ───────────────────────────────────────────────────────

    /**
     * Adds a new cashier account and persists the user list.
     *
     * @param cashier Cashier to add
     */
    public void addCashier(Cashier cashier) {
        users.add(cashier);
        new PersistenceHandler(this).saveUsers();
    }

    /**
     * Removes a user by ID and persists the user list.
     *
     * @param userId ID of the user to remove
     * @return true if found and removed
     */
    public boolean removeUser(String userId) {
        boolean removed = users.removeIf(u -> u.getUserId().equals(userId));
        if (removed) new PersistenceHandler(this).saveUsers();
        return removed;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public Inventory          getInventory()    { return inventory; }
    public Menu               getMenu()         { return menu; }
    public List<Transaction>  getTransactions() { return transactions; }
    public List<Order>        getOrders()       { return orders; }
    public double             getCurrentBalance(){ return currentCashBalance; }
    public List<User>         getUsers()        { return users; }

    /** Called by PersistenceHandler to restore the running balance after loading. */
    public void setCurrentCashBalance(double balance) { this.currentCashBalance = balance; }

    // ── Statistics ────────────────────────────────────────────────────────────

    /**
     * Total number of ALL recorded transactions (sales, restocks, conversions, manual).
     * Used on the Manager Dashboard transaction count card.
     */
    public long getTotalTransactionCount() {
        return transactions.size();
    }

    /** Number of SALE-type transactions only. */
    public long getTotalSalesCount() {
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.SALE)
                .count();
    }

    /** Sum of all SALE transaction amounts. */
    public double getTotalSalesRevenue() {
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.SALE)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    // ── Seed Data ─────────────────────────────────────────────────────────────

    /**
     * Populates default users, base materials, and products.
     * Only called when data files are missing (first run).
     */
    private void seedData() {
        users.clear();
        userCounter.set(0);
        users.add(new Manager(nextUserId(), "manager", "manager123", "Admin Manager"));
        users.add(new Cashier(nextUserId(), "cashier", "cashier123", "Juan Dela Cruz"));

        inventory.getAllItems().clear();
        menu.getAllProducts().clear();
        seedProducts();
    }

    /**
     * Creates all base materials and products.
     *
     * Shirt colour mapping:
     *   White  → Abstraction designs
     *   Black  → Encapsulation designs
     *   Orange → Inheritance designs
     *
     * Each size–colour combination is a distinct base material so that
     * converting a "Small Plain White Shirt" only affects small white shirt stock.
     */
    private void seedProducts() {
        // ── Shirt base materials (S / M / L  ×  White / Black / Orange) ─────
        BaseMaterial swS = mat("MAT-S01","Plain White Shirt (S)","Shirt","Plain small white t-shirt",  100.0,20,"piece");
        BaseMaterial swM = mat("MAT-S02","Plain White Shirt (M)","Shirt","Plain medium white t-shirt", 100.0,20,"piece");
        BaseMaterial swL = mat("MAT-S03","Plain White Shirt (L)","Shirt","Plain large white t-shirt",  100.0,20,"piece");
        BaseMaterial sbS = mat("MAT-S04","Plain Black Shirt (S)","Shirt","Plain small black t-shirt",  100.0,20,"piece");
        BaseMaterial sbM = mat("MAT-S05","Plain Black Shirt (M)","Shirt","Plain medium black t-shirt", 100.0,20,"piece");
        BaseMaterial sbL = mat("MAT-S06","Plain Black Shirt (L)","Shirt","Plain large black t-shirt",  100.0,20,"piece");
        BaseMaterial soS = mat("MAT-S07","Plain Orange Shirt (S)","Shirt","Plain small orange t-shirt",  100.0,20,"piece");
        BaseMaterial soM = mat("MAT-S08","Plain Orange Shirt (M)","Shirt","Plain medium orange t-shirt", 100.0,20,"piece");
        BaseMaterial soL = mat("MAT-S09","Plain Orange Shirt (L)","Shirt","Plain large orange t-shirt",  100.0,20,"piece");

        // ── Tote bag base materials ───────────────────────────────────────────
        BaseMaterial twW = mat("MAT-T01","Plain White Tote Bag", "Tote","Plain white canvas tote bag",  71.0,20,"piece");
        BaseMaterial twB = mat("MAT-T02","Plain Black Tote Bag", "Tote","Plain black canvas tote bag",  71.0,20,"piece");
        BaseMaterial twO = mat("MAT-T03","Plain Orange Tote Bag","Tote","Plain orange canvas tote bag", 71.0,20,"piece");

        // ── Pin base materials ────────────────────────────────────────────────
        BaseMaterial pwW = mat("MAT-P01","Plain White Pin", "Pin","Plain white button pin base",  8.0,50,"piece");
        BaseMaterial pwB = mat("MAT-P02","Plain Black Pin", "Pin","Plain black button pin base",  8.0,50,"piece");
        BaseMaterial pwO = mat("MAT-P03","Plain Orange Pin","Pin","Plain orange button pin base", 8.0,50,"piece");

        for (BaseMaterial m : new BaseMaterial[]{
                swS,swM,swL, sbS,sbM,sbL, soS,soM,soL,
                twW,twB,twO, pwW,pwB,pwO}) {
            inventory.addItem(m);
        }

        // ── Products ──────────────────────────────────────────────────────────
        // Profit % is set so that computeSellingPrice() = stated retail price:
        //   Tee:  base material ₱100 → sell ₱350  → profit = (350/100 − 1) × 100 = 250 %
        //   Tote: base material ₱71  → sell ₱200  → profit = (200/71  − 1) × 100 ≈ 182 %
        //   Pin:  base material ₱8   → sell ₱25   → profit = (25 /8   − 1) × 100 ≈ 213 %
        // Printing is NOT a material requirement; it is added automatically in convertMaterialsToProduct().

        int c = 1;

        // ── Abstraction (White) ───────────────────────────────────────────────
        c = addShirt(c, "Abstraction Tee (S)", "Abstraction", "abstractiontee", ItemSize.SMALL,  swS);
        c = addShirt(c, "Abstraction Tee (M)", "Abstraction", "abstractiontee", ItemSize.MEDIUM, swM);
        c = addShirt(c, "Abstraction Tee (L)", "Abstraction", "abstractiontee", ItemSize.LARGE,  swL);
        c = addTote (c, "Abstraction Tote",    "Abstraction", "abstractiontote", twW);
        c = addPin  (c, "Abstraction Pin",     "Abstraction", "abstractionpin",  pwW);

        // ── Encapsulation (Black) ─────────────────────────────────────────────
        c = addShirt(c, "Encapsulation Tee (S)", "Encapsulation", "encaptee", ItemSize.SMALL,  sbS);
        c = addShirt(c, "Encapsulation Tee (M)", "Encapsulation", "encaptee", ItemSize.MEDIUM, sbM);
        c = addShirt(c, "Encapsulation Tee (L)", "Encapsulation", "encaptee", ItemSize.LARGE,  sbL);
        c = addTote (c, "Encapsulation Tote",    "Encapsulation", "encaptote", twB);
        c = addPin  (c, "Encapsulation Pin",     "Encapsulation", "encappin",  pwB);

        // ── Inheritance (Orange) ──────────────────────────────────────────────
        c = addShirt(c, "Inheritance Tee (S)", "Inheritance", "inheritancetee2", ItemSize.SMALL,  soS);
        c = addShirt(c, "Inheritance Tee (M)", "Inheritance", "inheritancetee2", ItemSize.MEDIUM, soM);
        c = addShirt(c, "Inheritance Tee (L)", "Inheritance", "inheritancetee2", ItemSize.LARGE,  soL);
        c = addTote (c, "Inheritance Tote",    "Inheritance", "inheritancetote", twO);
              addPin(c, "Inheritance Pin",     "Inheritance", "inheritancepin",  pwO);
    }

    // ── Seed helpers ──────────────────────────────────────────────────────────

    private BaseMaterial mat(String id, String name, String cat, String desc,
                              double cost, int qty, String unit) {
        return new BaseMaterial(id, name, cat, desc, cost, qty, unit);
    }

    private int addShirt(int counter, String name, String theme, String imgBase,
                          ItemSize size, BaseMaterial mat) {
        String id = String.format("PRD-%03d", counter);
        Product p = new Product(id, name, "Tee",
                theme + " themed t-shirt (" + size.name().toLowerCase() + ")",
                5, theme, ProductType.SHIRT, size,
                "assets/images/" + imgBase + ".png", true, 250.0);
        p.addMaterialRequirement(new MaterialRequirement(mat, 1));
        menu.addMenuItem(p);
        inventory.addItem(p);
        return counter + 1;
    }

    private int addTote(int counter, String name, String theme, String imgBase, BaseMaterial mat) {
        String id = String.format("PRD-%03d", counter);
        Product p = new Product(id, name, "Tote",
                theme + " themed tote bag",
                5, theme, ProductType.TOTE_BAG, ItemSize.N_A,
                "assets/images/" + imgBase + ".png", true, 182.0);
        p.addMaterialRequirement(new MaterialRequirement(mat, 1));
        menu.addMenuItem(p);
        inventory.addItem(p);
        return counter + 1;
    }

    private int addPin(int counter, String name, String theme, String imgBase, BaseMaterial mat) {
        String id = String.format("PRD-%03d", counter);
        Product p = new Product(id, name, "Pin",
                theme + " themed button pin",
                10, theme, ProductType.PIN, ItemSize.N_A,
                "assets/images/" + imgBase + ".png", true, 213.0);
        p.addMaterialRequirement(new MaterialRequirement(mat, 1));
        menu.addMenuItem(p);
        inventory.addItem(p);
        return counter + 1;
    }
}