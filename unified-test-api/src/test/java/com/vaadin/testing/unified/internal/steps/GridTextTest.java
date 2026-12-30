package com.vaadin.testing.unified.internal.steps;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.vaadin.testing.unified.component.UnifiedGrid;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** A grid's texts read alike whatever whitespace the Testing Tool's grid access returns: the core normalizes them. */
class GridTextTest {

    private final FakePage fake = new FakePage();
    private UnifiedGrid grid;

    @BeforeEach
    void grid() {
        fake.add("vaadin-grid", "testId", "places", "headers", " Street \n address ,City",
                "rows", "Main  street| 1\nTurku ;Side street|2\tOulu");
        grid = fake.page.find(UnifiedGrid.class).withTestId("places").withTimeout(Duration.ofMillis(50));
    }

    @Test
    void headersAndCellsReadWithSingleSpaces() {
        assertEquals(List.of("Street address", "City"), grid.getColumnHeaders());
        assertEquals("Main street", grid.row(0).getCellText("Street address"));
        assertEquals("1 Turku", grid.row(0).getCellText(1));
        assertEquals(List.of("1 Turku", "2 Oulu"), grid.column("City").getCellTexts());
    }

    @Test
    void checksAndLookupsAgreeOnACellsText() {
        assertThat(grid.row(0)).hasCellText("Street address", "Main street");
        assertThat(grid.column(0)).hasCellTexts("Main street", "Side street");
        assertThat(grid).hasColumn("Street address").hasColumnHeaders("Street address", "City");
        assertEquals(0, grid.row().withCellText("Street address", "Main street").getIndex());
    }

    @Test
    void theTextATestGivesIsReadByTheSameRule() {
        assertThat(grid.row(0)).hasCellText("City", "1\nTurku");
        assertThat(grid.column("City")).hasCellTexts("1\nTurku", "2\tOulu");
        assertThat(grid).hasColumn("Street \n address").hasColumnHeaders("Street\naddress", "City");
        assertEquals(0, grid.column("Street\naddress").getIndex());
        assertEquals(0, grid.row().withCellText("City", "1\nTurku").getIndex());
        // passing here would hide a column that is there
        assertThrows(AssertionError.class, () -> assertThat(grid).doesNotHaveColumn("Street\naddress"));
    }

    @Test
    void aDifferentTextStillFails() {
        assertThrows(AssertionError.class, () -> assertThat(grid.row(0)).hasCellText("City", "1Turku"));
        assertThrows(AssertionError.class, () -> assertThat(grid.column("City")).hasCellTexts("1 Turku"));
    }
}
