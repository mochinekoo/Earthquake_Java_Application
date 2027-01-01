package mochineko.java.earthquake_application.controller;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ScrollBar;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import mochineko.java.earthquake_application.data.ConfigJsonData;
import mochineko.java.earthquake_application.manager.JsonManager;
import mochineko.java.earthquake_application.status.FileType;
import mochineko.java.earthquake_application.window.ColorPickerWindow;
import mochineko.java.earthquake_application.window.FontSelectWindow;

import java.io.File;

public class SettingWindowController {

    @FXML public Button FontSelectButton;
    @FXML public Text FontNameText;
    @FXML public Text MainWindowOpacityNowText;
    @FXML public ScrollBar MainWindowOpacityScrollBar;
    @FXML public Button PrefColorSelectButton;

    public Color prefColor;
    public Color oceanColor;
    public String fontName;
    @FXML public Button OceanColorSelectButton;
    @FXML public Button EEWPrefShapeSelectButton;
    @FXML public Button PrefShapeSelectButton;
    @FXML public Button CityShapeSelectButton;
    @FXML public Button TsunamiShapeSelectButton;
    @FXML public Button LocalEEWShapeSelectButton;

    public File EEW_MAP_FILE = null;
    public File EEW_PREF_MAP_FILE = null;
    public File PREF_MAP_FILE = null;
    public File TSUNAMI_MAP_FILE = null;
    public File CITY_MAP_FILE = null;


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

        EEW_MAP_FILE = jsonData.shape_file.EEW_MAP_FILE != null ? jsonData.shape_file.getEEWMapFile() : null;
        EEW_PREF_MAP_FILE = jsonData.shape_file.EEW_PREF_MAP_FILE != null ? jsonData.shape_file.getEEWPrefMapFile() : null;
        PREF_MAP_FILE = jsonData.shape_file.PREF_MAP_FILE != null ? jsonData.shape_file.getPrefMapFile() : null;
        TSUNAMI_MAP_FILE = jsonData.shape_file.TSUNAMI_MAP_FILE != null ? jsonData.shape_file.getTsunamiMapFile() : null;
        CITY_MAP_FILE = jsonData.shape_file.CITY_MAP_FILE != null ? jsonData.shape_file.getCityMapFile() : null;
    }

    public void onClick(ActionEvent actionEvent) {
        var source = actionEvent.getSource();
        if (source == null) return;
        if (!(source instanceof Button button)) return;
        switch (button.getId()) {
            case "FontSelectButton": {
                var fontWindow = new FontSelectWindow();
                fontWindow.setOnCloseRequest((value) -> {
                    var controller = fontWindow.getController();
                    this.fontName = controller.FontNameField.getText();
                });
                fontWindow.show();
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
            case "LocalEEWShapeSelectButton": {
                var fileChose = new FileChooser();
                var result = fileChose.showOpenDialog(null);
                if (result != null) {
                    EEW_MAP_FILE = result;
                }
                break;
            }
            case "EEWPrefShapeSelectButton": {
                var fileChose = new FileChooser();
                var result = fileChose.showOpenDialog(null);
                if (result != null) {
                    EEW_PREF_MAP_FILE = result;
                }
                break;
            }
            case "PrefShapeSelectButton": {
                var fileChose = new FileChooser();
                var result = fileChose.showOpenDialog(null);
                if (result != null) {
                    PREF_MAP_FILE = result;
                }
                break;
            }
            case "CityShapeSelectButton": {
                var fileChose = new FileChooser();
                var result = fileChose.showOpenDialog(null);
                if (result != null) {
                    CITY_MAP_FILE = result;
                }
                break;
            }
            case "TsunamiShapeSelectButton": {
                var fileChose = new FileChooser();
                var result = fileChose.showOpenDialog(null);
                if (result != null) {
                    TSUNAMI_MAP_FILE = result;
                }
                break;
            }
        }
    }
}
