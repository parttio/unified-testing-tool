package com.vaadin.testing.unified.internal.steps;

import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.testing.unified.internal.FindableView.ViewComponent;
import com.vaadin.testing.unified.internal.FindableView.ViewGrid;
import com.vaadin.testing.unified.internal.steps.ViewDiff.Change;
import com.vaadin.testing.unified.internal.steps.ViewDiff.StateChange;
import com.vaadin.testing.unified.internal.steps.ViewDiff.ViewChange;
import com.vaadin.testing.unified.spi.GridRows.Row;
import com.vaadin.testing.unified.spi.GridRows.Sort;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * A grid's loaded rows compared one by one, by Flow's data key (ADR 0027, #828), for its View Diff:
 *
 * <ul>
 * <li>A row line for each row that appeared, vanished or changed: its cells, by column header, and its details
 * opening or closing. A row is named the way User Steps name it, {@code row where Name is “Alan Turing”}, by the
 * first column with a header whose text tells the row apart from the other loaded rows, else
 * {@code row at index 2}. Moving, as a sort moves rows, is not a change of the row.</li>
 * <li>At most {@value #CAP} row lines per grid; beyond them one line counts them:
 * {@code ~ grid (test id “users”): 120 → 11 rows (+10, -49, ~0)}.</li>
 * <li>One grid line each for its columns, its sort and its selection.</li>
 * <li>Only loaded rows are compared, and a cell the Testing Tool can't read is skipped. A row that only left the
 * loaded range, or came into it, while the row count stayed the same, is no change. A row that vanished and a row
 * that appeared at the same index with equal cells are the same row, which Flow gave a new key: it does when the
 * Testing Tool scrolls a lazy grid to read a column.</li>
 * </ul>
 */
final class GridRowsDiff {

    /** At most this many row lines per grid. */
    static final int CAP = 5;

    /** At most this many selected rows are named on the selection line. */
    private static final int SELECTED_NAMES = 3;

    /**
     * What the rows add to the grid's View Diff.
     *
     * @param count the row count's change the row lines don't tell, for the grid's own line; null when none
     * @param lines the grid lines and row lines, in order: columns, sort, selection, rows
     */
    record Result(StateChange count, List<ViewChange> lines) {
    }

    private GridRowsDiff() {
    }

    /** The changes of the rows of a grid both views read the rows of. */
    static Result between(ViewComponent was, ViewComponent is) {
        ViewGrid a = was.grid();
        ViewGrid b = is.grid();
        String grid = ViewDiff.words(was);
        List<ViewChange> lines = new ArrayList<>();

        if (!a.headers().equals(b.headers())) {
            String from = headers(a.headers());
            String to = headers(b.headers());
            lines.add(gridLine(was, List.of(new StateChange("columns", from, to)),
                    grid + ": columns " + from + " → " + to));
        }
        String sortedBefore = sort(a);
        String sortedAfter = sort(b);
        if (!sortedBefore.equals(sortedAfter)) {
            String text = sortedBefore.isEmpty() ? "not sorted → sorted by " + sortedAfter
                    : "sorted by " + sortedBefore + " → " + (sortedAfter.isEmpty() ? "not sorted" : sortedAfter);
            lines.add(gridLine(was, List.of(new StateChange("sort", orNone(sortedBefore), orNone(sortedAfter))),
                    grid + ": " + text));
        }

        // pair the rows: by key, then a re-keyed row by its index and cells
        Map<String, Row> beforeByKey = byKey(a);
        Map<String, Row> afterByKey = byKey(b);
        boolean sameCount = a.total() == b.total();
        Map<Row, Row> pairs = new IdentityHashMap<>();
        List<Row> appeared = new ArrayList<>();
        for (Row r : b.rows().rows()) {
            Row old = beforeByKey.get(r.key());
            if (old != null) {
                pairs.put(r, old);
            } else if (!(sameCount && outside(r.index(), a))) {
                appeared.add(r);
            }
        }
        List<Row> vanished = new ArrayList<>();
        for (Row r : a.rows().rows()) {
            if (!afterByKey.containsKey(r.key()) && !(sameCount && outside(r.index(), b))) {
                vanished.add(r);
            }
        }
        for (var it = appeared.iterator(); it.hasNext();) {
            Row r = it.next();
            Row same = vanished.stream().filter(o -> o.index() == r.index() && sameReadable(o.cells(), r.cells()))
                    .findFirst().orElse(null);
            if (same != null) {
                pairs.put(r, same);
                vanished.remove(same);
                it.remove();
            }
        }

        List<Row> selectedBefore = selected(a, vanished, pairs.values());
        List<Row> selectedAfter = selected(b, appeared, pairs.keySet());
        Function<Row, String> before = r -> pairs.containsKey(r) ? pairs.get(r).key() : "new " + r.key();
        if (!new HashSet<>(selectedBefore.stream().map(Row::key).toList())
                .equals(new HashSet<>(selectedAfter.stream().map(before).toList()))) {
            String from = names(a, selectedBefore);
            String to = names(b, selectedAfter);
            lines.add(gridLine(was, List.of(new StateChange("selection", from, to)),
                    grid + ": selected " + from + " → " + to));
        }

        List<ViewChange> rowLines = new ArrayList<>();
        int changed = 0;
        for (Row r : b.rows().rows()) {
            Row old = pairs.get(r);
            if (old != null) {
                ViewChange line = changed(grid, was, a, old, b, r);
                if (line != null) {
                    rowLines.add(line);
                    changed++;
                }
            } else if (appeared.contains(r)) {
                Label label = label(b, r);
                rowLines.add(new ViewChange(Change.APPEARED, was.key(), "row", label.words(), List.of(), 0,
                        "+ row " + label.words() + " in " + grid));
            }
        }
        for (Row r : vanished) {
            Label label = label(a, r);
            rowLines.add(new ViewChange(Change.VANISHED, was.key(), "row", label.words(), List.of(), 0,
                    "- row " + label.words() + " in " + grid));
        }

        StateChange count = null;
        if (rowLines.size() > CAP) {
            lines.add(gridLine(was, List.of(new StateChange("rows", rows(a.total()), rows(b.total()))),
                    grid + ": " + a.total() + " → " + rows(b.total()) + " (+" + appeared.size() + ", -"
                            + vanished.size() + ", ~" + changed + ")"));
        } else {
            lines.addAll(rowLines);
            if (b.total() - a.total() != appeared.size() - vanished.size()) {
                count = new StateChange("rows", rows(a.total()), rows(b.total()));
            }
        }
        return new Result(count, lines);
    }

    // ---------------------------------------------------------------- rows

    /** The line of a row both views have, or null when nothing a user sees of it changed. */
    private static ViewChange changed(String grid, ViewComponent was, ViewGrid a, Row old, ViewGrid b, Row r) {
        List<StateChange> states = new ArrayList<>();
        List<String> parts = new ArrayList<>();
        for (int c = 0; c < b.headers().size() && c < r.cells().size(); c++) {
            int oc = column(a.headers(), b.headers(), c);
            if (oc < 0 || oc >= old.cells().size()) {
                continue; // a new column: the columns line tells it
            }
            String from = old.cells().get(oc);
            String to = r.cells().get(c);
            if (from == null || to == null || from.equals(to)) {
                continue; // a cell that can't be read is skipped
            }
            String column = header(b.headers(), c);
            states.add(new StateChange(column, ViewDiff.quote(from), ViewDiff.quote(to)));
            parts.add(column + " " + ViewDiff.quote(from) + " → " + ViewDiff.quote(to));
        }
        if (old.detailsOpen() != r.detailsOpen()) {
            states.add(new StateChange("details", openOrClosed(old.detailsOpen()), openOrClosed(r.detailsOpen())));
            parts.add("details " + openOrClosed(r.detailsOpen()));
        }
        if (states.isEmpty()) {
            return null;
        }
        Label label = label(a, old);
        return new ViewChange(Change.CHANGED, was.key(), "row", label.words(), states, 0,
                "~ row " + label.words() + " in " + grid + ": " + String.join("; ", parts));
    }

    /** The column of {@code before} that is column {@code c} of {@code after}: the same header, else -1. */
    private static int column(List<String> before, List<String> after, int c) {
        String header = after.get(c);
        if (header != null && !header.isBlank()) {
            return before.indexOf(header);
        }
        return c < before.size() && (before.get(c) == null || before.get(c).isBlank()) ? c : -1;
    }

    /**
     * How a row is named, as User Steps name it: {@code where Name is “Alan Turing”} and the cell's text, or
     * {@code at index 2} and {@code row at index 2}.
     */
    private record Label(String words, String name) {
    }

    /**
     * The row's lookup on its grid, by what names it as {@link #label} does: {@code .row().withCellText("Name",
     * "Alan Turing")}, or {@code .row(2)}, for a suggested assertion (#831); null when the text that names it holds
     * a Secret Value ({@code mask} changes it, or it is masked).
     */
    static String rowLookup(ViewGrid grid, Row row, java.util.function.UnaryOperator<String> mask) {
        Label label = label(grid, row);
        if (label.words().startsWith("at index ")) {
            return ".row(" + row.index() + ")";
        }
        for (int c = 0; c < grid.headers().size() && c < row.cells().size(); c++) {
            String header = grid.headers().get(c);
            String text = row.cells().get(c);
            if (header != null && label.words().equals("where " + header + " is " + ViewDiff.quote(text))) {
                return secret(header, mask) || secret(text, mask) ? null
                        : ".row().withCellText(" + javaString(header) + ", " + javaString(text) + ")";
            }
        }
        return null;
    }

    /** The loaded row a View Change names, {@code where Name is “Alan Turing”}, in this grid; null when none. */
    static Row named(ViewGrid grid, String words) {
        return grid.rows().rows().stream().filter(r -> label(grid, r).words().equals(words)).findFirst()
                .orElse(null);
    }

    private static boolean secret(String text, java.util.function.UnaryOperator<String> mask) {
        return text.contains(Phrase.MASK) || !text.equals(mask.apply(text));
    }

    static String javaString(String value) {
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    /** The row's name: by the first column with a header whose text no other loaded row has, else its index. */
    private static Label label(ViewGrid grid, Row row) {
        for (int c = 0; c < grid.headers().size() && c < row.cells().size(); c++) {
            String header = grid.headers().get(c);
            String text = row.cells().get(c);
            if (header == null || header.isBlank() || text == null || text.isBlank()) {
                continue;
            }
            int column = c;
            long alike = grid.rows().rows().stream()
                    .filter(o -> column < o.cells().size() && text.equals(o.cells().get(column))).count();
            if (alike == 1) {
                return new Label("where " + header + " is " + ViewDiff.quote(text), ViewDiff.quote(text));
            }
        }
        return new Label("at index " + row.index(), "row at index " + row.index());
    }

    /** Equal in every cell both could read: a component column is read only while a browser renders the row. */
    private static boolean sameReadable(List<String> a, List<String> b) {
        if (a.size() != b.size()) {
            return false;
        }
        for (int i = 0; i < a.size(); i++) {
            if (a.get(i) != null && b.get(i) != null && !a.get(i).equals(b.get(i))) {
                return false;
            }
        }
        return true;
    }

    /** Whether a row at {@code index} is outside the rows {@code grid} loaded. */
    private static boolean outside(int index, ViewGrid grid) {
        int first = Integer.MAX_VALUE;
        int last = -1;
        for (Row r : grid.rows().rows()) {
            first = Math.min(first, r.index());
            last = Math.max(last, r.index());
        }
        return last < 0 || index < first || index > last;
    }

    private static Map<String, Row> byKey(ViewGrid grid) {
        Map<String, Row> rows = new HashMap<>();
        grid.rows().rows().forEach(r -> rows.putIfAbsent(r.key(), r));
        return rows;
    }

    // ---------------------------------------------------------------- selection

    /**
     * The selected rows of those compared: those both views have, and those that appeared or vanished, not those
     * that only came into the loaded range or left it.
     */
    private static List<Row> selected(ViewGrid grid, List<Row> own, Collection<Row> paired) {
        Set<Row> compared = Collections.newSetFromMap(new IdentityHashMap<>());
        compared.addAll(own);
        compared.addAll(paired);
        return grid.rows().rows().stream().filter(r -> r.selected() && compared.contains(r)).toList();
    }

    /** {@code “Admin”, “Editor”, …}, or {@code none}: rows by their names. */
    private static String names(ViewGrid grid, List<Row> rows) {
        List<String> names = rows.stream().map(r -> label(grid, r).name()).toList();
        if (names.isEmpty()) {
            return "none";
        }
        return names.size() <= SELECTED_NAMES ? String.join(", ", names)
                : String.join(", ", names.subList(0, SELECTED_NAMES)) + ", …";
    }

    // ---------------------------------------------------------------- columns and sort

    /** {@code Name, Email}, the headers with text, or {@code none}. */
    private static String headers(List<String> headers) {
        List<String> named = headers.stream().filter(h -> h != null && !h.isBlank()).toList();
        return named.isEmpty() ? "none" : String.join(", ", named);
    }

    /** {@code Role descending, Name ascending}, or empty when the grid isn't sorted. */
    private static String sort(ViewGrid grid) {
        List<String> sorted = new ArrayList<>();
        for (Sort s : grid.rows().sortOrder()) {
            if (s.direction() != null && s.column() >= 0 && s.column() < grid.headers().size()) {
                sorted.add(header(grid.headers(), s.column()) + " "
                        + (s.direction() == SortDirection.ASCENDING ? "ascending" : "descending"));
            }
        }
        return String.join(", ", sorted);
    }

    // ---------------------------------------------------------------- words

    private static ViewChange gridLine(ViewComponent grid, List<StateChange> states, String text) {
        return new ViewChange(Change.CHANGED, grid.key(), grid.kind(), grid.name(), states, 0, "~ " + text);
    }

    /** The column's header, or {@code column at index 1} for one without text. */
    private static String header(List<String> headers, int column) {
        String header = headers.get(column);
        return header == null || header.isBlank() ? "column at index " + column : header;
    }

    private static String rows(int count) {
        return count + (count == 1 ? " row" : " rows");
    }

    private static String orNone(String text) {
        return text.isEmpty() ? "none" : text;
    }

    private static String openOrClosed(boolean open) {
        return open ? "open" : "closed";
    }
}
