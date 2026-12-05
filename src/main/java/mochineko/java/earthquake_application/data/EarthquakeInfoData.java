package mochineko.java.earthquake_application.data;

import org.checkerframework.checker.nullness.qual.NonNull;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import mochineko.java.earthquake_application.status.EarthquakeScaleType;

import org.jetbrains.annotations.Nullable;

public class EarthquakeInfoData {

    private final String domesticTsunami;
    private final String foreignTsunami;
    private final EarthquakeHypocenterData hypocenter;
    private final int maxScale;
    private final String time;
    private final String condition;

    public EarthquakeInfoData(String domesticTsunami, String foreignTsunami, EarthquakeHypocenterData hypocenter, int maxScale, String time, String condition) {
        this.domesticTsunami = domesticTsunami;
        this.foreignTsunami = foreignTsunami;
        this.hypocenter = hypocenter;
        this.maxScale = maxScale;
        this.time = time;
        this.condition = condition;
    }

    public String getCondition() { return condition; }

    /**
     * 国内への津波の有無を返す関数
     */
    @Nullable
    public String getDomesticTsunami() {
        return domesticTsunami;
    }

    /**
     * 海外での津波の有無を返す関数
     */
    @Nullable
    public String getForeignTsunami() {
        return foreignTsunami;
    }

    @Nullable
    public EarthquakeHypocenterData getHypocenter() {
        return hypocenter;
    }

    /**
     * 最大震度を返す関数。
     * @apiNote 震度情報が存在しない場合は、-1を返す。
     */
    @Nullable
    public int getMaxScale() {
        return maxScale;
    }

    /**
     * 最大震度を変換された形で返す関数
     */
    @Nullable
    public EarthquakeScaleType getMaxScaleType() {
        return EarthquakeScaleType.convertP2PAPI(maxScale);
    }

    /**
     * 地震の発生時刻
     */
    @Nullable
    public String getTime() {
        return time;
    }

    @Nullable
    public LocalDateTime getDateTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
        return LocalDateTime.parse(time, formatter);
    }

}
