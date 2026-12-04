package com.vaadin.testing.unified.vaadin8;

import com.vaadin.testing.unified.spi.Filter;
import com.vaadin.testing.unified.spi.QuerySpec;
import java.util.List;
import java.util.Set;

/**
 * The Vaadin 8 widget a Wrapper's lookup finds: the declared subset (ADR 0031), by the tag of the Flow component the
 * Wrapper names. Flow types map many-to-one: {@code UnifiedIntegerField} finds a Vaadin 8 {@code TextField}.
 * Anything else fails with {@link NotSupportedOnVaadin8}.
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
    CONTAINER(null, "[id]"),
    /** {@code DateField}: a popup date field of day, month or year resolution. */
    DATE_PICKER(null, ".v-datefield-popupcalendar.v-datefield-day, .v-datefield-popupcalendar.v-datefield-month,"
            + " .v-datefield-popupcalendar.v-datefield-year"),
    /** {@code DateTimeField}: a popup date field with a time. */
    DATE_TIME_PICKER(null, ".v-datefield-popupcalendar:not(.v-datefield-day):not(.v-datefield-month)"
            + ":not(.v-datefield-year)"),
    /** {@code CheckBox}, not an option of a {@code CheckBoxGroup}. */
    CHECKBOX(null, ".v-checkbox:not(.v-select-option)"),
    /** {@code RadioButtonGroup}. */
    RADIO_GROUP(null, ".v-select-optiongroup[role=radiogroup]"),
    /** {@code ComboBox}. */
    COMBO_BOX(null, ".v-filterselect"),
    /** {@code MenuBar}: the bar itself, not the popups of its menus. */
    MENU_BAR(null, ".v-menubar"),
    /** {@code Link}: the widget around its {@code <a>}. */
    LINK(null, ".v-link"),
    /** {@code Window}, which the migration turns into a {@code Dialog}: an overlay, found whatever the scope. */
    DIALOG(null, ".v-window"),
    /** {@code TabSheet}; an {@code Accordion} is not one in the page. */
    TAB_SHEET(null, ".v-tabsheet"),
    /** One panel of an {@code Accordion}: its tab, which the migration turns into an {@code AccordionPanel}. */
    ACCORDION_PANEL(null, ".v-accordion-item"),
    /** {@code Upload}: its form. */
    UPLOAD(null, ".v-upload"),
    /** {@code LoginForm}: the form it posts to its own connector, which carries no class of its own. */
    LOGIN(null, "form[action*='/loginForm/']");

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

    /** Whether a lookup of this kind holds form fields: their label, validity and error are read alike. */
    boolean isField() {
        return isText() || this == DATE_PICKER || this == DATE_TIME_PICKER || this == COMBO_BOX
                || this == RADIO_GROUP || this == CHECKBOX;
    }

    /** Whether a lookup of this kind holds text fields, whose value is their text. */
    boolean isText() {
        return this == TEXT_FIELD || this == TEXT_AREA || this == PASSWORD_FIELD;
    }

    /** Whether this kind is a widget around an {@code <input>}, which carries its label, placeholder and state. */
    boolean wrapsInput() {
        return this == DATE_PICKER || this == DATE_TIME_PICKER || this == COMBO_BOX;
    }

    /** The kind in words, as a failure names it: {@code button}, {@code menu bar}. */
    String words() {
        return name().toLowerCase(java.util.Locale.ROOT).replace('_', ' ');
    }

    /** Whether this kind is an overlay at the page's end, found whatever the lookup's scope. */
    boolean isOverlay() {
        return this == NOTIFICATION || this == DIALOG;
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
        if (List.of(tag.split("\\s*,\\s*")).contains("vaadin-login-form")) {
            return LOGIN; // UnifiedLogin's tag names both the overlay and the form: Vaadin 8 has the form only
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
            case "vaadin-date-picker":
                return DATE_PICKER;
            case "vaadin-date-time-picker":
                return DATE_TIME_PICKER;
            case "vaadin-checkbox":
                return CHECKBOX;
            case "vaadin-radio-group":
                return RADIO_GROUP;
            case "vaadin-combo-box":
                return COMBO_BOX;
            case "vaadin-menu-bar":
                return MENU_BAR;
            case "a":
                return LINK;
            case "vaadin-dialog":
                return DIALOG;
            case "vaadin-tabsheet":
                return TAB_SHEET;
            case "vaadin-accordion-panel":
                return ACCORDION_PANEL;
            case "vaadin-upload":
                return UPLOAD;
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
