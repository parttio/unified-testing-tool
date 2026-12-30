package com.vaadin.testing.unified.internal.console;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.Scope;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.component.UnifiedGenericComponent;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedGrid.UnifiedGridRow;
import com.vaadin.testing.unified.internal.ItemsView;
import com.vaadin.testing.unified.internal.grid.GridSupport;
import com.vaadin.testing.unified.spi.GridAccess;
import com.vaadin.testing.unified.component.UnifiedTemplate;
import com.vaadin.testing.unified.internal.FindableView;
import com.vaadin.testing.unified.internal.LazyElement;
import com.vaadin.testing.unified.internal.LookupFailures;
import com.vaadin.testing.unified.internal.TestRun;
import com.vaadin.testing.unified.internal.UnifiedPageImpl;
import com.vaadin.testing.unified.internal.Wrappers;
import com.vaadin.testing.unified.internal.console.LookupParser.Call;
import com.vaadin.testing.unified.internal.console.LookupParser.ClassName;
import com.vaadin.testing.unified.internal.failures.NearMisses;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.TypeVariable;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * The Unified Console's {@code find} (ADR 0026): runs the Java lookup the Findable View prints on the held page as
 * it is now, and answers with its matches, each as the Findable View lists it, or on none with {@code didYouMean}:
 * its Near Misses as lookups in the same form.
 * <p>
 * The lookup is read by {@link LookupParser} and called through reflection: {@code find}, {@code findTemplate} and
 * {@code findComponent} on the page or on a container, and a Wrapper's filters, the methods that return a Wrapper.
 * No action runs, nothing waits (Auto-Wait) and nothing is recorded as a User Step.
 */
public final class Find {
    private Find() {}

    /** The calls that start a lookup in a scope. */
    static final Set<String> FINDS = Set.of("find", "findTemplate", "findComponent");

    /** A lookup the console can't run, in words. */
    static final class NotRunnable extends Exception {
        NotRunnable(String message) {
            super(message, null, false, false);
        }
    }

    /**
     * A lookup in one scope, from its {@code find..(..)} on: its calls, and the Wrapper they made.
     *
     * @param before the calls before it: the scopes it is in
     * @param type the Wrapper type the lookup makes: the class of {@code find(X.class)}, or the Wrapper of
     *        {@code findComponent} and {@code findTemplate}
     */
    record Segment(List<Call> before, List<Call> calls, UnifiedWrapper wrapper, Class<?> type) {
        String scopePrefix() {
            return "page." + (before.isEmpty() ? "" : LookupParser.code(before) + ".");
        }

        String code() {
            return scopePrefix() + LookupParser.code(calls);
        }
    }

    /** The answer to {@code find <lookup>}, one JSON object. */
    public static String answer(UnifiedPage page, String lookup) {
        List<Call> calls;
        try {
            calls = LookupParser.parse(lookup);
        } catch (LookupParser.Unreadable e) {
            return Json.object().with("error", e.getMessage()).toString();
        }
        if (!(page instanceof UnifiedPageImpl held)) {
            return Json.object().with("error", "no page to look in").toString();
        }
        // no Auto-Wait: the page as it is now
        TestRun run = held.run().withTimeout(Duration.ZERO);
        try {
            return run.steps().unrecorded(() -> {
                try {
                    int items = gridItems(calls);
                    if (items > 0) {
                        return gridAnswer(run, segments(run, calls.subList(0, items)),
                                calls.subList(items, calls.size())).toString();
                    }
                    return answer(run, segments(run, calls));
                } catch (NotRunnable e) {
                    return Json.object().with("error", e.getMessage()).toString();
                }
            });
        } catch (RuntimeException | AssertionError e) {
            return Json.object().with("error", "the lookup could not be run: " + oneLine(e)).toString();
        }
    }

    private static String answer(TestRun run, List<Segment> segments) {
        return lookupAnswer(segments).toString();
    }

    /** The calls that start a lookup on a grid's rows or columns, after the grid's own lookup (#808). */
    static final Set<String> GRID_ITEMS = Set.of("row", "column", "columnWithId");

