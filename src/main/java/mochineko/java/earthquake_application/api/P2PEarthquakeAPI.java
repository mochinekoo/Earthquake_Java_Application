package mochineko.java.earthquake_application.api;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.charset.StandardCharsets;
import java.util.*;

import mochineko.java.earthquake_application.status.EarthquakeScaleType;
import org.jetbrains.annotations.Nullable;
import javax.net.ssl.HttpsURLConnection;

import mochineko.java.earthquake_application.Main;
import mochineko.java.earthquake_application.data.EarthquakeAreaData;
import mochineko.java.earthquake_application.data.EarthquakeHypocenterData;
import mochineko.java.earthquake_application.data.EarthquakeInfoData;
import mochineko.java.earthquake_application.data.EarthquakePointData;
import mochineko.java.earthquake_application.data.JmaInfoData;

public class P2PEarthquakeAPI {

    private final static Gson gson = new Gson();
    private static final HttpClient httpClient = HttpClient.newHttpClient();

    // 共通
    private EarthquakeInfoData earthquake;
    private JmaInfoData issue;
    private final List<EarthquakePointData> points = new ArrayList<>();
    private final List<EarthquakeAreaData> area = new ArrayList<>();

    // 独自
    private String time;
    private int code;

    public static List<P2PEarthquakeAPI> GetAPI() {
        return GetConvert(getRawJson());
    }

    @Nullable
    public static List<P2PEarthquakeAPI> GetConvert(JsonArray raw) {
        List<P2PEarthquakeAPI> list = new ArrayList<>();
        for (var api : raw) {
            P2PEarthquakeAPI p2p = new P2PEarthquakeAPI();
            JsonObject object = api.getAsJsonObject();
            p2p.code = object.get("code").getAsInt();
            p2p.time = object.get("time").getAsString();

            //　情報元
            if (object.has("issue")) {
                JsonObject issue = object.getAsJsonObject("issue");
                p2p.issue = new JmaInfoData(
                        issue.get("source").getAsString(),
                        issue.get("time").getAsString(),
                        issue.get("type").getAsString(),
                        issue.get("correct").getAsString()
                );
            }

            // 地震情報
            if (object.has("earthquake")) {
                JsonObject earthquake = object.getAsJsonObject("earthquake");
                JsonObject hypocenter = earthquake.getAsJsonObject("hypocenter");
                p2p.earthquake = new EarthquakeInfoData(
                        earthquake.get("domesticTsunami").getAsString(),
                        earthquake.get("foreignTsunami").getAsString(),
                        new EarthquakeHypocenterData(
                                hypocenter.get("depth").getAsInt(),
                                hypocenter.get("latitude").getAsFloat(),
                                hypocenter.get("longitude").getAsFloat(),
                                hypocenter.get("magnitude").getAsFloat(),
                                hypocenter.get("name").getAsString(),
                                hypocenter.has("reduceName") ? hypocenter.get("reduceName").getAsString() : null
                        ),
                        earthquake.get("maxScale").getAsInt(),
                        earthquake.get("time").getAsString(),
                        earthquake.has("condition") ? earthquake.get("condition").getAsString() : null
                );
            }

            // 観測点
            if (object.has("points")) {
                JsonArray pointList = object.getAsJsonArray("points");
                for (var point : pointList) {
                    var pointObj = point.getAsJsonObject();
                    p2p.points.add(new EarthquakePointData(
                            pointObj.get("addr").getAsString(),
                            pointObj.get("pref").getAsString(),
                            pointObj.get("scale").getAsInt()
                    ));
                }
            }


            // エリア
            JsonArray areaList = object.has("areas") ? object.getAsJsonArray("areas") : new JsonArray();
            for (var area : areaList) {
                var areaObj = area.getAsJsonObject();
                p2p.area.add(new EarthquakeAreaData(
                        areaObj.has("arrivalTime") ? areaObj.get("arrivalTime").getAsString() : null,
                        areaObj.has("name") ? areaObj.get("name").getAsString() : null,
                        areaObj.has("pref") ? areaObj.get("pref").getAsString() : null,
                        areaObj.has("scaleFrom") ? areaObj.get("scaleFrom").getAsInt() : -1,
                        areaObj.has("scaleTo") ? areaObj.get("scaleTo").getAsInt() : -1
                ));
            }

            list.add(p2p);
        }

        return list;
    }

    public static JsonArray getRawJson() {
        try {
            URL url = new URL("https://api.p2pquake.net/v2/history?codes=551&codes=552&codes=556");
            HttpsURLConnection con = (HttpsURLConnection)url.openConnection();
            con.setRequestMethod("GET");
            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder content = new StringBuilder();

            String inputLine;
            while((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }

            in.close();
            con.disconnect();

            //Log.i("P2PEarthquakeAPI", "APIから取得した内容: " + content.toString());
            return gson.fromJson(content.toString(), JsonArray.class);
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }

        return null;
    }

    public static void startWebSockAPI(WebSocket.Listener listener) {
        httpClient.newWebSocketBuilder()
                .buildAsync(URI.create("wss://api.p2pquake.net/v2/ws"), listener)
                .exceptionally(e -> {
                    Main.APP_LOGGER.warning("地震速報APIの接続に失敗しました。");
                    return null;
                });
    }

    /**
     * 震度ごとの観測地点のデータです。
     * @return {@link Map} で返します。
     */
    @Nullable
    public Map<EarthquakeScaleType, List<EarthquakePointData>> getScaleMap() {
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
    public Map<EarthquakeScaleType, Map<String, List<EarthquakePointData>>> getScalePrefMap() {
        Map<EarthquakeScaleType, Map<String, List<EarthquakePointData>>> map = new TreeMap<>(Comparator.comparingInt(EarthquakeScaleType::getP2PRawData).reversed());

        var scaleMap = getScaleMap();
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

    public EarthquakeInfoData getEarthquake() {
        return earthquake;
    }

    public JmaInfoData getIssue() {
        return issue;
    }

    public List<EarthquakeAreaData> getArea() {
        return area;
    }

    public List<EarthquakePointData> getPoints() {
        return points;
    }

    public String getTime() {
        return time;
    }

    public int getCode() {
        return code;
    }
}
