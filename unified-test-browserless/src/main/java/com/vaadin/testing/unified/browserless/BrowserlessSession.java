package com.vaadin.testing.unified.browserless;

import com.vaadin.browserless.BrowserlessApplicationContext;
import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.browserless.BrowserlessUserContext;
import com.vaadin.browserless.SecuredBrowserlessApplicationContext;
import java.util.ArrayList;
import com.vaadin.flow.component.Component;
import com.vaadin.browserless.internal.PrettyPrintTree;
import com.vaadin.flow.component.UI;
import java.nio.file.Files;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.router.Location;
import com.vaadin.flow.router.NavigationTrigger;
import com.vaadin.flow.router.PreserveOnRefresh;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.spi.AdapterSession;
import com.vaadin.testing.unified.spi.Filter;
import com.vaadin.testing.unified.spi.QuerySpec;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * One window of one user on Browserless. The page injected into the test owns the application; windows
 * and users opened from it are its children and close with it.
 */
final class BrowserlessSession implements AdapterSession {

    /** The window Browserless's thread-locals (current UI, session, security context) point to. */
    private static final ThreadLocal<BrowserlessSession> ACTIVE = new ThreadLocal<>();

    private final BrowserlessApplicationContext app;
    private final BrowserlessUserContext user;
    /** The window's UI: a new one each time the page opens a URL ({@link #navigate}), as a browser's page load. */
    private BrowserlessUIContext window;
    private final boolean ownsUser;
    private final boolean ownsApp;
    private final List<BrowserlessSession> children = new ArrayList<>();
    private boolean routeErrorsToSession;
    /** The component the current User Step acts on: set by an action, cleared by the next lookup or snapshot. */
    private Component target;
    private final BrowserlessPointer pointer = new BrowserlessPointer();
    private final BrowserlessHistory history = new BrowserlessHistory();
    private final BrowserlessConfirmDialogButtons confirmDialogButtons = new BrowserlessConfirmDialogButtons();

    /** The test's own page: owns the app and the user. */
    BrowserlessSession(BrowserlessApplicationContext app, BrowserlessUserContext user) {
        this(app, user, true, true);
    }

    private BrowserlessSession(BrowserlessApplicationContext app, BrowserlessUserContext user, boolean ownsUser,
            boolean ownsApp) {
        this.app = app;
        this.user = user;
        this.window = newWindow(user);
        this.ownsUser = ownsUser;
        this.ownsApp = ownsApp;
        ACTIVE.set(this);
    }

    /** A new UI of the user, as a browser's page load creates one. */
    private BrowserlessUIContext newWindow(BrowserlessUserContext user) {
        BrowserlessUIContext window = user.newWindow();
        // what the side nav web component does after each navigation in a browser (#658)
        UI ui = window.getUI();
        ui.addAfterNavigationListener(e -> BrowserlessSideNav.autoExpand(ui, e.getLocation()));
        history.listenTo(ui);
        return window;
    }

    /** This window, made the current one first: several windows and users can live in one test. */
    BrowserlessUIContext window() {
        if (ACTIVE.get() != this) {
            window.activate();
            ACTIVE.set(this);
        }
        return window;
    }

    @Override
    public AdapterSession openWindow() {
        return child(new BrowserlessSession(app, user, false, false));
    }

    @Override
    public AdapterSession openAsUser(String username, String... roles) {
        if (!(app instanceof SecuredBrowserlessApplicationContext<?> secured)) {
            throw new IllegalStateException("openAsUser needs Spring Security in the application"
                    + " (spring-security on the test classpath and a SecurityFilterChain bean). Without it,"
                    + " openNewSession() opens a session with nobody signed in: sign in through the application's own"
                    + " login (UnifiedLogin)");
        }
        return child(new BrowserlessSession(app, secured.newUser(username, roles), true, false));
    }

    /** A new user of the same application: a VaadinSession of its own, with no security context. */
    @Override
    public AdapterSession openNewSession() {
        return child(new BrowserlessSession(app, app.newUser(), true, false));
    }

    /**
     * While a watch is on: the windows a link with a {@code target} opened, by {@link #openFromLink}; null while no
     * watch is (#1129).
     */
    private List<BrowserlessSession> openedByLinks;

    /**
     * Watches for a window this page's links open: while it is on, a link with a {@code target} to a route of the
     * application opens it in a new window of the same user, as a browser does (#1129). Without a browser, nothing
     * else opens a window.
     */
    @Override
    public com.vaadin.testing.unified.spi.WindowWatch watchWindows() {
        List<BrowserlessSession> opened = new ArrayList<>();
        openedByLinks = opened;
        return new com.vaadin.testing.unified.spi.WindowWatch() {
            @Override
            public AdapterSession opened() {
                return opened.isEmpty() ? null : opened.get(0);
            }

            @Override
            public void close() {
                if (openedByLinks == opened) {
                    openedByLinks = null;
                }
            }
        };
    }

    /** Whether a link with a {@code target} opens its window now: while a {@link #watchWindows() watch} is on. */
    boolean opensWindows() {
        return openedByLinks != null;
    }

    /** Opens {@code location}, a route's path and query string, in a new window of the same user, as a link does. */
    void openFromLink(String location) {
        BrowserlessSession window = (BrowserlessSession) MockedUI.forAddress(this::openWindow);
        openedByLinks.add(window);
        window.navigate(location);
    }

    private BrowserlessSession child(BrowserlessSession session) {
        session.routeErrorsToSession = routeErrorsToSession;
        children.add(session);
        return session;
    }

    /** {@code vaadin.testing.browserless.route-errors-to-session}: see {@link #act}. */
    BrowserlessSession routeErrorsToSession(boolean route) {
        this.routeErrorsToSession = route;
        return this;
    }

    /** The filter typed into a combo box the test hasn't left yet (#1225), or null. */
    private BrowserlessTypedText<?> typedFilter;

    void typedFilter(BrowserlessTypedText<?> typed) {
        typedFilter = typed;
    }

    /** The filter typed into the combo box the test now acts on, or null: the caller commits or drops it. */
    BrowserlessTypedText<?> takeTypedFilter() {
        BrowserlessTypedText<?> typed = typedFilter;
        typedFilter = null;
        return typed;
    }

