package mochineko.java.earthquake_application.data;

import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import org.jetbrains.annotations.Nullable;

public class ConfigJsonData implements DeserializedJson {

    public String font_name;
    public float window_opacity;
    public String pref_color;
    public String ocean_color;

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

    public Color getPrefColor() {
        try {
            return Color.web(pref_color);
        } catch (IllegalArgumentException e) {
            return Color.WHITESMOKE;
        }
    }

    public Color getOceanColor() {
        try {
            return Color.web(ocean_color);
        } catch (IllegalArgumentException e) {
            return Color.WHITESMOKE;
        }
    }
}
