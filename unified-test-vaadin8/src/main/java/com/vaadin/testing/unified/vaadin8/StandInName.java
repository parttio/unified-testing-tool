package com.vaadin.testing.unified.vaadin8;

import java.util.function.Supplier;

/**
 * The name a Vaadin 8 control goes by when Vaadin 8 renders it none, such as an icon-only button (ADR 0034), in
 * order: the {@code alt} of its image icon, as a browser does; then its tooltip ({@code setDescription}), read by
 * hovering; then the Name Map. The migrated application gives such a control an {@code aria-label} with the same
 * text.
 *
 * @param name the name, {@code ""} when it has none
 * @param source where it came from: {@link #RENDERED}, {@link #ALT}, {@link #TOOLTIP} or {@link #NAME_MAP}
 */
record StandInName(String name, String source) {

    /** A name Vaadin 8 renders: an {@code aria-label}, a caption, the text. */
    static final String RENDERED = "rendered";
    static final String ALT = "alt";
    static final String TOOLTIP = "tooltip";
    static final String NAME_MAP = "Name Map";

    /** No name at all. */
    static final StandInName NONE = new StandInName("", RENDERED);

    /**
     * The control's name: what it renders, else its image icon's alt, else its tooltip, else its Name Map entry.
     * {@code tooltip} is asked only when the control has neither of the first two, since reading it means hovering
     * the control, and {@code nameMap} only when it has no tooltip either.
     */
    static StandInName of(String rendered, String alt, Supplier<String> tooltip, Supplier<String> nameMap) {
        if (!blank(rendered)) {
            return new StandInName(rendered.strip(), RENDERED);
        }
        if (!blank(alt)) {
            return new StandInName(alt.strip(), ALT);
        }
        String tip = tooltip.get();
        if (!blank(tip)) {
            return new StandInName(tip.strip(), TOOLTIP);
        }
        String mapped = nameMap.get();
        return blank(mapped) ? NONE : new StandInName(mapped.strip(), NAME_MAP);
    }

    /** The control's name, without its tooltip: what it renders, its image icon's alt, or its Name Map entry. */
    static StandInName withoutTooltip(String rendered, String alt, String nameMap) {
        return of(rendered, alt, () -> null, () -> nameMap);
    }

    /** Whether the name is a stand-in, not one Vaadin 8 renders. */
    boolean isStandIn() {
        return !RENDERED.equals(source);
    }

    /**
     * Where a stand-in came from, as the Findable View and Near Misses say it: {@code its image's alt},
     * {@code its tooltip}, {@code the Name Map}; null for a rendered name.
     */
    String sourceInWords() {
        return switch (source) {
            case ALT -> "its image's alt";
            case TOOLTIP -> "its tooltip";
            case NAME_MAP -> "the Name Map";
            default -> null;
        };
    }

    /**
     * Where a stand-in came from, as {@code user-steps.json} records it ({@code nameFrom}): {@code alt},
     * {@code tooltip} or {@code nameMap}; null for a rendered name.
     */
    String nameFrom() {
        return switch (source) {
            case ALT -> "alt";
            case TOOLTIP -> "tooltip";
            case NAME_MAP -> "nameMap";
            default -> null;
        };
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }
}
