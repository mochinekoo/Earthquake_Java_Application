package mochineko.java.earthquake_application;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import mochineko.java.earthquake_application.data.ConfigJsonData;
import mochineko.java.earthquake_application.manager.JsonManager;
import mochineko.java.earthquake_application.status.FileType;
import mochineko.java.earthquake_application.window.SettingWindow;

public class WindowController {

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