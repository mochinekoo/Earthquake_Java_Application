package mochineko.java.earthquake_application.controller.window;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import mochineko.java.earthquake_application.Main;
import mochineko.java.earthquake_application.api.P2PEarthquakeAPI;
import mochineko.java.earthquake_application.manager.EarthquakeAppEvent;
import mochineko.java.earthquake_application.manager.EarthquakeAppEventListener;
import mochineko.java.earthquake_application.manager.EventManager;
import mochineko.java.earthquake_application.window.EarthquakeHistoryWindow;

public class EarthquakeHistoryWindowController implements EarthquakeAppEventListener {
    public VBox EarthquakeHistoryBox;

    @FXML
    public void initialize() {
        EventManager.addListener(this);

        new Thread() {
            @Override
            public void run() {
                var apiList = P2PEarthquakeAPI.GetAPI();
                Platform.runLater(() -> {
                    for (var api : apiList) {
                        var box = EarthquakeHistoryWindow.createEarthquakeBox(api.getEarthquake());
                        EarthquakeHistoryBox.getChildren().add(box);
                    }
                });
            }
        }.start();
    }

    @EarthquakeAppEvent
    public void onUpdate(P2PEarthquakeAPI api) {
        if (api.getCode() == 555 || api.getCode() == 561 || api.getCode() == 9611) {
            Main.APP_LOGGER.warning("[Earthquake_History] 受信対象外：" + api.getCode());
            return;
        }

        Platform.runLater(() -> {
            var child = EarthquakeHistoryBox.getChildren();
            child.add(0, EarthquakeHistoryWindow.createEarthquakeBox(api.getEarthquake()));
        });
    }
}
