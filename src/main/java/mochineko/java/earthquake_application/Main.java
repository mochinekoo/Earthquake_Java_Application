package mochineko.java.earthquake_application;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import mochineko.java.earthquake_application.api.P2PTsunamiAPI;
import mochineko.java.earthquake_application.manager.DrawMapBuilder;
import mochineko.java.earthquake_application.status.TsunamiGrade;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geotools.api.filter.Filter;
import org.geotools.api.filter.FilterFactory;
import org.geotools.api.filter.expression.PropertyName;
import org.geotools.factory.CommonFactoryFinder;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.PipedInputStream;
import java.util.*;
import java.util.List;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/mainWindow.fxml"));
        Parent parent = fxmlLoader.load();
        Scene scene = new Scene(parent, 320, 240);
        stage.setTitle("メインウィンドウ");
        stage.setScene(scene);
        stage.show();
        WindowController controller = fxmlLoader.getController();
        controller.rightRec.heightProperty().bind(controller.stackPane.heightProperty());

        new Thread(() -> {
            FilterFactory filter_factory = CommonFactoryFinder.getFilterFactory();
            PropertyName nameProperty = filter_factory.property("name".trim());
            try {
                P2PTsunamiAPI p2PTsunamiAPI = P2PTsunamiAPI.getRawJson()[1];
                @Nullable Map<TsunamiGrade, List<P2PTsunamiAPI.Area>> areaMap = p2PTsunamiAPI.getTsunamiGradeAreas();

                Map<Color, List<Filter>> drawColorMap = new HashMap<>();
                for (Map.Entry<TsunamiGrade, List<P2PTsunamiAPI.Area>> entry : areaMap.entrySet()) {
                    TsunamiGrade key = entry.getKey();
                    List<P2PTsunamiAPI.Area> value = entry.getValue();
                    if (!drawColorMap.containsKey(key.getColor())) {
                        drawColorMap.put(key.getColor(), new ArrayList<>());
                    }

                    for (P2PTsunamiAPI.Area area : value) {
                        drawColorMap.get(key.getColor()).add(filter_factory.equals(nameProperty, filter_factory.literal(area.getName().trim())));
                    }
                }

                BufferedImage image = DrawMapBuilder.createCustomTsunamiMap(null, drawColorMap);

                File file = new File("tsunami.png");
                //ImageIO.write(image, "png", file);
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
                    controller.windowViewImage.fitWidthProperty().bind(controller.stackPane.widthProperty().subtract(controller.rightRec.widthProperty()));
                    controller.windowViewImage.fitHeightProperty().bind(controller.stackPane.heightProperty().subtract(controller.rightRec.heightProperty()));
                });
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }).start();
    }

    public static void main(String[] args) {
        launch();
    }
}