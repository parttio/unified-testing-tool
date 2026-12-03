package com.vaadin.testing.unified.internal.console;

import com.vaadin.testing.unified.UnifiedAssertionError;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.assertion.UnifiedAssertions;
import com.vaadin.testing.unified.internal.LayoutMeasurement;
import com.vaadin.testing.unified.internal.LazyElement;
import com.vaadin.testing.unified.internal.TestRun;
import com.vaadin.testing.unified.internal.UnifiedPageImpl;
import com.vaadin.testing.unified.internal.Wrappers;
import com.vaadin.testing.unified.internal.console.Find.NotRunnable;
import com.vaadin.testing.unified.internal.console.Find.Segment;
import com.vaadin.testing.unified.internal.console.LookupParser.Call;
import com.vaadin.testing.unified.internal.console.LookupParser.Code;
import com.vaadin.testing.unified.internal.steps.Phrases;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.TreeSet;
import java.util.function.Predicate;

/**
 * The code a Replay's {@code run} and {@code simulate} take (ADR 0026, #907), read by {@link LookupParser#parseCode}
 * and called through reflection, as {@code find} calls a lookup: a lookup, an action on it ({@code click()},
 * {@code setValue("Alan")}: a Wrapper method that is neither a filter nor a read), or one assertion of
 * {@link UnifiedAssertions} on it.
 * <ul>
 * <li>{@link #simulate} runs nothing the page sees, on the page as it is now: for an action, its lookup and four
 * checks of its target, found and unique, visible, enabled and not covered; for an assertion, the assertion, once.
 * Nothing is recorded.</li>
 * <li>{@link #prepare} makes the code ready to run for real, on the test thread, recorded as the User Step it is.</li>
 * </ul>
 */
final class HeldCode {
    private HeldCode() {}

    /** Spotlights a simulated action's one target on the live page; false when it can't. */
    interface Spotlight {
        boolean on(UnifiedElement target);
    }

    /** Code ready to run, with its Wrapper made; its lookup runs when it does. */
    interface Prepared {
        /** Runs it as the test would: Auto-Wait, the run's timeout, one User Step. */
        void run() throws Throwable;
    }

    private enum Kind { LOOKUP, ACTION, ASSERTION }

    /** The code made into calls: the lookup's parts, and the action or the assertion with its arguments. */
    private record Resolved(Kind kind, List<Segment> segments, Method method, Object[] args) {
        UnifiedWrapper wrapper() {
            return segments.get(segments.size() - 1).wrapper();
        }
    }

    // ---------------------------------------------------------------- find

    /**
     * The answer to {@code find}: what a lookup finds, as {@link Find#answer(UnifiedPage, String)} answers it; given a
     * step's code instead (an action on a lookup, or {@code assertThat(<lookup>).…}), what its lookup finds, for the
     * console page's live Found line under the held step's code (#899). Code that can't be read gets the lookup's
     * own answer.
     */
    static String find(UnifiedPage page, String text) {
        String answer = Find.answer(page, text);
        if (!answer.startsWith("{\"error\"") || !(page instanceof UnifiedPageImpl held)) {
            return answer;
        }
        Code code;
        try {
            code = LookupParser.parseCode(text.strip());
        } catch (LookupParser.Unreadable e) {
            return answer;
        }
        // no Auto-Wait: the page as it is now
        TestRun run = held.run().withTimeout(Duration.ZERO);
        try {
            return run.steps().unrecorded(() -> {
                try {
                    return Find.lookupAnswer(resolve(run, code).segments()).toString();
                } catch (NotRunnable e) {
                    return answer;
                }
            });
        } catch (RuntimeException | AssertionError e) {
            return answer;
        }
    }

    // ---------------------------------------------------------------- simulate

    /**
     * The answer to {@code simulate}, one JSON object: the lookup's matches, and the action's checks or the
     * assertion's result.
     */
    static String simulate(UnifiedPage page, Code code, Spotlight spotlight) {
        if (!(page instanceof UnifiedPageImpl held)) {
            return Json.object().with("error", "no page to simulate on").toString();
        }
        // no Auto-Wait: the page as it is now
        TestRun run = held.run().withTimeout(Duration.ZERO);
        try {
            return run.steps().unrecorded(() -> {
                Resolved resolved;
                try {
                    resolved = resolve(run, code);
                } catch (NotRunnable e) {
                    return Json.object().with("error", "can't run this code: " + e.getMessage()).toString();
                }
                Json answer = Json.object().with("simulated", code.toString())
                        .with("kind", resolved.kind().name().toLowerCase(java.util.Locale.ROOT));
                Json lookup = Find.lookupAnswer(resolved.segments());
                answer.with("lookup", lookup);
                return switch (resolved.kind()) {
                    case LOOKUP -> answer.toString();
                    case ACTION -> checks(run, answer, resolved, spotlight).toString();
                    case ASSERTION -> evaluate(answer, resolved).toString();
                };
            });
        } catch (RuntimeException | AssertionError e) {
            return Json.object().with("error", "the code could not be simulated: " + Find.oneLine(e)).toString();
        }
    }

