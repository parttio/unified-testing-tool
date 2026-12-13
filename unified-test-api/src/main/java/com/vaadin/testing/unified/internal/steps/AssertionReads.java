package com.vaadin.testing.unified.internal.steps;

import com.vaadin.testing.unified.internal.FindableView.ViewComponent;
import com.vaadin.testing.unified.spi.ElementFacts.Node;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * Which assertion reads which View Change (ADR 0027, #830), and so each action's {@link AssertionStatus} and its
 * Misplaced Assertions. One timeline per window: its actions, each with its own Step Target, and the reads after it,
 * each resolved in the view after that action, which is the view just before the next one.
 * <ul>
 * <li>A read reads a View Change when its Step Target is that component (the same key), or a component inside it,
 * or, for a vanished component, when it finds nothing and its lookup is the component's last lookup, or its kind and
 * name are the component's.</li>
 * <li>It reads it until the component changes again: a later read reads the newer View Change. A change a later
 * action states itself, such as the value {@code fill} typed, is no View Change but ends the reading too (#884).</li>
 * <li>An action on a component reads its appearance.</li>
 * <li>A change of a plain container a User Step named (#1162) is read by a read of that container, or of a component
 * inside it, told by its Step Target with its scope.</li>
 * </ul>
 * A Step Target is resolved in a view by its kind and name, narrowed by its scope and position; a row, which is no
 * component of the view, by its scope, such as its grid. The keys then come from the view, so a renamed component is
 * still the same component.
 */
final class AssertionReads {

    /**
     * A read of a component: a check User Step, a getter read, or an action's own Step Target, resolved in a view.
     *
     * @param check the check User Step, for a Misplaced Assertion; null for a getter read and an action
     * @param kind the Step Target's kind; null for a page-level check, which reads no component
     * @param name the Step Target's name, masked; null without one
     * @param lookup the Step Target with its scope, masked: {@code text field “Name” in dialog “Edit person”}
     * @param found the components of the view the Step Target is
     * @param within the keys of the components it is inside, such as its dialog, or for a row its grid
     * @param unchanged whether its components' lines are the same in the views before and after the action before it,
     *        or it finds none in either: what makes an assertion after a Not asserted action Misplaced
     */
    record Read(StepRecorder.Step check, String kind, String name, String lookup, List<ViewComponent> found,
            Set<Node> within, boolean unchanged) {

        boolean pageLevel() {
            return kind == null;
        }

        Set<Node> keys() {
            Set<Node> keys = new HashSet<>();
            found.stream().map(ViewComponent::key).filter(Objects::nonNull).forEach(keys::add);
            return keys;
        }
    }

    /** What a read is, before it is resolved: its Step Target and the check User Step. */
    record Unresolved(StepRecorder.Step check, StepTarget target) {
    }

    /** An action in the timeline, with the read of its own Step Target in the view before it. */
    static final class Act {
        final StepRecorder.Step step;
        final Read own;
        /** A Backend Step ran after it, before the next action: it is exempt. */
        boolean backendAfter;

        Act(StepRecorder.Step step, Read own) {
            this.step = step;
            this.own = own;
        }
    }

    private AssertionReads() {
    }

    // ---------------------------------------------------------------- resolving

    /** The read of {@code target} in the view after an action ({@code after}), judged against the view before it. */
    static Read resolve(StepRecorder.Step check, StepTarget target, ViewDiff.View before, ViewDiff.View after,
            UnaryOperator<String> mask) {
        if (target == null) {
            return new Read(check, null, null, null, List.of(), Set.of(), false);
        }
        String name = target.name() == null ? null : mask.apply(target.name());
        List<ViewComponent> found = find(target, name, after);
        Set<Node> within = new HashSet<>();
        List<ViewComponent> inScope = found.isEmpty() ? scope(target, mask, after) : List.of();
        inScope.forEach(c -> {
            if (c.key() != null) {
                within.add(c.key());
            }
        });
        for (ViewComponent c : found.isEmpty() ? inScope : found) {
            within.addAll(containers(c, after));
        }
        boolean unchanged = before != null && lines(found.isEmpty() ? inScope : found)
                .equals(lines(found.isEmpty() ? scope(target, mask, before) : find(target, name, before)));
        return new Read(check, target.kind(), name, mask.apply(target.renderWithScope()), found, within, unchanged);
    }

    /** The components of the view the Step Target is: its kind and name, in its scope, at its position. */
    private static List<ViewComponent> find(StepTarget target, String name, ViewDiff.View view) {
        if (view == null) {
            return List.of();
        }
        List<ViewComponent> found = view.components().stream()
                .filter(c -> c.kind().equals(target.kind()) && (name == null || name.equals(c.name()))).toList();
        if (name == null && found.size() > 1) {
            List<ViewComponent> byId = found.stream().filter(c -> byId(target, c)).toList();
            found = byId.isEmpty() ? found : byId;
        }
        if (found.size() > 1 && target.scope() != null) {
            List<ViewComponent> inScope = found.stream()
                    .filter(c -> containerComponents(c, view).stream().anyMatch(s -> inScope(target.scope(), s)))
                    .toList();
            found = inScope.isEmpty() ? found : inScope;
        }
        if (target.position() > 0 && found.size() >= target.position()) {
            found = List.of(found.get(target.position() - 1));
        }
        return found;
    }

    /**
     * Whether a Step Target without a name names the component by its id, {@code button (id “apply”)}: the
     * portable lookup inside a Template (ADR 0012), where a browser reads a name the server doesn't know (#943).
     */
    static boolean byId(StepTarget target, ViewComponent c) {
        String id = c.lookup() == null ? null : c.lookup().id();
        return target.name() == null && id != null && c.kind().equals(target.kind())
                && target.filters().contains(StepTarget.words(new com.vaadin.testing.unified.spi.Filter(
                        com.vaadin.testing.unified.spi.Filter.Kind.ID, null, id, true)));
    }

    /** The components of the view the Step Target's innermost scope is, such as a row's grid. */
    private static List<ViewComponent> scope(StepTarget target, UnaryOperator<String> mask, ViewDiff.View view) {
        if (target.scope() == null || view == null) {
            return List.of();
        }
        String scope = mask.apply(target.scope());
        return view.components().stream().filter(c -> inScope(scope, c)).toList();
    }

    /** Whether the scope, innermost first, {@code dialog “Edit person” in details “Billing”}, starts with it. */
    private static boolean inScope(String scope, ViewComponent c) {
        String words = c.name() == null ? c.kind() : c.kind() + " " + Phrase.quote(c.name());
        return scope.equals(words) || scope.startsWith(words + " in ") || scope.startsWith(words + " (");
    }

    /** The keys of the components the component is inside, nearest first. */
    private static List<Node> containers(ViewComponent c, ViewDiff.View view) {
        return containerComponents(c, view).stream().map(ViewComponent::key).toList();
    }

    private static List<ViewComponent> containerComponents(ViewComponent c, ViewDiff.View view) {
        Map<Node, ViewComponent> byKey = new HashMap<>();
        view.components().stream().filter(o -> o.key() != null).forEach(o -> byKey.putIfAbsent(o.key(), o));
        List<ViewComponent> up = new ArrayList<>();
        Set<Node> seen = new HashSet<>();
        for (ViewComponent o = byKey.get(c.container()); o != null && seen.add(o.key()); o = byKey.get(o.container())) {
            up.add(o);
        }
        return up;
    }

    /**
     * The components' lines, to compare two views: an absent component that is still absent is unchanged. Without
     * focus (#1170): a click that missed its field still focused it, and the assertion on the field's value after it
     * is still Misplaced; focus the application moved is a View Change, which an assertion on its component reads.
     */
    private static List<String> lines(List<ViewComponent> components) {
        return components.stream()
                .map(c -> c.key() + "|" + c.kind() + "|" + c.name() + "|" + c.value() + "|"
                        + c.states().stream().filter(s -> !s.equals("focused")).toList())
                .sorted().toList();
    }

    // ---------------------------------------------------------------- the statuses

    /**
     * Sets the Assertion Status of each action of a window's timeline, and the Misplaced Assertions after it. An
     * action without a View Diff, a navigation and an action followed by a Backend Step get none.
     */
    static void judge(List<Object> timeline) {
        Map<Node, String> lastLookup = new HashMap<>();
        for (int i = 0; i < timeline.size(); i++) {
            Object item = timeline.get(i);
            if (item instanceof Read r) {
                remember(r, lastLookup);
                continue;
            }
            Act act = (Act) item;
            if (act.own != null) {
                remember(act.own, lastLookup);
            }
            ViewDiff diff = act.step.viewDiff();
            if (diff == null || act.backendAfter || navigation(act.step, diff)) {
                continue;
            }
            List<ViewDiff.ViewChange> unread = new ArrayList<>();
            for (ViewDiff.ViewChange change : diff.changes()) {
                if (!read(change, timeline, i + 1, lastLookup)) {
                    unread.add(change);
                }
            }
            int changes = diff.changes().size();
            AssertionStatus.Status status = diff.changedNothing() ? AssertionStatus.Status.CHANGED_NOTHING
                    : unread.isEmpty() ? AssertionStatus.Status.ASSERTED
                    : unread.size() == changes ? AssertionStatus.Status.NOT_ASSERTED
                    : AssertionStatus.Status.PARTLY_ASSERTED;
            act.step.assertionStatus(new AssertionStatus(status, changes - unread.size(), changes, unread));
            if (status == AssertionStatus.Status.NOT_ASSERTED || status == AssertionStatus.Status.CHANGED_NOTHING) {
                for (int j = i + 1; j < timeline.size() && timeline.get(j) instanceof Read r; j++) {
                    if (r.check() != null && !r.pageLevel() && r.unchanged()) {
                        r.check().misplacedAfter(act.step);
                    }
                }
            }
        }
    }

    private static void remember(Read r, Map<Node, String> lastLookup) {
        for (Node key : r.keys()) {
            lastLookup.put(key, r.lookup());
        }
    }

    /** A navigation: an {@code open} step, or an action whose View Diff is a new path. */
    private static boolean navigation(StepRecorder.Step step, ViewDiff diff) {
        return "open".equals(step.phrase().verb()) || diff.changes().stream().anyMatch(c -> c.kind().equals("path")
                && c.key() == null && c.states().stream().anyMatch(s -> s.state().equals("path")));
    }

    /**
     * Whether a read from {@code from} on reads the change, until the component's next View Change or the next
     * change an action states on it (#884): a read after the action, or a later action's own Step Target for a
     * component that appeared.
     */
    private static boolean read(ViewDiff.ViewChange change, List<Object> timeline, int from,
            Map<Node, String> lastLookup) {
        String vanishedLookup = change.key() == null ? null : lastLookup.get(change.key());
        for (int j = from; j < timeline.size(); j++) {
            Object item = timeline.get(j);
            if (item instanceof Read r) {
                if (reads(r, change, vanishedLookup)) {
                    return true;
                }
                continue;
            }
            Act later = (Act) item;
            if (later.own != null && change.change() == ViewDiff.Change.APPEARED && reads(later.own, change, null)) {
                return true;
            }
            ViewDiff diff = later.step.viewDiff();
            if (diff != null && (diff.changes().stream().anyMatch(c -> same(c, change))
                    || diff.statedChanges().stream().anyMatch(c -> same(c, change)))) {
                return false; // it changed again, if only as the action states: a later read reads that change
            }
        }
        return false;
    }

    private static boolean reads(Read r, ViewDiff.ViewChange change, String vanishedLookup) {
        if (r.pageLevel()) {
            return false;
        }
        if (change.container() != null) {
            return insideOrSame(r.lookup(), change.container());
        }
        if (change.key() == null) {
            return r.found().stream().anyMatch(c -> c.kind().equals(change.kind())
                    && Objects.equals(c.name(), change.name()));
        }
        if (r.keys().contains(change.key()) || r.within().contains(change.key())) {
            return true;
        }
        return change.change() == ViewDiff.Change.VANISHED && r.found().isEmpty()
                && (Objects.equals(r.lookup(), vanishedLookup)
                        || r.kind().equals(change.kind()) && Objects.equals(r.name(), change.name()));
    }

    /**
     * Whether a Step Target with its scope, {@code container (class name “g-answer”) in container (class name
     * “g-live”)}, is a container a User Step named, or inside it (#1162).
     */
    static boolean insideOrSame(String lookup, String container) {
        return lookup != null && (lookup.equals(container) || lookup.endsWith(" in " + container)
                || lookup.contains(" in " + container + " in "));
    }

    /** Whether two View Changes are of the same component. */
    private static boolean same(ViewDiff.ViewChange a, ViewDiff.ViewChange b) {
        if (a.container() != null || b.container() != null) {
            return Objects.equals(a.container(), b.container());
        }
        return a.key() != null ? a.key().equals(b.key())
                : b.key() == null && a.kind().equals(b.kind()) && Objects.equals(a.name(), b.name());
    }
}
