package com.vaadin.testing.unified.vaadin8;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * What a Vaadin 8 component's tooltip shows: its description ({@code setDescription}) and its error message,
 * {@code ""} when it has none. Read without hovering ({@link Scripts#TOOLTIPS}).
 */
record Tooltip(String text, String error) {

    static final Tooltip NONE = new Tooltip("", "");

    /**
     * The tooltips {@link Scripts#TOOLTIPS} read for {@code count} elements: none for each when the page has no
     * Vaadin 8 tooltip (the script returned null) or the script read none for it.
     */
    static List<Tooltip> fromScript(Object read, int count) {
        if (!(read instanceof List<?> list)) {
            return Collections.nCopies(count, NONE);
        }
        List<Tooltip> tooltips = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            tooltips.add(i < list.size() && list.get(i) instanceof Map<?, ?> m
                    ? new Tooltip(string(m.get("text")), string(m.get("error"))) : NONE);
        }
        return tooltips;
    }

    private static String string(Object value) {
        return value == null ? "" : value.toString().strip();
    }
}
