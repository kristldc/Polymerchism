package util;

import model.inventory.BaseMaterial;
import model.inventory.Item;
import model.inventory.MaterialRequirement;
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

import java.io.*;
import java.net.URISyntaxException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/*
 * Saves and loads all app data to/from plain text files in the data/ folder.
 *
 * Each data type (users, inventory, menu, orders, transactions) gets its own .txt file.
 * Every file uses pipe characters ( | ) to separate fields, one record per line.
 * Lines that start with '#' are comments, written as headers so the files
 * are human-readable, and skipped automatically when loading.
 *
 * Reading -> readRows() opens the file with a BufferedReader, skips blank/comment lines,
 *             splits each line on '|', and returns a list of String arrays.
 * Writing -> writer() opens the file with a PrintWriter (backed by a BufferedWriter)
 *             and overwrites the file from scratch on every save.
 */
public class PersistenceHandler {
    private static final DateTimeFormatter DT_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final AppSystem system; //access to all memory data

    //absolute paths to each data file
    private final String USERS_FILE;
    private final String INVENTORY_FILE;
    private final String MENU_FILE;
    private final String ORDERS_FILE;
    private final String ENTRIES_FILE;
    private final String TXNS_FILE;

    /**
     * CONSTRUCTOR
     */
    public PersistenceHandler(AppSystem system) {
        this.system = system;
        String dir  = resolveDataDir(); //figures out where the data/ folder should live
        USERS_FILE = dir + "users.txt";
        INVENTORY_FILE = dir + "inventory.txt";
        MENU_FILE = dir + "menu.txt";
        ORDERS_FILE = dir + "orders.txt";
        ENTRIES_FILE = dir + "order_entries.txt";
        TXNS_FILE = dir + "transactions.txt";
        ensureDataDir(dir); //creates the data/ folder if it doesn't exist yet
    }

    //SAVE/LOAD ALL
    public void saveAll() {
        saveUsers();
        saveInventory();
        saveMenu();
        saveOrders();
        saveTransactions();
    }

    //returns true if every file loaded successfully with some data, false if no files yet
    public boolean loadAll() {
        boolean ok = loadUsers();
        ok &= loadInventory();
        ok &= loadMenu();
        ok &= loadTransactions(); //must load before orders so the cash balance is restored first
        ok &= loadOrders();
        return ok;
    }

    //USERS SAVE/LOAD
    //file format: userId|username|password|displayName|role
    public void saveUsers() {
        try (PrintWriter pw = writer(USERS_FILE)) { //used PrintWriter for ease of formatting 
            pw.println("# userId|username|password|displayName|role"); //comment in file for readability
            for (User u : system.getUsers()) //writes all users in system as string in file
                pw.printf("%s|%s|%s|%s|%s%n",
                        u.getUserId(), u.getUsername(), u.getPassword(),
                        u.getDisplayName(), u.getRole().name());
        } catch (IOException e) {
            saveError("users", e); //prints system warning
        }
    }

    public boolean loadUsers() {
        List<String[]> rows = readRows(USERS_FILE);
        if (rows == null) return false; //file doesn't exist yet

        system.getUsers().clear(); //wipe current list before reloading

        for (String[] r : rows) {
            if (r.length < 5) continue; //skip any malformed lines
            //r[4] is the role, create right subclass based on it
            User u = r[4].trim().equals("MANAGER")
                    ? new Manager(r[0], r[1], r[2], r[3])
                    : new Cashier(r[0], r[1], r[2], r[3]);
            system.getUsers().add(u);
        }
        return !system.getUsers().isEmpty(); //returns true if at least one user was loaded, otherwise false
    }

    //INVENTORY SAVE/LOAD
    //only base materials saved/loaded
    //file format: itemId|BASE|name|category|description|unitCost|stockQuantity|unit
    //BASE distinguishes base materials from products
    public void saveInventory() {
        try (PrintWriter pw = writer(INVENTORY_FILE)) { //used PrintWriter for ease of formatting 
            pw.println("# itemId|BASE|name|category|description|unitCost|stockQuantity|unit"); 
            for (Item item : system.getInventory().getAllItems()) {
                if (!(item instanceof BaseMaterial)) continue; //skip products, they r saved in menu.txt
                BaseMaterial m = (BaseMaterial) item;
                pw.printf("%s|BASE|%s|%s|%s|%.2f|%d|%s%n",
                        m.getItemId(), m.getName(), m.getCategory(),
                        m.getItemDescription(), m.getUnitCost(),
                        m.getStockQuantity(), m.getUnit());
            }
        } catch (IOException e) {
            saveError("inventory", e); //prints system warning
        }
    }

