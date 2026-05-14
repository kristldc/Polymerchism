package util;

// for BaseMaterial and Inventory
import model.inventory.BaseMaterial;
import model.inventory.Inventory;
import model.inventory.MaterialRequirement;

// for product-related enums and classes
import model.menu.ItemSize;
import model.menu.Menu;
import model.menu.Product;
import model.menu.ProductType;

// for orders and transactions
import model.sales.Order;
import model.sales.OrderEntry;
import model.sales.Transaction;
import model.sales.TransactionType;

// for user types
import model.user.Cashier;
import model.user.Manager;
import model.user.User;

// LocalDateTime is for timestamps on transactions and orders
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// AtomicInteger is a thread-safe integer and we use it for ID counters
	// so that even if two things try to get a new ID at the same time,
	// the counter won't give out duplicate numbers
import java.util.concurrent.atomic.AtomicInteger;


// this class is basically the brain of the whole app
	// it holds ALL the data (users, inventory, menu, transactions, orders)
	// and all the business logic (process a sale, restock, convert materials, etc.)
	// everything else (controllers, views) talks to AppSystem to get stuff done
public class AppSystem {

    // printing costs per unit -- these are operational costs, NOT inventory items
    public static final double PRINTING_COST_SHIRT = 100.0;
    public static final double PRINTING_COST_TOTE  = 100.0;
    public static final double PRINTING_COST_PIN   =   5.0;

    // sequential ID counters
	    // we increment the matching counter and format the number as a zero-padded string ID
	    // ex: USR-001, ORD-002, TXN-003, PRD-004
	    // AtomicInteger so the counter is safe even if somehow accessed from multiple threads
    private final AtomicInteger orderCounter       = new AtomicInteger(0);
    private final AtomicInteger transactionCounter = new AtomicInteger(0);
    private final AtomicInteger userCounter        = new AtomicInteger(0);
    private final AtomicInteger productCounter     = new AtomicInteger(0);

    // the currently logged-in user (null if nobody is logged in)
    private User currentUser;

    // the actual data stores
    private final Inventory          inventory;    // all items (base materials + products)
    private final Menu               menu;         // just the sellable products
    private final List<Transaction>  transactions; // cash flow log
    private final List<Order>        orders;       // completed sales orders
    private final List<User>         users;        // user accounts
    private double currentCashBalance;             // running cash balance


    // constructor 
    public AppSystem() {
        this.inventory    = new Inventory();
        this.menu         = new Menu();
        this.transactions = new ArrayList<>();
        this.orders       = new ArrayList<>();
        this.users        = new ArrayList<>();
        this.currentCashBalance = 0.0;

        // try to load everything from data/*.txt files
        PersistenceHandler ph = new PersistenceHandler(this);
        ph.loadAll();

        // detect old/stale seed data 
	        // if any base material has "Printing" as category, it's from the old broken seed format where printing was tracked as inventory
	        // we need to wipe and re-seed in that case
        boolean hasStaleData = inventory.getAllItems().stream()
                .anyMatch(i -> i instanceof BaseMaterial
                        && i.getCategory().equalsIgnoreCase("Printing"));

        if (users.isEmpty()) {
            // no users at all = first run, seed everything
            seedData();
            ph.saveAll();
        } else if (menu.getAllProducts().isEmpty() || hasStaleData) {
            // keep existing users but wipe and re-seed all products and base materials
            inventory.getAllItems().clear();
            menu.getAllProducts().clear();
            seedProducts();
            ph.saveAll();
        }

        // after loading, scan existing IDs so our counters start above the highest
        // existing ID to prevent new records from getting duplicate IDs
        syncCounters();
    }


    
    
    
//ID Counter helpers

