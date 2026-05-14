module try4 {
    requires javafx.controls;
    requires javafx.graphics;

    opens main to javafx.graphics, javafx.fxml; 

    exports main;
}