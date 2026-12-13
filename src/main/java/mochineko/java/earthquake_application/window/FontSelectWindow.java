package mochineko.java.earthquake_application.window;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import mochineko.java.earthquake_application.controller.FontSelectWindowController;
import mochineko.java.earthquake_application.manager.JsonManager;
import mochineko.java.earthquake_application.status.FileType;

import java.awt.*;
import java.io.IOException;
import java.util.Arrays;

public class FontSelectWindow extends Stage {

    private FontSelectWindowController controller;

    public FontSelectWindow(Stage parentStage) {
        init();
    }

    public void init() {
        initWindow();
        initEvent();
    }

    public void initWindow() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fontselect_window.fxml"));
        Parent parent = null;
        try {
            parent = fxmlLoader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Scene scene = new Scene(parent, 320, 240);
        setTitle("フォント");
        setScene(scene);
        this.controller = fxmlLoader.getController();
    }

    public void initEvent() {
        setOnCloseRequest(e -> {
            var jsonManager = JsonManager.getInstance(FileType.CONFIG);
            var json = jsonManager.getRawElement().getAsJsonObject();
            json.addProperty("font_name", controller.FontNameField.getText());
            jsonManager.updateJson();
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("情報");
            alert.setHeaderText("フォントが変更されました");
            alert.setContentText("変更を有効にするにはアプリの再起動が必要です");
            alert.showAndWait();
        });
    }

    public FontSelectWindowController getController() {
        return controller;
    }
}
