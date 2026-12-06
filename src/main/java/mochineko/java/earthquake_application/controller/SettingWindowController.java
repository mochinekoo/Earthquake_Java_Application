package mochineko.java.earthquake_application.controller;

import javafx.event.ActionEvent;
import javafx.scene.control.Button;

public class SettingWindowController {

    public void onClick(ActionEvent actionEvent) {
        var source = actionEvent.getSource();
        if (source == null) return;
        if (!(source instanceof Button button)) return;
        switch (button.getId()) {
            case "FontSelectButton": {
                break;
            }
        }
    }
}
