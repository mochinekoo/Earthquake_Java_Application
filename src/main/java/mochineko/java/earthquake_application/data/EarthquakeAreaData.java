package mochineko.java.earthquake_application.data;

import mochineko.java.earthquake_application.status.EarthquakeScaleType;

public class EarthquakeAreaData {

    private final String arrivalTime;
    private final String name;
    private final String pref;
    private final int scaleFrom;
    private final int scaleTo;

    public EarthquakeAreaData(String arrivalTime, String name, String pref, int scaleFrom, int scaleTo) {
        this.arrivalTime = arrivalTime;
        this.name = name;
        this.pref = pref;
        this.scaleFrom = scaleFrom;
        this.scaleTo = scaleTo;
    }

    public String getArrivalTime() {
        return arrivalTime;
    }

    public String getName() {
        return name;
    }

    public String getPref() {
        return pref;
    }

    public int getRawScaleFrom() {
        return scaleFrom;
    }

    public EarthquakeScaleType getScaleFrom() {
        return EarthquakeScaleType.convertP2PAPI(scaleFrom);
    }

    public int getRawScaleTo() {
        return scaleTo;
    }

    public EarthquakeScaleType getScaleTo() {
        return EarthquakeScaleType.convertP2PAPI(scaleTo);
    }

}
