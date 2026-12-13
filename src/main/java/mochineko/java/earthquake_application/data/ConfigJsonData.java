package mochineko.java.earthquake_application.data;

import javafx.scene.text.Font;
import org.jetbrains.annotations.Nullable;

public class ConfigJsonData implements DeserializedJson {

    public String font_name;
    public float window_opacity;

    public ConfigJsonData() {
    }

    public String getFontName() {
        return font_name;
    }

    public Font getFont() {
        var font = Font.font("メイリオ");
        if (font_name != null) {
            var getFont = Font.font(font_name);
            if (getFont != null) {
                font = getFont;
            }
        }
        return font;
    }

    public float getWindowOpacity() {
        return window_opacity;
    }
}
