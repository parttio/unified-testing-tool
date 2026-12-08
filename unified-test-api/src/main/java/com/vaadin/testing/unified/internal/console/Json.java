package com.vaadin.testing.unified.internal.console;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A one-line JSON object, the Unified Console's answer to one command. */
final class Json {

    private final Map<String, Object> fields = new LinkedHashMap<>();

    static Json object() {
        return new Json();
    }

    /** Adds a field: a string, a number, a boolean, a {@link Json} object or a list of these. */
    Json with(String key, Object value) {
        fields.put(key, value);
        return this;
    }

    /** Adds a field whose value is JSON already, such as a command's answer, as it is. */
    Json withRaw(String key, String json) {
        fields.put(key, new Raw(json));
        return this;
    }

    /** JSON written as it is. */
    private record Raw(String json) {
    }

    /** Adds every field of {@code other}, in its order. */
    Json withAll(Json other) {
        fields.putAll(other.fields);
        return this;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        fields.forEach((key, value) -> {
            if (sb.length() > 1) {
                sb.append(", ");
            }
            string(sb, key);
            sb.append(": ");
            value(sb, value);
        });
        return sb.append('}').toString();
    }

    private static void value(StringBuilder sb, Object value) {
        if (value == null) {
            sb.append("null");
        } else if (value instanceof Json json) {
            sb.append(json);
        } else if (value instanceof Raw raw) {
            sb.append(raw.json());
        } else if (value instanceof Number || value instanceof Boolean) {
            sb.append(value);
        } else if (value instanceof List<?> list) {
            sb.append('[');
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                value(sb, list.get(i));
            }
            sb.append(']');
        } else {
            string(sb, value.toString());
        }
    }

    static void string(StringBuilder sb, String s) {
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
    }

    static String quote(String s) {
        StringBuilder sb = new StringBuilder();
        string(sb, s);
        return sb.toString();
    }
}
