package com.vaadin.testing.unified.playwright;

import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.internal.BrowserQueries;
import com.vaadin.testing.unified.internal.CurrentView;
import com.vaadin.testing.unified.spi.AdapterSession;
import com.vaadin.testing.unified.spi.ConsoleMessage;
import com.vaadin.testing.unified.spi.Filter;
import com.vaadin.testing.unified.spi.QuerySpec;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import org.vaadin.addons.dramafinder.AutoWait;
import org.vaadin.addons.dramafinder.RouteNavigation;
import org.vaadin.addons.dramafinder.VaadinClient;
import org.vaadin.addons.dramafinder.element.GenericElement;
import org.vaadin.addons.dramafinder.element.VaadinElement;
import org.vaadin.addons.dramafinder.element.query.ElementQueries;
import org.vaadin.addons.dramafinder.element.query.TagQuery;

/** One test on Playwright: one browser context and page. */
final class PlaywrightSession implements AdapterSession {

    private final BrowserContext context;
    private final Page page;
    private final String baseUrl;

    private final boolean ownsContext;
    /** Gives the browser back to the run when this test's session closes; nothing for a window or second user. */
    private final Runnable release;
    private final java.util.List<PlaywrightSession> children = new ArrayList<>();

    private final double timeoutMillis;
    /** Whether the context records a trace ({@code vaadin.testing.playwright.trace}), and when to keep it. */
    private final TraceMode trace;
    /** How fast this window acts: the test's own speed unless a Product Video slows it (#1101). */
    private final PlaywrightPace pace = new PlaywrightPace();

    /** The combo box the test typed a filter into and hasn't left yet (#1225), or null. */
    private PlaywrightSelectionAccess typedFilter;

    void typedFilter(PlaywrightSelectionAccess comboBox) {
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
        if (typedFilter != null && typedFilter.leaveFor(((PlaywrightElement) actedOn).locator())) {
            typedFilter = null;
        }
    }

    /** How fast this window acts (#1101). */
    PlaywrightPace pace() {
        return pace;
    }

    /** {@code vaadin.testing.playwright.trace}: {@code off} (default), {@code on}, or {@code on-failure}. */
    enum TraceMode {
        OFF, ON, ON_FAILURE;

        static TraceMode parse(String value) {
            return switch (value.trim().toLowerCase(java.util.Locale.ROOT)) {
                case "", "off", "false" -> OFF;
                case "on", "true" -> ON;
                case "on-failure", "retain-on-failure" -> ON_FAILURE;
                default -> throw new IllegalArgumentException(PlaywrightAdapter.TRACE
                        + ": expected off, on or on-failure, got " + value);
            };
        }
    }

    PlaywrightSession(BrowserContext context, Page page, String baseUrl, double timeoutMillis, TraceMode trace,
            Runnable release) {
        this(context, page, baseUrl, timeoutMillis, true, trace, release, recordRequests(context));
    }

    /** A page of its own context ({@code ownsContext}), whose requests it records, or another page of this one's. */
    private PlaywrightSession(BrowserContext context, Page page, String baseUrl, double timeoutMillis,
            boolean ownsContext, TraceMode trace, java.util.Set<String> requested) {
        this(context, page, baseUrl, timeoutMillis, ownsContext, trace, () -> {}, requested);
    }

    private PlaywrightSession(BrowserContext context, Page page, String baseUrl, double timeoutMillis,
            boolean ownsContext, TraceMode trace, Runnable release, java.util.Set<String> requested) {
        this.release = release;
        this.requested = requested;
        this.context = context;
        this.page = page;
        this.baseUrl = baseUrl;
        this.timeoutMillis = timeoutMillis;
        this.ownsContext = ownsContext;
        this.trace = trace;
        page.onConsoleMessage(message -> {
            String level = switch (message.type()) {
                case "error" -> "ERROR";
                case "warning" -> "WARN";
                case "debug", "trace" -> "DEBUG";
                default -> "INFO";
            };
            if (level.equals("ERROR")) {
                // "Failed to load resource: … 404" doesn't say which one: the location does
                String location = message.location() == null ? "" : message.location().replaceFirst("(:\\d+){1,2}$", "");
                // every browser asks for /favicon.ico by itself; an application without one did nothing wrong
                if (!location.endsWith("/favicon.ico")) {
                    console.add(new ConsoleMessage(level, message.text() + (location.isBlank()
                            || message.text().contains(location) ? "" : " (" + location + ")")));
                }
            } else {
                console.add(new ConsoleMessage(level, message.text()));
            }
        });
        page.onPageError(error -> console.add(new ConsoleMessage("ERROR", error)));
    }

    /**
     * What the page logged to its console, and the exceptions no script caught, since they were last read: every
     * message, which a Replay keeps ({@link #consoleMessages()}), and of which other tests keep the errors.
     */
    private final List<ConsoleMessage> console = java.util.Collections.synchronizedList(new java.util.ArrayList<>());

    private List<ConsoleMessage> drainConsole() {
        synchronized (console) {
            List<ConsoleMessage> messages = List.copyOf(console);
            console.clear();
            return messages;
        }
    }

    @Override
    public List<String> consoleErrors() {
        return drainConsole().stream().filter(m -> m.level().equals("ERROR")).map(ConsoleMessage::text).toList();
    }

    @Override
    public List<ConsoleMessage> consoleMessages() {
        return drainConsole();
    }

    /** Playwright records every kind of evidence a Replay asks for. */
    @Override
    public java.util.Map<com.vaadin.testing.unified.spi.ReplayEvidence, String> leftOutOfReplay() {
        return java.util.Map.of();
    }

    /**
     * The URLs this session's browser context requested, its windows' and workers' included, once each, in order: for
     * {@code hasNoRequestsOutside(..)} (#1131). Shared by the pages of the context.
     */
    private final java.util.Set<String> requested;

    /** Starts recording the URLs {@code context} requests, from its first page on (#1131). */
    private static java.util.Set<String> recordRequests(BrowserContext context) {
        java.util.Set<String> requested = java.util.Collections.synchronizedSet(new java.util.LinkedHashSet<>());
        context.onRequest(request -> requested.add(request.url()));
        return requested;
    }

