package com.vaadin.testing.unified.testbench8;

import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.testbench.TestBenchElement;
import com.vaadin.testbench.elements.GridElement;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.spi.GridAccess;
import java.util.ArrayList;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.interactions.Actions;

/**
 * Throwaway (spike #927): a Vaadin 8 Grid through TestBench's {@link GridElement}. Its {@code getCell} scrolls the
 * row into view, which loads lazy rows. A multi-select grid's checkbox column is not one of the test's columns.
 */
final class Vaadin8GridAccess implements GridAccess {

    private final Vaadin8Session session;
    private final GridElement grid;

    Vaadin8GridAccess(Vaadin8Session session, GridElement grid) {
        this.session = session;
        this.grid = grid;
    }

    /** 1 when the first column holds the selection checkboxes. */
    private int offset() {
        Object multi = session.js("const th = arguments[0].querySelector('thead tr th');"
                + " return !!(th && th.querySelector('input[type=checkbox]'));", grid.getWrappedElement());
        return Boolean.TRUE.equals(multi) ? 1 : 0;
    }

    @Override
    public int rowCount() {
        // aria-rowcount counts the header and footer rows too
        Number count = (Number) session.js("const t = arguments[0].querySelector('table');"
                + " return Number(t.getAttribute('aria-rowcount'))"
                + " - t.querySelectorAll('thead tr').length - t.querySelectorAll('tfoot tr').length;",
                grid.getWrappedElement());
        return count.intValue();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<String> columnHeaders() {
        List<String> all = (List<String>) session.js("const r = arguments[0].querySelector('thead tr');"
                + " return r ? [...r.querySelectorAll('th')].map(th => th.querySelector('input[type=checkbox]') ? null"
                + " : th.textContent.replace(/\\s+/g, ' ').trim()) : [];", grid.getWrappedElement());
        List<String> headers = new ArrayList<>();
        for (String h : all) {
            if (h != null) {
                headers.add(h);
            }
        }
        return headers;
    }

    @Override
    public int columnIndexOfId(String id) {
        throw new UnsupportedOperationException("A Vaadin 8 Grid doesn't put its column ids in the page:"
                + " find the column by its header or index (spike #927)");
    }

    @Override
    public String cellText(int row, int column) {
        TestBenchElement cell = grid.getCell(row, column + offset());
        return (String) session.js("return arguments[0].textContent.replace(/\\s+/g, ' ').trim();",
                cell.getWrappedElement());
    }

    @Override
    public List<String> columnTexts(int column) {
        int offset = offset();
        int count = rowCount();
        List<String> texts = new ArrayList<>(count);
        for (int row = 0; row < count; row++) {
            TestBenchElement cell = grid.getCell(row, column + offset);
            texts.add((String) session.js("return arguments[0].textContent.replace(/\\s+/g, ' ').trim();",
                    cell.getWrappedElement()));
        }
        return texts;
    }

    // ---------------------------------------------------------------- acting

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
        if (offset() == 1) {
            grid.getCell(row, 0).findElement(By.cssSelector("input[type=checkbox]")).click();
        } else {
            grid.getCell(row, 0).click();
        }
        session.executor().waitForVaadin();
    }

    @Override
    public boolean isSelected(int row) {
        grid.getCell(row, 0); // scrolls the row into view
        return grid.getRow(row).isSelected();
    }

    @Override
    public void selectAll() {
        grid.getHeaderCell(0, 0).findElement(By.cssSelector("input[type=checkbox]")).click();
        session.executor().waitForVaadin();
    }

    @Override
    public void deselectAll() {
        selectAll();
    }

    @Override
    public void clickRow(int row) {
        grid.getCell(row, offset()).click();
        session.executor().waitForVaadin();
    }

    @Override
    public void doubleClickRow(int row) {
        new Actions(session.driver()).doubleClick(grid.getCell(row, offset())).perform();
        session.executor().waitForVaadin();
    }

    @Override
    public SortDirection sortDirection(int column) {
        throw new UnsupportedOperationException("Sorting is not in the Vaadin 8 spike");
    }

    @Override
    public void sort(int column, SortDirection direction) {
        throw new UnsupportedOperationException("Sorting is not in the Vaadin 8 spike");
    }

    @Override
    public boolean isDetailsOpen(int row) {
        throw new UnsupportedOperationException("Row details are not in the Vaadin 8 spike");
    }

    @Override
    public void toggleDetails(int row) {
        throw new UnsupportedOperationException("Row details are not in the Vaadin 8 spike");
    }

    @Override
    public UnifiedElement cell(int row, int column) {
        return new Vaadin8Element(session, null, "td", grid.getCell(row, column + offset()));
    }

    @Override
    public UnifiedElement header(int column) {
        return new Vaadin8Element(session, null, "th", grid.getHeaderCell(0, column + offset()));
    }

    @Override
    public UnifiedElement details(int row) {
        throw new UnsupportedOperationException("Row details are not in the Vaadin 8 spike");
    }
}
