package com.vaadin.testing.unified.internal.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.testing.unified.internal.FindableView.ViewComponent;
import com.vaadin.testing.unified.internal.FindableView.ViewGrid;
import com.vaadin.testing.unified.spi.ElementFacts.Node;
import com.vaadin.testing.unified.spi.GridRows;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * A View Diff compares a grid's loaded rows one by one, by Flow's data key (ADR 0027, #828): row lines for rows that
 * appeared, vanished or changed, at most 5 per grid, and one grid line each for selection, sort and columns.
 */
class ViewDiffGridRowsTest {

    private static final Node GRID = new Node(1, 4);

    /** A row: its key, index and cells; null cells are ones the Testing Tool can't read. */
    private static GridRows.Row row(String key, int index, String... cells) {
        return new GridRows.Row(key, index, Arrays.asList(cells), false, false);
    }

    private static GridRows.Row selected(GridRows.Row r) {
        return new GridRows.Row(r.key(), r.index(), r.cells(), true, r.detailsOpen());
    }

    private static GridRows.Row detailsOpen(GridRows.Row r) {
        return new GridRows.Row(r.key(), r.index(), r.cells(), r.selected(), true);
    }

    private static ViewComponent grid(String testId, int total, List<String> headers, List<GridRows.Sort> sort,
            GridRows.Row... rows) {
        String summary = total + (total == 1 ? " row" : " rows")
                + (headers.stream().allMatch(String::isBlank) ? ""
                        : ": " + String.join(", ", headers.stream().filter(h -> !h.isBlank()).toList()));
        return new ViewComponent(GRID, "grid", null, null, List.of(summary), null,
                new ViewGrid(testId, total, headers, new GridRows(List.of(rows), sort)));
    }

    private static ViewComponent people(GridRows.Row... rows) {
        return grid(null, rows.length, List.of("Name", "Email"), List.of(), rows);
    }

    private static List<String> lines(ViewComponent before, ViewComponent after) {
        return ViewDiff.between(new ViewDiff.View("people", List.of(before)),
                new ViewDiff.View("people", List.of(after)), Phrase.of("click", null)).changes().stream()
                .map(ViewDiff.ViewChange::text).toList();
    }

    @Test
    void aSecretInACellIsMaskedInBothViewsSoItIsNoChangeAndNeverShown() {
        // the view before holds the value in clear, as it was taken before the test declared it secret (#829)
        java.util.function.UnaryOperator<String> mask = s -> s.replace("alan@example.com", "••••");
        List<String> lines = ViewDiff.between(
                new ViewDiff.View("people", List.of(people(row("2", 0, "Alan Turing", "alan@example.com")))),
                new ViewDiff.View("people", List.of(people(row("2", 0, "Alan M. Turing", "••••")))),
                Phrase.of("click", null), mask).changes().stream().map(ViewDiff.ViewChange::text).toList();

        assertEquals(List.of("~ row where Name is “Alan Turing” in grid: Name “Alan Turing” → “Alan M. Turing”"),
                lines);
    }

    @Test
    void aChangedCellIsALineOfItsRowNamedTheWayUserStepsNameIt() {
        assertEquals(List.of("~ row where Name is “Alan Turing” in grid: Name “Alan Turing” → “Alan M. Turing”"),
                lines(people(row("1", 0, "Ada Lovelace", "ada@example.com"),
                        row("2", 1, "Alan Turing", "alan@example.com")),
                        people(row("1", 0, "Ada Lovelace", "ada@example.com"),
                                row("2", 1, "Alan M. Turing", "alan@example.com"))));
    }

    @Test
    void aRowThatAppearsOrVanishesIsALineAndTheCountTheyExplainIsNone() {
        assertEquals(List.of("+ row where Name is “Grace Hopper” in grid", "- row where Name is “Ada Lovelace” in grid"),
                lines(people(row("1", 0, "Ada Lovelace", "ada@example.com"),
                        row("2", 1, "Alan Turing", "alan@example.com")),
                        people(row("2", 0, "Alan Turing", "alan@example.com"),
                                row("3", 1, "Grace Hopper", "grace@example.com"))));
        assertEquals(List.of("~ grid: 2 → 4 rows", "+ row where Name is “Grace Hopper” in grid"),
                lines(people(row("1", 0, "Ada Lovelace", "ada@example.com"),
                        row("2", 1, "Alan Turing", "alan@example.com")),
                        grid(null, 4, List.of("Name", "Email"), List.of(),
                                row("1", 0, "Ada Lovelace", "ada@example.com"),
                                row("2", 1, "Alan Turing", "alan@example.com"),
                                row("3", 2, "Grace Hopper", "grace@example.com"))),
                "a row count the loaded rows don't explain is the grid's own line");
    }

    @Test
    void aRowIsNamedByTheFirstColumnThatTellsItApartElseByItsIndex() {
        assertEquals(List.of("~ row where Email is “b@example.com” in grid: Name “Bob” → “Rob”",
                "~ row at index 2 in grid: Name “Bob” → “Rob”"),
                lines(people(row("1", 0, "Bob", "a@example.com"), row("2", 1, "Bob", "b@example.com"),
                        row("3", 2, "Bob", "a@example.com")),
                        people(row("1", 0, "Bob", "a@example.com"), row("2", 1, "Rob", "b@example.com"),
                                row("3", 2, "Rob", "a@example.com"))));
    }

    @Test
    void openingOrClosingDetailsIsALineOfTheRow() {
        GridRows.Row alan = row("2", 1, "Alan Turing", "alan@example.com");

        assertEquals(List.of("~ row where Name is “Alan Turing” in grid: details open"),
                lines(people(alan), people(detailsOpen(alan))));
        assertEquals(List.of("~ row where Name is “Alan Turing” in grid: details closed"),
                lines(people(detailsOpen(alan)), people(alan)));
    }

    // ---------------------------------------------------------------- the cap

    private static GridRows.Row user(int n, int index) {
        return row("k" + n, index, "User " + n, null);
    }

    @Test
    void beyondFiveRowLinesAGridIsOneLineCountingThem() {
        List<GridRows.Row> before = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            before.add(user(i + 1, i));
        }
        // a filter: User 11 kept its key, User 110..119 came in
        List<GridRows.Row> after = new ArrayList<>(List.of(user(11, 0)));
        for (int i = 0; i < 10; i++) {
            after.add(user(110 + i, i + 1));
        }
        List<String> headers = List.of("Name", "Actions");

        assertEquals(List.of("~ grid (test id “users”): 120 → 11 rows (+10, -49, ~0)"),
                lines(grid("users", 120, headers, List.of(), before.toArray(GridRows.Row[]::new)),
                        grid("users", 11, headers, List.of(), after.toArray(GridRows.Row[]::new))));
    }

    @Test
    void fiveRowLinesAreAllListed() {
        GridRows.Row[] before = { user(1, 0), user(2, 1), user(3, 2), user(4, 3), user(5, 4) };
        GridRows.Row[] after = new GridRows.Row[5];
        for (int i = 0; i < 5; i++) {
            after[i] = detailsOpen(before[i]);
        }
        List<String> headers = List.of("Name", "Actions");

        assertEquals(5, lines(grid("users", 5, headers, List.of(), before),
                grid("users", 5, headers, List.of(), after)).size());
    }

    // ---------------------------------------------------------------- grid lines

    private static ViewComponent roles(List<GridRows.Sort> sort, GridRows.Row... rows) {
        return grid("roles", 3, List.of("Role", ""), sort, rows);
    }

    private static final GridRows.Row ADMIN = row("a", 0, "Admin", "Ada");
    private static final GridRows.Row EDITOR = row("e", 1, "Editor", "Bob");
    private static final GridRows.Row VIEWER = row("v", 2, "Viewer", "Cy");

    @Test
    void theSelectionIsOneGridLineNamingTheSelectedRows() {
        assertEquals(List.of("~ grid (test id “roles”): selected none → “Editor”"),
                lines(roles(List.of(), ADMIN, EDITOR, VIEWER), roles(List.of(), ADMIN, selected(EDITOR), VIEWER)));
        assertEquals(List.of("~ grid (test id “roles”): selected “Admin”, “Editor”, “Viewer” → none"),
                lines(roles(List.of(), selected(ADMIN), selected(EDITOR), selected(VIEWER)),
                        roles(List.of(), ADMIN, EDITOR, VIEWER)));
    }

    @Test
    void theSortIsOneGridLineAndTheRowsItMovedAreNone() {
        GridRows.Sort descending = new GridRows.Sort(0, SortDirection.DESCENDING);
        GridRows.Sort ascending = new GridRows.Sort(0, SortDirection.ASCENDING);
        GridRows.Row[] sortedDown = { row("v", 0, "Viewer", "Cy"), row("e", 1, "Editor", "Bob"),
                row("a", 2, "Admin", "Ada") };

        assertEquals(List.of("~ grid (test id “roles”): not sorted → sorted by Role descending"),
                lines(roles(List.of(), ADMIN, EDITOR, VIEWER), roles(List.of(descending), sortedDown)));
        assertEquals(List.of("~ grid (test id “roles”): sorted by Role descending → Role ascending"),
                lines(roles(List.of(descending), sortedDown), roles(List.of(ascending), ADMIN, EDITOR, VIEWER)));
        assertEquals(List.of("~ grid (test id “roles”): sorted by Role ascending → not sorted"),
                lines(roles(List.of(ascending), ADMIN, EDITOR, VIEWER), roles(List.of(), ADMIN, EDITOR, VIEWER)));
    }

    @Test
    void theColumnsAreOneGridLine() {
        assertEquals(List.of("~ grid (test id “archived”): columns Name → Name, Archived on"),
                lines(grid("archived", 1, List.of("Name"), List.of(), row("1", 0, "Old report")),
                        grid("archived", 1, List.of("Name", "Archived on"), List.of(),
                                row("1", 0, "Old report", "2024-01-31"))));
    }

    // ---------------------------------------------------------------- only loaded rows

    @Test
    void rowsThatOnlyLeftOrCameIntoTheLoadedRangeAreNoChange() {
        List<GridRows.Row> first = new ArrayList<>();
        List<GridRows.Row> later = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            first.add(user(i + 1, i));
            later.add(i == 0 ? selected(user(251, 250)) : user(i + 250, i + 249));
        }
        List<String> headers = List.of("Name");

        assertEquals(List.of(), lines(grid(null, 500, headers, List.of(), first.toArray(GridRows.Row[]::new)),
                grid(null, 500, headers, List.of(), later.toArray(GridRows.Row[]::new))),
                "a row selected as it came into the loaded range is compared with nothing");
    }

    @Test
    void aCellTheTestingToolCantReadIsSkipped() {
        assertEquals(List.of(), lines(grid("users", 1, List.of("Name", "Actions"), List.of(), row("1", 0, "User 1",
                "Edit")), grid("users", 1, List.of("Name", "Actions"), List.of(), row("1", 0, "User 1", null))));
    }

    @Test
    void aRowFlowGaveANewKeyWithTheSameIndexAndCellsIsTheSameRow() {
        assertEquals(List.of(), lines(people(row("1", 0, "Ada Lovelace", "ada@example.com"),
                row("2", 1, "Alan Turing", null)),
                people(row("51", 0, "Ada Lovelace", "ada@example.com"), row("52", 1, "Alan Turing", "Edit"))));
    }
}
