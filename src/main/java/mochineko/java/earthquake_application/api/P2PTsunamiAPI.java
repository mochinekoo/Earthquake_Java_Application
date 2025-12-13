package mochineko.java.earthquake_application.api;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import mochineko.java.earthquake_application.status.TsunamiGrade;
import org.checkerframework.checker.nullness.qual.Nullable;

import javax.net.ssl.HttpsURLConnection;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class P2PTsunamiAPI {

    private Area[] areas;

    @Nullable
    public Area[] getAreas() {
        return areas;
    }

    @Nullable
    public Map<TsunamiGrade, List<Area>> getTsunamiGradeAreas() {
        Map<TsunamiGrade, List<Area>> map = new HashMap<>();
        for (Area area : areas) {
            TsunamiGrade grade = area.getGrade();
            if (!map.containsKey(grade)) {
                map.put(grade, new ArrayList<>());
            }
            map.get(grade).add(area);
        }
        return map;
    }

    public static P2PTsunamiAPI[] getRawJson() throws IOException {
        URL url = new URL("https://api.p2pquake.net/v2/history?codes=552");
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
        return  (new Gson()).fromJson(content.toString(), P2PTsunamiAPI[].class);
    }

    public static class Area {
        private String grade;
        private String name;

        public TsunamiGrade getGrade() {
            return TsunamiGrade.valueOf(grade);
        }

        public String getName() {
            return name;
        }
    }
}
