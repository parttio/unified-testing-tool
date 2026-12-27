package com.vaadin.testing.unified;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.platform.testkit.engine.EngineTestKit;
import org.junit.platform.testkit.engine.Events;

/**
 * A test has one page (#1227): its constructor, {@code @BeforeEach}, method and {@code @AfterEach} are given the same
 * one, and no other test is. Runs on the fake {@code browserless} of {@link UnifiedTestTest}.
 */
class OnePagePerTestTest {

    /** The pages each sample test was given, by who was given it: {@code opened:before}. */
    static final Map<String, UnifiedPage> PAGES = new ConcurrentHashMap<>();

    @TempDir
    Path evidenceDir;

    @BeforeEach
    void reset() {
        PAGES.clear();
        UnifiedTestTest.OPENED.clear();
        UnifiedTestTest.CALLS.clear();
    }

    private Events run(Class<?> samples) {
        return run(samples, "browserless");
    }

    private Events run(Class<?> samples, String tool) {
        return EngineTestKit.engine("junit-jupiter").selectors(selectClass(samples))
                .configurationParameter("vaadin.testing.tool", tool)
                .configurationParameter("vaadin.testing.view-diffs", "off")
                .configurationParameter("vaadin.testing.user-steps.log", "none")
                .configurationParameter("vaadin.testing.evidence-dir", evidenceDir.toString())
                .execute().testEvents();
    }

    private static void assertOpenedAndClosed(int pages) {
        assertEquals(pages, UnifiedTestTest.OPENED.size(), "pages opened");
        assertEquals(pages, UnifiedTestTest.CALLS.stream().filter("close"::equals).count(), "pages closed");
    }

    @UnifiedUITest
    @Tag("launched-only")
    static class Lifecycle {
        private String test;

        @BeforeEach
        void open(UnifiedPage page, org.junit.jupiter.api.TestInfo info) {
            test = info.getDisplayName().replaceAll("\\(.*", "");
            PAGES.put(test + ":before", page);
            page.navigate("people");
        }

        @AfterEach
        void leave(UnifiedPage page) {
            PAGES.put(test + ":after", page);
        }

        @Test
        void first(UnifiedPage page) {
            PAGES.put("first:test", page);
            page.navigate("orders");
        }

        @Test
        void second(UnifiedPage page) {
            PAGES.put("second:test", page);
        }
    }

    @Test
    void theLifecycleMethodsAndTheTestShareOnePage() {
        run(Lifecycle.class).assertStatistics(stats -> stats.succeeded(2).failed(0));

        assertSame(PAGES.get("first:before"), PAGES.get("first:test"));
        assertSame(PAGES.get("first:test"), PAGES.get("first:after"));
        assertSame(PAGES.get("second:before"), PAGES.get("second:test"));
        assertNotSame(PAGES.get("first:test"), PAGES.get("second:test"));
        assertOpenedAndClosed(2);
    }

    @Test
    void theStepsOfBeforeEachComeFirstInTheTestsUserSteps() throws Exception {
        run(Lifecycle.class);

        String steps = Files.readString(evidenceDir.resolve("OnePagePerTestTest$Lifecycle/first/user-steps.txt"));
        assertTrue(steps.indexOf("people") > 0 && steps.indexOf("people") < steps.indexOf("orders"), steps);
    }

    @UnifiedUITest
    @Tag("launched-only")
    static class Parameterized {
        private UnifiedPage opened;

        @BeforeEach
        void open(UnifiedPage page) {
            opened = page;
        }

        @ParameterizedTest
        @ValueSource(ints = { 1, 2 })
        void run(int n, UnifiedPage page) {
            assertSame(opened, page);
            PAGES.put("run" + n, page);
        }
    }

    @Test
    void eachRunOfAParameterizedTestHasItsOwnPage() {
        run(Parameterized.class).assertStatistics(stats -> stats.succeeded(2).failed(0));

        assertNotSame(PAGES.get("run1"), PAGES.get("run2"));
        assertOpenedAndClosed(2);
    }

    @UnifiedUITest
    @Tag("launched-only")
    static class Outer {
        private UnifiedPage opened;

        @BeforeEach
        void open(UnifiedPage page) {
            opened = page;
        }

        @Nested
        class Inner {
            @BeforeEach
            void openInner(UnifiedPage page) {
                assertSame(opened, page);
            }

            @Test
            void nested(UnifiedPage page) {
                assertSame(opened, page);
            }
        }
    }

    @Test
    void aNestedTestSharesThePageOfTheOuterBeforeEach() {
        run(Outer.class).assertStatistics(stats -> stats.succeeded(1).failed(0));

        assertOpenedAndClosed(1);
    }

    @UnifiedUITest
    @Tag("launched-only")
    static class Constructor {
        private final UnifiedPage injected;

