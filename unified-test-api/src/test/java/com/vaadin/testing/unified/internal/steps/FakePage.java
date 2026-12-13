package com.vaadin.testing.unified.internal.steps;

import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.internal.TestRun;
import com.vaadin.testing.unified.internal.UnifiedPageImpl;
import com.vaadin.testing.unified.spi.AdapterSession;
import com.vaadin.testing.unified.spi.ElementFacts;
import com.vaadin.testing.unified.spi.Filter;
import com.vaadin.testing.unified.component.UnifiedMessageList;
import com.vaadin.testing.unified.spi.GridAccess;
import com.vaadin.testing.unified.spi.MenuBarAccess;
import com.vaadin.testing.unified.spi.MessageListAccess;
import com.vaadin.testing.unified.spi.QuerySpec;
import com.vaadin.testing.unified.spi.TabSheetAccess;
import com.vaadin.testing.unified.spi.ConfirmDialogAccess;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * A page of fake components for tests of the User Step recording: each has a tag and properties ({@code label},
 * {@code text}, {@code testId}, ...). Lookups match the tag ({@code *} any) and the filters. A component with
 * {@code in} lies in the container whose {@code testId} that is: a lookup inside that container finds it, and its
 * facts name that test id as its nearest ancestor's; any other lookup ignores the scope.
 */
final class FakePage {

    final List<Map<String, String>> components = new CopyOnWriteArrayList<>();
    final List<String> actions = new CopyOnWriteArrayList<>();
    /**
     * Each lookup the adapter was asked for: {@code find}, {@code findEach} for several types at once, or
     * {@code viewFacts} for the facts of several types' matches at once.
     */
    final List<String> finds = new CopyOnWriteArrayList<>();
    /** What a lookup of a tag throws instead of finding: {@code findErrors.put("a", new UnsupportedOperationException(..))}. */
    final Map<String, RuntimeException> findErrors = new java.util.concurrent.ConcurrentHashMap<>();
    /** What the application does when a component is clicked, e.g. log an error. */
    Runnable onClick = () -> { };
    /** What the page does when a component is focused, e.g. {@link #moveFocus} to it as a browser does. */
    java.util.function.Consumer<Map<String, String>> onFocus = c -> { };
    /** The page's path, which a click may change ({@link #onClick}). */
    volatile String path = "people";
    /** Each call to {@code currentPath}, which a browser's view reads with its facts instead (#880). */
    final java.util.concurrent.atomic.AtomicInteger pathReads = new java.util.concurrent.atomic.AtomicInteger();
    /** What the browser's one view script throws; null when it reads the view. */
    volatile RuntimeException viewFactsError;
    /** The errors the fake browser's console holds until they are read. */
    final List<String> console = new CopyOnWriteArrayList<>();
    final StepRecorder steps = new StepRecorder();
    /** Every call into the fake adapter: its session, its elements and their grids. */
    final java.util.concurrent.atomic.AtomicInteger adapterCalls = new java.util.concurrent.atomic.AtomicInteger();
    final UnifiedPageImpl page;

    /** What the layout script returns in a browser (ADR 0011); null when it can't measure. */
    volatile String layout;
    /**
     * The Reach of each match of a target, by the target's CSS selector, in document order: {@code "visible"},
     * {@code "clipped:div#box"}, {@code "behind:the AppLayout drawer"}. The layout script's matches are built from it
     * when {@link #layout} is null.
     */
    final Map<String, List<String>> reaches = new java.util.concurrent.ConcurrentHashMap<>();
    /** The subject's Reach when the layout script is asked about one: {@code "behind:the AppLayout drawer"}. */
    volatile String subjectReach;
    /** The page's whole URL, as a browser shows it. */
    volatile String url = "http://localhost:8080/people";
    /** Every URL the page's browser requested, as a browser tells them. */
    final List<String> requested = new CopyOnWriteArrayList<>();
    /**
     * Whether the page opened a window since the window watch started, e.g. set by {@link #onClick}; the window it
     * opened is this same fake page.
     */
    volatile boolean windowOpened;
    /** Each window watch: {@code watch}, then {@code unwatch} when closed. */
    final List<String> watches = new CopyOnWriteArrayList<>();
    /** What going back or forward in the browser's history does to the page; null for nothing. */
    volatile Runnable onHistory;
    /** What a click throws, e.g. a browser's "intercepts pointer events"; null for none. */
    volatile RuntimeException clickError;
    /**
     * Whether the facts carry the state with a grid's row count and column headers and a message list's message
     * count, as a browser's facts script reads them; when false, they carry no state.
     */
    volatile boolean summariesInFacts;
    /** Each call to a grid's or a message list's access: {@code rowCount}, {@code columnHeaders}, {@code messages}. */
    final List<String> summaryReads = new CopyOnWriteArrayList<>();

