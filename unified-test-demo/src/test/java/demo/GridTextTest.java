package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** A grid's texts read the same on every Testing Tool, whatever their spaces, line breaks and blocks. */
@UnifiedSpringBootTest
class GridTextTest {

    private static UnifiedGrid addresses(UnifiedPage page) {
        page.navigate(AddressesView.class);
        return page.find(UnifiedGrid.class).withTestId("addresses");
    }

    @Test
    @DisplayName("Headers read with single spaces")
    void readsHeaders(UnifiedPage page) {
        assertThat(addresses(page)).hasColumnHeaders("Street name", "Two lines", "Two blocks", "Inline", "Row",
                "Column", "Markup");
    }

    @Test
    @DisplayName("Several spaces in a cell read as one, in a check and in a lookup")
    void readsSpacesAsOne(UnifiedPage page) {
        UnifiedGrid addresses = addresses(page);

        assertThat(addresses.row(0)).hasCellText("Street name", "Main street");
        assertThat(addresses.column("Street name")).hasCellTexts("Main street", "Side street");
        assertEquals(0, addresses.row().withCellText("Street name", "Main street").getIndex());
    }

    @Test
    @DisplayName("Lines and blocks in a cell read apart, inline text reads together")
    void readsLinesApart(UnifiedPage page) {
        UnifiedGrid addresses = addresses(page);

        for (String column : List.of("Two lines", "Two blocks", "Row", "Column", "Markup")) {
            assertEquals("1 Turku", addresses.row(0).getCellText(column), column);
            assertEquals(List.of("1 Turku", "2 Oulu"), addresses.column(column).getCellTexts(), column);
        }
        assertThat(addresses.column("Inline")).hasCellTexts("1Turku", "2Oulu");
        assertEquals(1, addresses.row().withCellText("Two blocks", "2 Oulu").getIndex());
    }
}