    /** The four checks of an action's target, in order; a check that can't be made says why. */
    private static Json checks(TestRun run, Json answer, Resolved resolved, Spotlight spotlight) {
        LazyElement element = Wrappers.lazyElementOf(resolved.wrapper());
        List<UnifiedElement> matches = element.matchesNow();
        List<Json> checks = new ArrayList<>();
        UnifiedElement target = matches.size() == 1 ? matches.get(0) : null;
        checks.add(check("found and unique", target != null, target != null ? null
                : matches.isEmpty() ? "found none" : "found " + matches.size()));
        if (target == null) {
            for (String name : List.of("visible", "enabled", "not covered")) {
                checks.add(Json.object().with("check", name).with("result", "skipped")
                        .with("why", "no one component to check"));
            }
            answer.with("checks", checks).with("spotlighted", false);
            return answer;
        }
        boolean visible = target.isVisible();
        checks.add(check("visible", visible, visible ? null : "hidden"));
        boolean enabled = target.isEnabled();
        checks.add(check("enabled", enabled, enabled ? null : "disabled"));
        checks.add(notCovered(run, target, visible));
        boolean spotlighted = false;
        try {
            spotlighted = run.tool().hasRealBrowser() && spotlight != null && spotlight.on(target);
        } catch (RuntimeException e) {
            // a help: the checks stand without it
        }
        answer.with("checks", checks).with("spotlighted", spotlighted);
        if (!spotlighted) {
            answer.with("spotlight", run.tool().hasRealBrowser() ? "not shown: the Replay has no window to draw in"
                    : "skipped: Browserless has no page to draw on");
        }
        return answer;
    }

    /** Not covered: in a real browser, nothing is in front of it; Browserless has no layout, so nothing can be. */
    private static Json notCovered(TestRun run, UnifiedElement target, boolean visible) {
        if (!run.tool().hasRealBrowser()) {
            return check("not covered", true, null).with("why", "Browserless has no layout: nothing covers a component");
        }
        if (!visible) {
            return Json.object().with("check", "not covered").with("result", "skipped").with("why", "it is hidden");
        }
        try {
            LayoutMeasurement.Reach reach = LayoutMeasurement.measure(run, target).subject();
            boolean covered = reach != null && "behind".equals(reach.reach());
            return check("not covered", !covered, covered ? "behind " + (reach.by() == null ? "another component"
                    : reach.by()) : null);
        } catch (RuntimeException e) {
            return Json.object().with("check", "not covered").with("result", "skipped")
                    .with("why", "the layout could not be measured: " + Find.oneLine(e));
        }
    }

    private static Json check(String name, boolean passed, String found) {
        Json check = Json.object().with("check", name).with("result", passed ? "passed" : "failed");
        if (found != null) {
            check.with("found", found);
        }
        return check;
    }

    /** The assertion, once, on the page as it is now: passed, or failed with what it expected and found. */
    private static Json evaluate(Json answer, Resolved resolved) {
        try {
            invoke(resolved);
            return answer.with("result", "passed");
        } catch (UnifiedAssertionError e) {
            answer.with("result", "failed").with("expected", e.getExpected()).with("actual", e.getFound());
            return answer;
        } catch (Throwable e) {
            return answer.with("result", "failed").with("failure", Find.oneLine(e));
        }
    }

    // ---------------------------------------------------------------- run

    /**
     * The code ready to run on the held page, for real: its Wrapper is made, and the action or assertion found;
     * nothing has run.
     *
     * @throws NotRunnable when it is a lookup alone, or can't be run, in words
     */
    static Prepared prepare(UnifiedPage page, Code code) throws NotRunnable {
        if (!(page instanceof UnifiedPageImpl held)) {
            throw new NotRunnable("no page to run it on");
        }
        TestRun run = held.run();
        Resolved resolved;
        try {
            resolved = run.steps().unrecorded(() -> {
                try {
                    return resolve(run, code);
                } catch (NotRunnable e) {
                    throw new Unrunnable(e);
                }
            });
        } catch (Unrunnable e) {
            throw (NotRunnable) e.getCause();
        }
        if (resolved.kind() == Kind.LOOKUP) {
            throw new NotRunnable("a lookup alone runs nothing; add an action, such as .click(), or simulate it");
        }
        return () -> invoke(resolved);
    }

    /** {@link NotRunnable} through {@link com.vaadin.testing.unified.internal.steps.StepRecorder#unrecorded}. */
    private static final class Unrunnable extends RuntimeException {
        Unrunnable(NotRunnable cause) {
            super(cause.getMessage(), cause, false, false);
        }
    }

