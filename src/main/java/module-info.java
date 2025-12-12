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

    opens mochineko.java.earthquake_application to javafx.fxml;
    exports mochineko.java.earthquake_application;
}