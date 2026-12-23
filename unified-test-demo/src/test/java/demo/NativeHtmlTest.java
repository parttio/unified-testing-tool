package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.RequiresBrowser;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedHeading;
import com.vaadin.testing.unified.component.UnifiedList;
import com.vaadin.testing.unified.component.UnifiedListItem;
import com.vaadin.testing.unified.component.UnifiedNativeButton;
import com.vaadin.testing.unified.component.UnifiedNativeInput;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedImage;
import com.vaadin.testing.unified.component.UnifiedVideo;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Native HTML elements on every Testing Tool (#1114, ADR 0043; #1128, ADR 0050): plain buttons, headings, lists, a
 * plain input and a video.
 */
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
        // or by a pattern for its whole text: a number the test doesn't know, a case, a text quoted as it is
        assertThat(steps.find(UnifiedListItem.class).withTextMatching("Simmer for \\d+ minutes")).exists();
        assertThat(steps.find(UnifiedListItem.class)
                .withTextMatching(Pattern.compile("rinse THE \\w+", Pattern.CASE_INSENSITIVE))).exists();
        assertThat(steps.find(UnifiedListItem.class).withTextMatching(Pattern.quote("Simmer for") + ".*")).exists();
        assertThat(steps.find(UnifiedListItem.class).withTextMatching("\\w+")).doesNotExist();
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

    // --8<-- [start:nativeInput]
    @Test
    @DisplayName("The user leaves a note for the shop in a plain input")
    void fillsAPlainInput(UnifiedPage page) {
        page.navigate(PantryView.class);

        UnifiedNativeInput note = page.find(UnifiedNativeInput.class).withLabel("Note for the shop");
        note.setValue("Organic only");   // fill text field “Note for the shop” with “Organic only”

        assertThat(note).hasValue("Organic only");
        assertThat(page.find(UnifiedParagraph.class).withId("note-shown")).hasText("Note: Organic only");
    }
    // --8<-- [end:nativeInput]

    @Test
    @DisplayName("A plain input is found by its placeholder and its accessible name, and listed as a text field")
    void findsAndListsAPlainInput(UnifiedPage page) {
        page.navigate(PantryView.class);

        UnifiedNativeInput note = page.find(UnifiedNativeInput.class).withPlaceholder("e.g. organic only");
        assertEquals("e.g. organic only", note.getPlaceholder());
        assertThat(page.find(UnifiedNativeInput.class).withAccessibleName("Note for the shop")).exists();
        assertThat(page.find(UnifiedNativeInput.class).withLabelContaining("note")).exists();
        // neither the checkbox <input> nor the Vaadin text field's own <input>, with the same placeholder
        assertThat(page.find(UnifiedNativeInput.class)).hasCount(1);
        assertThat(page.find(UnifiedNativeInput.class).withLabel("Deliver it")).doesNotExist();

        note.setValue("Dried");
        String view = page.describe();
        assertEquals(List.of("text field “Note for the shop” = “Dried”  page.find(UnifiedNativeInput.class).withLabel(\"Note for the shop\")"),
                view.lines().filter(l -> l.contains("UnifiedNativeInput")).map(l -> l.replaceAll(" {2,}", "  ")).toList(),
                view);
        note.clear();
        assertThat(note).isEmpty();
        assertThat(page.find(UnifiedParagraph.class).withId("note-shown")).hasText("No note");
    }

    @Test
    @DisplayName("A video is found by its accessible name, with its source, on every Testing Tool")
    void findsAVideo(UnifiedPage page) {
        page.navigate(PantryView.class);

        UnifiedVideo video = page.find(UnifiedVideo.class).withAccessibleName("How to cook lentils");
        assertEquals("assets/lentils.webm", video.getSource());
        assertThat(video).exists();
    }

    // --8<-- [start:image]
    @Test
    @DisplayName("The user sees the logo, found by its alt text (#1200)")
    void findsAnImageByItsAlt(UnifiedPage page) {
        page.navigate(ImagesView.class);

        UnifiedImage logo = page.find(UnifiedImage.class).withAccessibleName("Liukuri");
        assertThat(logo).isVisible();                // see image “Liukuri”
        assertTrue(logo.getSource().startsWith("data:image/gif"), logo.getSource());
    }
    // --8<-- [end:image]

    // --8<-- [start:video]
    @Test
    @RequiresBrowser
    @DisplayName("The user watches the lentil soup video from where it starts simmering")
    void playsAVideo(UnifiedPage page) {
        page.navigate(PantryView.class);

        UnifiedVideo video = page.find(UnifiedVideo.class).withAccessibleName("How to cook lentils");
        assertThat(video).isLoaded();                // see video “How to cook lentils” loaded
        assertTrue(video.getDuration() > 1, "its length: " + video.getDuration());
        assertTrue(video.isPaused());

        video.seek(0.6);                             // seek to “0.6” s in video “How to cook lentils”
        page.waitUntil(() -> !video.isSeeking() && Math.abs(video.getCurrentTime() - 0.6) < 0.05);
    }
    // --8<-- [end:video]

    @Test
    @RequiresTestingTool(TestingTool.BROWSERLESS)
    @DisplayName("Browserless plays no media: what a video plays asks for a real browser")
    void aVideoPlaysOnlyInABrowser(UnifiedPage page) {
        page.navigate(PantryView.class);

        UnifiedVideo video = page.find(UnifiedVideo.class);
        UnsupportedOperationException e = assertThrows(UnsupportedOperationException.class, video::isLoaded);
        assertTrue(e.getMessage().contains("@RequiresBrowser"), e.getMessage());
        assertThrows(UnsupportedOperationException.class, () -> video.seek(1));
        assertThrows(UnsupportedOperationException.class, () -> assertThat(video).isLoaded());
    }
}
