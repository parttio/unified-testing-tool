package com.vaadin.testing.unified.selenium;

import com.vaadin.flow.component.grid.testbench.GridColumnElement;
import com.vaadin.flow.component.grid.testbench.GridElement;
import com.vaadin.flow.component.grid.testbench.GridTHTDElement;
import com.vaadin.flow.component.grid.testbench.GridTRElement;
import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.testbench.TestBenchElement;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.internal.BrowserQueries;
import com.vaadin.testing.unified.spi.GridAccess;
import java.util.ArrayList;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

/**
 * Grid access on Selenium, through TestBench's GridElement: its columns, rows, cells, header cells and
 * selection.
 * <p>
 * Columns are the visible ones in display order, <b>without</b> the multi-select checkbox column, as in
 * Flow's {@code Grid.getColumns()} (TestBench counts it: #158).
 * <p>
 * The scripts left here have no TestBench API yet: paging through a column (#155, #159). A cell's content
 * element is read through {@code GridTHTDElement.getContext()} (#156). Sorting and row details have no
 * TestBench API (#21).
 */
final class SeleniumGridAccess implements GridAccess {

    private static final String SELECTION_COLUMN = "vaadin-grid-flow-selection-column";

    private final SeleniumSession session;
    private final WebElement grid;

    SeleniumGridAccess(SeleniumSession session, WebElement grid) {
        this.session = session;
        this.grid = grid;
    }

    private GridElement testBench() {
        return session.testBench(grid).wrap(GridElement.class);
    }

    // ---------------------------------------------------------------- columns

    /** The visible columns in display order, without the selection column (#158). */
    private List<GridColumnElement> dataColumns() {
        return testBench().getVisibleColumns().stream()
                .filter(c -> !SELECTION_COLUMN.equals(c.getTagName()))
                .toList();
    }

    private GridColumnElement column(int column) {
        List<GridColumnElement> data = dataColumns();
        if (column < 0 || column >= data.size()) {
            throw new IllegalArgumentException("No visible column at index " + column);
        }
        return data.get(column);
    }

    @Override
    public int rowCount() {
        return testBench().getRowCount();
    }

    /** The first non-empty header text of each column: its own header cell, then its groups'. */
    @Override
    public List<String> columnHeaders() {
        return dataColumns().stream()
                .map(c -> header(headerCells(c).stream().map(this::text).toList()))
                .toList();
    }

    /**
     * A column's header from its header cells' texts, each as {@link #text} reads it, its own first: the first with
     * text, normalized.
     */
    static String header(List<String> texts) {
        return texts.stream().map(BrowserQueries::normalize).filter(text -> !text.isEmpty()).findFirst().orElse("");
    }

    /**
     * The text a user sees in a cell, given the cell's slot: the {@code innerText} of the cell content assigned to
     * it, which leaves hidden text out, as Dramafinder reads a cell on Playwright (#842); empty without content.
     * TestBench's {@code GridTHTDElement.getText()} reads the {@code textContent}, hidden text too.
     */
    private static final String SLOT_TEXT =
            "slot => { const c = slot.assignedElements()[0]; return c ? c.innerText : ''; }";

    /** A body or header cell's text, as {@link #SLOT_TEXT} reads it: one script, as {@code getText()} was. */
    private String text(GridTHTDElement cell) {
        return String.valueOf(session.js("return (" + SLOT_TEXT + ")(arguments[0].firstElementChild);", cell));
    }

    /**
     * The grid summary function of the facts script ({@link BrowserQueries#stateScript}): {@link #rowCount()} and
     * the header cell texts {@link #columnHeaders()} picks from, in the same script as the rest of the facts (#840).
     * The row count is TestBench's {@code getRowCount()}, {@code _flatSize}, without waiting for the grid to load:
     * the view reads what is loaded (ADR 0027). The columns are {@code getVisibleColumns()} but the selection
     * column; each one's header cells are its own {@code _headerCell} and its groups', up to the grid, each read as
     * {@link #text} reads it ({@link #SLOT_TEXT}).
     */
    static final String SUMMARY = """
            g => {
              if (typeof g._flatSize !== 'number') return null;
              const slotText = %s;
              const headers = g._getColumns().filter(c => !c.hidden).sort((a, b) => a._order - b._order)
                  .filter(c => c.localName !== '%s')
                  .map(column => {
                    const texts = [];
                    for (let c = column; c && c.localName !== 'vaadin-grid'; c = c.parentElement) {
                      const cell = c._headerCell;
                      if (cell) {
                        texts.push(slotText(cell.firstElementChild));
                      }
                    }
                    return texts;
                  });
              return [g._flatSize, headers];
            }""".formatted(SLOT_TEXT, SELECTION_COLUMN);

