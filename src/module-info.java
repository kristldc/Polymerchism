module try4 {
    requires javafx.controls;
    requires javafx.graphics;

    // You MUST open the package where your Main class sits
    opens main to javafx.graphics, javafx.fxml; 

    exports main;
}