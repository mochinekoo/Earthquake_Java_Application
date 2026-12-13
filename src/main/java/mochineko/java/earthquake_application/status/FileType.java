package mochineko.java.earthquake_application.status;

import mochineko.java.earthquake_application.data.ConfigJsonData;
import mochineko.java.earthquake_application.data.DeserializedJson;

public enum FileType {
    CONFIG("config.json", ConfigJsonData.class);

    private final String name;
    private final Class<? extends DeserializedJson> deserialized_class;

    FileType(String name, Class<? extends DeserializedJson> deserialized_class) {
        this.name = name;
        this.deserialized_class = deserialized_class;
    }

    public String getName() {
        return name;
    }

    public Class<? extends DeserializedJson> getDeserializedClass() {
        return deserialized_class;
    }
}