    @Override
    public int columnIndexOfId(String id) {
        List<GridColumnElement> data = dataColumns();
        for (int i = 0; i < data.size(); i++) {
            if (id.equals(data.get(i).getId())) {
                return i;
            }
        }
        return -1;
    }

    /** The header cells of a column: its own, then those of the column groups around it (header rows). */
    private static List<GridTHTDElement> headerCells(GridColumnElement column) {
        List<GridTHTDElement> cells = new ArrayList<>();
        for (TestBenchElement c = column; c != null && !"vaadin-grid".equals(c.getTagName()); c = c.getParent()) {
            GridTHTDElement cell = headerCell(c.wrap(GridColumnElement.class));
            if (cell != null) {
                cells.add(cell);
            }
        }
        return cells;
    }

    /** The column's header cell, or null if the grid has no header row for it. */
    private static GridTHTDElement headerCell(GridColumnElement column) {
        try {
            return column.getHeaderCell();
        } catch (NullPointerException e) { // getHeaderCell() wraps a missing _headerCell
            return null;
        }
    }

    /** The {@code vaadin-grid-cell-content} a cell shows (#156), or null if it has none. */
    private static WebElement content(GridTHTDElement cell) {
        return cell.getContext() instanceof WebElement content ? content : null;
    }

    // ---------------------------------------------------------------- rows and cells

    /** The row, scrolled into view and rendered with its data. */
    private GridTRElement row(int row) {
        if (row < 0 || row >= rowCount()) {
            throw new IllegalStateException("No row " + row);
        }
        long deadline = System.nanoTime() + session.timeout().toNanos();
        while (true) {
            GridTRElement tr = testBench().getRow(row, true);
            if (tr != null && !tr.hasAttribute("loading")) {
                return tr;
            }
            if (System.nanoTime() > deadline) {
                throw new IllegalStateException("Row " + row + " was not rendered");
            }
            session.waitForVaadin();
        }
    }

    private GridTHTDElement cellElement(int row, int column) {
        GridTHTDElement cell = row(row).getCell(column(column));
        if (cell == null) {
            throw new IllegalStateException("No cell at row " + row + ", column " + column);
        }
        return cell;
    }

    private WebElement cellContent(int row, int column) {
        WebElement content = content(cellElement(row, column));
        if (content == null) {
            throw new IllegalStateException("No cell content at row " + row + ", column " + column);
        }
        return content;
    }

    @Override
    public String cellText(int row, int column) {
        return BrowserQueries.normalize(text(cellElement(row, column)));
    }

    /**
     * Reads a whole column a page at a time (#155, #159): in the browser, in one asynchronous script that scrolls,
     * waits for each page and reads it (#404); if that doesn't finish, from here, a few commands per page.
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<String> columnTexts(int column) {
        GridColumnElement columnElement = column(column);
        int count = rowCount();
        try {
            Object read = session.jsAsync(COLUMN_IN_PAGE, grid, columnElement, count, PAGE_WAIT_MS);
            if (read instanceof List<?> texts && texts.size() == count && !texts.contains(null)) {
                return texts.stream().map(t -> BrowserQueries.normalize(String.valueOf(t))).toList();
            }
        } catch (org.openqa.selenium.ScriptTimeoutException | org.openqa.selenium.JavascriptException e) {
            // the page by page reading below
        }
        return columnTextsPageByPage(columnElement, count);
    }

    /** How long {@link #COLUMN_IN_PAGE} waits for one page to load, in ms, before giving up. */
    private static final int PAGE_WAIT_MS = 5000;

    /**
     * Scrolls the grid a page at a time from the first row not read yet, waits until that row is rendered and
     * Flow is idle, reads the column's rendered cells as {@link #RENDERED_CELLS} does: every row's text, or null
     * when a page didn't load in time.
     */
    private static final String COLUMN_IN_PAGE = """
            const g = arguments[0], column = arguments[1], count = arguments[2], pageMs = arguments[3];
            const done = arguments[arguments.length - 1];
            const slotText = %s;
            const tick = (ms) => new Promise(r => setTimeout(r, ms));
            const busy = () => {
              const flow = window.Vaadin && window.Vaadin.Flow;
              return !!(flow && flow.clients && Object.values(flow.clients).some(c => c.isActive()));
            };
            (async () => {
              const texts = new Array(count).fill(null);
              const read = () => {
                for (const tr of g._getRenderedRows()) {
                  const i = tr.index;
                  if (tr.hidden || tr.hasAttribute('loading') || i < 0 || i >= count || texts[i] !== null) continue;
                  const cell = [...tr.children].find(td => td._column === column);
                  const slot = cell && cell.firstElementChild;
                  if (slot && slot.assignedElements) texts[i] = slotText(slot);
                }
              };
              let next = 0;
              while (next < count) {
                g._scrollToFlatIndex(next);
                const start = Date.now();
                for (;;) {
                  await tick(10);
                  read();
                  if (texts[next] !== null && !busy()) break;
                  if (Date.now() - start > pageMs) return null;
                }
                while (next < count && texts[next] !== null) next++;
              }
              return texts;
            })().then(done, () => done(null));""".formatted(SLOT_TEXT);

