package mochineko.java.earthquake_application.status;

import java.awt.*;
import java.util.Map;

public enum TsunamiGrade {

    MAJOR_WARNING("大津波警報", new Color(107, 26, 159)),
    WARNING("津波警報", Color.RED),
    WATCH("津波注意報", Color.YELLOW),
    UNKNOWN("不明", null);

    public static final Map<String, TsunamiGrade> p2p_convert = Map.ofEntries(
            Map.entry("MajorWarning", TsunamiGrade.MAJOR_WARNING),
            Map.entry("Warning", TsunamiGrade.WARNING),
            Map.entry("Watch", TsunamiGrade.WATCH),
            Map.entry("Unknown", TsunamiGrade.UNKNOWN)
    );

    private final String name;
    private final Color color;

    TsunamiGrade(String name, Color color) {
        this.name = name;
        this.color = color;
    }

    public String getName() {
        return name;
    }

    public Color getColor() {
        return color;
    }

    public static TsunamiGrade getGradeType(float meter) {
        if (meter > 3.0) {
            return MAJOR_WARNING;
        }
        else if (meter > 1.0 && meter <= 3.0) {
            return WARNING;
        }
        else if (meter > 0.2 && meter <= 1.0) {
            return WATCH;
        }
        return null;
    }

    public static TsunamiGrade convertP2PAPI(String grade) {
        return p2p_convert.getOrDefault(grade, UNKNOWN);
    }

}
