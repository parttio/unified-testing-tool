package com.vaadin.testing.unified.internal;

import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedMessageList;
import com.vaadin.testing.unified.component.UnifiedMessageList.Message;
import com.vaadin.testing.unified.internal.FindableView.Line;
import com.vaadin.testing.unified.internal.grid.GridSupport;
import com.vaadin.testing.unified.internal.steps.StepRecorder;
import com.vaadin.testing.unified.internal.steps.StepTarget;
import com.vaadin.testing.unified.spi.GridAccess;
import com.vaadin.testing.unified.spi.MessageListAccess;
import java.util.ArrayList;
import java.util.List;

/**
 * The Findable View of a Wrapper's items (#534): {@code grid.describe()} lists the grid's columns and rows, and
 * {@code messageList.describe()} its messages, each with the lookup on the Wrapper that finds it, so that a person or an agent can write the next row lookup. Like the
 * page's view, it is a read, not a User Step, and its format may change.
 */
public final class ItemsView {
    private ItemsView() {}

    /** At most this many rows are listed; the rest are counted. */
    static final int MAX_ITEMS = 20;
    /** A row's lookup is checked unique only up to this many rows: above, reading every column costs too much. */
    static final int MAX_ROWS_COMPARED = 200;
    /** A cell is cut to this many characters on its row's line. */
    static final int MAX_CELL = 20;
    /** A message's text is cut to this many characters on its line. */
    static final int MAX_TEXT = 40;

    public static String ofGrid(UnifiedGrid grid) {
        LazyElement element = Wrappers.lazyElementOf(grid);
        return grid(element.run(), grid.element(), StepTarget.scopeOf(element), "");
    }

    /**
     * The grid's section of a Replay's {@code describe} (#808): its columns and rows, each lookup after
     * {@code gridLookup}, the page's lookup of the grid, so that {@code find} takes it as it is.
     */
    public static String ofGridOnPage(TestRun run, UnifiedElement grid, String scope, String gridLookup) {
        return grid(run, grid, scope, gridLookup + ".");
    }

    /**
     * The items of the grid or message list a failed User Step was about (#590): its target was a row or a message,
     * and the element it singled out is that grid or list. Null for any other failure.
     */
    public static String ofFailedStep(TestRun run, StepRecorder steps, Throwable failure) {
        StepRecorder.Step step = steps.stepThatThrew(failure);
        UnifiedElement element = steps.targetOf(failure);
        if (step == null || element == null || step.phrase().target() == null) {
            return null;
        }
        StepTarget target = step.phrase().target();
        String kind = target.kind();
        String scope = target.scope() == null ? kind : target.scope();
        try {
            if ((kind.equals("row") || kind.equals("selected row"))
                    && element.tryUnwrap(GridAccess.class).isPresent()) {
                return grid(run, element, scope, "");
            }
            if ((kind.equals("message") || kind.equals("last message"))
                    && element.tryUnwrap(MessageListAccess.class).isPresent()) {
                return messageList(run, element, scope);
            }
        } catch (RuntimeException | AssertionError e) {
            // the evidence is written without the items
        }
        return null;
    }

    /** The grid's view; {@code prefix} before each lookup, empty for lookups on the grid. */
    private static String grid(TestRun run, UnifiedElement element, String scope, String prefix) {
        return run.steps().mask(run.steps().unrecorded(() -> {
            GridAccess access = element.unwrap(GridAccess.class);

            int count = access.rowCount();
            List<String> headers = GridSupport.columnHeaders(access);
            List<Line> lines = new ArrayList<>();
            for (int c = 0; c < headers.size(); c++) {
                String header = headers.get(c);
                lines.add(header.isEmpty() ? new Line("column at index " + c, prefix + "column(" + c + ")")
                        : new Line("column “" + header + "”", prefix + "column(\"" + header + "\")"));
            }
            // a column the Testing Tool can't read (a renderer Browserless can't, #692) shows a placeholder and
            // finds no row, so that the rest of the grid is still listed
            String unreadable = "(renderer " + displayName(run.tool()) + " can't read)";
            List<List<String>> columns = new ArrayList<>();
            boolean compared = count <= MAX_ROWS_COMPARED;
            for (int c = 0; c < headers.size() && compared; c++) {
                List<String> texts;
                try {
                    texts = GridSupport.columnTexts(access, c).stream().map(ItemsView::orEmpty).toList();
                } catch (UnsupportedOperationException e) {
                    texts = null;
                }
                columns.add(texts);
            }
            int shown = Math.min(count, MAX_ITEMS);
            for (int r = 0; r < shown; r++) {
                List<String> cells = new ArrayList<>();
                for (int c = 0; c < headers.size(); c++) {
                    String text = compared ? columns.get(c) == null ? null : columns.get(c).get(r)
                            : cellText(access, r, c);
                    cells.add(text == null ? unreadable : cut(text));
                }
                lines.add(new Line("row " + r + ": " + String.join(" | ", cells),
                        prefix + rowLookup(headers, columns, r)));
            }
            if (count > shown) {
                lines.add(new Line("… " + (count - shown) + " more rows",
                        prefix + "row()  (" + count + " rows in all)"));
            }
            StringBuilder view = new StringBuilder("Findable view of " + scope + " on "
                    + run.toolName() + ", " + count + (count == 1 ? " row" : " rows")
                    + (prefix.isEmpty() ? "; lookups are on it\n" : "\n"));
            FindableView.appendLines(view, lines);
            return view.toString();
        }));
    }

