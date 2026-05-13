package model.persistence;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import model.inventory.BaseMaterial;
import model.inventory.Inventory;
import model.inventory.Item;
import model.inventory.ItemSize;
import model.menu.MaterialRequirement;
import model.menu.Menu;
import model.menu.Product;
import model.menu.ProductType;
import model.sales.Order;
import model.sales.OrderEntry;
import model.sales.Transaction;
import model.sales.TransactionType;
import model.system.RetailSystem;
import model.user.Cashier;
import model.user.Manager;
import model.user.User;
import model.user.UserRole;

public class PersistenceHandler {
	private static final String DATA_DIR = "data/";
	private static final String USERS_FILE = "users.txt";
	private static final String INVENTORY_FILE = "inventory.txt";
	private static final String MENU_FILE = "menu.txt";
	private static final String MENU_INGREDIENTS_FILE = "menu_ingredients.txt";
	private static final String ORDERS_FILE = "orders.txt";
	private static final String ORDER_ENTRIES_FILE = "order_entries.txt";
	private static final String TRANSACTIONS_FILE = "transactions.txt";
	
	private static final String SEPARATOR = "|";
	private static final String COMMENT = "#";
	private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

	public PersistenceHandler() {
		this.initDataDirectory();
	}
	
	private void initDataDirectory() {
		new File(DATA_DIR).mkdirs();
		String[] files = {USERS_FILE, INVENTORY_FILE, MENU_FILE, MENU_INGREDIENTS_FILE, ORDERS_FILE, ORDER_ENTRIES_FILE, TRANSACTIONS_FILE};
		for(String path: files) {
			File f = new File(path);
			if(!f.exists()) {
				try {
					f.createNewFile();
				}
				catch(IOException e) {
					System.out.println("Could not create file: " + path);
				}
			}
		}
	}
	
	public void loadAll(RetailSystem system) {
		system.setUsers(loadUsers());
		loadInventory(system.getInventory());
		loadMenuIngredients(system.getInventory(), system.getMenu());
		system.setTransactions(loadTransactions());
		system.setOrders(loadOrders(system.getInventory()));
		
		ArrayList<Transaction> txns = system.getTransactions();
		if(!txns.isEmpty()) {
			system.getInventory().setTotalBalance(txns.get(txns.size() - 1).getRunningTotal());
		}
		
		ArrayList<Order> orders = system.getOrders();
		if(!orders.isEmpty()) {
			Order.setCounter(orders.get(orders.size() - 1).getOrderId() + 1);
		}
		
		System.out.println("All data loaded.");
	}
	
	//ORDERS
    public ArrayList<Order> loadOrders(Inventory inventory) {
		ArrayList<Order> orders = new ArrayList<>();
		
		try(BufferedReader reader = new BufferedReader(new FileReader(ORDERS_FILE))) {
        	String line;
        	while((line = reader.readLine()) != null) {
        		if(line.startsWith(COMMENT) || line.isBlank()) {
        			continue;
        		}
        		String[] parts = line.split("\\" + SEPARATOR);
        		if(parts.length < 6) {
        			continue;
        		}
        		
        		Order order = new Order(parts[2]); //cashier username
        		order.setOrderId(Integer.parseInt(parts[0]));
        		order.setDate(LocalDateTime.parse(parts[1], DATE_FORMAT));
        		order.setAmountTendered(Double.parseDouble(parts[4]));
        		order.setChangeGiven(Double.parseDouble(parts[5]));
        		orders.add(order);
        	}
        }
    	catch(IOException e) {
    		System.out.println("Could not load orders: " + e.getMessage());
    	}
		
		try(BufferedReader reader = new BufferedReader(new FileReader(ORDER_ENTRIES_FILE))) {
        	String line;
        	while((line = reader.readLine()) != null) {
        		if(line.startsWith(COMMENT) || line.isBlank()) {
        			continue;
        		}
        		String[] parts = line.split("\\" + SEPARATOR);
        		if(parts.length < 4) {
        			continue;
        		}
        		
        		int orderId = Integer.parseInt(parts[0]);
        		String productId = parts[1];
        		int qty = Integer.parseInt(parts[2]);
        		double priceAtSale = Double.parseDouble(parts[3]);
        		
        		Item productItem = inventory.findById(productId);
        		if(!(productItem instanceof Product)) {
        			continue;
        		}
        		
        		OrderEntry entry = new OrderEntry((Product) productItem, qty);
        		entry.setUnitPriceAtSale(priceAtSale);
        		
        		//attach to matching order
        		for(Order order: orders) {
        			if(order.getOrderId() == orderId) {
        				order.getOrderEntries().add(entry);
        				order.computeTotal();
        				break;
        			}
        		}
        	}
        }
    	catch(IOException e) {
    		System.out.println("Could not load order entries: " + e.getMessage());
    	}
		
    	return orders;
	}
    
