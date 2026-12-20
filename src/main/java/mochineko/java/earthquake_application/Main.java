package mochineko.java.earthquake_application;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.EventType;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import mochineko.java.earthquake_application.api.P2PEarthquakeAPI;
import mochineko.java.earthquake_application.data.ConfigJsonData;
import mochineko.java.earthquake_application.manager.DrawMapBuilder;
import mochineko.java.earthquake_application.manager.EventManager;
import mochineko.java.earthquake_application.manager.JsonManager;
import mochineko.java.earthquake_application.status.EarthquakeScaleType;
import mochineko.java.earthquake_application.status.FileType;
import mochineko.java.earthquake_application.status.TsunamiGrade;
import mochineko.java.earthquake_application.window.EarthquakeHistoryWindow;
import mochineko.java.earthquake_application.window.SettingWindow;
import mochineko.java.earthquake_application.window.TsunamiInfoWindow;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geotools.api.filter.Filter;
import org.geotools.api.filter.FilterFactory;
import org.geotools.api.filter.expression.PropertyName;
import org.geotools.factory.CommonFactoryFinder;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.List;
import java.util.logging.Logger;

public class Main extends Application {

    private WindowController controller;
    public static final Logger APP_LOGGER = Logger.getLogger("EarthquakeApp");

    @Override
    public void start(Stage stage) throws IOException {
        initResource();
        initWindow(stage);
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
        Scene scene = new Scene(parent, 320, 240);
        scene.setFill(Color.rgb(255, 255, 255, jsonData.getWindowOpacity()));
        //parent.setStyle("-fx-background-color: transparent;");
        //stage.initStyle(StageStyle.TRANSPARENT);
        stage.setTitle("メインウィンドウ");
        stage.setScene(scene);
        stage.show();
        this.controller = fxmlLoader.getController();
        // controller.windowViewImage.fitWidthProperty().bind(scene.widthProperty());
        // controller.windowViewImage.fitHeightProperty().bind(scene.heightProperty());
        new TsunamiInfoWindow(stage);
        new EarthquakeHistoryWindow(stage);

        stage.widthProperty().addListener((observable, oldValue, newValue) -> {
            float diff = Math.abs(oldValue.floatValue() - newValue.floatValue());
            if (diff < 1.0) return;
            APP_LOGGER.info("幅が変更されたため、再描画しています...");
            this.controller.redraw();
        });
        stage.heightProperty().addListener((observable, oldValue, newValue) -> {
            float diff = Math.abs(oldValue.floatValue() - newValue.floatValue());
            if (diff < 1.0) return;
            APP_LOGGER.info("高さが変更されたため、再描画しています...");
            this.controller.redraw();
        });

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

    public static void main(String[] args) {
        launch();
    }
}