    @Override
    public List<String> requestedUrls() {
        try {
            // Playwright hands over its events during a call: one round trip, for the requests sent until now
            page.evaluate("0");
        } catch (com.microsoft.playwright.PlaywrightException e) {
            // the page is closed: its requests were handed over before
        }
        synchronized (requested) {
            return List.copyOf(requested);
        }
    }

    /** The network requests of this test's context, for a Replay; null when they aren't recorded. */
    private NetworkLog network;

    /**
     * Records the network requests of this session's browser context, its windows' included, into
     * {@code network.txt} when the test ends: for the scenario a Replay replays (ADR 0026).
     */
    void recordNetwork() {
        network = new NetworkLog(baseUrl);
        context.onRequest(network::started);
        context.onResponse(network::responded);
        context.onRequestFinished(network::finished);
        context.onRequestFailed(network::failed);
    }

    /** A new page in the same browser context: same cookies, so the same HTTP and Vaadin session. */
    @Override
    public AdapterSession openWindow() {
        Page second = context.newPage();
        // the same context, so the same trace
        return new PlaywrightSession(context, second, baseUrl, timeoutMillis, false, trace, requested);
    }

    /**
     * The pages this page opens, by its {@code popup} event: also one opened with {@code noopener}, which has no
     * opener to tell (#1129). The context's other pages, such as another window's, aren't this page's.
     */
    @Override
    public com.vaadin.testing.unified.spi.WindowWatch watchWindows() {
        List<Page> popups = java.util.Collections.synchronizedList(new ArrayList<>());
        java.util.function.Consumer<Page> listener = popups::add;
        page.onPopup(listener);
        return new com.vaadin.testing.unified.spi.WindowWatch() {
            @Override
            public AdapterSession opened() {
                if (popups.isEmpty()) {
                    try {
                        // lets Playwright deliver the page's events meanwhile
                        page.waitForCondition(() -> !popups.isEmpty(),
                                new Page.WaitForConditionOptions().setTimeout(200));
                    } catch (com.microsoft.playwright.TimeoutError e) {
                        return null;
                    }
                }
                Page popup = popups.get(0);
                popup.waitForLoadState();
                AutoWait.waitForVaadinIdle(popup);
                // the same context, so the same trace, and closed with it
                return new PlaywrightSession(context, popup, baseUrl, timeoutMillis, false, trace, requested);
            }

            @Override
            public void close() {
                page.offPopup(listener);
            }
        };
    }

    /** A new browser context (own cookies, own session), logged in through the test-only endpoint. */
    @Override
    public AdapterSession openAsUser(String username, String... roles) {
        String loginUrl = LoginSupport.userUrl(baseUrl, username, roles);
        PlaywrightSession session = newContext();
        session.logIn(loginUrl);
        return session;
    }

    /** A new browser context (own cookies, own session) with nobody signed in. */
    @Override
    public AdapterSession openNewSession() {
        return newContext();
    }

    private PlaywrightSession newContext() {
        BrowserContext other = context.browser().newContext();
        other.setDefaultTimeout(timeoutMillis);
        // a context of its own: not traced
        PlaywrightSession session = new PlaywrightSession(other, other.newPage(), baseUrl, timeoutMillis, true,
                TraceMode.OFF, recordRequests(other));
        children.add(session);
        return session;
    }

    /** Opens the test-only login URL: the browser context's session belongs to that user afterwards. */
    void logIn(String loginUrl) {
        com.microsoft.playwright.Response response = page.navigate(loginUrl);
        if (response == null || !response.ok()) {
            throw new IllegalStateException("Test login failed: " + (response == null ? "no response" : response.status()
                    + " " + response.text()));
        }
    }

    Page page() {
        return page;
    }

    // ---------------------------------------------------------------- finding

    @Override
    public List<UnifiedElement> find(QuerySpec spec) {
        PlaywrightComponents.Support support = PlaywrightComponents.of(spec.componentType());
        Locator scope = spec.parent() == null ? null : ((PlaywrightElement) spec.parent()).locator();
        if (spec.inTemplate()) {
            return findInTemplate(support, scope, spec);
        }
        if (support.dramafinderElement() != null) {
            return findWithDramafinder(support, scope, spec);
        }
        if (spec.tag() == null) {
            throw new IllegalArgumentException(spec.componentType().getName()
                    + " has no @Tag; set @UnifiedComponent(tag = \"...\")");
        }
        // Dramafinder's tag query takes the filters CSS can express; the rest are checked in the page with the
        // Unified API's matching, for every candidate in one round trip: no browser call per element, and no
        // element detaching between two calls.
        if (BrowserQueries.isTagList(spec.tag())) {
            // several tags (UnifiedLogin): Dramafinder's tag query takes one, so a plain CSS locator, with the
            // filters CSS can express, as findInTemplate builds it
            String selector = BrowserQueries.selector(spec.tag(), spec.filters());
            return matching(support, scope == null ? page.locator(selector) : scope.locator(selector), spec);
        }
        // "*" (VaadinElement.ANY_TAG) queries every light-DOM element, whatever its tag
        TagQuery<GenericElement> query = scope == null ? ElementQueries.find(page, spec.tag())
                : ElementQueries.find(scope, spec.tag());
        for (Filter f : spec.filters()) {
            if (BrowserQueries.selectorPart(f) != null) {
                query = switch (f.kind()) {
                    case ID -> query.withId(f.value());
                    case TEST_ID -> query.withTestId(f.value());
                    case CLASS_NAME -> query.withClassName(f.value());
                    case THEME -> query.withTheme(f.value());
                    case ATTRIBUTE -> query.withAttribute(f.name(), f.value());
                    default -> throw new IllegalStateException("Not a CSS filter: " + f);
                };
            }
        }
        return matching(support, query.getLocator(), spec);
    }

