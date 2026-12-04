package parity;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedGrid;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Not part of the Parity Check: a Vaadin 8 Grid doesn't put its columns' ids in the page, so a vaadin8 run skips this
 * class and says why, and the Playwright and Selenium runs run it ({@link Vaadin8OnlyTest} checks the failure a
 * column found by its id gets on Vaadin 8).
 */
@UnifiedUITest
class GridColumnByIdTest {

    @Test
    @DisplayName("A column is found by its id")
    void readsAColumnByItsId(UnifiedPage page) {
        UnifiedGrid roles = GridParityTest.grid(page, "roles");

        assertThat(roles.columnWithId("owner")).hasCellTexts("Ada", "Bob", "Cy");
    }
}