    // this method scans all loaded data and sets each counter to the highest
    	// existing number so that any new ID we generate is guaranteed to be unique
    private void syncCounters() {

        // scan user IDs like USR-003, parse the "003" part
        for (User u : users) {
            try {
                int n = Integer.parseInt(u.getUserId().replace("USR-", ""));
                if (n > userCounter.get()) userCounter.set(n);
            } catch (NumberFormatException ignored) {} // skip IDs that don't match the format
        }

        // scan order IDs
        for (Order o : orders) {
            try {
                int n = Integer.parseInt(o.getOrderId().replace("ORD-", ""));
                if (n > orderCounter.get()) orderCounter.set(n);
            } catch (NumberFormatException ignored) {}
        }

        // scan transaction IDs
        for (Transaction t : transactions) {
            try {
                int n = Integer.parseInt(t.getTransactionId().replace("TXN-", ""));
                if (n > transactionCounter.get()) transactionCounter.set(n);
            } catch (NumberFormatException ignored) {}
        }

        // scan product IDs (only Product instances, not BaseMaterial)
        for (model.inventory.Item item : inventory.getAllItems()) {
            if (item instanceof model.menu.Product) {
                try {
                    int n = Integer.parseInt(item.getItemId().replace("PRD-", ""));
                    if (n > productCounter.get()) productCounter.set(n);
                } catch (NumberFormatException ignored) {}
            }
        }
    }

    
    
    
// these four methods each increment the matching counter and return the next formatted ID
    // incrementAndGet() atomically adds 1 and returns the new value

    public String nextProductId() {
        return String.format("PRD-%03d", productCounter.incrementAndGet());
    }

    public String nextOrderId() {
        return String.format("ORD-%03d", orderCounter.incrementAndGet());
    }

    // private because only AppSystem itself creates transaction IDs internally
    private String nextTxnId() {
        return String.format("TXN-%03d", transactionCounter.incrementAndGet());
    }

    public String nextUserId() {
        return String.format("USR-%03d", userCounter.incrementAndGet());
    }


    
    
// Authentication

    // this method checks the given username and password against all users in the list
	    // if a match is found, it sets currentUser and returns that user
	    // if no match, returns null (the controller handles showing an error to the user)
    public User login(String username, String inputPassword) {
        for (User user : users) {
            if (user.getUsername().equals(username)
                    && user.checkPassword(inputPassword)) {
                this.currentUser = user;
                return user;
            }
        }
        return null; // invalid credentials
    }

    // logout just clears the current user = no data is lost, just the session
    public void logout() { 
    	this.currentUser = null; 
    	}

    public User getCurrentUser() { 
    	return currentUser; 
    	}


    
    
// Order Processing

    // this method handles a completed sale:
    	// note: base materials are NOT deducted here -- they're deducted at convert time
    public void processOrder(Order order) {
    	 // 1. validates the order (all items available and in stock)
        if (!order.isValid()) {
            throw new IllegalArgumentException(
                    "Order is invalid. Check items and stock.");
        }

         // 2. deducts the sold quantity from each product's stock
        	// deduct stock for each product in the order
        for (OrderEntry entry : order.getOrderEntries()) {
            entry.getProduct().deductStock(entry.getQuantity());
        }

        // 3. records a SALE transaction with VAT include
        	// computeTotal() already includes 5% VAT on the subtotal
        double saleAmount = order.computeTotal();
        currentCashBalance += saleAmount; // sale = money coming IN

         // 4. saves everything to disk
        	// record the transaction
        Transaction txn = new Transaction(
                nextTxnId(),
                LocalDateTime.now(),
                TransactionType.SALE,
                saleAmount,
                "Sale – Order #" + order.getOrderId()
                        + " by " + order.getCashier().getDisplayName(),
                order.getOrderId(),   // link this transaction to the order
                currentCashBalance);

        transactions.add(txn);
        orders.add(order);
        new PersistenceHandler(this).saveAll(); // write everything to disk
    }


    
    
    
    // this method handles manager-recorded manual cash in/out
    	// used for things like unexpected expenses or cash deposits not tied to a sale
    public void addTransaction(TransactionType type, double amount, String description) {
        // cash in adds to balance, cash out subtracts
        if (type == TransactionType.MANUAL_IN)  currentCashBalance += amount;
        else                                     currentCashBalance -= amount;

        transactions.add(new Transaction(
                nextTxnId(), LocalDateTime.now(), type,
                amount, description, null, currentCashBalance));

        // only save transactions here since inventory and menu didn't change
        new PersistenceHandler(this).saveTransactions();
    }

    
    

    // restockBaseMaterial adds stock to a base material and records the purchase cost as cash out
    // buying more plain shirts/pins/totes costs money, so it's automatically a cash-out transaction
    public void restockBaseMaterial(BaseMaterial material, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");

        double cost = material.getUnitCost() * quantity; // total cost = unit cost × qty
        material.addStock(quantity);       // increase the stock count
        currentCashBalance -= cost;        // money going OUT to buy materials

        transactions.add(new Transaction(
                nextTxnId(),
                LocalDateTime.now(),
                TransactionType.RESTOCK,
                cost,
                "Restock: " + quantity + "× " + material.getName()
                        + " @ ₱" + String.format("%.2f", material.getUnitCost()) + " each",
                null,             // no order ID since this isn't a sale
                currentCashBalance));

        new PersistenceHandler(this).saveAll();
    }