    /**
     * Lookups of the whole page: one script first asks the page which of them can match at all
     * ({@link BrowserQueries#PRESENT}), and only those are run (ADR 0027). Others, one by one.
     */
    @Override
    public List<List<UnifiedElement>> findEach(List<QuerySpec> specs) {
        UnifiedElement parent = specs.isEmpty() ? null : specs.get(0).parent();
        if (parent instanceof PlaywrightElement template && BrowserQueries.canAskPresenceInTemplate(specs, parent)) {
            return findEachInTemplate(template.locator(), specs);
        }
        if (!BrowserQueries.canAskPresence(specs)) {
            return specs.stream().map(this::find).toList();
        }
        Object present = page.evaluate(BrowserQueries.PRESENT, BrowserQueries.presenceSelectors(specs));
        return BrowserQueries.findPresent(specs, present, this::find);
    }

    /**
     * Lookups inside one Template, as the View Diffs' view reads a Template a step acted in: one script first asks
     * which of them can match at all ({@link BrowserQueries#PRESENT_IN_TEMPLATE}), and only those are run, with one
     * handle on the Template for all of them. Without that answer, one by one.
     */
    private List<List<UnifiedElement>> findEachInTemplate(Locator template, List<QuerySpec> specs) {
        Object present = template.evaluateAll(BrowserQueries.PRESENT_IN_TEMPLATE,
                BrowserQueries.presenceSelectors(specs));
        if (!(present instanceof List<?> flags) || flags.size() != specs.size()) {
            return specs.stream().map(this::find).toList();
        }
        com.microsoft.playwright.ElementHandle host = null;
        try {
            List<List<UnifiedElement>> found = new ArrayList<>();
            for (int i = 0; i < specs.size(); i++) {
                if (Boolean.FALSE.equals(flags.get(i))) {
                    found.add(List.of());
                    continue;
                }
                if (host == null) {
                    host = template.elementHandle();
                }
                found.add(findInTemplate(PlaywrightComponents.of(specs.get(i).componentType()), template,
                        specs.get(i), host));
            }
            return found;
        } finally {
            if (host != null) {
                host.dispose();
            }
        }
    }

    /**
     * The {@code candidates} that pass the filters CSS can't express, checked in the page with the Unified API's
     * matching, and that {@code support} includes.
     */
    private List<UnifiedElement> matching(PlaywrightComponents.Support support, Locator candidates, QuerySpec spec) {
        List<Integer> indices = new ArrayList<>();
        for (Object i : (List<?>) candidates.evaluateAll(BrowserQueries.MATCH,
                BrowserQueries.match(spec.componentType(), spec.filters(), PlaywrightComponents.overlayHostTags()))) {
            indices.add(((Number) i).intValue());
        }
        List<UnifiedElement> result = new ArrayList<>();
        for (int i : indices) {
            Locator locator = candidates.nth(i);
            if (support.include(locator)) {
                result.add(new PlaywrightElement(this, locator, null, support, candidates, i));
            }
        }
        return result;
    }

    /**
     * A lookup inside a Template the test entered (spec 04, "Templates"). Playwright's CSS enters every shadow root
     * under the Template, so the candidates are filtered in the page, in one round trip with the other filters
     * ({@link BrowserQueries#MATCH_IN_TEMPLATE}), down to what Selenium's query finds there.
     */
    private List<UnifiedElement> findInTemplate(PlaywrightComponents.Support support, Locator template,
            QuerySpec spec) {
        if (spec.tag() == null) {
            throw new IllegalArgumentException(spec.componentType().getName()
                    + " has no @Tag; set @UnifiedComponent(tag = \"...\")");
        }
        com.microsoft.playwright.ElementHandle host = template.elementHandle();
        try {
            return findInTemplate(support, template, spec, host);
        } finally {
            host.dispose();
        }
    }

    /** {@link #findInTemplate(PlaywrightComponents.Support, Locator, QuerySpec)} with a handle on the Template. */
    private List<UnifiedElement> findInTemplate(PlaywrightComponents.Support support, Locator template,
            QuerySpec spec, com.microsoft.playwright.ElementHandle host) {
        if (spec.tag() == null) {
            throw new IllegalArgumentException(spec.componentType().getName()
                    + " has no @Tag; set @UnifiedComponent(tag = \"...\")");
        }
        Locator candidates = template.locator(BrowserQueries.selector(spec.tag(), spec.filters()));
        Map<String, Object> arg = new java.util.HashMap<>(
                BrowserQueries.match(spec.componentType(), spec.filters(), PlaywrightComponents.overlayHostTags()));
        arg.put("host", host);
        List<UnifiedElement> result = new ArrayList<>();
        for (Object i : (List<?>) candidates.evaluateAll(BrowserQueries.MATCH_IN_TEMPLATE, arg)) {
            int index = ((Number) i).intValue();
            Locator locator = candidates.nth(index);
            if (support.include(locator)) {
                result.add(new PlaywrightElement(this, locator, dramafinderElement(support, locator), support,
                        candidates, index));
            }
        }
        return result;
    }

    /** One round trip: every element under the scope, kept in the page as {@link BrowserQueries#TEMPLATES} would. */
    @Override
    public List<UnifiedElement> findTemplates(UnifiedElement parent, boolean inTemplate) {
        Locator scope = parent == null ? null : ((PlaywrightElement) parent).locator();
        Locator candidates = scope == null ? page.locator("*") : scope.locator("*");
        com.microsoft.playwright.ElementHandle host = scope == null ? null : scope.elementHandle();
        PlaywrightComponents.Support support = PlaywrightComponents.of(Component.class);
        Map<String, Object> arg = new java.util.HashMap<>();
        arg.put("scope", host);
        arg.put("inTemplate", inTemplate);
        try {
            List<UnifiedElement> result = new ArrayList<>();
            for (Object i : (List<?>) candidates.evaluateAll(BrowserQueries.TEMPLATES_AMONG, arg)) {
                int index = ((Number) i).intValue();
                result.add(new PlaywrightElement(this, candidates.nth(index), null, support, candidates, index));
            }
            return result;
        } finally {
            if (host != null) {
                host.dispose();
            }
        }
    }

    /** Dramafinder's element of the component's type over {@code locator}, for the actions it offers; or null. */
    private static VaadinElement dramafinderElement(PlaywrightComponents.Support support, Locator locator) {
        Class<? extends VaadinElement> type = support.dramafinderElement();
        if (type == null) {
            return null;
        }
        try {
            return type.getConstructor(Locator.class).newInstance(locator);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(type.getName() + " has no constructor taking a Locator", e);
        }
    }

