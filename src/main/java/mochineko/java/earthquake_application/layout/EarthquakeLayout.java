package mochineko.java.earthquake_application.layout;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.StackPane;
import mochineko.java.earthquake_application.controller.layout.EarthquakeLayoutController;

import java.io.IOException;

public class EarthquakeLayout extends StackPane {

    private EarthquakeLayoutController controller;

    public EarthquakeLayout() {
        init();

    }

    public void init() {
        initWindow();
    }

    public void initWindow() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/layout/earthquake_layout.fxml"));
        try {
            getChildren().add(fxmlLoader.load());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        this.controller = fxmlLoader.getController();
    }

}
