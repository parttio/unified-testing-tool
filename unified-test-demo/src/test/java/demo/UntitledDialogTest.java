package demo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedTemplate;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.internal.UnifiedPageImpl;
import com.vaadin.testing.unified.internal.steps.StepRecorder;
import com.vaadin.testing.unified.internal.steps.ViewDiff;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import demo.template.OrderEditor;
import demo.template.OrderEditorView;
import java.util.List;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** A Dialog with no header title is listed and diffed like any other, as a dialog with no name (#942). */
@UnifiedSpringBootTest
class UntitledDialogTest {

    @Test
    @DisplayName("The Findable View lists a dialog with no header title as a dialog with no name")
    void listsADialogWithNoHeaderTitle(UnifiedPage page) {
        page.navigate(UntitledDialogView.class);
        page.find(UnifiedButton.class).withText("New order").click();

        String view = page.describe();

        assertEquals(List.of(), view.lines().filter(l -> l.startsWith("Not listed")).toList(), view);
        assertEquals(List.of("dialog (no name; id “order”)  page.find(UnifiedDialog.class).withId(\"order\")"),
                view.lines().filter(l -> l.startsWith("dialog")).map(l -> l.replaceAll(" {2,}", "  ")).toList(),
                view);
    }

    @Test
    @DisplayName("Opening a dialog with no header title is in the click's View Diff")
    void viewDiffTellsTheDialogOpened(UnifiedPage page) {
        StepRecorder steps = ((UnifiedPageImpl) page).run().steps();
        Assumptions.assumeTrue(steps.viewDiffs(), "vaadin.testing.view-diffs is off");
        page.navigate(UntitledDialogView.class);
        page.find(UnifiedButton.class).withText("New order").click();
        page.find(UnifiedTextField.class).withLabel("Customer").element().click(); // ends the click's View Diff

        List<String> changes = steps.entries().stream()
                .filter(e -> e instanceof StepRecorder.Step s && s.viewDiff() != null
                        && s.phrase().render().equals("click button “New order”"))
                .map(e -> (StepRecorder.Step) e).findFirst().orElseThrow()
                .viewDiff().changes().stream().map(ViewDiff.ViewChange::text).toList();
        assertEquals(List.of("+ dialog (1 component)"), changes);
    }

    @Test
    @DisplayName("A Template's Findable View lists the dialog with no header title it binds by @Id")
    void templateListsItsDialogWithNoHeaderTitle(UnifiedPage page) {
        page.navigate(OrderEditorView.class);
        UnifiedTemplate editor = page.findTemplate(OrderEditor.class);
        editor.find(UnifiedButton.class).withText("New order").click();

        String view = editor.describe();

        assertEquals(List.of(), view.lines().filter(l -> l.startsWith("Not listed")).toList(), view);
        assertEquals(List.of("dialog (no name; id “dialog”)  find(UnifiedDialog.class).withId(\"dialog\")"),
                view.lines().filter(l -> l.startsWith("dialog")).map(l -> l.replaceAll(" {2,}", "  ")).toList(),
                view);
    }
}