    // this method takes base materials and turns them into finished products
	    // e.g. 1 plain white shirt (S) + printing → 1 Abstraction Tee (S)
	    // it checks stock first, then deducts materials, adds product stock,
	    // and records the total cost (materials + printing) as a CONVERSION cash-out
    public void convertMaterialsToProduct(Product product, int quantity) {

        // check all required materials have enough stock before changing anything
        for (MaterialRequirement req : product.getMaterialsNeeded()) {
            int needed = req.getRequiredQuantity() * quantity;
            if (req.getBaseMaterial().getStockQuantity() < needed) {
                throw new IllegalArgumentException(
                        "Not enough " + req.getBaseMaterial().getName()
                        + ". Need " + needed
                        + ", have " + req.getBaseMaterial().getStockQuantity() + ".");
            }
        }

        // deduct each required material from inventory and tally the material cost
        double materialCost = 0.0;
        for (MaterialRequirement req : product.getMaterialsNeeded()) {
            int needed = req.getRequiredQuantity() * quantity;
            materialCost += req.getBaseMaterial().getUnitCost() * needed;
            req.getBaseMaterial().deductStock(needed);
        }

        // add the printing cost (not from inventory -- it's a fixed operational expense)
        double printingCost = getPrintingCost(product.getProductType()) * quantity;
        double totalCost    = materialCost + printingCost;

        product.addStock(quantity);        // the product is now ready to sell
        currentCashBalance -= totalCost;   // money going OUT for production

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


    
    
    //this method returns the fixed per-unit printing cost for a given product type
    	// used in convertMaterialsToProduct above
    public double getPrintingCost(ProductType type) {
        switch (type) {
            case SHIRT:    return PRINTING_COST_SHIRT; // ₱100 per shirt
            case TOTE_BAG: return PRINTING_COST_TOTE;  // ₱100 per tote
            case PIN:      return PRINTING_COST_PIN;   // ₱5 per pin
            default:       return 0.0;
        }
    }


    
    
    
// User Management

    // this method adds a new cashier to the users list and immediately saves
    public void addCashier(Cashier cashier) {
        users.add(cashier);
        new PersistenceHandler(this).saveUsers();
    }

    
    
    // this method removes a user by ID (removeIf traverses the list and removes elements where the condition (userId matches) is true)
    public boolean removeUser(String userId) {
        boolean removed = users.removeIf(u -> u.getUserId().equals(userId));
        if (removed) new PersistenceHandler(this).saveUsers();
        return removed;
    }


    
    
// Getters Methods

    public Inventory getInventory(){ 
    	return inventory; 
    }
    
    
    public Menu getMenu(){ 
    	return menu;
    }
    
    
    public List<Transaction> getTransactions(){ 
    	return transactions;
    }
    
    public List<Order> getOrders(){ 
    	return orders;
    }
    
    public double getCurrentBalance(){ 
    	return currentCashBalance;
    }
    
    public List<User> getUsers(){ 
    	return users;
    }

    
    
    
    
    // this setter is only called by PersistenceHandler when it finishes loading transactions
    	// the last transaction's running balance becomes the current cash balance
    public void setCurrentCashBalance(double balance) { 
    	this.currentCashBalance = balance;
    }


    
    
// Statistics (used by dashboards)

    // this method gets the total number of ALL recorded transactions regardless of type
    	// used on the manager dashboard "Total Transactions" card
    public long getTotalTransactionCount() {
        return transactions.size();
    }

    
    
    // this method returns count of SALE-type transactions only (doesn't include restocks/conversions)
    public long getTotalSalesCount() {
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.SALE)
                .count();
    }

    
    
    // this method returns the sum of all sale amounts
    	// .stream() turns the list into a stream so we can filter and map over it
    public double getTotalSalesRevenue() {
        return transactions.stream()
                .filter(t -> t.getType() == TransactionType.SALE)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }


    
    
// Seed Data

