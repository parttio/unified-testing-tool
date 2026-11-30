# Row-by-row Grid View Changes: a throwaway prototype

PROTOTYPE for [#807](https://github.com/parttio/unified-testing-tool/issues/807), on the map
[#795](https://github.com/parttio/unified-testing-tool/issues/795) (View Diffs). Branch
`prototype/view-diff-grid-rows`, based on `research/findable-view-cost` (`cad11e9`, the #797 harness). Never merged.

**Question:** should a View Diff list Grid rows that appeared, vanished or changed (`+ row "Alan Turing" in grid
"People"`, `~ row "Ada Lovelace" in grid "People": Email "a@x" → "ada@x"`), or only the grid's summary
(`~ grid "People": 12 → 13 rows`)? What would row lines print on the demo's real grid tests, and what do they cost
per action on Browserless and Playwright?

## Answer in short

- **Row-level catches what the tests actually change; summary-only catches almost nothing.** In 13 grid-related test
  classes (56 tests, 117 actions on Playwright), row-level printed lines after 30 actions; summary-only (`~ grid: a →
  b rows`) would have printed **one line in the whole run** (the filter). The typical grid action in these tests
  edits or selects a row and never changes the row count: `click button “Save”` printed
  `~ row "Alan Turing" in grid "#1": Name "Alan Turing" → "Alan M. Turing"`, where summary-only prints nothing.
- **Cost is small next to the Findable View, if the browser read is one script per page.** Same machine and run:
  - Browserless: **5.0 ms** median per action on a page with grids (p90 8.8, max 17–26), about **5 %** of that
    action's Findable View (137 ms median on grid pages). Pages with one small grid: 0.2 ms.
  - Playwright, one script for all grids of the page: **14.2 ms** median (p90 34.6, max 56), **3.5 %** of the
    Findable View (581 ms on grid pages here). Without the grid query, which the Findable View already makes, the
    read plus diff is **8.0 ms** median (p90 11.1).
  - Playwright, one script per grid: **62 ms** median, 100 ms on the 8-grid users page (p90 116, max 134), 10.7 % of
    the Findable View. The script itself takes 1 ms; the rest is one round trip per grid. Batch per page.
- **Data keys were stable, with one exception.** Flow's key survived selection, details, `refreshItem` (save), sort
  and `refreshAll` (filter) for every item that stayed loaded. But when the Testing Tool itself scrolls a lazy grid
  to read a whole column (a row lookup by cell text on Playwright), Flow passivates the first page and sends it again
  under **new keys**: raw, that printed `~ grid "users": 120 → 120 rows (+50, -50, ~0)` after a click on a button
  that changed nothing in the grid. Pairing a vanished and an appeared row with the same index and the same cells
  removes it (on by default in the prototype).
- **"Only the loaded rows" means different rows on each tool**, and rows that enter the loaded range are invisible.
  Browserless keeps the first page (rows 0–49) active even after the test clicked row 250; Playwright moves its cache
  to rows 200–299. Neither printed `~ row "Person 250": selected`, the one change that test made.
- **Recommendation (mine, see the end):** row-level lines, capped, with the summary as fallback; read in the facts
  round trip on browsers; plus the rekey pairing and a range rule. Summary-only is cheap but blind to the edits that
  these tests make.

## How to run it

The prototype is on when `gridrows.out` names a file prefix (it writes `<prefix>.csv` and `<prefix>.txt`). From
`unified-test-demo`, after `mvn -o install -DskipTests` at the root:

```sh
# Browserless
mvn test -Dtest=GridTest,GridInteractionTest "-DargLine=-Dgridrows.out=/tmp/rows-browserless"
# Playwright, one script for all grids of the page
mvn test -Dtest=GridTest,GridInteractionTest -Dvaadin.testing.tool=playwright \
  -Dvaadin.testing.playwright.executable=/usr/bin/google-chrome \
  "-DargLine=-Dgridrows.out=/tmp/rows-playwright -Dgridrows.batch=page"
```

Other switches (all in `argLine`): `-Dgridrows.fv=true` also times one Findable View per action;
`-Dgridrows.rekey=false` turns off the pairing of re-keyed rows; `-Dgridrows.cap=5` is the row-line cap per grid.
The full set of runs is `scripts/research/view-diff-grid-rows-run.sh [chrome]`; the tables below come from
`scripts/research/view-diff-grid-rows-analyze.py docs/research/view-diff-grid-rows-prototype/*.csv`.

## What was built

All marked PROTOTYPE; paths relative to the repo root.

- `unified-test-api/.../spi/PrototypeGridRows.java`: one grid's loaded rows: name, total, loaded range, headers,
  rows as (data key, index, cell texts, row state `selected` / `details open`).
- `GridAccess.prototypeLoadedRows()` and `prototypeLoadedRowsOfPage()` (default null).
- `BrowserlessGridAccess`: the DataCommunicator's active range, by reflection on `activeStart` and
  `activeKeyOrder`; each item from the KeyMapper by its key. Value columns through their value provider, component
  columns through `GridTester.getCellText`, other renderers (LitRenderer) null.
- `PlaywrightGridAccess`: one script per grid (or per page, `document.querySelectorAll('vaadin-grid')`) that walks
  `_dataProviderController.rootCache.items` (and `itemCaches` for a tree grid), taking `item.key`. A column with a
  `path` (Flow's value columns) is read from the item JSON, so unrendered cached rows have their texts too; other
  columns from the rendered row's cell, else null. Row state from `_isSelected` / `_isDetailsOpened`. Never scrolls or
  loads.
- `unified-test-api/.../internal/GridRowsDiffPrototype.java`: chained after the #797 `afterAction` hook. After each
  passing action User Step it finds the grids (one query), reads them, diffs by key against the previous action on
  the same path, and prints:
  - `+ row "<label>" in grid "<name>"`, `- row …`, `~ row "<label>" in grid "<name>": <Column> "<old>" → "<new>"`
    (several changes joined with `; `), with row state as `selected`, `not selected`, `details open`,
    `details closed`;
  - `~ grid "<name>": columns A → A, B` when the headers change;
  - beyond 5 row lines in one grid: `~ grid "<name>": a → b rows (+p, -m, ~c)`;
  - a summary `~ grid: a → b rows` also when the row lines don't explain the change in total.
  - Label: the row's first readable non-blank cell, else `key <k>`. Grid name: test id, aria-label, id, else `#n`.
  - Range rule: a key that is gone but whose index lies outside the new loaded range, with an unchanged total,
    "left the range" and is not printed; the same for one that entered. A row that moved (same key, new index) is
    counted, not printed.
  - Rekey rule: a vanished and an appeared row with the same index and equal readable cells are the same row.

## Runs

On a cloud container (4 vCPUs, Intel Xeon at 2.10 GHz, 15 GB, JDK 21, Chrome for Testing 158.0.8127.36 headless):
the same kind of host as the #797 "cloud" pass, where a Playwright Findable View took 255 ms median and a Browserless
one 1.8 ms. Vaadin 25.3.5. One run per configuration, sequential:

| Run | What | Time | Result |
|---|---|---|---|
| `browserless-fv` | Browserless, plus a Findable View per action | 52 s | 56 tests, 0 failures, 4 skipped |
| `browserless` | Browserless | 43 s | same |
| `playwright-pergrid-rawkeys` | Playwright, one script per grid, rekey pairing off, plus a Findable View | 175 s | 56 tests, 0 failures, 3 skipped |
| `playwright-page` | Playwright, one script per page, plus a Findable View | 172 s | same |
| `playwright-page-nofv` | Playwright, one script per page | 123 s | same |

Tests: `GridTest`, `GridInteractionTest`, `EditPersonUnifiedTest`, the four `EditPerson*MigratedTest`,
`ItemsViewTest`, `ItemsEvidenceTest`, `PerfViewsTest`, `UserStepsTest`, `UserStepsFilesTest`, `FailureMessagesTest`:
every demo test that opens the people, users or large-grid view (the skipped ones are `@RequiresBrowser` renderer
tests on Browserless, and the same as without the prototype). Raw outputs: [`view-diff-grid-rows-prototype/`](view-diff-grid-rows-prototype/)
(`<run>.txt` readable, `<run>.csv` one line per action with the lines, timings and counters; `runs.txt`).

## Output excerpts

Verbatim from `playwright-page.txt` unless named; the header line is test, action number, action, then time, grids on
the page and rows read / total rows.

1. An edit that summary-only can't see (every EditPerson test, both tools):
   ```
   EditPersonUnifiedTest#editsAPersonFromTheGrid #4 click button “Save”
       ~ row "Alan Turing" in grid "#1": Name "Alan Turing" → "Alan M. Turing"
   ```
2. A row click selects (and the people grid, with no test id, is `#1`):
   ```
   EditPersonUnifiedTest#editsAPersonFromTheGrid #2 click row where Name is “Alan Turing” in grid
       ~ row "Alan Turing" in grid "#1": selected
   ```
3. Details open on click, and Flow selects the row too:
   ```
   GridInteractionTest#togglesRowDetails #2 expand row at index 2 in grid (test id “users”)   [12.954 ms, 8 grids, 64/134 rows read]
       ~ row "User 3" in grid "users": selected; details open
   GridInteractionTest#togglesRowDetails #3 expand row at index 2 in grid (test id “users”)
       ~ row "User 3" in grid "users": not selected; details closed
   ```
4. Select all on a 3-row multi-select grid (Editor was already selected):
   ```
   GridInteractionTest#selectsRows #3 select all rows in grid (test id “roles”)
       ~ row "Admin" in grid "roles": selected
       ~ row "Viewer" in grid "roles": selected
   GridInteractionTest#selectsRows #4 deselect all rows in grid (test id “roles”)
       ~ row "Admin" in grid "roles": not selected
       ~ row "Editor" in grid "roles": not selected
       ~ row "Viewer" in grid "roles": not selected
   ```
5. A filter over a lazy grid, beyond the cap: the counts are of loaded rows only (50 before, 11 after):
   ```
   GridInteractionTest#filtersThroughAHeaderField #2 fill text field (placeholder “Filter by name”) with “User 11” in header in column “Name” in grid (test id “users”)   [13.196 ms, 8 grids, 25/25 rows read]
       ~ grid "users": 120 → 11 rows (+10, -49, ~0)
   ```
6. A column that comes and goes:
   ```
   GridTest#waitsForAColumnToComeAndGo #2 click button “Show archive date”
       ~ grid "archived": columns Name → Name, Archived on
   ```
7. A double-click in a browser is two clicks first, so details move; on Browserless the same step prints nothing
   (`browserless.txt`):
   ```
   GridInteractionTest#clicksAndDoubleClicksRows #3 double-click row at index 4 in grid (test id “users”)
       ~ row "User 2" in grid "users": not selected; details closed
       ~ row "User 5" in grid "users": details open
   ```
8. A row whose first cell is a button is named by the button:
   ```
   GridInteractionTest#clicksARowWithoutClickingTheButtonInItsFirstCell #2 click row at index 0 in grid (test id “tasks”)
       ~ row "Done" in grid "tasks": selected
   ```
9. A grid whose first column is Role is named by role, not by person:
   ```
   GridInteractionTest#selectsRows #2 select row where Role is “Editor” in grid (test id “roles”)
       ~ row "Editor" in grid "roles": selected
   ```
10. A sort prints no line (rows only moved); the prototype notes it:
    ```
    GridInteractionTest#sortsAColumn #2 sort column “Role” descending in grid (test id “roles”)
        (grid "roles": 2 rows moved (order changed); not printed)
    ```
11. Re-keying, raw (`playwright-pergrid-rawkeys.txt`, rekey pairing off): the lookup of "User 3" read the whole Name
    column by scrolling, Flow sent rows 0–49 again under new keys; the button click changed nothing in the grid:
    ```
    GridInteractionTest#clicksAComponentInACell #2 click button “Edit” in cell “Actions” in row where Name is “User 3” in grid (test id “users”)   [122.550 ms, 8 grids, 64/134 rows read]
        ~ grid "users": 120 → 120 rows (+50, -50, ~0)
    ```
    With pairing on (`playwright-page.txt`) the same step prints nothing.
12. A change far down a lazy grid is not seen (both tools print nothing; Playwright's cache moved from rows 0–49 to
    200–299, Browserless's active range stayed 0–49):
    ```
    PerfViewsTest#largeGridShowsTheSelectedRow #2 click row where Name is “Person 250” in grid   [12.271 ms, 1 grids, 100/500 rows read]
    ```
13. Clicking renderer markup in a cell selects the row (Playwright only; `@RequiresBrowser`):
    ```
    GridInteractionTest#clicksRendererMarkupInACell #3 click card in cell “Order” in row at index 0 in grid (test id “cards”)
        ~ row "Ada" in grid "cards": selected
    ```

## Cost per action

Milliseconds; the first action of each run (JVM warm-up) dropped. "Grid pages" are actions with at least one grid on
the page (81 on Browserless, 86 on Playwright); "find" is one query for `vaadin-grid`, which the Findable View
already makes; "read" is the in-memory read or the scripts' round trips.

| | median | p90 | max |
|---|---|---|---|
| **Browserless**, total, grid pages (`browserless`) | 5.0 | 8.5 | 26.4 |
| of it: find / read / diff | 2.4 / 2.3 / 0.0 | 3.9 / 4.2 / 0.3 | 5.8 / 21.9 / 3.9 |
| 8-grid users page / 1-grid page | 5.7 / 0.2 | 12.0 / 0.7 | 26.4 / 1.0 |
| Findable View, same run (`browserless-fv`), grid pages | 137.2 | 177.4 | 357.8 |
| **Playwright, one script per page**, total, grid pages (`playwright-page`) | 14.2 | 34.6 | 56.0 |
| of it: find / read / diff | 4.8 / 6.0 / 1.5 | 25.3 / 9.1 / 2.2 | 44.2 / 10.9 / 14.3 |
| read + diff, no find | 8.0 | 11.1 | 22.1 |
| 8-grid users page / 1-grid page | 29.2 / 8.1 | 35.7 / 31.9 | 56.0 / 35.5 |
| the scripts themselves, in the browser | 0.6 | 1.2 | 2.6 |
| **Playwright, one script per grid**, total, grid pages | 62.1 | 116.0 | 134.3 |
| 8-grid users page | 100.4 | 120.2 | 134.3 |
| Findable View, same run, grid pages | 581 | 714 | 908 |
| Findable View, same run, all actions | 342 | 703 | 908 |

- As a share of the same action's Findable View: Browserless 5.0 % median (p90 12.6 %), Playwright per page 3.5 %
  (p90 9.4 %), per grid 10.7 % (p90 21.2 %).
- Against #797: there a Playwright view cost 60 ms on a laptop and 255 ms median on this kind of host; here it was
  342 ms median overall (this suite is grid-heavy). Grid rows per page add 14 ms, about a quarter of the laptop's
  whole view and 5 % of this host's; on Browserless they add 5 ms where the view's median was 0.8 ms (laptop) or
  1.8 ms (cloud) over the whole suite, so on a grid page the row read costs more than a small page's whole view, but
  4 % of a grid page's (131–137 ms).
- The find's p90 of 25 ms on Playwright is the first action after opening a page (the query waits for the page);
  later finds take 3–5 ms.
- The prototype changed no test result: 56 tests, 0 failures, on every run.

## What went wrong or looked noisy

- **Re-keying when the Testing Tool scrolls.** Playwright's column read (`COLUMN_IN_PAGE`) scrolls a lazy grid
  through all its rows; Flow passivates the keys that leave its range and gives the rows new keys when they come
  back. 50 rows in 1 action read as `+50, -50`. Pairing on (index, equal readable cells) fixed every case here, but
  it can't tell a re-keyed row from a replaced row with equal texts, and it would miss a re-keyed row whose text also
  changed (that reads as `-` plus `+`). On Browserless the column read fetches from the data provider directly and
  nothing was re-keyed.
- **Lazy loading: "loaded" differs per tool, and entering rows are blind.** Browserless's active range is the first
  page (50 rows) and never moves, since no client asks for another range; Playwright's cache follows the scroll
  position. So the same step reads different rows, and View Diffs would differ between tools. The range rule worked
  for its own job (on the large grid, 50 rows left and 100 entered, none printed as `-`/`+`), but a row that enters
  the range is compared with nothing, so `Person 250` being selected is never printed. When the total changes too
  (filter), the rule can't apply, so `-49` counts rows that were really filtered out, mixed with loaded-range churn.
- **Sorting** moves rows; the prototype prints nothing for it, only counts (7 moved rows in 4 actions). Summary-only
  prints nothing either. A sort would need its own grid line (`~ grid "roles": sorted by Role descending`), from the
  header, not the rows.
- **Renderers and component columns.** Unreadable cells were skipped, not compared: on Browserless 76 (LitRenderer
  columns: the pencil, the cards); on Playwright 798, nearly all the users grid's `Actions` button column in cached
  but unrendered rows (only about 12 of 50 cached rows are rendered). A change inside a component column of an
  unrendered row, or in any LitRenderer column on Browserless, would go unseen. The prototype reads a component
  column's text on Browserless through `GridTester.getCellText`, one call per row; that is most of Browserless's
  read time on the users page.
- **Rows without a good name.** The label is the first readable cell: `Done` (the task grid's button column), `Editor`
  (the roles grid's first column is Role, the person is in a column without a header). Every row had some label;
  none fell back to `key <k>`. Grid names: the people grid has no test id, label or id, so it is `#1`.
- **Tool differences in what changed.** A double-click on Playwright first toggles details twice through two clicks
  (excerpt 7); Browserless only fires the double-click event. The row lines show that difference honestly, which
  makes the two tools' View Diffs differ.
- **Tree grid:** the demo has none; the Playwright script walks `itemCaches` (child rows get index -1, so the range
  rule never drops them), Browserless reads only the flat active keys. Untested.
- **Cells with components:** the users grid's details (Reset password button) and buttons in cells are read as text
  only; a component's own state (enabled, value) inside a cell isn't a row change here.

## Were keys stable?

Yes, for all actions except one: selection, details, `refreshItem` after save (`Alan Turing` kept its key and printed
as `~`), in-memory sort (same keys, new indexes) and `refreshAll` after the filter (User 11 kept its key: `+10`, not
`+11`). The exception is the Testing Tool's own scrolling of a lazy grid on Playwright, which re-keyed all 50 loaded
rows; the pairing rule hid it.

## Recommendation (the prototype author's own, for the human to judge)

Go **row-level, capped, with the summary as the fallback**, not summary-only:

- In these tests, grid actions edit and select rows; they rarely change the count. Summary-only would have printed
  one line in 117 actions and missed every save. A View Diff that can't show `Name "Alan Turing" → "Alan M. Turing"`
  is weakest exactly where an unchecked View Change matters.
- The cost is affordable if the rows are read in the round trip the Findable View already makes (one script per
  page on browsers): about 8 ms on Playwright and 2–5 ms on Browserless on top of a view that costs 100+ ms on the same
  pages. One script per grid (60–100 ms) is not.
- Ship it with: the rekey pairing; the range rule; row state (selected, details) as `~` lines; a label rule better
  than "first cell" (the first value column with a header, or the column the test's lookup used); a separate sort
  line; and text that says a View Diff only covers loaded rows (and that a row coming into view isn't compared).
- Accept that the two tools will print different row lines for lazy grids, or narrow both to the rows that are
  rendered or that the test touched. That question, and whether selection belongs to the row or to the grid, are
  for the human.