    public boolean loadInventory() {
        List<String[]> rows = readRows(INVENTORY_FILE);
        if (rows == null) return false; //file doesn't exist yet

        //removes existing base materials so no duplicates after reload
        ArrayList<Item> items = system.getInventory().getAllItems();
        Iterator<Item> iterator = items.iterator();
        
        while(iterator.hasNext()) {
        	Item i = iterator.next();
        	
        	if(i instanceof BaseMaterial) {
        		iterator.remove();
        	}
        }
        
        for (String[] r : rows) {
            if (r.length < 8 || !r[1].equals("BASE")) continue; //skip malformed and rows without the BASE tag
            try {
                system.getInventory().addItem(new BaseMaterial(
                        r[0], r[2], r[3], r[4],
                        Double.parseDouble(r[5]),
                        Integer.parseInt(r[6]),    
                        r[7]));                    
            } catch (NumberFormatException e) {
                skipRow("inventory", r); //log and skip rows with bad numbers
            }
        }
        
        return true;
    }

    //MENU SAVE/LOAD
    //products saved/loaded
    //file format: productId|name|category|description|stockQty|theme|productType|size
    				//|imagePath|isAvailable|profitPct|mat1Id:qty,mat2Id:qty,...
    public void saveMenu() {
        try (PrintWriter pw = writer(MENU_FILE)) { //used PrintWriter for ease of formatting
            pw.println("# productId|name|category|description|stockQty|theme|productType|size"
                     + "|imagePath|isAvailable|profitPct|mat1Id:qty,...");
            for (Product p : system.getMenu().getAllProducts())
                pw.printf("%s|%s|%s|%s|%d|%s|%s|%s|%s|%b|%.1f|%s%n",
                        p.getItemId(), p.getName(), p.getCategory(), p.getItemDescription(),
                        p.getStockQuantity(), p.getTheme(),
                        p.getProductType().name(), p.getSize().name(),
                        p.getImagePath(), p.isAvailable(), p.getProfitPercentage(),
                        buildMaterialsString(p)); //serialize material reqs
        } catch (IOException e) {
            saveError("menu", e); //prints system warning
        }
    }

    public boolean loadMenu() {
        List<String[]> rows = readRows(MENU_FILE);
        if (rows == null) return false; //file doesn't exist yet

        system.getMenu().getAllProducts().clear(); //clear menu before reloading

        //removes existing products in inventory
        ArrayList<Item> items = system.getInventory().getAllItems();
        Iterator<Item> iterator = items.iterator();
        
        while(iterator.hasNext()) {
        	Item i = iterator.next();
        	
        	if(i instanceof Product) {
        		iterator.remove();
        	}
        }
        
        for (String[] r : rows) {
            if (r.length < 12) continue; //skip any malformed lines
            try {
                Product prod = new Product(
                        r[0], r[1], r[2], r[3],
                        Integer.parseInt(r[4]),         
                        r[5],                           
                        ProductType.valueOf(r[6]),      
                        ItemSize.valueOf(r[7]),         
                        r[8],                           
                        Boolean.parseBoolean(r[9]),     
                        Double.parseDouble(r[10]));     
                wireMaterials(prod, r[11]); //attach parsed material requirements
                system.getMenu().addMenuItem(prod); //add to menu
                system.getInventory().addItem(prod); //add to inventory
            } catch (Exception e) {
                skipRow("menu", r); 
            }
        }
        return !system.getMenu().getAllProducts().isEmpty(); //returns true if at least one user was loaded, otherwise false
    }

    //TRANSACTIONS SAVE/LOAD
    //file format: txnId|timestamp|type|amount|description|orderId|runningBalance
    //runningBalance is the cumulative cash balance after the transaction
    //last line's balance restored as current cash balance on load
    public void saveTransactions() {
        try (PrintWriter pw = writer(TXNS_FILE)) { //used PrintWriter for ease of formatting
            pw.println("# txnId|timestamp|type|amount|description|orderId|runningBalance");
            for (Transaction t : system.getTransactions())
                pw.printf("%s|%s|%s|%.2f|%s|%s|%.2f%n",
                        t.getTransactionId(),
                        t.getTimestamp().format(DT_FMT),
                        t.getType().name(),
                        t.getAmount(),
                        t.getDescription().replace("|", "/"), //pipe chars in descriptions would break parsing
                        t.getOrderId() == null ? "null" : t.getOrderId(),
                        t.getRunningBalance());
        } catch (IOException e) {
            saveError("transactions", e); //prints system warning
        }
    }

