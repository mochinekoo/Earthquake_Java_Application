package mochineko.java.earthquake_application;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import mochineko.java.earthquake_application.api.P2PEarthquakeAPI;
import mochineko.java.earthquake_application.data.ConfigJsonData;
import mochineko.java.earthquake_application.manager.DrawMapBuilder;
import mochineko.java.earthquake_application.manager.JsonManager;
import mochineko.java.earthquake_application.status.EarthquakeScaleType;
import mochineko.java.earthquake_application.status.FileType;
import mochineko.java.earthquake_application.window.SettingWindow;
import org.geotools.api.filter.Filter;
import org.geotools.api.filter.FilterFactory;
import org.geotools.api.filter.expression.PropertyName;
import org.geotools.factory.CommonFactoryFinder;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.util.*;

public class WindowController {

    private static final FilterFactory filter_factory = CommonFactoryFinder.getFilterFactory();

    public Menu fileMenu;
    public MenuItem closeMenuItem;
    public ImageView windowViewImage;
    public Menu helpMenu;
    public MenuItem aboutMenuItem;
    public MenuBar MenuBar;
    public MenuItem settingMenuItem;
    public AnchorPane WindowPane;

    @FXML
    public void initialize() {
        var jsonManager = JsonManager.getInstance(FileType.CONFIG);
        ConfigJsonData jsonData = (ConfigJsonData) jsonManager.getDeserializedJson();
        WindowPane.setBackground(Background.fill(Color.rgb(255, 255, 255, jsonData.getWindowOpacity())));
        initDrawMap();
    }

    public void initDrawMap() {
        new Thread(() -> {
            DrawMapBuilder.Init();
            PropertyName nameProperty = filter_factory.property("regionname".trim());
            Set<String> prefSet = new LinkedHashSet<>();
            P2PEarthquakeAPI api = P2PEarthquakeAPI.GetAPI().get(2);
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

                List<Filter> filterList = new ArrayList<>(prefSet.stream()
                        .<Filter>map(p -> filter_factory.equals(filter_factory.property("name"), filter_factory.literal(p)))
                        .toList());
                filterList.remove(filter_factory.equals(filter_factory.property("name"), filter_factory.literal("東京都")));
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

                    windowViewImage.setImage(new ImageView(wr).getImage());
                    windowViewImage.setPreserveRatio(true);
                });
            } catch (IOException e) {
                throw new RuntimeException(e);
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