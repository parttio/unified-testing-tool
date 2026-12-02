package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * A View Diff compares a grid's loaded rows one by one (#828): what a save, a selection, a sort, a filter and a new
 * column did to a grid, the same lines on every Testing Tool. The View Diffs are not in the reports yet (#829): this
 * test reads them from the page's User Steps.
 */
@UnifiedSpringBootTest
class ViewDiffGridRowsTest {

    private UnifiedPage page;

    @BeforeEach
    void viewDiffsAreOn(UnifiedPage page) {
        this.page = page;
        org.junit.jupiter.api.Assumptions.assumeTrue(((UnifiedPageImpl) page).run().steps().viewDiffs(),
                "vaadin.testing.view-diffs is off");
    }

    @Test
    @DisplayName("Saving a person is a line of their row, selecting it a line of the grid")
    void aSaveChangesTheRowOfThePersonSaved() {
        page.navigate(PeopleView.class);
        page.find(UnifiedGrid.class).row().withCellText("Name", "Alan Turing").click();
        page.find(UnifiedTextField.class).withLabel("Name").setValue("Alan M. Turing");
        page.find(UnifiedButton.class).withText("Save").click();
        assertThat(page.find(UnifiedNotification.class)).hasText("Saved Alan M. Turing");

        Map<String, List<String>> diffs = viewDiffs();
        assertEquals(List.of("~ text field “Name”: “” → “Alan Turing”",
                "~ text field “Email”: “” → “alan@example.com”", "~ button “Save”: disabled → enabled",
                "~ grid: selected none → “Alan Turing”"),
                diffs.get("click row where Name is “Alan Turing” in grid"), diffs.toString());
        assertEquals(List.of("+ notification “Saved Alan M. Turing”",
                "~ row where Name is “Alan Turing” in grid: Name “Alan Turing” → “Alan M. Turing”"),
                diffs.get("click button “Save”"), diffs.toString());
    }

    @Test
    @DisplayName("Selecting one role, all of them, then none is one grid line each")
    void theSelectionIsOneGridLine() {
        page.navigate(UsersView.class);
        UnifiedGrid roles = page.find(UnifiedGrid.class).withTestId("roles");
        roles.row().withCellText("Role", "Editor").select();
        roles.selectAll();
        roles.deselectAll();
        assertThat(roles.row().selected()).hasCount(0);

        Map<String, List<String>> diffs = viewDiffs();
        assertEquals(List.of("~ grid (test id “roles”): selected none → “Editor”"),
                diffs.get("select row where Role is “Editor” in grid (test id “roles”)"), diffs.toString());
        assertEquals(List.of("~ grid (test id “roles”): selected “Editor” → “Admin”, “Editor”, “Viewer”"),
                diffs.get("select all rows in grid (test id “roles”)"), diffs.toString());
        assertEquals(List.of("~ grid (test id “roles”): selected “Admin”, “Editor”, “Viewer” → none"),
                diffs.get("deselect all rows in grid (test id “roles”)"), diffs.toString());
    }

    @Test
    @DisplayName("A sort is one grid line, and the rows it moved are none")
    void theSortIsOneGridLine() {
        page.navigate(UsersView.class);
        UnifiedGrid roles = page.find(UnifiedGrid.class).withTestId("roles");
        roles.column("Role").sort(SortDirection.DESCENDING);
        roles.column("Role").sort(SortDirection.ASCENDING);
        assertThat(roles.column("Role")).isSortedAscending();

        Map<String, List<String>> diffs = viewDiffs();
        assertEquals(List.of("~ grid (test id “roles”): not sorted → sorted by Role descending"),
                diffs.get("sort column “Role” descending in grid (test id “roles”)"), diffs.toString());
        assertEquals(List.of("~ grid (test id “roles”): sorted by Role descending → Role ascending"),
                diffs.get("sort column “Role” ascending in grid (test id “roles”)"), diffs.toString());
    }

    @Test
    @DisplayName("A filter that changes more than five loaded rows is one line counting them")
    void aFilterBeyondTheCapIsOneLine() {
        page.navigate(UsersView.class);
        UnifiedGrid users = page.find(UnifiedGrid.class).withTestId("users");
        users.column("Name").header().find(UnifiedTextField.class).withPlaceholder("Filter by name")
                .setValue("User 11");
        assertThat(users).hasRowCount(11);

        Map<String, List<String>> diffs = viewDiffs();
        assertEquals(List.of("~ grid (test id “users”): 120 → 11 rows (+10, -49, ~0)"),
                diffs.get("fill text field (placeholder “Filter by name”) with “User 11” in header in column “Name”"
                        + " in grid (test id “users”)"), diffs.toString());
    }

    @Test
    @DisplayName("A column that comes is one grid line")
    void aNewColumnIsOneGridLine() {
        page.navigate(UsersView.class);
        page.find(UnifiedButton.class).withText("Show archive date").click();
        assertThat(page.find(UnifiedGrid.class).withTestId("archived")).hasColumn("Archived on");

        Map<String, List<String>> diffs = viewDiffs();
        assertEquals(List.of("~ button “Show archive date” → “Hide archive date”",
                "~ grid (test id “archived”): columns Name → Name, Archived on"),
                diffs.get("click button “Show archive date”"), diffs.toString());
    }

    @Test
    @DisplayName("A row selected far down a lazy grid is compared with nothing: only loaded rows are")
    void aRowOutsideTheLoadedRowsIsNoChange() {
        page.navigate(demo.perf.LargeGridView.class);
        page.find(UnifiedGrid.class).row().withCellText("Name", "Person 250").click();
        assertThat(page.find(UnifiedTextField.class).withLabel("Name")).hasValue("Person 250");

        Map<String, List<String>> diffs = viewDiffs();
        List<String> lines = diffs.get("click row where Name is “Person 250” in grid");
        assertEquals(List.of(), lines.stream().filter(l -> l.contains(" grid")).toList(), diffs.toString());
    }

    /**
     * Each action's View Diff by the action's words. Opening another page first ends the last one's: an action's
     * View Diff is known at the next action.
     */
    private Map<String, List<String>> viewDiffs() {
        page.navigate(ProfileView.class);
        StepRecorder steps = ((UnifiedPageImpl) page).run().steps();
        return steps.entries().stream().filter(e -> e instanceof StepRecorder.Step s && s.viewDiff() != null)
                .map(e -> (StepRecorder.Step) e)
                .collect(Collectors.toMap(s -> s.phrase().render(),
                        s -> s.viewDiff().changes().stream().map(ViewDiff.ViewChange::text).toList(),
                        (a, b) -> a, java.util.LinkedHashMap::new));
    }
}
