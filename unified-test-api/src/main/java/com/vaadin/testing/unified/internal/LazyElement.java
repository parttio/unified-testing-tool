package com.vaadin.testing.unified.internal;

import com.vaadin.testing.unified.UnifiedElement;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import com.vaadin.testing.unified.internal.steps.Phrase;
import com.vaadin.testing.unified.internal.steps.Phrases;

/**
 * The Unified Element behind every wrapper. Finds its component again on every call (lazy), waiting until
 * exactly one matches ({@code index < 0}) or the indexed one exists. Actions also wait until the component
 * is visible and enabled; the adapter waits for the server round-trip after the action.
 */
public final class LazyElement implements UnifiedElement {

    /** The gap reason for calls into the Testing Tool's own API. */
    public static final String ESCAPE_HATCH = "Escape Hatch";

    private final ElementResolver source;
    private final int index;
    private final TestRun run;

    public LazyElement(ElementResolver source, int index, TestRun run) {
        this.source = source;
        this.index = index;
        this.run = run;
    }

    public LazyElement withRun(TestRun newRun) {
        return new LazyElement(source, index, newRun);
    }

    public TestRun run() {
        return run;
    }

    /** What this element finds: a lookup, or a part of a component such as a grid cell. */
    public ElementResolver source() {
        return source;
    }

    /** The position among the matches, or {@code -1} for "exactly one". */
    public int index() {
        return index;
    }

    /** The same position in another lookup, e.g. one with a filter more. */
    public LazyElement withSource(ElementResolver newSource) {
        return new LazyElement(newSource, index, run);
    }

    public String describe() {
        if (!(source instanceof ElementSource)) {
            return source.describe();
        }
        return source.describe() + (index < 0 ? "" : ".all().get(" + index + ")");
    }

    /**
     * How many components the lookup matches right now, ignoring {@link #index()}; no waiting. A parent scope
     * that can't be singled out right now counts as no match.
     */
    public int countNow() {
        return matchesNow().size();
    }

    /**
     * The components the lookup matches right now, ignoring {@link #index()}; no waiting. A parent scope that can't
     * be singled out right now counts as no match.
     */
    public List<UnifiedElement> matchesNow() {
        run.steps().read(this::readTarget, run.window());
        if (source instanceof ElementSource s) {
            return s.resolveNow();
        }
        return StaleRetry.call(run, source::resolve);
    }

    /**
     * What this element stands for right now, without waiting: every match of the lookup, or for an element from
     * {@code all()} the one at its position, if there is one.
     */
    public List<UnifiedElement> candidatesNow() {
        List<UnifiedElement> found = matchesNow();
        if (index < 0) {
            return found;
        }
        return index < found.size() ? List.of(found.get(index)) : List.of();
    }

    /**
     * Whether the lookup still finds this element, without waiting: after an action whose check couldn't read the
     * result, an element the app replaced or navigated away from has nothing to check (#377, #554).
     */
    public boolean stillFound() {
        return countNow() > Math.max(index, 0);
    }

    /**
     * The User Step about to start acts on or checks this element: a Replay held before it spotlights what the
     * lookup finds then (#763).
     */
    public void aim() {
        run.steps().aim(this::candidatesNow);
        namesItsContainers();
    }

    /** {@link #aim()}, with the step's own call as Java the Unified Console reads ({@link StepCode}). */
    public void aim(java.util.function.Supplier<String> code) {
        run.steps().aim(this::candidatesNow, code);
        namesItsContainers();
    }

    /**
     * The User Step about to start names this element and the containers around it: each that is a plain container,
     * a {@code div}, {@code p} or other plain HTML element the Findable View doesn't list, the View Diffs read the text of from the next view
     * on (#1162).
     */
    private void namesItsContainers() {
        if (!run.steps().viewDiffs()) {
            return;
        }
        for (LazyElement at = this; at != null; at = at.source instanceof ElementSource s ? s.parent() : null) {
            if (at.source instanceof ElementSource s && !s.template() && plainContainer(s.wrapperType())) {
                try {
                    run.steps().named(run.window(), com.vaadin.testing.unified.internal.steps.StepTarget.of(at).renderWithScope(), at);
                } catch (RuntimeException e) {
                    // the View Diff is a help, never a reason to fail the test
                }
            }
        }
    }