  	public void saveOrders(ArrayList<Order> orders) {
  		//save order headers
  		try(BufferedWriter writer = new BufferedWriter(new FileWriter(ORDERS_FILE))) {
          	writer.write("# orderId|date|cashierUsername|total|tenderd|change");
          	writer.newLine();
          	
          	for(Order order: orders) {
          		writer.write(order.getOrderId() + SEPARATOR +
          						order.getDate().format(DATE_FORMAT) + SEPARATOR +
          						order.getCashierName() + SEPARATOR +
          						String.format("%.2f", order.getOrderTotal()) + SEPARATOR +
          						String.format("%.2f", order.getAmountTendered()) + SEPARATOR +
          						String.format("%.2f", order.getChangeGiven()));
          		
          		writer.newLine();
          	}
        }
      	catch(IOException e) {
      		System.out.println("Could not save orders: " + e.getMessage());
      	}
  		
  		//save order entries
  		try(BufferedWriter writer = new BufferedWriter(new FileWriter(ORDER_ENTRIES_FILE))) {
          	writer.write("# orderId|productId|qty|unitPriceAtSale");
          	writer.newLine();
          	
          	for(Order order: orders) {
          		for(OrderEntry entry: order.getOrderEntries()) {
          			writer.write(order.getOrderId() + SEPARATOR +
      						entry.getProduct().getItemId() + SEPARATOR +
      						entry.getQuantity() + SEPARATOR +
      						String.format("%.2f", entry.getUnitPriceAtSale()));
          			writer.newLine();
          		}
          	}
        }
      	catch(IOException e) {
      		System.out.println("Could not save order entries: " + e.getMessage());
      	}
  	}

    //TRANSACTIONS
	public ArrayList<Transaction> loadTransactions() {
		ArrayList<Transaction> list = new ArrayList<>();
        try(BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
        	String line;
        	while((line = reader.readLine()) != null) {
        		if(line.startsWith(COMMENT) || line.isBlank()) {
        			continue;
        		}
        		String[] parts = line.split("\\" + SEPARATOR);
        		if(parts.length < 8) {
        			continue;
        		}
        		
        		Transaction t = new Transaction(TransactionType.valueOf(parts[3]), UserRole.valueOf(parts[3]), parts[4], Double.parseDouble(parts[5]), Double.parseDouble(parts[6]), Double.parseDouble(parts[7]));
        		list.add(t);
        	}
        }
    	catch(IOException e) {
    		System.out.println("Could not transactions: " + e.getMessage());
    	}
    	return list;
	}
	
