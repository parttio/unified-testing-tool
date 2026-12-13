package com.vaadin.testing.unified.internal;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.testing.unified.internal.failures.FailureParts;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.ViewportSize;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.component.UnifiedGenericComponent;
import com.vaadin.testing.unified.component.UnifiedTemplate;
import com.vaadin.testing.unified.query.CommonFilters;
import com.vaadin.testing.unified.spi.AdapterSession;
import com.vaadin.testing.unified.spi.WindowWatch;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import java.util.List;
import com.vaadin.testing.unified.internal.steps.Phrase;
import com.vaadin.testing.unified.internal.steps.Phrases;

/** The injected {@link UnifiedPage}: delegates to the run's adapter session. */
public final class UnifiedPageImpl implements UnifiedPage {

    /** The gap reason for {@link #waitUntil}. */
    static final String WAIT_UNTIL = "waitUntil";

    private final TestRun run;
    /** This window's Viewport: the test's until {@link #setViewport} changes it. */
    private ViewportSize viewport;

    public UnifiedPageImpl(TestRun run) {
        this.run = run;
        this.viewport = run.viewport();
    }

    public TestRun run() {
        return run;
    }

    @Override
    public <W extends UnifiedWrapper & CommonFilters<W>> W find(Class<W> wrapperType) {
        return Wrappers.newWrapper(run, wrapperType, null);
    }

    @Override
    public <C extends Component> UnifiedGenericComponent findComponent(Class<C> componentType) {
        return Wrappers.newComponent(run, componentType, null);
    }

    @Override
    public <C extends Component> UnifiedTemplate findTemplate(Class<C> templateType) {
        return Wrappers.newTemplate(run, templateType, null);
    }

    @Override
    public String describe() {
        return FindableView.ofPage(run);
    }

    @Override
    public void navigate(Class<? extends Component> view) {
        run.steps().routeUsed(view);
        record(() -> Phrases.open(view, null), () -> {
            requireNoRouteParameters(view);
            run.session().navigate(view);
            LayoutChecks.measure(run);
        });
    }

    /** A route template with a required {@code :x} can't be opened without parameters: say so, not the server. */
    private void requireNoRouteParameters(Class<? extends Component> view) {
        if (view.getAnnotation(Route.class) == null) {
            return;
        }
        List<String> required = RoutePaths.requiredParameters(view);
        if (!required.isEmpty()) {
            String names = String.join(", ", required.stream().map(n -> "“" + n + "”").toList());
            throw run.failure(FailureParts.of("route parameter" + (required.size() == 1 ? " " : "s ") + names
                            + " to open " + view.getSimpleName() + " (route “" + RoutePaths.pathOf(view) + "”)",
                            "navigate(" + view.getSimpleName() + ".class) without parameters")
                    .suggestion("navigate(" + view.getSimpleName() + ".class, new RouteParameters(\"" + required.get(0)
                            + "\", ..))"), null);
        }
    }

    @Override
    public <T, C extends Component & HasUrlParameter<T>> void navigate(Class<C> view, T parameter) {
        run.steps().routeUsed(view);
        record(() -> Phrases.open(view, parameter), () -> {
            run.session().navigate(view, parameter);
            LayoutChecks.measure(run);
        });
    }

    @Override
    public void navigate(Class<? extends Component> view, RouteParameters parameters) {
        run.steps().routeUsed(view);
        record(() -> Phrases.open(view, named(parameters, QueryParameters.empty())),
                () -> {
                    run.session().navigate(view, parameters);
                    LayoutChecks.measure(run);
                });
    }

    @Override
    public void navigate(Class<? extends Component> view, QueryParameters query) {
        navigate(view, RouteParameters.empty(), query);
    }

    @Override
    public void navigate(Class<? extends Component> view, RouteParameters parameters, QueryParameters query) {
        run.steps().routeUsed(view);
        record(() -> Phrases.open(view, named(parameters, query)),
                () -> {
                    run.session().navigate(view, parameters, query);
                    LayoutChecks.measure(run);
                });
    }

    /** {@code owner=ada, week=2026-11-02}, or null for none: route parameters first, then the query's. */
    private static String named(RouteParameters parameters, QueryParameters query) {
        List<String> named = new java.util.ArrayList<>();
        parameters.getParameterNames().forEach(name -> named.add(name + "=" + parameters.get(name).orElse("")));
        query.getParameters().forEach((name, values) -> values.forEach(value -> named.add(name + "=" + value)));
        return named.isEmpty() ? null : String.join(", ", named);
    }

    @Override
    public void navigate(String path) {
        record(() -> Phrases.open(path), () -> {
            if (path.matches("^[a-zA-Z][a-zA-Z0-9+.-]*://.*")) {
                run.requireBrowser("Navigating to an absolute URL");
            }
            run.session().navigate(path);
            LayoutChecks.measure(run);
        });
    }

    @Override
    public void reload() {
        record(() -> Phrases.page("reload", "reload the page"), () -> {
            run.session().reload();
            LayoutChecks.measure(run);
        });
    }

    @Override
    public void goBack() {
        record(() -> Phrases.page("go back", "go back"), () -> {
            run.session().goBack();
            LayoutChecks.measure(run);
        });
    }

    @Override
    public void goForward() {
        record(() -> Phrases.page("go forward", "go forward"), () -> {
            run.session().goForward();
            LayoutChecks.measure(run);
        });
    }

