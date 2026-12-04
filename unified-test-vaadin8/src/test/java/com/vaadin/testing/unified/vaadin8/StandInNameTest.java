package com.vaadin.testing.unified.vaadin8;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

/** ADR 0034: a nameless Vaadin 8 control takes its image icon's alt, then its tooltip; only then is it hovered. */
class StandInNameTest {

    private static final Supplier<String> NOT_HOVERED = () -> fail("a control with a name or an alt is not hovered");

    @Test
    void aRenderedNameIsKept() {
        assertEquals(new StandInName("Save", StandInName.RENDERED), StandInName.of("Save", "Disk", NOT_HOVERED));
        assertEquals(new StandInName("Save", StandInName.RENDERED), StandInName.of(" Save ", null, NOT_HOVERED));
    }

    @Test
    void theAltComesBeforeTheTooltip() {
        assertEquals(new StandInName("Archive account", StandInName.ALT),
                StandInName.of("", "Archive account", NOT_HOVERED));
        assertEquals(new StandInName("Archive account", StandInName.ALT),
                StandInName.of(null, " Archive account ", NOT_HOVERED));
    }

    @Test
    void theTooltipNamesAControlWithNeither() {
        AtomicInteger hovered = new AtomicInteger();
        StandInName name = StandInName.of("", "", () -> {
            hovered.incrementAndGet();
            return "Delete account";
        });
        assertEquals(new StandInName("Delete account", StandInName.TOOLTIP), name);
        assertEquals(1, hovered.get());
    }

    @Test
    void aControlWithNoneHasNoName() {
        assertEquals(new StandInName("", StandInName.RENDERED), StandInName.of("", null, () -> ""));
        assertEquals(new StandInName("", StandInName.RENDERED), StandInName.of(null, null, () -> null));
    }
}
