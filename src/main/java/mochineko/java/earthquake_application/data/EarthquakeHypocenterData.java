package mochineko.java.earthquake_application.data;

public class EarthquakeHypocenterData {

    private final int depth;
    private final float latitude;
    private final float longitude;
    private final float magnitude;
    private final String name;
    private final String reduceName;

    public EarthquakeHypocenterData(int depth, float latitude, float longitude, float magnitude, String name, String reduceName) {
        this.depth = depth;
        this.latitude = latitude;
        this.longitude = longitude;
        this.magnitude = magnitude;
        this.name = name;
        this.reduceName = reduceName;
    }

    /**
     * 深さを返す関数
     * @return int型で返し、震源情報が存在しない場合は-1を返す。ごく浅いは0。
     */
    public int getDepth() {
        return depth;
    }

    /**
     * 緯度を返す関数
     * @return float型で返し、震源情報が存在しない場合は-200を返す
     */
    public float getLatitude() {
        return latitude;
    }

    /**
     * 経度を返す関数
     * @return float型で返し、震源情報が存在しない場合は-200を返す
     */
    public float getLongitude() {
        return longitude;
    }

    /**
     *　マグニチュードを返す関数
     * @return float型で返し、震源情報が存在しない場合は-1を返す
     */
    public float getMagnitude() {
        return magnitude;
    }

    /**
     * 震源名を返す関数
     */
    public String getName() {
        return name;
    }

    public String getReduceName() { return reduceName;}

}
