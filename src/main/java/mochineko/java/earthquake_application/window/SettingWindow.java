package mochineko.java.earthquake_application.window;

import com.google.gson.JsonObject;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import mochineko.java.earthquake_application.controller.window.SettingWindowController;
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
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/window/setting_window.fxml"));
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
            json.addProperty("font_name", controller.fontName);
            json.addProperty("window_opacity", Float.valueOf(controller.MainWindowOpacityNowText.getText()));
            json.addProperty("pref_color", controller.prefColor.toString());
            json.addProperty("ocean_color", controller.oceanColor.toString());
            JsonObject shapeFile = json.has("shape_file") ? json.getAsJsonObject("shape_file") : new JsonObject();
            shapeFile.addProperty("EEW_MAP_FILE", controller.EEW_MAP_FILE.getPath());
            shapeFile.addProperty("EEW_PREF_MAP_FILE", controller.EEW_PREF_MAP_FILE.getPath());
            shapeFile.addProperty("PREF_MAP_FILE", controller.PREF_MAP_FILE.getPath());
            shapeFile.addProperty("TSUNAMI_MAP_FILE", controller.TSUNAMI_MAP_FILE.getPath());
            shapeFile.addProperty("CITY_MAP_FILE", controller.CITY_MAP_FILE.getPath());
            json.add("shape_file", shapeFile);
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
