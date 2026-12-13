package com.vaadin.testing.unified.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.component.UnifiedNativeInput;
import com.vaadin.testing.unified.spi.Filter;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class WrapperSelectorTest {

    @Test
    void turnsTheSelectorIntoFilters() {
        assertEquals(List.of(new Filter(Filter.Kind.CLASS_NAME, null, "metric-card", true),
                new Filter(Filter.Kind.ID, null, "total", true),
                new Filter(Filter.Kind.ATTRIBUTE, "data-kind", "a \"b\"", true),
                new Filter(Filter.Kind.THEME, null, "compact", true)),
                WrapperSelector.filters(".metric-card#total[data-kind=\"a \\\"b\\\"\"][theme~=\"compact\"]", "W"));
    }

    @Test
    void anAttributeValueLeftOutIsAFilterWithoutIt() {
        assertEquals(List.of(new Filter(Filter.Kind.WITHOUT_ATTRIBUTE, "type", "checkbox", true),
                new Filter(Filter.Kind.WITHOUT_ATTRIBUTE, "type", "radio", true),
                new Filter(Filter.Kind.CLASS_NAME, null, "field", true)),
                WrapperSelector.filters(":not([type=\"checkbox\"]):not([type=\"radio\"]).field", "W"));
    }

    @Test
    void aNativeInputLeavesOutTheInputsItsValueIsNotTypedTextOf() {
        String selector = UnifiedNativeInput.class.getAnnotation(UnifiedComponent.class).selector();
        List<Filter> filters = WrapperSelector.filters(selector, "UnifiedNativeInput");
        assertEquals(ComponentStates.NOT_TEXT_INPUT, filters.stream().filter(f -> f.name().equals("type"))
                .map(Filter::value).collect(Collectors.toSet()));
        // and a Vaadin field's own input
        assertEquals(List.of("type", "slot"), filters.stream().map(Filter::name).distinct().toList());
    }

    @Test
    void refusesWhatSomeToolCantApply() {
        assertThrows(IllegalArgumentException.class, () -> WrapperSelector.filters(".card span", "W"));
        assertThrows(IllegalArgumentException.class, () -> WrapperSelector.filters(":hover", "W"));
        assertThrows(IllegalArgumentException.class, () -> WrapperSelector.filters("[class~=\"x\"]", "W"));
        assertThrows(IllegalArgumentException.class, () -> WrapperSelector.filters(":not(.x)", "W"));
        assertThrows(IllegalArgumentException.class, () -> WrapperSelector.filters(":not([theme~=\"x\"])", "W"));
    }
}
