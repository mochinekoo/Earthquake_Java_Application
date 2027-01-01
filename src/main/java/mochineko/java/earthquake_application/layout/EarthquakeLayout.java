package mochineko.java.earthquake_application.layout;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import mochineko.java.earthquake_application.Main;
import mochineko.java.earthquake_application.controller.EarthquakeLayoutController;
import mochineko.java.earthquake_application.manager.EventManager;
import mochineko.java.earthquake_application.status.EarthquakeEventType;

import java.io.IOException;

public class EarthquakeLayout extends StackPane {

    private final Stage parentStage;
    private EarthquakeLayoutController controller;

    public EarthquakeLayout(Stage parentStage) {
        init();
        this.parentStage = parentStage;

    }

    public void init() {
        initWindow();
    }

    public void initWindow() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/earthquake_layout.fxml"));
        try {
            getChildren().add(fxmlLoader.load());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        this.controller = fxmlLoader.getController();
    }

    public Stage getParentStage() {
        return parentStage;
    }
}
