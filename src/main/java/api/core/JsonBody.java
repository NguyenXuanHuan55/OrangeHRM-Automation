package api.core;

import java.time.temporal.Temporal;
import java.util.LinkedHashMap;
import java.util.Map;

/** A JSON object from names and values. */
public final class JsonBody {
    private JsonBody() {
    }

    /** "title", "Tester", "note", "". A date is written as 2027-01-31. */
    public static Map<String, Object> of(Object... namesAndValues) {
        if (namesAndValues.length % 2 != 0) {
            throw new IllegalArgumentException("Names and values must come in pairs");
        }
        Map<String, Object> body = new LinkedHashMap<>();
        for (int i = 0; i < namesAndValues.length; i += 2) {
            Object value = namesAndValues[i + 1];
            body.put(String.valueOf(namesAndValues[i]), value instanceof Temporal ? value.toString() : value);
        }
        return body;
    }

    /** A copy with some fields replaced or added. */
    public static Map<String, Object> with(Map<String, Object> base, Object... namesAndValues) {
        Map<String, Object> copy = new LinkedHashMap<>(base);
        copy.putAll(of(namesAndValues));
        return copy;
    }

    /** A copy without some fields. */
    public static Map<String, Object> without(Map<String, Object> base, String... names) {
        Map<String, Object> copy = new LinkedHashMap<>(base);
        for (String name : names) {
            copy.remove(name);
        }
        return copy;
    }
}