    public boolean loadTransactions() {
        List<String[]> rows = readRows(TXNS_FILE);
        if (rows == null) return true; //no file ok, just means no transaction history

        system.getTransactions().clear();
        double lastBalance = 0;

        for (String[] r : rows) {
            if (r.length < 7) continue;
            try {
                Transaction t = new Transaction(
                        r[0],
                        LocalDateTime.parse(r[1], DT_FMT),
                        TransactionType.valueOf(r[2]),
                        Double.parseDouble(r[3]),
                        r[4],                    
                        r[5].equals("null") ? null : r[5],
                        Double.parseDouble(r[6])); 
                system.getTransactions().add(t);
                lastBalance = t.getRunningBalance(); //keep updating so we end up with the final balance
            } catch (Exception e) {
                skipRow("transaction", r);
            }
        }
        
        //restore cash balance to lastBalance
        system.setCurrentCashBalance(lastBalance);
        return true;
    }

    //ORDERS SAVE/LOAD
    //orders store across 2 file: orders.txt and order_entries.txt
    //orders.txt file format: orderId|timestamp|cashierUserId|totalAmount|amountTendered|changeGiven
    	//one line per order
    //order_entries.txt file format: orderId|productId|quantity|unitPrice
    	//one line per product inside an order
    //linked by orderId. loading has two passes: 
    	//(1) read orders.txt and builds order object for each row 
    	//(2) read order_entries.txt and attaches each entry to its parent Order
    public void saveOrders() {
        try (PrintWriter pw = writer(ORDERS_FILE)) { //used PrintWriter for ease of formatting
            pw.println("# orderId|timestamp|cashierUserId|totalAmount|amountTendered|changeGiven");
            for (Order o : system.getOrders())
                pw.printf("%s|%s|%s|%.2f|%.2f|%.2f%n",
                        o.getOrderId(), o.getTimestamp().format(DT_FMT),
                        o.getCashier().getUserId(), o.computeTotal(),
                        o.getAmountTendered(), o.getChangeGiven());
        } catch (IOException e) {
            saveError("orders", e); //prints system warning
        }

        try (PrintWriter pw = writer(ENTRIES_FILE)) { //write individual line items for every order
            pw.println("# orderId|productId|quantity|unitPrice");
            for (Order o : system.getOrders())
                for (OrderEntry e : o.getOrderEntries())
                    pw.printf("%s|%s|%d|%.2f%n",
                            o.getOrderId(), e.getProduct().getItemId(),
                            e.getQuantity(), e.getUnitPrice());
        } catch (IOException e) {
            saveError("order entries", e); //prints system warning
        }
    }

    public boolean loadOrders() {
        List<String[]> headerRows = readRows(ORDERS_FILE);
        if (headerRows == null) return true; //no file ok, just means no orders

        //orderMap used for easier Order lookup with its ID when attaching line items in pass 2
        Map<String, Order>  orderMap  = new LinkedHashMap<>(); //LinkedHashMap preserves insertion order
        //tenderMap holds amountTendered separately because order needs entries before it accepts tender
        Map<String, Double> tenderMap = new HashMap<>();

        //pass 1: build Order containers from orders.txt (no line items yet)
        for (String[] r : headerRows) {
            if (r.length < 6) continue; //skip malformed lines
            try {
                String orderId = r[0];
                orderMap.put(orderId, new Order(orderId, LocalDateTime.parse(r[1], DT_FMT), findCashier(r[2])));
                tenderMap.put(orderId, Double.parseDouble(r[4])); //save tender for later
            } catch (Exception e) {
                skipRow("order", r);
            }
        }

        //pass 2: attach line items from order_entries.txt to their parent orders
        List<String[]> entryRows = readRows(ENTRIES_FILE);
        if (entryRows != null) {
            for (String[] r : entryRows) {
                if (r.length < 4) continue; //skip malformed lines
                try {
                    Order order = orderMap.get(r[0]); //find the parent order by orderId
                    if (order == null) continue; //skip orphan entry, parent order wasn't saved correctly
                    Item item = system.getInventory().findById(r[1]);
                    if (item instanceof Product)
                        order.addEntry(new OrderEntry((Product) item,
                                Integer.parseInt(r[2]),    
                                Double.parseDouble(r[3]))); 
                } catch (Exception e) {
                    skipRow("order entry", r);
                }
            }
        }

        //after attaching entries, tender can be set
        //order can be put to the system 
        system.getOrders().clear();
        
        for (Order order : orderMap.values()) {
            Double tendered = tenderMap.get(order.getOrderId());
            if (tendered != null && !order.getOrderEntries().isEmpty()) { //tendered shouldn't be nut and order entries shouldn't be empty
                try { order.setAmountTendered(tendered); } catch (Exception ignored) {} //if error occurs catch it with ignore Exception
            }
            system.getOrders().add(order); //add order
        }
        
        return true; //return true success in loading
    }

