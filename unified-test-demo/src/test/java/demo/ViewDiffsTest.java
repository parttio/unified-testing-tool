package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedDialog;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.internal.UnifiedPageImpl;
import com.vaadin.testing.unified.internal.steps.StepRecorder;
import com.vaadin.testing.unified.internal.steps.ViewDiff;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Each action records its View Diff, what it changed, the same on every Testing Tool (ADR 0027): read here from
 * the page's User Steps; {@link ViewDiffsFilesTest} reads them from the files a run writes (#829).
 */
@UnifiedSpringBootTest
class ViewDiffsTest {

    @Test
    @DisplayName("Each action's View Diff lists what it changed, the same on every Testing Tool")
    void eachActionRecordsWhatItChanged(UnifiedPage page) {
        org.junit.jupiter.api.Assumptions.assumeTrue(((UnifiedPageImpl) page).run().steps().viewDiffs(),
                "vaadin.testing.view-diffs is off");
        page.navigate(PeopleView.class);
        page.find(UnifiedGrid.class).row().withCellText("Name", "Alan Turing").click();
        page.find(UnifiedTextField.class).withLabel("Name").setValue("Alan M. Turing");
        page.find(UnifiedButton.class).withText("Save").click();
        assertThat(page.find(UnifiedNotification.class)).hasText("Saved Alan M. Turing");
        page.find(UnifiedTextField.class).withLabel("Email").element().click();
        page.navigate(ProfileView.class);
        page.find(UnifiedButton.class).withText("Change email").click();
        page.find(UnifiedDialog.class).find(UnifiedButton.class).withText("Cancel").click();

        Map<String, List<String>> diffs = viewDiffs(page);
        assertEquals(List.of("~ text field “Name”: “” → “Alan Turing”",
                "~ text field “Email”: “” → “alan@example.com”", "~ button “Save”: disabled → enabled",
                "~ grid: selected none → “Alan Turing”"),
                diffs.get("click row where Name is “Alan Turing” in grid"), diffs.toString());
        assertEquals(List.of(), diffs.get("fill text field “Name” with “Alan M. Turing”"),
                "the value the step typed is left out");
        assertEquals(List.of("+ notification “Saved Alan M. Turing”",
                "~ row where Name is “Alan Turing” in grid: Name “Alan Turing” → “Alan M. Turing”"),
                diffs.get("click button “Save”"));
        assertEquals(List.of(), diffs.get("click text field “Email”"), "a click that changes nothing");
        assertEquals(List.of("~ path “/people” → “/profile” (7 components)"), diffs.get("open Profile"));
        assertEquals(List.of("+ dialog “Change email” (3 components)"), diffs.get("click button “Change email”"));
    }

    /** Each action's View Diff by the action's words; an action whose View Diff isn't known yet is left out. */
    private static Map<String, List<String>> viewDiffs(UnifiedPage page) {
        StepRecorder steps = ((UnifiedPageImpl) page).run().steps();
        return steps.entries().stream().filter(e -> e instanceof StepRecorder.Step s && s.viewDiff() != null)
                .map(e -> (StepRecorder.Step) e)
                .collect(Collectors.toMap(s -> s.phrase().render(),
                        s -> s.viewDiff().changes().stream().map(ViewDiff.ViewChange::text).toList(),
                        (a, b) -> a, java.util.LinkedHashMap::new));
    }
}
