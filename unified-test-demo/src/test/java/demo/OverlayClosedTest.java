package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.UnifiedAssertionError;
import com.vaadin.testing.unified.RequiresBrowser;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedConfirmDialog;
import com.vaadin.testing.unified.component.UnifiedDialog;
import com.vaadin.testing.unified.component.UnifiedNotification;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;

/**
 * "Closed" checks on overlays pass only when no overlay the lookup matches is open, and they wait for it (#687).
 */
@UnifiedSpringBootTest
class OverlayClosedTest {

    private static final Duration SHORT = Duration.ofMillis(500);

    private void openTwoDialogs(UnifiedPage page) {
        page.navigate(StackedOverlaysView.class);
        page.find(UnifiedButton.class).withText("Open two dialogs").click();
        assertThat(page.find(UnifiedDialog.class)).hasCount(2);
    }

    @Test
    @DisplayName("A dialog lookup is not closed while one of the dialogs it matches is open, and the failure names it")
    void aDialogLookupIsNotClosedWhileOneOfItsDialogsIsOpen(UnifiedPage page) {
        openTwoDialogs(page);

        UnifiedAssertionError bothOpen = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page.find(UnifiedDialog.class).withTimeout(SHORT)).isClosed());
        assertTrue(bothOpen.getFound().contains("dialog “First”, dialog “Second”"), bothOpen.getMessage());

        page.find(UnifiedDialog.class).withHeaderTitle("Second").find(UnifiedButton.class).withText("Close second")
                .click();

        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page.find(UnifiedDialog.class).withTimeout(SHORT)).isClosed());
        assertTrue(failure.getFound().contains("dialog “First”"), failure.getMessage());
        assertFalse(failure.getFound().contains("Second"), failure.getMessage());

        page.find(UnifiedDialog.class).withHeaderTitle("First").find(UnifiedButton.class).withText("Close first")
                .click();

        assertThat(page.find(UnifiedDialog.class)).isClosed();
    }

    // --8<-- [start:filteredDialogClosed]
    @Test
    @DisplayName("A dialog found by its header is closed once it closes, while another dialog stays open")
    void aDialogFoundByItsHeaderIsClosedWhileAnotherStaysOpen(UnifiedPage page) {
        openTwoDialogs(page);
        UnifiedDialog second = page.find(UnifiedDialog.class).withHeaderTitle("Second");

        second.find(UnifiedButton.class).withText("Close second").click();

        assertThat(second).isClosed();
        assertThat(page.find(UnifiedDialog.class).withHeaderTitle("First")).isOpen();
    }
    // --8<-- [end:filteredDialogClosed]

    @Test
    @DisplayName("A confirm dialog lookup is not closed while one of the dialogs it matches is open")
    void aConfirmDialogLookupIsNotClosedWhileOneOfItsDialogsIsOpen(UnifiedPage page) {
        page.navigate(StackedOverlaysView.class);
        page.find(UnifiedButton.class).withText("Open two confirm dialogs").click();
        assertThat(page.find(UnifiedConfirmDialog.class)).hasCount(2);

        UnifiedAssertionError bothOpen = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page.find(UnifiedConfirmDialog.class).withTimeout(SHORT)).isClosed());
        assertTrue(bothOpen.getFound().contains("dialog “First?”, dialog “Second?”"), bothOpen.getMessage());

        page.find(UnifiedConfirmDialog.class).withHeaderTitle("Second?").confirm();

        assertThat(page.find(UnifiedConfirmDialog.class).withHeaderTitle("Second?")).isClosed();
        UnifiedAssertionError oneOpen = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(page.find(UnifiedConfirmDialog.class).withTimeout(SHORT)).isClosed());
        assertTrue(oneOpen.getFound().contains("dialog “First?”"), oneOpen.getMessage());

        page.find(UnifiedConfirmDialog.class).withHeaderTitle("First?").confirm();

        assertThat(page.find(UnifiedConfirmDialog.class)).isClosed();
    }

    @Test
    @RequiresBrowser // the notification's duration runs in the browser: on Browserless it stays open
    @DisplayName("A notification is closed once its duration has elapsed, and not while it shows")
    void aNotificationIsClosedOnceItsDurationElapsed(UnifiedPage page) {
        page.navigate(StackedOverlaysView.class);
        page.find(UnifiedButton.class).withText("Notify briefly").click();
        UnifiedNotification saved = page.find(UnifiedNotification.class).withText("Saved for a moment");
        assertThat(saved).isOpen();

        assertThrows(UnifiedAssertionError.class, () -> assertThat(saved.withTimeout(Duration.ofMillis(200))).isClosed());

        assertThat(saved).isClosed();
    }

    // --8<-- [start:notificationClosed]
    @Test
    @DisplayName("A notification is closed once the user dismisses it")
    void aNotificationIsClosedOnceDismissed(UnifiedPage page) {
        page.navigate(StackedOverlaysView.class);
        page.find(UnifiedButton.class).withText("Notify until dismissed").click();
        UnifiedNotification saved = page.find(UnifiedNotification.class).withTextContaining("Saved until dismissed");
        assertThat(saved).isOpen(); // isClosed() rightly passes while the notification hasn't shown yet

        UnifiedAssertionError open = assertThrows(UnifiedAssertionError.class,
                () -> assertThat(saved.withTimeout(SHORT)).isClosed());
        assertTrue(open.getFound().contains("notification “Saved until dismissedDismiss”"), open.getMessage());

        page.find(UnifiedButton.class).withText("Dismiss").click();

        assertThat(saved).isClosed();
    }
    // --8<-- [end:notificationClosed]

    @Test
    @DisplayName("waitUntil(..) retries a condition that reads an element from all() which has gone, until it holds")
    void waitUntilRetriesAReadOfAGoneElementFromAll(UnifiedPage page) {
        openTwoDialogs(page);
        List<UnifiedDialog> dialogs = page.find(UnifiedDialog.class).all();

        // closes "Second" now and "First" 300 ms later: the 2nd dialog of the list has gone long before none is open
        page.find(UnifiedButton.class).withText("Close both, one by one").click();

        long start = System.nanoTime();
        page.waitUntil(() -> page.find(UnifiedDialog.class).all().isEmpty() || !dialogs.get(1).isOpen());
        Duration waited = Duration.ofNanos(System.nanoTime() - start);
        assertTrue(waited.compareTo(Duration.ofSeconds(5)) < 0, "waited " + waited);
    }
}
