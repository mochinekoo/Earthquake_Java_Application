package mochineko.java.earthquake_application;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;

public class WindowController {

    public Menu fileMenu;
    public MenuItem closeMenuItem;

    @FXML
    private void onMenuClick(ActionEvent event) {
        MenuItem source = (MenuItem) event.getSource();
        if (source.getText().equalsIgnoreCase("閉じる")) {
            System.exit(0);
        }
    }
}