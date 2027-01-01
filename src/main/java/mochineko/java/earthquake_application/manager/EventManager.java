package mochineko.java.earthquake_application.manager;

import mochineko.java.earthquake_application.api.P2PEarthquakeAPI;
import mochineko.java.earthquake_application.controller.EarthquakeLayoutController;
import mochineko.java.earthquake_application.status.EarthquakeEventType;
import mochineko.java.earthquake_application.status.EarthquakeScaleType;

import java.lang.reflect.InvocationTargetException;
import java.util.*;

public class EventManager {

    private static List<EarthquakeAppEventListener> listenerList = new ArrayList<>();
    private static Map<EarthquakeEventType, List<Class<?>>> eventList = new HashMap<>();

    public static void initEvent() {
        eventList.put(EarthquakeEventType.WEBSOCK_UPDATE, Arrays.asList(P2PEarthquakeAPI.class));
        eventList.put(EarthquakeEventType.DRAW_REQUIRED, Arrays.asList(EarthquakeLayoutController.class));
    }

    public static void addListener(EarthquakeAppEventListener listener) {
        listenerList.add(listener);
    }

    public static void callEvent(EarthquakeEventType eventType, Object... param) {
        for (var listener : listenerList) {
            var listenerClass = listener.getClass();
            for (var method : listenerClass.getDeclaredMethods()) {
                if (method.isAnnotationPresent(EarthquakeAppEvent.class)) {
                    var eventParam = eventList.get(eventType);
                    var paramList = method.getParameterTypes();
                    if (eventParam.containsAll(List.of(paramList))) {
                        try {
                            method.invoke(listener, param);
                        } catch (IllegalAccessException | InvocationTargetException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
            }
        }
    }


}
