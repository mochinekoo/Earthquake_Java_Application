module mochineko.java.earthquake_application {
    requires javafx.controls;
    requires javafx.fxml;

    opens mochineko.java.earthquake_application to javafx.fxml;
    exports mochineko.java.earthquake_application;
}