    /** The filters of a row from {@code row()}. */
    static final Set<String> ROW_FILTERS = Set.of("withCellText", "withCellTextContaining", "selected");

    /** The index of the call that starts a lookup on a grid's rows or columns, or -1 when there is none. */
    static int gridItems(List<Call> calls) {
        for (int i = 1; i < calls.size(); i++) {
            if (GRID_ITEMS.contains(calls.get(i).method())) {
                return i;
            }
        }
        return -1;
    }

    /**
     * {@code find} of a grid's row or column (#808): the grid as any lookup, then {@code row(..)} with its filters, or
     * {@code column(..)}: {@code matches} and each row {@code found} as the grid's view lists it, or on none
     * {@code didYouMean}, the grid's texts or headers as lookups, closest first.
     */
    private static Json gridAnswer(TestRun run, List<Segment> gridSegments, List<Call> items) throws NotRunnable {
        Segment last = gridSegments.get(gridSegments.size() - 1);
        if (!(last.wrapper() instanceof UnifiedGrid grid)) {
            throw new NotRunnable(items.get(0).method() + "(..) is no filter of " + simpleName(last.type())
                    + ": find runs lookups only, no actions or reads");
        }
        int grids = Wrappers.lazyElementOf(grid).matchesNow().size();
        if (grids != 1) {
            Json answer = lookupAnswer(gridSegments);
            return grids == 0 ? answer : Json.object().with("matches", 0)
                    .with("scope", last.code() + " finds " + grids + ", not one");
        }
        String prefix = last.code() + ".";
        String whole = prefix + LookupParser.code(items);
        GridAccess access = grid.element().unwrap(GridAccess.class);
        Call first = items.get(0);
        if (!first.method().equals("row")) {
            if (items.size() > 1) {
                throw new NotRunnable(items.get(1).method() + "(..) is no filter of a column: find runs lookups only,"
                        + " no actions or reads");
            }
            return columnAnswer(access, first, prefix, whole);
        }
        UnifiedGridRow row;
        if (first.args().isEmpty()) {
            row = grid.row();
        } else if (first.args().size() == 1 && first.args().get(0) instanceof BigDecimal n) {
            row = grid.row(n.intValue());
        } else {
            throw new NotRunnable("row(..) takes nothing or an index, as in row() or row(2): " + first);
        }
        for (Call call : items.subList(1, items.size())) {
            if (!ROW_FILTERS.contains(call.method())) {
                throw new NotRunnable(call.method() + "(..) is no filter of a row: its filters are "
                        + String.join(", ", new TreeSet<>(ROW_FILTERS)) + "; find runs lookups only, no actions or reads");
            }
            row = (UnifiedGridRow) filter(row, UnifiedGridRow.class, call);
        }
        List<Integer> matching = new ArrayList<>(GridSupport.matchingNow(row));
        if (matching.isEmpty()) {
            return Json.object().with("matches", 0).with("didYouMean", GridSupport.nearMissLookups(row).stream()
                    .map(code -> prefix + code).toList());
        }
        List<String> found = matching.stream().limit(MAX_ROWS_FOUND)
                .map(i -> ItemsView.rowWords(run, access, i) + "   " + (matching.size() == 1 ? whole : prefix + "row(" + i + ")"))
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        if (matching.size() > MAX_ROWS_FOUND) {
            found.add("… " + (matching.size() - MAX_ROWS_FOUND) + " more rows");
        }
        return Json.object().with("matches", matching.size()).with("found", found);
    }

    /** At most this many rows are listed in {@code found}; the rest are counted. */
    static final int MAX_ROWS_FOUND = 20;

