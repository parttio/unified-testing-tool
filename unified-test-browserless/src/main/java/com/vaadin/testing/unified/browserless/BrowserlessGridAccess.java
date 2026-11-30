package com.vaadin.testing.unified.browserless;

import com.vaadin.browserless.component.GridKt;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.grid.ColumnPathRenderer;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridTester;
import com.vaadin.flow.component.grid.HeaderRow;
import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.renderer.LitRenderer;
import com.vaadin.flow.function.ValueProvider;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.spi.GridAccess;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Grid access on Browserless: in memory, through GridTester; columns are the visible ones. */
final class BrowserlessGridAccess implements GridAccess {

    private final BrowserlessSession session;
    private final Grid<?> grid;
    private final GridTester<?, ?> tester;

    BrowserlessGridAccess(BrowserlessSession session, Grid<?> grid) {
        this.session = session;
        this.grid = grid;
        this.tester = (GridTester<?, ?>) (Object) session.window().test(grid);
    }

    private void roundTrip() {
        session.window().roundTrip();
    }

    private List<? extends Grid.Column<?>> columns() {
        return grid.getColumns().stream().filter(Grid.Column::isVisible).toList();
    }

    @Override
    public int rowCount() {
        return tester.size();
    }

    @Override
    public List<String> columnHeaders() {
        return columns().stream().map(this::headerText).toList();
    }

    /**
     * The column's header text: the first header row with text for it, bottom to top, so its own caption wins
     * over a group's joined cell above it (#338). Column.getHeaderText() reads only one row, which is empty once
     * a second header row (e.g. with filters) is added.
     */
    private String headerText(Grid.Column<?> column) {
        List<HeaderRow> rows = grid.getHeaderRows();
        for (int i = rows.size() - 1; i >= 0; i--) {
            String text = rows.get(i).getCell(column).getText();
            if (text != null && !text.isBlank()) {
                return text;
            }
        }
        return column.getHeaderText() == null ? "" : column.getHeaderText();
    }

