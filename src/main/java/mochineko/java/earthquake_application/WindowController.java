package mochineko.java.earthquake_application;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.paint.Color;
import mochineko.java.earthquake_application.api.P2PEarthquakeAPI;
import mochineko.java.earthquake_application.data.ConfigJsonData;
import mochineko.java.earthquake_application.manager.*;
import mochineko.java.earthquake_application.status.EarthquakeScaleType;
import mochineko.java.earthquake_application.status.FileType;
import mochineko.java.earthquake_application.window.SettingWindow;
import org.geotools.api.filter.Filter;
import org.geotools.api.filter.FilterFactory;
import org.geotools.api.filter.expression.PropertyName;
import org.geotools.factory.CommonFactoryFinder;
import org.geotools.geometry.jts.ReferencedEnvelope;
import org.geotools.referencing.crs.DefaultGeographicCRS;

import java.io.File;
import java.util.*;

public class WindowController {

    private static final FilterFactory filter_factory = CommonFactoryFinder.getFilterFactory();

    public Menu fileMenu;
    public MenuItem closeMenuItem;
    // public ImageView windowViewImage;
    public Menu helpMenu;
    public MenuItem aboutMenuItem;
    public MenuBar MenuBar;
    public MenuItem settingMenuItem;
    public AnchorPane WindowPane;
    public Canvas mapCanvas;
    private CanvasMapViewport viewport;
    private CanvasMapBuilder prefFillBuilder, cityBuilder, prefStrokeBuilder;
    private double dragX, dragY;

    @FXML
    public void initialize() {
        var jsonManager = JsonManager.getInstance(FileType.CONFIG);
        ConfigJsonData jsonData = (ConfigJsonData) jsonManager.getDeserializedJson();
        WindowPane.setBackground(Background.fill(Color.rgb(255, 255, 255, jsonData.getWindowOpacity())));
        initDrawMap();
    }

    private void redraw() {
        GraphicsContext gc = mapCanvas.getGraphicsContext2D();
        double w = mapCanvas.getWidth(), h = mapCanvas.getHeight();
        gc.clearRect(0, 0, w, h);

        ReferencedEnvelope env = viewport.get();
        prefFillBuilder.setEnvelope(env);
        cityBuilder.setEnvelope(env);
        prefStrokeBuilder.setEnvelope(env);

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

    public void initDrawMap() {
        new Thread(() -> {
            try {
                DrawMapBuilder.Init();
                PropertyName nameProperty = filter_factory.property("regionname".trim());
                Set<String> prefSet = new LinkedHashSet<>();
                P2PEarthquakeAPI api = P2PEarthquakeAPI.GetAPI().get(0);

                var earthquake1 = api.getEarthquake();
                var hy = earthquake1.getHypocenter();

                Map<java.awt.Color, List<Filter>> drawColorMap = new HashMap<>();
                for (var entry : api.getScaleMap().entrySet()) {
                    EarthquakeScaleType scaleType = entry.getKey();
                    drawColorMap.computeIfAbsent(scaleType.getColor(), k -> new ArrayList<>());

                    for (var point : entry.getValue()) {
                        var colorFilter = drawColorMap.get(scaleType.getColor());
                        String pref = point.getPref();
                        String addr = point.getAddr();
                        String addrSplit = "";
                        if (addr.contains("市"))      addrSplit = addr.substring(0, addr.indexOf("市") + 1);
                        else if (addr.contains("町")) addrSplit = addr.substring(0, addr.indexOf("町") + 1);
                        else if (addr.contains("村")) addrSplit = addr.substring(0, addr.indexOf("村") + 1);
                        else if (addr.contains("区")) addrSplit = addr.substring(0, addr.indexOf("区") + 1);

                        String format = (pref + addrSplit).trim();
                        prefSet.add(pref.trim());
                        colorFilter.add(filter_factory.equals(nameProperty, filter_factory.literal(format)));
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

                var fill = new CanvasMapBuilder(DrawMapBuilder.PREF_SOURCE)
                        .addFill(Color.WHITE, 1.0, null);
                var city = new CanvasMapBuilder(DrawMapBuilder.CITY_SOURCE);
                for (var e : drawColorMap.entrySet()) {
                    java.awt.Color c = e.getKey();
                    city.addFill(Color.rgb(c.getRed(), c.getGreen(), c.getBlue()), 1.0,
                            filter_factory.or(e.getValue()));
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