    /** {@code column("Name")}, {@code column(2)} or {@code columnWithId("name")} on the grid as it is now. */
    private static Json columnAnswer(GridAccess access, Call call, String prefix, String whole) throws NotRunnable {
        List<String> headers = GridSupport.columnHeaders(access);
        if (call.args().size() != 1) {
            throw new NotRunnable(call.method() + "(..) takes one argument: " + call);
        }
        Object arg = call.args().get(0);
        if (call.method().equals("column") && arg instanceof BigDecimal n) {
            int index = n.intValue();
            return index >= 0 && index < headers.size()
                    ? Json.object().with("matches", 1).with("found", List.of("column at index " + index + " “"
                            + headers.get(index) + "”   " + whole))
                    : Json.object().with("matches", 0).with("didYouMean", List.of())
                            .with("note", "the grid has " + headers.size() + " visible columns, from index 0");
        }
        if (!(arg instanceof String name)) {
            throw new NotRunnable(call.method() + "(..) takes a " + (call.method().equals("column")
                    ? "header text or an index" : "column id") + ": " + call);
        }
        boolean byId = call.method().equals("columnWithId");
        int index = byId ? access.columnIndexOfId(name) : GridSupport.indexOfHeader(headers, name);
        if (index >= 0) {
            return Json.object().with("matches", 1).with("found", List.of("column “" + headers.get(index) + "”   "
                    + whole));
        }
        if (byId) {
            return Json.object().with("matches", 0).with("didYouMean", List.of());
        }
        List<NearMisses.Candidate<String>> candidates = headers.stream()
                .map(h -> new NearMisses.Candidate<>("column", h, false, h)).toList();
        return Json.object().with("matches", 0).with("didYouMean", NearMisses.rank(name, candidates, List.of())
                .shown().stream().map(c -> prefix + "column(" + javaString(c.value()) + ")").toList());
    }

