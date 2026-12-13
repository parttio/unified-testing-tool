package com.vaadin.testing.unified.vaadin8;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.testbench.ElementQuery;
import com.vaadin.testbench.HasTestBenchCommandExecutor;
import com.vaadin.testbench.TestBench;
import com.vaadin.testbench.TestBenchElement;
import com.vaadin.testbench.commands.TestBenchCommandExecutor;
import com.vaadin.testbench.elementsbase.AbstractElement;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.spi.AdapterSession;
import com.vaadin.testing.unified.spi.ElementFacts;
import com.vaadin.testing.unified.spi.Evidence;
import com.vaadin.testing.unified.spi.Filter;
import com.vaadin.testing.unified.spi.Highlight;
import com.vaadin.testing.unified.spi.QuerySpec;
import com.vaadin.testing.unified.spi.StaleElementException;
import java.io.IOException;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

/**
 * One test's page of a Vaadin 8 application, through TestBench 5.4. It finds the widgets of the declared subset
 * ({@link Kind}), converts the migrated application's paths ({@link Vaadin8Paths}), waits for Vaadin after every
 * action (TestBench's {@code waitForVaadin}, which asks each Vaadin 8 client on the page whether it is busy), and fails
 * with {@link NotSupportedOnVaadin8} on the rest.
 */
final class Vaadin8Session implements AdapterSession {

    /** Why a second window can't be opened or reached. */
    private static final String ONE_WINDOW = "the Vaadin 8 Testing Tool opens one window per test";

    private final WebDriver driver;
    private final Vaadin8Paths paths;
    private final Duration timeout;
    private final NameMap nameMap;
    private final Runnable onClose;

    Vaadin8Session(WebDriver driver, Vaadin8Paths paths, Duration timeout, NameMap nameMap, Runnable onClose) {
        this.driver = driver;
        this.paths = paths;
        this.timeout = timeout;
        this.nameMap = nameMap;
        this.onClose = onClose;
    }

    WebDriver driver() {
        return driver;
    }

    Duration timeout() {
        return timeout;
    }

    TestBenchElement wrap(WebElement e) {
        // TestBench's driver proxy already hands out TestBenchElements; wrapping one again gives null
        return e instanceof TestBenchElement tb ? tb : TestBench.createElement(e, executor());
    }

    TestBenchCommandExecutor executor() {
        return ((HasTestBenchCommandExecutor) driver).getCommandExecutor();
    }

    void waitForVaadin() {
        executor().waitForVaadin();
    }

    Object js(String script, Object... args) {
        return ((JavascriptExecutor) driver).executeScript(script, args);
    }

    Object jsAsync(String script, Object... args) {
        return ((JavascriptExecutor) driver).executeAsyncScript(script, args);
    }

    // ---------------------------------------------------------------- finding

    @Override
    public List<UnifiedElement> find(QuerySpec spec) {
        Kind kind = Kind.of(spec);
        try {
            List<TestBenchElement> candidates = candidates(kind, spec);
            if (candidates.isEmpty()) {
                return List.of();
            }
            WebElement scope = kind.isOverlay() || !(spec.parent() instanceof Vaadin8Element parent) ? null
                    : parent.element().getWrappedElement();
            String tag = kind == Kind.LOGIN ? "vaadin-login-form" : spec.tag();
            List<UnifiedElement> matching = new ArrayList<>();
            if (spec.filters().isEmpty() && scope == null) {
                candidates.forEach(e -> matching.add(new Vaadin8Element(this, kind, tag, e)));
                return matching;
            }
            List<?> facts = (List<?>) js(Scripts.FACTS, raw(candidates), scope);
            Names names = new Names(kind, candidates, facts);
            int nameless = 0;
            for (int i = 0; i < candidates.size(); i++) {
                Map<?, ?> f = (Map<?, ?>) facts.get(i);
                if (!Boolean.TRUE.equals(f.get("inside"))) {
                    continue;
                }
                Match match = matches(f, candidates.get(i), spec.filters(), names, i);
                if (match.matches()) {
                    matching.add(new Vaadin8Element(this, kind, tag, candidates.get(i), match.name()));
                } else if (match.name() == StandInName.NONE) {
                    nameless++;
                }
            }
            if (matching.isEmpty() && nameless > 0) {
                // a name nothing has, while some have none at all: the Name Map lacks it, and waiting won't help
                Optional<Filter> byName = spec.filters().stream()
                        .filter(f -> f.kind() == Filter.Kind.ACCESSIBLE_NAME && f.value() != null).findFirst();
                if (byName.isPresent() && !nameMap.has(byName.get().value())) {
                    throw nameMap.missing(byName.get().value(), kind.words(), nameless);
                }
            }
            return matching;
        } catch (StaleElementReferenceException e) {
            throw new StaleElementException("A Vaadin 8 element went away while it was looked up", e);
        }
    }

