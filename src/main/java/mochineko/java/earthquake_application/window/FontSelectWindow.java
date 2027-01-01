package mochineko.java.earthquake_application.window;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import mochineko.java.earthquake_application.controller.window.FontSelectWindowController;

import java.io.IOException;

public class FontSelectWindow extends Stage {

    private FontSelectWindowController controller;

    public FontSelectWindow() {
        init();
    }

    public void init() {
        initWindow();
        initEvent();
    }

    public void initWindow() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/window/fontselect_window.fxml"));
        Parent parent = null;
        try {
            parent = fxmlLoader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Scene scene = new Scene(parent, 320, 240);
        setTitle("フォント");
        setScene(scene);
        this.controller = fxmlLoader.getController();
    }

    public void initEvent() {
    }

    public FontSelectWindowController getController() {
        return controller;
    }
}
