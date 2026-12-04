package com.vaadin.testing.unified.vaadin8;

import java.util.function.Supplier;

/**
 * The name a Vaadin 8 control goes by when Vaadin 8 renders it none, such as an icon-only button (ADR 0034), in
 * order: the {@code alt} of its image icon, as a browser does; then its tooltip ({@code setDescription}), read by
 * hovering. The Name Map, the third stand-in, is not built yet. The migrated application gives such a control an
 * {@code aria-label} with the same text.
 *
 * @param name the name, {@code ""} when it has none
 * @param source where it came from: {@link #RENDERED}, {@link #ALT} or {@link #TOOLTIP}
 */
record StandInName(String name, String source) {

    /** A name Vaadin 8 renders: an {@code aria-label}, a caption, the text. */
    static final String RENDERED = "rendered";
    static final String ALT = "alt";
    static final String TOOLTIP = "tooltip";

    /**
     * The control's name: what it renders, else its image icon's alt, else its tooltip. {@code tooltip} is asked
     * only when the control has neither, since reading it means hovering the control.
     */
    static StandInName of(String rendered, String alt, Supplier<String> tooltip) {
        if (!blank(rendered)) {
            return new StandInName(rendered.strip(), RENDERED);
        }
        if (!blank(alt)) {
            return new StandInName(alt.strip(), ALT);
        }
        String tip = tooltip.get();
        return blank(tip) ? new StandInName("", RENDERED) : new StandInName(tip.strip(), TOOLTIP);
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }
}
