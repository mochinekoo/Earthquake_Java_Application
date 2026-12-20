package mochineko.java.earthquake_application.window;

import javafx.scene.Scene;
import javafx.scene.control.ColorPicker;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class ColorPickerWindow extends Stage {

    private final Scene scene;
    private final ColorPicker colorPicker;

    public ColorPickerWindow() {
        this.colorPicker = new ColorPicker();
        this.scene = new Scene(colorPicker);
        initWindow();
    }

    public ColorPickerWindow(Color color) {
        this.colorPicker = new ColorPicker(color);
        this.scene = new Scene(colorPicker);
        initWindow();
    }

    public void initWindow() {
        setScene(scene);
    }

    public ColorPicker getColorPicker() {
        return colorPicker;
    }

}
