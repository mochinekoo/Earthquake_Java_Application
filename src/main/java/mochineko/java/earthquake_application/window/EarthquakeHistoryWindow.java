package mochineko.java.earthquake_application.window;

import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import mochineko.java.earthquake_application.api.P2PEarthquakeAPI;
import mochineko.java.earthquake_application.controller.EarthquakeHistoryWindowController;
import mochineko.java.earthquake_application.data.ConfigJsonData;
import mochineko.java.earthquake_application.data.EarthquakeHypocenterData;
import mochineko.java.earthquake_application.data.EarthquakeInfoData;
import mochineko.java.earthquake_application.manager.JsonManager;
import mochineko.java.earthquake_application.status.FileType;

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
    }

    public static Pane createEarthquakeBox(EarthquakeInfoData infoData) {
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
        var color = maxScale.getColor();

        var rootBox = new HBox();
        rootBox.setOnMouseEntered((mouseEvent) -> {
            if ((mouseEvent.getSource() instanceof Pane source)) {
                var scene = source.getScene();
                scene.setCursor(Cursor.HAND);
            }
        });
        rootBox.setOnMouseExited((mouseEvent) -> {
            if ((mouseEvent.getSource() instanceof Pane source)) {
                var scene = source.getScene();
                scene.setCursor(Cursor.DEFAULT);
            }
        });

        VBox.setMargin(rootBox, new Insets(0.0f, 0.0f, 10.0f, 0.0f));
        HBox.setHgrow(rootBox, Priority.ALWAYS);
        rootBox.setBackground(Background.fill(color));
        VBox vBox = new VBox();
        HBox.setMargin(vBox, new Insets(5.0f, 5.0f, 5.0f, 5.0f));
        {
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
            depthText.setText(depth + "km");
            vBox.getChildren().addAll(nameText, magnitudeText, depthText);
        }
        var rightBox = new VBox();
        HBox.setMargin(rightBox, new Insets(5.0f, 5.0f, 5.0f, 5.0f));
        rightBox.setAlignment(Pos.CENTER_RIGHT);
        HBox.setHgrow(rightBox, Priority.ALWAYS);
        rightBox.setMaxWidth(Double.MAX_VALUE);
        {
            var scaleText = new Text();
            scaleText.setText("最大震度" + infoData.getMaxScaleType().getShortName());
            scaleText.setFont(font);
            rightBox.getChildren().addAll(scaleText);
        }

        rootBox.getChildren().addAll(vBox, rightBox);

        return rootBox;
    }

}
