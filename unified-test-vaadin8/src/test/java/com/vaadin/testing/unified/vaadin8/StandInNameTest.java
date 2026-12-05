package com.vaadin.testing.unified.vaadin8;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

/**
 * ADR 0034: a nameless Vaadin 8 control takes its image icon's alt, then its tooltip, then its Name Map entry; its
 * tooltip is read only when it has neither a name nor an alt, and the Name Map is asked last.
 */
class StandInNameTest {

    private static final Supplier<String> NOT_READ = () -> fail("a control with a name or an alt has no tooltip read");
    private static final Supplier<String> NOT_MAPPED = () -> fail("a control with a name is not looked up in the map");

    @Test
    void aRenderedNameIsKept() {
        StandInName name = StandInName.of("Save", "Disk", NOT_READ, NOT_MAPPED);
        assertEquals(new StandInName("Save", StandInName.RENDERED), name);
        assertEquals(new StandInName("Save", StandInName.RENDERED),
                StandInName.of(" Save ", null, NOT_READ, NOT_MAPPED));
        assertFalse(name.isStandIn());
        assertNull(name.sourceInWords());
    }

    @Test
    void theAltComesBeforeTheTooltip() {
        assertEquals(new StandInName("Archive account", StandInName.ALT),
                StandInName.of("", "Archive account", NOT_READ, NOT_MAPPED));
        StandInName name = StandInName.of(null, " Archive account ", NOT_READ, NOT_MAPPED);
        assertEquals(new StandInName("Archive account", StandInName.ALT), name);
        assertEquals("its image's alt", name.sourceInWords());
    }

    @Test
    void theTooltipNamesAControlWithNeither() {
        AtomicInteger read = new AtomicInteger();
        StandInName name = StandInName.of("", "", () -> {
            read.incrementAndGet();
            return "Delete account";
        }, NOT_MAPPED);
        assertEquals(new StandInName("Delete account", StandInName.TOOLTIP), name);
        assertEquals(1, read.get());
        assertEquals("its tooltip", name.sourceInWords());
    }

    @Test
    void theNameMapNamesAControlWithNoTooltip() {
        StandInName name = StandInName.of("", null, () -> "", () -> "Settings");
        assertEquals(new StandInName("Settings", StandInName.NAME_MAP), name);
        assertTrue(name.isStandIn());
        assertEquals("the Name Map", name.sourceInWords());
    }

    @Test
    void aControlWithNoneHasNoName() {
        assertEquals(new StandInName("", StandInName.RENDERED), StandInName.of("", null, () -> "", () -> null));
        assertEquals(new StandInName("", StandInName.RENDERED), StandInName.of(null, null, () -> null, () -> ""));
    }

    @Test
    void userStepsJsonNamesTheSourceOfAStandInOnly() {
        assertEquals("alt", new StandInName("Archive", StandInName.ALT).nameFrom());
        assertEquals("tooltip", new StandInName("Delete", StandInName.TOOLTIP).nameFrom());
        assertEquals("nameMap", new StandInName("Settings", StandInName.NAME_MAP).nameFrom());
        assertNull(new StandInName("Save", StandInName.RENDERED).nameFrom());
    }

    /** The Step Target records where the name came from only when the lookup matched the control by a stand-in. */
    @Test
    void anElementTellsTheStepRecorderWhereTheNameItsLookupMatchedCameFrom() {
        assertEquals(Optional.of("tooltip"), element(new StandInName("Delete", StandInName.TOOLTIP)).matchedNameFrom());
        assertEquals(Optional.of("nameMap"), element(new StandInName("Share", StandInName.NAME_MAP)).matchedNameFrom());
        assertEquals(Optional.empty(), element(new StandInName("Save", StandInName.RENDERED)).matchedNameFrom(),
                "a name Vaadin 8 renders");
        assertEquals(Optional.empty(), element(null).matchedNameFrom(), "a lookup without an accessible name");

        Vaadin8Element read = element(null);
        read.standIn(new StandInName("Delete", StandInName.TOOLTIP));
        assertEquals(Optional.of("its tooltip"), read.standInNameSource(), "the Findable View shows it");
        assertEquals(Optional.empty(), read.matchedNameFrom(), "but no lookup matched by it");
    }

    private static Vaadin8Element element(StandInName matched) {
        return new Vaadin8Element(null, Kind.BUTTON, "vaadin-button", null, matched);
    }
}
