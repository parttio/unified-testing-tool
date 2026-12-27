package parity;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.vaadin.flow.component.html.Div;
import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedContainer;
import com.vaadin.testing.unified.component.UnifiedDetails;
import com.vaadin.testing.unified.component.UnifiedDialog;
import com.vaadin.testing.unified.component.UnifiedDiv;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedSpan;
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * What only the Vaadin 8 Testing Tool does: stand-in names for nameless buttons, Labels, and the "not supported on
 * Vaadin 8" failures for what a Vaadin 8 application doesn't have in its page, and overlays read while they fade. The
 * stand-ins, name-map and fading-overlays views are only in the Vaadin 8 copy.
 */
@UnifiedUITest
@ParityCheck
@RequiresTestingTool(TestingTool.VAADIN_8)
class Vaadin8OnlyTest {

    private static final String NOT_SUPPORTED = "is not supported on Vaadin 8";

    /** The messages of what {@code action} threw, its causes' too: the failure a test author reads. */
    private static String failureOf(Runnable action) {
        try {
            action.run();
        } catch (Throwable thrown) {
            StringBuilder messages = new StringBuilder();
            for (Throwable t = thrown; t != null; t = t.getCause()) {
                messages.append(t.getClass().getSimpleName()).append(": ").append(t.getMessage()).append('\n');
            }
            return messages.toString();
        }
        return fail("Expected a failure");
    }

    @Test
    @DisplayName("An image icon's alt text names a button before its tooltip does")
    void namesAnIconButtonByItsAltFirst(UnifiedPage page) {
        page.navigate("stand-ins");

        page.find(UnifiedButton.class).withAccessibleName("Archive account").click();

        assertThat(page.find(UnifiedNotification.class).withText("Account archived")).isOpen();
        assertThat(page.find(UnifiedButton.class).withAccessibleName("Move to the archive")).doesNotExist();
    }

    @Test
    @DisplayName("A font icon's button is named by its tooltip")
    void namesAFontIconButtonByItsTooltip(UnifiedPage page) {
        page.navigate("stand-ins");

        page.find(UnifiedButton.class).withAccessibleName("Print profile").click();

        assertThat(page.find(UnifiedNotification.class).withText("Printing")).isOpen();
    }

    @Test
    @DisplayName("A Label is a span or a div with the v-label class")
    void findsALabelByItsClassName(UnifiedPage page) {
        page.navigate("stand-ins");

        assertThat(page.find(UnifiedSpan.class).withClassName("v-label").withText("Stand-in names")).exists();
        assertThat(page.find(UnifiedDiv.class).withClassName("v-label").withText("Stand-in names")).exists();
    }

    @Test
    @DisplayName("A layout found by its id scopes the lookups inside it")
    void findsAContainerById(UnifiedPage page) {
        page.navigate("stand-ins");

        UnifiedContainer toolbar = page.find(UnifiedContainer.class).withId("toolbar");

        assertThat(page.find(UnifiedButton.class).withText("Refresh")).hasCount(2);
        assertThat(toolbar.find(UnifiedButton.class).withText("Refresh")).hasCount(1);
        assertThat(page.find(UnifiedContainer.class).withTestId("toolbar")).exists();
    }

    @Test
    @DisplayName("A Wrapper the Vaadin 8 Testing Tool doesn't support fails, saying so")
    void anUnsupportedWrapperFails(UnifiedPage page) {
        page.navigate("stand-ins");

        String failure = failureOf(() -> page.find(UnifiedDetails.class).withSummaryText("More").open());

        assertTrue(failure.contains(NOT_SUPPORTED) && failure.contains("Details (<vaadin-details>)"), failure);
        assertTrue(failure.contains("@ParityCheck"), failure);
    }