    /**
     * Whether a Wrapper type is a plain container (#1162): {@link com.vaadin.testing.unified.component.UnifiedContainer},
     * or a plain HTML one, whose components the Findable View lists only when they say they are clickable.
     */
    private static boolean plainContainer(Class<?> wrapperType) {
        return wrapperType != null && (wrapperType == com.vaadin.testing.unified.component.UnifiedContainer.class
                || FindableView.CLICKABLE_PLAIN.contains(wrapperType));
    }

    /** What a read of this element reads, for the Assertion Statuses (#830): its lookup as a Step Target. */
    private com.vaadin.testing.unified.internal.steps.StepTarget readTarget() {
        return com.vaadin.testing.unified.internal.steps.StepTarget.of(this);
    }

    /** The adapter's element, waiting until it can be singled out. */
    public UnifiedElement concrete() {
        int[] lastCount = {0};
        return run.pollFor(() -> {
            List<UnifiedElement> found = source.resolve();
            lastCount[0] = found.size();
            UnifiedElement one = index < 0 ? (found.size() == 1 ? found.get(0) : null)
                    : index < found.size() ? found.get(index) : null;
            if (one != null) {
                run.steps().singledOut(one);
            }
            return one;
        }, () -> LookupFailures.notSingledOut(this, lastCount[0]));
    }

    /**
     * The adapter's element if it and every scope around it can be singled out right now: no waiting at any level,
     * no retry, and no read recorded. For the View Diffs, which read inside the Templates the User Steps acted in
     * (#943).
     *
     * @return the element; {@link Now#NONE} when one of the lookups matches nothing or throws;
     *         {@link Now#ambiguous} when one of them, without an index, matches several (#1001)
     */
    public Now concreteNow() {
        return concreteNow((lookup, several) -> null);
    }

    /**
     * {@link #concreteNow()}, but where a lookup without an index matches several, the one of them {@code pinned}
     * picks for it: the one it singled out when it last matched one (#1014).
     *
     * @param pinned picks, for a lookup, one of the several it matches; null for none
     */
    public Now concreteNow(java.util.function.BiFunction<LazyElement, List<UnifiedElement>, UnifiedElement> pinned) {
        if (!(source instanceof ElementSource s)) {
            return Now.NONE;
        }
        try {
            UnifiedElement parentElement = null;
            if (s.parent() != null) {
                Now parent = s.parent().concreteNow(pinned);
                if (parent.element() == null) {
                    return parent;
                }
                parentElement = parent.element();
            }
            List<UnifiedElement> found = s.findIn(parentElement);
            if (index < 0) {
                if (found.size() > 1) {
                    UnifiedElement pin = pinned.apply(this, found);
                    return pin != null ? new Now(pin, false, found.size()) : Now.ambiguous(found.size());
                }
                return found.size() == 1 ? new Now(found.get(0), false, 1) : Now.NONE;
            }
            return index < found.size() ? new Now(found.get(index), false, 1) : Now.NONE;
        } catch (RuntimeException e) {
            return Now.NONE;
        }
    }

    /**
     * What {@link #concreteNow} found right now: the one element, none, or several where the lookup needs one.
     *
     * @param element the element; null when there is none or several
     * @param ambiguous whether the lookup, or one around it, matched several and none of them was pinned
     * @param matches how many the lookup matched: more than one when the element is the pinned one of several
     */
    public record Now(UnifiedElement element, boolean ambiguous, int matches) {
        /** Nothing matched. */
        public static final Now NONE = new Now(null, false, 0);

        /** Several matched where the lookup singles out one, and none was pinned. */
        public static Now ambiguous(int matches) {
            return new Now(null, true, matches);
        }
    }

    /**
     * The Templates this element's lookup entered, outermost first: {@code findTemplate(OrdersPanel.class)}, then
     * {@code findTemplate(SearchBar.class)} inside it. Empty for a lookup outside any Template.
     */
    public List<LazyElement> templatesAround() {
        java.util.LinkedList<LazyElement> templates = new java.util.LinkedList<>();
        LazyElement at = this;
        while (at.source instanceof ElementSource s && s.parent() != null) {
            if (ElementSource.entersTemplate(s.parent())) {
                templates.addFirst(s.parent());
            }
            at = s.parent();
        }
        return List.copyOf(templates);
    }