    /** The facts script, with a grid's summary read as {@link PlaywrightGridAccess} reads it (#840). */
    private static final String FACTS = BrowserQueries.factsScript(PlaywrightGridAccess.SUMMARY);

    /**
     * One round trip per query's candidates: elements found together are read by their index in one
     * {@code evaluateAll}; any other element is read on its own. A grid's summary is read with its facts.
     */
    @Override
    public List<com.vaadin.testing.unified.spi.ElementFacts> facts(List<UnifiedElement> elements) {
        com.vaadin.testing.unified.spi.ElementFacts[] facts = new com.vaadin.testing.unified.spi.ElementFacts[elements.size()];
        java.util.Map<Locator, List<Integer>> groups = new java.util.IdentityHashMap<>();
        for (int i = 0; i < elements.size(); i++) {
            if (elements.get(i) instanceof PlaywrightElement e && e.candidates() != null) {
                groups.computeIfAbsent(e.candidates(), k -> new ArrayList<>()).add(i);
            } else if (elements.get(i) instanceof PlaywrightElement e) {
                facts[i] = BrowserQueries.facts(e.locator().evaluate(FACTS), PlaywrightGridAccess::header);
            } else {
                facts[i] = com.vaadin.testing.unified.spi.ElementFacts.read(elements.get(i));
            }
        }
        groups.forEach((candidates, positions) -> {
            List<Integer> indices = positions.stream().map(p -> ((PlaywrightElement) elements.get(p)).index()).toList();
            List<?> read = (List<?>) candidates.evaluateAll(
                    "(els, idx) => idx.map(i => els[i] ? (" + FACTS + ")(els[i]) : null)", indices);
            for (int j = 0; j < positions.size(); j++) {
                Object one = j < read.size() ? read.get(j) : null;
                facts[positions.get(j)] = one == null ? null : BrowserQueries.facts(one, PlaywrightGridAccess::header);
            }
        });
        return java.util.Arrays.asList(facts);
    }

    @Override
    public String browserName() {
        return context.browser() == null ? null : context.browser().browserType().name();
    }

    private List<UnifiedElement> findWithDramafinder(PlaywrightComponents.Support support, Locator scope,
            QuerySpec spec) {
        List<Filter> filters = spec.filters();
        List<Filter> inPage = filters.stream().filter(PlaywrightSession::checkedInPage).toList();
        Object query = dramafinderQuery(page, scope, support.dramafinderElement(),
                filters.stream().filter(f -> !checkedInPage(f)).toList());
        Locator candidates = (Locator) invoke(query, "getLocator", new Class<?>[0]);
        List<UnifiedElement> result = new ArrayList<>();
        // the in-page check returns the matching candidates' indices, leaving out the content of closed overlay
        // hosts (#706): element i is the query's get(i), with no count of its own (#402)
        for (Object i : (List<?>) candidates.evaluateAll(BrowserQueries.MATCH,
                BrowserQueries.match(spec.componentType(), inPage, PlaywrightComponents.overlayHostTags()))) {
            int index = ((Number) i).intValue();
            VaadinElement e = (VaadinElement) invoke(query, "get", new Class<?>[] { int.class }, index);
            if (support.include(e.getLocator())) {
                result.add(new PlaywrightElement(this, e.getLocator(), e, support, candidates, index));
            }
        }
        return result;
    }

    /**
     * Dramafinder's query for the {@code type} components in {@code scope} (the page when null), with
     * {@code filters} as Dramafinder's own filters: the query {@link #find} runs, and whose CSS selector
     * {@link #viewLookup} runs in the page.
     */
    private static Object dramafinderQuery(Page page, Locator scope, Class<? extends VaadinElement> type,
            List<Filter> filters) {
        Object query = scope == null
                ? invokeStatic("find", new Class<?>[] { Page.class, Class.class }, page, type)
                : invokeStatic("find", new Class<?>[] { Locator.class, Class.class }, scope, type);
        for (Filter f : filters) {
            String method = switch (f.kind()) {
                case LABEL -> "withLabel";
                case ACCESSIBLE_NAME -> "withAccessibleName";
                case TEXT -> "withText";
                case PLACEHOLDER -> "withPlaceholder";
                case TEST_ID -> "withTestId";
                case ID -> "withId";
                case CLASS_NAME -> "withClassName";
                case THEME, ATTRIBUTE, WITHOUT_ATTRIBUTE, TEXT_MATCHING -> null;
            };
            if (f.kind() == Filter.Kind.THEME) {
                query = invoke(query, "withTheme", new Class<?>[] { String.class }, f.value());
            } else if (f.kind() == Filter.Kind.ATTRIBUTE) {
                query = invoke(query, "withAttribute", new Class<?>[] { String.class, String.class }, f.name(), f.value());
            } else {
                query = invoke(query, f.exact() ? method : method + "Containing", new Class<?>[] { String.class },
                        f.value());
            }
        }
        return query;
    }

    /**
     * Whether a lookup of a Dramafinder type checks this filter in the page, with the Unified API's matching
     * ({@link BrowserQueries#MATCH}), not with Dramafinder's: Dramafinder's withLabel reads the field's own label slot
     * only, where the label property or a FormLayout item's label count, as on Selenium (#93); its
     * withAccessibleName matches each aria-labelledby target on its own, where getAccessibleName() joins them all
     * (#641); its withText reads the component's own text, without the children in a named slot such as a
     * button's prefix or suffix, where getText() reads them all, in DOM order (#283, parttio/dramafinder#357); and
     * its queries have no attribute without a value, nor a negation, nor a text pattern (#1149).
     */
    private static boolean checkedInPage(Filter f) {
        return f.kind() == Filter.Kind.LABEL || f.kind() == Filter.Kind.ACCESSIBLE_NAME || f.kind() == Filter.Kind.TEXT
                || f.kind() == Filter.Kind.TEXT_MATCHING || f.kind() == Filter.Kind.ATTRIBUTE && f.value() == null
                || f.kind() == Filter.Kind.WITHOUT_ATTRIBUTE;
    }