    /** Whether a candidate matched, and the name it was matched by, when a filter read it; else null. */
    private record Match(boolean matches, StandInName name) {}

    /**
     * The stand-in names (ADR 0034) of one lookup's candidates, all of one kind: their tooltips and their Name Map's
     * names, each read in one script for every candidate the first time one is needed.
     */
    private final class Names {
        private final Kind kind;
        private final List<TestBenchElement> candidates;
        private final List<?> facts;
        private List<?> mapped;
        private Tooltip[] tooltips;

        Names(Kind kind, List<TestBenchElement> candidates, List<?> facts) {
            this.kind = kind;
            this.candidates = candidates;
            this.facts = facts;
        }

        /** The tooltip's text of a candidate with neither a name nor an alt; those are read all at once. */
        String tooltip(int index) {
            if (tooltips == null) {
                tooltips = new Tooltip[candidates.size()];
                List<Integer> nameless = new ArrayList<>();
                for (int i = 0; i < candidates.size(); i++) {
                    Map<?, ?> f = (Map<?, ?>) facts.get(i);
                    if (Boolean.TRUE.equals(f.get("inside")) && unnamed(f)) {
                        nameless.add(i);
                    }
                }
                List<Tooltip> read = tooltips(nameless.stream().map(i -> candidates.get(i)).toList());
                for (int n = 0; n < nameless.size(); n++) {
                    tooltips[nameless.get(n)] = read.get(n);
                }
            }
            Tooltip tooltip = tooltips[index];
            return tooltip == null ? tooltips(List.of(candidates.get(index))).get(0).text() : tooltip.text();
        }

        String of(int index) {
            if (nameMap.isEmpty()) {
                return null;
            }
            if (mapped == null) {
                List<WebElement> all = raw(candidates);
                mapped = (List<?>) js(Scripts.NAME_MAP, all, nameMap.forScript(), all);
            }
            return (String) mapped.get(index);
        }
    }

    /**
     * The Name Map's name of one element of this kind, or null: its candidates are every element of the kind in the
     * page, which a container and a position count among.
     */
    String nameMapName(Kind kind, TestBenchElement element) {
        if (nameMap.isEmpty() || kind == null) {
            return null;
        }
        List<?> mapped = (List<?>) js(Scripts.NAME_MAP, raw(candidates(kind, null)), nameMap.forScript(),
                List.of(element.getWrappedElement()));
        return (String) mapped.get(0);
    }

    /**
     * The Findable View's sweep over every Wrapper type, which the View Diffs compare too: the types the Vaadin 8
     * Testing Tool doesn't support pass by quietly, finding nothing, as nowhere else (ADR 0031). Several Wrapper
     * types find the same widget (a {@code TextField} is what {@code UnifiedTextField}, {@code UnifiedEmailField},
     * {@code UnifiedNumberField}, {@code UnifiedIntegerField} and {@code UnifiedBigDecimalField} find): a widget is
     * listed under the first of them only, the most general, which the sweep asks for first (#971).
     */
    @Override
    public List<List<UnifiedElement>> findEach(List<QuerySpec> specs) {
        List<List<UnifiedElement>> found = new ArrayList<>();
        Map<Kind, Set<WebElement>> listed = new EnumMap<>(Kind.class);
        for (QuerySpec spec : specs) {
            try {
                Set<WebElement> seen = listed.computeIfAbsent(Kind.of(spec), k -> new HashSet<>());
                found.add(find(spec).stream().filter(e -> !(e instanceof Vaadin8Element v8)
                        || seen.add(v8.element().getWrappedElement())).toList());
            } catch (NotSupportedOnVaadin8 | NameMap.MissingEntry e) {
                found.add(List.of());
            }
        }
        return found;
    }