	//APPEND ONLY, not overwritten
	public void saveTransactions(ArrayList<Transaction> transactions) {
		int existingCount = countLines(TRANSACTIONS_FILE);
		
		try(BufferedWriter writer = new BufferedWriter(new FileWriter(TRANSACTIONS_FILE, true))) {
        	if(existingCount == 0) {
        		writer.write("# id|date|type|role|username|amountIn|amountOut|runningTotal");
            	writer.newLine();
            	existingCount = 1;
        	}
			
        	//writes transac that haven't been written yet
        	int startIndex = existingCount - 1;
        	for(int i = startIndex; i < transactions.size(); i++) {
        		Transaction t = transactions.get(i);
        		writer.write(t.getTransactionId() + SEPARATOR +
        				t.getDate().format(DATE_FORMAT) + SEPARATOR +
        				t.getType().name() + SEPARATOR +
        				t.getRole().name() + SEPARATOR +
        				t.getUsername() + SEPARATOR +
        				String.format("%.2f", t.getAmountIn()) + SEPARATOR +
        				String.format("%.2f", t.getAmountOut()) + SEPARATOR +
        				String.format("%.2f", t.getRunningTotal()));
        		writer.newLine();
        	}
        }
    	catch(IOException e) {
    		System.out.println("Could not save transactions: " + e.getMessage());
    	}
	}

	//MENU INGREDIENTS
	public void loadMenuIngredients(Inventory inventory, Menu menu) {
		try(BufferedReader reader = new BufferedReader(new FileReader(MENU_INGREDIENTS_FILE))) {
        	String line;
        	while((line = reader.readLine()) != null) {
        		if(line.startsWith(COMMENT) || line.isBlank()) {
        			continue;
        		}
        		String[] parts = line.split("\\" + SEPARATOR);
        		if(parts.length < 3) {
        			continue;
        		}
        		
        		String productId = parts[0];
        		String materialId = parts[1];
        		int requiredQty = Integer.parseInt(parts[2]);
        		
        		//find actual objs in inventory
        		Item productItem = inventory.findById(productId);
        		Item materialItem = inventory.findById(materialId);
        		
        		if(productItem instanceof Product && materialItem instanceof BaseMaterial) {
        			MaterialRequirement req = new MaterialRequirement((BaseMaterial) materialItem, requiredQty);
        			((Product) productItem).getNeededMaterials().add(req);
        		}
        	}
        }
    	catch(IOException e) {
    		System.out.println("Could not load menu ingredients: " + e.getMessage());
    	}
		
		for(Product product: inventory.getProducts()) {
			product.updateSellingPrice();
			menu.loadProduct(product);
		}
	}
	
	private void saveMenuIngredients(ArrayList<Product> products) {
		try(BufferedWriter writer = new BufferedWriter(new FileWriter(MENU_INGREDIENTS_FILE))) {
        	writer.write("# productId|materialId|requiredQty");
        	writer.newLine();
        	
        	for(Product prod: products) {
        		for(MaterialRequirement req: prod.getNeededMaterials()) {
        			writer.write(prod.getItemId() + SEPARATOR + 
									req.getBaseMaterial().getItemId() + SEPARATOR +
									req.getRequiredQuantity());
        			writer.newLine();
        		}
        	}
        }
    	catch(IOException e) {
    		System.out.println("Could not save menu ingredients: " + e.getMessage());
    	}
	}


	//INVENTORY PERSISTENCE
	public void loadInventory(Inventory inventory) {
        try(BufferedReader reader = new BufferedReader(new FileReader(INVENTORY_FILE))) {
        	String line;
        	while((line = reader.readLine()) != null) {
        		if(line.startsWith(COMMENT) || line.isBlank()) {
        			continue;
        		}
        		String[] parts = line.split("\\" + SEPARATOR);
        		if(parts[0].equals("MATERIAL") && parts.length >= 8) {
        			BaseMaterial mat = new BaseMaterial(parts[1], parts[2], parts[3], Integer.parseInt(parts[4]), ItemSize.valueOf(parts[5]), parts[6], Double.parseDouble(parts[7]));
        			inventory.addItem(mat);
        		}
        		else if(parts[0].equals("PRODUCT") && parts.length >= 10) {
        			//neededMaterials loaded separately from menu_ingredients.txt
        			Product product = new Product(parts[1], parts[2], parts[3], Integer.parseInt(parts[4]), ItemSize.valueOf(parts[5]), ProductType.valueOf(parts[6]), Double.parseDouble(parts[7]), new ArrayList<>());
        			product.setAvailability(Boolean.parseBoolean(parts[8]));
        			product.setUnitPrice(Double.parseDouble(parts[9]));
        			inventory.addItem(product);
        		}
        	}
        }
    	catch(IOException e) {
    		System.out.println("Could not load users: " + e.getMessage());
    	}
	}

