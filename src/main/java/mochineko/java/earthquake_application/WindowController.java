package mochineko.java.earthquake_application;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import mochineko.java.earthquake_application.api.P2PEarthquakeAPI;
import mochineko.java.earthquake_application.data.ConfigJsonData;
import mochineko.java.earthquake_application.data.EarthquakePointData;
import mochineko.java.earthquake_application.manager.*;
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

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.net.http.WebSocket;
import java.util.*;
import java.util.concurrent.CompletionStage;
import java.util.stream.Collectors;

public class WindowController implements EarthquakeAppEventListener {

    private static final FilterFactory filter_factory = CommonFactoryFinder.getFilterFactory();
    public static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public Menu fileMenu;
    public MenuItem closeMenuItem;
    // public ImageView windowViewImage;
    public Menu helpMenu;
    public MenuItem aboutMenuItem;
    public MenuBar MenuBar;
    public MenuItem settingMenuItem;
    public StackPane WindowPane;
    public Canvas mapCanvas;
    public VBox EarthquakeInfo;
    public Text EarthquakeInfoTime;
    public Text EarthquakeInfoName;
    public Text EarthquakeInfoDepth;
    public Text EarthquakeInfoMagnitude;
    private CanvasMapViewport viewport;
    private CanvasMapBuilder prefFillBuilder, cityBuilder, prefStrokeBuilder;
    private double dragX, dragY;

    @FXML
    public void initialize() {
        var jsonManager = JsonManager.getInstance(FileType.CONFIG);
        ConfigJsonData jsonData = (ConfigJsonData) jsonManager.getDeserializedJson();
        WindowPane.setBackground(Background.fill(Color.rgb(255, 255, 255, jsonData.getWindowOpacity())));
        initDrawMap(P2PEarthquakeAPI.GetAPI().get(0));
        initWebSock();
        EventManager.addListener(this);

        mapCanvas.widthProperty().bind(WindowPane.widthProperty());
        mapCanvas.heightProperty().bind(WindowPane.heightProperty());
    }

    public void redraw() {
        GraphicsContext gc = mapCanvas.getGraphicsContext2D();
        double w = mapCanvas.getWidth(), h = mapCanvas.getHeight();
        gc.clearRect(0, 0, w, h);

        ReferencedEnvelope env = viewport.get();
        prefFillBuilder.setEnvelope(env);
        cityBuilder.setEnvelope(env);
        prefStrokeBuilder.setEnvelope(env);

        var jsonManager = JsonManager.getInstance(FileType.CONFIG);
        ConfigJsonData configJson = (ConfigJsonData) jsonManager.getDeserializedJson();
        gc.setFill(configJson.getOceanColor());
        gc.fillRect(0, 0, mapCanvas.getWidth(), mapCanvas.getHeight());
        prefFillBuilder.draw(gc);
        cityBuilder.draw(gc);
        prefStrokeBuilder.draw(gc);
        CanvasMapBuilder.addCredit(gc, "※気象庁「地震情報_細分区域」「府県予報区」を加工して利用しています。");
    }

