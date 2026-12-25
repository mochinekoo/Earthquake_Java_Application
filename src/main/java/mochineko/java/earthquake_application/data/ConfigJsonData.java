package mochineko.java.earthquake_application.data;

import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import org.jetbrains.annotations.Nullable;

import java.io.File;

public class ConfigJsonData implements DeserializedJson {

    public String font_name;
    public float window_opacity;
    public String pref_color;
    public String ocean_color;
    public ShapeFile shape_file;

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

    public ShapeFile getShapeFile() {
        return shape_file;
    }

    public static class ShapeFile {
        public String EEW_MAP_FILE;
        public String EEW_PREF_MAP_FILE;
        public String PREF_MAP_FILE;
        public String TSUNAMI_MAP_FILE;
        public String CITY_MAP_FILE;

        public File getEEWMapFile() { return new File(EEW_MAP_FILE); }
        public File getPrefMapFile() { return new File(PREF_MAP_FILE); }
        public File getEEWPrefMapFile() { return new File(EEW_PREF_MAP_FILE); }
        public File getTsunamiMapFile() { return new File(TSUNAMI_MAP_FILE); }
        public File getCityMapFile() { return new File(CITY_MAP_FILE); }
    }
}
