package com.vaadin.testing.unified.internal.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.testing.unified.internal.FindableView;
import com.vaadin.testing.unified.internal.UnifiedPageImpl;
import com.vaadin.testing.unified.internal.console.Find;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * A Replay's {@code find} and {@code describe} on a grid's rows and columns (#808): the row lookups a grid's view
 * prints run, and a miss answers the grid's texts as lookups, closest first.
 */
class ConsoleGridFindTest {

    private final FakePage fake = new FakePage();

    private static final String GRID = "page.find(UnifiedGrid.class)";

    private void people() {
        fake.add("vaadin-grid", "headers", "Name,Email",
                "rows", "Ada Lovelace|ada@example.com;Alan Turing|alan@example.com;Grace Hopper|grace@example.com");
    }

    private String find(String lookup) {
        return Find.answer(fake.page, lookup);
    }

    /** {@code "…"} inside the answer's JSON. */
    private static String q(String s) {
        return s.replace("\"", "\\\"");
    }

    @Test
    void aRowLookupFindsItsRowAsTheGridsViewListsIt() {
        people();

        assertEquals("{\"matches\": 1, \"found\": [\"row 1: Alan Turing | alan@example.com   "
                + q(GRID + ".row().withCellText(\"Name\", \"Alan Turing\")") + "\"]}",
                find(GRID + ".row().withCellText(\"Name\", \"Alan Turing\")"));
    }

    @Test
    void aRowMissAnswersTheColumnsTextsAsLookupsClosestFirst() {
        people();

        assertEquals("{\"matches\": 0, \"didYouMean\": [\""
                + q(GRID + ".row().withCellText(\"Name\", \"Alan Turing\")") + "\", \""
                + q(GRID + ".row().withCellText(\"Name\", \"Ada Lovelace\")") + "\", \""
                + q(GRID + ".row().withCellText(\"Name\", \"Grace Hopper\")") + "\"]}",
                find(GRID + ".row().withCellText(\"Name\", \"Alan Turning\")"));
    }

    @Test
    void severalRowsAreEachListedWithTheirIndex() {
        people();

        assertEquals("{\"matches\": 2, \"found\": [\"row 0: Ada Lovelace | ada@example.com   " + GRID + ".row(0)\", "
                + "\"row 2: Grace Hopper | grace@example.com   " + GRID + ".row(2)\"]}",
                find(GRID + ".row().withCellTextContaining(\"Name\", \"ce\")"));
    }

    @Test
    void aRowByIndexAndAColumnByHeaderAreFound() {
        people();

        assertEquals("{\"matches\": 1, \"found\": [\"row 2: Grace Hopper | grace@example.com   " + GRID
                + ".row(2)\"]}", find(GRID + ".row(2)"));
        assertEquals("{\"matches\": 1, \"found\": [\"column “Email”   " + q(GRID + ".column(\"Email\")") + "\"]}",
                find(GRID + ".column(\"Email\")"));
    }

    @Test
    void aColumnMissAnswersTheHeadersAsLookups() {
        people();

        assertEquals("{\"matches\": 0, \"didYouMean\": [\"" + q(GRID + ".column(\"Email\")") + "\", \""
                + q(GRID + ".column(\"Name\")") + "\"]}", find(GRID + ".column(\"E-mail\")"));
    }

    @Test
    void anActionOnARowIsRefusedNamingTheRowsFilters() {
        people();

        assertEquals("{\"error\": \"click(..) is no filter of a row: its filters are selected, withCellText, "
                + "withCellTextContaining; find runs lookups only, no actions or reads\"}",
                find(GRID + ".row().withCellText(\"Name\", \"Alan Turing\").click()"));
    }

    @Test
    void noGridAnswersTheGridLookupsMiss() {
        fake.add("vaadin-button", "text", "Save");

        assertEquals("{\"matches\": 0, \"didYouMean\": []}",
                find(GRID + ".row().withCellText(\"Name\", \"Alan Turing\")"));
    }

    @Test
    void describeAddsTheGridsSectionWithLookupsFromThePage() {
        people();

        String sections = FindableView.gridSections(((UnifiedPageImpl) fake.page).run());

        assertEquals(List.of(
                "",
                "Findable view of grid on browserless, 3 rows",
                "column “Name”  " + GRID + ".column(\"Name\")",
                "column “Email”  " + GRID + ".column(\"Email\")",
                "row 0: Ada Lovelace | ada@example.com  " + GRID + ".row().withCellText(\"Name\", \"Ada Lovelace\")",
                "row 1: Alan Turing | alan@example.com  " + GRID + ".row().withCellText(\"Name\", \"Alan Turing\")",
                "row 2: Grace Hopper | grace@example.com  " + GRID
                        + ".row().withCellText(\"Name\", \"Grace Hopper\")"),
                sections.lines().map(l -> l.replaceAll(" {2,}", "  ")).toList());
    }
}