    @SuppressWarnings("unchecked")
    private List<String> columnTextsPageByPage(GridColumnElement columnElement, int count) {
        int column = dataColumns().indexOf(columnElement);
        String[] texts = new String[count];
        int next = 0;
        while (next < count) {
            session.js("arguments[0]._scrollToFlatIndex(arguments[1]);", grid, next); // #155
            session.waitForVaadin();
            List<List<Object>> rendered = (List<List<Object>>) session.js(RENDERED_CELLS, grid, columnElement);
            for (List<Object> pair : rendered) {
                int index = ((Number) pair.get(0)).intValue();
                if (index >= 0 && index < count && texts[index] == null) {
                    texts[index] = BrowserQueries.normalize(String.valueOf(pair.get(1)));
                }
            }
            if (texts[next] == null) {
                texts[next] = cellText(next, column); // not rendered after the jump: read it the slow way
            }
            while (next < count && texts[next] != null) {
                next++;
            }
        }
        return List.of(texts);
    }

    /** [flat row index, cell text] of every rendered, loaded body row, for one column (#159). */
    private static final String RENDERED_CELLS = """
            const g = arguments[0], column = arguments[1];
            const slotText = %s;
            return [...g._getRenderedRows()]
              .filter(tr => !tr.hidden && !tr.hasAttribute('loading'))
              .map(tr => {
                const cell = [...tr.children].find(td => td._column === column);
                const slot = cell && cell.firstElementChild;
                return [tr.index, slot && slot.assignedElements ? slotText(slot) : null];
              })
              .filter(pair => pair[1] !== null);""".formatted(SLOT_TEXT);

    // ---------------------------------------------------------------- selection, clicks

    @Override
    public void select(int row) {
        row(row);
        testBench().select(row);
        session.waitForVaadin();
        if (!isSelected(row)) {
            throw new IllegalStateException("Row " + row + " could not be selected");
        }
    }

    @Override
    public void deselect(int row) {
        row(row);
        testBench().deselect(row);
        session.waitForVaadin();
    }

    @Override
    public boolean isSelected(int row) {
        return row(row).isSelected();
    }

    @Override
    public void selectAll() {
        if (!selectAllChecked()) {
            testBench().clickSelectAll();
            session.waitForVaadin();
        }
    }

    @Override
    public void deselectAll() {
        if (selectAllChecked()) {
            testBench().clickSelectAll();
            session.waitForVaadin();
        }
    }

    /** The selection column's {@code selectAll}: GridElement can't read it (#157). */
    private boolean selectAllChecked() {
        return testBench().getVisibleColumns().stream()
                .filter(c -> SELECTION_COLUMN.equals(c.getTagName()))
                .findFirst()
                .map(c -> Boolean.TRUE.equals(c.getPropertyBoolean("selectAll")))
                .orElse(false);
    }

    @Override
    public void clickRow(int row) {
        clickFreeSpot("click", row, false);
    }

    @Override
    public void doubleClickRow(int row) {
        clickFreeSpot("double-click", row, true);
    }

    /**
     * Clicks the first data cell with a spot free of interactive content, as Dramafinder's row click does on
     * Playwright: a click on a link, a button or a renderer's card would reach that content, not the row
     * (ADR 0015). Fails the same way as on Playwright when no cell has one.
     */
    private void clickFreeSpot(String action, int row, boolean twice) {
        // as many round trips as the first cell's click took before: the row and columns once, then one script
        GridTRElement tr = row(row);
        for (GridColumnElement column : dataColumns()) {
            GridTHTDElement cell = tr.getCell(column);
            WebElement content = cell == null ? null : content(cell);
            if (content == null) {
                continue;
            }
            if (session.js(FREE_SPOT_JS, content) instanceof List<?> spot) {
                Actions actions = new Actions(session.driver()).moveToElement(content,
                        ((Number) spot.get(0)).intValue(), ((Number) spot.get(1)).intValue());
                (twice ? actions.doubleClick() : actions.click()).perform();
                session.waitForVaadin();
                return;
            }
        }
        throw GridAccess.noFreeSpot(action, row);
    }

