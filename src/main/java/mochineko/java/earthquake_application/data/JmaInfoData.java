package mochineko.java.earthquake_application.data;

import mochineko.java.earthquake_application.status.JmaEarthquakeCorrectType;
import mochineko.java.earthquake_application.status.JmaEarthquakeIssueType;
import org.checkerframework.checker.nullness.qual.NonNull;

import org.jetbrains.annotations.Nullable;

public class JmaInfoData {

    private final String source;
    private final String time;
    private final String type;
    private final String correct;

    public JmaInfoData(String source, String time, String type, String correct) {
        this.source = source;
        this.time = time;
        this.type = type;
        this.correct = correct;
    }

    /**
     *　情報の発表元
     */
    @Nullable
    public String getSource() {
        return source;
    }

    /**
     * 情報の発表時間
     * @return {@link String} で返す
     */
    @NonNull
    public String getRawTime() {
        return time;
    }

    /**
     * 発表の種類
     * @return {@link JmaEarthquakeIssueType} で返す。
     */
    @NonNull
    public JmaEarthquakeIssueType getIssueType() {
        return JmaEarthquakeIssueType.convertP2PAPI(type);
    }

    /**
     * 訂正の有無
     * @return {@link JmaEarthquakeIssueType} で返す
     */
    public JmaEarthquakeCorrectType getCorrectType() {
        return JmaEarthquakeCorrectType.convertP2PAPI(correct);
    }

}
