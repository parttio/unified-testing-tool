package com.vaadin.testing.unified.testbench8;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.testbench.ElementQuery;
import com.vaadin.testbench.HasTestBenchCommandExecutor;
import com.vaadin.testbench.TestBench;
import com.vaadin.testbench.TestBenchElement;
import com.vaadin.testbench.commands.TestBenchCommandExecutor;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.spi.AdapterSession;
import com.vaadin.testing.unified.spi.Evidence;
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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

/** Throwaway (spike #927): one test's view of a Vaadin 8 application through TestBench 5.4. */
final class Vaadin8Session implements AdapterSession {

    /** Flow component types a test asked for that the Vaadin 8 Testing Tool has no counterpart for. */
    static final Set<String> UNSUPPORTED = new LinkedHashSet<>();

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (!UNSUPPORTED.isEmpty()) {
                System.err.println("[vaadin8-spike] looked up with no Vaadin 8 counterpart: " + UNSUPPORTED);
            }
        }));
    }

    /**
     * Facts of each element, in one round trip: what the filters compare. Labels come from the caption the
     * element's aria-labelledby points at (Vaadin 8 binds captions that way, #822), the text from a button's
     * caption, a notification without its assistive prefix ("Info: ").
     */
    static final String FACTS = """
            return arguments[0].map(e => {
              const clean = s => s == null ? null : s.replace(/\\s+/g, ' ').trim();
              const textOf = n => {
                if (!n) return null;
                const c = n.cloneNode(true);
                c.querySelectorAll('.v-assistive-device-only, .v-required-field-indicator').forEach(x => x.remove());
                return clean(c.textContent);
              };
              let label = null;
              const ids = e.getAttribute('aria-labelledby');
              if (ids) {
                label = ids.split(/\\s+/).map(id => document.getElementById(id)).filter(Boolean)
                  .map(n => textOf(n.querySelector('.v-captiontext') || n)).join(' ');
              }
              let text;
              if (e.classList.contains('v-Notification')) {
                text = [...e.querySelectorAll('.v-Notification-caption, .v-Notification-description')]
                  .map(textOf).filter(t => t).join(' ');
              } else if (e.classList.contains('v-button')) {
                text = textOf(e.querySelector('.v-button-caption'));
              } else if (e.tagName === 'INPUT' || e.tagName === 'TEXTAREA') {
                text = '';
              } else {
                text = textOf(e);
              }
              const aria = e.getAttribute('aria-label');
              return {label: label, text: text, name: clean(aria) || label || text || '',
                placeholder: e.getAttribute('placeholder'), id: e.id || null, cls: e.getAttribute('class') || ''};
            });
            """;

    private final WebDriver driver;
    private final String baseUrl;
    private final Duration timeout;

    Vaadin8Session(WebDriver driver, String baseUrl, Duration timeout) {
        this.driver = driver;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.timeout = timeout;
    }

    WebDriver driver() {
        return driver;
    }

    TestBenchElement wrap(WebElement e) {
        return e instanceof TestBenchElement tb ? tb : TestBench.createElement(e, executor());
    }

    TestBenchCommandExecutor executor() {
        return ((HasTestBenchCommandExecutor) driver).getCommandExecutor();
    }

    Object js(String script, Object... args) {
        return ((JavascriptExecutor) driver).executeScript(script, args);
    }

    // ---------------------------------------------------------------- finding

    @Override
    public List<UnifiedElement> find(QuerySpec spec) {
        Kind kind = Kind.of(spec.tag());
        if (kind == null) {
            UNSUPPORTED.add(spec.componentType().getSimpleName() + " (" + spec.tag() + ")");
            return List.of();
        }
        try {
            List<TestBenchElement> candidates = candidates(kind, spec.parent());
            if (candidates.isEmpty()) {
                return List.of();
            }
            List<TestBenchElement> matching = new ArrayList<>();
            if (spec.filters().isEmpty()) {
                matching.addAll(candidates);
            } else {
                List<?> facts = (List<?>) js(FACTS, candidates.stream().map(TestBenchElement::getWrappedElement).toList());
                for (int i = 0; i < candidates.size(); i++) {
                    if (matches((Map<?, ?>) facts.get(i), candidates.get(i), spec.filters())) {
                        matching.add(candidates.get(i));
                    }
                }
            }
            return matching.stream().<UnifiedElement>map(e -> new Vaadin8Element(this, kind, spec.tag(), e)).toList();
        } catch (StaleElementReferenceException e) {
            throw new StaleElementException("A Vaadin 8 element went away while it was looked up", e);
        }
    }

    private List<TestBenchElement> candidates(Kind kind, UnifiedElement parent) {
        SearchContext context = parent instanceof Vaadin8Element v8 ? v8.element() : driver;
        if (kind.element == null) { // notifications: overlays at the page's end, whatever the scope
            List<TestBenchElement> found = new ArrayList<>();
            for (WebElement e : driver.findElements(By.cssSelector(".v-Notification"))) {
                // TestBench's driver proxy already hands out TestBenchElements; wrapping one again gives null
                found.add(e instanceof TestBenchElement tb ? tb : TestBench.createElement(e, executor()));
            }
            return found;
        }
        // TestBench's own query: the server-side component type, through Vaadin 8's component locator
        List<? extends TestBenchElement> all = new ElementQuery<>(kind.element).context(context).all();
        return new ArrayList<>(all);
    }

    private static boolean matches(Map<?, ?> facts, TestBenchElement element, List<Filter> filters) {
        for (Filter filter : filters) {
            boolean ok = switch (filter.kind()) {
                case LABEL -> filter.matches((String) facts.get("label"));
                case ACCESSIBLE_NAME -> filter.matches((String) facts.get("name"));
                case TEXT -> filter.matches((String) facts.get("text"));
                case PLACEHOLDER -> filter.matches((String) facts.get("placeholder"));
                // Vaadin 8 has no test id: the component's id (Component.setId) stands in for it
                case TEST_ID, ID -> filter.matches((String) facts.get("id"));
                case CLASS_NAME -> List.of(((String) facts.get("cls")).split("\\s+")).contains(filter.value());
                case ATTRIBUTE -> filter.matches(element.getAttribute(filter.name()));
                case WITHOUT_ATTRIBUTE -> element.getAttribute(filter.name()) == null;
                case THEME -> throw new UnsupportedOperationException(
                        "Vaadin 8 has no theme variants on the client: " + filter);
            };
            if (!ok) {
                return false;
            }
        }
        return true;
    }

    // ---------------------------------------------------------------- navigating

    private static UnsupportedOperationException flowOnly(String what) {
        return new UnsupportedOperationException(what + " names a Flow view class, which a Vaadin 8 application"
                + " doesn't have: navigate by path in a Parity Check (spike #927, API leak)");
    }

    @Override
    public void navigate(Class<? extends Component> view) {
        throw flowOnly("navigate(" + view.getSimpleName() + ".class)");
    }

    @Override
    public void navigate(Class<? extends Component> view, Object urlParameter) {
        throw flowOnly("navigate(" + view.getSimpleName() + ".class, ..)");
    }

    @Override
    public void navigate(Class<? extends Component> view, RouteParameters parameters) {
        throw flowOnly("navigate(" + view.getSimpleName() + ".class, ..)");
    }

    @Override
    public void navigate(String path) {
        String p = path.startsWith("/") ? path.substring(1) : path;
        driver.get(baseUrl + "/" + p);
        executor().waitForVaadin();
    }

    @Override
    public void reload() {
        driver.navigate().refresh();
        executor().waitForVaadin();
    }

    @Override
    public boolean isAt(Class<? extends Component> view) {
        throw flowOnly("isAt(" + view.getSimpleName() + ".class)");
    }

    @Override
    public String currentPath() {
        String path = URI.create(driver.getCurrentUrl()).getPath();
        String basePath = URI.create(baseUrl).getPath();
        if (basePath != null && !basePath.isEmpty() && path.startsWith(basePath)) {
            path = path.substring(basePath.length());
        }
        return path.replaceAll("^/+", "").replaceAll("/+$", "");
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

    /** Auto-Wait: TestBench's waitForVaadin, which asks every Vaadin 8 client on the page whether it is busy. */
    @Override
    public void sync() {
        executor().waitForVaadin();
    }

    @Override
    public void pressKey(String key) {
        new Actions(driver).sendKeys(Vaadin8Element.seleniumKey(key)).perform();
        executor().waitForVaadin();
    }

    @Override
    public void screenshot(Path file) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.write(file, ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    @Override
    public Evidence writeFailureEvidence(Path directory, String name, UnifiedElement target) throws java.io.IOException {
        Files.createDirectories(directory);
        Path file = directory.resolve(name + ".png");
        Files.write(file, ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
        return Evidence.of(List.of(file));
    }

    @Override
    public String browserName() {
        return "Chrome (TestBench 5.4, Vaadin 8)";
    }

    // ---------------------------------------------------------------- windows and users: not in the spike

    @Override
    public AdapterSession openWindow() {
        throw new UnsupportedOperationException("openWindow is not in the Vaadin 8 spike");
    }

    @Override
    public AdapterSession openAsUser(String username, String... roles) {
        throw new UnsupportedOperationException("A Vaadin 8 application has no test-only login endpoint: sign in"
                + " through its login form (spike #927)");
    }

    @Override
    public AdapterSession openNewSession() {
        throw new UnsupportedOperationException("openNewSession is not in the Vaadin 8 spike");
    }

    @Override
    public <T> Optional<T> unwrap(Class<T> type) {
        return type.isInstance(driver) ? Optional.of(type.cast(driver)) : Optional.empty();
    }

    /** Back to a blank page with no cookies, so the next test starts a new Vaadin session. */
    @Override
    public void close() {
        try {
            driver.manage().deleteAllCookies();
            driver.get("about:blank");
        } catch (RuntimeException ignored) {
            // the next test's navigate starts over
        }
    }

    Duration timeout() {
        return timeout;
    }
}