    private static List<WebElement> raw(List<? extends TestBenchElement> elements) {
        return elements.stream().map(TestBenchElement::getWrappedElement).toList();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private List<TestBenchElement> candidates(Kind kind, QuerySpec spec) {
        if (kind.element != null) {
            // TestBench's own query: the server-side component type, through Vaadin 8's component locator, in the
            // whole page; a scope is applied with the facts, which also works inside a grid's cell
            Class<? extends AbstractElement> type;
            try {
                type = (Class<? extends AbstractElement>) Class.forName(kind.element);
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException("TestBench 5's " + kind.element + " is not on the classpath", e);
            }
            return new ArrayList<>(new ElementQuery(type).context(driver).all());
        }
        By by = By.cssSelector(kind.selector);
        if (kind == Kind.CONTAINER) {
            Optional<Filter> exactId = spec == null ? Optional.empty() : spec.filters().stream()
                    .filter(f -> (f.kind() == Filter.Kind.ID || f.kind() == Filter.Kind.TEST_ID) && f.exact())
                    .findFirst();
            if (exactId.isPresent()) {
                by = By.id(exactId.get().value());
            }
        }
        List<TestBenchElement> found = new ArrayList<>();
        for (WebElement e : driver.findElements(by)) {
            found.add(wrap(e));
        }
        return found;
    }

    private Match matches(Map<?, ?> facts, TestBenchElement element, List<Filter> filters, Names names, int index) {
        StandInName name = null;
        for (Filter filter : filters) {
            boolean ok;
            switch (filter.kind()) {
                case LABEL -> ok = filter.matches((String) facts.get("label"));
                case ACCESSIBLE_NAME -> {
                    if (name == null) {
                        name = StandInName.of((String) facts.get("name"), (String) facts.get("alt"),
                                () -> names.tooltip(index), () -> names.of(index));
                    }
                    ok = filter.matches(name.name());
                }
                case TEXT, TEXT_MATCHING -> ok = filter.matches((String) facts.get("text"));
                case PLACEHOLDER -> ok = filter.matches((String) facts.get("placeholder"));
                // Vaadin 8 has no test id: the component's id (Component.setId) stands in for it (ADR 0031)
                case TEST_ID, ID -> ok = filter.matches((String) facts.get("id"));
                case CLASS_NAME -> ok = List.of(((String) facts.get("cls")).split("\\s+")).contains(filter.value());
                case ATTRIBUTE -> {
                    String value = attribute(names.kind, element, filter.name());
                    ok = filter.value() == null ? value != null : filter.matches(value);
                }
                case WITHOUT_ATTRIBUTE -> {
                    String value = attribute(names.kind, element, filter.name());
                    ok = filter.value() == null ? value == null : !filter.value().equals(value);
                }
                case THEME -> throw new NotSupportedOnVaadin8(filter.toString(),
                        "Vaadin 8 puts no theme variants in the page");
                default -> ok = false;
            }
            if (!ok) {
                return new Match(false, name);
            }
        }
        return new Match(true, name);
    }

    /** An attribute of a widget of this kind: a link's {@code href} and {@code target} are its {@code <a>}'s. */
    String attribute(Kind kind, TestBenchElement element, String name) {
        if (kind == Kind.LINK && ("href".equals(name) || "target".equals(name) || "download".equals(name))) {
            List<WebElement> anchors = element.findElements(By.tagName("a"));
            return anchors.isEmpty() ? null : anchors.get(0).getAttribute(name);
        }
        return element.getAttribute(name);
    }

    /**
     * The element's name, with a stand-in when Vaadin 8 renders none (ADR 0034): its image icon's alt, else its
     * tooltip, else its Name Map entry.
     */
    StandInName name(Map<?, ?> facts, TestBenchElement element, Kind kind) {
        return StandInName.of((String) facts.get("name"), (String) facts.get("alt"), () -> tooltip(element).text(),
                () -> nameMapName(kind, element));
    }

    /** Whether Vaadin 8 renders the element no name and no image alt: what takes a tooltip as its name. */
    private static boolean unnamed(Map<?, ?> facts) {
        return blank((String) facts.get("name")) && blank((String) facts.get("alt"));
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    // ---------------------------------------------------------------- tooltips

    /** The tooltip of {@code element}: its description and its error message, read without hovering (#966). */
    Tooltip tooltip(TestBenchElement element) {
        return tooltips(List.of(element)).get(0);
    }

    /**
     * The tooltips of these elements in one script, without hovering or waiting for one to open
     * ({@link Scripts#TOOLTIPS}).
     */
    List<Tooltip> tooltips(List<? extends TestBenchElement> elements) {
        if (elements.isEmpty()) {
            return List.of();
        }
        return Tooltip.fromScript(js(Scripts.TOOLTIPS, raw(elements)), elements.size());
    }

    /**
     * What failure messages and the Findable View show of each element, in one round trip, and one more for the Name
     * Map's names of each kind of nameless element. A stand-in name says where it came from
     * ({@link Vaadin8Element#standInNameSource()}).
     */
    @Override
    public List<ElementFacts> facts(List<UnifiedElement> elements) {
        List<WebElement> raw = new ArrayList<>();
        List<Vaadin8Element> v8s = new ArrayList<>();
        for (UnifiedElement e : elements) {
            if (!(e instanceof Vaadin8Element v8)) {
                return AdapterSession.super.facts(elements);
            }
            raw.add(v8.element().getWrappedElement());
            v8s.add(v8);
        }
        List<?> all;
        try {
            all = (List<?>) js(Scripts.FACTS, raw, null);
        } catch (StaleElementReferenceException e) {
            throw new StaleElementException("A Vaadin 8 element went away while it was read", e);
        }
        String[] mapped = mappedNames(v8s, all);
        Tooltip[] tips = tooltipsOfUnnamed(v8s, all);
        List<ElementFacts> facts = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            Map<?, ?> f = (Map<?, ?>) all.get(i);
            String id = (String) f.get("id");
            Vaadin8Element element = v8s.get(i);
            String mappedName = mapped[i];
            Tooltip tip = tips[i];
            StandInName name = StandInName.of((String) f.get("name"), (String) f.get("alt"),
                    () -> tip == null ? null : tip.text(), () -> mappedName);
            element.standIn(name);
            facts.add(new ElementFacts((String) f.get("label"), (String) f.get("text"), (String) f.get("placeholder"),
                    id, name.name().isEmpty() ? null : name.name(), null, null, false, Map.of(), id, null, null));
        }
        return facts;
    }

    /**
     * The tooltips of the elements among these with neither a name nor an alt, in one script; null for the others.
     * Read without hovering, so the Findable View lists the names they stand in for.
     */
    private Tooltip[] tooltipsOfUnnamed(List<Vaadin8Element> elements, List<?> facts) {
        Tooltip[] tips = new Tooltip[elements.size()];
        List<Integer> unnamed = new ArrayList<>();
        for (int i = 0; i < elements.size(); i++) {
            if (unnamed((Map<?, ?>) facts.get(i))) {
                unnamed.add(i);
            }
        }
        try {
            List<Tooltip> read = tooltips(unnamed.stream().map(i -> elements.get(i).element()).toList());
            for (int n = 0; n < unnamed.size(); n++) {
                tips[unnamed.get(n)] = read.get(n);
            }
        } catch (RuntimeException e) {
            // the facts are read without the tooltips
        }
        return tips;
    }

    /** The Name Map's names of the nameless elements among these, by kind, in one script a kind; null for others. */
    private String[] mappedNames(List<Vaadin8Element> elements, List<?> facts) {
        String[] mapped = new String[elements.size()];
        if (nameMap.isEmpty()) {
            return mapped;
        }
        Map<Kind, List<Integer>> nameless = new java.util.EnumMap<>(Kind.class);
        for (int i = 0; i < elements.size(); i++) {
            Map<?, ?> f = (Map<?, ?>) facts.get(i);
            String name = (String) f.get("name");
            String alt = (String) f.get("alt");
            Kind kind = elements.get(i).kind();
            if (kind != null && (name == null || name.isBlank()) && (alt == null || alt.isBlank())) {
                nameless.computeIfAbsent(kind, k -> new ArrayList<>()).add(i);
            }
        }
        nameless.forEach((kind, indexes) -> {
            try {
                List<WebElement> targets = indexes.stream()
                        .map(i -> elements.get(i).element().getWrappedElement()).toList();
                List<?> names = (List<?>) js(Scripts.NAME_MAP, raw(candidates(kind, null)), nameMap.forScript(),
                        targets);
                for (int n = 0; n < indexes.size(); n++) {
                    mapped[indexes.get(n)] = (String) names.get(n);
                }
            } catch (RuntimeException e) {
                // the facts are read without the Name Map's names of this kind
            }
        });
        return mapped;
    }

    // ---------------------------------------------------------------- navigating

    private static NotSupportedOnVaadin8 flowView(String call) {
        return new NotSupportedOnVaadin8(call, "it names a Flow view class, which a Vaadin 8 application doesn't"
                + " have: a Parity Check navigates by the migrated application's paths, navigate(\"profile\"), and"
                + " checks them with hasPath");
    }

    @Override
    public void navigate(Class<? extends Component> view) {
        throw flowView("navigate(" + view.getSimpleName() + ".class)");
    }

    @Override
    public void navigate(Class<? extends Component> view, Object urlParameter) {
        throw flowView("navigate(" + view.getSimpleName() + ".class, ..)");
    }

    @Override
    public void navigate(Class<? extends Component> view, RouteParameters parameters) {
        throw flowView("navigate(" + view.getSimpleName() + ".class, ..)");
    }

    @Override
    public void navigate(Class<? extends Component> view, RouteParameters parameters,
            com.vaadin.flow.router.QueryParameters query) {
        throw flowView("navigate(" + view.getSimpleName() + ".class, ..)");
    }

    @Override
    public void navigate(String path) {
        driver.get(paths.url(path));
        waitForVaadin();
    }

    @Override
    public void reload() {
        driver.navigate().refresh();
        waitForVaadin();
    }

    @Override
    public void goBack() {
        driver.navigate().back();
        waitForVaadin();
    }

    @Override
    public void goForward() {
        driver.navigate().forward();
        waitForVaadin();
    }

    @Override
    public boolean isAt(Class<? extends Component> view) {
        throw flowView("isAt(" + view.getSimpleName() + ".class)");
    }

    @Override
    public String currentPath() {
        return paths.path(driver.getCurrentUrl());
    }

    @Override
    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    @Override
    public Optional<String> queryParameter(String name) {
        String query = URI.create(driver.getCurrentUrl()).getRawQuery();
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
    public String title() {
        return driver.getTitle();
    }

    // ---------------------------------------------------------------- waiting, keys, evidence

    /** Auto-Wait: TestBench's {@code waitForVaadin}. */
    @Override
    public void sync() {
        waitForVaadin();
    }

    @Override
    public void pressKey(String key) {
        new Actions(driver).sendKeys(Vaadin8Element.seleniumKey(key)).perform();
        waitForVaadin();
    }

    @Override
    public void screenshot(Path file) {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.write(file, ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /** The failure screenshot, with the Step Target's box (ADR 0035). */
    @Override
    public Evidence writeFailureEvidence(Path directory, String name, UnifiedElement target) throws IOException {
        return new Evidence(List.of(screenshotInto(directory, name)), highlight(target));
    }

    @Override
    public Evidence writeStepSnapshot(Path directory, String name, UnifiedElement target) throws IOException {
        return new Evidence(List.of(screenshotInto(directory, name)), highlight(target));
    }

    private Path screenshotInto(Path directory, String name) throws IOException {
        Files.createDirectories(directory);
        Path file = directory.resolve(name + ".png");
        Files.write(file, ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
        return file;
    }

    /** The Step Target's box in the window's screenshot, in fractions of it; null without a target. */
    private Highlight highlight(UnifiedElement target) {
        if (!(target instanceof Vaadin8Element element)) {
            return null;
        }
        Object result;
        try {
            result = js(Scripts.TARGET_BOX, element.element().getWrappedElement());
        } catch (StaleElementReferenceException e) {
            return Highlight.gone();
        } catch (RuntimeException e) {
            return null; // the screenshot is kept without a box
        }
        if (!(result instanceof List<?> box) || box.size() != 6) {
            return Highlight.gone();
        }
        return Highlight.of(number(box.get(0)), number(box.get(1)), number(box.get(2)), number(box.get(3)),
                number(box.get(4)), number(box.get(5)));
    }

    private static double number(Object value) {
        return ((Number) value).doubleValue();
    }

    @Override
    public String browserName() {
        return "chrome";
    }

    // ---------------------------------------------------------------- windows and users

    @Override
    public AdapterSession openWindow() {
        throw new NotSupportedOnVaadin8("openWindow()", ONE_WINDOW);
    }

    @Override
    public com.vaadin.testing.unified.spi.WindowWatch watchWindows() {
        throw new NotSupportedOnVaadin8("windowOpenedBy(..)", ONE_WINDOW);
    }

    @Override
    public AdapterSession openAsUser(String username, String... roles) {
        throw new NotSupportedOnVaadin8("openAsUser(\"" + username + "\")", "a Vaadin 8 application has no"
                + " test-only login endpoint: sign in through the application's login form, in a User Task both"
                + " applications share");
    }

    @Override
    public AdapterSession openNewSession() {
        throw new NotSupportedOnVaadin8("openNewSession()", ONE_WINDOW);
    }

    /** No Escape Hatch (ADR 0033): {@code unwrap} on the page fails, naming the Parity Check. */
    @Override
    public <T> Optional<T> unwrap(Class<T> type) {
        return Optional.empty();
    }

    @Override
    public void close() {
        onClose.run();
    }
}
