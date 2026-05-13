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
import java.util.UUID;

/**
 * Controller for Menu Management (Manager-only).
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
        List<Product> products = currentFilter==null
                ? system.getMenu().getAllProducts()
                : system.getMenu().getProductsByType(currentFilter);

        List<SidebarView.NavItem> navItems = SidebarView.managerNavItems(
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

    private MenuView.MenuActionCallback buildCb() {
        return new MenuView.MenuActionCallback() {
            public void onAdd()                         { handleAdd(); }
            public void onEdit(Product p)               { handleEdit(p); }
            public void onDelete(Product p)             { handleDelete(p); }
            public void onToggleAvailability(Product p) { p.setAvailability(!p.isAvailable()); save(); show(); }
        };
    }

    private void handleAdd() {
        MenuView.MenuFormResult r = MenuView.showProductDialog(null);
        if (r==null) return;
        String id = "PRD-"+UUID.randomUUID().toString().substring(0,6).toUpperCase();
        Product p = new Product(id, r.name,
                r.productType.name().replace("_"," "), r.theme+" themed "+r.productType.name().toLowerCase(),
                r.stockQuantity, r.theme, r.productType, r.size,
                r.imagePath.isEmpty()?"assets/images/placeholder.png":r.imagePath,
                r.isAvailable, r.profitPercentage);
        system.getMenu().addMenuItem(p);
        system.getInventory().addItem(p);
        save(); show();
    }

    private void handleEdit(Product p) {
        MenuView.MenuFormResult r = MenuView.showProductDialog(p);
        if (r==null) return;
        p.setName(r.name); p.setTheme(r.theme); p.setProductType(r.productType);
        p.setSize(r.size); p.setProfitPercentage(r.profitPercentage);
        p.setStockQuantity(r.stockQuantity); p.setAvailability(r.isAvailable);
        if (!r.imagePath.isEmpty()) p.setImagePath(r.imagePath);
        system.getMenu().editMenuItem(p); system.getInventory().updateItem(p);
        save(); show();
    }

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