    /** A condition the User Steps can't read: recorded as a gap, whatever it calls while polling. */
    @Override
    public void waitUntil(BooleanSupplier condition) {
        run.steps().opaque(WAIT_UNTIL, run.window(),
                () -> run.poll(() -> TestRun.asOneAttempt(condition::getAsBoolean) ? Boolean.TRUE : null,
                        () -> "the waitUntil(..) condition to be true"));
    }

    @Override
    public void pressKey(String key) {
        record(() -> Phrases.pressKey(key), () -> {
            run.session().pressKey(key);
            run.session().settle();
        });
    }

    @Override
    public UnifiedPage openWindow() {
        String window = run.steps().nextWindow();
        return run.steps().action(() -> Phrases.page("open", "open " + window), run.window(),
                () -> new UnifiedPageImpl(run.inWindow(run.session().openWindow(), window)));
    }

    /**
     * Watches for a window while {@code action} runs with its own User Steps, then checks that one opened: the check
     * {@code see window 2 open}, retried until the timeout (#1129).
     */
    @Override
    public UnifiedPage windowOpenedBy(Runnable action) {
        try (WindowWatch watch = run.session().watchWindows()) {
            action.run();
            String window = run.steps().nextWindow();
            AdapterSession opened = run.steps().check(() -> Phrases.page("see", "see " + window + " open"),
                    run.window(), () -> run.poll(watch::opened, () -> "a window opened by the action, as " + window));
            return new UnifiedPageImpl(run.inWindow(opened, window));
        }
    }

    @Override
    public UnifiedPage openAsUser(String username, String... roles) {
        String window = "user " + username;
        return run.steps().action(() -> Phrase.template("open", "open a window as user {value}", null,
                        List.of(username)), run.window(),
                () -> new UnifiedPageImpl(run.inWindow(run.session().openAsUser(username, roles), window)));
    }

    @Override
    public UnifiedPage openNewSession() {
        String window = run.steps().nextSession();
        return run.steps().action(() -> Phrases.page("open", "open a new session"), run.window(),
                () -> new UnifiedPageImpl(run.inWindow(run.session().openNewSession(), window)));
    }

    @Override
    public void backendStep(String name, Runnable work) {
        run.steps().backend(name, run.window(), work);
    }

    @Override
    public void step(String name, Runnable userSteps) {
        run.steps().group(name, run.window(), userSteps);
    }

    @Override
    public String secret(String value) {
        return run.steps().secret(value);
    }

    private void record(Supplier<Phrase> phrase, Runnable action) {
        run.steps().action(phrase, run.window(), action);
    }

    @Override
    public boolean hasRealBrowser() {
        return run.tool().hasRealBrowser();
    }

    @Override
    public void setViewport(ViewportSize size) {
        record(() -> Phrases.page("set", "set viewport to " + size), () -> {
            run.requireBrowser("setViewport");
            run.session().setViewport(size);
            awaitHeard(size);
            run.session().settle();
            viewport = size;
            run.steps().viewportChanged(run.window(), size);
            LayoutChecks.measure(run);
        });
    }

    @Override
    public void checkLayout() {
        record(() -> Phrases.page("check", "check the layout"), () -> {
            run.requireBrowser("checkLayout");
            LayoutChecks.measureNow(run);
        });
    }

    @Override
    public ViewportSize viewport() {
        return viewport;
    }

    /**
     * Waits until the server has heard {@code size}, where the app tells ({@link com.vaadin.testing.unified.spi.AdapterSession#heardViewport}),
     * rather than for a fixed time: a slow page sends the resize later than Flow's debounce (#760). Where it doesn't
     * tell, waits the debounce. The resize request may still be on its way back: {@code settle()} waits for it.
     */
    private void awaitHeard(ViewportSize size) {
        Optional<ViewportSize> heard = run.session().heardViewport();
        if (heard.isEmpty()) {
            pause(RESIZE_HEARD_AFTER);
            return;
        }
        ViewportSize[] last = {heard.get()};
        run.poll(() -> {
            run.session().heardViewport().ifPresent(h -> last[0] = h);
            return sameSize(last[0], size) ? Boolean.TRUE : null;
        }, () -> "the server to hear of the new size " + size.width() + " × " + size.height() + ", but it has "
                + last[0]);
    }

    private static boolean sameSize(ViewportSize a, ViewportSize b) {
        return a.width() == b.width() && a.height() == b.height();
    }

    /** Flow sends a window resize to the server this long after the browser's last resize event (debounced). */
    private static final java.time.Duration RESIZE_HEARD_AFTER = java.time.Duration.ofMillis(300);

    private static void pause(java.time.Duration duration) {
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void screenshot(Path file) {
        run.requireBrowser("screenshot");
        run.session().screenshot(file);
    }

    @Override
    public <T> T unwrap(Class<T> type) {
        return tryUnwrap(type).orElseThrow(() -> new UnsupportedOperationException(
                run.tool() == TestingTool.VAADIN_8 ? LazyElement.noEscapeHatchOnVaadin8(type) : run.tool()
                        + " can't provide " + type.getName() + ". If the test needs another Testing Tool, annotate it "
                        + "with @RequiresTestingTool so it is skipped on " + run.tool() + "."));
    }

    @Override
    public <T> Optional<T> tryUnwrap(Class<T> type) {
        run.steps().gap(LazyElement.ESCAPE_HATCH, run.window());
        return run.session().unwrap(type);
    }

    @Override
    public String toString() {
        return "UnifiedPage[" + run.tool() + "]";
    }
}