    //PRIVATE HELPERS

    //looks up cashier by user ID. if user was deleted since order was placed,
    //placeholder cashier is returned
    private Cashier findCashier(String userId) {
        for (User u : system.getUsers()) {
        	if (u.getUserId().equals(userId) && u instanceof Cashier)
                return (Cashier) u;
        }
          
        return new Cashier(userId, "deleted", "", "(Deleted User)");
    }

    //converts product's material reqs into the "matId:qty,matId:qty,..." string
    private String buildMaterialsString(Product p) {
        StringBuilder sb = new StringBuilder();
        for (MaterialRequirement r : p.getMaterialsNeeded()) {
            if (sb.length() > 0) sb.append(",");
            sb.append(r.getBaseMaterial().getItemId()).append(":").append(r.getRequiredQuantity());
        }
        return sb.toString();
    }

    //parses the "matId:qty,..." string from menu.txt and attaches each material requirement to the product
    //called right after a product is constructed during load
    private void wireMaterials(Product prod, String matsField) {
        if (matsField.isBlank()) return; //product has no material requirements
        for (String entry : matsField.split(",")) {
            String[] parts = entry.split(":");
            if (parts.length != 2) continue; //skip malformed entries
            Item mat = system.getInventory().findById(parts[0]);
            if (mat instanceof BaseMaterial)
                prod.addMaterialRequirement(new MaterialRequirement(
                        (BaseMaterial) mat, Integer.parseInt(parts[1])));
        }
    }

    //determines where the data/ folder should be.
    //when running from an IDE the working directory is the project root, so "data/" works directly
    //when running from a compiled JAR inside a bin/ folder, we step up one level to find the root
    private String resolveDataDir() {
        File cwd = new File("data"); //reference to data folder in current working directory
        
        //if data folder exists or if we aren't currently inside bin we assume cwd is correct project root
        if (cwd.exists() || !new File("data").getAbsoluteFile().getParentFile().getName().equals("bin"))
            return "data" + File.separator;
        
        //code goes here if no local "data" folder was found AND we are likely executing from bin directory
        try {
        	//finds exact physical path of .class file or .jar file currently executing
            Path jar = Paths.get(PersistenceHandler.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            
            //gets folder containing program
            Path root = jar.getParent();
            
            //if folder containing program is bin folder, move up one level to be in project root (ensures data/ and bin/ are siblings)
            if (root.getFileName().toString().equalsIgnoreCase("bin"))
                root = root.getParent();
            //creates absolute path to data folder based on calculated root
            return root.resolve("data").toString() + File.separator;
        } catch (URISyntaxException e) {
            return "data" + File.separator; //fallback: use whatever the current working directory is
        }
    }

    //creates the data/ directory if it doesn't already exist
    //runs in the constructor so the folder is always ready before any save is attempted.
    private void ensureDataDir(String dir) {
        try {
            Files.createDirectories(Paths.get(dir));
        } catch (IOException e) {
            System.err.println("[PersistenceHandler] Cannot create data dir: " + e.getMessage());
        }
    }

    //opens a file for writing
    //'false' on FileWriter means overwrite (not append) so every save rewrites the file from scratch
    //BufferedWriter reduces disk I/O by batching writes instead of flushing on every character
    private PrintWriter writer(String path) throws IOException {
        File f = new File(path).getAbsoluteFile();
        f.getParentFile().mkdirs();
        return new PrintWriter(new BufferedWriter(new FileWriter(f, false)));
    }

    //reads a file line by line, skips blank lines and comment lines (starting with '#'),
    //and splits each valid line on '|' into a String array
    //returns null if the file doesn't exist (caller treats null as "no data yet")
    private ArrayList<String[]> readRows(String path) {
        File f = new File(path).getAbsoluteFile();
        if (!f.exists()) return null;
        
        ArrayList<String[]> rows = new ArrayList<>();
        
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue; //skip headers and blank lines
                rows.add(line.split("\\|", -1)); //-1 keeps trailing empty fields (e.g. empty materials column)
            }
        } catch (IOException e) {
            System.err.println("[PersistenceHandler] Error reading '" + path + "': " + e.getMessage());
            return null;
        }
        
        return rows;
    }

    //logs a save failure without crashing the app
    //data stays in memory even if the file write fails
    private void saveError(String what, IOException e) {
        System.err.println("[PersistenceHandler] Failed to save " + what + ": " + e.getMessage());
    }

    //logs a skipped row during load
    //bad data is ignored rather than crashing the whole load
    private void skipRow(String what, String[] row) {
        System.err.println("[PersistenceHandler] Skipping bad " + what + " row: " + Arrays.toString(row));
    }
}
