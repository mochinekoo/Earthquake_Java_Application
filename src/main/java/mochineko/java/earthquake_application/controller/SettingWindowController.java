package mochineko.java.earthquake_application.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.text.Text;
import mochineko.java.earthquake_application.data.ConfigJsonData;
import mochineko.java.earthquake_application.manager.JsonManager;
import mochineko.java.earthquake_application.status.FileType;
import mochineko.java.earthquake_application.window.FontSelectWindow;

public class SettingWindowController {

    @FXML public Button FontSelectButton;
    @FXML public Text FontNameText;

    @FXML
    public void initialize() {
        var jsonManager = JsonManager.getInstance(FileType.CONFIG);
        ConfigJsonData jsonData = (ConfigJsonData) jsonManager.getDeserializedJson();
        FontNameText.setText("現在のフォント：" + jsonData.getFontName());
    }

    public void onClick(ActionEvent actionEvent) {
        var source = actionEvent.getSource();
        if (source == null) return;
        if (!(source instanceof Button button)) return;
        switch (button.getId()) {
            case "FontSelectButton": {
                new FontSelectWindow(null).show();
                break;
            }
        }
    }
}
