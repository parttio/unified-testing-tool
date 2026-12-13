package com.vaadin.testing.unified.internal.steps;

import com.vaadin.testing.unified.internal.FindableView;
import com.vaadin.testing.unified.internal.FindableView.ViewComponent;
import com.vaadin.testing.unified.internal.TestRun;
import com.vaadin.testing.unified.spi.ElementFacts;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The View Diff of one action User Step (ADR 0027, spec 12 "View Diffs"): the View Changes between the view taken
 * just before it and the view taken just before the next action, or when the test method returned. One line per
 * component: {@code +} appeared, {@code -} vanished, {@code ~} changed, with all its changed states.
 *
 * <ul>
 * <li>A component is the same in both views when it has the same key, its Flow state node: a new name is a
 * {@code ~} line, and so is becoming hidden. Components without a key are matched when nothing about them changed,
 * then by kind and name when that is unique in both views.</li>
 * <li>A component that appears or vanishes with the container it is in is counted on the container's line:
 * {@code + dialog “Edit person” (6 components)}.</li>
 * <li>A new path is the only line: {@code ~ path “/people” → “/profile” (14 components)}, the new view not
 * listed.</li>
 * <li>A grid whose loaded rows both views read has a line for each row that appeared, vanished or changed, at
 * most 5, and one grid line each for its columns, sort and selection ({@link GridRowsDiff}, #828).</li>
 * <li>Left out: a notification vanishing, whose timed close can't be told from the application's
 * {@code close()}, and the change the action states itself, such as the value {@code fill … with “Alan”} typed,
 * unless the application altered it, such as the focus {@code focus} put on its component. Focus moving is a View
 * Change only when it is all the action changed, one line, on the component it moved to, {@code ~ combo box
 * “Country”: not focused → focused}: the one it left has none, nor has the component any other action acted on,
 * which a click focuses on one Testing Tool and not another, nor one that appeared (#1170).
 * Reach is not in the views.</li>
 * </ul>
 *
 * @param changes the View Changes, in the order of the view after the action, the vanished ones last; empty when the
 *        action changed nothing a user sees but what it states itself
 * @param statedChanges what the action changed that it states itself, such as the value {@code fill} typed: left
 *        out of {@code changes} and never shown (#830), but the component changed, which ends the reading of its
 *        earlier View Changes (#884)
 * @param notRead a line for each Template a User Step acted in that one of the two views couldn't read, so a
 *        change inside it isn't seen: {@code ? orders panel: not read (2 match)} (#1014). Listed after
 *        the View Changes; no assertion reads it, and an action with one didn't change nothing.
 */
public record ViewDiff(List<ViewChange> changes, List<ViewChange> statedChanges, List<String> notRead) {

    public ViewDiff {
        changes = List.copyOf(changes);
        statedChanges = List.copyOf(statedChanges);
        notRead = List.copyOf(notRead);
    }

    public ViewDiff(List<ViewChange> changes, List<ViewChange> statedChanges) {
        this(changes, statedChanges, List.of());
    }

    /** A View Diff whose action changed nothing it states itself. */
    public ViewDiff(List<ViewChange> changes) {
        this(changes, List.of());
    }

    /** Whether the action changed what it states itself, such as the value {@code fill} typed (#830). */
    public boolean stated() {
        return !statedChanges.isEmpty();
    }

    /**
     * Whether the action changed nothing a user sees, not even what it states itself: its Assertion Status is
     * Changed nothing (ADR 0027), as after a click that missed. A {@code fill} whose only change is the value it
     * typed changed something.
     */
    public boolean changedNothing() {
        return changes.isEmpty() && !stated() && notRead.isEmpty();
    }

    /** Whether it lists nothing: no View Change and no Template it couldn't read, but a change it states itself. */
    public boolean onlyStated() {
        return changes.isEmpty() && stated() && notRead.isEmpty();
    }

    // ---------------------------------------------------------------- shown (#829)

    /**
     * At most this many View Changes are listed under an action in {@code user-steps.txt}, {@code report.html} and
     * the Unified Console's {@code changes}, then {@code … 7 more}.
     */
    public static final int LISTED = 10;

    /** At most this many View Changes of an action are kept in {@code user-steps.json}. */
    public static final int KEPT = 100;

    /** What {@code user-steps.txt} says under an action that changed nothing a user sees. */
    public static final String CHANGED_NOTHING = "(changed nothing)";

    /**
     * The lines listed for an action's View Changes: the first {@value #LISTED} texts, then {@code … 7 more} for the
     * rest; empty when it changed nothing.
     *
     * @param texts the View Changes' texts, in order; may be fewer than {@code total}, as {@code user-steps.json}
     *        keeps at most {@value #KEPT}
     * @param total how many View Changes the action made
     */
    public static List<String> listed(List<String> texts, int total) {
        List<String> lines = new ArrayList<>(texts.subList(0, Math.min(LISTED, texts.size())));
        if (total > lines.size()) {
            lines.add("… " + (total - lines.size()) + " more");
        }
        return lines;
    }

    /**
     * The texts of its View Changes, as {@code user-steps.txt} lists them under the action: {@link #listed}, then
     * each Template it couldn't read.
     */
    public List<String> listed() {
        List<String> lines = new ArrayList<>(listed(changes.stream().map(ViewChange::text).toList(), changes.size()));
        lines.addAll(notRead);
        return lines;
    }

    /** How a Template the views couldn't read is listed: {@code ? orders panel: not read (2 match)}. */
    public static String notRead(String template, String why) {
        return "? " + template + ": not read (" + why + ")";
    }

    /**
     * The page as one cheap view (ADR 0027): its path, and its components as {@link FindableView#batched} reads
     * them, and inside each Template a User Step acted in, its components as {@code describe()} on it lists them
     * (#943).
     *
     * @param path the page's path, without the leading {@code /}; null when it can't be read
     * @param templates the components inside each Template a User Step acted in so far, by the Template's lookup,
     *        outermost first; none in a Template the page doesn't have now. Compared only when both views read the
     *        Template ({@link #comparable}): a view taken before the first step in it didn't.
     * @param notRead each Template a User Step acted in that this view couldn't read, by its lookup, with why:
     *        {@code 2 match} when its lookup matches several and none is the one it found before (#1014)
     * @param containers each plain container a User Step named so far, by its Step Target with its scope,
     *        {@code container (class name “g-answer”) in container (class name “g-live”)}, as this view read it
     *        (#1162); not one whose lookup matched several, nor one that couldn't be read. Compared only when both
     *        views read it ({@link #comparable}).
     */
    public record View(String path, List<ViewComponent> components, Map<String, List<ViewComponent>> templates,
            Map<String, String> notRead, Map<String, Container> containers) {
        public View {
            components = List.copyOf(components);
            Map<String, List<ViewComponent>> copy = new LinkedHashMap<>();
            templates.forEach((k, v) -> copy.put(k, List.copyOf(v)));
            templates = java.util.Collections.unmodifiableMap(copy);
            notRead = java.util.Collections.unmodifiableMap(new LinkedHashMap<>(notRead));
            containers = java.util.Collections.unmodifiableMap(new LinkedHashMap<>(containers));
        }

        /** A view that read no container a User Step named. */
        public View(String path, List<ViewComponent> components, Map<String, List<ViewComponent>> templates,
                Map<String, String> notRead) {
            this(path, components, templates, notRead, Map.of());
        }

        public View(String path, List<ViewComponent> components, Map<String, List<ViewComponent>> templates) {
            this(path, components, templates, Map.of());
        }

        /** A view that read inside no Template. */
        public View(String path, List<ViewComponent> components) {
            this(path, components, Map.of());
        }

        /**
         * The lines for the Templates either view couldn't read, the view after's first: {@link ViewDiff#notRead}.
         * A Template neither view was asked to read is no line.
         */
        static List<String> notRead(View before, View after) {
            Map<String, String> why = new LinkedHashMap<>(after.notRead);
            before.notRead.forEach(why::putIfAbsent);
            return why.entrySet().stream().map(e -> ViewDiff.notRead(e.getKey(), e.getValue())).toList();
        }

        /** The view with what it read inside Templates among its components, after the page's own. */
        public View whole() {
            if (templates.isEmpty()) {
                return this;
            }
            List<ViewComponent> all = new ArrayList<>(components);
            templates.values().forEach(inside -> addNew(all, inside));
            return new View(path, all);
        }

        /**
         * Adds what is inside a Template to the components, but not a component already among them: a Template's
         * light DOM, such as what the view slots into it, is the page's too.
         */
        private static void addNew(List<ViewComponent> components, List<ViewComponent> inside) {
            Set<ElementFacts.Node> keys = new java.util.HashSet<>();
            components.stream().map(ViewComponent::key).filter(Objects::nonNull).forEach(keys::add);
            inside.stream().filter(c -> c.key() == null || !keys.contains(c.key())).forEach(components::add);
        }

        /**
         * The two views as a View Diff compares them: each with what it read inside the Templates both read among its
         * components, so that a Template read by only one, before the first User Step in it, is no change (#943).
         */
        public static List<View> comparable(View before, View after) {
            if (before.templates.isEmpty() && after.templates.isEmpty() && before.containers.isEmpty()
                    && after.containers.isEmpty()) {
                return List.of(before, after);
            }
            // a container is compared when both views read it: a view before the first step that named it didn't
            Map<String, Container> namedBefore = new LinkedHashMap<>();
            Map<String, Container> namedAfter = new LinkedHashMap<>();
            after.containers.forEach((words, read) -> {
                if (before.containers.containsKey(words)) {
                    namedBefore.put(words, before.containers.get(words));
                    namedAfter.put(words, read);
                }
            });
            List<ViewComponent> was = new ArrayList<>(before.components);
            List<ViewComponent> is = new ArrayList<>(after.components);
            after.templates.forEach((template, inside) -> {
                List<ViewComponent> inBefore = before.templates.get(template);
                if (inBefore != null) {
                    addNew(was, inBefore);
                    addNew(is, inside);
                }
            });
            return List.of(new View(before.path, was, Map.of(), before.notRead, namedBefore),
                    new View(after.path, is, Map.of(), after.notRead, namedAfter));
        }

        /**
         * The view with the test's secrets masked as they are now: a view taken before a value was declared
         * secret holds it in clear, and would differ from a later view that masks it.
         */
        public View masked(java.util.function.UnaryOperator<String> mask) {
            Map<String, List<ViewComponent>> inside = new LinkedHashMap<>();
            templates.forEach((k, v) -> inside.put(k, masked(v, mask)));
            Map<String, String> unread = new LinkedHashMap<>();
            notRead.forEach((k, v) -> unread.put(mask.apply(k), v));
            Map<String, Container> named = new LinkedHashMap<>();
            containers.forEach((k, v) -> named.put(mask.apply(k), v.text() == null ? v
                    : new Container(v.kind(), v.found(), v.visible(), mask.apply(v.text()))));
            return new View(path == null ? null : mask.apply(path), masked(components, mask), inside, unread, named);
        }

        private static List<ViewComponent> masked(List<ViewComponent> components,
                java.util.function.UnaryOperator<String> mask) {
            return components.stream()
                    .map(c -> new ViewComponent(c.key(), c.kind(), c.name() == null ? null : mask.apply(c.name()),
                            c.value() == null ? null : mask.apply(c.value()), c.states().stream().map(mask).toList(),
                            c.container(), masked(c.grid(), mask), c.lookup(),
                            c.unnamed() == null ? null : mask.apply(c.unnamed())))
                    .toList();
        }

        /** A grid's headers and loaded cells masked the same way (#828); null stays null. */
        private static FindableView.ViewGrid masked(FindableView.ViewGrid grid,
                java.util.function.UnaryOperator<String> mask) {
            if (grid == null) {
                return null;
            }
            com.vaadin.testing.unified.spi.GridRows rows = grid.rows() == null ? null
                    : new com.vaadin.testing.unified.spi.GridRows(grid.rows().rows().stream()
                            .map(r -> new com.vaadin.testing.unified.spi.GridRows.Row(r.key(), r.index(),
                                    maskedCells(r.cells(), mask), r.selected(), r.detailsOpen()))
                            .toList(), grid.rows().sortOrder());
            return new FindableView.ViewGrid(grid.testId(), grid.total(),
                    grid.headers().stream().map(h -> h == null ? null : mask.apply(h)).toList(), rows);
        }

        private static List<String> maskedCells(List<String> cells, java.util.function.UnaryOperator<String> mask) {
            List<String> out = new ArrayList<>(cells.size());
            for (String cell : cells) {
                out.add(cell == null ? null : mask.apply(cell));
            }
            return out;
        }

        /**
         * The view of the run's page now, as {@link FindableView#view} reads it: in a browser, its path and its
         * batched view in one call (#880). Reads only.
         */
        public static View of(TestRun run) {
            return FindableView.view(run);
        }
    }

    /** The views of a test's windows: each the view of its own page, read as {@link View#of} reads it. */
    public static StepRecorder.Viewer viewer(TestRun run) {
        return (window, session) -> View.of(new TestRun(run.tool(), session, run.timeout(), run.steps(), window,
                false, run.viewport()));
    }

    /** What happened to a component. */
    public enum Change {
        APPEARED("+"), VANISHED("-"), CHANGED("~");

        private final String sign;

        Change(String sign) {
            this.sign = sign;
        }

        /** {@code +}, {@code -} or {@code ~}. */
        public String sign() {
            return sign;
        }
    }

    /**
     * One changed state of a component.
     *
     * @param state what changed: {@code name}, {@code value}, {@code path}, {@code rows}, {@code messages},
     *        {@code selected tab}, or a state the Findable View prints, such as {@code disabled}, {@code hidden},
     *        {@code invalid}; a grid's {@code columns}, {@code sort} or {@code selection}; a grid row's
     *        {@code details}, or a cell by its column header, {@code Name}
     * @param from how it read before: {@code enabled}, a value {@code “Alan”}
     * @param to how it reads after: {@code disabled}, {@code “Alan M.”}
     */
    public record StateChange(String state, String from, String to) {
    }

    /**
     * A plain container a User Step named, as one view read it (#1162): a {@code div}, {@code p} or other plain HTML
     * element the Findable View doesn't list, read for the text a user sees in it, as {@code innerText} has it, so that an action whose only
     * effect is text appearing, changing or showing in it is a View Change.
     *
     * @param kind its kind, as its Step Target says it: {@code container}, {@code div}
     * @param found whether its lookup found it
     * @param visible whether it is shown
     * @param text the text a user sees in it, whitespace collapsed; null when it isn't found or shown
     */
    public record Container(String kind, boolean found, boolean visible, String text) {

        /** Its lookup found nothing. */
        public static Container absent(String kind) {
            return new Container(kind, false, false, null);
        }

        /** Found, but hidden: its text isn't read. */
        public static Container hidden(String kind) {
            return new Container(kind, true, false, null);
        }

        /** Shown, with this text. */
        public static Container shown(String kind, String text) {
            return new Container(kind, true, true, text);
        }
    }

    /**
     * One View Change.
     *
     * @param change appeared, vanished or changed
     * @param key the component's Flow state node, which an assertion's Step Target is matched with (#830); null for
     *        a new path, or a component without one; a grid row's is its grid's
     * @param kind the component's kind, {@code button}, {@code path} for a new path, or {@code row} for a grid row
     * @param name its name before the action (after, for one that appeared); null without one. A grid row's is
     *        how User Steps name it after {@code row}: {@code where Name is “Alan Turing”}, {@code at index 2}
     * @param states the changed states of a changed component, the new path; empty for one that appeared or vanished
     * @param contents the components that appeared or vanished in it, a container; for a new path, the new view's
     *        components; 0 otherwise
     * @param text the line: {@code ~ button “Save”: enabled → disabled}
     * @param container for a plain container a User Step named (#1162), its Step Target with its scope, which an
     *        assertion's Step Target is matched with: the same, or one inside it; null for anything else
     */
    public record ViewChange(Change change, ElementFacts.Node key, String kind, String name,
            List<StateChange> states, int contents, String text, String container) {
        public ViewChange {
            states = List.copyOf(states);
        }

        /** A View Change of a component of the view, not of a container a User Step named. */
        public ViewChange(Change change, ElementFacts.Node key, String kind, String name, List<StateChange> states,
                int contents, String text) {
            this(change, key, kind, name, states, contents, text, null);
        }
    }

    // ---------------------------------------------------------------- comparing

    /**
     * The View Diff of {@code action} from the view before it to the view before the next action.
     *
     * @param action the action's User Step in words, whose stated change is left out; null for none
     */
    public static ViewDiff between(View before, View after, Phrase action) {
        return between(before, after, action, java.util.function.UnaryOperator.identity());
    }

    /**
     * The View Diff of {@code action}, each view masked with the test's secrets as they are now, so a value declared
     * secret between the two views is no change, and a secret value the action typed is the change it states.
     *
     * @param mask the test's secrets now ({@link StepRecorder#mask})
     */
    public static ViewDiff between(View before, View after, Phrase action,
            java.util.function.UnaryOperator<String> mask) {
        List<String> notRead = View.notRead(before, after);
        List<View> both = View.comparable(before, after);
        before = both.get(0).masked(mask);
        after = both.get(1).masked(mask);
        if (before.path() != null && after.path() != null && !before.path().equals(after.path())) {
            String from = "/" + before.path();
            String to = "/" + after.path();
            int count = after.components().size();
            return new ViewDiff(List.of(new ViewChange(Change.CHANGED, null, "path", null,
                    List.of(new StateChange("path", from, to)), count,
                    "~ path " + quote(from) + " → " + quote(to) + " (" + components(count) + ")")));
        }
        Map<ViewComponent, ViewComponent> pairs = pair(before.components(), after.components());
        Set<ViewComponent> paired = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
        paired.addAll(pairs.values());
        List<ViewComponent> appeared = after.components().stream().filter(c -> !pairs.containsKey(c)).toList();
        List<ViewComponent> vanished = before.components().stream().filter(c -> !paired.contains(c)).toList();

        // focus is a View Change only when it is all the action changed (#1170): a browser moves it on its own as
        // a dialog opens or closes or a grid's row is clicked, and Browserless doesn't
        List<ViewChange> stated = new ArrayList<>();
        List<ViewChange> changes = changes(before, after, pairs, appeared, vanished, action, mask, stated, false);
        if (changes.isEmpty()) {
            stated.clear();
            changes = changes(before, after, pairs, appeared, vanished, action, mask, stated, true);
        }
        return new ViewDiff(changes, stated, notRead);
    }

    /**
     * The View Changes from {@code before} to {@code after}, with the changes the action states added to
     * {@code stated}; with where focus moved only when {@code focus}. Focus a {@code focus} put on its component is
     * stated either way.
     */
    private static List<ViewChange> changes(View before, View after, Map<ViewComponent, ViewComponent> pairs,
            List<ViewComponent> appeared, List<ViewComponent> vanished, Phrase action,
            java.util.function.UnaryOperator<String> mask, List<ViewChange> stated, boolean focus) {
        List<ViewChange> changes = new ArrayList<>();
        Map<ViewComponent, Integer> inAppeared = contents(appeared, after.components());
        for (ViewComponent c : after.components()) {
            ViewComponent was = pairs.get(c);
            if (was != null) {
                changes.addAll(changed(was, c, action, mask, stated, focus));
            } else if (inAppeared.containsKey(c)) {
                changes.add(appearedOrVanished(Change.APPEARED, c, inAppeared.get(c)));
            }
        }
        Map<ViewComponent, Integer> inVanished = contents(vanished, before.components());
        for (ViewComponent c : before.components()) {
            // a notification's timed close can't be told from the application's close(): never a View Change
            if (inVanished.containsKey(c) && !c.kind().equals("notification")) {
                changes.add(appearedOrVanished(Change.VANISHED, c, inVanished.get(c)));
            }
        }
        changes.addAll(containerChanges(before.containers(), after.containers()));
        return changes;
    }

    // ---------------------------------------------------------------- containers a User Step named (#1162)

    /** The changes of the containers a User Step named that both views read, in the order the view after read them. */
    private static List<ViewChange> containerChanges(Map<String, Container> before, Map<String, Container> after) {
        List<ViewChange> changes = new ArrayList<>();
        after.forEach((words, is) -> {
            Container was = before.get(words);
            ViewChange change = was == null ? null : containerChange(words, was, is);
            if (change != null) {
                changes.add(change);
            }
        });
        return changes;
    }

    /**
     * How a container a User Step named changed: {@code + container (class name “g-answer”): text “Card declined”},
     * {@code - …}, {@code ~ …: visible → hidden}, {@code ~ …: text adds “Card declined”}; null when it didn't.
     */
    private static ViewChange containerChange(String words, Container was, Container is) {
        if (!was.found() && !is.found()) {
            return null;
        }
        if (!was.found() || !is.found()) {
            Change change = is.found() ? Change.APPEARED : Change.VANISHED;
            String text = change.sign() + " " + words
                    + (change == Change.APPEARED && is.visible() && !is.text().isEmpty()
                            ? ": text " + quote(Phrase.cut(is.text()))
                            : change == Change.APPEARED && !is.visible() ? " (hidden)" : "");
            return new ViewChange(change, null, is.found() ? is.kind() : was.kind(), null, List.of(), 0, text, words);
        }
        StateChange state;
        if (was.visible() != is.visible()) {
            state = new StateChange("hidden", was.visible() ? "visible" : "hidden", is.visible() ? "visible" : "hidden");
        } else if (is.visible() && !Objects.equals(was.text(), is.text())) {
            state = textChange(was.text(), is.text());
        } else {
            return null;
        }
        String part = state.state().equals("text") ? textPart(state) : state.from() + " → " + state.to();
        return new ViewChange(Change.CHANGED, null, is.kind(), null, List.of(state), 0,
                "~ " + words + ": " + part, words);
    }

    /**
     * The words of a container's text that changed, without what both texts start and end with, whole words only,
     * each quoted and cut: from {@code “3”} to {@code “13”}; {@code “”} for none.
     */
    static StateChange textChange(String from, String to) {
        int start = 0;
        int max = Math.min(from.length(), to.length());
        while (start < max && from.charAt(start) == to.charAt(start)) {
            start++;
        }
        while (start > 0 && !(Character.isWhitespace(from.charAt(start - 1))
                || wordEnds(from, start) && wordEnds(to, start))) {
            start--;
        }
        int end = 0;
        int maxEnd = Math.min(from.length(), to.length()) - start;
        while (end < maxEnd && from.charAt(from.length() - 1 - end) == to.charAt(to.length() - 1 - end)) {
            end++;
        }
        while (end > 0 && !(Character.isWhitespace(from.charAt(from.length() - end))
                || wordStarts(from, from.length() - end) && wordStarts(to, to.length() - end))) {
            end--;
        }
        String lost = from.substring(start, from.length() - end).strip();
        String added = to.substring(start, to.length() - end).strip();
        return new StateChange("text", quote(Phrase.cut(lost)), quote(Phrase.cut(added)));
    }

    /** {@code text adds “Card declined”}, {@code text loses “…”}, {@code text “3” → “13”}. */
    private static String textPart(StateChange text) {
        String none = quote("");
        return text.from().equals(none) ? "text adds " + text.to()
                : text.to().equals(none) ? "text loses " + text.from()
                : "text " + text.from() + " → " + text.to();
    }

    /** Whether a word ends just before {@code at}: the text ends there, or a space follows. */
    private static boolean wordEnds(String text, int at) {
        return at == text.length() || Character.isWhitespace(text.charAt(at));
    }

    /** Whether a word starts at {@code at}: the text starts there, or a space precedes it. */
    private static boolean wordStarts(String text, int at) {
        return at == 0 || Character.isWhitespace(text.charAt(at - 1));
    }

    /**
     * Each component of {@code after} with its component in {@code before}: the same key; without keys, the same
     * line, then the same kind and name when only one component on each side has them.
     */
    private static Map<ViewComponent, ViewComponent> pair(List<ViewComponent> before, List<ViewComponent> after) {
        Map<ViewComponent, ViewComponent> pairs = new IdentityHashMap<>();
        Map<ElementFacts.Node, ViewComponent> byKey = new HashMap<>();
        List<ViewComponent> keylessBefore = new ArrayList<>();
        for (ViewComponent c : before) {
            if (c.key() == null) {
                keylessBefore.add(c);
            } else {
                byKey.putIfAbsent(c.key(), c);
            }
        }
        List<ViewComponent> keylessAfter = new ArrayList<>();
        for (ViewComponent c : after) {
            ViewComponent was = c.key() == null ? null : byKey.remove(c.key());
            if (was != null) {
                pairs.put(c, was);
            } else if (c.key() == null) {
                keylessAfter.add(c);
            }
        }
        // unchanged first, so that alike components that didn't change are no View Change
        for (var it = keylessAfter.iterator(); it.hasNext();) {
            ViewComponent c = it.next();
            ViewComponent same = keylessBefore.stream().filter(b -> sameLine(b, c)).findFirst().orElse(null);
            if (same != null) {
                pairs.put(c, same);
                keylessBefore.remove(same);
                it.remove();
            }
        }
        for (ViewComponent c : keylessAfter) {
            List<ViewComponent> was = keylessBefore.stream().filter(b -> sameName(b, c)).toList();
            if (was.size() == 1 && keylessAfter.stream().filter(a -> sameName(a, c)).count() == 1) {
                pairs.put(c, was.get(0));
                keylessBefore.remove(was.get(0));
            }
        }
        return pairs;
    }

    private static boolean sameLine(ViewComponent a, ViewComponent b) {
        return sameName(a, b) && Objects.equals(a.value(), b.value()) && a.states().equals(b.states());
    }

    private static boolean sameName(ViewComponent a, ViewComponent b) {
        return a.kind().equals(b.kind()) && Objects.equals(a.name(), b.name());
    }

    /**
     * The components of {@code changed} to list, each with how many others of them are inside it, which are not
     * listed: one inside another that appeared (or vanished) with it is counted on the outermost one's line.
     */
    private static Map<ViewComponent, Integer> contents(List<ViewComponent> changed, List<ViewComponent> view) {
        Map<ElementFacts.Node, ViewComponent> byKey = new HashMap<>();
        view.stream().filter(c -> c.key() != null).forEach(c -> byKey.putIfAbsent(c.key(), c));
        Set<ViewComponent> isChanged = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
        isChanged.addAll(changed);
        Map<ViewComponent, ViewComponent> outermost = new IdentityHashMap<>();
        for (ViewComponent c : changed) {
            Set<ElementFacts.Node> seen = new java.util.HashSet<>();
            for (ViewComponent up = byKey.get(c.container()); up != null && seen.add(up.key());
                    up = byKey.get(up.container())) {
                if (isChanged.contains(up)) {
                    outermost.put(c, up);
                }
            }
        }
        Map<ViewComponent, Integer> listed = new IdentityHashMap<>();
        changed.stream().filter(c -> !outermost.containsKey(c)).forEach(c -> listed.put(c, 0));
        outermost.values().forEach(o -> listed.merge(o, 1, Integer::sum));
        return listed;
    }

    private static ViewChange appearedOrVanished(Change change, ViewComponent c, int contents) {
        StringBuilder text = new StringBuilder(change.sign()).append(' ').append(words(c));
        List<String> parens = new ArrayList<>();
        if (change == Change.APPEARED) {
            if (c.value() != null) {
                text.append(" = ").append(quote(c.value()));
            }
            for (String state : c.states()) {
                if (state.equals("focused")) {
                    continue; // focus on what appeared is part of its appearing (#1170)
                }
                if (summary(state) != null) {
                    text.append(", ").append(state);
                } else {
                    parens.add(state);
                }
            }
        }
        if (contents > 0) {
            parens.add(components(contents));
        }
        if (!parens.isEmpty()) {
            text.append(" (").append(String.join("; ", parens)).append(')');
        }
        return new ViewChange(change, c.key(), c.kind(), c.name(), List.of(), contents, text.toString());
    }

    /**
     * The changed line of a component, without the change {@code action} states itself, which is added to
     * {@code stated} (#830, #884); none when nothing is left. A grid whose rows both views read has its row and grid lines after it, and
     * its own line tells its row count only when they don't (#828).
     */
    private static List<ViewChange> changed(ViewComponent was, ViewComponent is, Phrase action,
            java.util.function.UnaryOperator<String> mask, List<ViewChange> stated, boolean focus) {
        GridRowsDiff.Result rows = was.grid() != null && is.grid() != null ? GridRowsDiff.between(was, is) : null;
        List<StateChange> states = new ArrayList<>();
        if (!Objects.equals(was.name(), is.name())) {
            states.add(new StateChange("name", quoteOrNone(was.name()), quoteOrNone(is.name())));
        }
        Map<String, String> before = states(was);
        Map<String, String> after = states(is);
        if (rows != null) {
            before.remove("rows");
            after.remove("rows");
        }
        List<String> order = new ArrayList<>(after.keySet());
        before.keySet().stream().filter(k -> !after.containsKey(k)).forEach(order::add);
        for (String state : order) {
            String from = before.get(state);
            String to = after.get(state);
            if (!Objects.equals(from, to)) {
                states.add(new StateChange(state, from == null ? absent(state) : from, to == null ? absent(state) : to));
            }
        }
        if (!Objects.equals(was.value(), is.value())) {
            states.add(new StateChange("value", quote(nonNull(was.value())), quote(nonNull(is.value()))));
        }
        // a notification's timed close leaves it in the page, not opened, while it animates out: like vanishing,
        // it can't be told from the application's close(), so never a View Change
        if (was.kind().equals("notification")) {
            states.removeIf(s -> s.state().equals("hidden") && s.to().equals("hidden"));
        }
        // focus moving is told once, by where it went (#1170): the component it left is no View Change of its own;
        // nor is focus on the component the action acted on, which a click or typing puts there on one Testing Tool
        // and not on another, unless the action is a focus, which states it. A Step Target without a name, such as
        // button (text containing “Save”), is any component of its kind, as a read resolves it
        boolean focusedItself = targets(action, was, mask) && !action.verb().equals("focus");
        states.removeIf(s -> s.state().equals("focused") && (!s.to().equals("focused") || focusedItself));
        List<StateChange> statedStates = states.stream().filter(s -> stated(action, was, s, mask)).toList();
        if (!statedStates.isEmpty()) {
            states.removeAll(statedStates);
            stated.add(changedLine(was, statedStates));
        }
        if (!focus) {
            states.removeIf(s -> s.state().equals("focused"));
        }
        if (rows != null && rows.count() != null) {
            states.add(rows.count());
        }
        List<ViewChange> lines = new ArrayList<>();
        if (!states.isEmpty()) {
            lines.add(changedLine(was, states));
        }
        if (rows != null) {
            lines.addAll(rows.lines());
        }
        return lines;
    }

    private static ViewChange changedLine(ViewComponent was, List<StateChange> states) {
        StringBuilder text = new StringBuilder("~ ").append(words(was));
        List<String> parts = new ArrayList<>();
        for (StateChange s : states) {
            if (s.state().equals("name")) {
                text.append(" → ").append(s.to());
            } else {
                parts.add(part(s));
            }
        }
        if (!parts.isEmpty()) {
            text.append(": ").append(String.join("; ", parts));
        }
        return new ViewChange(Change.CHANGED, was.key(), was.kind(), was.name(), states, 0, text.toString());
    }

    /** {@code enabled → disabled}, {@code 12 → 13 rows}, {@code selected tab “Profile” → “Security”}. */
    private static String part(StateChange s) {
        if (s.state().equals("selected tab")) {
            return "selected tab " + s.from() + " → " + s.to();
        }
        Matcher from = SUMMARY.matcher(s.from());
        Matcher to = SUMMARY.matcher(s.to());
        if (from.matches() && to.matches() && Objects.equals(from.group(3), to.group(3))) {
            return from.group(1) + " → " + to.group(1) + " " + to.group(2);
        }
        return s.from() + " → " + s.to();
    }

    // ---------------------------------------------------------------- states

    /** A grid's or a message list's summary: {@code 12 rows: Name, Email}, {@code 3 messages}. */
    private static final Pattern SUMMARY = Pattern.compile("(\\d+) (rows?|messages?)(.*)");

    /** How a state reads when the component doesn't have it, by the word the Findable View prints when it does. */
    private static final Map<String, String> ABSENT = Map.ofEntries(Map.entry("disabled", "enabled"),
            Map.entry("hidden", "visible"), Map.entry("checked", "unchecked"), Map.entry("opened", "closed"),
            Map.entry("invalid", "valid"), Map.entry("read-only", "editable"),
            Map.entry("required", "not required"), Map.entry("collapsed", "expanded"), Map.entry("expanded", "collapsed"),
            Map.entry("drawer closed", "drawer opened"), Map.entry("selected tab", "none"));

    private static String absent(String state) {
        return ABSENT.getOrDefault(state, "not " + state);
    }

    /**
     * Its states by what they are about, each as it reads: {@code invalid} → {@code invalid (“Enter a valid
     * email”)}, {@code rows} → {@code 12 rows: Name, Email}, {@code selected tab} → {@code “Profile”},
     * {@code current} → {@code current page}.
     */
    private static Map<String, String> states(ViewComponent c) {
        Map<String, String> states = new LinkedHashMap<>();
        for (String state : c.states()) {
            String summary = summary(state);
            if (summary != null) {
                states.put(summary, state);
            } else if (state.startsWith("invalid: ")) {
                states.put("invalid", "invalid (" + state.substring("invalid: ".length()) + ")");
            } else if (state.startsWith("selected tab ")) {
                states.put("selected tab", state.substring("selected tab ".length()));
            } else if (state.startsWith("current ")) {
                states.put("current", state); // what an aria-current says it is: current page, current step (#1135)
            } else {
                states.put(state, state);
            }
        }
        return states;
    }

    /** {@code rows} or {@code messages} for a summary, null for another state. */
    private static String summary(String state) {
        Matcher m = SUMMARY.matcher(state);
        return !m.matches() ? null : m.group(2).startsWith("row") ? "rows" : "messages";
    }

    // ---------------------------------------------------------------- the change the action states

    /**
     * Whether the action states this change itself, as {@code fill text field “Name” with “Alan”} states the
     * value “Alan”: an action on the component that sets this state to what it now reads.
     */
    private static boolean stated(Phrase action, ViewComponent c, StateChange s,
            java.util.function.UnaryOperator<String> mask) {
        if (s.state().equals("focused")) {
            return targets(action, c, mask) && action.verb().equals("focus") && s.to().equals("focused"); // #1170
        }
        if (!actsOn(action, c, mask)) {
            return false;
        }
        String verb = action.verb();
        String template = action.template() == null ? "" : action.template();
        String values = String.join(", ", action.values().stream().map(mask).toList());
        return switch (s.state()) {
            case "value" -> (verb.equals("fill") || verb.equals("choose")
                    || verb.equals("select") && !template.startsWith("select tab"))
                    && s.to().equals(quote(Phrase.cut(values)))
                    || verb.equals("clear") && s.to().equals(quote(""));
            case "checked" -> verb.equals("check") && s.to().equals("checked")
                    || verb.equals("uncheck") && s.to().equals("unchecked");
            case "selected tab" -> template.startsWith("select tab") && s.to().equals(quote(values));
            case "opened" -> (verb.equals("expand") || verb.equals("open")) && s.to().equals("opened")
                    || (verb.equals("collapse") || verb.equals("close")) && s.to().equals("closed");
            default -> false;
        };
    }

    /**
     * Whether the action's Step Target may be this component, for where focus is (#1170): {@link #actsOn}, or a
     * Step Target without a name, such as {@code button (text containing “Save”)}, of its kind, as a read resolves
     * one.
     */
    private static boolean targets(Phrase action, ViewComponent c, java.util.function.UnaryOperator<String> mask) {
        return action != null && action.target() != null && action.target().name() == null
                ? action.target().kind().equals(c.kind()) : actsOn(action, c, mask);
    }

    /** Whether the action's Step Target is this component: its kind and name, or its id. */
    private static boolean actsOn(Phrase action, ViewComponent c, java.util.function.UnaryOperator<String> mask) {
        return action != null && action.target() != null && action.target().kind().equals(c.kind())
                && (Objects.equals(mask.apply(action.target().name()), c.name())
                        || AssertionReads.byId(action.target(), c));
    }

    // ---------------------------------------------------------------- words

    private static String words(String kind, String name) {
        return name == null ? kind : kind + " " + quote(name);
    }

    /**
     * {@code button “Save”}; a grid without a name by its test id, as User Steps name it,
     * {@code grid (test id “users”)}.
     */
    static String words(ViewComponent c) {
        if (c.name() == null && c.grid() != null && c.grid().testId() != null) {
            return c.kind() + " (test id " + quote(c.grid().testId()) + ")";
        }
        return words(c.kind(), c.name());
    }

    private static String components(int count) {
        return count + (count == 1 ? " component" : " components");
    }

    static String quote(String value) {
        return "“" + value + "”";
    }

    private static String quoteOrNone(String value) {
        return value == null ? "no name" : quote(value);
    }

    private static String nonNull(String value) {
        return value == null ? "" : value;
    }
}
