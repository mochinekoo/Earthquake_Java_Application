package mochineko.java.earthquake_application.controller;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ScrollBar;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import mochineko.java.earthquake_application.data.ConfigJsonData;
import mochineko.java.earthquake_application.manager.JsonManager;
import mochineko.java.earthquake_application.status.FileType;
import mochineko.java.earthquake_application.window.ColorPickerWindow;
import mochineko.java.earthquake_application.window.FontSelectWindow;

public class SettingWindowController {

    @FXML public Button FontSelectButton;
    @FXML public Text FontNameText;
    @FXML public Text MainWindowOpacityNowText;
    @FXML public ScrollBar MainWindowOpacityScrollBar;
    @FXML public Button PrefColorSelectButton;

    public Color prefColor;
    public Color oceanColor;
    public Button OceanColorSelectButton;

    @FXML
    public void initialize() {
        var jsonManager = JsonManager.getInstance(FileType.CONFIG);
        ConfigJsonData jsonData = (ConfigJsonData) jsonManager.getDeserializedJson();
        FontNameText.setText("現在のフォント：" + jsonData.getFontName());

        MainWindowOpacityScrollBar.valueProperty().addListener((observable, oldValue, newValue) -> {
            MainWindowOpacityNowText.setText(String.format("%.2f", newValue.floatValue() / MainWindowOpacityScrollBar.getMax() ));
        });

        this.prefColor = Color.WHITE;
        this.oceanColor = Color.WHITE;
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
            case "PrefColorSelectButton": {
                var colorPickerWindow = new ColorPickerWindow();
                colorPickerWindow.setOnCloseRequest(event -> {
                    if (!(event.getSource() instanceof ColorPickerWindow window)) return;
                    this.prefColor = window.getColorPicker().getValue();
                });
                colorPickerWindow.show();
                break;
            }
            case "OceanColorSelectButton": {
                var colorPickerWindow = new ColorPickerWindow();
                colorPickerWindow.setOnCloseRequest(event -> {
                    if (!(event.getSource() instanceof ColorPickerWindow window)) return;
                    this.oceanColor = window.getColorPicker().getValue();
                });
                colorPickerWindow.show();
                break;
            }
        }
    }
}