    @Override
    public int columnIndexOfId(String id) {
        List<? extends Grid.Column<?>> columns = columns();
        for (int i = 0; i < columns.size(); i++) {
            if (columns.get(i).getId().filter(id::equals).isPresent()) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public String cellText(int row, int column) {
        checkTextReadable(column);
        return tester.getCellText(row, column);
    }

    /**
     * GridTester reads only a component renderer's and a value column's text, and null for any other renderer: a
     * LitRenderer, an application's own. Fails instead, so a check never compares null (#692).
     */
    private void checkTextReadable(int column) {
        List<? extends Grid.Column<?>> columns = columns();
        if (column >= 0 && column < columns.size()) {
            String header = headerText(columns.get(column));
            checkTextReadable(columns.get(column), header.isBlank() ? "column at index " + column
                    : "column “" + header + "”");
        }
    }

    /** Throws when Browserless can't read the text of this column's cells; {@code name} as the reports name it. */
    static void checkTextReadable(Grid.Column<?> column, String name) {
        Object renderer = column.getRenderer();
        if (renderer instanceof ComponentRenderer<?, ?> || renderer instanceof ColumnPathRenderer<?>) {
            return;
        }
        throw new UnsupportedOperationException("Browserless can't read the text of " + name + ": its renderer, "
                + namedClass(renderer.getClass()).getSimpleName() + ", draws the cells in the browser. Annotate the"
                + " test with @RequiresBrowser to skip it here; on Browserless, check the row's item through the"
                + " Escape Hatch: Grid.getGenericDataView().");
    }

    /** The class itself, or for an anonymous one ({@code new LitRenderer<>(..) {}}), its named superclass. */
    private static Class<?> namedClass(Class<?> type) {
        Class<?> named = type;
        while (named.isAnonymousClass()) {
            named = named.getSuperclass();
        }
        return named;
    }

    /**
     * The column's texts as {@link GridTester#getCellText} reads them, with one fetch for all rows. GridTester
     * fetches each cell's row on its own, and checks the size twice: in a 500-row grid, half the time of a test that
     * finds a row by its text (#443). A column that isn't a plain value column (a component renderer, for
     * instance) is read cell by cell, as before.
     */
    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public List<String> columnTexts(int column) {
        checkTextReadable(column);
        int count = rowCount();
        if (count == 0) {
            return new ArrayList<>();
        }
        // first through GridTester, for its checks (the grid is visible, the column exists) and their messages
        String first = tester.getCellText(0, column);
        ValueProvider<Object, ?> provider = valueProvider(columns().get(column));
        List<?> items = provider == null ? null : GridKt._fetch((Grid) grid, 0, count);
        if (items == null || items.size() != count) {
            return GridAccess.super.columnTexts(column);
        }
        List<String> texts = new ArrayList<>(count);
        texts.add(first);
        for (int row = 1; row < count; row++) {
            Object value = provider.apply(items.get(row));
            // a null value: as GridTester reads it, which fails
            texts.add(value == null ? tester.getCellText(row, column) : value.toString());
        }
        return texts;
    }

    private static final Field COLUMN_PATH_PROVIDER = columnPathProvider();

    private static Field columnPathProvider() {
        try {
            Field field = ColumnPathRenderer.class.getDeclaredField("provider");
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    /** The value provider GridTester reads a plain value column with, or null for any other column. */
    @SuppressWarnings("unchecked")
    private static ValueProvider<Object, ?> valueProvider(Grid.Column<?> column) {
        if (COLUMN_PATH_PROVIDER == null || !(column.getRenderer() instanceof ColumnPathRenderer<?> renderer)) {
            return null;
        }
        try {
            return (ValueProvider<Object, ?>) COLUMN_PATH_PROVIDER.get(renderer);
        } catch (IllegalAccessException e) {
            return null;
        }
    }

    // ---------------------------------------------------------------- PROTOTYPE #807: loaded rows by data key

    /**
     * PROTOTYPE for #807, throwaway: the rows the DataCommunicator has made active (sent to the client), read
     * through its private {@code activeStart} and {@code activeKeyOrder}, each item from the KeyMapper by its key.
     * A value column's text comes from its value provider; a component column's through GridTester; any other
     * renderer's is null (Browserless can't read it).
     */
    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public com.vaadin.testing.unified.spi.PrototypeGridRows prototypeLoadedRows() {
        long t0 = System.nanoTime();
        try {
            com.vaadin.flow.data.provider.DataCommunicator<?> dc = grid.getDataCommunicator();
            Field startField = com.vaadin.flow.data.provider.DataCommunicator.class.getDeclaredField("activeStart");
            Field keysField = com.vaadin.flow.data.provider.DataCommunicator.class.getDeclaredField("activeKeyOrder");
            startField.setAccessible(true);
            keysField.setAccessible(true);
            int start = startField.getInt(dc);
            List<String> keys = new ArrayList<>((List<String>) keysField.get(dc));
            List<? extends Grid.Column<?>> columns = columns();
            List<String> headers = columns.stream().map(this::headerText).toList();
            int total = dc.getItemCount();
            List<com.vaadin.testing.unified.spi.PrototypeGridRows.Row> rows = new ArrayList<>();
            for (int i = 0; i < keys.size(); i++) {
                String key = keys.get(i);
                Object item = ((com.vaadin.flow.data.provider.DataKeyMapper) dc.getKeyMapper()).get(key);
                int index = start + i;
                List<String> cells = new ArrayList<>();
                for (int c = 0; c < columns.size(); c++) {
                    Grid.Column<?> column = columns.get(c);
                    String text = null;
                    try {
                        ValueProvider<Object, ?> provider = valueProvider(column);
                        if (provider != null && item != null) {
                            Object v = provider.apply(item);
                            text = v == null ? "" : v.toString();
                        } else if (column.getRenderer() instanceof ComponentRenderer<?, ?>) {
                            text = tester.getCellText(index, c);
                        }
                    } catch (RuntimeException e) {
                        text = null;
                    }
                    cells.add(text);
                }
                List<String> state = new ArrayList<>();
                if (item != null && grid.getSelectedItems().contains(item)) {
                    state.add("selected");
                }
                if (item != null && ((Grid) grid).isDetailsVisible(item)) {
                    state.add("details open");
                }
                rows.add(new com.vaadin.testing.unified.spi.PrototypeGridRows.Row(key, index, cells,
                        String.join(", ", state)));
            }
            String name = null;
            for (String attribute : List.of("data-testid", "aria-label", "id")) {
                String v = grid.getElement().getAttribute(attribute);
                if (v != null && !v.isBlank()) {
                    name = v;
                    break;
                }
            }
            return new com.vaadin.testing.unified.spi.PrototypeGridRows(name, total, keys.isEmpty() ? -1 : start,
                    keys.isEmpty() ? -1 : start + keys.size() - 1, headers, rows, "active-range",
                    System.nanoTime() - t0);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    // ---------------------------------------------------------------- selection, clicks

    @Override public void select(int row) { session.act(grid, () -> { tester.select(row); roundTrip(); }); }
    @Override public void deselect(int row) { tester.deselect(row); roundTrip(); }
    @Override public void selectAll() { tester.selectAll(); roundTrip(); }
    @Override public void deselectAll() { tester.deselectAll(); roundTrip(); }

    @Override
    public boolean isSelected(int row) {
        return grid.getSelectedItems().contains(tester.getRow(row));
    }

    /**
     * Clicks the row. In a browser, a click also toggles the row's details when the grid opens details on
     * click; that happens on the client, so GridTester doesn't do it. Simulated here.
     */
    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void clickRow(int row) {
        session.act(grid, () -> {
            tester.clickRow(row);
            if (grid.isDetailsVisibleOnClick()) {
                Object item = tester.getRow(row);
                ((Grid) grid).setDetailsVisible(item, !((Grid) grid).isDetailsVisible(item));
            }
            roundTrip();
        });
    }
    @Override public void doubleClickRow(int row) { session.act(grid, () -> { tester.doubleClickRow(row); roundTrip(); }); }

    // ---------------------------------------------------------------- sorting

    @Override
    public SortDirection sortDirection(int column) {
        return tester.getSortDirection(column);
    }

    @Override
    public void sort(int column, SortDirection direction) {
        tester.sortByColumn(column, direction);
        roundTrip();
    }

    // ---------------------------------------------------------------- details

    /** What a user does: click the row (details open on click, Flow's default). */
    @Override
    public void toggleDetails(int row) {
        clickRow(row);
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public boolean isDetailsOpen(int row) {
        return ((Grid) grid).isDetailsVisible(tester.getRow(row));
    }

    // ---------------------------------------------------------------- parts

    @Override
    public UnifiedElement cell(int row, int column) {
        // a ComponentRenderer is a LitRenderer too, whose components Browserless has
        if (columns().get(column).getRenderer() instanceof LitRenderer<?> renderer
                && !(renderer instanceof ComponentRenderer<?, ?>)) {
            // never an empty cell: an absence check would pass on markup a browser shows (ADR 0015)
            throw new UnsupportedOperationException("The cell at index " + column + " is drawn by a LitRenderer, whose"
                    + " markup exists only in a browser, so Browserless can't search inside it. Annotate the test"
                    + " with @RequiresBrowser to skip it here; to run a renderer function on Browserless, use the"
                    + " Escape Hatch: GridTester.invokeLitRendererFunction.");
        }
        return new BrowserlessElement(session, tester.getCellComponent(row, column));
    }

    @Override
    public UnifiedElement header(int column) {
        Grid.Column<?> col = columns().get(column);
        List<Component> components = grid.getHeaderRows().stream()
                .map((HeaderRow headerRow) -> headerRow.getCell(col).getComponent())
                .filter(Objects::nonNull).map(c -> (Component) c).toList();
        return new BrowserlessElement(session, grid, components);
    }

    @Override
    public UnifiedElement details(int row) {
        throw new UnsupportedOperationException("Searching inside row details is not available on Browserless: "
                + "GridTester has no details API (see \"Browserless Test: close the gaps with the Unified API\"). "
                + "Toggling and checking details works; annotate the test with @RequiresBrowser to skip it here.");
    }
}
