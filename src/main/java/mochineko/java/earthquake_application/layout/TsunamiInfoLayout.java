package mochineko.java.earthquake_application.layout;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.StackPane;
import mochineko.java.earthquake_application.controller.layout.TsunamiInfoLayoutController;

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
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/layout/tsunamiinfo_layout.fxml"));
        try {
            getChildren().add(fxmlLoader.load());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        this.controller = fxmlLoader.getController();
    }
}
