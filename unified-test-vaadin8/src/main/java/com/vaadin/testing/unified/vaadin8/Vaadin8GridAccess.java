package com.vaadin.testing.unified.vaadin8;

import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.testbench.elements.GridElement;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.spi.GridAccess;
import com.vaadin.testing.unified.spi.StaleElementException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

/**
 * A Vaadin 8 Grid: rows, cells, headers, lazy rows, selection, clicks, sorting and row details (ADR 0031). Rows are read a page at a time,
 * in one script each ({@link Scripts#GRID_PAGE}): reading one cell at a time, as TestBench's {@code GridElement}
 * does, made the spike's grid tests 6 to 10 times slower than on Vaadin 25. The rows read are kept until this access
 * acts on the grid, so a lookup that matches several columns reads them once. Sorting is read from the header cells'
 * classes and done by clicking them; row details are the escalator's spacers below their rows. Column ids are not
 * in the page.
 */
final class Vaadin8GridAccess implements GridAccess {

    /** One row as read: its cells' texts, without a multi-select grid's checkbox column, and whether it is selected. */
    record Row(List<String> cells, boolean selected) {}

    /** The rows one script found drawn with their data, by index, and how many rows the grid has. */
    private record Page(int total, Map<Integer, Row> rows, boolean scrolled) {}

    private final Vaadin8Session session;
    private final GridElement grid;
    /** Every row, read at the first call that needs them all; null until then, and after an action. */
    private List<Row> rows;

    Vaadin8GridAccess(Vaadin8Session session, GridElement grid) {
        this.session = session;
        this.grid = grid;
    }

    private WebElement raw() {
        return grid.getWrappedElement();
    }

    private Object js(String script, Object... args) {
        try {
            return session.js(script, args);
        } catch (StaleElementReferenceException e) {
            throw new StaleElementException("The Vaadin 8 grid went away", e);
        }
    }

    // ---------------------------------------------------------------- reading

