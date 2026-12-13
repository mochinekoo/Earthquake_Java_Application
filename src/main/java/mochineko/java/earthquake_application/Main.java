package mochineko.java.earthquake_application;

import javafx.application.Application;
import javafx.application.Platform;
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

    public static final Logger APP_LOGGER = Logger.getLogger("EarthquakeApp");
    private static final FilterFactory filter_factory = CommonFactoryFinder.getFilterFactory();

    @Override
    public void start(Stage stage) throws IOException {

        for (var fileType : FileType.values()) {
            JsonManager.getInstance(fileType).createJson();
        }
        var jsonManager = JsonManager.getInstance(FileType.CONFIG);
        ConfigJsonData jsonData = (ConfigJsonData) jsonManager.getDeserializedJson();

        DrawMapBuilder.Init();
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/mainWindow.fxml"));
        Parent parent = fxmlLoader.load();
        Scene scene = new Scene(parent, 320, 240);
        scene.setFill(Color.rgb(255, 255, 255, jsonData.getWindowOpacity()));
        parent.setStyle("-fx-background-color: transparent;");
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.setTitle("メインウィンドウ");
        stage.setScene(scene);
        stage.show();
        WindowController controller = fxmlLoader.getController();
        controller.windowViewImage.fitWidthProperty().bind(scene.widthProperty());
        controller.windowViewImage.fitHeightProperty().bind(scene.heightProperty());
        new TsunamiInfoWindow(stage);
        new EarthquakeHistoryWindow(stage);

        new Thread(() -> {
            long t = System.nanoTime();
            PropertyName nameProperty = filter_factory.property("regionname".trim());
            Set<String> prefSet = new LinkedHashSet<>();
            P2PEarthquakeAPI api = P2PEarthquakeAPI.GetAPI().get(0);
            try {
                var earthquake1 = api.getEarthquake();
                var hy = earthquake1.getHypocenter();
                Map<java.awt.Color, List<Filter>> drawColorMap = new HashMap<>();
                for (var entry : api.getScaleMap().entrySet()) {
                    EarthquakeScaleType scaleType = entry.getKey();

                    if (!drawColorMap.containsKey(scaleType.getColor())) {
                        drawColorMap.put(scaleType.getColor(), new ArrayList<>());
                    }

                    for (var point : entry.getValue()) {
                        var colorFilter = drawColorMap.get(scaleType.getColor());
                        String pref = point.getPref();
                        String addr = point.getAddr();
                        String addrSplit = "";
                        if (addr.contains("市")) {
                            addrSplit = addr.substring(0, addr.indexOf("市") + 1);
                        }
                        else if (addr.contains("町")) {
                            addrSplit = addr.substring(0, addr.indexOf("町") + 1);
                        }
                        else if (addr.contains("村")) {
                            addrSplit = addr.substring(0, addr.indexOf("村") + 1);
                        }
                        else if (addr.contains("区")) {
                            addrSplit = addr.substring(0, addr.indexOf("区") + 1);
                        }
                        String format = (pref + addrSplit).trim();
                        prefSet.add(pref.trim());

                        System.out.println(pref + "\n" + addr + "\n" + addrSplit + "\n" + format);

                        colorFilter.add(filter_factory.equals(nameProperty, filter_factory.literal(format)));
                    }
                }

                List<Filter> filterList = prefSet.stream()
                        .<Filter>map(p -> filter_factory.equals(filter_factory.property("name"), filter_factory.literal(p)))
                        .toList();
                var image = DrawMapBuilder.createCityMap(filterList, drawColorMap, hy.getLatitude(), hy.getLongitude());
                File file = new File("tsunami.png");
                ImageIO.write(image, "png", file);

                //ByteArrayOutputStream os = new ByteArrayOutputStream();
                //ImageIO.write(image, "png", os);
                //InputStream is = new ByteArrayInputStream(os.toByteArray());

                Platform.runLater(() -> {
                    WritableImage wr = new WritableImage(image.getWidth(), image.getHeight());
                    PixelWriter pw = wr.getPixelWriter();
                    for (int x = 0; x < image.getWidth(); x++) {
                        for (int y = 0; y < image.getHeight(); y++) {
                            pw.setArgb(x, y, image.getRGB(x, y));
                        }
                    }

                    controller.windowViewImage.setImage(new ImageView(wr).getImage());
                    controller.windowViewImage.setPreserveRatio(true);
                });
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }).start();

        stage.setOnCloseRequest(event -> {
            System.exit(0);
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

    public static void main(String[] args) {
        launch();
    }
}