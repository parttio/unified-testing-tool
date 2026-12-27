package com.vaadin.testing.unified.selenium;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.testbench.TestBenchDriverProxy;
import com.vaadin.testbench.TestBenchElement;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.internal.BrowserQueries;
import com.vaadin.testing.unified.internal.CurrentView;
import com.vaadin.testing.unified.internal.RoutePaths;
import com.vaadin.testing.unified.spi.AdapterSession;
import com.vaadin.testing.unified.spi.Filter;
import com.vaadin.testing.unified.spi.QuerySpec;
import com.vaadin.testing.unified.spi.StaleElementException;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.interactions.Actions;

/**
 * One window of one browser on Selenium. The page injected into the test owns the driver; windows opened
 * from it are tabs of the same browser (same cookies, same session) and close with it.
 */
final class SeleniumSession implements AdapterSession {

    /** The browser and the window its commands currently go to, shared by the test's windows. */
    private static final class Browser {
        final TestBenchDriverProxy driver;
        String current;

        /** False once the browser refused its log: Firefox's driver has none. */
        private boolean consoleReadable = true;

        /**
         * The URLs the browser requested since this test took it, once each, in order, for all its windows (#1131).
         */
        private final java.util.Set<String> requested = java.util.Collections.synchronizedSet(
                new java.util.LinkedHashSet<>());
        /** How long no request event must come before {@link #requestedUrls()} answers. */
        static final long REQUESTS_QUIET_MILLIS = 100;
        /** The longest {@link #requestedUrls()} waits for the events to stop. */
        static final long REQUESTS_WAIT_MILLIS = 1_000;
        /** The BiDi network module that tells the requests; null when the browser has no WebDriver BiDi, or closed. */
        private org.openqa.selenium.bidi.module.Network network;
        /** Why the browser can't tell its requests, when {@link #network} is null. */
        private String requestsRefusal;

        Browser(TestBenchDriverProxy driver) {
            this.driver = driver;
            this.current = driver.getWindowHandle();
            // a browser shared by the run's tests: what an earlier test left in the console is not this one's
            consoleErrors();
            recordRequests();
        }

        /**
         * Starts recording the URLs the browser requests, through WebDriver BiDi's {@code network.beforeRequestSent},
         * for every window of the browser (#1131). A browser without BiDi records none, and says why when asked.
         */
        private void recordRequests() {
            Object raw = driver.getWrappedDriver();
            if (!(raw instanceof org.openqa.selenium.bidi.HasBiDi bidi) || bidi.maybeGetBiDi().isEmpty()) {
                requestsRefusal = "This browser has no WebDriver BiDi (webSocketUrl) to tell the requests it sends";
                return;
            }
            try {
                network = new org.openqa.selenium.bidi.module.Network((org.openqa.selenium.WebDriver) raw);
                network.onBeforeRequestSent(sent -> requested.add(sent.getRequest().getUrl()));
            } catch (RuntimeException e) {
                network = null;
                requestsRefusal = "This browser's WebDriver BiDi can't tell the requests it sends: " + e.getMessage();
            }
        }

