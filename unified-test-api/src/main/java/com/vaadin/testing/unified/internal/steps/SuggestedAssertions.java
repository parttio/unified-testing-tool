package com.vaadin.testing.unified.internal.steps;

import com.vaadin.testing.unified.assertion.UnifiedAssertions;
import com.vaadin.testing.unified.internal.FindableView;
import com.vaadin.testing.unified.internal.FindableView.ViewComponent;
import com.vaadin.testing.unified.spi.GridRows;
import com.vaadin.testing.unified.spi.ElementFacts.Node;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The assertion a View Diff suggests for a View Change no assertion reads (ADR 0027, #831): one call per changed
 * state, with the value as it was seen, on the Findable View's page-level lookup of the component, to be pasted by
 * judgement. A Secret Value is never suggested, and a state with no assertion gets no call.
 * <ul>
 * <li>{@code +}: {@code isOpen()} for a notification or a dialog, {@code exists()} otherwise.</li>
 * <li>{@code -}: {@code isClosed()} for a dialog, {@code doesNotExist()} otherwise, on its lookup before the
 * action.</li>
 * <li>{@code ~}: {@code hasValue(..)}, {@code isDisabled()} / {@code isEnabled()}, {@code isHidden()} /
 * {@code isVisible()}, {@code isInvalid()} / {@code isValid()}, {@code isChecked()} / {@code isNotChecked()},
 * {@code hasSelectedTab(..)}, {@code isOpen()} / {@code isClosed()}, {@code hasRowCount(..)}, ..., on its lookup
 * after the action; for a rename alone, {@code exists()} on the new name.</li>
 * </ul>
 * The lookups come from the views the View Diff compares, which keep what they are made of: no round trip.
 */
final class SuggestedAssertions {

    private SuggestedAssertions() {
    }

    /**
     * The assertion for the change, {@code assertThat(page.find(UnifiedTextField.class).withLabel("Total"))
     * .hasValue("15")}; null when there is none to suggest: no lookup singles the component out, or none of its
     * changed states has an assertion.
     *
     * @param before the view before the action, masked, where a vanished component is looked up
     * @param after the view after it, masked, where any other is
     * @param mask the test's secrets
     */
    static String of(ViewDiff.ViewChange change, ViewDiff.View before, ViewDiff.View after,
            UnaryOperator<String> mask) {
        if (change.container() != null) {
            return null; // a container a User Step named is no component of the view, with no lookup kept (#1162)
        }
        if (change.kind().equals("row")) {
            return row(change, before, after, mask);
        }
        ViewDiff.View view = change.change() == ViewDiff.Change.VANISHED ? before : after;
        ViewComponent c = view == null ? null : component(change, view);
        if (c == null || c.lookup() == null) {
            return null;
        }
        Class<?> asserts = assertType(c.lookup().type());
        String lookup = asserts == null ? null : lookup(c, view, mask, new HashSet<>());
        if (lookup == null) {
            return null;
        }
        List<String> calls = switch (change.change()) {
            case APPEARED -> List.of(opens(asserts) ? "isOpen()" : "exists()");
            case VANISHED -> List.of(dialog(asserts) ? "isClosed()" : "doesNotExist()");
            case CHANGED -> changed(asserts, change, c, mask);
        };
        List<String> statements = new ArrayList<>();
        if (!calls.isEmpty()) {
            statements.add("assertThat(" + lookup + ")." + String.join(".", calls));
        }
        if (change.change() == ViewDiff.Change.CHANGED && c.grid() != null) {
            statements.addAll(grid(change, c.grid(), lookup, mask));
        }
        return statements.isEmpty() ? null : String.join("; ", statements);
    }

    // ---------------------------------------------------------------- grids (#828)

    /** At most this many selected rows get an {@code isSelected()} each; more, their count. */
    private static final int SELECTED = 3;

    /**
     * A grid line's assertions on its rows and columns: {@code isSelected()} on each selected row, or that no row
     * is selected; the sort direction of each sorted column.
     */
    private static List<String> grid(ViewDiff.ViewChange change, FindableView.ViewGrid grid, String lookup,
            UnaryOperator<String> mask) {
        List<String> statements = new ArrayList<>();
        for (ViewDiff.StateChange state : change.states()) {
            if (state.state().equals("selection")) {
                List<GridRows.Row> selected = grid.rows().rows().stream().filter(GridRows.Row::selected).toList();
                if (selected.isEmpty()) {
                    statements.add("assertThat(" + lookup + ".row().selected()).doesNotExist()");
                } else if (selected.size() > SELECTED) {
                    statements.add("assertThat(" + lookup + ".row().selected()).hasCount(" + selected.size() + ")");
                } else {
                    for (GridRows.Row row : selected) {
                        String rowLookup = GridRowsDiff.rowLookup(grid, row, mask);
                        if (rowLookup != null) {
                            statements.add("assertThat(" + lookup + rowLookup + ").isSelected()");
                        }
                    }
                }
            } else if (state.state().equals("sort")) {
                for (GridRows.Sort sort : grid.rows().sortOrder()) {
                    if (sort.direction() == null || sort.column() < 0 || sort.column() >= grid.headers().size()) {
                        continue;
                    }
                    String header = grid.headers().get(sort.column());
                    String column = header == null || header.isBlank() ? String.valueOf(sort.column())
                            : secret(header, mask) ? null : javaString(header);
                    if (column != null) {
                        statements.add("assertThat(" + lookup + ".column(" + column + "))."
                                + (sort.direction() == com.vaadin.flow.data.provider.SortDirection.ASCENDING
                                        ? "isSortedAscending()" : "isSortedDescending()"));
                    }
                }
            }
        }
        return statements;
    }

    /**
     * A row line's assertion, on the row by what names it after the action (before it, for one that vanished):
     * {@code exists()}, {@code doesNotExist()}, or {@code hasCellText(..)} for each changed cell and
     * {@code hasDetailsOpen()} / {@code hasDetailsClosed()}.
     */
    private static String row(ViewDiff.ViewChange change, ViewDiff.View before, ViewDiff.View after,
            UnaryOperator<String> mask) {
        ViewComponent gridBefore = before == null ? null : component(change, before);
        ViewComponent gridAfter = after == null ? null : component(change, after);
        boolean vanished = change.change() == ViewDiff.Change.VANISHED;
        ViewComponent grid = vanished ? gridBefore : gridAfter;
        if (grid == null || grid.grid() == null || grid.lookup() == null) {
            return null;
        }
        String lookup = lookup(grid, vanished ? before : after, mask, new HashSet<>());
        GridRows.Row row;
        if (change.change() == ViewDiff.Change.CHANGED) {
            GridRows.Row was = gridBefore == null || gridBefore.grid() == null ? null
                    : GridRowsDiff.named(gridBefore.grid(), change.name());
            row = was == null ? null : grid.grid().rows().rows().stream().filter(r -> r.key().equals(was.key()))
                    .findFirst().orElseGet(() -> grid.grid().rows().rows().stream()
                            .filter(r -> r.index() == was.index()).findFirst().orElse(null));
        } else {
            row = GridRowsDiff.named(grid.grid(), change.name());
        }
        String rowLookup = row == null ? null : GridRowsDiff.rowLookup(grid.grid(), row, mask);
        if (lookup == null || rowLookup == null) {
            return null;
        }
        List<String> calls = new ArrayList<>();
        switch (change.change()) {
            case APPEARED -> calls.add("exists()");
            case VANISHED -> calls.add("doesNotExist()");
            case CHANGED -> {
                for (ViewDiff.StateChange state : change.states()) {
                    if (state.state().equals("details")) {
                        calls.add(state.to().equals("open") ? "hasDetailsOpen()" : "hasDetailsClosed()");
                    } else if (!state.state().startsWith("column at index ") && quoted(state.to()) != null
                            && !secret(quoted(state.to()), mask) && !secret(state.state(), mask)) {
                        calls.add("hasCellText(" + javaString(state.state()) + ", " + javaString(quoted(state.to()))
                                + ")");
                    }
                }
            }
        }
        return calls.isEmpty() ? null : "assertThat(" + lookup + rowLookup + ")." + String.join(".", calls);
    }

    /** The component the change is of: by its key, else by its kind and name. */
    private static ViewComponent component(ViewDiff.ViewChange change, ViewDiff.View view) {
        for (ViewComponent c : view.components()) {
            if (change.key() != null ? change.key().equals(c.key())
                    : c.key() == null && c.kind().equals(change.kind()) && Objects.equals(c.name(), change.name())) {
                return c;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- the lookup

    /**
     * The page-level lookup the Findable View prints for the component; for one nothing of its own singles out, the
     * lookup through the nearest container that has one, when no other component of its type there has its best
     * filter's value. Null when neither singles it out.
     */
    private static String lookup(ViewComponent c, ViewDiff.View view, UnaryOperator<String> mask, Set<Node> seen) {
        String code = c.lookup() == null ? null : c.lookup().code(mask);
        if (code != null || c.lookup() == null || c.container() == null || !seen.add(c.container())) {
            return code;
        }
        ViewComponent container = view.components().stream().filter(o -> c.container().equals(o.key())).findFirst()
                .orElse(null);
        String inner = c.lookup().inner(mask);
        if (container == null || inner == null) {
            return null;
        }
        long alike = view.components().stream().filter(o -> o.lookup() != null
                && o.lookup().ofType() == c.lookup().ofType() && inside(o, container.key(), view)
                && inner.equals(o.lookup().inner(mask))).count();
        String outer = alike == 1 ? lookup(container, view, mask, seen) : null;
        return outer == null ? null : outer + "." + inner;
    }

    /** Whether the component is inside the container with this key, however deep. */
    private static boolean inside(ViewComponent c, Node container, ViewDiff.View view) {
        Set<Node> seen = new HashSet<>();
        for (Node up = c.container(); up != null && seen.add(up);) {
            if (up.equals(container)) {
                return true;
            }
            Node at = up;
            up = view.components().stream().filter(o -> at.equals(o.key())).map(ViewComponent::container)
                    .filter(Objects::nonNull).findFirst().orElse(null);
        }
        return false;
    }

    // ---------------------------------------------------------------- the calls

    /** One call for each changed state that has an assertion; {@code exists()} for a rename alone. */
    private static List<String> changed(Class<?> asserts, ViewDiff.ViewChange change, ViewComponent c,
            UnaryOperator<String> mask) {
        List<String> calls = new ArrayList<>();
        boolean renamed = false;
        for (ViewDiff.StateChange state : change.states()) {
            if (state.state().equals("name")) {
                renamed = true;
                continue;
            }
            String call = call(asserts, state, c, mask);
            if (call != null) {
                calls.add(call);
            }
        }
        if (calls.isEmpty() && renamed) {
            calls.add("exists()");
        }
        return calls;
    }

    /** The call that asserts the changed state as it reads after the action; null when there is none. */
    private static String call(Class<?> asserts, ViewDiff.StateChange state, ViewComponent c,
            UnaryOperator<String> mask) {
        String to = state.to();
        return switch (state.state()) {
            case "value" -> value(asserts, c.value() == null ? "" : c.value(), mask);
            case "disabled" -> plain(asserts, to.equals("disabled") ? "isDisabled" : "isEnabled");
            case "hidden" -> plain(asserts, to.equals("hidden") ? "isHidden" : "isVisible");
            case "checked" -> plain(asserts, to.equals("checked") ? "isChecked" : "isNotChecked");
            case "invalid" -> plain(asserts, to.startsWith("invalid") ? "isInvalid" : "isValid");
            case "required" -> to.equals("required") ? plain(asserts, "isRequired") : null;
            case "opened" -> plain(asserts, to.equals("opened") ? "isOpen" : "isClosed");
            case "collapsed" -> plain(asserts, to.equals("collapsed") ? "isCollapsed" : "isExpanded");
            case "current" -> plain(asserts, to.equals("current") ? "isCurrent" : "isNotCurrent");
            case "drawer closed" -> plain(asserts, to.equals("drawer closed") ? "isDrawerClosed" : "isDrawerOpened");
            case "focused" -> to.equals("focused") ? plain(asserts, "hasFocus") : null; // #1170
            case "selected tab" -> quoted(to) == null || secret(quoted(to), mask) ? null
                    : withString(asserts, "hasSelectedTab", quoted(to));
            case "rows" -> count(asserts, "hasRowCount", state);
            case "messages" -> count(asserts, "hasMessageCount", state);
            default -> null;
        };
    }

    /** {@code isDisabled()}, when the assertion has it; null otherwise. */
    private static String plain(Class<?> asserts, String method) {
        return has(asserts, method) ? method + "()" : null;
    }

    private static String withString(Class<?> asserts, String method, String value) {
        return has(asserts, method, String.class) ? method + "(" + javaString(value) + ")" : null;
    }

    /** A grid's or a message list's summary, {@code 3 rows: Name}: its count, when it changed. */
    private static String count(Class<?> asserts, String method, ViewDiff.StateChange state) {
        Matcher from = SUMMARY.matcher(state.from());
        Matcher to = SUMMARY.matcher(state.to());
        if (!to.matches() || from.matches() && from.group(1).equals(to.group(1))
                || !has(asserts, method, int.class)) {
            return null;
        }
        return method + "(" + to.group(1) + ")";
    }

    private static final Pattern SUMMARY = Pattern.compile("(\\d+) (?:rows?|messages?).*");

    /**
     * {@code hasValue("15")} with the value as it was seen, in the type the assertion takes: a number, a date, the
     * selected items' labels; {@code isEmpty()} for none. Null for a Secret Value, or one that the type doesn't
     * read.
     */
    private static String value(Class<?> asserts, String value, UnaryOperator<String> mask) {
        if (secret(value, mask)) {
            return null; // a Secret Value is never suggested
        }
        if (has(asserts, "hasSelectedItem", String.class)) {
            return value.isEmpty() ? plain(asserts, "hasNoSelectedItem") : withString(asserts, "hasSelectedItem", value);
        }
        if (has(asserts, "hasSelectedItems", String[].class)) {
            return value.isEmpty() ? plain(asserts, "hasNoSelectedItems") : "hasSelectedItems("
                    + String.join(", ", Arrays.stream(value.split(", ")).map(SuggestedAssertions::javaString).toList())
                    + ")";
        }
        if (value.isEmpty() && has(asserts, "isEmpty")) {
            return "isEmpty()";
        }
        if (has(asserts, "hasValue", String.class)) {
            return withString(asserts, "hasValue", value);
        }
        if (has(asserts, "hasValue", int.class)) {
            return parses(() -> Integer.parseInt(value)) ? "hasValue(" + value + ")" : null;
        }
        if (has(asserts, "hasValue", double.class)) {
            return value.matches("-?\\d+(\\.\\d+)?") ? "hasValue(" + value + ")" : null;
        }
        if (has(asserts, "hasValue", java.math.BigDecimal.class)) {
            return parses(() -> new java.math.BigDecimal(value))
                    ? "hasValue(new java.math.BigDecimal(" + javaString(value) + "))" : null;
        }
        if (has(asserts, "hasValue", java.time.LocalDate.class)) {
            return parses(() -> java.time.LocalDate.parse(value))
                    ? "hasValue(java.time.LocalDate.parse(" + javaString(value) + "))" : null;
        }
        if (has(asserts, "hasValue", java.time.LocalDateTime.class)) {
            return parses(() -> java.time.LocalDateTime.parse(value))
                    ? "hasValue(java.time.LocalDateTime.parse(" + javaString(value) + "))" : null;
        }
        return null;
    }

    private static boolean parses(Runnable parse) {
        try {
            parse.run();
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** Whether the value is, or holds, one of the test's secrets. */
    private static boolean secret(String value, UnaryOperator<String> mask) {
        return value.contains(Phrase.MASK) || !value.equals(mask.apply(value));
    }

    /** {@code “Users”} → {@code Users}; null for a value that isn't quoted, such as {@code none}. */
    private static String quoted(String value) {
        return value.length() >= 2 && value.startsWith("“") && value.endsWith("”")
                ? value.substring(1, value.length() - 1) : null;
    }

    // ---------------------------------------------------------------- the assertion API

    /** The assertion class {@code assertThat(..)} returns for this Wrapper type: the most specific overload's. */
    private static Class<?> assertType(Class<?> wrapper) {
        Method best = null;
        for (Method m : UnifiedAssertions.class.getMethods()) {
            if (m.getName().equals("assertThat") && m.getParameterCount() == 1
                    && m.getParameterTypes()[0].isAssignableFrom(wrapper)
                    && (best == null || best.getParameterTypes()[0].isAssignableFrom(m.getParameterTypes()[0]))) {
                best = m;
            }
        }
        return best == null ? null : best.getReturnType();
    }

    /** A notification or a dialog, which a user sees open: what appears is asserted with {@code isOpen()}. */
    private static boolean opens(Class<?> asserts) {
        return dialog(asserts) || UnifiedAssertions.NotificationAssert.class.isAssignableFrom(asserts);
    }

    private static boolean dialog(Class<?> asserts) {
        return UnifiedAssertions.OverlayDialogAssert.class.isAssignableFrom(asserts)
                || UnifiedAssertions.LoginAssert.class.isAssignableFrom(asserts);
    }

    private static boolean has(Class<?> asserts, String name, Class<?>... parameters) {
        try {
            asserts.getMethod(name, parameters);
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static String javaString(String value) {
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
}
