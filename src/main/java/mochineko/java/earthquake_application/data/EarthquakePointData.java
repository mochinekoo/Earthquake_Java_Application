package mochineko.java.earthquake_application.data;

import org.checkerframework.checker.nullness.qual.NonNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import mochineko.java.earthquake_application.status.EarthquakeScaleType;

import org.jetbrains.annotations.Nullable;

public class EarthquakePointData {

    private String addr; //観測点名
    private String pref; //都道府県
    private int scale; //震度

    public EarthquakePointData(String addr, String pref, int scale) {
        this.addr = addr;
        this.pref = pref;
        this.scale = scale;
    }

    /**
     * 都道府県を返す関数
     * @return 文字列で返す（例：石川県）
     */
    public String getPref() {
        return pref;
    }

    /**
     *  観測点名を取得する関数
     * @return 文字列で返す（例：輪島市鳳至町）
     */
    public String getAddr() {
        return addr;
    }

    /**
     * 震度を生のデータで返す関数
     * @return intで返す
     */
    public int getScale() {
        return scale;
    }

    /**
     * 震度を変換されたデータで返す関数
     * @return {@link EarthquakeScaleType}　で返す
     */
    public EarthquakeScaleType getScaleType() {
        return EarthquakeScaleType.convertP2PAPI(scale);
    }


    /**
     * 震度ごとの観測地点のデータです。
     * @return {@link Map} で返します。
     */
    @Nullable
    public static Map<EarthquakeScaleType, List<EarthquakePointData>> getScaleMap(List<EarthquakePointData> points) {
        Map<EarthquakeScaleType, List<EarthquakePointData>> map = new TreeMap<>(Comparator.comparingInt(EarthquakeScaleType::getP2PRawData));
        for (EarthquakePointData point : points) {
            if (!map.containsKey(point.getScaleType())) {
                map.put(point.getScaleType(), new ArrayList<>());
            }
            List<EarthquakePointData> list = map.get(point.getScaleType());
            list.add(point);
        }
        return map;
    }

    /**
     * 震度ごと+都道府県ごとのデータです。
     * @return {@link Map} で返します。
     */
    @Nullable
    public static Map<EarthquakeScaleType, Map<String, List<EarthquakePointData>>> getScalePrefMap(List<EarthquakePointData> points) {
        Map<EarthquakeScaleType, Map<String, List<EarthquakePointData>>> map = new TreeMap<>(Comparator.comparingInt(EarthquakeScaleType::getP2PRawData).reversed());

        var scaleMap = getScaleMap(points);
        for (var entry : scaleMap.entrySet()) {
            var scale = entry.getKey();
            if (!map.containsKey(scale)) {
                map.put(scale, new TreeMap<>());
            }
            var pointList = entry.getValue();
            for (var point : pointList) {
                var prefMapData = map.get(scale);
                var pref = point.getPref();
                if (!prefMapData.containsKey(pref)) {
                    prefMapData.put(pref, new ArrayList<>());
                }
                var prefPointData = prefMapData.get(pref);
                prefPointData.add(point);
            }
        }
        return map;
    }

}
