package com.vaadin.testing.unified.vaadin8;

import com.vaadin.testing.unified.spi.Filter;
import com.vaadin.testing.unified.spi.QuerySpec;
import java.util.List;
import java.util.Set;

/**
 * The Vaadin 8 widget a Wrapper's lookup finds: the declared subset's first step (ADR 0031), by the tag of the Flow
 * component the Wrapper names. Flow types map many-to-one: {@code UnifiedIntegerField} finds a Vaadin 8
 * {@code TextField}. Anything else fails with {@link NotSupportedOnVaadin8}.
 */
enum Kind {
    /** {@code TextField}, for every text-like Flow field the migration may turn it into. */
    TEXT_FIELD("com.vaadin.testbench.elements.TextFieldElement", null),
    TEXT_AREA("com.vaadin.testbench.elements.TextAreaElement", null),
    PASSWORD_FIELD("com.vaadin.testbench.elements.PasswordFieldElement", null),
    BUTTON("com.vaadin.testbench.elements.ButtonElement", null),
    GRID("com.vaadin.testbench.elements.GridElement", null),
    /** Not a component in Vaadin 8: an overlay at the page's end, found whatever the scope. */
    NOTIFICATION(null, ".v-Notification"),
    /** {@code Label}, which the migration turns into a {@code Span} or {@code Div} keeping the class. */
    LABEL(null, ".v-label"),
    /** Any component, by its id. */
    CONTAINER(null, "[id]");

    /** The Flow tags of the fields a Vaadin 8 {@code TextField} may become (ADR 0031). */
    private static final Set<String> TEXT_FIELDS = Set.of("vaadin-text-field", "vaadin-email-field",
            "vaadin-number-field", "vaadin-integer-field", "vaadin-big-decimal-field");

    /** The class a Label keeps through the Parity Migration, which a lookup of a Span or Div must filter on. */
    static final String LABEL_CLASS = "v-label";

    /** TestBench's element class, found through TestBench's query by the server-side component type; or null. */
    final String element;
    /** The CSS selector, for what TestBench's query doesn't find; or null. */
    final String selector;

    Kind(String element, String selector) {
        this.element = element;
        this.selector = selector;
    }

    /** Whether a lookup of this kind holds form fields: their label, value and validity are read alike. */
    boolean isField() {
        return this == TEXT_FIELD || this == TEXT_AREA || this == PASSWORD_FIELD;
    }

    /**
     * The widget a lookup finds on Vaadin 8, or a {@link NotSupportedOnVaadin8} failure naming what the lookup asks
     * for that the Vaadin 8 Testing Tool lacks: the Wrapper type or a filter.
     */
    static Kind of(QuerySpec spec) {
        if (spec.inTemplate()) {
            throw new NotSupportedOnVaadin8("A lookup inside a Template", "Vaadin 8 has no Templates");
        }
        for (Filter filter : spec.filters()) {
            if (filter.kind() == Filter.Kind.THEME) {
                throw new NotSupportedOnVaadin8(filter.toString(), "Vaadin 8 puts no theme variants in the page");
            }
        }
        String tag = spec.tag() == null ? "" : spec.tag().toLowerCase(java.util.Locale.ROOT);
        if (TEXT_FIELDS.contains(tag)) {
            return TEXT_FIELD;
        }
        switch (tag) {
            case "vaadin-text-area":
                return TEXT_AREA;
            case "vaadin-password-field":
                return PASSWORD_FIELD;
            case "vaadin-button":
                return BUTTON;
            case "vaadin-grid":
                return GRID;
            case "vaadin-notification":
                return NOTIFICATION;
            case "*":
                if (has(spec.filters(), Filter.Kind.ID) || has(spec.filters(), Filter.Kind.TEST_ID)) {
                    return CONTAINER;
                }
                throw new NotSupportedOnVaadin8("A UnifiedContainer found without withId or withTestId",
                        "the Vaadin 8 Testing Tool finds a container by its id (Component.setId)");
            case "span":
            case "div":
                if (spec.filters().stream().anyMatch(f -> f.kind() == Filter.Kind.CLASS_NAME
                        && LABEL_CLASS.equals(f.value()))) {
                    return LABEL;
                }
                throw new NotSupportedOnVaadin8("A <" + tag + "> found without withClassName(\"v-label\")",
                        "on Vaadin 8 nearly every widget is a <div>: a Label, which the migration turns into a Span"
                                + " or a Div that keeps its class, is found withClassName(\"v-label\")");
            default:
                throw NotSupportedOnVaadin8.wrapper("A lookup of " + typeName(spec) + " (<" + spec.tag() + ">)");
        }
    }

    private static boolean has(List<Filter> filters, Filter.Kind kind) {
        return filters.stream().anyMatch(f -> f.kind() == kind);
    }

    private static String typeName(QuerySpec spec) {
        return spec.componentType() == null ? "a component" : spec.componentType().getSimpleName();
    }
}
