package mochineko.java.earthquake_application.status;

import java.awt.*;

public enum TsunamiGrade {

    MajorWarning("大津波警報", new Color(107, 26, 159)),
    Warning("津波警報", Color.RED),
    Watch("津波注意報", Color.YELLOW),
    Unknown("不明", null);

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
}
