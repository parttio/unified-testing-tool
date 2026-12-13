package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedHeading;
import com.vaadin.testing.unified.component.UnifiedList;
import com.vaadin.testing.unified.component.UnifiedListItem;
import com.vaadin.testing.unified.component.UnifiedNativeButton;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Native HTML elements on every Testing Tool (#1114, ADR 0043): plain buttons, headings and lists. */
@UnifiedSpringBootTest
class NativeHtmlTest {

    // --8<-- [start:nativeButton]
    @Test
    @DisplayName("The user adds oats to the shopping list with a plain button")
    void clicksAPlainButton(UnifiedPage page) {
        page.navigate(PantryView.class);

        UnifiedNativeButton addOats = page.find(UnifiedNativeButton.class).withText("Add oats");
        addOats.click();

        assertThat(page.find(UnifiedParagraph.class).withId("status")).hasText("3 to buy");
        assertThat(addOats).isDisabled();
        // a list's items after a click: retried, as every assertion is
        assertThat(page.find(UnifiedList.class).withAccessibleName("Shopping list")).hasItems("Rice", "Lentils", "Oats");
    }
    // --8<-- [end:nativeButton]

    // --8<-- [start:headingsAndLists]
    @Test
    @DisplayName("The user reads the page's headings and its lists")
    void readsHeadingsAndLists(UnifiedPage page) {
        page.navigate(PantryView.class);

        assertThat(page.find(UnifiedHeading.class).withLevel(1)).hasText("Pantry");
        assertThat(page.find(UnifiedHeading.class).withLevel(2).withText("Lentil soup")).exists();

        UnifiedList steps = page.find(UnifiedList.class).withAccessibleName("Steps");
        assertTrue(steps.isOrdered());
        // all its items, in order: exactly, by a part of each, or by a pattern for each
        assertThat(steps).hasItems("Rinse the lentils", "Simmer for 20 minutes")
                .hasItemsContaining("Rinse", "Simmer")
                .hasItemsMatching("Rinse .+", "Simmer for \\d+ minutes");
        assertThat(steps.find(UnifiedListItem.class).withTextContaining("Simmer")).exists();
    }
    // --8<-- [end:headingsAndLists]

    @Test
    @DisplayName("The user clears the shopping list, found in its own list")
    void findsAnItemInItsList(UnifiedPage page) {
        page.navigate(PantryView.class);

        UnifiedList shopping = page.find(UnifiedList.class).withAccessibleName("Shopping list");
        assertFalse(shopping.isOrdered());
        assertThat(shopping.find(UnifiedListItem.class).withText("Rice")).exists();
        assertEquals(2, page.find(UnifiedHeading.class).withLevel(2).all().size());
        assertEquals(1, page.find(UnifiedHeading.class).withText("Pantry").getLevel());

        page.find(UnifiedNativeButton.class).withText("Clear the list").click();

        assertThat(page.find(UnifiedParagraph.class).withId("status")).hasText("Nothing to buy");
        assertThat(shopping.find(UnifiedListItem.class).withText("Rice")).doesNotExist();
        assertThat(shopping).hasItems();
    }
}