    /**
     * On a cell content element, scrolled to the centre first: the offset from its centre, {@code [x, y]}, of a spot where a click reaches the
     * grid rather than interactive content rendered in the cell (the centre if free, else the free spot nearest
     * it, the padding last), or null. Adapted from Dramafinder's {@code GridElement}, so both browser Testing
     * Tools judge a spot alike.
     */
    private static final String FREE_SPOT_JS = """
            const c = arguments[0];
            c.scrollIntoView({block: 'center', inline: 'center'});
            const r = c.getBoundingClientRect();
            const w = r.width, h = r.height;
            if (!w || !h) return null;
            const s = getComputedStyle(c);
            const pad = side => Math.max(1, (parseFloat(s['padding' + side]) || 0) / 2);
            const xs = [w / 2, w / 4, 3 * w / 4, pad('Left'), w - pad('Right'), 1, w - 1];
            const ys = [h / 2, h / 4, 3 * h / 4, pad('Top'), h - pad('Bottom'), 1, h - 1];
            const off = ([x, y]) => ((x - w / 2) / w) ** 2 + ((y - h / 2) / h) ** 2;
            const points = xs.flatMap(x => ys.map(y => [x, y])).sort((a, b) => off(a) - off(b));
            const interactive = 'a[href], button, input, select, textarea, label, [tabindex], [contenteditable]';
            // an app's element (a Lit template's) is judged by what its open shadow root holds; a Vaadin
            // component's shadow root is its own, any of it may take the click
            const appShadow = e => e.shadowRoot && !e.localName.startsWith('vaadin-') ? e.shadowRoot : null;
            for (const [x, y] of points) {
                let hit = c.getRootNode().elementFromPoint(r.left + x, r.top + y);
                if (!hit || !c.contains(hit)) continue;
                for (let inner; appShadow(hit); hit = inner) {
                    inner = appShadow(hit).elementFromPoint(r.left + x, r.top + y);
                    if (!inner || inner === hit) break;
                }
                let safe = true;
                for (let e = hit; e !== c; e = e.parentElement ?? e.getRootNode().host) {
                    if (!e || e.matches(interactive) || (e.localName.includes('-') && !appShadow(e))) {
                        safe = false;
                        break;
                    }
                }
                if (safe) return [Math.round(x - w / 2), Math.round(y - h / 2)];
            }
            return null;
            """;

    // ---------------------------------------------------------------- sorting

    /** The column's sorter, in its own header cell or a group's (#21). */
    private WebElement sorter(int column) {
        for (WebElement content : headerContents(column)) {
            List<WebElement> sorters = content.findElements(By.tagName("vaadin-grid-sorter"));
            if (!sorters.isEmpty()) {
                return sorters.get(0);
            }
        }
        throw new IllegalStateException("Column " + column + " is not sortable");
    }

    @Override
    public SortDirection sortDirection(int column) {
        String direction = session.testBench(sorter(column)).getPropertyString("direction");
        return direction == null || direction.isEmpty() ? null
                : "asc".equals(direction) ? SortDirection.ASCENDING : SortDirection.DESCENDING;
    }

    /** Clicks the sorter (none → ascending → descending) until it matches. */
    @Override
    public void sort(int column, SortDirection direction) {
        for (int clicks = 0; clicks < 3 && sortDirection(column) != direction; clicks++) {
            element(sorter(column)).click();
        }
        if (sortDirection(column) != direction) {
            throw new IllegalStateException("Column " + column + " could not be sorted " + direction);
        }
    }

    // ---------------------------------------------------------------- details

    @Override
    public boolean isDetailsOpen(int row) {
        return row(row).hasAttribute("details-opened");
    }

    /** What a user does: click the row (details open on click, Flow's default). */
    @Override
    public void toggleDetails(int row) {
        clickRow(row);
    }

    // ---------------------------------------------------------------- parts

    @Override
    public UnifiedElement cell(int row, int column) {
        return element(cellContent(row, column));
    }

    /** The contents of the column's header cells: its own, then its groups'. */
    private List<WebElement> headerContents(int column) {
        List<WebElement> contents = new ArrayList<>();
        for (GridTHTDElement cell : headerCells(column(column))) {
            WebElement content = content(cell);
            if (content != null) {
                contents.add(content);
            }
        }
        return contents;
    }

    @Override
    public UnifiedElement header(int column) {
        List<WebElement> contents = headerContents(column);
        if (contents.isEmpty()) {
            throw new IllegalStateException("No header cell for column " + column);
        }
        return new SeleniumElement(session, contents.get(0), SeleniumComponents.DEFAULT, contents);
    }

    /** The details cell of an open row; GridTRElement.getDetails() matches a part order that may change (#21). */
    @Override
    public UnifiedElement details(int row) {
        List<WebElement> cells = row(row).findElements(By.cssSelector("td[part~='details-cell']"));
        WebElement content = cells.isEmpty() ? null
                : content(session.testBench(cells.get(0)).wrap(GridTHTDElement.class));
        if (content == null) {
            throw new IllegalStateException("Row " + row + " has no details open");
        }
        return element(content);
    }

    private SeleniumElement element(WebElement part) {
        return new SeleniumElement(session, part, SeleniumComponents.DEFAULT);
    }
}