    /**
     * The User Step about to start acts on this element: the View Diffs read inside the Templates around it from the
     * view before it on (#943).
     */
    public void actsInItsTemplates() {
        List<LazyElement> templates = templatesAround();
        if (!templates.isEmpty()) {
            run.steps().actedIn(run.window(), templates);
        }
    }

    /** The adapter's element if it can be singled out right now; no waiting. */
    public Optional<UnifiedElement> tryConcrete() {
        List<UnifiedElement> found = source.resolve();
        if (index < 0) {
            return found.size() == 1 ? Optional.of(found.get(0)) : Optional.empty();
        }
        return index < found.size() ? Optional.of(found.get(index)) : Optional.empty();
    }

    /**
     * Runs a user action once the element is visible and enabled (Auto-Wait). Called from a Wrapper method, it
     * makes that call a User Step; otherwise it records one of its own, from {@code action}.
     */
    public void act(String action, Consumer<UnifiedElement> body) {
        act(() -> Phrases.forElementAction(action, this, null), action, body);
    }

    private void act(Supplier<Phrase> phrase, String action, Consumer<UnifiedElement> body) {
        act(phrase, action, LazyElement::usable, body);
    }

    /**
     * {@link #act(String, Consumer)} for a component the user can also act on in another state than visible and
     * enabled, such as a date picker whose calendar is open while its field is hidden: Auto-Wait waits for
     * {@code ready} instead. The User Step reads as {@code phrase}.
     */
    public void act(Supplier<Phrase> phrase, String action, java.util.function.Predicate<UnifiedElement> ready,
            Consumer<UnifiedElement> body) {
        aim();
        actsInItsTemplates();
        run.steps().action(phrase, run.window(), () -> StaleRetry.call(run, () -> {
            UnifiedElement element = run.pollFor(() -> {
                UnifiedElement e = concrete();
                return ready.test(e) ? e : null;
            }, () -> LookupFailures.notUsable(this));
            try {
                run.session().leaveTypedFilter(element);
                body.accept(element);
            } catch (com.vaadin.testing.unified.spi.StaleElementException | UnsupportedOperationException e) {
                throw e;
            } catch (RuntimeException e) {
                LookupFailures.failIfUnreachable(this, element, e);
                throw e;
            }
            run.session().settle();
            return null;
        }));
    }

    /** Auto-Wait's check: visible and enabled, in one read where the adapter offers it (#402). */
    public static boolean usable(UnifiedElement e) {
        return e instanceof com.vaadin.testing.unified.spi.UsabilityCheck check ? check.isVisibleAndEnabled()
                : e.isVisible() && e.isEnabled();
    }

    /** Reads from the element, finding it again if it went stale meanwhile; counted as a read by the reports. */
    private <T> T read(java.util.function.Function<UnifiedElement, T> reader) {
        run.steps().read(this::readTarget, run.window());
        return on(reader);
    }

    /** Calls the element, finding it again if it went stale meanwhile. */
    private <T> T on(java.util.function.Function<UnifiedElement, T> call) {
        return StaleRetry.call(run, () -> call.apply(concrete()));
    }

    @Override public String getTag() { return read(UnifiedElement::getTag); }
    @Override public String getText() { return read(UnifiedElement::getText); }
    @Override public String getVisibleText() {
        run.requireBrowser("getVisibleText");
        return read(UnifiedElement::getVisibleText);
    }
    @Override public String getInlineStyle(String name) { return read(e -> e.getInlineStyle(name)); }
    @Override public String getAccessibleName() { return read(UnifiedElement::getAccessibleName); }
    @Override public String getProperty(String name) { return read(e -> e.getProperty(name)); }
    @Override public Integer getPropertyInteger(String name) { return read(e -> e.getPropertyInteger(name)); }
    @Override public Boolean getPropertyBoolean(String name) { return read(e -> e.getPropertyBoolean(name)); }
    @Override public String getAttribute(String name) { return read(e -> e.getAttribute(name)); }
    @Override public String getCssValue(String property) { return read(e -> e.getCssValue(property)); }
    @Override public boolean isVisible() { return read(UnifiedElement::isVisible); }
    @Override public boolean isEnabled() { return read(UnifiedElement::isEnabled); }
    @Override public boolean hasFocus() { return read(UnifiedElement::hasFocus); }
    @Override public boolean isFullScreen() {
        run.requireBrowser("isFullScreen");
        return read(UnifiedElement::isFullScreen);
    }
    @Override public com.vaadin.testing.unified.Box getBox() {
        run.requireBrowser("getBox");
        return read(UnifiedElement::getBox);
    }
    /** {@inheritDoc} {@code other} is found again too, if it went stale meanwhile. */
    @Override public boolean isBefore(UnifiedElement other) { return read(e -> e.isBefore(concreteOf(other))); }

