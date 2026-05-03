package mochineko.java.earthquake_application.window;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import mochineko.java.earthquake_application.WindowController;
import mochineko.java.earthquake_application.controller.TsunamiInfoWindowController;

import java.io.IOException;

public class TsunamiInfoWindow extends Stage {

    public TsunamiInfoWindow(Stage parentStage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/tsunamiInfo.fxml"));
        Parent parent = fxmlLoader.load();
        Scene scene = new Scene(parent, 320, 240);
        setTitle("メインウィンドウ");
        setScene(scene);
        show();
        TsunamiInfoWindowController tsunamiInfoWindowController = fxmlLoader.getController();
    }

}
