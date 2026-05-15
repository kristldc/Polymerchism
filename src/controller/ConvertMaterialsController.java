package controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import model.menu.Product;
import util.AppSystem;
import util.SceneManager;
import view.ConvertMaterialsView;
import view.SidebarView;

import java.util.List;

/**
 * THIS IS FOR MANAGER ONLY
 * > process where manager adds stock using base materials
 * 
 * Controller for the Convert Base Materials → Retail Products screen.
 * Manager selects a product and a quantity to produce.
 * AppSystem.convertMaterialsToProduct() deducts base materials and adds product stock.
 */
public class ConvertMaterialsController {

    private final AppSystem system;
    private final LoginController loginController;
    private final Runnable onBack;

    public ConvertMaterialsController(AppSystem system, LoginController loginController, Runnable onBack) {
        this.system = system;
        this.loginController = loginController;
        this.onBack = onBack;
    }

    /*get all products for convert table
     * convertmaterialsview handles the splitting of products by type (tees, totes, pins) */
    public void show() {
        List<Product> products = system.getMenu().getAllProducts();

        List<SidebarView.NavItem> navItems = SidebarView.managerNavItems(1,
                () -> new ManagerDashboardController(system, loginController).show(),
                () -> new InventoryController(system, loginController, this::show).show(),
                () -> new MenuController(system, loginController, this::show).show(),
                () -> new CashFlowController(system, loginController, this::show).show(),
                () -> new UsersController(system, loginController, this::show).show()
        );

        SceneManager.getInstance().setTitle("Polymerchism - Convert Materials");
        SceneManager.getInstance().switchTo(
                ConvertMaterialsView.build(
                        products,
                        this::onConvert,
                        navItems,
                        this::onLogout,
                        onBack
                )
        );
    }

    /*
     * call appsys to convert materials, it handles:
     * > checking if base materials is sufficient
     * > deduction of base material stock
     * > add product stock
     * > record conversion transaction (cash out) 
     * 
     * if base materials is insufficient, appsystem throws illegalArgumentException*/
    private void onConvert(Product product, Integer quantity) {
        try {
            system.convertMaterialsToProduct(product, quantity);
            Alert a = new Alert(Alert.AlertType.INFORMATION,
                    "Successfully produced " + quantity + " unit(s) of \"" + product.getName() +
                    "\".\nNew stock: " + product.getStockQuantity(), ButtonType.OK);
            a.setHeaderText(null); a.showAndWait();
            show(); // Refresh table with updated stock values
        } catch (IllegalArgumentException e) {
            Alert a = new Alert(Alert.AlertType.ERROR, e.getMessage(), ButtonType.OK);
            a.setHeaderText("Insufficient Materials"); a.showAndWait();
        }
    }

    private void onLogout() {
        system.logout();
        loginController.showWelcome();
    }
}
