package com.vaadin.testing.unified.vaadin8;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

/**
 * ADR 0034: a nameless Vaadin 8 control takes its image icon's alt, then its tooltip, then its Name Map entry; only
 * then is it hovered, and the Name Map is asked last.
 */
class StandInNameTest {

    private static final Supplier<String> NOT_HOVERED = () -> fail("a control with a name or an alt is not hovered");
    private static final Supplier<String> NOT_MAPPED = () -> fail("a control with a name is not looked up in the map");

    @Test
    void aRenderedNameIsKept() {
        StandInName name = StandInName.of("Save", "Disk", NOT_HOVERED, NOT_MAPPED);
        assertEquals(new StandInName("Save", StandInName.RENDERED), name);
        assertEquals(new StandInName("Save", StandInName.RENDERED),
                StandInName.of(" Save ", null, NOT_HOVERED, NOT_MAPPED));
        assertFalse(name.isStandIn());
        assertNull(name.sourceInWords());
    }

    @Test
    void theAltComesBeforeTheTooltip() {
        assertEquals(new StandInName("Archive account", StandInName.ALT),
                StandInName.of("", "Archive account", NOT_HOVERED, NOT_MAPPED));
        StandInName name = StandInName.of(null, " Archive account ", NOT_HOVERED, NOT_MAPPED);
        assertEquals(new StandInName("Archive account", StandInName.ALT), name);
        assertEquals("its image's alt", name.sourceInWords());
    }

    @Test
    void theTooltipNamesAControlWithNeither() {
        AtomicInteger hovered = new AtomicInteger();
        StandInName name = StandInName.of("", "", () -> {
            hovered.incrementAndGet();
            return "Delete account";
        }, NOT_MAPPED);
        assertEquals(new StandInName("Delete account", StandInName.TOOLTIP), name);
        assertEquals(1, hovered.get());
        assertEquals("its tooltip", name.sourceInWords());
    }

    @Test
    void theNameMapNamesAControlWithNoTooltip() {
        StandInName name = StandInName.of("", null, () -> "", () -> "Settings");
        assertEquals(new StandInName("Settings", StandInName.NAME_MAP), name);
        assertTrue(name.isStandIn());
        assertEquals("the Name Map", name.sourceInWords());
        assertEquals(new StandInName("Share", StandInName.NAME_MAP), StandInName.withoutTooltip(null, "", "Share"));
    }

    @Test
    void aControlWithNoneHasNoName() {
        assertEquals(new StandInName("", StandInName.RENDERED), StandInName.of("", null, () -> "", () -> null));
        assertEquals(new StandInName("", StandInName.RENDERED), StandInName.of(null, null, () -> null, () -> ""));
    }
}
