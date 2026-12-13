package mochineko.java.earthquake_application.window;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Background;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import mochineko.java.earthquake_application.Main;
import mochineko.java.earthquake_application.api.P2PEarthquakeAPI;
import mochineko.java.earthquake_application.controller.EarthquakeHistoryWindowController;
import mochineko.java.earthquake_application.data.ConfigJsonData;
import mochineko.java.earthquake_application.data.EarthquakeHypocenterData;
import mochineko.java.earthquake_application.data.EarthquakeInfoData;
import mochineko.java.earthquake_application.manager.JsonManager;
import mochineko.java.earthquake_application.status.EarthquakeScaleType;
import mochineko.java.earthquake_application.status.FileType;

import java.awt.*;
import java.io.IOException;

public class EarthquakeHistoryWindow extends Stage  {

    private EarthquakeHistoryWindowController controller;

    public EarthquakeHistoryWindow(Stage parentStage) throws IOException {
        init();
    }

    public void init() {
        try {
            initWindow();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void initWindow() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/earthquakehistory_window.fxml"));
        Parent parent = fxmlLoader.load();
        Scene scene = new Scene(parent, 320, 240);
        setTitle("過去の地震情報");
        setScene(scene);
        show();
        this.controller = fxmlLoader.getController();

        new Thread() {
            @Override
            public void run() {
                var apiList = P2PEarthquakeAPI.GetAPI();
                Platform.runLater(() -> {
                    Main.APP_LOGGER.info("a");
                    for (var api : apiList) {

                        VBox vBox = createEarthquakeVBox(api.getEarthquake());
                        controller.EarthquakeHistoryBox.getChildren().add(vBox);
                        Main.APP_LOGGER.info(String.valueOf(controller.EarthquakeHistoryBox.getChildren().size()));
                    }
                });
            }
        }.start();
    }

    public static VBox createEarthquakeVBox(EarthquakeInfoData infoData) {
        var jsonManager = JsonManager.getInstance(FileType.CONFIG);
        ConfigJsonData jsonData = (ConfigJsonData) jsonManager.getDeserializedJson();
        var font = jsonData.getFont();

        EarthquakeHypocenterData hypocenterData = infoData.getHypocenter();
        var maxScale = infoData.getMaxScaleType();
        var time = infoData.getTime();
        var name = hypocenterData.getName();
        // var lat = hypocenterData.getLatitude();
        // var lon = hypocenterData.getLongitude();
        var magnitude = hypocenterData.getMagnitude();
        var depth = hypocenterData.getDepth();
        var color = maxScale.getPaintColor();

        VBox vBox = new VBox();
        VBox.setMargin(vBox, new Insets(0.0f, 0.0f, 10.0f, 0.0f));
        vBox.setBackground(Background.fill(color));
        var timeText = new Text();
        timeText.setFont(font);
        timeText.setText(time);
        var nameText = new Text();
        nameText.setFont(font);
        nameText.setText(name);
        var magnitudeText = new Text();
        magnitudeText.setFont(font);
        magnitudeText.setText(String.valueOf(magnitude));
        var depthText = new Text();
        depthText.setFont(font);
        depthText.setText(String.valueOf(depth));

        vBox.getChildren().addAll(nameText, magnitudeText, depthText);

        return vBox;
    }

}
