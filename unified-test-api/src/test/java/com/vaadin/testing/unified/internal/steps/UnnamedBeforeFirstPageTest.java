package com.vaadin.testing.unified.internal.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.testing.unified.component.UnifiedButton;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The Unnamed Controls of what a Testing Tool shows before the test opens a page: Browserless shows the root view
 * there, a browser a blank page, so they are of no page the test saw (ADR 0038, #1204).
 */
class UnnamedBeforeFirstPageTest {

    private static final String UNNAMED = "text field (no name; placeholder “Search”)";

    private final FakePage fake = new FakePage()
            .add("vaadin-text-field", "placeholder", "Search", "node", "1:4")
            .add("vaadin-button", "text", "Save", "node", "1:9");

    UnnamedBeforeFirstPageTest() {
        fake.steps.viewDiffs(ViewDiff.viewer(fake.page.run()));
    }

    private void leaveTheRootView() {
        fake.components.remove(0);
    }

    @Test
    void aControlOfTheRootViewIsNotReportedUnderTheFirstPageOpened() {
        fake.page.navigate("people");
        leaveTheRootView();
        fake.page.find(UnifiedButton.class).withText("Save").click();
        fake.steps.testReturned();

        assertEquals(List.of(), fake.steps.unnamed());
    }

    @Test
    void aControlStillThereOnTheFirstPageIsReported() {
        fake.page.navigate("people");
        fake.steps.testReturned();

        assertEquals(List.of(UNNAMED), fake.steps.unnamed());
    }

    @Test
    void aControlOnAPageTheTestLeavesIsReported() {
        fake.page.navigate("people");
        fake.page.navigate("orders");
        leaveTheRootView();
        fake.steps.testReturned();

        assertEquals(List.of(UNNAMED), fake.steps.unnamed());
    }

    @Test
    void withoutOpeningAPageTheViewShownIsTheTests() {
        fake.page.find(UnifiedButton.class).withText("Save").click();
        leaveTheRootView();
        fake.steps.testReturned();

        assertEquals(List.of(UNNAMED), fake.steps.unnamed());
    }
}
