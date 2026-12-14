package com.vaadin.testing.unified.internal;

import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.spi.ElementFacts;
import com.vaadin.testing.unified.spi.SelectionAccess;
import com.vaadin.testing.unified.spi.TabSheetAccess;
import java.util.Set;

/**
 * Which states a component shows, by its tag (spec 12, "Findable View"; ADR 0027), and reading them one by one
 * through the Unified Element, for a Testing Tool whose facts don't read them in their round trip. A browser reads
 * the same with {@link BrowserQueries#stateScript}.
 */
public final class ComponentStates {
    private ComponentStates() {}

    /** The fields whose {@code value} property is what a user sees. Never a password field: its value is a secret. */
    public static final Set<String> VALUE = Set.of("vaadin-text-field", "vaadin-text-area", "vaadin-email-field",
            "vaadin-number-field", "vaadin-integer-field", "vaadin-big-decimal-field", "vaadin-date-picker",
            "vaadin-date-time-picker", "vaadin-time-picker");

    /**
     * The {@code type}s of an {@code <input>} a user doesn't type text into, which {@code UnifiedNativeInput} leaves
     * out (#1128); a password one, whose value is a secret, among them. Any other {@code <input>}'s {@code value} is
     * what a user sees.
     */
    public static final Set<String> NOT_TEXT_INPUT = Set.of("checkbox", "radio", "file", "range", "color", "password",
            "hidden", "submit", "reset", "button", "image");

    /** Whether an element with this tag and {@code type} attribute is a native input a user types text into. */
    public static boolean isTextInput(String tag, String type) {
        return "input".equals(tag) && (type == null || !NOT_TEXT_INPUT.contains(type.toLowerCase(java.util.Locale.ROOT)));
    }

    /** The fields that show the labels of their selected items, whose {@code value} is an item key in a browser. */
    public static final Set<String> SELECTION = Set.of("vaadin-combo-box", "vaadin-multi-select-combo-box",
            "vaadin-radio-group", "vaadin-select", "vaadin-list-box");

    /** The fields that can be invalid, required or read-only. */
    public static final Set<String> FIELD = union(VALUE, SELECTION, Set.of("vaadin-password-field",
            "vaadin-checkbox", "vaadin-checkbox-group", "vaadin-custom-field"));

    /** What a user opens: a details, an accordion panel, a combo box's dropdown. */
    public static final Set<String> OPENS = Set.of("vaadin-details", "vaadin-accordion-panel", "vaadin-combo-box",
            "vaadin-multi-select-combo-box");

    /** What has a selected tab. */
    public static final Set<String> TABS = Set.of("vaadin-tabs", "vaadin-tabsheet");

    /**
     * The state of a component, read one by one through its Unified Element: a round trip each in a browser. A
     * read that fails leaves its part out.
     */
    public static ElementFacts.State read(UnifiedElement e) {
        String tag = safely(e::getTag, "");
        boolean field = FIELD.contains(tag);
        String value = null;
        if (VALUE.contains(tag) || isTextInput(tag, safely(() -> e.getAttribute("type"), null))) {
            value = safely(() -> e.getProperty("value"), null);
        } else if (SELECTION.contains(tag)) {
            value = safely(() -> e.tryUnwrap(SelectionAccess.class).map(SelectionAccess::selectedItems)
                    .filter(l -> !l.isEmpty()).map(ComponentStates::joined).orElse(null), null);
        }
        String selectedTab = TABS.contains(tag) ? safely(() -> e.tryUnwrap(TabSheetAccess.class)
                .map(TabSheetAccess::selectedTab).orElse(null), null) : null;
        return new ElementFacts.State(safely(e::isVisible, true), safely(e::isEnabled, true), value,
                "vaadin-checkbox".equals(tag) && flag(e, "checked"),
                field && flag(e, "invalid"),
                field ? safely(() -> e.getProperty("errorMessage"), null) : null,
                field && flag(e, "readonly"), field && flag(e, "required"),
                OPENS.contains(tag) && flag(e, "opened"), selectedTab).withAria(ElementFacts.ariaStates(tag,
                        name -> safely(() -> e.getAttribute(name), null)))
                .withFocused(safely(e::hasFocus, false));
    }

    /**
     * Selected items' labels in one value, in their order: {@code Olives, Cheese} for a multi-select combo box,
     * in the order a user picked them, as its chips show them on every Testing Tool (#839). A list box's are
     * sorted first, since a browser and Browserless report its selection in different orders.
     */
    public static String joined(java.util.Collection<String> labels) {
        java.util.List<String> shown = labels.stream().filter(l -> l != null && !l.isEmpty()).toList();
        return shown.isEmpty() ? null : String.join(", ", shown);
    }

    private static boolean flag(UnifiedElement e, String property) {
        return safely(() -> Boolean.TRUE.equals(e.getPropertyBoolean(property)), false);
    }

    @SafeVarargs
    private static Set<String> union(Set<String>... sets) {
        Set<String> all = new java.util.HashSet<>();
        for (Set<String> s : sets) {
            all.addAll(s);
        }
        return Set.copyOf(all);
    }

    private interface Reader<T> {
        T read() throws Exception;
    }

    private static <T> T safely(Reader<T> reader, T fallback) {
        try {
            T value = reader.read();
            return value == null ? fallback : value;
        } catch (Exception | AssertionError e) {
            return fallback;
        }
    }
}
