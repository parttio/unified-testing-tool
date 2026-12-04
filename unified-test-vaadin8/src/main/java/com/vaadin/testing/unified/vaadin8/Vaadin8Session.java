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
import java.util.List;
import java.util.Map;
import java.util.Optional;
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

    /** How long a hovered control's tooltip may take to open: Vaadin 8 opens it after 750 ms by default. */
    private static final Duration TOOLTIP_OPENS = Duration.ofMillis(2500);
    /** How long a tooltip may take to close once the pointer has left. */
    private static final Duration TOOLTIP_CLOSES = Duration.ofMillis(1500);
    private static final long POLL_MILLIS = 50;

    private final WebDriver driver;
    private final Vaadin8Paths paths;
    private final Duration timeout;
    private final Runnable onClose;

    Vaadin8Session(WebDriver driver, Vaadin8Paths paths, Duration timeout, Runnable onClose) {
        this.driver = driver;
        this.paths = paths;
        this.timeout = timeout;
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
            WebElement scope = kind == Kind.NOTIFICATION || !(spec.parent() instanceof Vaadin8Element parent) ? null
                    : parent.element().getWrappedElement();
            List<TestBenchElement> matching = new ArrayList<>();
            if (spec.filters().isEmpty() && scope == null) {
                matching.addAll(candidates);
            } else {
                List<?> facts = (List<?>) js(Scripts.FACTS, raw(candidates), scope);
                for (int i = 0; i < candidates.size(); i++) {
                    Map<?, ?> f = (Map<?, ?>) facts.get(i);
                    if (Boolean.TRUE.equals(f.get("inside")) && matches(f, candidates.get(i), spec.filters())) {
                        matching.add(candidates.get(i));
                    }
                }
            }
            return matching.stream().<UnifiedElement>map(e -> new Vaadin8Element(this, kind, spec.tag(), e)).toList();
        } catch (StaleElementReferenceException e) {
            throw new StaleElementException("A Vaadin 8 element went away while it was looked up", e);
        }
    }

    /**
     * The Findable View's sweep over every Wrapper type: the types the Vaadin 8 Testing Tool doesn't support pass by
     * quietly, finding nothing, as nowhere else (ADR 0031).
     */
    @Override
    public List<List<UnifiedElement>> findEach(List<QuerySpec> specs) {
        List<List<UnifiedElement>> found = new ArrayList<>();
        for (QuerySpec spec : specs) {
            try {
                found.add(find(spec));
            } catch (NotSupportedOnVaadin8 e) {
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
            Optional<Filter> exactId = spec.filters().stream()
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

    private boolean matches(Map<?, ?> facts, TestBenchElement element, List<Filter> filters) {
        for (Filter filter : filters) {
            boolean ok = switch (filter.kind()) {
                case LABEL -> filter.matches((String) facts.get("label"));
                case ACCESSIBLE_NAME -> filter.matches(name(facts, element).name());
                case TEXT -> filter.matches((String) facts.get("text"));
                case PLACEHOLDER -> filter.matches((String) facts.get("placeholder"));
                // Vaadin 8 has no test id: the component's id (Component.setId) stands in for it (ADR 0031)
                case TEST_ID, ID -> filter.matches((String) facts.get("id"));
                case CLASS_NAME -> List.of(((String) facts.get("cls")).split("\\s+")).contains(filter.value());
                case ATTRIBUTE -> filter.value() == null ? element.getAttribute(filter.name()) != null
                        : filter.matches(element.getAttribute(filter.name()));
                case WITHOUT_ATTRIBUTE -> element.getAttribute(filter.name()) == null;
                case THEME -> throw new NotSupportedOnVaadin8(filter.toString(),
                        "Vaadin 8 puts no theme variants in the page");
            };
            if (!ok) {
                return false;
            }
        }
        return true;
    }

    /**
     * The element's name, with a stand-in when Vaadin 8 renders none (ADR 0034): its image icon's alt, else its
     * tooltip, which is read by hovering it, so only for an element with neither a name nor an alt.
     */
    StandInName name(Map<?, ?> facts, TestBenchElement element) {
        return StandInName.of((String) facts.get("name"), (String) facts.get("alt"), () -> tooltip(element).text());
    }

    // ---------------------------------------------------------------- tooltips

    /** What a tooltip shows: its description and the component's error message. */
    record Tooltip(String text, String error) {
        static final Tooltip NONE = new Tooltip("", "");
    }

    /**
     * Hovers {@code element} and reads the tooltip Vaadin 8 opens for it, then moves the pointer away and waits for
     * the tooltip to close, so that the next one read is the next element's. {@link Tooltip#NONE} when none opens.
     */
    Tooltip tooltip(TestBenchElement element) {
        closeTooltip();
        new Actions(driver).moveToElement(element.getWrappedElement()).perform();
        try {
            long deadline = System.nanoTime() + TOOLTIP_OPENS.toNanos();
            while (true) {
                if (js(Scripts.TOOLTIP) instanceof Map<?, ?> shown) {
                    return new Tooltip(String.valueOf(shown.get("text")), String.valueOf(shown.get("error")));
                }
                if (System.nanoTime() > deadline) {
                    return Tooltip.NONE;
                }
                pause();
            }
        } finally {
            closeTooltip();
        }
    }

    private void closeTooltip() {
        if (js(Scripts.TOOLTIP) == null) {
            return;
        }
        new Actions(driver).moveToLocation(0, 0).perform();
        long deadline = System.nanoTime() + TOOLTIP_CLOSES.toNanos();
        while (js(Scripts.TOOLTIP) != null && System.nanoTime() < deadline) {
            pause();
        }
    }

    private static void pause() {
        try {
            Thread.sleep(POLL_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for a tooltip", e);
        }
    }

    /** What failure messages and the Findable View show of each element, in one round trip. */
    @Override
    public List<ElementFacts> facts(List<UnifiedElement> elements) {
        List<WebElement> raw = new ArrayList<>();
        for (UnifiedElement e : elements) {
            if (!(e instanceof Vaadin8Element v8)) {
                return AdapterSession.super.facts(elements);
            }
            raw.add(v8.element().getWrappedElement());
        }
        List<?> all;
        try {
            all = (List<?>) js(Scripts.FACTS, raw, null);
        } catch (StaleElementReferenceException e) {
            throw new StaleElementException("A Vaadin 8 element went away while it was read", e);
        }
        List<ElementFacts> facts = new ArrayList<>();
        for (Object o : all) {
            Map<?, ?> f = (Map<?, ?>) o;
            String name = (String) f.get("name");
            String alt = (String) f.get("alt");
            String id = (String) f.get("id");
            // no tooltip here: hovering every nameless element of a view to list it costs too much
            facts.add(new ElementFacts((String) f.get("label"), (String) f.get("text"), (String) f.get("placeholder"),
                    id, name == null || name.isEmpty() ? alt : name, null, null, false, Map.of(), id, null, null));
        }
        return facts;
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
    public boolean isAt(Class<? extends Component> view) {
        throw flowView("isAt(" + view.getSimpleName() + ".class)");
    }

    @Override
    public String currentPath() {
        return paths.path(driver.getCurrentUrl());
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
        throw new NotSupportedOnVaadin8("openWindow()", "the Vaadin 8 Testing Tool opens one window per test");
    }

    @Override
    public AdapterSession openAsUser(String username, String... roles) {
        throw new NotSupportedOnVaadin8("openAsUser(\"" + username + "\")", "a Vaadin 8 application has no"
                + " test-only login endpoint: sign in through the application's login form, in a User Task both"
                + " applications share");
    }

    @Override
    public AdapterSession openNewSession() {
        throw new NotSupportedOnVaadin8("openNewSession()", "the Vaadin 8 Testing Tool opens one window per test");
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