    private static String javaString(String value) {
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    /**
     * What a lookup finds on the page as it is now: {@code matches} and each one {@code found} as the Findable View
     * lists it, or on none the {@code scope} that finds none and {@code didYouMean}.
     */
    static Json lookupAnswer(List<Segment> segments) {
        String whole = segments.get(segments.size() - 1).code();
        for (int i = 0; i < segments.size(); i++) {
            Segment segment = segments.get(i);
            LazyElement element = Wrappers.lazyElementOf(segment.wrapper());
            int count = element.matchesNow().size();
            boolean last = i == segments.size() - 1;
            if (count == 0) {
                // the first part that finds nothing: its Near Misses, with the rest of the lookup after them
                String rest = whole.substring(segment.code().length());
                Json answer = Json.object().with("matches", 0);
                if (!last) {
                    answer.with("scope", segment.code() + " finds none");
                }
                return answer.with("didYouMean", LookupFailures.didYouMean(element).stream()
                        .map(code -> segment.scopePrefix() + code + rest).toList());
            }
            if (!last && count > 1) {
                return Json.object().with("matches", 0)
                        .with("scope", segment.code() + " finds " + count + ", not one");
            }
            if (last) {
                List<String> found = FindableView.linesOf(element, segment.scopePrefix(), whole);
                Json answer = Json.object().with("matches", count).with("found", found);
                if (count > 1) {
                    // several: the Findable View's lookups that single out one of them (#907)
                    List<String> unique = found.stream().filter(line -> line.contains(segment.scopePrefix()))
                            .map(line -> line.substring(line.indexOf(segment.scopePrefix())).strip())
                            .filter(lookup -> !lookup.equals(whole)).distinct().toList();
                    if (!unique.isEmpty()) {
                        answer.with("didYouMean", unique);
                    }
                }
                return answer;
            }
        }
        throw new IllegalStateException("no segment");
    }

    // ---------------------------------------------------------------- running the calls

    /** The lookup's parts, one per scope, each with the Wrapper it makes; nothing is looked up yet. */
    static List<Segment> segments(TestRun run, List<Call> calls) throws NotRunnable {
        if (!FINDS.contains(calls.get(0).method())) {
            throw new NotRunnable("a lookup starts with page.find(..), page.findTemplate(..) or "
                    + "page.findComponent(..), not " + calls.get(0).method() + "(..)");
        }
        List<Segment> segments = new ArrayList<>();
        Object current = new UnifiedPageImpl(run);
        Class<?> type = UnifiedPage.class;
        int start = 0;
        for (int i = 0; i < calls.size(); i++) {
            Call call = calls.get(i);
            if (FINDS.contains(call.method())) {
                if (i > 0) {
                    segments.add(new Segment(calls.subList(0, start), calls.subList(start, i),
                            (UnifiedWrapper) current, type));
                }
                if (!(current instanceof Scope scope)) {
                    throw new NotRunnable(simpleName(type) + " is no container: " + call.method()
                            + "(..) can't be called on it");
                }
                start = i;
                type = classOf(run, call);
                current = find(scope, call, type);
                type = call.method().equals("find") ? type : call.method().equals("findTemplate")
                        ? UnifiedTemplate.class : UnifiedGenericComponent.class;
            } else {
                current = filter(current, type, call);
            }
        }
        segments.add(new Segment(calls.subList(0, start), calls.subList(start, calls.size()),
                (UnifiedWrapper) current, type));
        return segments;
    }

    /** The class named by a {@code find..(X.class)}. */
    private static Class<?> classOf(TestRun run, Call call) throws NotRunnable {
        if (call.args().size() != 1 || !(call.args().get(0) instanceof ClassName name)) {
            throw new NotRunnable(call.method() + "(..) takes one class, as in " + call.method()
                    + "(UnifiedButton.class): " + call);
        }
        if (call.method().equals("find")) {
            Class<?> type = FindableView.wrapperType(run, name.name()).orElse(null);
            if (type == null || !UnifiedWrapper.class.isAssignableFrom(type)) {
                List<String> names = FindableView.wrapperTypes(run).stream().map(Class::getSimpleName).toList();
                throw new NotRunnable("no Wrapper type " + name.name() + closest(name.name(), names)
                        + "; find(..) takes a Wrapper of the Unified API or one the test has used");
            }
            return type;
        }
        Class<?> type = FindableView.componentClass(run, name.name()).orElse(null);
        if (type == null || !Component.class.isAssignableFrom(type)) {
            throw new NotRunnable("no component class " + name.name() + " the test has used or the application "
                    + "declares; give its qualified name, as in " + call.method() + "(com.example.Card.class)");
        }
        return type;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static Object find(Scope scope, Call call, Class<?> type) {
        return switch (call.method()) {
            case "find" -> scope.find((Class) type);
            case "findTemplate" -> scope.findTemplate((Class<? extends Component>) type);
            default -> scope.findComponent((Class<? extends Component>) type);
        };
    }

    /** Calls a filter: a public method of the Wrapper type that returns a Wrapper, with these arguments. */
    private static Object filter(Object wrapper, Class<?> type, Call call) throws NotRunnable {
        List<Method> named = Arrays.stream(type.getMethods())
                .filter(m -> m.getName().equals(call.method()) && !Modifier.isStatic(m.getModifiers())).toList();
        List<Method> filters = named.stream().filter(m -> isFilter(type, m)
                || type == UnifiedGridRow.class && m.getReturnType() == UnifiedGridRow.class).toList();
        if (filters.isEmpty()) {
            if (!named.isEmpty()) {
                throw new NotRunnable(call.method() + "(..) is no filter of " + simpleName(type)
                        + ": find runs lookups only, no actions or reads");
            }
            List<String> names = Arrays.stream(type.getMethods()).filter(m -> isFilter(type, m))
                    .map(Method::getName).distinct().toList();
            throw new NotRunnable(simpleName(type) + " has no filter " + call.method() + closest(call.method(), names)
                    + "; its filters: " + String.join(", ", new TreeSet<>(names)));
        }
        for (Method m : filters.stream().sorted(Comparator.comparing(Method::isVarArgs)).toList()) {
            Object[] args = arguments(m, call.args());
            if (args != null) {
                try {
                    return m.invoke(wrapper, args);
                } catch (InvocationTargetException e) {
                    throw new NotRunnable(call + " failed: " + oneLine(e.getCause()));
                } catch (IllegalAccessException e) {
                    throw new NotRunnable(call + " can't be called: " + oneLine(e));
                }
            }
        }
        throw new NotRunnable(call + " doesn't match " + String.join(" or ", filters.stream()
                .map(Find::signature).distinct().toList()));
    }

    /** A method that narrows the lookup: it returns a Wrapper ({@code SELF} of a filter mixin), and isn't a timeout. */
    static boolean isFilter(Class<?> type, Method m) {
        if (m.getName().equals("withTimeout") || FINDS.contains(m.getName())) {
            return false;
        }
        if (m.getGenericReturnType() instanceof TypeVariable<?> variable) {
            return variable.getGenericDeclaration() instanceof Class<?>; // SELF of CommonFilters<SELF>
        }
        return UnifiedWrapper.class.isAssignableFrom(m.getReturnType()) && m.getReturnType().isAssignableFrom(type);
    }

    /** The arguments converted to the method's parameters; null when they don't fit. */
    static Object[] arguments(Method m, List<Object> given) {
        Class<?>[] params = m.getParameterTypes();
        if (m.isVarArgs()) {
            int fixed = params.length - 1;
            if (given.size() < fixed) {
                return null;
            }
            Object[] args = new Object[params.length];
            for (int i = 0; i < fixed; i++) {
                if ((args[i] = convert(given.get(i), params[i])) == null) {
                    return null;
                }
            }
            Class<?> component = params[fixed].getComponentType();
            Object rest = java.lang.reflect.Array.newInstance(component, given.size() - fixed);
            for (int i = fixed; i < given.size(); i++) {
                Object value = convert(given.get(i), component);
                if (value == null) {
                    return null;
                }
                java.lang.reflect.Array.set(rest, i - fixed, value);
            }
            args[fixed] = rest;
            return args;
        }
        if (given.size() != params.length) {
            return null;
        }
        Object[] args = new Object[params.length];
        for (int i = 0; i < params.length; i++) {
            if ((args[i] = convert(given.get(i), params[i])) == null) {
                return null;
            }
        }
        return args;
    }

    /** A string, number or boolean as this parameter type; null when it doesn't fit. */
    private static Object convert(Object value, Class<?> type) {
        if (value instanceof String s) {
            return type == String.class || type == Object.class || type == CharSequence.class ? s : null;
        }
        if (value instanceof Boolean b) {
            return type == boolean.class || type == Boolean.class || type == Object.class ? b : null;
        }
        if (value instanceof BigDecimal n) {
            try {
                if (type == int.class || type == Integer.class) {
                    return n.intValueExact();
                }
                if (type == long.class || type == Long.class) {
                    return n.longValueExact();
                }
                if (type == double.class || type == Double.class) {
                    return n.doubleValue();
                }
                if (type == Object.class || type == Number.class) {
                    return n.scale() <= 0 ? (Object) n.intValueExact() : (Object) n.doubleValue();
                }
            } catch (ArithmeticException e) {
                return type == Object.class || type == Number.class ? n.doubleValue() : null;
            }
        }
        return null;
    }

    static String signature(Method m) {
        return m.getName() + "(" + String.join(", ", Arrays.stream(m.getParameterTypes())
                .map(p -> p.isArray() ? p.getComponentType().getSimpleName() + "..." : p.getSimpleName()).toList())
                + ")";
    }

    /** {@code ; did you mean UnifiedTextField?}: the one name at the smallest edit distance, if it is close. */
    static String closest(String wanted, List<String> names) {
        int min = names.stream().mapToInt(n -> NearMisses.distance(wanted, n)).min().orElse(Integer.MAX_VALUE);
        List<String> atMin = names.stream().filter(n -> NearMisses.distance(wanted, n) == min).distinct().toList();
        return atMin.size() == 1 && min <= Math.max(2, wanted.length() / 4) ? " (did you mean " + atMin.get(0) + "?)"
                : "";
    }

    private static String simpleName(Class<?> type) {
        return type.getSimpleName();
    }

    static String oneLine(Throwable e) {
        String message = e.getMessage();
        String first = message == null ? "" : message.lines().findFirst().orElse("");
        return e.getClass().getSimpleName() + (first.isEmpty() ? "" : ": " + first);
    }
}