        Constructor(UnifiedPage page) {
            injected = page;
        }

        @Test
        void first(UnifiedPage page) {
            assertSame(injected, page);
            PAGES.put("first", page);
        }

        @Test
        void second() {
            PAGES.put("second", injected);
        }
    }

    @Test
    void theConstructorSharesThePageOfItsTestOnly() {
        run(Constructor.class).assertStatistics(stats -> stats.succeeded(2).failed(0));

        assertNotSame(PAGES.get("first"), PAGES.get("second"));
        assertOpenedAndClosed(2);
        assertTrue(Files.exists(evidenceDir.resolve("OnePagePerTestTest$Constructor/second/user-steps.txt")));
    }

    @UnifiedUITest
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @Tag("launched-only")
    static class OneInstance {
        private final UnifiedPage injected;

        OneInstance(UnifiedPage page) {
            injected = page;
        }

        @Test
        void first(UnifiedPage page) {
            assertNotSame(injected, page);
            PAGES.put("first", page);
        }

        @Test
        void second(UnifiedPage page) {
            assertNotSame(injected, page);
            PAGES.put("second", page);
        }
    }

    @Test
    void testsOfOneInstanceNeverShareAPage() {
        run(OneInstance.class).assertStatistics(stats -> stats.succeeded(2).failed(0));

        assertNotSame(PAGES.get("first"), PAGES.get("second"));
    }

    @UnifiedUITest
    @Tag("launched-only")
    static class OnAPhone {
        @BeforeEach
        void open(UnifiedPage page) {
            PAGES.put("before", page);
        }

        @Test
        @Viewport(width = 375, height = 667)
        void onAPhone(UnifiedPage page) {
            PAGES.put("test", page);
        }
    }

    @Test
    void aTestWhoseViewportCantBeSetIsSkippedBeforeItsBeforeEach() {
        // the fake playwright of ViewportSkipTest can't set one
        run(OnAPhone.class, "playwright").assertStatistics(stats -> stats.aborted(1).succeeded(0).failed(0));

        assertEquals(Map.of(), PAGES);
    }

    @UnifiedUITest
    @Viewport(width = 375, height = 667)
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @Tag("launched-only")
    static class OnAPhoneWithTheClasssPage {
        OnAPhoneWithTheClasssPage(UnifiedPage page) {}

        @Test
        void onAPhone() {}
    }

    @Test
    void aTestOnItsClasssPageIsSkippedWhenThatPagesViewportCantBeSet() {
        run(OnAPhoneWithTheClasssPage.class, "playwright")
                .assertStatistics(stats -> stats.aborted(1).succeeded(0).failed(0));
    }

    @UnifiedUITest
    @Viewport(width = 375, height = 667)
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @Tag("launched-only")
    static class OuterOnAPhone {
        OuterOnAPhone(UnifiedPage page) {}

        @Nested
        class Inner {
            @BeforeEach
            void prepare() {}

            @Test
            void onItsOwnPage(UnifiedPage page) {
                PAGES.put("test", page);
            }
        }
    }

    @Test
    void aTestOnItsOwnPageIsntSkippedForThePageOfAnOuterClass() {
        run(OuterOnAPhone.class, "playwright")
                .assertStatistics(stats -> stats.succeeded(1).aborted(0).failed(0));
    }

    @UnifiedUITest
    @Tag("launched-only")
    static class FailsInBeforeEach {
        @BeforeEach
        void open(UnifiedPage page) {
            page.navigate("people");
            throw new IllegalStateException("no people today");
        }

        @Test
        void neverRuns(UnifiedPage page) {
            PAGES.put("test", page);
        }
    }

    @Test
    void aFailureInBeforeEachIsReportedWithTheTestsPageAndClosesIt() throws Exception {
        run(FailsInBeforeEach.class).assertStatistics(stats -> stats.failed(1));

        assertEquals(Map.of(), PAGES);
        assertOpenedAndClosed(1);
        String steps = Files.readString(
                evidenceDir.resolve("OnePagePerTestTest$FailsInBeforeEach/neverRuns/user-steps.txt"));
        assertTrue(steps.contains("no people today"), steps);
    }

    @UnifiedUITest
    @Tag("launched-only")
    static class SkippedWithConstructor {
        SkippedWithConstructor(UnifiedPage page) {
            PAGES.put("constructor", page);
        }

        @Test
        @RequiresBrowser
        void needsABrowser() {}
    }

    @Test
    void aSkippedTestLeavesNoPageOpen() {
        run(SkippedWithConstructor.class).assertStatistics(stats -> stats.skipped(1));

        assertEquals(UnifiedTestTest.OPENED.size(),
                UnifiedTestTest.CALLS.stream().filter("close"::equals).count(), "pages closed");
    }
}
