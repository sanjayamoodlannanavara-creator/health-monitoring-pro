package database;

import java.util.Arrays;
import java.util.List;

public record Table(String name, String key, List<Field> fields) {

    public Table(String name, String key, String... specs) {
        this(name, key, Arrays.stream(specs).map(Field::parse).toList());
    }

    // spec format: name:type, with ? at the end if optional
    public record Field(String name, String type, boolean optional) {
        static Field parse(String spec) {
            boolean optional = spec.endsWith("?");
            String[] p = spec.replace("?", "").split(":");
            return new Field(p[0], p[1], optional);
        }

        public String ref() {
            return type.startsWith("ref=") ? type.substring(4) : null;
        }
    }
}
