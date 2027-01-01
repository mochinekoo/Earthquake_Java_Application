package mochineko.java.earthquake_application.controller.layout;

import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.StackPane;

public class TsunamiInfoLayoutController {
    public StackPane WindowPane;
    public Canvas mapCanvas;

    @FXML
    public void initialize() {
        mapCanvas.widthProperty().bind(WindowPane.widthProperty());
        mapCanvas.heightProperty().bind(WindowPane.heightProperty());
    }
}