    /** The batched view's script, with a grid's summary read as {@link PlaywrightGridAccess} reads it (#840). */
    private static final String VIEW_FACTS = BrowserQueries.viewFactsScript(PlaywrightGridAccess.SUMMARY);

    /**
     * The batched view in one round trip (#872): every lookup {@link #viewLookup} can say in the page runs there,
     * with its matches' facts read in the same script; any other lookup is found and read on its own. The path is
     * read from the {@code location.href} the same script returns, by Dramafinder's
     * {@link RouteNavigation#relativePath}, as {@link #currentPath} reads it (#880).
     */
    @Override
    public com.vaadin.testing.unified.spi.ViewFacts viewFacts(List<QuerySpec> specs) {
        List<BrowserQueries.ViewLookup> lookups = specs.stream().map(spec -> viewLookup(spec, page)).toList();
        com.vaadin.testing.unified.spi.ViewFacts read = lookups.stream().allMatch(Objects::isNull)
                ? null : BrowserQueries.viewFacts(page.evaluate(VIEW_FACTS, BrowserQueries.viewArg(lookups)),
                        specs.size(), PlaywrightGridAccess::header, href -> RouteNavigation.relativePath(href, baseUrl));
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
     * order: a Dramafinder type by the CSS selector of the query {@link #find} runs, as Dramafinder's
     * {@code ElementQuery.cssSelector()} gives it ({@code vaadin-dialog[opened]}, a notification's open cards, the
     * filters Dramafinder writes in CSS), with a test id, which Dramafinder matches with Playwright's
     * {@code getByTestId}, as {@code data-testid}; a plain tag by Dramafinder's tag query; several tags with CSS
     * that enters shadow roots, as Playwright's does. The rest of the filters as {@link BrowserQueries#MATCH} checks
     * them, and the support's {@link PlaywrightComponents.Support#inclusion()}. Null for a lookup in a scope or a
     * Template, of any tag, or with a filter Dramafinder matches its own way (its query has no CSS selector then),
     * which {@link #find} runs. Reads nothing from the browser: {@code page} only roots Dramafinder's query.
     */
    static BrowserQueries.ViewLookup viewLookup(QuerySpec spec, Page page) {
        if (spec.parent() != null || spec.inTemplate() || spec.tag() == null || spec.tag().isBlank()
                || "*".equals(spec.tag())) {
            return null;
        }
        PlaywrightComponents.Support support = PlaywrightComponents.of(spec.componentType());
        java.util.Set<String> overlayHosts = PlaywrightComponents.overlayHostTags();
        if (support.dramafinderElement() != null) {
            List<Filter> inPage = new ArrayList<>();
            List<Filter> dramafinders = new ArrayList<>();
            StringBuilder testIds = new StringBuilder();
            for (Filter f : spec.filters()) {
                if (checkedInPage(f)) {
                    inPage.add(f);
                } else if (f.kind() == Filter.Kind.TEST_ID) {
                    String part = BrowserQueries.selectorPart(f);
                    if (part == null) {
                        return null; // Dramafinder's withTestIdContaining
                    }
                    testIds.append(part);
                } else {
                    dramafinders.add(f);
                }
            }
            java.util.Optional<org.vaadin.addons.dramafinder.element.query.CssQuery> css;
            try {
                css = ((org.vaadin.addons.dramafinder.element.query.ElementQuery<?, ?>) dramafinderQuery(page, null,
                        support.dramafinderElement(), dramafinders)).cssSelector();
            } catch (IllegalArgumentException | UnsupportedOperationException e) {
                return null; // find says why
            }
            if (css.isEmpty()) {
                return null;
            }
            String selector = testIds.isEmpty() ? css.get().css() : ":is(" + css.get().css() + ")" + testIds;
            return new BrowserQueries.ViewLookup(selector, !css.get().lightDom(), "", support.inclusion(),
                    BrowserQueries.match(spec.componentType(), inPage, overlayHosts), null);
        }
        if (BrowserQueries.isTagList(spec.tag())) {
            return new BrowserQueries.ViewLookup(BrowserQueries.selector(spec.tag(), spec.filters()), true, "",
                    support.inclusion(), BrowserQueries.match(spec.componentType(), spec.filters(), overlayHosts), null);
        }
        String tag;
        try {
            tag = org.vaadin.addons.dramafinder.element.utils.TagNames.toCss(
                    org.vaadin.addons.dramafinder.element.utils.TagNames.normalize(spec.tag()));
        } catch (IllegalArgumentException e) {
            return null; // find says why
        }
        return new BrowserQueries.ViewLookup(BrowserQueries.selector(tag, spec.filters()), false, "",
                support.inclusion(), BrowserQueries.match(spec.componentType(), spec.filters(), overlayHosts), null);
    }

    private static Object invokeStatic(String name, Class<?>[] types, Object... args) {
        try {
            return ElementQueries.class.getMethod(name, types).invoke(null, args);
        } catch (InvocationTargetException e) {
            throw unwrapped(e);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Object invoke(Object target, String name, Class<?>[] types, Object... args) {
        try {
            Method method = target.getClass().getMethod(name, types);
            return method.invoke(target, args);
        } catch (NoSuchMethodException e) {
            throw new UnsupportedOperationException(target.getClass().getSimpleName() + " has no " + name
                    + " filter in Dramafinder", e);
        } catch (InvocationTargetException e) {
            throw unwrapped(e);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static RuntimeException unwrapped(InvocationTargetException e) {
        return e.getCause() instanceof RuntimeException r ? r : new IllegalStateException(e.getCause());
    }

    // ---------------------------------------------------------------- navigation

    @Override
    public void navigate(Class<? extends Component> view) {
        RouteNavigation.navigate(page, baseUrl, view);
    }

    @Override
    public void navigate(Class<? extends Component> view, Object urlParameter) {
        RouteNavigation.navigate(page, baseUrl, view, urlParameter);
    }

    @Override
    public void navigate(Class<? extends Component> view, RouteParameters parameters) {
        RouteNavigation.open(page, baseUrl, RouteNavigation.pathOf(view, parameters));
    }

    @Override
    public void navigate(Class<? extends Component> view, RouteParameters parameters, QueryParameters query) {
        String queryString = query.getQueryString();
        RouteNavigation.open(page, baseUrl, RouteNavigation.pathOf(view, parameters)
                + (queryString.isEmpty() ? "" : "?" + queryString));
    }

    @Override
    public void navigate(String path) {
        if (path.matches("^[a-zA-Z][a-zA-Z0-9+.-]*://.*")) {
            page.navigate(path);
            AutoWait.waitForVaadinIdle(page);
        } else {
            RouteNavigation.open(page, baseUrl, path.startsWith("/") ? path.substring(1) : path);
        }
    }

    @Override
    public void reload() {
        page.reload();
        AutoWait.waitForVaadinIdle(page);
    }

    /** Waits for the page the history brings back, a page load or the router's popstate, then for Flow (#1142). */
    @Override
    public void goBack() {
        page.goBack();
        AutoWait.waitForVaadinIdle(page);
    }

    @Override
    public void goForward() {
        page.goForward();
        AutoWait.waitForVaadinIdle(page);
    }


    @Override
    public boolean isAt(Class<? extends Component> view) {
        if (!CurrentView.hasRoute(view)) {
            return CurrentView.shows(askApp(CurrentView.PATH), view);
        }
        // the route's template and each @RouteAlias of the view (Dramafinder 2.2.2+, #530)
        return RouteNavigation.isAt(page, baseUrl, view);
    }

    /** The window size the server last heard for the page's UI (#760), from the app's test-only endpoint. */
    @Override
    public Optional<com.vaadin.testing.unified.ViewportSize> heardViewport() {
        return com.vaadin.testing.unified.internal.HeardViewport.parse(
                askApp(com.vaadin.testing.unified.internal.HeardViewport.PATH));
    }

    /** A test-only endpoint's answer for the page's UI, or null (no Vaadin UI, or no endpoint). */
    private String askApp(String path) {
        Optional<Integer> ui = VaadinClient.uiId(page);
        if (ui.isEmpty()) {
            return null;
        }
        APIResponse response = page.request().get(baseUrl + path + "?ui=" + ui.get());
        try {
            return response.ok() ? response.text() : null;
        } finally {
            response.dispose();
        }
    }

    /** The path in the page's location: it already sees a client-side navigation. Null outside the app. */
    @Override
    public String currentPath() {
        return RouteNavigation.currentPath(page, baseUrl);
    }

    @Override
    public Optional<String> queryParameter(String name) {
        return RouteNavigation.queryParameter(page, name);
    }

    @Override
    public String currentUrl() {
        return page.url();
    }

    @Override
    public String title() {
        return page.title();
    }

    // ---------------------------------------------------------------- the rest

    @Override
    public void sync() {
        // nothing to flush: the browser runs on its own
    }

    /**
     * Waits after an action, in one call to the page when nothing is pending (#402): for the round trip it started,
     * for a server-side navigation to reach the address bar (#233), and for a page load it started, until Flow has
     * started the new page's UI (#397). All of it is Dramafinder's wait since 2.2.3 (parttio/dramafinder#304, #305,
     * #320). It sees a page load through the Navigation API listener it installs in each page on its first wait
     * there, and the session waits on every page it opens.
     */
    @Override
    public void settle() {
        AutoWait.waitForVaadinIdle(page);
    }

    /**
     * How long an action waits, before acting, for a Flow client that is still busy (#604, ADR 0014): then it acts
     * anyway, so an app that stays busy (a short {@code @Poll} interval, a long request) can still be driven.
     */
    static final int FLOW_IDLE_CAP_MS = 5000;

    /** What {@link #awaitFlowIdle()} found. */
    enum FlowIdle {
        /** No Flow client was busy: nothing waited. */
        IDLE,
        /** A Flow client was busy: waited until it was idle, or for the cap. */
        WAITED,
        /** The page navigated meanwhile. */
        GONE
    }

    /** Waits until no Flow client is busy, at most {@link #FLOW_IDLE_CAP_MS}; one call to the page. */
    FlowIdle awaitFlowIdle() {
        try {
            return Boolean.TRUE.equals(page.evaluate(AWAIT_FLOW_IDLE, FLOW_IDLE_CAP_MS)) ? FlowIdle.WAITED
                    : FlowIdle.IDLE;
        } catch (com.microsoft.playwright.PlaywrightException e) {
            return FlowIdle.GONE;
        }
    }

    private static final String AWAIT_FLOW_IDLE = """
            async (idleMs) => {
              const busy = () => {
                const clients = window.Vaadin?.Flow?.clients;
                return !!clients && Object.values(clients).some(c => c.isActive && c.isActive());
              };
              if (!busy()) return false;
              for (let t = 0; t < idleMs && busy(); t += 10) {
                await new Promise(r => setTimeout(r, 10));
              }
              return true;
            }""";


    /** A full-page screenshot, with where it shows the failed step's Step Target. */
    @Override
    public com.vaadin.testing.unified.spi.Evidence writeFailureEvidence(Path directory, String name, com.vaadin.testing.unified.UnifiedElement target)
            throws java.io.IOException {
        java.nio.file.Files.createDirectories(directory);
        Path file = directory.resolve(name + ".png");
        page.screenshot(new Page.ScreenshotOptions().setPath(file).setFullPage(true));
        return new com.vaadin.testing.unified.spi.Evidence(List.of(file), highlight(target, true));
    }

    /** The viewport after the step: what the user saw, with where it shows the Step Target. */
    @Override
    public com.vaadin.testing.unified.spi.Evidence writeStepSnapshot(Path directory, String name,
            com.vaadin.testing.unified.UnifiedElement target) throws java.io.IOException {
        java.nio.file.Files.createDirectories(directory);
        Path file = directory.resolve(name + ".png");
        page.screenshot(new Page.ScreenshotOptions().setPath(file));
        return new com.vaadin.testing.unified.spi.Evidence(List.of(file), highlight(target, false));
    }

    /**
     * The Step Target's box in fractions of the screenshot: the viewport, or the whole document for a full-page
     * one; null without a target. Read with {@code evaluateAll}, which doesn't wait for an element that is gone.
     */
    private com.vaadin.testing.unified.spi.Highlight highlight(com.vaadin.testing.unified.UnifiedElement target,
            boolean fullPage) {
        if (!(target instanceof PlaywrightElement element)) {
            return null;
        }
        Object result;
        try {
            result = element.locator().evaluateAll(TARGET_BOX, fullPage);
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
     * The first element's box in pixels, and the size of what the screenshot shows: [left, top, width, height,
     * image width, image height]. The viewport, or with {@code fullPage} the whole document, in which the box
     * moves by the scroll position. Null when it is no longer on the page or not shown.
     */
    private static final String TARGET_BOX = """
            (els, fullPage) => {
              if (!els.length || !els[0].isConnected || !els[0].checkVisibility()) return null;
              const r = els[0].getBoundingClientRect(), d = document.documentElement;
              return fullPage
                  ? [r.left + scrollX, r.top + scrollY, r.width, r.height,
                     Math.max(d.scrollWidth, innerWidth), Math.max(d.scrollHeight, innerHeight)]
                  : [r.left, r.top, r.width, r.height, innerWidth, innerHeight];
            }""";

    @Override
    public boolean tracesSteps() {
        return trace != TraceMode.OFF;
    }

    /** A group in the trace: Playwright's trace viewer lists the step's actions under its words. */
    @Override
    public void stepStarted(String text) {
        context.tracing().group(text);
        if (network != null) {
            network.stepStarted(text);
        }
    }

    @Override
    public void stepEnded() {
        context.tracing().groupEnd();
        if (network != null) {
            network.stepEnded();
        }
    }

    /** Stops the trace: kept as {@code trace.zip} in the test's evidence directory when its mode says so. */
    @Override
    public List<Path> testEnded(Path testEvidenceDirectory, boolean failed) throws java.io.IOException {
        if (videoDirectory != null) {
            videoFile = testEvidenceDirectory.resolve(VIDEO_FILE); // written by close(), once the page has closed
        }
        if (trace == TraceMode.OFF || !ownsContext) {
            return List.of();
        }
        Path file = testEvidenceDirectory.resolve(TRACE_FILE);
        java.nio.file.Files.deleteIfExists(file);
        List<Path> files = new ArrayList<>();
        if (trace == TraceMode.ON || failed) {
            java.nio.file.Files.createDirectories(testEvidenceDirectory);
            context.tracing().stop(new com.microsoft.playwright.Tracing.StopOptions().setPath(file));
            files.add(file);
        } else {
            context.tracing().stop();
        }
        if (network != null) {
            files.add(network.write(testEvidenceDirectory));
        }
        return files;
    }

    static final String TRACE_FILE = "trace.zip";

    // ---------------------------------------------------------------- a Video Walkthrough (ADR 0036)

    /** Where Playwright writes the context's videos, one per page; null when it records none. */
    private java.nio.file.Path videoDirectory;
    /** When the page's video began, on {@link System#nanoTime()}'s clock. */
    private long videoStart;
    /** Where the page's video is kept once it has closed: the test's evidence directory; null until it ends. */
    private java.nio.file.Path videoFile;

    /**
     * This session's context records its pages into {@code directory}. Its first page's video starts with the page
     * itself, which is when its document's clock started: {@code performance.now()} is the time since, read once.
     */
    void recordsVideo(java.nio.file.Path directory) {
        videoDirectory = directory;
        long before = System.nanoTime();
        double since = ((Number) page.evaluate("performance.now()")).doubleValue();
        long after = System.nanoTime();
        videoStart = before + (after - before) / 2 - (long) (since * 1_000_000);
    }

    @Override
    public java.util.OptionalLong videoStartNanos() {
        return videoDirectory == null ? java.util.OptionalLong.empty() : java.util.OptionalLong.of(videoStart);
    }

    @Override
    public com.vaadin.testing.unified.spi.Highlight videoBox(com.vaadin.testing.unified.UnifiedElement target) {
        return videoDirectory == null ? null : highlight(target, false);
    }

    /** Keeps the first page's video, complete only once its context has closed; drops the other pages'. */
    private void keepVideo() {
        if (videoDirectory == null) {
            return;
        }
        try {
            if (videoFile != null && page.video() != null) {
                java.nio.file.Files.createDirectories(videoFile.getParent());
                page.video().saveAs(videoFile);
            }
        } catch (RuntimeException | java.io.IOException e) {
            System.err.println("The Video Walkthrough could not be kept: " + e);
        } finally {
            try (java.util.stream.Stream<java.nio.file.Path> files = java.nio.file.Files.walk(videoDirectory)) {
                files.sorted(java.util.Comparator.reverseOrder()).forEach(f -> f.toFile().delete());
            } catch (java.io.IOException | RuntimeException e) {
                // a temporary file left behind
            }
            videoDirectory = null;
        }
    }

    @Override
    public void pressKey(String key) {
        pace.pause();
        page.keyboard().press(key);
        AutoWait.afterAction(page);
    }

    /** Exact, for this page only, any size: Playwright emulates the Viewport (ADR 0011). */
    @Override
    public void setViewport(com.vaadin.testing.unified.ViewportSize size) {
        page.setViewportSize(size.width(), size.height());
    }

    /** The core's layout script, unchanged, with the subject's element (ADR 0011). One round trip. */
    @Override
    public String measureLayout(java.util.List<com.vaadin.testing.unified.spi.LayoutScript.Target> targets,
            com.vaadin.testing.unified.UnifiedElement subject) {
        String argument = com.vaadin.testing.unified.spi.LayoutScript.argument(targets);
        if (subject instanceof PlaywrightElement element) {
            return (String) element.locator().evaluate("(element, argument) => ("
                    + com.vaadin.testing.unified.spi.LayoutScript.SOURCE + ")([argument, element])", argument);
        }
        return (String) page.evaluate(com.vaadin.testing.unified.spi.LayoutScript.SOURCE,
                java.util.Arrays.asList(argument, null));
    }

    @Override
    public void screenshot(Path file) {
        page.screenshot(new Page.ScreenshotOptions().setPath(file));
    }

    @Override
    public <T> Optional<T> unwrap(Class<T> type) {
        if (type == PlaywrightPace.class) {
            return Optional.of(type.cast(pace));
        }
        if (type == PlaywrightRecording.class) {
            return videoDirectory == null ? Optional.empty()
                    : Optional.of(type.cast(new PlaywrightRecording(videoStart, () -> videoFile)));
        }
        if (type.isInstance(page)) {
            return Optional.of(type.cast(page));
        }
        if (type.isInstance(context)) {
            return Optional.of(type.cast(context));
        }
        if (type.isInstance(context.browser())) {
            return Optional.of(type.cast(context.browser()));
        }
        return Optional.empty();
    }

    @Override
    public void close() {
        try {
            if (sideContext != null) {
                try {
                    sideContext.close();
                } catch (com.microsoft.playwright.PlaywrightException e) {
                    // the person closed it, or the whole browser
                }
                sideContext = null;
            }
            for (PlaywrightSession child : children) {
                child.close();
            }
            if (ownsContext) {
                context.close(); // closes the windows opened from this one too
            } else {
                page.close();
            }
            keepVideo();
        } finally {
            release.run();
        }
    }

    // ---------------------------------------------------------------- a Replay for a person (#778)

    /** The console page's own context, in the same browser: another window, sharing no cookies with the test. */
    private BrowserContext sideContext;

    @Override
    public java.util.function.BooleanSupplier openSideWindow(String url) {
        com.microsoft.playwright.Browser browser = context.browser();
        if (browser == null) {
            return null;
        }
        try {
            // no fixed viewport: the console page follows its window's size
            sideContext = browser.newContext(new com.microsoft.playwright.Browser.NewContextOptions()
                    .setViewportSize(null));
            Page side = sideContext.newPage();
            side.navigate(url);
            return () -> !side.isClosed() && browser.isConnected();
        } catch (com.microsoft.playwright.PlaywrightException e) {
            return null;
        }
    }

    /**
     * One round trip, which also lets Playwright take in the events that came while the test thread was held: a
     * page the person closed is closed from then on.
     */
    @Override
    public boolean windowClosed() {
        com.microsoft.playwright.Browser browser = context.browser();
        if (page.isClosed() || browser != null && !browser.isConnected()) {
            return true;
        }
        try {
            page.title();
        } catch (com.microsoft.playwright.PlaywrightException e) {
            return page.isClosed() || browser != null && !browser.isConnected();
        }
        return page.isClosed();
    }

    @Override
    public boolean spotlight(com.vaadin.testing.unified.UnifiedElement target) {
        if (!(target instanceof PlaywrightElement element)) {
            return false;
        }
        try {
            element.locator().evaluate(com.vaadin.testing.unified.spi.Spotlight.SHOW, null,
                    new com.microsoft.playwright.Locator.EvaluateOptions().setTimeout(2000));
            return true;
        } catch (com.microsoft.playwright.PlaywrightException e) {
            return false;
        }
    }

    @Override
    public void clearSpotlight() {
        try {
            page.evaluate(com.vaadin.testing.unified.spi.Spotlight.CLEAR);
        } catch (com.microsoft.playwright.PlaywrightException e) {
            // the page is gone, or navigating: no spotlight left to take away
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
            page.evaluate(com.vaadin.testing.unified.spi.HeldNotifications.KEEP_OPEN);
        } catch (com.microsoft.playwright.PlaywrightException e) {
            // the page is gone, or navigating: no notification to keep open
        }
    }

    @Override
    public void letNotificationsClose() {
        try {
            page.evaluate(com.vaadin.testing.unified.spi.HeldNotifications.LET_CLOSE);
        } catch (com.microsoft.playwright.PlaywrightException e) {
            // the page is gone, or navigating: its notifications went with it
        }
    }

    /** The targets' handles while a pick goes on (#903), disposed when it stops. */
    private final List<com.microsoft.playwright.ElementHandle> pickHandles = new ArrayList<>();

    @Override
    public boolean startPick(List<UnifiedElement> targets, List<String> labels) {
        stopPick();
        List<Object> handles = new ArrayList<>();
        for (UnifiedElement target : targets) {
            com.microsoft.playwright.ElementHandle handle = null;
            if (target instanceof PlaywrightElement element) {
                try {
                    handle = element.locator().elementHandle(new Locator.ElementHandleOptions().setTimeout(200));
                    pickHandles.add(handle);
                } catch (com.microsoft.playwright.PlaywrightException e) {
                    // gone since it was listed: it can't be picked
                }
            }
            handles.add(handle);
        }
        try {
            Map<String, Object> argument = new java.util.HashMap<>();
            argument.put("targets", handles);
            argument.put("labels", labels);
            page.evaluate(com.vaadin.testing.unified.spi.Pick.START, argument);
            return true;
        } catch (com.microsoft.playwright.PlaywrightException e) {
            stopPick();
            return false;
        }
    }

    @Override
    public int handActions() {
        try {
            return ((Number) page.evaluate(com.vaadin.testing.unified.spi.HandActions.COUNT)).intValue();
        } catch (com.microsoft.playwright.PlaywrightException | ClassCastException | NullPointerException e) {
            // the page is gone, or navigating: it is asked again on the next look
            return -1;
        }
    }

    @Override
    public int picked() {
        try {
            return ((Number) page.evaluate(com.vaadin.testing.unified.spi.Pick.STATE)).intValue();
        } catch (com.microsoft.playwright.PlaywrightException | ClassCastException | NullPointerException e) {
            return com.vaadin.testing.unified.spi.Pick.CANCELLED;
        }
    }

    @Override
    public void stopPick() {
        try {
            page.evaluate(com.vaadin.testing.unified.spi.Pick.STOP);
        } catch (com.microsoft.playwright.PlaywrightException e) {
            // the page is gone, or navigating: nothing left to stop
        }
        for (com.microsoft.playwright.ElementHandle handle : pickHandles) {
            try {
                handle.dispose();
            } catch (com.microsoft.playwright.PlaywrightException e) {
                // its page is gone
            }
        }
        pickHandles.clear();
    }

    /** Exactly this text, surrounding whitespace aside. Escaped by hand: Playwright runs it as a JS regex. */
    static Pattern exactText(String text) {
        return Pattern.compile("^\\s*" + text.replaceAll("[\\\\^$.|?*+()\\[\\]{}]", "\\\\$0") + "\\s*$");
    }
}
