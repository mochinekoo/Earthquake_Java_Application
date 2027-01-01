module mochineko.java.earthquake_application {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires java.sql;
    requires org.geotools.api;
    requires org.geotools.main;
    requires org.geotools.render;
    requires org.geotools.geometry;
    requires org.geotools.referencing;
    requires org.geotools.shapefile;
    requires com.google.gson;
    requires org.checkerframework.checker.qual;
    requires java.net.http;
    requires org.jetbrains.annotations;
    requires org.locationtech.jts;

    opens mochineko.java.earthquake_application to javafx.fxml;
    opens mochineko.java.earthquake_application.api to com.google.gson;
    exports mochineko.java.earthquake_application;
    exports mochineko.java.earthquake_application.data;
    opens mochineko.java.earthquake_application.controller to javafx.fxml;
    exports mochineko.java.earthquake_application.controller.layout;
    exports mochineko.java.earthquake_application.controller;
    exports mochineko.java.earthquake_application.window;
    exports mochineko.java.earthquake_application.controller.window;
    opens mochineko.java.earthquake_application.controller.window to javafx.fxml;
    opens mochineko.java.earthquake_application.controller.layout to javafx.fxml;
}