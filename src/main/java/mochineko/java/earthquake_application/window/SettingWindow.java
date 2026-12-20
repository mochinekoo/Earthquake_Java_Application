package mochineko.java.earthquake_application.window;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import mochineko.java.earthquake_application.controller.SettingWindowController;
import mochineko.java.earthquake_application.manager.JsonManager;
import mochineko.java.earthquake_application.status.FileType;

import java.io.IOException;

public class SettingWindow extends Stage {

    private SettingWindowController controller;

    public SettingWindow(Stage parentStage) {
        init();
    }

    public void init() {
        initWindow();
        initEvent();
    }

    public void initWindow() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/setting_window.fxml"));
        Parent parent = null;
        try {
            parent = fxmlLoader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Scene scene = new Scene(parent, 320, 240);
        setTitle("設定");
        setScene(scene);
        controller = fxmlLoader.getController();
    }

    public void initEvent() {
        setOnCloseRequest(event -> {
            var jsonManager = JsonManager.getInstance(FileType.CONFIG);
            var json = jsonManager.getRawElement().getAsJsonObject();
            json.addProperty("window_opacity", Float.valueOf(controller.MainWindowOpacityNowText.getText()));
            json.addProperty("pref_color", controller.prefColor.toString());
            json.addProperty("ocean_color", controller.oceanColor.toString());
            jsonManager.updateJson();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("情報");
            alert.setHeaderText("設定が変更されました");
            alert.setContentText("変更を有効にするにはアプリの再起動が必要です");
            alert.showAndWait();
        });
    }

    public SettingWindowController getController() {
        return controller;
    }
}
