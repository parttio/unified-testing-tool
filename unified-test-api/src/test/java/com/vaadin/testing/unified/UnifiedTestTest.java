package com.vaadin.testing.unified;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.spi.AdapterContext;
import com.vaadin.testing.unified.spi.AdapterSession;
import com.vaadin.testing.unified.spi.Evidence;
import com.vaadin.testing.unified.spi.TestingToolAdapter;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Opens and closes tests as a Test Runner without an integration would, on a fake Testing Tool (#1206). */
class UnifiedTestTest {

    static final List<AdapterContext> OPENED = new ArrayList<>();
    static final List<String> CALLS = new ArrayList<>();

    /** Registered for {@code browserless} in this module's tests only. */
    public static final class FakeBrowserless implements TestingToolAdapter {
        @Override
        public TestingTool tool() {
            return TestingTool.BROWSERLESS;
        }

        @Override
        public AdapterSession open(AdapterContext context) {
            OPENED.add(context);
            return (AdapterSession) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[] { AdapterSession.class }, (proxy, method, args) -> {
                        CALLS.add(method.getName());
                        return switch (method.getName()) {
                            case "writeFailureEvidence" -> Evidence.of(List.of(((Path) args[0]).resolve("failure.png")));
                            case "unwrap", "queryParameter", "heardViewport" -> Optional.empty();
                            case "find", "consoleErrors", "consoleMessages", "testEnded" -> List.of();
                            case "tracesSteps", "isAt" -> false;
                            default -> null;
                        };
                    });
        }
    }

    static final class Shared implements AutoCloseable {
        @Override
        public void close() {}
    }

    @TempDir
    Path dir;
    private final Map<String, String> before = new TreeMap<>();

    private void set(String key, String value) {
        before.put(key, System.getProperty(key, ""));
        System.setProperty(key, value);
    }

    @BeforeEach
    void settings() {
        OPENED.clear();
        CALLS.clear();
        set("vaadin.testing.tool", "browserless");
        set("vaadin.testing.evidence-dir", dir.toString());
        set("vaadin.testing.user-steps.log", "none");
        set("vaadin.testing.view-diffs", "off");
    }

    @AfterEach
    void restore() {
        before.forEach((key, value) -> {
            if (value.isEmpty()) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, value);
            }
        });
    }

    private String userSteps(String test) throws Exception {
        return Files.readString(dir.resolve(test).resolve("user-steps.txt"));
    }

    @Test
    void opensAPageAndReportsATestThatPassed() throws Exception {
        UnifiedTest test = UnifiedTest.open("greeting", "Ask for a greeting");
        test.page().navigate("hello");

        assertEquals(List.of(), test.close(false));

        String steps = userSteps("greeting/Ask-for-a-greeting");
        assertTrue(steps.startsWith("✔ greeting › Ask for a greeting"), steps);
        assertTrue(CALLS.contains("close"));
        assertTrue(OPENED.get(0).testClass().isEmpty() && OPENED.get(0).testMethod().isEmpty());
    }

    @Test
    void givesTheAdapterTheSpringContext() {
        Object spring = new Object();
        UnifiedTest.open(spring, "greeting", "with Spring").close(false);
        assertSame(spring, OPENED.get(0).springContext().orElseThrow());
    }

    @Test
    void reportsTheFailureItIsGiven() throws Exception {
        UnifiedTest test = UnifiedTest.open("greeting", "given failure");
        IllegalStateException failure = new IllegalStateException("no greeting today");

        List<Path> evidence = test.close(failure);

        assertEquals("failure.png", evidence.get(0).getFileName().toString());
        assertTrue(userSteps("greeting/given-failure").contains("no greeting today"));
        assertTrue(failure.getSuppressed().length > 0);
    }

    @Test
    void reportsAFailureItIsOnlyToldOf() throws Exception {
        assertFalse(UnifiedTest.open("greeting", "told of").close(true).isEmpty());
        assertTrue(userSteps("greeting/told-of").startsWith("✘ "));
    }

    @Test
    void keepsTheReportsOfTestsWithTheSameNameApart() throws Exception {
        UnifiedTest.open("greeting", "Same name").close(false);
        UnifiedTest.open("greeting", "Same name").close(true);
        assertTrue(userSteps("greeting/Same-name").startsWith("✔ "));
        assertTrue(userSteps("greeting/Same-name[2]").startsWith("✘ "));
    }

    @Test
    void writesInsideTheEvidenceDirectoryWhateverTheName() throws Exception {
        UnifiedTest.open("../features/été.feature", "../../a/b").close(false);
        UnifiedTest.open("挨拶", "挨拶する").close(false);
        try (var files = Files.walk(dir)) {
            List<String> reports = files.filter(f -> f.endsWith("user-steps.txt"))
                    .map(f -> dir.relativize(f).toString().replace('\\', '/')).toList();
            assertEquals(2, reports.size(), reports::toString);
            assertTrue(reports.stream().anyMatch(
                    r -> r.matches("features-ete-feature-[0-9a-f]+/a-b-[0-9a-f]+/user-steps.txt")), reports::toString);
            assertTrue(reports.stream().allMatch(r -> r.matches("[A-Za-z0-9/.-]+")), reports::toString);
        }
    }

    @Test
    void sharesRunScopedInstancesBetweenTests() {
        UnifiedTest.open("greeting", "first of run").close(false);
        UnifiedTest.open("greeting", "second of run").close(false);
        assertSame(OPENED.get(0).runScoped(Shared.class, Shared::new),
                OPENED.get(1).runScoped(Shared.class, Shared::new));
    }

    @Test
    void closesOnce() {
        UnifiedTest test = UnifiedTest.open("greeting", "closed twice");
        test.close(false);
        assertEquals(List.of(), test.close(true));
        assertEquals(1, CALLS.stream().filter("close"::equals).count());
    }

    @Test
    void failsToOpenWhenTheTestingToolCannotSetTheRunsViewport() {
        set("vaadin.testing.tool", "playwright");
        set("vaadin.testing.viewport", "375x667");
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> UnifiedTest.open("greeting", "on a phone"));
        assertTrue(e.getMessage().startsWith("Can't set the Viewport 375 × 667 exactly"), e.getMessage());
    }

    @Test
    void failsToOpenOnTheVaadin8TestingTool() {
        set("vaadin.testing.tool", "vaadin8");
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> UnifiedTest.open("greeting", "on Vaadin 8"));
        assertTrue(e.getMessage().contains("@ParityCheck"), e.getMessage());
    }
}