    /**
     * A key pressed in a combo box a filter was typed into, which the web component handles in a browser: Enter commits
     * the text, unless the combo box doesn't take it, Escape drops it or takes the highlight off its item, Tab leaves the field.
     *
     * @return whether the combo box keeps the key to itself: it closes its drop-down, and nothing around it hears it
     */
    boolean pressedInTypedFilter(Component target, String key) {
        if (typedFilter == null || !typedFilter.isIn(target)) {
            return false;
        }
        BrowserlessTypedText<?> typed = typedFilter;
        switch (key) {
            case "Tab", "Shift+Tab" -> takeTypedFilter().leave();
            case "Enter" -> {
                if (typed.isTakenByEnter()) {
                    takeTypedFilter().commit();
                }
            }
            case "Escape" -> {
                if (typed.escape()) {
                    takeTypedFilter();
                }
            }
            default -> {
                return false;
            }
        }
        return !key.endsWith("Tab");
    }

    @Override
    public void leaveTypedFilter(UnifiedElement actedOn) {
        if (typedFilter == null || typedFilter.isIn(((BrowserlessElement) actedOn).component())) {
            return;
        }
        BrowserlessTypedText<?> typed = takeTypedFilter();
        act(() -> {
            typed.leave();
            window().roundTrip();
        });
    }

    /** This session's pointer: where a hover rests. */
    BrowserlessPointer pointer() {
        return pointer;
    }

    /**
     * Runs a user action. In a browser, an exception thrown by an app listener goes to the session's
     * ErrorHandler (the app's error UI); Browserless Test throws it into the test. With
     * {@code route-errors-to-session}, it goes to the ErrorHandler as in a browser. Exceptions of Browserless
     * Test itself (a component that isn't usable) are always thrown.
     */
    void act(Runnable action) {
        act(null, action);
    }

    /** {@link #act(Runnable)} on a component, which the step's snapshot and failure evidence then mark. */
    void act(Component on, Runnable action) {
        target = on;
        routingErrors(action);
        syncAccordions();
    }

