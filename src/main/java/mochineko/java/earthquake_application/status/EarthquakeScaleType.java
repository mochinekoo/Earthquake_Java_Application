package mochineko.java.earthquake_application.status;

import javafx.scene.paint.Color;
import java.util.Map;
import java.util.stream.Collectors;

public enum EarthquakeScaleType {

    ZERO("震度0", "0", Color.WHITE),
    ONE("震度1", "1", Color.GRAY),
    TWO("震度2", "2", Color.rgb(30, 110, 230)),
    THREE("震度3", "3", Color.rgb(139, 233, 24)),
    FOUR("震度4", "4", Color.rgb(247, 247, 98)),
    FIVE_LOW("震度5弱", "5弱", Color.rgb(252, 150, 47)),
    FIVE_HIGH("震度5強", "5強", Color.rgb(211, 105, 0)),
    SIX_LOW("震度6弱", "6弱", Color.rgb(253, 67, 67)),
    SIX_HIGH("震度6強", "6強", Color.rgb(232, 0, 0)),
    SEVEN("震度7", "7", Color.rgb(137, 0, 45)),
    NODATA("震度5弱以上と推定", "5弱以上と推定", Color.WHITE),
    UNKNOWN("不明", "不明", Color.WHITE);

    private static final Map<Integer, EarthquakeScaleType> p2pAPI_convert = Map.ofEntries(
            Map.entry(-1, UNKNOWN),
            Map.entry(10, ONE),
            Map.entry(20, TWO),
            Map.entry(30, THREE),
            Map.entry(40, FOUR),
            Map.entry(45, FIVE_LOW),
            Map.entry(46, NODATA),
            Map.entry(50, FIVE_HIGH),
            Map.entry(55, SIX_LOW),
            Map.entry(60, SIX_HIGH),
            Map.entry(70, SEVEN)
    );

    private final String name;
    private final String shortName;
    private final Color color;

    EarthquakeScaleType(String name, String shortName, Color color) {
        this.name = name;
        this.shortName = shortName;
        this.color = color;
    }

    public String getName() {
        return name;
    }

    public int getP2PRawData() {
        Map<EarthquakeScaleType, Integer> map = p2pAPI_convert.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));
        return map.getOrDefault(this, -1);
    }

    public static EarthquakeScaleType convertP2PAPI(int scale) {
        return p2pAPI_convert.getOrDefault(scale, UNKNOWN);
    }

    public Color getColor() {
        return color;
    }

    public String getShortName() {
        return shortName;
    }
}