    private static void invoke(Resolved resolved) throws Throwable {
        try {
            Object on = resolved.wrapper();
            if (resolved.kind() == Kind.ASSERTION) {
                on = assertThat(resolved).invoke(null, resolved.wrapper());
            }
            resolved.method().invoke(on, resolved.args());
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    // ---------------------------------------------------------------- reading the calls

    private static Resolved resolve(TestRun run, Code code) throws NotRunnable {
        List<Call> calls = code.calls();
        if (code.assertion() != null) {
                List<Segment> segments = Find.segments(run, calls);
                Class<?> type = segments.get(segments.size() - 1).type();
                Method assertThat = assertThat(type);
                Class<?> asserts = assertThat.getReturnType();
                Call assertion = code.assertion();
                return method(asserts, assertion, m -> !m.getDeclaringClass().equals(Object.class))
                        .map(found -> new Resolved(Kind.ASSERTION, segments, found.method(), found.args()))
                        .orElseThrow(() -> noSuch(asserts, assertion, "assertion",
                                m -> !m.getDeclaringClass().equals(Object.class)));
            }
            Call last = calls.get(calls.size() - 1);
            if (calls.size() > 1 && !Find.FINDS.contains(last.method())) {
                List<Segment> lookup = Find.segments(run, calls.subList(0, calls.size() - 1));
                Class<?> type = lookup.get(lookup.size() - 1).type();
                boolean filter = Arrays.stream(type.getMethods())
                        .anyMatch(m -> m.getName().equals(last.method()) && Find.isFilter(type, m));
                if (!filter) {
                    return action(lookup, type, last);
                }
            }
        return new Resolved(Kind.LOOKUP, Find.segments(run, calls), null, null);
    }

    /** An action: a public Wrapper method that is no filter and no read, such as {@code click()}. */
    private static Resolved action(List<Segment> lookup, Class<?> type, Call call) throws NotRunnable {
        Predicate<Method> action = m -> !Find.isFilter(type, m) && !Find.FINDS.contains(m.getName())
                && m.getReturnType() == void.class && !Phrases.isGetterName(m.getName())
                && !m.getDeclaringClass().equals(Object.class);
        Optional<Found> found = method(type, call, action);
        if (found.isPresent()) {
            return new Resolved(Kind.ACTION, lookup, found.get().method(), found.get().args());
        }
        boolean reads = Arrays.stream(type.getMethods()).anyMatch(m -> m.getName().equals(call.method())
                && !Modifier.isStatic(m.getModifiers()));
        if (reads) {
            throw new NotRunnable(call.method() + "(..) of " + type.getSimpleName() + " reads a value, or makes no "
                    + "User Step: run and simulate take a lookup, an action on it, or assertThat(<lookup>).<assertion>");
        }
        throw noSuch(type, call, "action", action);
    }

    private record Found(Method method, Object[] args) {
    }

    /** The public method of {@code type} named as the call, of this kind, that takes its arguments. */
    private static Optional<Found> method(Class<?> type, Call call, Predicate<Method> kind)
            throws NotRunnable {
        List<Method> named = Arrays.stream(type.getMethods())
                .filter(m -> m.getName().equals(call.method()) && !Modifier.isStatic(m.getModifiers()) && !m.isBridge()
                        && kind.test(m))
                .sorted(Comparator.comparing(Method::isVarArgs)).toList();
        if (named.isEmpty()) {
            return Optional.empty();
        }
        for (Method m : named) {
            Object[] args = Find.arguments(m, call.args());
            if (args != null) {
                return Optional.of(new Found(m, args));
            }
        }
        throw new NotRunnable(call + " doesn't match " + String.join(" or ", named.stream()
                .map(Find::signature).distinct().toList()));
    }

    private static NotRunnable noSuch(Class<?> type, Call call, String what, Predicate<Method> kind) {
        List<String> names = Arrays.stream(type.getMethods())
                .filter(m -> !Modifier.isStatic(m.getModifiers()) && kind.test(m)).map(Method::getName).distinct()
                .toList();
        return new NotRunnable(type.getSimpleName() + " has no " + what + " " + call.method()
                + Find.closest(call.method(), names) + "; its " + what + "s: " + String.join(", ", new TreeSet<>(names)));
    }

    /** {@code UnifiedAssertions.assertThat(..)} for the Wrapper type: the one whose parameter fits it best. */
    private static Method assertThat(Class<?> type) throws NotRunnable {
        Method best = null;
        for (Method m : UnifiedAssertions.class.getMethods()) {
            if (!m.getName().equals("assertThat") || m.getParameterCount() != 1
                    || !m.getParameterTypes()[0].isAssignableFrom(type)
                    || !UnifiedWrapper.class.isAssignableFrom(m.getParameterTypes()[0])) {
                continue;
            }
            if (best == null || best.getParameterTypes()[0].isAssignableFrom(m.getParameterTypes()[0])) {
                best = m;
            }
        }
        if (best == null) {
            throw new NotRunnable("assertThat(..) takes no " + type.getSimpleName());
        }
        return best;
    }

    private static Method assertThat(Resolved resolved) throws NotRunnable {
        return assertThat(resolved.segments().get(resolved.segments().size() - 1).type());
    }
}
