package com.vaadin.testing.unified.vaadin8;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** #966: the tooltips {@link Scripts#TOOLTIPS} reads for a lookup's candidates, one script for all of them. */
class TooltipTest {

    @Test
    void eachElementGetsItsTooltip() {
        Object read = List.of(Map.of("text", "Print profile", "error", ""),
                Map.of("text", "", "error", "Email is required"));

        assertEquals(List.of(new Tooltip("Print profile", ""), new Tooltip("", "Email is required")),
                Tooltip.fromScript(read, 2));
    }

    @Test
    void aPageWithoutAVaadin8TooltipGivesNone() {
        assertEquals(List.of(Tooltip.NONE, Tooltip.NONE, Tooltip.NONE), Tooltip.fromScript(null, 3));
    }

    @Test
    void whatTheScriptDidNotReadIsNone() {
        Map<String, Object> missing = new java.util.HashMap<>();
        missing.put("text", null);
        Object read = Arrays.asList(Map.of("text", " Bold ", "error", ""), null, missing);

        assertEquals(List.of(new Tooltip("Bold", ""), Tooltip.NONE, Tooltip.NONE, Tooltip.NONE),
                Tooltip.fromScript(read, 4));
    }
}