    /**
     * The message list's messages, each with the lookup on the list that finds it: a user name only one message has,
     * the last message of a user name, or its index.
     */
    public static String ofMessageList(UnifiedMessageList list) {
        LazyElement element = Wrappers.lazyElementOf(list);
        return messageList(element.run(), list.element(), StepTarget.scopeOf(element));
    }

    private static String messageList(TestRun run, UnifiedElement element, String scope) {
        return run.steps().mask(run.steps().unrecorded(() -> {
            List<Message> messages = element.unwrap(MessageListAccess.class).messages();

            int count = messages.size();
            int shown = Math.min(count, MAX_ITEMS);
            List<Line> lines = new ArrayList<>();
            for (int i = 0; i < shown; i++) {
                String user = normalize(messages.get(i).userName());
                lines.add(new Line("message " + i + " from “" + user + "”: " + cut(normalize(messages.get(i).text()),
                        MAX_TEXT), messageLookup(messages, i, user)));
            }
            if (count > shown) {
                lines.add(new Line("… " + (count - shown) + " more messages",
                        "message()  (" + count + " messages in all)"));
            }
            StringBuilder view = new StringBuilder("Findable view of " + scope + " on "
                    + run.toolName() + ", " + count + (count == 1 ? " message" : " messages")
                    + "; lookups are on it\n");
            FindableView.appendLines(view, lines);
            return view.toString();
        }));
    }

    private static String messageLookup(List<Message> messages, int index, String user) {
        List<Integer> same = new ArrayList<>();
        for (int i = 0; i < messages.size(); i++) {
            if (normalize(messages.get(i).userName()).equals(user)) {
                same.add(i);
            }
        }
        if (user.isEmpty() || same.isEmpty()) {
            return "message(" + index + ")";
        }
        String byUser = "message().withUserName(\"" + user + "\")";
        return same.size() == 1 ? byUser : same.get(same.size() - 1) == index ? byUser + ".last()"
                : "message(" + index + ")";
    }

    /**
     * {@code row 1: Alan Turing | alan@example.com}, the row as the grid's view lists it, for a Replay's
     * {@code find} (#808); a column the Testing Tool can't read shows a placeholder. Secrets are masked.
     */
    public static String rowWords(TestRun run, GridAccess access, int row) {
        List<String> cells = new ArrayList<>();
        for (int c = 0; c < access.columnHeaders().size(); c++) {
            String text = cellText(access, row, c);
            cells.add(text == null ? "(renderer " + displayName(run.tool()) + " can't read)" : cut(text));
        }
        return run.steps().mask("row " + row + ": " + String.join(" | ", cells));
    }

    /** The cell's normalized text, or null when the Testing Tool can't read its column. */
    private static String cellText(GridAccess access, int row, int column) {
        try {
            return orEmpty(GridSupport.cellText(access, row, column));
        } catch (UnsupportedOperationException e) {
            return null;
        }
    }

    private static String orEmpty(String text) {
        return text == null ? "" : text;
    }

    private static String displayName(TestingTool tool) {
        return tool.displayName();
    }

    /**
     * The first readable column, with a header, whose text in this row no other row has; else the row's index.
     * Columns are compared only when read in full ({@code columns} is empty above {@link #MAX_ROWS_COMPARED}).
     */
    private static String rowLookup(List<String> headers, List<List<String>> columns, int row) {
        for (int c = 0; c < columns.size(); c++) {
            String header = headers.get(c);
            if (columns.get(c) == null) {
                continue;
            }
            String value = columns.get(c).get(row);
            if (!header.isEmpty() && !value.isEmpty()
                    && columns.get(c).stream().filter(value::equals).count() == 1) {
                return "row().withCellText(\"" + header + "\", \"" + value + "\")";
            }
        }
        return "row(" + row + ")";
    }

    private static String cut(String text) {
        return cut(text, MAX_CELL);
    }

    private static String cut(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 1) + "…";
    }

    /** Stripped, each run of whitespace one space, as the exact filters compare. */
    static String normalize(String text) {
        return text == null ? "" : text.strip().replaceAll("\\s+", " ");
    }
}