    @Override
    public int rowCount() {
        return page(-1, false).total();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<String> columnHeaders() {
        Map<?, ?> headers = (Map<?, ?>) js(Scripts.GRID_HEADERS, raw());
        return new ArrayList<>((List<String>) headers.get("texts"));
    }

    @Override
    public int columnIndexOfId(String id) {
        throw new NotSupportedOnVaadin8("A column found by its id (columnWithId(\"" + id + "\"))",
                "a Vaadin 8 Grid doesn't put its columns' ids in the page; find the column by its header or its index");
    }

    @Override
    public String cellText(int row, int column) {
        List<String> cells = row(row).cells();
        if (column < 0 || column >= cells.size()) {
            throw new IllegalArgumentException("No visible column at index " + column + " (" + cells.size()
                    + " columns)");
        }
        return cells.get(column);
    }

    @Override
    public List<String> columnTexts(int column) {
        List<String> texts = new ArrayList<>();
        for (Row row : rows()) {
            texts.add(column < row.cells().size() ? row.cells().get(column) : "");
        }
        return texts;
    }

    @Override
    public List<Integer> selectedRows() {
        List<Integer> selected = new ArrayList<>();
        List<Row> all = rows();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).selected()) {
                selected.add(i);
            }
        }
        return selected;
    }

    @Override
    public boolean isSelected(int row) {
        return row(row).selected();
    }

    /** One script's page: {@code total}, the rows drawn with their data, and whether it scrolled. */
    private Page page(int start, boolean ahead) {
        Map<?, ?> page = (Map<?, ?>) js(Scripts.GRID_PAGE, raw(), start, ahead);
        Map<Integer, Row> found = new java.util.TreeMap<>();
        for (Object o : (List<?>) page.get("rows")) {
            List<?> r = (List<?>) o;
            @SuppressWarnings("unchecked")
            List<String> cells = (List<String>) r.get(1);
            found.put(((Number) r.get(0)).intValue(), new Row(List.copyOf(cells), Boolean.TRUE.equals(r.get(2))));
        }
        return new Page(((Number) page.get("total")).intValue(), found, Boolean.TRUE.equals(page.get("scrolled")));
    }

    /**
     * The rows the grid draws with {@code start} among them: when it doesn't draw that row yet, the script scrolls
     * to it, and the next one, after TestBench has waited for Vaadin, reads it. Reading {@code ahead}, each script
     * also scrolls to the first row after {@code start} not drawn yet, so the next page loads while this one is read.
     */
    private Page pageFrom(int start, boolean ahead) {
        long deadline = System.nanoTime() + session.timeout().toNanos();
        while (true) {
            Page page = page(start, ahead);
            if (start >= page.total()) {
                throw new IndexOutOfBoundsException("No row " + start + ": the grid has " + page.total() + " rows");
            }
            if (page.rows().containsKey(start)) {
                return page;
            }
            // scrolled: the grid asks the server for the rows, which waiting for Vaadin waits for
            session.waitForVaadin();
            if (System.nanoTime() > deadline) {
                throw new IllegalStateException("The Vaadin 8 grid didn't draw row " + start + " within "
                        + session.timeout());
            }
        }
    }

    private Row row(int index) {
        if (rows != null && index >= 0 && index < rows.size()) {
            return rows.get(index);
        }
        return pageFrom(index, false).rows().get(index);
    }

    /**
     * Every row: in one asynchronous script ({@link Scripts#GRID_ALL}) when it reads them all in time, else one
     * script per page of them.
     */
    private List<Row> rows() {
        if (rows != null) {
            return rows;
        }
        List<Row> read = rowsInOneScript();
        rows = read != null ? read : rowsPageByPage();
        return rows;
    }

    private List<Row> rowsInOneScript() {
        Object result;
        try {
            long budget = Math.max(1000, session.timeout().toMillis() / 2);
            session.waitForVaadin();
            result = session.jsAsync(Scripts.GRID_ALL, raw(), budget);
        } catch (StaleElementReferenceException e) {
            throw new StaleElementException("The Vaadin 8 grid went away", e);
        } catch (org.openqa.selenium.ScriptTimeoutException e) {
            return null;
        }
        if (!(result instanceof Map<?, ?> all) || !Boolean.TRUE.equals(all.get("complete"))) {
            return null;
        }
        List<Row> read = new ArrayList<>();
        for (Object o : (List<?>) all.get("rows")) {
            List<?> r = (List<?>) o;
            @SuppressWarnings("unchecked")
            List<String> cells = (List<String>) r.get(0);
            read.add(new Row(List.copyOf(cells), Boolean.TRUE.equals(r.get(1))));
        }
        return List.copyOf(read);
    }

    /** Every row, one script per page of them. */
    private List<Row> rowsPageByPage() {
        List<Row> all = new ArrayList<>();
        int total = Integer.MAX_VALUE;
        while (all.size() < total) {
            Page page;
            try {
                page = pageFrom(all.size(), true);
            } catch (IndexOutOfBoundsException e) {
                break; // the grid shrank while it was read
            }
            total = page.total();
            for (int i = all.size(); page.rows().containsKey(i); i++) {
                all.add(page.rows().get(i));
            }
        }
        return List.copyOf(all);
    }

    // ---------------------------------------------------------------- acting, each waiting for Vaadin

    /**
     * The row's drawn element and cells, scrolling it into the grid's visible body first: drawn is not shown (#968).
     * After a lookup read the grid to its end, the escalator still draws rows above the body, clipped, and a click on
     * one of their cells lands on whatever is above the grid.
     */
    private Map<?, ?> drawn(int row) {
        rows = null;
        long deadline = System.nanoTime() + session.timeout().toNanos();
        while (true) {
            pageFrom(row, false); // scrolls to it and waits for its data
            Object found = js(Scripts.GRID_ROW, raw(), row);
            if (!(found instanceof Map<?, ?> map)) {
                throw new IllegalStateException("The Vaadin 8 grid didn't draw row " + row);
            }
            if (!Boolean.FALSE.equals(map.get("shown"))) {
                return map;
            }
            // scrolled: the escalator moves its rows on the next frame, and may ask the server for theirs
            session.waitForVaadin();
            if (System.nanoTime() > deadline) {
                throw new IllegalStateException("The Vaadin 8 grid didn't scroll row " + row + " into view within "
                        + session.timeout());
            }
        }
    }

    private void done() {
        rows = null;
        session.waitForVaadin();
    }

    @Override
    public void select(int row) {
        if (!isSelected(row)) {
            toggle(row);
        }
    }

    @Override
    public void deselect(int row) {
        if (isSelected(row)) {
            toggle(row);
        }
    }

    private void toggle(int row) {
        Map<?, ?> drawn = drawn(row);
        if (drawn.get("checkbox") instanceof WebElement checkbox) {
            checkbox.click();
        } else {
            firstFreeCell(drawn, row, "select").click();
        }
        done();
    }

    @Override
    public void selectAll() {
        WebElement selectAll = selectAllCheckbox();
        if (!selectAll.isSelected()) {
            selectAll.click();
        }
        done();
    }

    @Override
    public void deselectAll() {
        WebElement selectAll = selectAllCheckbox();
        if (!selectAll.isSelected()) {
            // some or none selected: select all first, which the next click undoes
            selectAll.click();
            session.waitForVaadin();
            selectAll = selectAllCheckbox();
        }
        selectAll.click();
        done();
    }

    private WebElement selectAllCheckbox() {
        Map<?, ?> headers = (Map<?, ?>) js(Scripts.GRID_HEADERS, raw());
        if (!(headers.get("selectAll") instanceof WebElement checkbox)) {
            throw new NotSupportedOnVaadin8("Selecting all rows of a grid without a select-all checkbox",
                    "only a multi-select Vaadin 8 Grid has one");
        }
        return checkbox;
    }

    @Override
    public void clickRow(int row) {
        firstFreeCell(drawn(row), row, "click").click();
        done();
    }

    @Override
    public void doubleClickRow(int row) {
        new Actions(session.driver()).doubleClick(firstFreeCell(drawn(row), row, "double-click")).perform();
        done();
    }

    private WebElement firstFreeCell(Map<?, ?> drawn, int row, String action) {
        Object free = js(Scripts.FREE_CELL, drawn.get("cells"));
        if (!(free instanceof WebElement cell)) {
            throw GridAccess.noFreeSpot(action, row);
        }
        return cell;
    }

    /** The first header row's cells, their sort and whether they sort. */
    private Map<?, ?> headers() {
        return (Map<?, ?>) js(Scripts.GRID_HEADERS, raw());
    }

    private static Object at(Map<?, ?> headers, String part, int column) {
        List<?> all = (List<?>) headers.get(part);
        if (column < 0 || column >= all.size()) {
            throw new IllegalArgumentException("No visible column at index " + column + " (" + all.size()
                    + " columns)");
        }
        return all.get(column);
    }

    /** The column's sort, from its header cell's {@code sort-asc} or {@code sort-desc} class; null when unsorted. */
    @Override
    public SortDirection sortDirection(int column) {
        return switch (String.valueOf(at(headers(), "sorted", column))) {
            case "asc" -> SortDirection.ASCENDING;
            case "desc" -> SortDirection.DESCENDING;
            default -> null;
        };
    }

    /**
     * Clicks the column's header cell, as a user does, until it sorts that way: a Vaadin 8 Grid sorts a column
     * ascending on the first click, and turns its order on each next one.
     */
    @Override
    public void sort(int column, SortDirection direction) {
        if (direction == null) {
            throw new NotSupportedOnVaadin8("Removing a Vaadin 8 grid's sort", "a click on a sorted column's header"
                    + " turns its order, and never leaves it unsorted");
        }
        if (!Boolean.TRUE.equals(at(headers(), "sortable", column))) {
            throw new IllegalStateException("Column " + column + " is not sortable");
        }
        for (int clicks = 0; clicks < 3 && sortDirection(column) != direction; clicks++) {
            ((WebElement) at(headers(), "cells", column)).click();
            done();
        }
        if (sortDirection(column) != direction) {
            throw new IllegalStateException("Column " + column + " could not be sorted " + direction);
        }
    }

    /** Whether the row's details are open: Vaadin 8 draws them right below the row. */
    @Override
    public boolean isDetailsOpen(int row) {
        return drawn(row).get("details") != null;
    }

    /**
     * What a user does: a click on the row. A Vaadin 8 Grid has no details toggle of its own; the application
     * opens them from its item click listener, as a Flow Grid does by default.
     */
    @Override
    public void toggleDetails(int row) {
        clickRow(row);
    }

    @Override
    public UnifiedElement details(int row) {
        Object details = drawn(row).get("details");
        if (!(details instanceof WebElement cell)) {
            throw new IllegalStateException("Row " + row + " has no details open");
        }
        return new Vaadin8Element(session, null, "td", session.wrap(cell));
    }

    // ---------------------------------------------------------------- parts, used as Scopes

    @Override
    public UnifiedElement cell(int row, int column) {
        List<?> cells = (List<?>) drawn(row).get("cells");
        if (column < 0 || column >= cells.size()) {
            throw new IllegalArgumentException("No visible column at index " + column + " (" + cells.size()
                    + " columns)");
        }
        return new Vaadin8Element(session, null, "td", session.wrap((WebElement) cells.get(column)));
    }

    @Override
    public UnifiedElement header(int column) {
        List<?> cells = (List<?>) ((Map<?, ?>) js(Scripts.GRID_HEADERS, raw())).get("cells");
        if (column < 0 || column >= cells.size()) {
            throw new IllegalArgumentException("No visible column at index " + column + " (" + cells.size()
                    + " columns)");
        }
        return new Vaadin8Element(session, null, "th", session.wrap((WebElement) cells.get(column)));
    }
}
