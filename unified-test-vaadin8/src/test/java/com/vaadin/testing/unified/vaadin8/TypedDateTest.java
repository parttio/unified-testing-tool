package com.vaadin.testing.unified.vaadin8;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** #970: a date typed as a user types it in a Vaadin 8 date field's own format, its GWT pattern. */
class TypedDateTest {

    private static final LocalDate CHRISTMAS = LocalDate.of(2026, 12, 24);

    @Test
    void typesADateInTheFieldsFormat() {
        assertEquals("2027-12-05", Vaadin8Element.typedDate("yyyy-MM-dd", "en_US", LocalDate.of(2027, 12, 5)));
        assertEquals("24.12.2026", Vaadin8Element.typedDate("dd.MM.yyyy", "fi_FI", CHRISTMAS));
    }

    @Test
    void typesTheYearInFull() {
        // the default US format: GWT reads a four-digit year as it is, so 1930 stays 1930
        assertEquals("12/24/2026", Vaadin8Element.typedDate("M/d/yy", "en_US", CHRISTMAS));
        assertEquals("3/1/1930", Vaadin8Element.typedDate("M/d/yy", "en_US", LocalDate.of(1930, 3, 1)));
    }

    @Test
    void typesADateAndTimeWithGwtsAmPm() {
        assertEquals("12/24/2026 10:30 AM",
                Vaadin8Element.typedDate("M/d/yy hh:mm aaa", "en_US", LocalDateTime.of(2026, 12, 24, 10, 30)));
        assertEquals("12/24/2026 10:30 PM",
                Vaadin8Element.typedDate("M/d/yy hh:mm aaa", "en_US", LocalDateTime.of(2026, 12, 24, 22, 30)));
    }

    @Test
    void keepsQuotedText() {
        assertEquals("24 de 12 2026", Vaadin8Element.typedDate("d 'de' MM yyyy", "es_ES", CHRISTMAS));
    }

    @Test
    void noPatternNoText() {
        assertNull(Vaadin8Element.typedDate(null, "en_US", CHRISTMAS));
        assertNull(Vaadin8Element.typedDate("yyyy-MM-dd zzzz", "en_US", CHRISTMAS)); // a zone LocalDate hasn't
    }
}