    private void routingErrors(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            if (!routeErrorsToSession || thrownByBrowserless(e)) {
                throw e;
            }
            com.vaadin.flow.server.VaadinSession session = window().getUI().getSession();
            session.getErrorHandler().error(new com.vaadin.flow.server.ErrorEvent(e));
            window().roundTrip();
        }
    }

    /**
     * Runs the application's listeners of values set together, all of them, as Flow does for a browser's request: one
     * that throws doesn't stop the others. The first exception is thrown at the end, unless it is routed.
     */
    void runListeners(List<Runnable> listeners) {
        RuntimeException thrown = null;
        for (Runnable listener : listeners) {
            try {
                routingErrors(listener);
            } catch (RuntimeException e) {
                if (thrown == null) {
                    thrown = e;
                } else {
                    thrown.addSuppressed(e);
                }
            }
        }
        if (thrown != null) {
            throw thrown;
        }
    }

    /** How Flow sends {@code Element.executeJs(..)}: the application's script, with the element as {@code this}. */
    private static final Pattern ON_ELEMENT = Pattern.compile(
            "return \\(async function\\(\\) \\{(.*)}\\)\\.apply\\(\\$\\d+\\);?", Pattern.DOTALL);

    /** The JavaScript calls nobody answered (#1226): Browserless runs none, so their result never comes by itself. */
    @Override
    public List<String> waitingJavaScript() {
        return BrowserlessInternals.waitingJavaScript(window()).stream().map(expression -> {
            Matcher onElement = ON_ELEMENT.matcher(expression.strip());
            return onElement.matches() ? onElement.group(1) : expression;
        }).toList();
    }

    private static boolean thrownByBrowserless(Throwable e) {
        for (StackTraceElement frame : e.getStackTrace()) {
            String type = frame.getClassName();
            if (type.startsWith("java.") || type.startsWith("jdk.") || type.startsWith("kotlin.")) {
                continue;
            }
            return type.startsWith("com.vaadin.browserless.") || type.startsWith("com.vaadin.testing.unified.");
        }
        return false;
    }

    // ---------------------------------------------------------------- finding

    /**
     * Matching components in document order, hidden ones included (as in a browser, where a component hidden
     * after it was shown stays in the page): Browserless Test's own queries skip them, so the adapter walks
     * the component tree itself.
     */
    @Override
    public List<UnifiedElement> find(QuerySpec spec) {
        return findEach(List.of(spec)).get(0);
    }

    /**
     * Queries in the same scope in one walk of the component tree, which buckets each component into the queries it
     * matches (ADR 0027): the Findable View asks for every Wrapper type at once. Queries in different scopes are
     * found one by one.
     */
    @Override
    public List<List<UnifiedElement>> findEach(List<QuerySpec> specs) {
        if (specs.isEmpty()) {
            return List.of();
        }
        if (specs.stream().map(s -> java.util.Arrays.asList(s.parent(), s.inTemplate())).distinct().count() > 1) {
            return specs.stream().map(this::find).toList();
        }
        target = null; // a new lookup: a new step, or one that has not acted yet
        QuerySpec first = specs.get(0);
        BrowserlessElement parent = (BrowserlessElement) first.parent();
        List<Component> roots = parent == null ? List.of(window().getUI())
                : first.inTemplate() ? templateRoots(parent.component()) : parent.scopeRoots();
        boolean rootsIncluded = first.inTemplate() || parent != null && parent.rootsIncluded();
        // as Browserless Test does before a lookup: run the UI's pending access() tasks (one round trip)
        com.vaadin.browserless.internal.TestingLifecycleHook hook = BrowserlessInternals.lifecycleHook();
        hook.awaitBeforeLookup();
        List<java.util.Set<Component>> found = findSynced(roots, specs, rootsIncluded);
        hook.awaitAfterLookup();
        return found.stream().map(f -> f.stream().map(c -> (UnifiedElement) BrowserlessElement.found(this, c))
                .toList()).toList();
    }

    /** How many times the page is synced for an application whose listeners open and close panels, at most. */
    private static final int ACCORDION_ROUNDS = 5;

    /** The accordions a browser has in the page, that the last {@link #findIn} passed. */
    private final java.util.Set<com.vaadin.flow.component.accordion.Accordion> accordions =
            new java.util.LinkedHashSet<>();

    /** The accordions in the page whose browser state {@link BrowserlessAccordion} keeps: those a lookup passed. */
    private final java.util.Set<com.vaadin.flow.component.accordion.Accordion> syncedAccordions =
            new java.util.LinkedHashSet<>();

    /**
     * What an application's listener threw as a lookup synced an accordion: each lookup throws it until the test opens
     * another page, since Auto-Wait and the View Diffs try again after an exception, and the listener doesn't run twice.
     */
    private RuntimeException thrownInLookup;

    /**
     * Does what the browser does after an action's response: an accordion and its panels follow each other (#864). Here,
     * not only in the next lookup, so that an exception of the application's listener comes from the action that caused
     * it. Only for the accordions a lookup passed, so an action costs no walk of the page: a new one waits for the next.
     */
    private void syncAccordions() {
        for (int i = 0; i < ACCORDION_ROUNDS; i++) {
            forgetDetached();
            if (!sync(syncedAccordions.stream().filter(BrowserlessInternals::isEffectivelyVisible).toList())) {
                return;
            }
        }
    }

    /** {@link BrowserlessAccordion#sync} on each, then their listeners; whether something changed. */
    private boolean sync(java.util.Collection<com.vaadin.flow.component.accordion.Accordion> changed) {
        List<Runnable> listeners = changed.stream().flatMap(a -> BrowserlessAccordion.sync(a).stream()).toList();
        if (listeners.isEmpty()) {
            return false;
        }
        runListeners(listeners);
        window().roundTrip();
        return true;
    }

    /** Checked after a request, and not as an accordion is detached: moved within a request, it keeps its element. */
    private void forgetDetached() {
        syncedAccordions.removeIf(a -> {
            if (!a.isAttached()) {
                BrowserlessAccordion.forget(a);
            }
            return !a.isAttached();
        });
    }

    /**
     * {@link #findIn}, after what a browser does with the accordions passed: a listener may have changed the page then,
     * so it looks again. An application that never settles is left as it is.
     */
    private List<java.util.Set<Component>> findSynced(List<Component> roots, List<QuerySpec> specs,
            boolean rootsIncluded) {
        if (thrownInLookup != null) {
            throw thrownInLookup;
        }
        forgetDetached();
        List<java.util.Set<Component>> found = findIn(roots, specs, rootsIncluded);
        for (int i = 0; i < ACCORDION_ROUNDS; i++) {
            syncedAccordions.addAll(accordions);
            try {
                if (!sync(accordions)) {
                    break;
                }
            } catch (RuntimeException e) {
                thrownInLookup = e;
                throw e;
            }
            found = findIn(roots, specs, rootsIncluded);
        }
        return found;
    }

    /**
     * Adds the accordion, or those in the Template, which a lookup doesn't enter. Not an invisible one: Flow sends a
     * browser nothing of it until it is shown.
     */
    private void addAccordions(Component c) {
        if (c instanceof com.vaadin.flow.component.accordion.Accordion accordion) {
            if (BrowserlessInternals.isEffectivelyVisible(c)) {
                accordions.add(accordion);
            }
        } else if (c instanceof com.vaadin.flow.component.littemplate.LitTemplate) {
            for (Component root : templateRoots(c)) {
                BrowserlessInternals.walkAll(root).forEach(this::addAccordions);
            }
        }
    }

    /** The components under the roots each query matches, in the component tree and in the Grids' rendered cells. */
    private List<java.util.Set<Component>> findIn(List<Component> roots, List<QuerySpec> specs,
            boolean rootsIncluded) {
        accordions.clear();
        List<java.util.Set<Component>> found = new ArrayList<>();
        specs.forEach(s -> found.add(new java.util.LinkedHashSet<>()));
        java.util.Set<com.vaadin.flow.component.grid.Grid<?>> grids = new java.util.LinkedHashSet<>();
        // one walk per root finds the matches and the Grids under it (#401)
        for (Component root : roots) {
            addAll(found, findIn(root, specs, rootsIncluded, grids));
        }
        // a Grid's cell components are not in the component tree: add those the grid rendered for the client,
        // as a browser has them in the page, and those of Grids inside them
        java.util.Set<com.vaadin.flow.component.grid.Grid<?>> seen = new java.util.HashSet<>(grids);
        for (com.vaadin.flow.component.grid.Grid<?> grid : grids) {
            addRenderedCells(grid, specs, found, seen);
        }
        return found;
    }

    private static void addAll(List<java.util.Set<Component>> into, List<List<Component>> found) {
        for (int i = 0; i < into.size(); i++) {
            into.get(i).addAll(found.get(i));
        }
    }

    /** The {@code LitTemplate}s in the scope, with Browserless Test's walk, which doesn't enter them. */
    @Override
    public List<UnifiedElement> findTemplates(UnifiedElement parent, boolean inTemplate) {
        BrowserlessElement scope = (BrowserlessElement) parent;
        List<Component> roots = scope == null ? List.of(window().getUI())
                : inTemplate ? templateRoots(scope.component()) : scope.scopeRoots();
        boolean rootsIncluded = inTemplate || scope != null && scope.rootsIncluded();
        java.util.Set<Component> found = new java.util.LinkedHashSet<>();
        for (Component root : roots) {
            for (Component c : BrowserlessInternals.walkAll(root)) {
                if ((c != root || rootsIncluded) && c instanceof com.vaadin.flow.component.littemplate.LitTemplate) {
                    found.add(c);
                }
            }
        }
        return found.stream().map(c -> (UnifiedElement) BrowserlessElement.found(this, c)).toList();
    }

    /**
     * Where a lookup inside a Template searches (spec 04, "Templates"): the components bound to its template with
     * {@code @Id}, which Flow keeps as virtual children and Browserless Test's own walk leaves out, then its light
     * DOM children. Each is searched with what is under it, but not inside a Template nested in it.
     */
    static List<Component> templateRoots(Component template) {
        List<Component> roots = new ArrayList<>();
        com.vaadin.flow.internal.StateNode node = template.getElement().getNode();
        if (node.hasFeature(com.vaadin.flow.internal.nodefeature.VirtualChildrenList.class)) {
            var virtual = node.getFeature(com.vaadin.flow.internal.nodefeature.VirtualChildrenList.class);
            for (int i = 0; i < virtual.size(); i++) {
                com.vaadin.flow.dom.Element child = com.vaadin.flow.dom.Element.get(virtual.get(i));
                if (injectedId(child) != null) {
                    child.getComponent().ifPresent(roots::add);
                }
            }
        }
        template.getChildren().forEach(roots::add);
        return roots;
    }

    /**
     * The id a browser reads on the element: its {@code id} attribute, or the id of the template element it is bound
     * to with {@code @Id}, which Flow keeps in the binding and doesn't set as an attribute on the server.
     */
    static String idOf(com.vaadin.flow.dom.Element element) {
        String id = element.getAttribute("id");
        return id != null ? id : injectedId(element);
    }

    /** The id an {@code @Id} binding gave the element in its template, or null when it has none. */
    private static String injectedId(com.vaadin.flow.dom.Element element) {
        if (!element.isVirtualChild()) {
            return null;
        }
        com.vaadin.flow.internal.StateNode node = element.getNode();
        var payload = node.hasFeature(com.vaadin.flow.internal.nodefeature.ElementData.class)
                ? node.getFeature(com.vaadin.flow.internal.nodefeature.ElementData.class).getPayload() : null;
        return payload != null && com.vaadin.flow.internal.nodefeature.NodeProperties.INJECT_BY_ID.equals(
                payload.path(com.vaadin.flow.internal.nodefeature.NodeProperties.TYPE).asString(null))
                ? payload.path(com.vaadin.flow.internal.nodefeature.NodeProperties.PAYLOAD).asString(null) : null;
    }

    /**
     * In the JVM, so no round trips to save: the element's values, its own id as a browser reads it (that of its
     * {@code @Id} binding too), and its nearest ancestor with a test id or id.
     * Every element found is a component of the application's, so not an internal part, but for a ConfirmDialog's
     * own buttons, which the web component makes (#761).
     */
    @Override
    public List<com.vaadin.testing.unified.spi.ElementFacts> facts(List<UnifiedElement> elements) {
        return elements.stream().map(e -> {
            com.vaadin.testing.unified.spi.ElementFacts own = com.vaadin.testing.unified.spi.ElementFacts.read(e);
            String testId = null;
            String id = null;
            if (e instanceof BrowserlessElement b) {
                // a ConfirmDialog's own button is inside its dialog, though not in the component tree
                Component first = b.component() instanceof BrowserlessConfirmDialogButtons.BuiltInButton builtIn
                        ? builtIn.dialog() : b.component().getParent().orElse(null);
                for (Component c = first; c != null; c = c.getParent().orElse(null)) {
                    testId = c.getElement().getAttribute("data-testid");
                    id = idOf(c.getElement());
                    if (testId != null || id != null) {
                        break;
                    }
                }
            }
            String label = own.label();
            if ((label == null || label.isBlank()) && e instanceof BrowserlessElement field) {
                // the FormLayout item's label, else a native form field's <label>s (#1128)
                String formItem = formItemLabel(field.component());
                label = formItem != null ? formItem : AccessibleNames.nativeLabel(field.component());
            }
            java.util.Map<String, String> data = new java.util.HashMap<>();
            String ownId = null;
            if (e instanceof BrowserlessElement b3) {
                com.vaadin.flow.dom.Element el = b3.component().getElement();
                el.getAttributeNames().filter(n -> n.startsWith("data-") && !n.equals("data-testid"))
                        .forEach(n -> data.put(n, el.getAttribute(n)));
                ownId = idOf(el);
            }
            String placeholder = own.placeholder();
            if (placeholder == null && e instanceof BrowserlessElement field) {
                placeholder = placeholderOf(field.component().getElement());
            }
            return new com.vaadin.testing.unified.spi.ElementFacts(label, own.text(), placeholder,
                    own.testId(), own.accessibleName(), testId, testId == null ? id : null,
                    e instanceof BrowserlessElement b4
                            && b4.component() instanceof BrowserlessConfirmDialogButtons.BuiltInButton,
                    data, ownId).with(e instanceof BrowserlessElement b5 ? node(b5.component()) : null, state(e))
                    .withGridCells(e instanceof BrowserlessElement b6 ? gridCells(b6.component()) : 0)
                    .withAncestors(e instanceof BrowserlessElement b7 ? ancestors(b7.component()) : null)
                    .withDecorative(e instanceof BrowserlessElement b8 && decorative(b8.component()));
        }).toList();
    }

    /**
     * Whether a screen reader skips the component as a control of its own, as a browser reads it (#1132): it, or a
     * component around it, has {@code aria-hidden="true"}; or a component around it is a control, by its tag
     * ({@code <a>} with an {@code href} only) or role, that has a name: its accessible name
     * ({@link AccessibleNames}) or its text.
     */
    static boolean decorative(Component component) {
        for (Component c = component; c != null; c = c.getParent().orElse(null)) {
            String hidden = c.getElement().getAttribute("aria-hidden");
            if (hidden != null && hidden.strip().equalsIgnoreCase("true")) {
                return true;
            }
        }
        for (Component c = component.getParent().orElse(null); c != null && !(c instanceof UI);
                c = c.getParent().orElse(null)) {
            com.vaadin.flow.dom.Element el = c.getElement();
            String role = el.getAttribute("role");
            role = role == null || role.isBlank() ? null
                    : role.strip().split("\\s+")[0].toLowerCase(java.util.Locale.ROOT);
            boolean control = role != null ? com.vaadin.testing.unified.spi.ElementFacts.CONTROL_ROLES.contains(role)
                    : com.vaadin.testing.unified.spi.ElementFacts.CONTROL_TAGS.contains(el.getTag())
                            && (!el.getTag().equals("a") || el.hasAttribute("href"));
            if (control && (AccessibleNames.of(c, java.util.Optional::empty) != null
                    || !el.getTextRecursively().isBlank())) {
                return true;
            }
        }
        return false;
    }

    /**
     * The Flow state nodes of the components around this one, nearest first, without the UI's (ADR 0027): a
     * ConfirmDialog's own button is inside its dialog.
     */
    static java.util.List<com.vaadin.testing.unified.spi.ElementFacts.Node> ancestors(Component component) {
        java.util.List<com.vaadin.testing.unified.spi.ElementFacts.Node> nodes = new java.util.ArrayList<>();
        Component c = component instanceof BrowserlessConfirmDialogButtons.BuiltInButton builtIn ? builtIn.dialog()
                : component.getParent().orElse(null);
        for (; c != null && !(c instanceof UI); c = c.getParent().orElse(null)) {
            int id = c.getElement().getNode().getId();
            java.util.Optional<UI> ui = c.getUI();
            if (id >= 0 && ui.isPresent()) {
                nodes.add(new com.vaadin.testing.unified.spi.ElementFacts.Node(ui.get().getUIId(), id));
            }
        }
        return nodes;
    }

    /**
     * How many grid rows' cells the component is in, itself included (#850): each component on its way up that a
     * Grid rendered for a row, in a component column or as the row's details. Flow keeps those in a container element
     * of their own, a virtual child of the column's or the grid's element; a header's or a footer's component is a
     * virtual child of the column itself.
     */
    static int gridCells(Component component) {
        int cells = 0;
        for (Component c = component; c != null; c = c.getParent().orElse(null)) {
            com.vaadin.flow.dom.Element container = c.getElement().getParent();
            com.vaadin.flow.dom.Element owner = container == null ? null : container.getParent();
            if (owner != null && container.isVirtualChild() && container.getComponent().isEmpty()
                    && owner.getComponent().filter(o -> o instanceof com.vaadin.flow.component.grid.Grid.Column<?>
                            || o instanceof com.vaadin.flow.component.grid.Grid<?>).isPresent()) {
                cells++;
            }
        }
        return cells;
    }

    /**
     * The Flow state node of the component, or of its nearest ancestor with one: a ConfirmDialog's own button has
     * its dialog's (#796). Null when it isn't attached to a UI.
     */
    static com.vaadin.testing.unified.spi.ElementFacts.Node node(Component component) {
        Component c = component instanceof BrowserlessConfirmDialogButtons.BuiltInButton builtIn ? builtIn.dialog()
                : component;
        for (; c != null; c = c.getParent().orElse(null)) {
            int id = c.getElement().getNode().getId();
            java.util.Optional<UI> ui = c.getUI();
            if (id >= 0 && ui.isPresent()) {
                return new com.vaadin.testing.unified.spi.ElementFacts.Node(ui.get().getUIId(), id);
            }
        }
        return null;
    }

    /**
     * The component's state, read in the JVM: as the core reads it through the element, but the selected items of
     * a ListBox, which has no selection access, by its item label generator, as a browser shows them.
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static com.vaadin.testing.unified.spi.ElementFacts.State state(UnifiedElement e) {
        com.vaadin.testing.unified.spi.ElementFacts.State state = com.vaadin.testing.unified.internal.ComponentStates
                .read(e);
        if (!(e instanceof BrowserlessElement b)) {
            return state;
        }
        String value = switch (b.component()) {
            case com.vaadin.flow.component.listbox.ListBoxBase<?, ?, ?> box -> labels(box.getValue(),
                    (com.vaadin.flow.component.ItemLabelGenerator) box.getItemLabelGenerator());
            default -> state.value();
        };
        return new com.vaadin.testing.unified.spi.ElementFacts.State(state.visible(), state.enabled(), value,
                state.checked(), state.invalid(), state.errorMessage(), state.readOnly(), state.required(),
                state.opened(), state.selectedTab()).withAria(state.aria()).withFocused(state.focused());
    }

    /**
     * The labels of the selected items, as {@link com.vaadin.testing.unified.internal.ComponentStates#joined}:
     * sorted, since a multi-select list box keeps its value in a {@code HashSet}, a browser in the order picked.
     */
    private static String labels(Object value, com.vaadin.flow.component.ItemLabelGenerator<Object> labels) {
        java.util.Collection<?> items = value == null ? List.of()
                : value instanceof java.util.Collection<?> c ? c : List.of(value);
        return com.vaadin.testing.unified.internal.ComponentStates.joined(items.stream()
                .map(i -> labels != null ? labels.apply(i) : String.valueOf(i)).filter(java.util.Objects::nonNull)
                .sorted().toList());
    }

    /**
     * Its placeholder: the {@code placeholder} property a Vaadin field has, else the attribute a native
     * {@code <input>} has (Flow's {@code Input.setPlaceholder}), which a browser reflects as the property (#1128).
     */
    static String placeholderOf(com.vaadin.flow.dom.Element e) {
        String property = e.getProperty("placeholder");
        return property != null ? property : e.getAttribute("placeholder");
    }

    /**
     * The label of the FormLayout item holding the component ({@code formLayout.addFormItem(field, "Name")}): the
     * text of the {@code <vaadin-form-item>}'s {@code slot="label"} child, as a browser reads it; null outside a
     * form item.
     */
    static String formItemLabel(Component c) {
        return c.getElement().getParent() == null || !"vaadin-form-item".equals(c.getElement().getParent().getTag())
                ? null
                : c.getElement().getParent().getChildren().filter(l -> "label".equals(l.getAttribute("slot")))
                        .findFirst().map(l -> com.vaadin.testing.unified.internal.BrowserQueries.normalize(ElementText.of(l))).orElse(null);
    }

    /** The label a component has of its own, as a browser's {@code BrowserQueries.LABEL} reads it, or null. */
    private static String ownLabel(Component c) {
        String label = c.getElement().getProperty("label");
        if (label == null || label.isBlank()) {
            label = formItemLabel(c);
        }
        if (label == null) {
            label = AccessibleNames.nativeLabel(c);
        }
        return label == null || label.isBlank() ? null : label;
    }

    /**
     * For a custom field without a label of its own, that of the one visible field inside it (#1203), as a browser's
     * {@code BrowserQueries.INNER_FIELD_LABEL} reads it; null when it has its own, or holds no field or several.
     */
    private static String innerFieldLabel(Component c) {
        if (ownLabel(c) != null) {
            return null;
        }
        List<Component> fields = innerFields(c).limit(2).toList();
        if (fields.size() != 1) {
            return null;
        }
        String label = ownLabel(fields.get(0));
        return label != null ? label : innerFieldLabel(fields.get(0));
    }

    /** The visible fields under {@code c}, a field inside another field left out: it is that field's own part. */
    private static java.util.stream.Stream<Component> innerFields(Component c) {
        return c.getChildren().filter(Component::isVisible)
                .flatMap(child -> isField(child) ? java.util.stream.Stream.of(child) : innerFields(child));
    }

    /** A Vaadin field, whose web component has a label and a helper text, or a native one. */
    private static boolean isField(Component c) {
        return c instanceof com.vaadin.flow.component.HasLabel && c instanceof com.vaadin.flow.component.HasHelper
                || AccessibleNames.isNativeField(c.getElement());
    }

    /**
     * Each query's matching components under {@code root}, and {@code root} itself when {@code includeRoot}, in one
     * walk that also adds to {@code grids} the Grids it passes: {@code root} if it is one, and the visible ones
     * under it, as Browserless Test's own query finds them.
     */
    private List<List<Component>> findIn(Component root, List<QuerySpec> specs, boolean includeRoot,
            java.util.Set<com.vaadin.flow.component.grid.Grid<?>> grids) {
        List<BrowserlessComponents.Support> supports = specs.stream()
                .map(spec -> BrowserlessComponents.of(spec.componentType())).toList();
        List<List<Component>> found = new ArrayList<>();
        // an open ConfirmDialog's own buttons, which are not in the component tree, follow its content (#761)
        List<List<Component>> builtIn = new ArrayList<>();
        boolean[] buttons = new boolean[specs.size()];
        // each query's tags, or null for any: read once, as the Findable View asks for some 50 types on each component
        List<List<String>> tags = new ArrayList<>();
        for (int i = 0; i < specs.size(); i++) {
            found.add(new ArrayList<>());
            builtIn.add(new ArrayList<>());
            tags.add(queriedTags(specs.get(i)));
            buttons[i] = specs.get(i).componentType()
                    .isAssignableFrom(BrowserlessConfirmDialogButtons.BuiltInButton.class);
        }
        for (Component c : BrowserlessInternals.walkAll(root)) {
            List<Component> dialogButtons = null;
            String tag = tagOf(c);
            for (int i = 0; i < specs.size(); i++) {
                QuerySpec spec = specs.get(i);
                if ((c != root || includeRoot) && spec.componentType().isInstance(c)
                        && isQueriedTag(tag, tags.get(i))
                        && supports.get(i).include(c)
                        && spec.filters().stream().allMatch(f -> matches(c, f, spec))) {
                    found.get(i).add(c);
                }
                if (buttons[i] && c instanceof com.vaadin.flow.component.confirmdialog.ConfirmDialog dialog) {
                    if (dialogButtons == null) {
                        dialogButtons = confirmDialogButtons.of(dialog);
                    }
                    for (Component b : dialogButtons) {
                        if (isQueriedTag(tagOf(b), tags.get(i))
                                && spec.filters().stream().allMatch(f -> matches(b, f, spec))) {
                            builtIn.get(i).add(b);
                        }
                    }
                }
            }
            if (c instanceof com.vaadin.flow.component.grid.Grid<?> grid
                    && (c == root || BrowserlessInternals.isEffectivelyVisible(c))) {
                grids.add(grid);
            }
            addAccordions(c);
        }
        for (int i = 0; i < specs.size(); i++) {
            found.get(i).addAll(builtIn.get(i));
        }
        return found;
    }

    /**
     * A tag the component class doesn't declare narrows the class, as it does in a browser: {@code UnifiedLink} is
     * {@code @UnifiedComponent(value = Component.class, tag = "a")}, so a RouterLink, an Anchor or any other
     * {@code <a>}. A class's own {@code @Tag} narrows it too: a subclass with another tag is not found as it, since a
     * browser finds it by its own tag; an {@code AccordionPanel} extends {@code Details} but is not a
     * {@code UnifiedDetails}, a {@code DrawerToggle} extends {@code Button} but is not a {@code UnifiedButton} (#838).
     * A tag list matches any of its tags: {@code UnifiedLogin} is a {@code LoginOverlay} or a {@code LoginForm}. A
     * {@code Text} component is a text node, with no tag, so it never matches a tag (#603).
     */
    private static boolean isQueriedTag(String tag, List<String> queried) {
        return queried == null || tag != null && queried.stream().anyMatch(tag::equalsIgnoreCase);
    }

    /** The tags a query's component may have, or null when any will do. */
    private static List<String> queriedTags(QuerySpec spec) {
        String tag = spec.tag();
        return tag == null || "*".equals(tag) ? null : com.vaadin.testing.unified.internal.BrowserQueries.tags(tag);
    }

    /** The component's tag, or null for a text node. */
    private static String tagOf(Component c) {
        com.vaadin.flow.dom.Element element = c.getElement();
        return element.isTextNode() ? null : element.getTag();
    }

    private boolean matches(Component c, Filter f, QuerySpec spec) {
        // as a browser is told: by the lookup's component type
        boolean customField = com.vaadin.flow.component.customfield.CustomField.class
                .isAssignableFrom(spec.componentType());
        com.vaadin.flow.dom.Element e = c.getElement();
        return switch (f.kind()) {
            // its own label, whitespace normalised as in a browser (#707), a <label for> (Browserless's own check), the
            // label of the FormLayout item holding it, or a native form field's <label>s (#1128), or the label of a
            // custom field's one inner field (#1203)
            case LABEL -> f.matches(e.getProperty("label"))
                    || f.exact() && com.vaadin.browserless.ElementConditions.hasLabel(f.value()).test(c)
                    || f.matches(formItemLabel(c)) || f.matches(AccessibleNames.nativeLabel(c))
                    || customField && f.matches(innerFieldLabel(c));
            // getText(), as in a browser: Browserless's own withText reads the element's own text only
            case TEXT, TEXT_MATCHING -> f.matches(new BrowserlessElement(this, c).getText());
            case PLACEHOLDER -> f.matches(placeholderOf(e));
            case TEST_ID -> f.value().equals(e.getAttribute("data-testid"));
            case ID -> f.value().equals(idOf(e));
            case CLASS_NAME -> e.getClassList().contains(f.value());
            case THEME -> {
                String theme = e.getAttribute("theme");
                yield theme != null && java.util.Arrays.asList(theme.split("\\s+")).contains(f.value());
            }
            case ATTRIBUTE -> f.value() == null ? e.hasAttribute(f.name()) : f.value().equals(e.getAttribute(f.name()));
            case WITHOUT_ATTRIBUTE -> f.value() == null ? !e.hasAttribute(f.name()) : !f.value().equals(e.getAttribute(f.name()));
            case ACCESSIBLE_NAME -> f.matches(new BrowserlessElement(this, c).getAccessibleName());
        };
    }

    /** How many rows of a grid are checked for rendered cell components, at most. */
    private static final int GRID_ROWS_CHECKED = 500;

    /**
     * Adds to {@code found} the matches among the components {@code grid} has rendered for the rows the client
     * has, in its component columns (what a browser has in the page), then those of Grids inside them.
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private void addRenderedCells(com.vaadin.flow.component.grid.Grid<?> grid, List<QuerySpec> specs,
            List<java.util.Set<Component>> found, java.util.Set<com.vaadin.flow.component.grid.Grid<?>> seen) {
        List<com.vaadin.flow.component.grid.Grid.Column<?>> columns = (List) grid.getColumns().stream()
                .filter(c -> c.isVisible() && c.getRenderer() instanceof com.vaadin.flow.data.renderer.ComponentRenderer)
                .toList();
        if (columns.isEmpty()) {
            return;
        }
        com.vaadin.flow.data.provider.DataCommunicator<Object> communicator =
                (com.vaadin.flow.data.provider.DataCommunicator<Object>) grid.getDataCommunicator();
        com.vaadin.flow.component.grid.GridTester<?, Object> tester =
                (com.vaadin.flow.component.grid.GridTester<?, Object>) (Object) window().test(grid);
        int size = Math.min(tester.size(), GRID_ROWS_CHECKED);
        for (int row = 0; row < size; row++) {
            Object item = tester.getRow(row);
            if (!communicator.isItemActive(item)) {
                continue;
            }
            String key = communicator.getKeyMapper().key(item);
            for (com.vaadin.flow.component.grid.Grid.Column<?> column : columns) {
                Component cell = com.vaadin.browserless.internal.RenderedComponentSupport.getRenderedComponent(column, key);
                if (cell != null) {
                    java.util.Set<com.vaadin.flow.component.grid.Grid<?>> inner = new java.util.LinkedHashSet<>();
                    addAll(found, findIn(cell, specs, true, inner));
                    for (com.vaadin.flow.component.grid.Grid<?> nested : inner) {
                        if (seen.add(nested)) {
                            addRenderedCells(nested, specs, found, seen);
                        }
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------- navigation

    /*
     * navigate(..) opens the URL, as a user typing the address does (spec 03): a new UI in the same session, so the
     * signed-in user and the session's attributes stay, and what the previous UI held (a dialog Flow attached to it,
     * a notification) doesn't (#749). Following a link stays in the UI (BrowserlessLinks). UI.navigate, not
     * BrowserlessUIContext.navigate: that one throws when the router lands elsewhere, but a redirect (login, access
     * denied) is a result the test asserts on.
     */

    @Override
    public void navigate(Class<? extends Component> view) {
        open(urlOf(routes -> routes.getUrl(view)), ui -> ui.navigate(view));
    }

    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void navigate(Class<? extends Component> view, Object urlParameter) {
        open(urlOf(routes -> routes.getUrl((Class) view, urlParameter)), ui -> ui.navigate((Class) view, urlParameter));
    }

    @Override
    public void navigate(Class<? extends Component> view, RouteParameters parameters) {
        open(urlOf(routes -> routes.getUrl(view, parameters)), ui -> ui.navigate(view, parameters));
    }

    @Override
    public void navigate(Class<? extends Component> view, RouteParameters parameters, QueryParameters query) {
        open(urlOf(routes -> routes.getUrl(view, parameters)), ui -> ui.navigate(view, parameters, query));
    }

    @Override
    public void navigate(String path) {
        String relative = path.startsWith("/") ? path.substring(1) : path;
        // a fragment alone is on the root page, which a browser loads; Browserless Test shows nothing for it
        String location = relative.startsWith("#") ? "" : relative;
        int query = location.indexOf('?');
        open(query < 0 ? location : location.substring(0, query), ui -> ui.navigate(location));
    }

    /**
     * Opens {@code path} as a page load does: in a new UI, unless the view shown is {@code @PreserveOnRefresh} and
     * at that path, which a browser keeps, as on {@link #reload()}.
     */
    private void open(String path, java.util.function.Consumer<UI> navigation) {
        thrownInLookup = null;
        if (!preservedAt(path)) {
            BrowserlessUIContext previous = window();
            window = MockedUI.forAddress(() -> newWindow(user));
            // the browser leaves the previous page: Flow closes its UI
            previous.close();
            window.activate();
            ACTIVE.set(this);
        }
        history.openAddress(() -> navigation.accept(window().getUI()));
        window().roundTrip();
    }

    /** Whether the view shown keeps its instance when its page is loaded at {@code path} again. */
    private boolean preservedAt(String path) {
        Location location = activeLocation();
        return location != null && path != null && location.getPath().equals(path) && preserved(window().getUI());
    }

    private static boolean preserved(UI ui) {
        return ui.getInternals().getActiveRouterTargetsChain().stream()
                .anyMatch(target -> target.getClass().isAnnotationPresent(PreserveOnRefresh.class));
    }

    /** The path of a route, or null when the router can't tell it (the navigation then says why). */
    private String urlOf(java.util.function.Function<com.vaadin.flow.router.RouteConfiguration, String> url) {
        try {
            return url.apply(com.vaadin.flow.router.RouteConfiguration
                    .forRegistry(window().getUI().getInternals().getRouter().getRegistry()));
        } catch (RuntimeException e) {
            return null;
        }
    }

    @Override
    public void reload() {
        UI ui = window().getUI();
        Location location = activeLocation();
        if (location == null) {
            return;
        }
        thrownInLookup = null;
        if (!preserved(ui)) {
            // a browser creates the views again; with @PreserveOnRefresh it keeps them, as here
            ui.getInternals().getRouter().navigate(ui, location, NavigationTrigger.REFRESH, null, true, true);
        }
        window().roundTrip();
    }

    @Override
    public void goBack() {
        history.back(this::showFromHistory);
    }

    @Override
    public void goForward() {
        history.forward(this::showFromHistory);
    }

    /**
     * Shows a location the history brings back: on another page, loaded anew, as {@code navigate(..)} opens it; in
     * the same UI, by its router, as Flow handles a browser's {@code popstate}.
     */
    private void showFromHistory(Location location, boolean otherPage) {
        if (otherPage) {
            open(location.getPath(), ui -> ui.navigate(location.getPathWithQueryParameters()));
            return;
        }
        thrownInLookup = null;
        UI ui = window().getUI();
        ui.getInternals().getRouter().navigate(ui, location, NavigationTrigger.HISTORY);
        window().roundTrip();
    }

    @Override
    public boolean isAt(Class<? extends Component> view) {
        return view.isInstance(window().getCurrentView());
    }

    @Override
    public String currentPath() {
        Location location = activeLocation();
        return location == null ? "" : location.getPath();
    }

    @Override
    public Optional<String> queryParameter(String name) {
        Location location = activeLocation();
        if (location == null) {
            return Optional.empty();
        }
        List<String> values = location.getQueryParameters().getParameters().get(name);
        return values == null || values.isEmpty() ? Optional.empty() : Optional.of(values.get(0));
    }

    /** The title the UI last set; Flow keeps it on the server as it sends it to the browser. */
    @Override
    public String title() {
        String title = window().getUI().getInternals().getTitle();
        return title == null ? "" : title;
    }

    private Location activeLocation() {
        return window().getUI().getInternals().getActiveViewLocation();
    }

    // ---------------------------------------------------------------- the rest

    @Override
    public void sync() {
        window().roundTrip();
        window().runPendingSignalsTasks(1, TimeUnit.MILLISECONDS);
    }

    @Override
    public void pressKey(String key) {
        act(() -> pressPageKey(key));
    }

    private void pressPageKey(String key) {
        List<Dialog> open = window().find(Dialog.class).all().stream().filter(Dialog::isOpened).toList();
        BrowserlessElement.pressKey(this, BrowserlessKeys.pageTarget(window().getUI(), open), key);
    }

    /** The UI's component tree as text, with the location: what Browserless's TreeOnFailureExtension prints. */
    @Override
    public com.vaadin.testing.unified.spi.Evidence writeFailureEvidence(Path directory, String name, com.vaadin.testing.unified.UnifiedElement stepTarget)
            throws java.io.IOException {
        return com.vaadin.testing.unified.spi.Evidence.of(writeTree(directory, name, marked(stepTarget)));
    }

    /** The component a tree marks: the Step Target the API names, else the one this session last acted on. */
    private Component marked(com.vaadin.testing.unified.UnifiedElement stepTarget) {
        Component marked = stepTarget instanceof BrowserlessElement element ? element.component() : target;
        // a ConfirmDialog's own button is not in the tree: its dialog is
        return marked instanceof BrowserlessConfirmDialogButtons.BuiltInButton b ? b.dialog() : marked;
    }

    /** The component tree after the step: Browserless has no screenshot, and the tree is cheap. */
    @Override
    public com.vaadin.testing.unified.spi.Evidence writeStepSnapshot(Path directory, String name,
            com.vaadin.testing.unified.UnifiedElement stepTarget) throws java.io.IOException {
        try {
            return com.vaadin.testing.unified.spi.Evidence.of(writeTree(directory, name, marked(stepTarget)));
        } finally {
            target = null;
        }
    }

    private List<Path> writeTree(Path directory, String name, Component marked) throws java.io.IOException {
        Files.createDirectories(directory);
        Path file = directory.resolve(name + ".tree.txt");
        Location location = activeLocation();
        String tree = maskPasswords(tree(window().getUI(), marked).print());
        Files.writeString(file, "Location: /" + (location == null ? "" : location.getPathWithQueryParameters())
                + "\n\n" + tree);
        return List.of(file);
    }

    /**
     * Karibu's pretty tree ({@code toPrettyTree}), built the same way, with the component the
     * step acted on marked at the end of its line ({@link com.vaadin.testing.unified.internal.report.UnifiedReport#TREE_TARGET_MARK}).
     */
    static PrettyPrintTree tree(Component component, Component target) {
        List<PrettyPrintTree> children = new ArrayList<>();
        for (Component child : BrowserlessInternals.lifecycleHook().getAllChildren(component)) {
            children.add(tree(child, target));
        }
        String line = BrowserlessInternals.toPrettyString(component);
        return new PrettyPrintTree(component == target ? line + com.vaadin.testing.unified.internal.report.UnifiedReport.TREE_TARGET_MARK : line, children);
    }

    /** A password field's value shows as the reports show it: {@code ••••}. */
    static String maskPasswords(String tree) {
        return tree.replaceAll("(PasswordField\\[[^\\n]*?value=')[^'\\n]*(')", "$1••••$2");
    }

    @Override
    public void screenshot(Path file) {
        throw new UnsupportedOperationException("Browserless has no screenshots");
    }

    @Override
    public <T> Optional<T> unwrap(Class<T> type) {
        if (type.isInstance(window)) {
            // made current: the caller (BrowserlessEscapeHatch) works on the thread-locals of this window
            return Optional.of(type.cast(window()));
        }
        UI ui = window().getUI();
        if (type.isInstance(ui)) {
            return Optional.of(type.cast(ui));
        }
        if (type.isInstance(app)) {
            return Optional.of(type.cast(app));
        }
        return Optional.empty();
    }

    /** Browserless runs the UI in the test's JVM, with no browser: no trace, no network requests, no console. */
    @Override
    public java.util.Map<com.vaadin.testing.unified.spi.ReplayEvidence, String> leftOutOfReplay() {
        String why = "Browserless runs no browser";
        return java.util.Map.of(com.vaadin.testing.unified.spi.ReplayEvidence.TRACE, why + ", so there is no trace",
                com.vaadin.testing.unified.spi.ReplayEvidence.NETWORK, why + ": the UI runs in the test's JVM, with "
                        + "no network requests",
                com.vaadin.testing.unified.spi.ReplayEvidence.CONSOLE, why + ", so there is no browser console");
    }

    @Override
    public void close() {
        try {
            for (int i = children.size() - 1; i >= 0; i--) {
                children.get(i).close();
            }
        } finally {
            if (ACTIVE.get() == this) {
                ACTIVE.remove();
            }
            try {
                window().close();
            } finally {
                if (ownsUser) {
                    user.close();
                }
                if (ownsApp) {
                    app.close();
                    ACTIVE.remove();
                }
            }
        }
    }
}
