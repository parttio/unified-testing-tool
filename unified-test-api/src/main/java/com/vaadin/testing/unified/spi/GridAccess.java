package com.vaadin.testing.unified.spi;

import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.testing.unified.UnifiedElement;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Adapter access to one Grid, reached by the core with {@code element.unwrap(GridAccess.class)}. Columns are
 * the visible ones, in order. Reading a row scrolls it into view and waits for its data where the Testing
 * Tool loads lazily.
 * <p>
 * Header and cell texts are returned as the Testing Tool reads them, lines and blocks apart by any whitespace: the core
 * normalizes them, by one rule for every Testing Tool.
 */
public interface GridAccess {

    /** All rows, not only the rendered ones. */
    int rowCount();

    List<String> columnHeaders();

    /** Index of the visible column with this id ({@code Column.setId}), or -1. */
    int columnIndexOfId(String id);

    String cellText(int row, int column);

    /** The texts of all rows in {@code column}. Adapters may do this faster than reading every cell. */
    default List<String> columnTexts(int column) {
        List<String> texts = new ArrayList<>();
        int count = rowCount();
        for (int row = 0; row < count; row++) {
            texts.add(cellText(row, column));
        }
        return texts;
    }

    // ---------------------------------------------------------------- acting (each waits for the round-trip)

    void select(int row);
    void deselect(int row);
    boolean isSelected(int row);
    void selectAll();
    void deselectAll();

    /**
     * Clicks a spot of the row free of interactive content (a link, a button, anything focusable, a web component,
     * markup a renderer draws), so the click reaches the row rather than that content. Fails with
     * {@link #noFreeSpot(String, int)} when the row has none (ADR 0015).
     */
    void clickRow(int row);
    /** As {@link #clickRow(int)}, a double click. */
    void doubleClickRow(int row);

    /**
     * The failure of a row click on a row that interactive content covers, the same on every browser Testing Tool.
     *
     * @param action what the click is for: {@code "click"}, {@code "double-click"}
     */
    static IllegalStateException noFreeSpot(String action, int row) {
        return new IllegalStateException("Cannot " + action + " row " + row + ": interactive content covers every"
                + " data cell of the row, padding included, so a click would land on it rather than on the row."
                + " To click that content, find it in its cell: row.cell(..).find(..).click()");
    }

    /** Null when the column is not sorted. */
    SortDirection sortDirection(int column);
    void sort(int column, SortDirection direction);

    boolean isDetailsOpen(int row);
    void toggleDetails(int row);

    // ---------------------------------------------------------------- parts, used as Scopes

    /** The cell's content (components inside it). */
    UnifiedElement cell(int row, int column);

    /** The column's header content, in every header row (e.g. a filter field). */
    UnifiedElement header(int column);

    /** The row's details content. */
    UnifiedElement details(int row);

    /** Selected rows. Adapters may do this faster than asking every row. */
    default List<Integer> selectedRows() {
        List<Integer> rows = new ArrayList<>();
        int count = rowCount();
        for (int row = 0; row < count; row++) {
            if (isSelected(row)) {
                rows.add(row);
            }
        }
        return rows;
    }

    /**
     * The rows the Testing Tool has loaded, keyed by Flow's data key, and the sort order, for a View Diff (ADR 0027,
     * #828): read without scrolling, loading or waiting, the cells in the order of {@link #columnHeaders()}. Null
     * where the adapter doesn't read them this way; a browser adapter reads them in its facts script instead
     * ({@link ElementFacts.State#rows()}), so the view costs no round trip more.
     */
    default GridRows loadedRows() {
        return null;
    }

    /** Rows whose cell in {@code column} matches. */
    default List<Integer> rowsWhere(int column, Predicate<String> matches) {
        List<String> texts = columnTexts(column);
        List<Integer> rows = new ArrayList<>();
        for (int row = 0; row < texts.size(); row++) {
            if (matches.test(texts.get(row))) {
                rows.add(row);
            }
        }
        return rows;
    }
}
