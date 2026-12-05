package mochineko.java.earthquake_application;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

public class WindowController {

    public Menu fileMenu;
    public MenuItem closeMenuItem;
    public ImageView windowViewImage;
    public Menu helpMenu;
    public MenuItem aboutMenuItem;

    @FXML
    private void onMenuClick(ActionEvent event) {
        MenuItem source = (MenuItem) event.getSource();
        if (source == null) return;
        Menu parent = source.getParentMenu();
        if (parent == null) return;

        switch (parent.getText()) {
            case "ファイル": {
                if (source.getText().equalsIgnoreCase("閉じる")) {
                    System.exit(0);
                }
                break;
            }
            case "ヘルプ": {
                if (source.getText().equalsIgnoreCase("このアプリについて")) {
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