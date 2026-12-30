package com.vaadin.testing.unified.browserless;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.grid.ColumnPathRenderer;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridSortOrder;
import com.vaadin.flow.component.grid.GridTester;
import com.vaadin.flow.component.grid.HeaderRow;
import com.vaadin.flow.data.provider.DataCommunicator;
import com.vaadin.flow.data.provider.DataKeyMapper;
import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.data.renderer.LitRenderer;
import com.vaadin.flow.function.ValueProvider;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.internal.Texts;
import com.vaadin.testing.unified.spi.GridAccess;
import com.vaadin.testing.unified.spi.GridRows;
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
     * a second header row (e.g. with filters) is added. A header cell holding a component reads as the text a user
     * sees in it (#842): HeaderCell.getText() is empty for it.
     */
    private String headerText(Grid.Column<?> column) {
        List<HeaderRow> rows = grid.getHeaderRows();
        for (int i = rows.size() - 1; i >= 0; i--) {
            HeaderRow.HeaderCell cell = rows.get(i).getCell(column);
            String text = cell.getComponent() != null ? ElementText.lines(cell.getComponent().getElement())
                    : cell.getText();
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
        if (columns().get(column).getRenderer() instanceof ComponentRenderer<?, ?>) {
            // GridTester reads the component's getTextRecursively(), hidden text too (#842)
            return ElementText.lines(tester.getCellComponent(row, column).getElement());
        }
        return tester.getCellText(row, column);
    }

    /**
     * GridTester reads only a component renderer's and a value column's text, and null for any other renderer: a
     * LitRenderer, an application's own. Fails instead, so a check never compares null (#692).
     */
    private void checkTextReadable(int column) {
        List<? extends Grid.Column<?>> columns = columns();
        if (column >= 0 && column < columns.size()) {
            String header = Texts.asRead(headerText(columns.get(column)));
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
        List<?> items = provider == null ? null : BrowserlessInternals.fetch(grid, 0, count);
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

    // ---------------------------------------------------------------- loaded rows (#828)

    private static final Field ACTIVE_START = dataCommunicatorField("activeStart");
    private static final Field ACTIVE_KEY_ORDER = dataCommunicatorField("activeKeyOrder");

    private static Field dataCommunicatorField(String name) {
        try {
            Field field = DataCommunicator.class.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    /**
     * The rows the DataCommunicator has made active, the range a browser would hold, read through its private
     * {@code activeStart} and {@code activeKeyOrder}, each item from its KeyMapper by its key; no round trip and no
     * fetch. Browserless's client asks for no other range, so it is the first page whatever the test did. A value
     * column's text is its value provider's, as {@link #columnTexts} reads it; a component column's is what a user
     * sees of the component; any other renderer's, which draws in the browser, is null. Null when Flow's
     * DataCommunicator doesn't have those fields.
     */
    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public GridRows loadedRows() {
        if (ACTIVE_START == null || ACTIVE_KEY_ORDER == null) {
            return null;
        }
        DataCommunicator<?> communicator = grid.getDataCommunicator();
        int start;
        List<String> keys;
        try {
            start = ACTIVE_START.getInt(communicator);
            keys = new ArrayList<>((List<String>) ACTIVE_KEY_ORDER.get(communicator));
        } catch (IllegalAccessException | RuntimeException e) {
            return null;
        }
        List<? extends Grid.Column<?>> columns = columns();
        List<ValueProvider<Object, ?>> providers = columns.stream().map(BrowserlessGridAccess::valueProvider)
                .toList();
        java.util.Set<?> selected = grid.getSelectedItems();
        DataKeyMapper<Object> mapper = (DataKeyMapper<Object>) communicator.getKeyMapper();
        List<GridRows.Row> rows = new ArrayList<>();
        for (int i = 0; i < keys.size(); i++) {
            Object item = mapper.get(keys.get(i));
            if (item == null) {
                continue;
            }
            int index = start + i;
            List<String> cells = new ArrayList<>();
            for (int c = 0; c < columns.size(); c++) {
                cells.add(loadedCellText(columns.get(c), providers.get(c), item, index, c));
            }
            rows.add(new GridRows.Row(keys.get(i), index, cells, selected.contains(item),
                    ((Grid) grid).isDetailsVisible(item)));
        }
        List<GridRows.Sort> sortOrder = new ArrayList<>();
        for (GridSortOrder<?> order : grid.getSortOrder()) {
            int column = columns.indexOf(order.getSorted());
            if (column >= 0) {
                sortOrder.add(new GridRows.Sort(column, order.getDirection()));
            }
        }
        return new GridRows(rows, sortOrder);
    }

    /** A loaded row's cell, as {@link #loadedRows()} reads it; null when Browserless can't read it. */
    private String loadedCellText(Grid.Column<?> column, ValueProvider<Object, ?> provider, Object item, int row,
            int index) {
        try {
            if (provider != null) {
                Object value = provider.apply(item);
                return value == null ? "" : value.toString();
            }
            if (column.getRenderer() instanceof ComponentRenderer<?, ?>) {
                return ElementText.lines(tester.getCellComponent(row, index).getElement());
            }
        } catch (RuntimeException e) {
            return null;
        }
        return null;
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