    // this method is called only on first run (no txt files yet)
    	// it creates the default manager + cashier accounts and calls seedProducts()
    private void seedData() {
        users.clear();
        userCounter.set(0); // reset counter so IDs start from USR-001

        users.add(new Manager(nextUserId(), "manager", "manager123", "Admin Manager"));
        users.add(new Cashier(nextUserId(), "cashier", "cashier123", "Juan Dela Cruz"));

        inventory.getAllItems().clear();
        menu.getAllProducts().clear();
        seedProducts();
    }


    
    // this method creates all base materials and products
	    // shirt color mapping:
	    //   white  = Abstraction designs
	    //   black  = Encapsulation designs
	    //   orange = Inheritance designs
   
    // each size-color combo is a separate base material so that converting
    // a Small White Shirt only affects that specific material's stock
    private void seedProducts() {

        // plain shirts -- 3 sizes × 3 colors = 9 base materials
        BaseMaterial swS = mat("MAT-S01","Plain White Shirt (S)", "Shirt","Plain small white t-shirt",  100.0,20,"piece");
        BaseMaterial swM = mat("MAT-S02","Plain White Shirt (M)", "Shirt","Plain medium white t-shirt", 100.0,20,"piece");
        BaseMaterial swL = mat("MAT-S03","Plain White Shirt (L)", "Shirt","Plain large white t-shirt",  100.0,20,"piece");
        BaseMaterial sbS = mat("MAT-S04","Plain Black Shirt (S)", "Shirt","Plain small black t-shirt",  100.0,20,"piece");
        BaseMaterial sbM = mat("MAT-S05","Plain Black Shirt (M)", "Shirt","Plain medium black t-shirt", 100.0,20,"piece");
        BaseMaterial sbL = mat("MAT-S06","Plain Black Shirt (L)", "Shirt","Plain large black t-shirt",  100.0,20,"piece");
        BaseMaterial soS = mat("MAT-S07","Plain Orange Shirt (S)","Shirt","Plain small orange t-shirt",  100.0,20,"piece");
        BaseMaterial soM = mat("MAT-S08","Plain Orange Shirt (M)","Shirt","Plain medium orange t-shirt", 100.0,20,"piece");
        BaseMaterial soL = mat("MAT-S09","Plain Orange Shirt (L)","Shirt","Plain large orange t-shirt",  100.0,20,"piece");

        // plain tote bags -- 1 size, 3 colors
        BaseMaterial twW = mat("MAT-T01","Plain White Tote Bag", "Tote","Plain white canvas tote bag",  71.0,20,"piece");
        BaseMaterial twB = mat("MAT-T02","Plain Black Tote Bag", "Tote","Plain black canvas tote bag",  71.0,20,"piece");
        BaseMaterial twO = mat("MAT-T03","Plain Orange Tote Bag","Tote","Plain orange canvas tote bag", 71.0,20,"piece");

        // plain pins -- 1 size, 3 colors
        BaseMaterial pwW = mat("MAT-P01","Plain White Pin", "Pin","Plain white button pin base",  8.0,50,"piece");
        BaseMaterial pwB = mat("MAT-P02","Plain Black Pin", "Pin","Plain black button pin base",  8.0,50,"piece");
        BaseMaterial pwO = mat("MAT-P03","Plain Orange Pin","Pin","Plain orange button pin base", 8.0,50,"piece");

        // add all base materials to inventory
        for (BaseMaterial m : new BaseMaterial[]{
                swS,swM,swL, sbS,sbM,sbL, soS,soM,soL,
                twW,twB,twO, pwW,pwB,pwO}) {
            inventory.addItem(m);
        }

        // profit percentages are set so computeSellingPrice() matches the actual retail price:
	        //   Tee:  ₱100 base → ₱350 sell → profit = 250%
	        //   Tote: ₱71  base → ₱200 sell → profit ≈ 182%
	        //   Pin:  ₱8   base → ₱25  sell → profit ≈ 213%
        // printing cost is NOT a material requirement -- it's added automatically in convertMaterialsToProduct

        int c = 1; // product counter -- passed into add helpers and returned incremented

        // Abstraction products (white)
        c = addShirt(c, "Abstraction Tee (S)", "Abstraction", "abstractiontee", ItemSize.SMALL,  swS);
        c = addShirt(c, "Abstraction Tee (M)", "Abstraction", "abstractiontee", ItemSize.MEDIUM, swM);
        c = addShirt(c, "Abstraction Tee (L)", "Abstraction", "abstractiontee", ItemSize.LARGE,  swL);
        c = addTote (c, "Abstraction Tote",    "Abstraction", "abstractiontote", twW);
        c = addPin  (c, "Abstraction Pin",     "Abstraction", "abstractionpin",  pwW);

        // Encapsulation products (black)
        c = addShirt(c, "Encapsulation Tee (S)", "Encapsulation", "encaptee", ItemSize.SMALL,  sbS);
        c = addShirt(c, "Encapsulation Tee (M)", "Encapsulation", "encaptee", ItemSize.MEDIUM, sbM);
        c = addShirt(c, "Encapsulation Tee (L)", "Encapsulation", "encaptee", ItemSize.LARGE,  sbL);
        c = addTote (c, "Encapsulation Tote",    "Encapsulation", "encaptote", twB);
        c = addPin  (c, "Encapsulation Pin",     "Encapsulation", "encappin",  pwB);

        // Inheritance products (orange)
        c = addShirt(c, "Inheritance Tee (S)", "Inheritance", "inheritancetee2", ItemSize.SMALL,  soS);
        c = addShirt(c, "Inheritance Tee (M)", "Inheritance", "inheritancetee2", ItemSize.MEDIUM, soM);
        c = addShirt(c, "Inheritance Tee (L)", "Inheritance", "inheritancetee2", ItemSize.LARGE,  soL);
        c = addTote (c, "Inheritance Tote",    "Inheritance", "inheritancetote", twO);
              addPin(c, "Inheritance Pin",     "Inheritance", "inheritancepin",  pwO);
        // last call doesn't need the return value since there are no more products after this
    }


    
    
    
    
//Seed helper methods

