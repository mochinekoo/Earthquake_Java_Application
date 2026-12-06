package mochineko.java.earthquake_application.window;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class SettingWindow extends Stage {

    public SettingWindow(Stage parentStage) {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/earthquakehistory_window.fxml"));
        Parent parent = null;
        try {
            parent = fxmlLoader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Scene scene = new Scene(parent, 320, 240);
        setTitle("設定");
        setScene(scene);
    }
}