    FakePage() {
        this(TestingTool.BROWSERLESS, null);
    }

    /** A fake page on this Testing Tool, at this Viewport (a browser's) or none. */
    FakePage(TestingTool tool, com.vaadin.testing.unified.ViewportSize viewport) {
        AdapterSession session = (AdapterSession) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] { AdapterSession.class }, counted((proxy, method, args) -> switch (method.getName()) {
                    case "find" -> {
                        finds.add("find");
                        yield find((QuerySpec) args[0]);
                    }
                    case "findEach" -> {
                        finds.add("findEach");
                        yield ((List<?>) args[0]).stream().map(q -> find((QuerySpec) q)).toList();
                    }
                    case "viewFacts" -> {
                        // a browser's one script: the path, every lookup and its matches' facts, no elements
                        finds.add("viewFacts");
                        if (viewFactsError != null) {
                            throw viewFactsError;
                        }
                        yield new com.vaadin.testing.unified.spi.ViewFacts(path,
                                ((List<?>) args[0]).stream().map(q -> facts(find((QuerySpec) q))).toList());
                    }
                    case "facts" -> facts((List<?>) args[0]);
                    case "isAt" -> true;
                    case "notificationsCloseOnATimer" -> false;
                    case "currentPath" -> {
                        pathReads.incrementAndGet();
                        yield path;
                    }
                    case "title" -> "People";
                    case "currentUrl" -> url;
                    case "requestedUrls" -> List.copyOf(requested);
                    case "watchWindows" -> {
                        watches.add("watch");
                        windowOpened = false;
                        Object window = proxy;
                        yield new com.vaadin.testing.unified.spi.WindowWatch() {
                            @Override
                            public AdapterSession opened() {
                                return windowOpened ? (AdapterSession) window : null;
                            }

                            @Override
                            public void close() {
                                watches.add("unwatch");
                            }
                        };
                    }
                    case "unwrap", "queryParameter", "heardViewport" -> Optional.empty();
                    case "navigate" -> {
                        actions.add("navigate " + args[0]);
                        yield null;
                    }
                    case "goBack", "goForward" -> {
                        actions.add(method.getName());
                        if (onHistory != null) {
                            onHistory.run();
                        }
                        yield null;
                    }
                    case "openWindow", "openAsUser", "openNewSession" -> proxy;
                    case "consoleErrors" -> {
                        List<String> errors = List.copyOf(console);
                        console.clear();
                        yield errors;
                    }
                    case "measureLayout" -> {
                        if (layout != null) {
                            yield layout;
                        }
                        if (reaches.isEmpty() && subjectReach == null) {
                            throw new UnsupportedOperationException("this fake can't measure the layout");
                        }
                        yield layoutOf((List<?>) args[0]);
                    }
                    // where a Video Walkthrough shows the Step Target (ADR 0036)
                    case "videoBox" -> com.vaadin.testing.unified.spi.Highlight.box(0.1, 0.2, 0.3, 0.4);
                    case "hashCode" -> 1;
                    default -> null;
                }));
        steps.session(null, session);
        if (viewport != null) {
            steps.viewport(viewport, false);
        }
        page = new UnifiedPageImpl(new TestRun(tool, session, Duration.ofMillis(200), steps, null, false,
                viewport == null ? com.vaadin.testing.unified.internal.Settings.DEFAULT_VIEWPORT : viewport));
    }

    /**
     * One match: {@code "clipped:div#box"}, or {@code "behind#vaadin-button@1"} for a cover that is itself a match:
     * the second of the target with that selector.
     */
    private static String match(String reach, List<?> targets) {
        int at = reach.startsWith("behind#") ? "behind".length() : -1;
        if (at > 0) {
            String[] cover = reach.substring(at + 1).split("@");
            int target = -1;
            for (int t = 0; t < targets.size(); t++) {
                if (((com.vaadin.testing.unified.spi.LayoutScript.Target) targets.get(t)).css().equals(cover[0])) {
                    target = t;
                }
            }
            return "{\"box\":[0,0,10,10],\"reach\":\"" + reach.substring(0, at) + "\",\"by\":\"" + cover[0]
                    + "\",\"byMatch\":[" + target + "," + cover[1] + "]}";
        }
        String[] parts = reach.split(":", 2);
        return "{\"box\":[0,0,10,10],\"reach\":\"" + parts[0] + "\""
                + (parts.length > 1 ? ",\"by\":\"" + parts[1] + "\"" : "") + "}";
    }

    /** The layout script's result for these targets, from {@link #reaches}. */
    private String layoutOf(List<?> targets) {
        StringBuilder matches = new StringBuilder("[");
        for (int t = 0; t < targets.size(); t++) {
            String css = ((com.vaadin.testing.unified.spi.LayoutScript.Target) targets.get(t)).css();
            matches.append(t == 0 ? "" : ",").append('[');
            List<String> list = reaches.getOrDefault(css, List.of());
            for (int i = 0; i < list.size(); i++) {
                matches.append(i == 0 ? "" : ",").append(match(list.get(i), targets));
            }
            matches.append(']');
        }
        String subject = "";
        if (subjectReach != null) {
            String[] reach = subjectReach.split(":", 2);
            subject = ",\"subject\":{\"box\":[0,0,10,10],\"reach\":\"" + reach[0] + "\""
                    + (reach.length > 1 ? ",\"by\":\"" + reach[1] + "\"" : "") + "}";
        }
        return "{\"findings\":[],\"matches\":" + matches.append(']') + ",\"appLayouts\":[],\"menuBars\":[]"
                + subject + "}";
    }

    /** Adds a component: {@code add("vaadin-text-field", "label", "Name")}. */
    FakePage add(String tag, String... properties) {
        Map<String, String> component = new HashMap<>();
        component.put("tag", tag);
        for (int i = 0; i < properties.length; i += 2) {
            component.put(properties[i], properties[i + 1]);
        }
        components.add(component);
        return this;
    }

    private List<UnifiedElement> find(QuerySpec spec) {
        if (spec.tag() != null) {
            for (String tag : com.vaadin.testing.unified.internal.BrowserQueries.tags(spec.tag())) {
                if (findErrors.containsKey(tag)) {
                    throw findErrors.get(tag);
                }
            }
        }
        return components.stream()
                .filter(c -> spec.tag().equals("*")
                        || com.vaadin.testing.unified.internal.BrowserQueries.tags(spec.tag()).contains(c.get("tag")))
                .filter(c -> spec.parent() == null || spec.parent().getProperty("testId") == null
                        || spec.parent().getProperty("testId").equals(c.get("in")))
                .filter(c -> spec.filters().stream().allMatch(f -> f.kind() == Filter.Kind.WITHOUT_ATTRIBUTE
                        ? f.value() == null ? !c.containsKey(f.name()) : !f.value().equals(c.get(f.name())) : f.kind() == Filter.Kind.ATTRIBUTE && f.value() == null
                        ? c.containsKey(f.name()) : f.matches(c.get(property(f)))))
                .map(this::element)
                .toList();
    }

    /**
     * Each element's facts as read through it, whether it is an internal part ({@code "internalPart"}) and whether
     * it is decorative ({@code "decorative"}).
     */
    private List<ElementFacts> facts(List<?> elements) {
        return elements.stream().map(o -> {
            UnifiedElement e = (UnifiedElement) o;
            ElementFacts f = ElementFacts.read(e);
            // its data-* attributes but the test id, which the view reads as a name of its own
            Map<String, String> data = new java.util.TreeMap<>();
            componentOf.getOrDefault(e, Map.of()).forEach((k, v) -> {
                if (k.startsWith("data-") && !k.equals("data-testid")) {
                    data.put(k, v);
                }
            });
            return new ElementFacts(f.label(), f.text(), f.placeholder(), f.testId(), f.accessibleName(),
                    e.getAttribute("in"), e.getAttribute("inId"), Boolean.parseBoolean(e.getAttribute("internalPart")),
                    data, e.getAttribute("id")).with(node(e.getAttribute("node")), summariesInFacts ? state(e) : null)
                    .withAncestors(ancestors(e.getAttribute("ancestors")))
                    .withDecorative(Boolean.parseBoolean(e.getAttribute("decorative")));
        }).toList();
    }

    /** The Flow state nodes around a component from its {@code "ancestors"} property, {@code "1:3,1:2"}. */
    private static List<ElementFacts.Node> ancestors(String ancestors) {
        return ancestors == null ? List.of()
                : java.util.Arrays.stream(ancestors.split(",")).map(FakePage::node).toList();
    }

    /** The state read one by one, with the summary {@link #summariesInFacts} carries, read without the access. */
    private ElementFacts.State state(UnifiedElement e) {
        ElementFacts.State s = com.vaadin.testing.unified.internal.ComponentStates.read(e);
        Map<String, String> c = componentOf.getOrDefault(e, Map.of());
        Integer count = null;
        List<String> headers = null;
        if (isGrid(c)) {
            String rows = c.getOrDefault("rows", "");
            count = rows.isEmpty() ? 0 : rows.split(";").length;
            headers = List.of(c.getOrDefault("headers", "").split(","));
        } else if (c.containsKey("messages")) {
            String messages = c.get("messages");
            count = messages.isEmpty() ? 0 : messages.split("\\|").length;
        }
        return new ElementFacts.State(s.visible(), s.enabled(), s.value(), s.checked(), s.invalid(), s.errorMessage(),
                s.readOnly(), s.required(), s.opened(), s.selectedTab(), count, headers).withAria(s.aria())
                .withFocused(s.focused());
    }

    /** Moves focus to the component: it has focus, and no other has (#1170). */
    void moveFocus(Map<String, String> to) {
        components.forEach(c -> c.remove("focused"));
        to.put("focused", "true");
    }

    /** A component's Flow state node from its {@code "node"} property, {@code "1:7"}; none without one. */
    private static ElementFacts.Node node(String node) {
        if (node == null) {
            return null;
        }
        String[] parts = node.split(":");
        return new ElementFacts.Node(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
    }

    /** Each element handed out, with the component it stands for. */
    private final Map<Object, Map<String, String>> componentOf = java.util.Collections.synchronizedMap(
            new java.util.IdentityHashMap<>());

    private static String property(Filter f) {
        return switch (f.kind()) {
            case LABEL, ACCESSIBLE_NAME -> "label";
            case TEXT, TEXT_MATCHING -> "text";
            case TEST_ID -> "testId";
            case PLACEHOLDER -> "placeholder";
            case ID -> "id";
            case CLASS_NAME -> "className";
            case THEME -> "theme";
            case ATTRIBUTE, WITHOUT_ATTRIBUTE -> f.name();
        };
    }

    private UnifiedElement element(Map<String, String> component) {
        UnifiedElement e = elementProxy(component);
        componentOf.put(e, component);
        return e;
    }

    private UnifiedElement elementProxy(Map<String, String> component) {
        return (UnifiedElement) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] { UnifiedElement.class, com.vaadin.testing.unified.spi.ElementIdentity.class,
                        com.vaadin.testing.unified.spi.StandInNameSource.class },
                counted((proxy, method, args) -> switch (method.getName()) {
                    // a stand-in name, as the Vaadin 8 Testing Tool gives one: {@code "nameFrom"} says from where
                    case "standInNameSource" -> Optional.empty();
                    case "matchedNameFrom" -> Optional.ofNullable(component.get("nameFrom"));
                    // the same component, found by another lookup
                    case "isSameElement" -> componentOf.get(args[0]) == component;
                    case "isVisible" -> {
                        if ("throws".equals(component.get("visible"))) {
                            throw new IllegalStateException("the element went stale");
                        }
                        yield !"false".equals(component.get("visible"));
                    }
                    case "isEnabled" -> !"false".equals(component.get("enabled"));
                    case "hasFocus" -> "true".equals(component.get("focused"));
                    case "isFullScreen" -> "true".equals(component.get("fullScreen"));
                    // its box from its "box" property, "x,y,width,height"; empty without one
                    case "getBox" -> {
                        String[] b = component.getOrDefault("box", "0,0,0,0").split(",");
                        yield new com.vaadin.testing.unified.Box(Double.parseDouble(b[0]), Double.parseDouble(b[1]),
                                Double.parseDouble(b[2]), Double.parseDouble(b[3]));
                    }
                    // the page's order is the order the components were added
                    case "isBefore" -> components.indexOf(component) < components.indexOf(componentOf.get(args[0]));
                    case "getText" -> component.getOrDefault("text", "");
                    case "getVisibleText" -> "false".equals(component.get("visible")) ? ""
                            : component.getOrDefault("text", "");
                    case "getCssValue" -> component.get("css " + args[0]);
                    case "getAccessibleName" -> InvocationHandler.invokeDefault(proxy, method, args);
                    case "getTag" -> component.get("tag");
                    // the components with this tag that lie in it ("in" its test id), in the order added
                    case "findChildren" -> components.stream()
                            .filter(c -> component.get("testId") != null && component.get("testId").equals(c.get("in")))
                            .filter(c -> "*".equals(args[0]) || args[0].equals(c.get("tag")))
                            .map(this::element).toList();
                    case "getProperty", "getAttribute" -> component.get((String) args[0]);
                    case "getPropertyBoolean" -> Boolean.valueOf(component.get((String) args[0]));
                    case "getPropertyInteger" -> component.get((String) args[0]) == null ? null
                            : Integer.valueOf(component.get((String) args[0]));
                    case "tryUnwrap" -> args[0] == MenuBarAccess.class ? Optional.of(menuBar(component))
                            : args[0] == com.vaadin.testing.unified.spi.SelectionAccess.class
                                    && component.containsKey("selectedItems") ? Optional.of(selection(component))
                            : args[0] == TabSheetAccess.class && component.containsKey("tabs")
                                    ? Optional.of(tabs(component))
                            : args[0] == MessageListAccess.class ? Optional.of(messageList(component))
                            : args[0] == GridAccess.class && isGrid(component) ? Optional.of(grid(component))
                            : Optional.empty();
                    case "unwrap" -> args[0] == MessageListAccess.class ? messageList(component)
                            : args[0] == GridAccess.class && isGrid(component) ? grid(component)
                            : args[0] == TabSheetAccess.class ? tabs(component)
                            : args[0] == ConfirmDialogAccess.class ? confirmDialog(component)
                            : args[0] == com.vaadin.testing.unified.spi.LoginAccess.class ? login(component) : null;
                    case "setValueAsUser" -> {
                        component.put("value", String.valueOf(args[0]));
                        component.put("checked", String.valueOf(args[0]));
                        actions.add("set " + args[0]);
                        yield null;
                    }
                    case "setProperty" -> {
                        component.put((String) args[0], String.valueOf(args[1]));
                        actions.add("property " + args[0] + "=" + args[1]);
                        yield null;
                    }
                    case "click", "focus", "pressKey", "hover", "doubleClick" -> {
                        actions.add(method.getName() + " " + component.get("tag"));
                        if (method.getName().equals("focus")) {
                            onFocus.accept(component);
                        }
                        if (method.getName().equals("click")) {
                            if (clickError != null) {
                                throw clickError;
                            }
                            onClick.run();
                        }
                        yield null;
                    }
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> null;
                }));
    }

    /**
     * A login form or overlay: it posts forms unless {@code "postsForms"} is {@code "false"}; signing in records
     * the username and the password, as the application receives them; a password {@code "boom"} fails with it.
     */
    private com.vaadin.testing.unified.spi.LoginAccess login(Map<String, String> component) {
        return new com.vaadin.testing.unified.spi.LoginAccess() {
            @Override
            public boolean postsForms() {
                return !"false".equals(component.get("postsForms"));
            }

            @Override
            public void login(String username, String password) {
                actions.add("login " + username + " " + password);
                if ("boom".equals(password)) {
                    throw new IllegalStateException("the form rejected " + username + "/" + password);
                }
            }

            @Override
            public void forgotPassword() {
                actions.add("forgot password");
            }
        };
    }

    /**
     * A confirm dialog's buttons from its {@code "buttons"} property, by role and text
     * ({@code "CONFIRM=Delete,CANCEL=Keep editing"}); pressing one closes the dialog.
     */
    private ConfirmDialogAccess confirmDialog(Map<String, String> component) {
        return new ConfirmDialogAccess() {
            @Override
            public Map<Role, String> buttons() {
                Map<Role, String> buttons = new java.util.EnumMap<>(Role.class);
                for (String button : component.getOrDefault("buttons", "").split(",")) {
                    String[] roleAndText = button.split("=", 2);
                    buttons.put(Role.valueOf(roleAndText[0]), roleAndText[1]);
                }
                return buttons;
            }

            @Override
            public void press(Role role) {
                component.put("opened", "false");
                actions.add("press " + role);
            }
        };
    }

    /**
     * A menu bar's items from its properties: {@code "items"} for the top level, {@code "items File/Export"}
     * under a path, and {@code "disabled"} listing the paths of disabled items ({@code "File/Print"}).
     */
    private static MenuBarAccess menuBar(Map<String, String> component) {
        return new MenuBarAccess() {
            @Override
            public List<String> items(List<String> path) {
                String key = path.isEmpty() ? "items" : "items " + String.join("/", path);
                return List.of(component.getOrDefault(key, "").split(","));
            }

            @Override
            public void click(List<String> path, boolean throughOverflow) { }

            @Override
            public boolean isEnabled(List<String> path, boolean throughOverflow) {
                return !List.of(component.getOrDefault("disabled", "").split(",")).contains(String.join("/", path));
            }
        };
    }

    /**
     * A tab bar's tabs from its {@code "tabs"} property ({@code "Orders,Users"}), the selected one in
     * {@code "selected"}, and the tabs holding a link in {@code "links"}: a link a browser follows by clicking it.
     */
    private TabSheetAccess tabs(Map<String, String> component) {
        return new TabSheetAccess() {
            @Override
            public List<String> tabs() {
                return List.of(component.getOrDefault("tabs", "").split(","));
            }

            @Override
            public String selectedTab() {
                return component.get("selected");
            }

            @Override
            public boolean isEnabled(String label) {
                return true;
            }

            @Override
            public void select(String label) {
                component.put("selected", label);
                actions.add("select " + label);
            }

            @Override
            public Optional<UnifiedElement> link(String label) {
                return List.of(component.getOrDefault("links", "").split(",")).contains(label)
                        ? Optional.of(element(new HashMap<>(Map.of("tag", "a", "text", label)))) : Optional.empty();
            }

            @Override
            public UnifiedElement content() {
                return null;
            }
        };
    }

    /** A selection field whose selected items' labels are its {@code "selectedItems"}: {@code "Urgent,Home"}. */
    private static com.vaadin.testing.unified.spi.SelectionAccess selection(Map<String, String> component) {
        return new com.vaadin.testing.unified.spi.SelectionAccess() {
            @Override
            public List<String> selectedItems() {
                String selected = component.getOrDefault("selectedItems", "");
                return selected.isEmpty() ? List.of() : List.of(selected.split(","));
            }

            @Override
            public List<String> items() {
                return selectedItems();
            }

            @Override
            public void select(String label) {
                component.put("selectedItems", label);
            }

            @Override
            public void deselect(String label) {
            }

            @Override
            public void clear() {
                component.put("selectedItems", "");
            }
        };
    }

    /**
     * A message list's messages from its {@code "messages"} property, read again on every call so that a test can
     * add a reply later: {@code "Assistant:Hi!|You:Soup"}.
     */
    private MessageListAccess messageList(Map<String, String> component) {
        return () -> {
            summaryReads.add("messages");
            String messages = component.getOrDefault("messages", "");
            return messages.isEmpty() ? List.of() : java.util.Arrays.stream(messages.split("\\|"))
                    .map(m -> new UnifiedMessageList.Message(m.substring(0, m.indexOf(':')),
                            m.substring(m.indexOf(':') + 1)))
                    .toList();
        };
    }

    /**
     * A grid's rows from its {@code "headers"} ({@code "Name,Email"}) and {@code "rows"} ({@code "Alan|alan@x;Ada|ada@x"})
     * properties; it reads cells only, as the Findable View does.
     */
    private static boolean isGrid(Map<String, String> component) {
        return component.containsKey("headers") || component.containsKey("rows");
    }

    private GridAccess grid(Map<String, String> component) {
        List<String> headers = List.of(component.getOrDefault("headers", "").split(","));
        String rows = component.getOrDefault("rows", "");
        List<String[]> cells = rows.isEmpty() ? List.of()
                : java.util.Arrays.stream(rows.split(";")).map(r -> r.split("\\|", -1)).toList();
        return (GridAccess) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] { GridAccess.class },
                counted((proxy, method, args) -> switch (method.getName()) {
                    case "rowCount" -> {
                        summaryReads.add("rowCount");
                        yield cells.size();
                    }
                    case "columnHeaders" -> {
                        summaryReads.add("columnHeaders");
                        yield headers;
                    }
                    case "cellText" -> cells.get((Integer) args[0])[(Integer) args[1]];
                    case "columnTexts" -> cells.stream().map(r -> r[(Integer) args[0]]).toList();
                    case "isSelected" -> List.of(component.getOrDefault("selected", "").split(","))
                            .contains(String.valueOf(args[0]));
                    case "loadedRows" -> loadedRows(component, cells);
                    default -> method.isDefault() ? InvocationHandler.invokeDefault(proxy, method, args) : null;
                }));
    }

    /**
     * A grid's loaded rows for a View Diff (#828), only when it has {@code "keys"}, each row's data key
     * ({@code "1;2"}): selected by its index in {@code "selected"} ({@code "0,2"}), details open by its index in
     * {@code "details"}, sorted by {@code "sort"} ({@code "0:ASCENDING"}). Null without keys.
     */
    private static com.vaadin.testing.unified.spi.GridRows loadedRows(Map<String, String> component,
            List<String[]> cells) {
        if (!component.containsKey("keys")) {
            return null;
        }
        String[] keys = component.get("keys").split(";");
        List<String> selected = List.of(component.getOrDefault("selected", "").split(","));
        List<String> details = List.of(component.getOrDefault("details", "").split(","));
        List<com.vaadin.testing.unified.spi.GridRows.Row> rows = new java.util.ArrayList<>();
        for (int i = 0; i < cells.size(); i++) {
            rows.add(new com.vaadin.testing.unified.spi.GridRows.Row(keys[i], i, List.of(cells.get(i)),
                    selected.contains(String.valueOf(i)), details.contains(String.valueOf(i))));
        }
        List<com.vaadin.testing.unified.spi.GridRows.Sort> sort = new java.util.ArrayList<>();
        if (component.containsKey("sort")) {
            String[] s = component.get("sort").split(":");
            sort.add(new com.vaadin.testing.unified.spi.GridRows.Sort(Integer.parseInt(s[0]),
                    com.vaadin.flow.data.provider.SortDirection.valueOf(s[1])));
        }
        return new com.vaadin.testing.unified.spi.GridRows(rows, sort);
    }

    private InvocationHandler counted(InvocationHandler handler) {
        return (proxy, method, args) -> {
            adapterCalls.incrementAndGet();
            return handler.invoke(proxy, method, args);
        };
    }

    /** The recorded steps as text, one line each, without the header line. */
    String lines() {
        String text = new UserStepsReport("demo.FakeTest", "test", "test", "browserless", "passed", null, steps)
                .text();
        return text.substring(text.indexOf('\n') + 1);
    }
}
