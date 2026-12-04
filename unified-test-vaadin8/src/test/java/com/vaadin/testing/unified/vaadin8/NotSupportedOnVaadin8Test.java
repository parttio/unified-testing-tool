package com.vaadin.testing.unified.vaadin8;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.testing.unified.spi.Filter;
import com.vaadin.testing.unified.spi.GridAccess;
import com.vaadin.testing.unified.spi.QuerySpec;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * ADR 0031: the declared subset's first step, Flow types mapped many-to-one onto Vaadin 8 widgets, and the failure,
 * naming the reason and the Parity Check, of everything else.
 */
class NotSupportedOnVaadin8Test {

    private static QuerySpec spec(Class<? extends Component> type, String tag, Filter... filters) {
        return new QuerySpec(type, tag, List.of(filters), null);
    }

    private static Filter filter(Filter.Kind kind, String value) {
        return new Filter(kind, null, value, true);
    }

    private static void assertNotSupported(String expectedStart, Runnable call) {
        NotSupportedOnVaadin8 e = assertThrows(NotSupportedOnVaadin8.class, call::run);
        assertTrue(e.getMessage().startsWith(expectedStart), e.getMessage());
        assertTrue(e.getMessage().contains(" is not supported on Vaadin 8: "), e.getMessage());
        assertTrue(e.getMessage().contains("can't be part of the Parity Check"), e.getMessage());
        // the Unified API fails on it at once, without waiting (#611)
        assertTrue(e instanceof UnsupportedOperationException);
    }

    @Test
    void flowTypesMapManyToOne() {
        for (Class<? extends Component> field : List.of(TextField.class, EmailField.class, NumberField.class,
                IntegerField.class, BigDecimalField.class)) {
            String tag = field.getAnnotation(com.vaadin.flow.component.Tag.class).value();
            assertEquals(Kind.TEXT_FIELD, Kind.of(spec(field, tag)), field.getSimpleName());
        }
        assertEquals(Kind.TEXT_AREA, Kind.of(spec(TextArea.class, "vaadin-text-area")));
        assertEquals(Kind.PASSWORD_FIELD, Kind.of(spec(PasswordField.class, "vaadin-password-field")));
        assertEquals(Kind.BUTTON, Kind.of(spec(Button.class, "vaadin-button")));
        assertEquals(Kind.GRID, Kind.of(spec(Grid.class, "vaadin-grid")));
        assertEquals(Kind.NOTIFICATION, Kind.of(spec(Notification.class, "vaadin-notification")));
    }

    @Test
    void containersAreFoundByIdAndLabelsByTheirClass() {
        assertEquals(Kind.CONTAINER, Kind.of(spec(Component.class, "*", filter(Filter.Kind.ID, "toolbar"))));
        // Vaadin 8 has no test id: it matches the id
        assertEquals(Kind.CONTAINER, Kind.of(spec(Component.class, "*", filter(Filter.Kind.TEST_ID, "toolbar"))));
        assertEquals(Kind.LABEL, Kind.of(spec(Component.class, "span", filter(Filter.Kind.CLASS_NAME, "v-label"))));
        assertEquals(Kind.LABEL, Kind.of(spec(Component.class, "div", filter(Filter.Kind.CLASS_NAME, "v-label"),
                filter(Filter.Kind.TEXT, "Welcome"))));

        assertNotSupported("A UnifiedContainer found without withId or withTestId",
                () -> Kind.of(spec(Component.class, "*", filter(Filter.Kind.TEXT, "Billing"))));
        assertNotSupported("A <span> found without withClassName(\"v-label\")",
                () -> Kind.of(spec(Component.class, "span", filter(Filter.Kind.TEXT, "Welcome"))));
        assertNotSupported("A <div> found without withClassName(\"v-label\")",
                () -> Kind.of(spec(Component.class, "div", filter(Filter.Kind.CLASS_NAME, "card"))));
    }

    @Test
    void anUnsupportedWrapperFails() {
        assertNotSupported("A lookup of Checkbox (<vaadin-checkbox>)",
                () -> Kind.of(spec(Checkbox.class, "vaadin-checkbox")));
        assertNotSupported("A lookup of ComboBox (<vaadin-combo-box>)",
                () -> Kind.of(spec(ComboBox.class, "vaadin-combo-box", filter(Filter.Kind.LABEL, "Country"))));
        assertNotSupported("A lookup of Component (<a>)", () -> Kind.of(spec(Component.class, "a")));
    }

    @Test
    void anUnsupportedFilterFails() {
        assertNotSupported("withTheme(\"primary\")",
                () -> Kind.of(spec(Button.class, "vaadin-button", filter(Filter.Kind.THEME, "primary"))));
    }

    @Test
    void aColumnFoundByIdFails() {
        // the read fails before it touches the page
        GridAccess grid = new Vaadin8GridAccess(null, null);
        NotSupportedOnVaadin8 e = assertThrows(NotSupportedOnVaadin8.class, () -> grid.columnIndexOfId("owner"));
        assertEquals("A column found by its id (columnWithId(\"owner\")) is not supported on Vaadin 8: a Vaadin 8 Grid"
                + " doesn't put its columns' ids in the page; find the column by its header or its index. A test that"
                + " needs it can't be part of the Parity Check: leave out @ParityCheck, or change the test to what"
                + " both applications have.", e.getMessage());
        assertNotSupported("Sorting a Vaadin 8 grid",
                () -> grid.sort(0, com.vaadin.flow.data.provider.SortDirection.ASCENDING));
        assertNotSupported("A Vaadin 8 grid's row details", () -> grid.toggleDetails(0));
    }

    @Test
    void typedValuesAreTypedAsAUserWould() {
        assertEquals("12", Vaadin8Element.text(12.0));
        assertEquals("12.5", Vaadin8Element.text(12.5));
        assertEquals("7", Vaadin8Element.text(7));
        assertEquals("1.50", Vaadin8Element.text(new java.math.BigDecimal("1.50")));
        assertEquals("", Vaadin8Element.text(null));
    }
}
