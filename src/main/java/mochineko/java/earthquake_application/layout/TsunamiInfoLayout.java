package mochineko.java.earthquake_application.layout;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import mochineko.java.earthquake_application.controller.EarthquakeLayoutController;
import mochineko.java.earthquake_application.controller.TsunamiInfoLayoutController;

import java.io.IOException;

public class TsunamiInfoLayout extends StackPane {

    private TsunamiInfoLayoutController controller;

    public TsunamiInfoLayout() {
        init();

    }

    public void init() {
        initWindow();
    }

    public void initWindow() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/tsunamiinfo_layout.fxml"));
        try {
            getChildren().add(fxmlLoader.load());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        this.controller = fxmlLoader.getController();
    }
}
