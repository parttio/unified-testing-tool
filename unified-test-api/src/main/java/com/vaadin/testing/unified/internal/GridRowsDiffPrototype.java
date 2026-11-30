package com.vaadin.testing.unified.internal;

import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.internal.steps.StepRecorder;
import com.vaadin.testing.unified.spi.Filter;
import com.vaadin.testing.unified.spi.GridAccess;
import com.vaadin.testing.unified.spi.PrototypeGridRows;
import com.vaadin.testing.unified.spi.QuerySpec;
import com.vaadin.testing.unified.UnifiedComponent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * PROTOTYPE for #807, throwaway, never for main: row-by-row Grid View Changes.
 * <p>
 * After each passing action User Step (the {@code afterAction} hook of the #797 research harness), reads every grid
 * on the page: the rows the Testing Tool has loaded, keyed by Flow's data key, with their cell texts per column
 * header ({@link GridAccess#prototypeLoadedRows()}: one script per grid on a browser). Diffs them by key against the
 * previous action's read and prints {@code +}, {@code -} and {@code ~} row lines, capped per grid, falling back to the
 * grid's summary beyond the cap. A row that only left (or entered) the loaded range is not printed: its index lies
 * outside the other read's range.
 * <p>
 * On when {@code -Dgridrows.out=<file prefix>} is set (also pass it in {@code argLine}); writes
 * {@code <prefix>.csv} (one line per action) and {@code <prefix>.txt} (the lines, readable). With
 * {@code -Dgridrows.fv=true} it also times one Findable View per action, for comparison on the same machine.
 */
public final class GridRowsDiffPrototype {
    private GridRowsDiffPrototype() {}

    /** At most this many row lines per grid per action; beyond it, the grid's summary. */
    static final int CAP = Integer.getInteger("gridrows.cap", 5);

    private record GridRead(String name, PrototypeGridRows rows) {}

    static void install(TestRun run, StepRecorder steps, TestLifecycle.TestId test) {
        String out = System.getProperty("gridrows.out");
        if (out == null || out.isBlank()) {
            return;
        }
        boolean withView = Boolean.getBoolean("gridrows.fv");
        // gridrows.batch=page: one script for all grids of the page where the tool supports it (Playwright)
        boolean pageBatch = "page".equals(System.getProperty("gridrows.batch"));
        String id = test == null ? "?" : test.className().replaceAll(".*\\.", "") + "#" + test.methodName();
        int[] step = {0};
        Map<String, GridRead> previous = new LinkedHashMap<>();
        String[] previousPath = {null};
        Runnable before = steps.afterAction;
        steps.afterAction = () -> {
            if (before != null) {
                before.run();
            }
            step[0]++;
            try {
                long t0 = System.nanoTime();
                List<UnifiedElement> grids = findGrids(run);
                long tFound = System.nanoTime();
                Map<String, GridRead> current = new LinkedHashMap<>();
                long scriptNs = 0;
                List<String> problems = new ArrayList<>();
                List<PrototypeGridRows> ofPage = null;
                if (pageBatch && !grids.isEmpty()) {
                    try {
                        ofPage = grids.get(0).tryUnwrap(GridAccess.class)
                                .map(GridAccess::prototypeLoadedRowsOfPage).orElse(null);
                    } catch (RuntimeException ex) {
                        problems.add("page batch: " + FailureLine.of(ex));
                    }
                }
                int count = ofPage != null ? ofPage.size() : grids.size();
                for (int i = 0; i < count; i++) {
                    String name = "#" + (i + 1);
                    try {
                        PrototypeGridRows rows;
                        if (ofPage != null) {
                            rows = ofPage.get(i);
                        } else {
                            Optional<GridAccess> access = grids.get(i).tryUnwrap(GridAccess.class);
                            rows = access.isPresent() ? access.get().prototypeLoadedRows() : null;
                        }
                        if (rows != null) {
                            name = rows.name() != null ? rows.name() : name;
                            scriptNs += rows.scriptNanos();
                            String unique = name;
                            for (int n = 2; current.containsKey(unique); n++) {
                                unique = name + " (" + n + ")";
                            }
                            current.put(unique, new GridRead(unique, rows));
                        }
                    } catch (RuntimeException ex) {
                        problems.add(name + ": " + FailureLine.of(ex));
                    }
                }
                long tRead = System.nanoTime();
                String path = safePath(run);
                Diff diff = new Diff();
                boolean samePage = Objects.equals(path, previousPath[0]);
                if (samePage) {
                    for (GridRead now : current.values()) {
                        GridRead was = previous.get(now.name());
                        if (was != null) {
                            diff.grid(was, now);
                        }
                    }
                }
                long tDiff = System.nanoTime();
                long viewNs = -1;
                if (withView) {
                    long tv = System.nanoTime();
                    FindableView.ofPage(run);
                    viewNs = System.nanoTime() - tv;
                }
                int total = current.values().stream().mapToInt(g -> g.rows().total()).sum();
                int read = current.values().stream().mapToInt(g -> g.rows().rows().size()).sum();
                String action = steps.lastActionText == null ? "?" : steps.lastActionText;
                StringBuilder csv = new StringBuilder();
                csv.append(String.join(",", q(run.toolName() + (ofPage != null ? "/page" : "")), q(id), String.valueOf(step[0]), q(action),
                        String.valueOf(grids.size()), String.valueOf(total), String.valueOf(read),
                        ms(tFound - t0), ms(tRead - tFound), ms(scriptNs), ms(tDiff - tRead), ms(tDiff - t0),
                        viewNs < 0 ? "" : ms(viewNs), q(String.join(" | ", diff.lines)),
                        q(String.join(" | ", diff.summaryOnly)), String.valueOf(diff.lines.size()),
                        String.valueOf(diff.added), String.valueOf(diff.removed), String.valueOf(diff.changed),
                        String.valueOf(diff.moved), String.valueOf(diff.leftRange), String.valueOf(diff.enteredRange),
                        String.valueOf(diff.rekeyed), String.valueOf(diff.unreadableCells), String.valueOf(diff.capped),
                        q(samePage ? "" : "page " + previousPath[0] + " -> " + path),
                        q(current.values().stream().map(g -> g.name() + "=" + g.rows().total() + "/"
                                + g.rows().rows().size() + " [" + g.rows().first() + ".." + g.rows().last() + "] "
                                + g.rows().source()).reduce((a, b) -> a + "; " + b).orElse("")),
                        q(String.join("; ", problems))))
                        .append('\n');
                if (step[0] == 1 && !Files.exists(Path.of(out + ".csv"))) {
                    Files.writeString(Path.of(out + ".csv"), "tool,test,step,action,grids,rows_total,rows_read,"
                            + "find_ms,read_ms,script_ms,diff_ms,total_ms,fv_ms,lines,summary_only,line_count,added,"
                            + "removed,changed,moved,left_range,entered_range,rekeyed,unreadable_cells,capped_grids,"
                            + "page_change,grids_read,problems\n", StandardCharsets.UTF_8);
                }
                Files.writeString(Path.of(out + ".csv"), csv, StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND);
                StringBuilder txt = new StringBuilder();
                txt.append(id).append(" #").append(step[0]).append(" ").append(action).append("   [")
                        .append(ms(tDiff - t0)).append(" ms, ").append(grids.size()).append(" grids, ").append(read)
                        .append('/').append(total).append(" rows read]\n");
                for (String line : diff.lines) {
                    txt.append("    ").append(line).append('\n');
                }
                for (String note : diff.notes) {
                    txt.append("    (").append(note).append(")\n");
                }
                for (String p : problems) {
                    txt.append("    !! ").append(p).append('\n');
                }
                Files.writeString(Path.of(out + ".txt"), txt, StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND);
                previous.clear();
                previous.putAll(current);
                previousPath[0] = path;
            } catch (IOException | RuntimeException e) {
                System.err.println("gridrows: " + e);
            }
        };
    }

    // ---------------------------------------------------------------- diff

    static final class Diff {
        final List<String> lines = new ArrayList<>();
        final List<String> summaryOnly = new ArrayList<>();
        final List<String> notes = new ArrayList<>();
        int added, removed, changed, moved, leftRange, enteredRange, rekeyed, unreadableCells, capped;

        void grid(GridRead was, GridRead now) {
            PrototypeGridRows a = was.rows();
            PrototypeGridRows b = now.rows();
            String g = "grid \"" + now.name() + "\"";
            if (a.total() != b.total()) {
                summaryOnly.add("~ " + g + ": " + a.total() + " → " + b.total() + " rows");
            }
            List<String> gridLines = new ArrayList<>();
            if (!a.headers().equals(b.headers())) {
                gridLines.add("~ " + g + ": columns " + String.join(", ", a.headers()) + " → "
                        + String.join(", ", b.headers()));
            }
            Map<String, PrototypeGridRows.Row> before = byKey(a);
            Map<String, PrototypeGridRows.Row> after = byKey(b);
            int plus = 0, minus = 0, tilde = 0, mv = 0;
            List<String> rowLines = new ArrayList<>();
            List<PrototypeGridRows.Row> gone = new ArrayList<>();
            List<PrototypeGridRows.Row> come = new ArrayList<>();
            for (PrototypeGridRows.Row r : b.rows()) {
                PrototypeGridRows.Row old = before.get(r.key());
                if (old == null) {
                    if (outside(r.index(), a) && a.total() == b.total()) {
                        enteredRange++;
                        continue; // was there before, only not loaded
                    }
                    come.add(r);
                    continue;
                }
                if (old.index() != r.index()) {
                    mv++;
                }
                List<String> changes = new ArrayList<>();
                for (int c = 0; c < b.headers().size(); c++) {
                    String h = b.headers().get(c);
                    int oc = !h.isBlank() ? a.headers().indexOf(h)
                            : c < a.headers().size() && a.headers().get(c).isBlank() ? c : -1;
                    if (oc < 0) {
                        continue; // a new column: told by the columns line
                    }
                    String o = old.cells().get(oc);
                    String n = r.cells().get(c);
                    if (o == null || n == null) {
                        if (n == null) {
                            unreadableCells++;
                        }
                        continue;
                    }
                    if (!o.equals(n)) {
                        changes.add(header(b.headers().get(c), c) + " \"" + o + "\" → \"" + n + "\"");
                    }
                }
                if (!Objects.equals(old.state(), r.state())) {
                    changes.add(stateChange(old.state(), r.state()));
                }
                if (!changes.isEmpty()) {
                    tilde++;
                    rowLines.add("~ row \"" + label(old) + "\" in " + g + ": " + String.join("; ", changes));
                }
            }
            for (PrototypeGridRows.Row r : a.rows()) {
                if (after.containsKey(r.key())) {
                    continue;
                }
                if (outside(r.index(), b) && a.total() == b.total()) {
                    leftRange++;
                    continue; // still there, only no longer loaded
                }
                gone.add(r);
            }
            // keys that changed although the row didn't: the same index and cells under a new key (Flow re-keys rows
            // it passivated and sent again, e.g. after the Testing Tool scrolled the grid to read a column). Paired
            // and left out when gridrows.rekey is on (default); counted either way.
            boolean reconcile = !"false".equals(System.getProperty("gridrows.rekey"));
            for (java.util.Iterator<PrototypeGridRows.Row> it = come.iterator(); it.hasNext();) {
                PrototypeGridRows.Row r = it.next();
                PrototypeGridRows.Row same = gone.stream().filter(o -> o.index() == r.index()
                        && sameReadable(o.cells(), r.cells())).findFirst().orElse(null);
                if (same != null) {
                    rekeyed++;
                    if (reconcile) {
                        it.remove();
                        gone.remove(same);
                    }
                }
            }
            for (PrototypeGridRows.Row r : come) {
                plus++;
                rowLines.add("+ row \"" + label(r) + "\" in " + g);
            }
            for (PrototypeGridRows.Row r : gone) {
                minus++;
                rowLines.add("- row \"" + label(r) + "\" in " + g);
            }
            added += plus;
            removed += minus;
            changed += tilde;
            moved += mv;
            if (rowLines.size() > CAP) {
                capped++;
                gridLines.add("~ " + g + ": " + a.total() + " → " + b.total() + " rows (+" + plus + ", -" + minus
                        + ", ~" + tilde + ")");
            } else {
                gridLines.addAll(rowLines);
                // the total changed by more than the loaded rows explain: rows outside the loaded range changed
                if (b.total() - a.total() != plus - minus) {
                    gridLines.add("~ " + g + ": " + a.total() + " → " + b.total() + " rows");
                }
            }
            if (mv > 0 && plus == 0 && minus == 0) {
                notes.add(g + ": " + mv + " rows moved (order changed); not printed");
            }
            lines.addAll(gridLines);
        }

        /** Equal in every cell both reads could read (a component column is read only while rendered). */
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

        /** {@code selected}, {@code not selected; details open}: what turned on or off. */
        private static String stateChange(String was, String now) {
            List<String> a = was == null || was.isBlank() ? List.of() : List.of(was.split(", "));
            List<String> b = now == null || now.isBlank() ? List.of() : List.of(now.split(", "));
            List<String> parts = new ArrayList<>();
            for (String s : b) {
                if (!a.contains(s)) {
                    parts.add(s);
                }
            }
            for (String s : a) {
                if (!b.contains(s)) {
                    parts.add(s.equals("details open") ? "details closed" : "not " + s);
                }
            }
            return String.join("; ", parts);
        }

        private static String header(String header, int index) {
            return header == null || header.isBlank() ? "column " + (index + 1) : header;
        }

        private static boolean outside(int index, PrototypeGridRows range) {
            if (index < 0) {
                return false; // a tree grid's child row: no flat index known
            }
            return range.first() < 0 || index < range.first() || index > range.last();
        }

        private static Map<String, PrototypeGridRows.Row> byKey(PrototypeGridRows rows) {
            Map<String, PrototypeGridRows.Row> map = new HashMap<>();
            for (PrototypeGridRows.Row r : rows.rows()) {
                map.put(r.key(), r);
            }
            return map;
        }

        /** The row's first readable, non-blank cell, or its key when none is. */
        private static String label(PrototypeGridRows.Row r) {
            for (String c : r.cells()) {
                if (c != null && !c.isBlank()) {
                    return c.replaceAll("\\s+", " ");
                }
            }
            return "key " + r.key();
        }
    }

    // ---------------------------------------------------------------- helpers

    private static List<UnifiedElement> findGrids(TestRun run) {
        UnifiedComponent annotation = UnifiedGrid.class.getAnnotation(UnifiedComponent.class);
        String tag = Wrappers.tagOf(annotation.value(), annotation.tag());
        List<Filter> selector = Wrappers.typeFilters(UnifiedGrid.class, annotation, tag);
        return run.session().find(new QuerySpec(annotation.value(), tag, selector, null, false));
    }

    private static String safePath(TestRun run) {
        try {
            return run.session().currentPath();
        } catch (RuntimeException e) {
            return "?";
        }
    }

    private static String ms(long ns) {
        return String.format(java.util.Locale.ROOT, "%.3f", ns / 1e6);
    }

    private static String q(String s) {
        return "\"" + (s == null ? "" : s.replace("\"", "\"\"").replace("\n", " ")) + "\"";
    }

    private static final class FailureLine {
        static String of(Throwable t) {
            String m = t.getMessage();
            return t.getClass().getSimpleName() + (m == null ? "" : ": " + m.lines().findFirst().orElse(""));
        }
    }
}