    public void saveInventory(Inventory inventory) {
    	try(BufferedWriter writer = new BufferedWriter(new FileWriter(INVENTORY_FILE))) {
        	writer.write("# type|id|name|desc|qty|size|...");
        	writer.newLine();
        	for(BaseMaterial mat: inventory.getBaseMaterials()) {
        		writer.write("MATERIAL" + SEPARATOR + 
        						mat.getItemId() + SEPARATOR +
        						mat.getName() + SEPARATOR +
        						mat.getDescription() + SEPARATOR +
        						mat.getQuantity() + SEPARATOR +
        						mat.getSize() + SEPARATOR +
        						mat.getUnit() + SEPARATOR +
        						String.format("%2.f", mat.getUnitCost()));
        		writer.newLine();
        	}
        	
        	for(Product prod: inventory.getProducts()) {
        		writer.write("PRODUCT" + SEPARATOR + 
        						prod.getItemId() + SEPARATOR +
        						prod.getName() + SEPARATOR +
        						prod.getDescription() + SEPARATOR +
        						prod.getQuantity() + SEPARATOR +
        						prod.getSize() + SEPARATOR +
        						String.format("%2.f", prod.getProfitPercentage()) + SEPARATOR +
        						prod.getAvailability() + SEPARATOR +
        						String.format("%2.f", prod.getUnitPrice()));
        		writer.newLine();
        	}
        	
        	saveMenuIngredients(inventory.getProducts());
        }
    	catch(IOException e) {
    		System.out.println("Could not save inventory: " + e.getMessage());
    	}
    }
    
	//USER PERSISTENCE
	//this method reads all users from users.txt 
    public ArrayList<User> loadUsers() {
    	ArrayList<User> users = new ArrayList<>();
        try(BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
        	String line;
        	while((line = reader.readLine()) != null) {
        		if(line.startsWith(COMMENT) || line.isBlank()) {
        			continue;
        		}
        		String[] parts = line.split("\\" + SEPARATOR);
        		if(parts.length < 3) {
        			continue;
        		}
        		
        		String username = parts[0];
        		String password = parts[1];
        		String role = parts[2];
        		
        		if(role.equals("MANAGER")) {
        			users.add(new Manager(username, password));
        		}
        		else if(role.equals("CASHIER")) {
        			users.add(new Cashier(username, password));
        		}
        	}
        }
    	catch(IOException e) {
    		System.out.println("Could not load users: " + e.getMessage());
    	}
    	return users;
	}

    //writes all users to users.txt, overwriting existing content
    public void saveUsers(ArrayList<User> users) {
    	try(BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE))) {
        	writer.write("# username|password|role");
        	writer.newLine();
        	for(User user: users) {
        		writer.write(user.getUsername() + SEPARATOR + user.getPassword() + SEPARATOR + user.getRole().name());
        		writer.newLine();
        	}
        }
    	catch(IOException e) {
    		System.out.println("Could not save users: " + e.getMessage());
    	}
    }
    
    //UTIL
    private int countLines(String filepath) {
    	int count = 0;
    	try(BufferedReader reader = new BufferedReader(new FileReader(filepath))) {
    		while(reader.readLine() != null) {
    			count++;
    		}
    	}
    	catch(IOException e) {
    		return 0;
    	}
    	return count;
    }
}
