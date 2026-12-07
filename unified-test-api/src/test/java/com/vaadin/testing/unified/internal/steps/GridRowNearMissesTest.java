package com.vaadin.testing.unified.internal.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.UnifiedAssertionError;
import com.vaadin.testing.unified.component.UnifiedGrid;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** A row lookup no row matches lists the grid's texts as Near Misses, as a component lookup does (#808). */
class GridRowNearMissesTest {

    private final FakePage fake = new FakePage();

    private UnifiedGrid people() {
        fake.add("vaadin-grid", "headers", "Name,Email",
                "rows", "Ada Lovelace|ada@example.com;Alan Turing|alan@example.com;Grace Hopper|grace@example.com");
        return fake.page.find(UnifiedGrid.class);
    }

    @Test
    void aTypoInTheCellTextListsTheColumnsTextsAndSuggestsTheClosest() {
        UnifiedGrid people = people();

        UnifiedAssertionError e = assertThrows(UnifiedAssertionError.class,
                () -> people.row().withCellText("Name", "Alan Turning").click());

        String[] lines = e.getMessage().split("\n");
        assertEquals(List.of(
                "  Failed at     User Step 1 of 1: click row where Name is “Alan Turning” in grid",
                "  Expected      exactly one row where Name is “Alan Turning” in grid",
                "  Found         none",
                "  Nearby        row where Name is “Alan Turing”, row where Name is “Ada Lovelace”,"
                        + " row where Name is “Grace Hopper”",
                "  Did you mean  row().withCellText(\"Name\", \"Alan Turing\")"),
                List.of(lines).subList(1, 6));
        assertEquals(Optional.of("row().withCellText(\"Name\", \"Alan Turing\")"), e.getSuggestion());
    }

    @Test
    void aFilterOnAnyColumnListsTheTextsOfEveryColumn() {
        UnifiedGrid people = people();

        UnifiedAssertionError e = assertThrows(UnifiedAssertionError.class,
                () -> people.row().withCellText("grace@example.org").click());

        assertEquals("row where a cell is “grace@example.com”", e.getNearMisses().get(0));
        assertEquals(Optional.of("row().withCellText(\"grace@example.com\")"), e.getSuggestion());
    }

    @Test
    void onlyTheFilterThatMatchesNoRowIsCorrected() {
        UnifiedGrid people = people();

        UnifiedAssertionError e = assertThrows(UnifiedAssertionError.class,
                () -> people.row().withCellText("Name", "Alan Turing").withCellText("Email", "alan@exampel.com")
                        .click());

        assertEquals(Optional.of("row().withCellText(\"Name\", \"Alan Turing\")"
                + ".withCellText(\"Email\", \"alan@example.com\")"), e.getSuggestion());
    }

    @Test
    void filtersThatEachMatchARowButNoneTogetherHaveNoNearMisses() {
        UnifiedGrid people = people();

        UnifiedAssertionError e = assertThrows(UnifiedAssertionError.class,
                () -> people.row().withCellText("Name", "Alan Turing").withCellText("Email", "ada@example.com")
                        .click());

        assertEquals(List.of(), e.getNearMisses());
        assertTrue(e.getSuggestion().isEmpty());
    }
}
