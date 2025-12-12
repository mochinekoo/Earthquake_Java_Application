package mochineko.java.earthquake_application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import mochineko.java.earthquake_application.manager.DrawMapBuilder;
import org.geotools.api.filter.FilterFactory;
import org.geotools.api.filter.expression.PropertyName;
import org.geotools.factory.CommonFactoryFinder;

import java.awt.*;
import java.io.IOException;
import java.util.Arrays;
import java.util.Map;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/mainWindow.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        stage.setTitle("メインウィンドウ");
        stage.setScene(scene);
        stage.show();

        new Thread(() -> {
            FilterFactory filter_factory = CommonFactoryFinder.getFilterFactory();
            PropertyName nameProperty = filter_factory.property("name".trim());
            try {
                DrawMapBuilder.createCustomTsunamiMap(null,
                        Map.of(
                                Color.YELLOW,
                                Arrays.asList(
                                        filter_factory.equals(nameProperty, filter_factory.literal("宮城県".trim())),
                                        filter_factory.equals(nameProperty, filter_factory.literal("岩手県".trim())),
                                        filter_factory.equals(nameProperty, filter_factory.literal("北海道太平洋沿岸東部".trim()))
                                ),
                                Color.RED,
                                Arrays.asList(
                                        filter_factory.equals(nameProperty, filter_factory.literal("北海道太平洋沿岸中部".trim())),
                                        filter_factory.equals(nameProperty, filter_factory.literal("青森県太平洋沿岸".trim()))
                                )
                        )
                );
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }).start();
    }

    public static void main(String[] args) {
        launch();
    }
}