        /**
         * The URLs recorded until now. BiDi's events reach the test on their own thread: this waits until none came
         * for {@value #REQUESTS_QUIET_MILLIS} ms, at most {@value #REQUESTS_WAIT_MILLIS} ms, so that a request the
         * page sent just before is counted. After the test, what was recorded until its browser closed.
         */
        List<String> requestedUrls() {
            if (requestsRefusal != null) {
                throw new UnsupportedOperationException(requestsRefusal);
            }
            if (network != null) {
                long end = System.nanoTime() + REQUESTS_WAIT_MILLIS * 1_000_000L;
                int seen = -1;
                while (requested.size() != seen && System.nanoTime() < end) {
                    seen = requested.size();
                    try {
                        Thread.sleep(REQUESTS_QUIET_MILLIS);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
            synchronized (requested) {
                return List.copyOf(requested);
            }
        }

        /** Stops recording: a browser shared by the run's tests records the next test's requests anew. */
        void stopRecordingRequests() {
            if (network != null) {
                try {
                    network.close();
                } catch (RuntimeException e) {
                    // the browser is gone already
                }
                network = null;
            }
        }

        /** The errors among {@link #consoleMessages()}. */
        List<String> consoleErrors() {
            return consoleMessages().stream().filter(m -> m.level().equals("ERROR"))
                    .map(com.vaadin.testing.unified.spi.ConsoleMessage::text).toList();
        }

        /**
         * The messages in the browser's console since they were last read, for all its windows, at the levels the
         * driver keeps: Selenium's browser log, which Chrome's driver has. Without the error of the browser's own
         * request for {@code /favicon.ico}.
         */
        List<com.vaadin.testing.unified.spi.ConsoleMessage> consoleMessages() {
            if (!consoleReadable) {
                return List.of();
            }
            try {
                List<com.vaadin.testing.unified.spi.ConsoleMessage> messages = new ArrayList<>();
                for (org.openqa.selenium.logging.LogEntry entry : driver.manage().logs()
                        .get(org.openqa.selenium.logging.LogType.BROWSER)) {
                    int level = entry.getLevel().intValue();
                    if (level >= java.util.logging.Level.SEVERE.intValue()) {
                        if (!entry.getMessage().contains("/favicon.ico")) {
                            messages.add(new com.vaadin.testing.unified.spi.ConsoleMessage("ERROR", entry.getMessage()));
                        }
                    } else {
                        messages.add(new com.vaadin.testing.unified.spi.ConsoleMessage(
                                level >= java.util.logging.Level.WARNING.intValue() ? "WARN"
                                        : level >= java.util.logging.Level.INFO.intValue() ? "INFO" : "DEBUG",
                                entry.getMessage()));
                    }
                }
                return messages;
            } catch (RuntimeException e) {
                consoleReadable = false;
                return List.of();
            }
        }
    }

    private final Browser browser;
    private final java.util.function.Supplier<TestBenchDriverProxy> browsers;
    /** What the Escape Hatch answers for {@code getRunLocallyBrowser()}. */
    private final LocalBrowser local;
    private final List<SeleniumSession> children = new ArrayList<>();
    private final TestBenchDriverProxy driver;
    private final String baseUrl;
    private final Duration timeout;
    private final String handle;
    private final boolean ownsDriver;
    /** Instead of quitting the driver on close: gives a shared browser back. Null: quit it. */
    private final Runnable release;

    /** A page in a new browser from {@code browsers}; {@code openAsUser} starts its own browser the same way. */
    SeleniumSession(java.util.function.Supplier<TestBenchDriverProxy> browsers, LocalBrowser local, String baseUrl,
            Duration timeout) {
        this(browsers, local, new Browser(browsers.get()), baseUrl, timeout, true, null);
    }

    /** A page in a browser shared by the run's tests: {@code release} gives it back when the test ends. */
    SeleniumSession(java.util.function.Supplier<TestBenchDriverProxy> browsers, LocalBrowser local,
            TestBenchDriverProxy shared, Runnable release, String baseUrl, Duration timeout) {
        this(browsers, local, new Browser(shared), baseUrl, timeout, true, release);
    }

    private SeleniumSession(java.util.function.Supplier<TestBenchDriverProxy> browsers, LocalBrowser local,
            Browser browser, String baseUrl, Duration timeout, boolean ownsDriver, Runnable release) {
        this(browsers, local, browser, baseUrl, timeout, browser.current, ownsDriver, release);
    }

    private SeleniumSession(java.util.function.Supplier<TestBenchDriverProxy> browsers, LocalBrowser local,
            Browser browser, String baseUrl, Duration timeout, String handle, boolean ownsDriver, Runnable release) {
        this.browsers = browsers;
        this.local = local;
        this.browser = browser;
        this.driver = browser.driver;
        this.baseUrl = baseUrl;
        this.timeout = timeout;
        this.handle = handle;
        this.ownsDriver = ownsDriver;
        this.release = release;
    }

    /** The driver, switched to this session's window first: several windows can live in one test. */
    TestBenchDriverProxy driver() {
        if (!handle.equals(browser.current)) {
            driver.switchTo().window(handle);
            browser.current = handle;
        }
        return driver;
    }

    Duration timeout() {
        return timeout;
    }

    Object js(String script, Object... args) {
        return stale(() -> ((JavascriptExecutor) driver()).executeScript(script, args));
    }

    /** An asynchronous script: its last argument is the callback that ends it. */
    Object jsAsync(String script, Object... args) {
        return stale(() -> ((JavascriptExecutor) driver()).executeAsyncScript(script, args));
    }

    /** Runs a WebDriver call; an element that went stale meanwhile becomes the core's retryable exception. */
    static <T> T stale(java.util.function.Supplier<T> call) {
        try {
            return call.get();
        } catch (StaleElementReferenceException e) {
            throw new StaleElementException("The element went stale (re-rendered by Vaadin)", e);
        }
    }

    static void stale(Runnable call) {
        stale(() -> {
            call.run();
            return null;
        });
    }

    /** The combo box the test typed a filter into and hasn't left yet (#1225), or null. */
    private SeleniumSelectionAccess typedFilter;

    void typedFilter(SeleniumSelectionAccess comboBox) {
        typedFilter = comboBox;
    }

    /**
     * Whether a combo box may still be open with a filter the test typed; no longer after this. Only then does a pick
     * ask the browser, so that the others cost no round trip more.
     */
    boolean takeTypedFilter() {
        boolean typed = typedFilter != null;
        typedFilter = null;
        return typed;
    }

    @Override
    public void leaveTypedFilter(UnifiedElement actedOn) {
        if (typedFilter != null && typedFilter.leaveFor(((SeleniumElement) actedOn).webElement())) {
            typedFilter = null;
        }
    }

    /** Waits until Vaadin has handled every pending request (TestBench's waitForVaadin). */
    void waitForVaadin() {
        driver().getCommandExecutor().waitForVaadin();
    }

    /** The element as a TestBench element: what TestBench's own element classes wrap. */
    TestBenchElement testBench(WebElement element) {
        return element instanceof TestBenchElement tb ? tb
                : com.vaadin.testbench.TestBench.createElement(element, driver().getCommandExecutor());
    }

    // ---------------------------------------------------------------- finding

    /**
     * Lookups of the whole page: one script first asks the page which of them can match at all
     * ({@link BrowserQueries#PRESENT}), and only those are run (ADR 0027). Others, one by one.
     */
    @Override
    public List<List<UnifiedElement>> findEach(List<QuerySpec> specs) {
        if (!BrowserQueries.canAskPresence(specs)) {
            return specs.stream().map(this::find).toList();
        }
        Object present = js("return (" + BrowserQueries.PRESENT + ")(arguments[0]);",
                BrowserQueries.presenceSelectors(specs));
        return BrowserQueries.findPresent(specs, present, this::find);
    }

    @Override
    public List<UnifiedElement> find(QuerySpec spec) {
        return findElements(spec);
    }

    /** The batched view's script, with a grid's summary read as {@link SeleniumGridAccess} reads it (#840). */
    private static final String VIEW_FACTS = BrowserQueries.viewFactsScript(SeleniumGridAccess.SUMMARY);

    /**
     * The batched view in one round trip (#872): every lookup of the whole page runs in the script, as
     * {@link #viewLookup} says it, with its matches' facts read in the same script; any other lookup is found and
     * read on its own. The path is read from the {@code location.href} the same script returns, as
     * {@link #currentPath} reads the current URL (#880): the same address, as the adapter never enters a frame.
     */
    @Override
    public com.vaadin.testing.unified.spi.ViewFacts viewFacts(List<QuerySpec> specs) {
        List<BrowserQueries.ViewLookup> lookups = specs.stream().map(SeleniumSession::viewLookup).toList();
        com.vaadin.testing.unified.spi.ViewFacts read = lookups.stream()
                .allMatch(java.util.Objects::isNull) ? null
                : BrowserQueries.viewFacts(js("return (" + VIEW_FACTS + ")(arguments[0]);",
                        BrowserQueries.viewArg(lookups)), specs.size(), SeleniumGridAccess::header,
                        href -> pathOf(href, baseUrl));
        if (read == null) {
            return AdapterSession.super.viewFacts(specs);
        }
        List<List<com.vaadin.testing.unified.spi.ElementFacts>> facts = new ArrayList<>();
        for (int i = 0; i < specs.size(); i++) {
            List<com.vaadin.testing.unified.spi.ElementFacts> own = read.facts().get(i);
            List<UnifiedElement> found = own == null ? find(specs.get(i)) : null;
            facts.add(found == null ? own : found.isEmpty() ? List.of() : facts(found));
        }
        return new com.vaadin.testing.unified.spi.ViewFacts(read.path(), facts);
    }

    /**
     * A lookup of the whole page as the batched view's script runs it, finding what {@link #find} finds, in its
     * order: the light DOM's elements matching the selector with the filters CSS can express, outside closed overlay
     * hosts ({@link BrowserQueries#FIND}), that the support's {@link SeleniumComponents.Support#inclusion()} includes,
     * and, when filters are left, that pass {@link BrowserQueries#MATCH} on their
     * {@link SeleniumComponents.Support#contentProperty() content}. Null for a lookup in a scope or a Template.
     */
    static BrowserQueries.ViewLookup viewLookup(QuerySpec spec) {
        if (spec.parent() != null || spec.inTemplate() || spec.tag() == null) {
            return null;
        }
        SeleniumComponents.Support support = SeleniumComponents.of(spec.componentType());
        String tag = support.selector(spec.tag());
        if (tag == null) {
            return null;
        }
        return new BrowserQueries.ViewLookup(BrowserQueries.selector(tag, spec.filters()), false,
                String.join(",", SeleniumComponents.overlayHostTags()), support.inclusion(),
                BrowserQueries.remaining(spec.filters()).isEmpty() ? null
                        : BrowserQueries.match(spec.componentType(), spec.filters(), List.of()),
                support.contentProperty());
    }

    /** The facts script, with a grid's summary read as {@link SeleniumGridAccess} reads it (#840). */
    private static final String FACTS = BrowserQueries.factsScript(SeleniumGridAccess.SUMMARY);

    /**
     * All the elements in one script call: WebDriver passes a list of elements as one argument. The text and the
     * accessible name are read on what the user sees, the support's content (a notification's card, which the
     * Playwright adapter finds itself), as {@code withText(..)} and {@code getAccessibleName()} read them; the
     * rest on the component's own element (#740). A grid's summary is read with its facts.
     */
    @Override
    public List<com.vaadin.testing.unified.spi.ElementFacts> facts(List<UnifiedElement> elements) {
        if (!elements.stream().allMatch(SeleniumElement.class::isInstance)) {
            return AdapterSession.super.facts(elements);
        }
        List<WebElement> web = elements.stream().map(e -> ((SeleniumElement) e).webElement()).toList();
        List<WebElement> shown = elements.stream().map(e -> ((SeleniumElement) e).content()).toList();
        List<?> read = (List<?>) js("const facts = " + FACTS + ";"
                + " return arguments[0].map((e, i) => {"
                + "   const f = facts(e); const c = arguments[1][i];"
                + "   if (c && c !== e) { const s = facts(c); f[1] = s[1]; f[4] = s[4]; }"
                + "   return f; });", web, shown);
        return read.stream().map(r -> BrowserQueries.facts(r, SeleniumGridAccess::header)).toList();
    }

    @Override
    public List<String> consoleErrors() {
        return browser.consoleErrors();
    }

    @Override
    public List<com.vaadin.testing.unified.spi.ConsoleMessage> consoleMessages() {
        return browser.consoleMessages();
    }

    /**
     * Selenium has no trace and doesn't see the browser's network requests; the console only where the driver
     * gives its log, as Chrome's does.
     */
    @Override
    public Map<com.vaadin.testing.unified.spi.ReplayEvidence, String> leftOutOfReplay() {
        Map<com.vaadin.testing.unified.spi.ReplayEvidence, String> leftOut = new java.util.EnumMap<>(
                com.vaadin.testing.unified.spi.ReplayEvidence.class);
        leftOut.put(com.vaadin.testing.unified.spi.ReplayEvidence.TRACE,
                "Selenium has no trace; Playwright records one");
        leftOut.put(com.vaadin.testing.unified.spi.ReplayEvidence.NETWORK,
                "Selenium doesn't see the browser's network requests; Playwright does");
        if (!browser.consoleReadable) {
            leftOut.put(com.vaadin.testing.unified.spi.ReplayEvidence.CONSOLE,
                    "this browser's driver gives Selenium no console log; Chrome's does");
        }
        return leftOut;
    }

    @Override
    public String browserName() {
        Object wrapped = driver.getWrappedDriver();
        return wrapped instanceof org.openqa.selenium.HasCapabilities c ? c.getCapabilities().getBrowserName() : null;
    }

    private List<UnifiedElement> findElements(QuerySpec spec) {
        SeleniumComponents.Support support = SeleniumComponents.of(spec.componentType());
        String tag = spec.tag() == null ? null : support.selector(spec.tag());
        if (tag == null) {
            throw new IllegalArgumentException(spec.componentType().getName()
                    + " has no @Tag; set @UnifiedComponent(tag = \"...\")");
        }
        // what CSS can express goes into the selector; the rest is checked in the page, for every candidate in
        // one round trip
        String selector = BrowserQueries.selector(tag, spec.filters());
        List<Map<String, Object>> remaining = BrowserQueries.remaining(spec.filters());
        String overlayHosts = String.join(",", SeleniumComponents.overlayHostTags());
        List<SearchContext> roots = spec.parent() == null ? List.of(driver())
                : spec.inTemplate() ? List.of(((SeleniumElement) spec.parent()).webElement())
                : new ArrayList<>(((SeleniumElement) spec.parent()).roots());
        List<UnifiedElement> result = new ArrayList<>();
        try {
            for (SearchContext root : roots) {
                List<WebElement> candidates = new ArrayList<>();
                // the content of a closed overlay host is left out in the same call (#706)
                for (WebElement candidate : spec.inTemplate() ? inTemplate((WebElement) root, selector, overlayHosts)
                        : candidates(root, selector, overlayHosts)) {
                    if (support.include(candidate, this)) {
                        candidates.add(candidate);
                    }
                }
                List<WebElement> matching = candidates;
                if (!remaining.isEmpty() && !candidates.isEmpty()) {
                    matching = new ArrayList<>();
                    // the rest of the filters check what the user sees, e.g. a notification's card
                    List<WebElement> contents = candidates.stream().map(c -> support.content(c, this)).toList();
                    // no TestBench filter on textContent or accessible name, nor in one round trip: #165, #21
                    for (Object i : (List<?>) js("return (" + BrowserQueries.MATCH + ")(arguments[0], arguments[1]);",
                            contents, BrowserQueries.match(spec.componentType(), spec.filters(), List.of()))) {
                        matching.add(candidates.get(((Number) i).intValue()));
                    }
                }
                for (WebElement candidate : matching) {
                    result.add(new SeleniumElement(this, candidate, support));
                }
            }
        } catch (StaleElementReferenceException | StaleElementException e) {
            // Vaadin re-rendered a candidate while it was checked: not ready yet, the core queries again
            throw new StaleElementException("An element went stale while finding " + selector, e);
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<UnifiedElement> findTemplates(UnifiedElement parent, boolean inTemplate) {
        WebElement scope = parent == null ? null : ((SeleniumElement) parent).webElement();
        SeleniumComponents.Support support = SeleniumComponents.of(Component.class);
        return ((List<WebElement>) js("return (" + BrowserQueries.TEMPLATES + ")(arguments[0], arguments[1]);",
                scope, inTemplate)).stream().map(e -> (UnifiedElement) new SeleniumElement(this, e, support)).toList();
    }

    /**
     * The candidates under a root (the page, or a scope's element), in one round trip as {@code findElements(..)}
     * takes, leaving out the content of closed overlay hosts ({@link BrowserQueries#FIND}).
     */
    @SuppressWarnings("unchecked")
    private List<WebElement> candidates(SearchContext root, String selector, String overlayHosts) {
        return (List<WebElement>) js("return (" + BrowserQueries.FIND + ")(arguments[0], arguments[1], arguments[2]);",
                root instanceof WebElement element ? element : null, selector, overlayHosts);
    }

    /**
     * The candidates inside a Template the test entered, in one round trip ({@link BrowserQueries#FIND_IN_TEMPLATE}).
     */
    @SuppressWarnings("unchecked")
    private List<WebElement> inTemplate(WebElement host, String selector, String overlayHosts) {
        return (List<WebElement>) js("return (" + BrowserQueries.FIND_IN_TEMPLATE
                + ")(arguments[0], arguments[1], arguments[2]);", host, selector, overlayHosts);
    }

    // ---------------------------------------------------------------- navigation

    @Override
    public void navigate(Class<? extends Component> view) {
        open(RoutePaths.pathOf(view, RouteParameters.empty()));
    }

    @Override
    public void navigate(Class<? extends Component> view, Object urlParameter) {
        open(RoutePaths.pathOf(view, urlParameter));
    }

    @Override
    public void navigate(Class<? extends Component> view, RouteParameters parameters) {
        open(RoutePaths.pathOf(view, parameters));
    }

    @Override
    public void navigate(Class<? extends Component> view, RouteParameters parameters, QueryParameters query) {
        open(RoutePaths.pathOf(view, parameters, query));
    }

    @Override
    public void navigate(String path) {
        if (path.matches("^[a-zA-Z][a-zA-Z0-9+.-]*://.*")) {
            driver().get(path);
            waitForVaadin();
        } else {
            open(path.startsWith("/") ? path.substring(1) : path);
        }
    }

    private void open(String path) {
        driver().get(baseUrl + "/" + path);
        waitForVaadin();
    }

    @Override
    public void reload() {
        driver().navigate().refresh();
        waitForVaadin();
    }

    @Override
    public void goBack() {
        driver().navigate().back();
        waitForVaadin();
    }

    @Override
    public void goForward() {
        driver().navigate().forward();
        waitForVaadin();
    }

    @Override
    public boolean isAt(Class<? extends Component> view) {
        if (!CurrentView.hasRoute(view)) {
            return CurrentView.shows(askApp(CurrentView.PATH), view);
        }
        return RoutePaths.matches(view, currentPath());
    }

    /** The window size the server last heard for the page's UI (#760), from the app's test-only endpoint. */
    @Override
    public Optional<com.vaadin.testing.unified.ViewportSize> heardViewport() {
        return com.vaadin.testing.unified.internal.HeardViewport.parse(
                askApp(com.vaadin.testing.unified.internal.HeardViewport.PATH));
    }

    /** A test-only endpoint's answer for the page's UI, or null (no Vaadin UI, or no endpoint). */
    private String askApp(String path) {
        // the UI id from TestBench: #166
        return (String) ((JavascriptExecutor) driver()).executeAsyncScript(
                "const done = arguments[arguments.length - 1];"
                        + "(" + CurrentView.SCRIPT + ")(arguments[0]).then(done, () => done(null));",
                baseUrl + path);
    }

    @Override
    public String currentPath() {
        return pathOf(driver().getCurrentUrl(), baseUrl);
    }

    /**
     * The path in the page's address {@code url} relative to the base URL, without leading or trailing slash or
     * query string: what {@link #currentPath} reads from the current URL, and the batched view from the
     * {@code location.href} its one script returns (#880). It throws for an address without a path.
     */
    static String pathOf(String url, String baseUrl) {
        String path = URI.create(url).getPath();
        String basePath = URI.create(baseUrl).getPath();
        if (basePath != null && !basePath.isEmpty() && path.startsWith(basePath)) {
            path = path.substring(basePath.length());
        }
        while (path.startsWith("/")) {
            path = path.substring(1);
        }
        while (path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        return path;
    }

    @Override
    public Optional<String> queryParameter(String name) {
        String query = URI.create(driver().getCurrentUrl()).getRawQuery();
        if (query == null) {
            return Optional.empty();
        }
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            if (URLDecoder.decode(kv[0], StandardCharsets.UTF_8).equals(name)) {
                return Optional.of(kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "");
            }
        }
        return Optional.empty();
    }

    @Override
    public String currentUrl() {
        return driver().getCurrentUrl();
    }

    /** What the browser told through WebDriver BiDi, for all its windows (#1131). */
    @Override
    public List<String> requestedUrls() {
        return browser.requestedUrls();
    }

    @Override
    public String title() {
        return driver().getTitle();
    }

    // ---------------------------------------------------------------- windows

    /** A new tab of the same browser: same cookies, so the same HTTP and Vaadin session. */
    @Override
    public AdapterSession openWindow() {
        driver().switchTo().newWindow(WindowType.TAB);
        browser.current = driver.getWindowHandle();
        return new SeleniumSession(browsers, local, browser, baseUrl, timeout, browser.current, false, null);
    }

    /**
     * A window of this browser that wasn't there when the watch started: the window this page opened (#1129). The
     * browser tells no opener, so a window another of the test's pages opens meanwhile would be taken too: the core
     * runs one action while it watches.
     */
    @Override
    public com.vaadin.testing.unified.spi.WindowWatch watchWindows() {
        java.util.Set<String> before = java.util.Set.copyOf(driver().getWindowHandles());
        return new com.vaadin.testing.unified.spi.WindowWatch() {
            private SeleniumSession window;

            @Override
            public AdapterSession opened() {
                if (window == null) {
                    Optional<String> opened = driver.getWindowHandles().stream().filter(h -> !before.contains(h))
                            .findFirst();
                    if (opened.isEmpty()) {
                        return null;
                    }
                    window = new SeleniumSession(browsers, local, browser, baseUrl, timeout, opened.get(), false,
                            null);
                }
                // a new window shows about:blank until its page starts loading
                if (!Boolean.TRUE.equals(window.js("return document.readyState === 'complete'"
                        + " && location.href !== 'about:blank';"))) {
                    return null;
                }
                window.waitForVaadin();
                return window;
            }

            @Override
            public void close() {
            }
        };
    }

    /** A browser of its own (own cookies, own session), logged in through the test-only endpoint. */
    @Override
    public AdapterSession openAsUser(String username, String... roles) {
        String loginUrl = LoginSupport.userUrl(baseUrl, username, roles);
        SeleniumSession session = newBrowser();
        session.logIn(loginUrl);
        return session;
    }

    /** A browser of its own (own cookies, own session) with nobody signed in. */
    @Override
    public AdapterSession openNewSession() {
        return newBrowser();
    }

    private SeleniumSession newBrowser() {
        SeleniumSession session = new SeleniumSession(browsers, local, new Browser(browsers.get()), baseUrl, timeout, true,
                null);
        children.add(session);
        return session;
    }

    /** Opens the test-only login URL: the browser's session belongs to that user afterwards. */
    void logIn(String loginUrl) {
        driver().get(loginUrl);
        String body = driver().findElement(By.tagName("body")).getText();
        if (!body.startsWith("Logged in as ")) {
            throw new IllegalStateException("Test login failed: " + body);
        }
    }

    // ---------------------------------------------------------------- the rest

    @Override
    public void sync() {
        // nothing to flush: the browser runs on its own
    }

    /** Waits for Flow to change the address bar after a navigation it handled, then for the round trip that may start. */
    @Override
    public void settle() {
        try {
            ((JavascriptExecutor) driver()).executeAsyncScript("const done = arguments[arguments.length - 1];"
                    + "(" + BrowserQueries.SETTLE_NAVIGATION + ")(arguments[0]).then(() => done(null), () => done(null));",
                    BrowserQueries.SETTLE_NAVIGATION_CAP);
        } catch (org.openqa.selenium.WebDriverException e) {
            // the action loaded another page: nothing of Flow's left to wait for in this one
        }
        waitForVaadin();
    }

    @Override
    public void pressKey(String key) {
        new Actions(driver()).sendKeys(SeleniumKeys.chord(key)).perform();
        waitForVaadin();
    }

    /** The first Firefox whose WebDriver BiDi sets an exact Viewport ({@code browsingContext.setViewport}). */
    static final int FIREFOX_WITH_VIEWPORT = 132;

    /**
     * Exact, for this tab only, any size, through WebDriver BiDi's {@code browsingContext.setViewport}, on Chrome and
     * Firefox: the page sees an emulated Viewport inside the browser's window (ADR 0011). A window handle is its BiDi
     * browsing context. A browser without BiDi refuses with its reason.
     */
    @Override
    public void setViewport(com.vaadin.testing.unified.ViewportSize size) {
        Object raw = driver().getWrappedDriver();
        if (!(raw instanceof org.openqa.selenium.bidi.HasBiDi bidi)
                || !(raw instanceof org.openqa.selenium.HasCapabilities withCapabilities)) {
            throw new UnsupportedOperationException("This browser's driver has no WebDriver BiDi");
        }
        org.openqa.selenium.Capabilities capabilities = withCapabilities.getCapabilities();
        String refusal = viewportRefusal(capabilities.getBrowserName(), capabilities.getBrowserVersion(),
                capabilities.getCapability("webSocketUrl") instanceof String);
        if (refusal != null) {
            throw new UnsupportedOperationException(refusal);
        }
        new org.openqa.selenium.bidi.browsingcontext.BrowsingContext((org.openqa.selenium.WebDriver) bidi, handle)
                .setViewport(size.width(), size.height());
    }

    /**
     * Why this browser can't have an exact Viewport, or null when it can: it needs WebDriver BiDi, which a browser
     * started without {@code webSocketUrl} (an old browser, a grid without BiDi) lacks, and Firefox 132 or later.
     */
    static String viewportRefusal(String browserName, String browserVersion, boolean bidi) {
        String name = "firefox".equalsIgnoreCase(browserName) ? "Firefox" : "chrome".equalsIgnoreCase(browserName)
                ? "Chrome" : browserName;
        if (!bidi) {
            return "This " + name + " has no WebDriver BiDi (webSocketUrl)";
        }
        if ("Firefox".equals(name)) {
            int major = major(browserVersion);
            if (major >= 0 && major < FIREFOX_WITH_VIEWPORT) {
                return "Viewport control needs Firefox " + FIREFOX_WITH_VIEWPORT + " or later, this is " + major;
            }
        }
        return null;
    }

    private static int major(String version) {
        try {
            return Integer.parseInt(version.split("\\.")[0]);
        } catch (RuntimeException e) {
            return -1;
        }
    }

    /** The core's layout script, unchanged, with the subject's WebElement (ADR 0011). One round trip. */
    @Override
    public String measureLayout(java.util.List<com.vaadin.testing.unified.spi.LayoutScript.Target> targets,
            com.vaadin.testing.unified.UnifiedElement subject) {
        Object element = subject instanceof SeleniumElement e ? e.webElement() : null;
        return (String) js("return (" + com.vaadin.testing.unified.spi.LayoutScript.SOURCE
                + ")([arguments[0], arguments[1]])", com.vaadin.testing.unified.spi.LayoutScript.argument(targets),
                element);
    }

    @Override
    public void screenshot(Path file) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.write(file, driver().getScreenshotAs(OutputType.BYTES));
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /** A screenshot of the window, with where it shows the failed step's Step Target. */
    @Override
    public com.vaadin.testing.unified.spi.Evidence writeFailureEvidence(Path directory, String name, com.vaadin.testing.unified.UnifiedElement target)
            throws java.io.IOException {
        return new com.vaadin.testing.unified.spi.Evidence(List.of(screenshotInto(directory, name)), highlight(target));
    }

    private Path screenshotInto(Path directory, String name) throws java.io.IOException {
        Files.createDirectories(directory);
        Path file = directory.resolve(name + ".png");
        Files.write(file, driver().getScreenshotAs(OutputType.BYTES));
        return file;
    }

    /** A screenshot of the window after the step: a WebDriver round trip each, so only when asked for. */
    @Override
    public com.vaadin.testing.unified.spi.Evidence writeStepSnapshot(Path directory, String name,
            com.vaadin.testing.unified.UnifiedElement target) throws java.io.IOException {
        return new com.vaadin.testing.unified.spi.Evidence(List.of(screenshotInto(directory, name)), highlight(target));
    }

    /** The Step Target's box in the window's screenshot, in fractions of it; null without a target. */
    private com.vaadin.testing.unified.spi.Highlight highlight(com.vaadin.testing.unified.UnifiedElement target) {
        if (!(target instanceof SeleniumElement element)) {
            return null;
        }
        Object result;
        try {
            result = ((JavascriptExecutor) driver()).executeScript(TARGET_BOX, element.webElement());
        } catch (org.openqa.selenium.StaleElementReferenceException e) {
            return com.vaadin.testing.unified.spi.Highlight.gone(); // removed from the page
        } catch (RuntimeException e) {
            return null; // the screenshot is kept without a box: a highlight never costs the snapshot
        }
        if (!(result instanceof List<?> box) || box.size() != 6) {
            return com.vaadin.testing.unified.spi.Highlight.gone();
        }
        return com.vaadin.testing.unified.spi.Highlight.of(number(box.get(0)), number(box.get(1)), number(box.get(2)),
                number(box.get(3)), number(box.get(4)), number(box.get(5)));
    }

    private static double number(Object value) {
        return ((Number) value).doubleValue();
    }

    /**
     * The element's box in the viewport, in pixels, and the viewport's size: [left, top, width, height, viewport
     * width, viewport height]; null when it is no longer on the page or not shown.
     */
    private static final String TARGET_BOX = """
            const e = arguments[0];
            if (!e.isConnected || !e.checkVisibility()) return null;
            const r = e.getBoundingClientRect();
            return [r.left, r.top, r.width, r.height, innerWidth, innerHeight];""";

    @Override
    public <T> Optional<T> unwrap(Class<T> type) {
        if (type == LocalBrowser.class) { // package-private: for the TestBench Escape Hatch only
            return Optional.of(type.cast(local));
        }
        if (type.isInstance(driver())) {
            return Optional.of(type.cast(driver()));
        }
        Object wrapped = driver.getWrappedDriver();
        return type.isInstance(wrapped) ? Optional.of(type.cast(wrapped)) : Optional.empty();
    }

    @Override
    public void close() {
        for (SeleniumSession child : children) {
            child.close();
        }
        if (ownsDriver) {
            browser.stopRecordingRequests();
        }
        if (ownsDriver && release != null) {
            release.run(); // a shared browser: cleaned for the next test
        } else if (ownsDriver) {
            driver.quit(); // closes the windows opened from this one too
        } else {
            driver().close();
            browser.current = null;
        }
    }

    // ---------------------------------------------------------------- a Replay for a person (#778)

    /**
     * A new window of this browser, beside the test's, then back to the test's window. It shares the browser's
     * profile, which holds nothing of the console page's loopback address; the shared browser's cleaning closes it.
     */
    @Override
    public java.util.function.BooleanSupplier openSideWindow(String url) {
        try {
            driver();
            String side = driver.switchTo().newWindow(WindowType.WINDOW).getWindowHandle();
            browser.current = side;
            driver.get(url);
            driver();
            return () -> {
                try {
                    return driver.getWindowHandles().contains(side);
                } catch (org.openqa.selenium.WebDriverException e) {
                    return false;
                }
            };
        } catch (org.openqa.selenium.WebDriverException e) {
            return null;
        }
    }

    /** The test's window is gone from the browser's, or the browser itself: its session no longer answers. */
    @Override
    public boolean windowClosed() {
        try {
            return !driver.getWindowHandles().contains(handle);
        } catch (org.openqa.selenium.WebDriverException e) {
            return true;
        }
    }

    @Override
    public boolean spotlight(com.vaadin.testing.unified.UnifiedElement target) {
        if (!(target instanceof SeleniumElement element)) {
            return false;
        }
        try {
            js("(" + com.vaadin.testing.unified.spi.Spotlight.SHOW + ")(arguments[0])", element.webElement());
            return true;
        } catch (org.openqa.selenium.WebDriverException e) {
            return false;
        }
    }

    @Override
    public void clearSpotlight() {
        try {
            js("(" + com.vaadin.testing.unified.spi.Spotlight.CLEAR + ")()");
        } catch (org.openqa.selenium.WebDriverException e) {
            // the window is gone, or navigating: no spotlight left to take away
        }
    }

    /** A Flow notification closes {@code duration} ms after it opens, on a timer in the page (#1072). */
    @Override
    public boolean notificationsCloseOnATimer() {
        return true;
    }

    @Override
    public void keepNotificationsOpen() {
        try {
            js("(" + com.vaadin.testing.unified.spi.HeldNotifications.KEEP_OPEN + ")()");
        } catch (org.openqa.selenium.WebDriverException e) {
            // the window is gone, or navigating: no notification to keep open
        }
    }

    @Override
    public void letNotificationsClose() {
        try {
            js("(" + com.vaadin.testing.unified.spi.HeldNotifications.LET_CLOSE + ")()");
        } catch (org.openqa.selenium.WebDriverException e) {
            // the window is gone, or navigating: its notifications went with it
        }
    }

    @Override
    public boolean startPick(List<UnifiedElement> targets, List<String> labels) {
        List<WebElement> elements = new ArrayList<>();
        for (UnifiedElement target : targets) {
            WebElement element = null;
            if (target instanceof SeleniumElement selenium) {
                try {
                    element = selenium.webElement();
                } catch (org.openqa.selenium.WebDriverException | StaleElementException e) {
                    // gone since it was listed: it can't be picked
                }
            }
            elements.add(element);
        }
        try {
            js("(" + com.vaadin.testing.unified.spi.Pick.START + ")({targets: arguments[0], labels: arguments[1]})",
                    elements, labels);
            return true;
        } catch (org.openqa.selenium.WebDriverException | StaleElementException e) {
            stopPick();
            return false;
        }
    }

    @Override
    public int handActions() {
        try {
            Object seen = js("return (" + com.vaadin.testing.unified.spi.HandActions.COUNT + ")()");
            return seen instanceof Number n ? n.intValue() : -1;
        } catch (org.openqa.selenium.WebDriverException | StaleElementException e) {
            // the window is gone, or navigating: it is asked again on the next look
            return -1;
        }
    }

    @Override
    public int picked() {
        try {
            Object state = js("return (" + com.vaadin.testing.unified.spi.Pick.STATE + ")()");
            return state instanceof Number n ? n.intValue() : com.vaadin.testing.unified.spi.Pick.CANCELLED;
        } catch (org.openqa.selenium.WebDriverException | StaleElementException e) {
            return com.vaadin.testing.unified.spi.Pick.CANCELLED;
        }
    }

    @Override
    public void stopPick() {
        try {
            js("(" + com.vaadin.testing.unified.spi.Pick.STOP + ")()");
        } catch (org.openqa.selenium.WebDriverException | StaleElementException e) {
            // the window is gone, or navigating: nothing left to stop
        }
    }
}