    /** The adapter's element behind {@code other}, waiting until it can be singled out. */
    static UnifiedElement concreteOf(UnifiedElement other) {
        return other instanceof LazyElement lazy ? lazy.concrete() : other;
    }
    @Override public List<UnifiedElement> findChildren(String tag) { return read(e -> e.findChildren(tag)); }
    @Override public List<UnifiedElement> findDescendants(String tag) { return read(e -> e.findDescendants(tag)); }

    @Override public void setProperty(String name, Object value) { on(e -> { e.setProperty(name, value); return null; }); }
    @Override public void click() { act("click", UnifiedElement::click); }
    /** Waits until visible only: a user rests the pointer on a disabled button too, to read its tooltip. */
    @Override public void hover() {
        act(() -> Phrases.forElementAction("hover", this, null), "hover", UnifiedElement::isVisible,
                UnifiedElement::hover);
    }
    @Override public void doubleClick() { act("double-click", UnifiedElement::doubleClick); }
    @Override public void setValueAsUser(Object value) {
        act(() -> Phrases.forElementAction("set the value of", this, value), "set the value of",
                e -> e.setValueAsUser(value));
    }
    @Override public void focus() { act("focus", UnifiedElement::focus); }
    @Override public void blur() { on(e -> { e.blur(); return null; }); }
    @Override public void pressKey(String key) {
        String words = "press " + Phrases.shownKey(this, key) + " on";
        act(() -> Phrases.forElementAction(words, this, key), words, e -> e.pressKey(key));
    }
    @Override public void dispatchEvent(String eventName) { on(e -> { e.dispatchEvent(eventName); return null; }); }

    @Override
    public <T> T unwrap(Class<T> type) {
        return tryUnwrap(type).orElseThrow(() -> new UnsupportedOperationException(
                run.tool() == com.vaadin.testing.unified.TestingTool.VAADIN_8 ? noEscapeHatchOnVaadin8(type)
                        : run.tool() + " can't provide " + type.getName() + " for " + describe()
                                + ". If the test needs another Testing Tool, annotate it with "
                                + "@RequiresTestingTool so it is skipped on " + run.tool() + "."));
    }

    /**
     * Why {@code unwrap(type)} fails on the Vaadin 8 Testing Tool, which has no Escape Hatch (ADR 0033): as its other
     * "not supported on Vaadin 8" failures, naming the Parity Check ({@code tryUnwrap} finds nothing, as on any
     * Testing Tool that lacks the type).
     */
    static String noEscapeHatchOnVaadin8(Class<?> type) {
        return "An Escape Hatch (unwrap(" + type.getSimpleName() + ".class)) is not supported on Vaadin 8: the Vaadin 8"
                + " Testing Tool has none. A test that needs one can't be part of the Parity Check: leave out"
                + " @ParityCheck, and annotate it with @RequiresTestingTool for the Testing Tool it needs.";
    }

    @Override
    public <T> Optional<T> tryUnwrap(Class<T> type) {
        if (!type.getName().startsWith("com.vaadin.testing.unified.")) {
            // the Testing Tool's own type: the Escape Hatch, which the User Steps can't see into
            run.steps().gap(ESCAPE_HATCH, run.window());
        } else {
            // a Testing Tool's access (grid, selection, tabs): what Wrapper getters read through
            run.steps().read(this::readTarget, run.window());
        }
        return concrete().tryUnwrap(type);
    }

    @Override
    public String toString() {
        return describe();
    }
}
