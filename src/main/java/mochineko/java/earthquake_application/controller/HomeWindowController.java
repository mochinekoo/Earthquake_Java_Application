package mochineko.java.earthquake_application.controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.Background;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import mochineko.java.earthquake_application.Main;
import mochineko.java.earthquake_application.api.P2PEarthquakeAPI;
import mochineko.java.earthquake_application.data.ConfigJsonData;
import mochineko.java.earthquake_application.data.EarthquakePointData;
import mochineko.java.earthquake_application.layout.EarthquakeLayout;
import mochineko.java.earthquake_application.manager.*;
import mochineko.java.earthquake_application.status.DrawLayoutType;
import mochineko.java.earthquake_application.status.EarthquakeEventType;
import mochineko.java.earthquake_application.status.EarthquakeScaleType;
import mochineko.java.earthquake_application.status.FileType;
import mochineko.java.earthquake_application.window.SettingWindow;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geotools.api.filter.Filter;
import org.geotools.api.filter.FilterFactory;
import org.geotools.api.filter.expression.PropertyName;
import org.geotools.factory.CommonFactoryFinder;
import org.geotools.geometry.jts.ReferencedEnvelope;
import org.geotools.referencing.crs.DefaultGeographicCRS;

import java.io.File;
import java.net.http.WebSocket;
import java.util.*;
import java.util.concurrent.CompletionStage;

public class HomeWindowController implements EarthquakeAppEventListener {

    private static final FilterFactory filter_factory = CommonFactoryFinder.getFilterFactory();
    public static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private Map<DrawLayoutType, Pane> drawlayoutTypeMap = new HashMap<>();

    public Menu fileMenu;
    public MenuItem closeMenuItem;
    // public ImageView windowViewImage;
    public Menu helpMenu;
    public MenuItem aboutMenuItem;
    public MenuBar MenuBar;
    public MenuItem settingMenuItem;
    public StackPane WindowPane;
    public Menu showMenu;
    public RadioMenuItem showEarthquakeMap;
    public RadioMenuItem showTsunamiMap;

    @FXML
    public void initialize() {
        ToggleGroup toggleGroup = new ToggleGroup();
        showEarthquakeMap.setToggleGroup(toggleGroup);
        showEarthquakeMap.setSelected(true);
        showTsunamiMap.setToggleGroup(toggleGroup);
    }

    public void setDrawLayout(DrawLayoutType type) {
        WindowPane.getChildren().clear();
        if (!drawlayoutTypeMap.containsKey(type)) {
            drawlayoutTypeMap.put(type, type.createLayout());
        }
        WindowPane.getChildren().add(drawlayoutTypeMap.get(type));
    }

    @FXML
    private void onMenuClick(ActionEvent event) {
        MenuItem source = (MenuItem) event.getSource();
        if (source == null) return;
        Menu parent = source.getParentMenu();
        if (parent == null) return;

        String menuText = source.getText();
        switch (parent.getText()) {
            case "ファイル": {
                if (menuText.equalsIgnoreCase("設定")) {
                    SettingWindow window = new SettingWindow(null);
                    window.show();
                }
                else if (menuText.equalsIgnoreCase("閉じる")) {
                    System.exit(0);
                }
                break;
            }
            case "表示": {
                if (menuText.equalsIgnoreCase("地震情報")) {
                    setDrawLayout(DrawLayoutType.EARTHQUAKE);
                }
                else if (menuText.equalsIgnoreCase("津波情報")) {
                    setDrawLayout(DrawLayoutType.TSUNAMI);
                }
                break;
            }
            case "ヘルプ": {
                if (menuText.equalsIgnoreCase("このアプリについて")) {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("このアプリについて");
                    alert.setHeaderText("地震情報アプリ");
                    alert.setContentText("制作者：もちねこ");
                    alert.showAndWait();
                }
                break;
            }
        }
    }
}