    private void initCanvasMouseListener() {

        mapCanvas.setOnScroll(e -> {
            double factor = e.getDeltaY() > 0 ? 1.15 : 1 / 1.15;
            double lon = prefFillBuilder.toLon(e.getX());
            double lat = prefFillBuilder.toLat(e.getY());
            viewport.zoom(factor, lon, lat);
            redraw();
        });

        mapCanvas.setOnMousePressed(e -> {
            dragX = e.getX();
            dragY = e.getY();
        });

        mapCanvas.setOnMouseDragged(e -> {
            double dLon = -(e.getX() - dragX) / scaleOf();
            double dLat =  (e.getY() - dragY) / scaleOf();
            viewport.pan(dLon, dLat);
            dragX = e.getX();
            dragY = e.getY();
            redraw();
        });

        mapCanvas.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                viewport.toggle();
                redraw();
            }
        });
    }

    private double scaleOf() {
        return Math.min(mapCanvas.getWidth() / viewport.get().getWidth(),
                mapCanvas.getHeight() / viewport.get().getHeight());
    }

    public void initWebSock() {
        P2PEarthquakeAPI.startWebSockAPI(new WebSocket.Listener() {
            final int duration = 5;
            @Override
            public void onOpen(WebSocket webSocket) {
                webSocket.request(duration);
                Main.APP_LOGGER.info("[Earthquake] 地震速報APIの接続に成功しました");
            }
            @Override
            public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
                Main.APP_LOGGER.warning("[Earthquake] 接続に閉じられました：" + statusCode + "(" + reason + ")");
                Main.APP_LOGGER.info("[Earthquake] 再接続しています");
                initWebSock();
                return null;
            }
            @Override
            public void onError(WebSocket webSocket, Throwable error) {
                Main.APP_LOGGER.warning("[Earthquake] APIの接続に問題が発生しました：" + error);
                Main.APP_LOGGER.info("[Earthquake] 再接続しています");
                initWebSock();
            }
            @Override
            public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                webSocket.request(duration);
                var rawJson = gson.fromJson(data.toString(), JsonObject.class);
                var array = new JsonArray();
                array.add(rawJson);
                var api = P2PEarthquakeAPI.GetConvert(array).get(0);

                Main.APP_LOGGER.info("[Earthquake] 地震速報APIからの受信データ: " + data.toString());

                new Thread(() -> {
                    long t = System.nanoTime();
                    PropertyName nameProperty = filter_factory.property("regionname".trim());
                    //initDrawMap(api);
                    EventManager.callEvent(EarthquakeEventType.WEBSOCK_UPDATE, api);
                }).start();

                return null;
            }
        });
    }

    @EarthquakeAppEvent
    public void initDrawMap(@NonNull P2PEarthquakeAPI api) {
        if (api.getCode() == 555 || api.getCode() == 561 || api.getCode() == 9611) {
            Main.APP_LOGGER.warning("[Earthquake_Main] 受信対象外：" + api.getCode());
            return;
        }

        new Thread(() -> {
            try {
                DrawMapBuilder.Init();
                PropertyName nameProperty = filter_factory.property("name".trim());
                Set<String> prefSet = new LinkedHashSet<>();

                var earthquake1 = api.getEarthquake();
                var hy = earthquake1.getHypocenter();
                var pointMap = api.getScaleMap();

                Platform.runLater(() -> {
                    EarthquakeInfoTime.setText(earthquake1.getTime());
                    EarthquakeInfoDepth.setText(String.valueOf(hy.getDepth()));
                    EarthquakeInfoMagnitude.setText(String.valueOf(hy.getMagnitude()));
                    EarthquakeInfoName.setText(String.valueOf(hy.getName()));

                    var point = pointMap.entrySet().stream().toList().getLast();
                    var scale = point.getKey();
                    var value = point.getValue();
                    var scaleText = new Text(scale.getName());
                    scaleText.setFill(Color.WHITESMOKE);
                    var pointText = new Text();
                    pointText.setFill(Color.WHITESMOKE);
                    pointText.setText(String.join(",", value.stream().map(EarthquakePointData::getAddr).toList()));
                    pointText.wrappingWidthProperty().bind(
                            EarthquakeInfo.widthProperty().subtract(20)
                    );
                    EarthquakeInfo.getChildren().addAll(scaleText, pointText);

                });

                Map<Color, List<Filter>> drawColorMap = new HashMap<>();
                for (var entry : api.getScaleMap().entrySet()) {
                    EarthquakeScaleType scaleType = entry.getKey();
                    drawColorMap.computeIfAbsent(scaleType.getColor(), k -> new ArrayList<>());

                    for (var point : entry.getValue()) {
                        var colorFilter = drawColorMap.get(scaleType.getColor());
                        String pref = point.getPref();
                        String addr = point.getAddr();
                        String addrSplit = "";
                        if (addr.contains("区")) {
                            addrSplit = addr.substring(2, addr.indexOf("区") + 1);
                        }
                        else if (addr.contains("市"))      addrSplit = addr.substring(0, addr.indexOf("市") + 1);
                        else if (addr.contains("町")) addrSplit = addr.substring(0, addr.indexOf("町") + 1);
                        else if (addr.contains("村")) addrSplit = addr.substring(0, addr.indexOf("村") + 1);
                        //else if (addr.contains("区")) addrSplit = addr.substring(0, addr.indexOf("区") + 1);

                        String format = (addrSplit).trim();
                        prefSet.add(pref.trim());
                        colorFilter.add(filter_factory.equals(nameProperty, filter_factory.literal(format)));

                        if (scaleType == EarthquakeScaleType.THREE) {
                            int hit = DrawMapBuilder.CITY_SOURCE
                                    .getFeatures(filter_factory.equals(nameProperty, filter_factory.literal(format)))
                                    .size();
                            Main.APP_LOGGER.info("[Debug] " + scaleType.getName() + " addr=" + addr
                                    + " format=" + format + " hit=" + hit + " color=" + scaleType.getColor());
                        }

                    }
                }

                List<Filter> areaFilters = new ArrayList<>(prefSet.stream()
                        .<Filter>map(p -> filter_factory.equals(
                                filter_factory.property("name"), filter_factory.literal(p)))
                        .toList());

                ReferencedEnvelope quakeEnvelope;
                if (areaFilters.isEmpty()) {
                    quakeEnvelope = null;
                } else {
                    quakeEnvelope = new ReferencedEnvelope(MapBuilder.getAreaEnvelope(
                            DrawMapBuilder.PREF_SOURCE, filter_factory.or(areaFilters)));
                    quakeEnvelope.expandToInclude(hy.getLongitude(), hy.getLatitude());
                    quakeEnvelope.expandBy(quakeEnvelope.getWidth() * 0.1, quakeEnvelope.getHeight() * 0.1);
                }

                ReferencedEnvelope national = new ReferencedEnvelope(
                        127.0, 146.0, 30.0, 46.0, DefaultGeographicCRS.WGS84);
                if (quakeEnvelope == null) quakeEnvelope = national;

                var jsonManager = JsonManager.getInstance(FileType.CONFIG);
                ConfigJsonData configJsonData = (ConfigJsonData) jsonManager.getDeserializedJson();
                var fill = new CanvasMapBuilder(DrawMapBuilder.PREF_SOURCE)
                        .addFill(configJsonData.getPrefColor(), 1.0, null);
                var city = new CanvasMapBuilder(DrawMapBuilder.CITY_SOURCE);
                for (var e : drawColorMap.entrySet()) {
                    var color = e.getKey();
                    city.addFill(color, 1.0, filter_factory.or(e.getValue()));
                }
                city.addImage(new javafx.scene.image.Image(
                        new File("point.png").toURI().toString()), hy.getLatitude(), hy.getLongitude());
                var stroke = new CanvasMapBuilder(DrawMapBuilder.PREF_SOURCE)
                        .addStroke(Color.BLACK, 0.5, null);

                ReferencedEnvelope home = quakeEnvelope;
                Platform.runLater(() -> {
                    prefFillBuilder = fill;
                    cityBuilder = city;
                    prefStrokeBuilder = stroke;
                    viewport = new CanvasMapViewport(home, national);
                    initCanvasMouseListener();
                    redraw();
                });
            } catch (Throwable t) {
                t.printStackTrace();
            }
        }).start();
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