    @Test
    @DisplayName("The Name Map names a button by a container and a position, or by a CSS selector")
    void namesButtonsFromTheNameMap(UnifiedPage page) {
        page.navigate("name-map");

        page.find(UnifiedButton.class).withAccessibleName("Settings").click();
        assertThat(page.find(UnifiedNotification.class).withText("Settings opened")).isOpen();

        page.find(UnifiedButton.class).withAccessibleName("Share").click();
        assertThat(page.find(UnifiedNotification.class).withText("Shared")).isOpen();
    }

    @Test
    @DisplayName("A name the Name Map has no entry for fails, naming the Name Map")
    void aNameMissingFromTheNameMapFails(UnifiedPage page) {
        page.navigate("name-map");

        String failure = failureOf(() -> page.find(UnifiedButton.class).withAccessibleName("Help").click());

        assertTrue(failure.contains("the Name Map (vaadin8-name-map.txt) has no entry \u201cHelp\u201d"), failure);
    }

    @Test
    @DisplayName("The Findable View says which names come from the Name Map")
    void theFindableViewSaysWhereANameCameFrom(UnifiedPage page) {
        page.navigate("name-map");

        String view = page.describe();

        assertTrue(view.contains("Settings") && view.contains("name from the Name Map"), view);
    }

    @Test
    @DisplayName("The Findable View lists a button by its tooltip, saying so")
    void theFindableViewListsTooltipNames(UnifiedPage page) {
        page.navigate("stand-ins");

        String view = page.describe();

        assertTrue(view.contains("Print profile") && view.contains("Center text")
                && view.contains("name from its tooltip"), view);
        assertTrue(view.contains("Archive account") && view.contains("name from its image's alt"), view);
    }

    @Test
    @DisplayName("A column found by its id fails, saying so")
    void aColumnFoundByIdFails(UnifiedPage page) {
        UnifiedGrid roles = GridParityTest.grid(page, "roles");

        String failure = failureOf(() -> roles.columnWithId("owner").getCellTexts());

        assertTrue(failure.contains("A column found by its id (columnWithId(\"owner\")) " + NOT_SUPPORTED), failure);
    }

    @Test
    @DisplayName("A span without the v-label class fails, saying so")
    void aSpanWithoutTheLabelClassFails(UnifiedPage page) {
        page.navigate("stand-ins");

        String failure = failureOf(() -> page.find(UnifiedSpan.class).withText("Stand-in names").getText());

        assertTrue(failure.contains(NOT_SUPPORTED) && failure.contains("withClassName(\"v-label\")"), failure);
    }

    @Test
    @DisplayName("Navigating to a Flow view class fails, saying so")
    void navigatingToAViewClassFails(UnifiedPage page) {
        String failure = failureOf(() -> page.navigate(Div.class));

        assertTrue(failure.contains(NOT_SUPPORTED), failure);
    }

    @Test
    @DisplayName("A dialog is open while it still fades in")
    void aDialogFadingInIsOpen(UnifiedPage page) {
        page.navigate("fading-overlays");
        page.find(UnifiedButton.class).withText("Open dialog").click();

        assertTrue(page.find(UnifiedDialog.class).withHeaderTitle("Confirm order").isOpen());
    }

    @Test
    @DisplayName("A notification is open while it still fades in")
    void aNotificationFadingInIsOpen(UnifiedPage page) {
        page.navigate("fading-overlays");
        page.find(UnifiedButton.class).withText("Notify").click();

        assertTrue(page.find(UnifiedNotification.class).withText("Order confirmed").isOpen());
    }

    @Test
    @DisplayName("A dialog the user closed is closed while it still fades out")
    void aDialogFadingOutIsClosed(UnifiedPage page) {
        page.navigate("fading-overlays/out");
        page.find(UnifiedButton.class).withText("Open dialog").click();
        UnifiedDialog dialog = page.find(UnifiedDialog.class).withHeaderTitle("Confirm order");

        dialog.find(UnifiedButton.class).withText("Confirm").click();

        assertThat(dialog.withTimeout(Duration.ofSeconds(2))).isClosed();
        assertThat(dialog).exists(); // still fading out, not gone
    }
}