    // this method is just a shortcut so we don't have to write "new BaseMaterial(...)" 15 times
    private BaseMaterial mat(String id, String name, String cat, String desc,
                              double cost, int qty, String unit) {
        return new BaseMaterial(id, name, cat, desc, cost, qty, unit);
    }

    
    
    
    // this method creates a shirt product, links it to the given base material,
    	// adds it to both the menu and inventory, then returns counter+1
    private int addShirt(int counter, String name, String theme, String imgBase,
                          ItemSize size, BaseMaterial mat) {
        String id = String.format("PRD-%03d", counter);
        Product p = new Product(id, name, "Tee",
                theme + " themed t-shirt (" + size.name().toLowerCase() + ")",
                5, theme, ProductType.SHIRT, size,
                "src/assets/images/" + imgBase + ".png", true, 250.0);
        p.addMaterialRequirement(new MaterialRequirement(mat, 1)); // requires 1 plain shirt
        menu.addMenuItem(p);
        inventory.addItem(p);
        return counter + 1;
    }

    
    
    
    // this method creates a tote bag product (no size variant)
    private int addTote(int counter, String name, String theme, String imgBase, BaseMaterial mat) {
        String id = String.format("PRD-%03d", counter);
        Product p = new Product(id, name, "Tote",
                theme + " themed tote bag",
                5, theme, ProductType.TOTE_BAG, ItemSize.N_A,
                "src/assets/images/" + imgBase + ".png", true, 182.0);
        p.addMaterialRequirement(new MaterialRequirement(mat, 1)); // requires 1 plain tote
        menu.addMenuItem(p);
        inventory.addItem(p);
        return counter + 1;
    }

    
    
    
    // this method creates a pin product (no size variant)
    private int addPin(int counter, String name, String theme, String imgBase, BaseMaterial mat) {
        String id = String.format("PRD-%03d", counter);
        Product p = new Product(id, name, "Pin",
                theme + " themed button pin",
                10, theme, ProductType.PIN, ItemSize.N_A,
                "src/assets/images/" + imgBase + ".png", true, 213.0);
        p.addMaterialRequirement(new MaterialRequirement(mat, 1)); // requires 1 plain pin
        menu.addMenuItem(p);
        inventory.addItem(p);
        return counter + 1;
    }
}

// Reference: https://docs.oracle.com/javase/8/docs/api/java/util/concurrent/atomic/AtomicInteger.html
// Reference: https://docs.oracle.com/javase/8/docs/api/java/util/concurrent/atomic/AtomicInteger.html#incrementAndGet--
// Reference: https://docs.oracle.com/javase/8/docs/api/java/util/Collection.html#removeIf-java.util.function.Predicate-
// Reference: https://docs.oracle.com/javase/8/docs/api/java/util/stream/Stream.html
