package controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import model.menu.Product;
import model.menu.ProductType;
import util.AppSystem;
import util.SceneManager;
import view.MenuView;
import view.SidebarView;

import java.util.List;

/**
 * Controller for Menu Management (Manager-only).
 * handles add, edit, delete, and toggle availability of products
 */
public class MenuController {

    private final AppSystem system;
    private final LoginController loginController;
    private final Runnable onBack;
    private ProductType currentFilter = null;

    public MenuController(AppSystem system, LoginController loginController, Runnable onBack) {
        this.system = system; this.loginController = loginController; this.onBack = onBack;
    }

    public void show() {
    	/*
    	 * If no filter, get all products
    	 * if filtered, get products by type
    	 * this is a more concise if-else statement*/
        List<Product> products = currentFilter==null
                ? system.getMenu().getAllProducts()
                : system.getMenu().getProductsByType(currentFilter);

        List<SidebarView.NavItem> navItems = SidebarView.managerNavItems(2,
                () -> new ManagerDashboardController(system, loginController).show(),
                () -> new InventoryController(system, loginController, this::show).show(),
                this::show,
                () -> new CashFlowController(system, loginController, this::show).show(),
                () -> new UsersController(system, loginController, this::show).show()
        );

        SceneManager.getInstance().setTitle("Polymerchism - Menu Management");
        SceneManager.getInstance().switchTo(
                MenuView.build(products, this::onFilter, buildCb(), navItems, this::onLogout, onBack)
        );
    }

    private void onFilter(ProductType t) { currentFilter=t; show(); }
    
    /*buildCb()
     * creates anonymous inner class that implements menuActionCallback
     * each method delegates to the private handler
     * onToggleAvailability: if the product IS available, clicking the toggle
     * makes it unavailable, if it is NOT available, clicking toggle makes it available again
     * it then immediately saves and updates the screen
     *  */
    private MenuView.MenuActionCallback buildCb() {
        return new MenuView.MenuActionCallback() {
            public void onAdd()                         { handleAdd(); }
            public void onEdit(Product p)               { handleEdit(p); }
            public void onDelete(Product p)             { handleDelete(p); }
            public void onToggleAvailability(Product p) { p.setAvailability(!p.isAvailable()); save(); show(); }
        };
    }

    /* 
     * Shows dialog to input product details
     * If the dialog is cancelled, return null and terminate method */
    private void handleAdd() {
        MenuView.MenuFormResult r = MenuView.showProductDialog(null);
        if (r==null) return;
        String id = system.nextProductId();
        /*
         * creates new product object using the formResult,
         * if image path isEmpty, it uses a placeholder image*/
        Product p = new Product(id, r.name,
                r.productType.name().replace("_"," "), r.theme+" themed "+r.productType.name().toLowerCase(),
                r.stockQuantity, r.theme, r.productType, r.size,
                r.imagePath.isEmpty()?"assets/images/placeholder.png":r.imagePath,
                r.isAvailable, r.profitPercentage);
        
        /* adds product to two places: menu (for sale) and inventory (for stock tracking)
         * saves and refreshes screen */
        system.getMenu().addMenuItem(p);
        system.getInventory().addItem(p);
        save(); show();
    }

    /*
     * Takes product input, opens dialog (like popup) pre-filled with product's current deets
     * if the user cancels without saving: r==null, method stops/returns*/
    private void handleEdit(Product p) {
        MenuView.MenuFormResult r = MenuView.showProductDialog(p);
        if (r==null) return;
        /* Updates the product with all the new values the user entered in the form:
         * name, theme, product, size, profit%, stock qty and availability \
         * 
         * if a new one is selected, it updates the image, otherwise, stay as is */
        p.setName(r.name); p.setTheme(r.theme); p.setProductType(r.productType);
        p.setSize(r.size); p.setProfitPercentage(r.profitPercentage);
        p.setStockQuantity(r.stockQuantity); p.setAvailability(r.isAvailable);
        if (!r.imagePath.isEmpty()) p.setImagePath(r.imagePath);
        system.getMenu().editMenuItem(p); system.getInventory().updateItem(p);
        save(); show();
    }

    /*
     * shows confirmation dialog before removing the product
     * use .ifPresent() where it will run only if the user chose a button
     * if yes, remove product from menu and inventory
     * */
    private void handleDelete(Product p) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Remove \""+p.getName()+"\" from the menu?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(b -> {
            if (b==ButtonType.YES) {
                system.getMenu().removeMenuItem(p.getItemId());
                system.getInventory().removeItem(p.getItemId());
                save(); show();
            }
        });
    }

    private void save() { new util.PersistenceHandler(system).saveAll(); }
    private void onLogout() { system.logout(); loginController.showWelcome(); }
}
