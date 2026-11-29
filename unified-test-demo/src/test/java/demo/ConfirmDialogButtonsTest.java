package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.html.Span;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedConfirmDialog;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * An open ConfirmDialog's buttons are buttons a test finds, clicks and sees listed, the same on every Testing Tool:
 * on Browserless too, where the web component's own buttons are not Flow components (#761).
 */
@UnifiedSpringBootTest
class ConfirmDialogButtonsTest {

    private UnifiedConfirmDialog closeEditor(UnifiedPage page) {
        page.navigate(ConfirmDialogButtonsView.class);
        page.find(UnifiedButton.class).withText("Close editor").click();
        return page.find(UnifiedConfirmDialog.class).withHeaderTitle("Unsaved changes");
    }

    private void assertAnswer(UnifiedPage page, String answer) {
        assertThat(page.findComponent(Span.class).withId("answer")).hasText(answer);
    }

    @Test
    @DisplayName("The dialog's Save button is found once, and clicking it confirms and closes the dialog")
    void clicksTheConfirmButton(UnifiedPage page) {
        UnifiedConfirmDialog dialog = closeEditor(page);

        assertThat(page.find(UnifiedButton.class).withText("Save")).hasCount(1);
        page.find(UnifiedButton.class).withText("Save").click();

        assertThat(dialog).isClosed();
        assertAnswer(page, "Confirmed");
    }

    @Test
    @DisplayName("The dialog's Discard button rejects and closes the dialog")
    void clicksTheRejectButton(UnifiedPage page) {
        UnifiedConfirmDialog dialog = closeEditor(page);

        assertThat(page.find(UnifiedButton.class).withText("Discard")).hasCount(1);
        page.find(UnifiedButton.class).withText("Discard").click();

        assertThat(dialog).isClosed();
        assertAnswer(page, "Rejected");
    }

    @Test
    @DisplayName("The dialog's Keep editing button, found inside the dialog, cancels and closes it")
    void clicksTheCancelButtonInsideTheDialog(UnifiedPage page) {
        UnifiedConfirmDialog dialog = closeEditor(page);

        assertThat(page.findComponent(ConfirmDialog.class).find(UnifiedButton.class).withText("Keep editing")).hasCount(1);
        page.findComponent(ConfirmDialog.class).find(UnifiedButton.class).withText("Keep editing").click();

        assertThat(dialog).isClosed();
        assertAnswer(page, "Cancelled");
    }

    @Test
    @DisplayName("A dialog shows no Reject or Cancel button it doesn't enable")
    void noHiddenButtons(UnifiedPage page) {
        page.navigate(ConfirmDialogButtonsView.class);
        page.find(UnifiedButton.class).withText("Publish").click();
        UnifiedConfirmDialog dialog = page.find(UnifiedConfirmDialog.class).withHeaderTitle("Publish the post?");

        assertThat(page.findComponent(ConfirmDialog.class).find(UnifiedButton.class).visible()).hasCount(1);
        assertThat(page.find(UnifiedButton.class).withText("Publish now")).isVisible().isEnabled();
        assertThat(page.find(UnifiedButton.class).withText("Reject").visible()).doesNotExist();
        assertThat(page.find(UnifiedButton.class).withText("Cancel").visible()).doesNotExist();
    }

    @Test
    @DisplayName("The application's own confirm button is found once, and clicking it confirms")
    void clicksTheApplicationsOwnConfirmButton(UnifiedPage page) {
        page.navigate(ConfirmDialogButtonsView.class);
        page.find(UnifiedButton.class).withText("Send invoice").click();
        UnifiedConfirmDialog dialog = page.find(UnifiedConfirmDialog.class).withHeaderTitle("Send the invoice?");

        assertThat(page.findComponent(ConfirmDialog.class).find(UnifiedButton.class).visible()).hasCount(1);
        assertThat(page.find(UnifiedButton.class).withText("Go")).hasCount(1);
        assertThat(page.find(UnifiedButton.class).withText("Confirm").visible()).doesNotExist();
        page.find(UnifiedButton.class).withText("Go").click();

        assertThat(dialog).isClosed();
        assertAnswer(page, "Confirmed");
    }

    @Test
    @DisplayName("Once the dialog has closed, none of its buttons is found")
    void noButtonsOnceClosed(UnifiedPage page) {
        UnifiedConfirmDialog dialog = closeEditor(page);

        dialog.confirm();

        assertThat(dialog).isClosed();
        assertThat(page.find(UnifiedButton.class).withText("Save")).doesNotExist();
        assertThat(page.find(UnifiedButton.class).withText("Discard")).doesNotExist();
        assertThat(page.find(UnifiedButton.class).withText("Keep editing")).doesNotExist();
    }

    @Test
    @DisplayName("The Findable View lists the dialog, not its own buttons, which its actions press")
    void describesTheDialogNotItsOwnButtons(UnifiedPage page) {
        closeEditor(page);

        assertEquals(List.of(
                "confirm dialog “Unsaved changes”  page.find(UnifiedConfirmDialog.class).withHeaderTitle(\"Unsaved changes\")",
                "button “Close editor”             page.find(UnifiedButton.class).withText(\"Close editor\")",
                "button “Publish”                  page.find(UnifiedButton.class).withText(\"Publish\")",
                "button “Send invoice”             page.find(UnifiedButton.class).withText(\"Send invoice\")"),
                page.describe().lines().skip(1).toList());
    }
}
