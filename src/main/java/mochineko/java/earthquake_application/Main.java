package mochineko.java.earthquake_application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import mochineko.java.earthquake_application.controller.HomeWindowController;
import mochineko.java.earthquake_application.data.ConfigJsonData;
import mochineko.java.earthquake_application.layout.EarthquakeLayout;
import mochineko.java.earthquake_application.manager.EventManager;
import mochineko.java.earthquake_application.manager.JsonManager;
import mochineko.java.earthquake_application.status.DrawLayoutType;
import mochineko.java.earthquake_application.status.EarthquakeEventType;
import mochineko.java.earthquake_application.status.FileType;
import mochineko.java.earthquake_application.window.EarthquakeHistoryWindow;

import java.io.IOException;
import java.util.logging.Logger;

public class Main extends Application {

    public static final int DEFAULT_WIDTH = 320, DEFAULT_HEIGHT = 240;
    private HomeWindowController controller;
    public static final Logger APP_LOGGER = Logger.getLogger("EarthquakeApp");

    public static void main(String[] args) {
        launch();
    }

    @Override
    public void start(Stage stage) throws IOException {
        initResource();
        initWindow(stage);
        initContentMenu(stage.getScene());
        initEvent(stage);
        EventManager.initEvent();
    }

    public void initResource() {
        new Thread(() -> {
            for (var fileType : FileType.values()) {
                JsonManager.getInstance(fileType).createJson();
            }
        }).start();
    }

    public void initWindow(Stage stage) throws IOException {
        var jsonManager = JsonManager.getInstance(FileType.CONFIG);
        ConfigJsonData jsonData = (ConfigJsonData) jsonManager.getDeserializedJson();
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/mainWindow.fxml"));
        Parent parent = fxmlLoader.load();
        this.controller = fxmlLoader.getController();
        Scene scene = new Scene(parent, DEFAULT_WIDTH, DEFAULT_HEIGHT);
        scene.setFill(Color.rgb(255, 255, 255, jsonData.getWindowOpacity()));
        //parent.setStyle("-fx-background-color: transparent;");
        //stage.initStyle(StageStyle.TRANSPARENT);
        stage.setTitle("メインウィンドウ");
        stage.setScene(scene);
        stage.show();
        // controller.windowViewImage.fitWidthProperty().bind(scene.widthProperty());
        // controller.windowViewImage.fitHeightProperty().bind(scene.heightProperty());
        new EarthquakeHistoryWindow(stage);

        //controller.WindowPane.getChildren().add(new EarthquakeLayout(stage));
        controller.setDrawLayout(DrawLayoutType.EARTHQUAKE);

        stage.widthProperty().addListener((listener, oldValue, newValue) -> {
            float diff = Math.abs(oldValue.floatValue() - newValue.floatValue());
            if (diff < 1.0) return;
            Main.APP_LOGGER.info("幅が変更されたため、再描画しています...");
            //controller.redraw();
            EventManager.callEvent(EarthquakeEventType.DRAW_REQUIRED);
        });
        stage.heightProperty().addListener((observable, oldValue, newValue) -> {
            float diff = Math.abs(oldValue.floatValue() - newValue.floatValue());
            if (diff < 1.0) return;
            Main.APP_LOGGER.info("高さが変更されたため、再描画しています...");
            //controller.redraw();
            EventManager.callEvent(EarthquakeEventType.DRAW_REQUIRED);
        });
    }

    public void initContentMenu(Scene scene) {
        ContextMenu contextMenu = new ContextMenu();
        CheckMenuItem menuHideCheck = new CheckMenuItem("メニューを非表示");
        menuHideCheck.setOnAction(a -> {
            controller.MenuBar.setVisible(!menuHideCheck.isSelected());
            controller.MenuBar.setManaged(!menuHideCheck.isSelected());
        });
        contextMenu.getItems().add(menuHideCheck);

        scene.setOnContextMenuRequested(event -> {
            contextMenu.show(scene.getWindow(), event.getScreenX(), event.getScreenY());
        });

        controller.settingMenuItem.setGraphic(new Text("⚙"));
    }

    public void initEvent(Stage stage) {
        stage.setOnCloseRequest(event -> {
            System.exit(0);
        });
    }

    @Override
    public void stop() {

    }
}