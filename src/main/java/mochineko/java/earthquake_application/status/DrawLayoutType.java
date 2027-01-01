package mochineko.java.earthquake_application.status;

import javafx.scene.layout.Pane;
import mochineko.java.earthquake_application.layout.EarthquakeLayout;
import mochineko.java.earthquake_application.layout.TsunamiInfoLayout;

public enum DrawLayoutType {
    EARTHQUAKE(EarthquakeLayout.class),
    TSUNAMI(TsunamiInfoLayout.class);

    private final Class<? extends Pane> layoutClass;

    DrawLayoutType(Class<? extends Pane> layoutClass) {
        this.layoutClass = layoutClass;
    }

    public Pane createLayout() {
        try {
            return layoutClass.newInstance();
        } catch (InstantiationException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    public Class<? extends Pane> getLayoutClass() {
        return layoutClass;
    }
}
