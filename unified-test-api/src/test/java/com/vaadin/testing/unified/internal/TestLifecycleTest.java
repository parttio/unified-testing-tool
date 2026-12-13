package com.vaadin.testing.unified.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.RequiresBrowser;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.internal.steps.Revision;
import com.vaadin.testing.unified.internal.steps.StepRecorder;
import com.vaadin.testing.unified.spi.AdapterContext;
import com.vaadin.testing.unified.spi.AdapterSession;
import com.vaadin.testing.unified.spi.TestingToolAdapter;
import java.io.IOException;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Drives {@link TestLifecycle} the way any Test Runner integration would, with no JUnit context: plain
 * classes and methods, a hand-made {@link AdapterContext} and a fake adapter.
 */
class TestLifecycleTest {

    // ---------------------------------------------------------------- a fake Testing Tool

    /** Records what the lifecycle asks of the session. */
    static final class FakeSession {
        final List<String> calls = new ArrayList<>();
        /** The Testing Tool's evidence files; null for a screenshot named as asked, in the directory asked. */
        List<Path> evidence;
        IOException evidenceFailure;
        /** A text the Testing Tool writes as its failure evidence, failure.tree.txt, as Browserless does; null for none. */
        String evidenceText;
        boolean traces;
        /** What find returns: nothing by default. */
        List<com.vaadin.testing.unified.UnifiedElement> found = List.of();
        /** What measureLayout returns, as the layout script's JSON; null when the Testing Tool can't measure. */
        String layout;
        /** Why this Testing Tool can't set a Viewport; null when it can. */
        String cannotSetViewport;
        /** What the browser's console got, read once: every message, or its errors only. */
        final List<com.vaadin.testing.unified.spi.ConsoleMessage> console = new ArrayList<>();
        /** What the Testing Tool can't record for a Replay, and why. */
        final Map<com.vaadin.testing.unified.spi.ReplayEvidence, String> leftOut = new java.util.EnumMap<>(
                com.vaadin.testing.unified.spi.ReplayEvidence.class);
        /** The browser the session names; null for none. */
        String browser;
        /** When the session's Video Walkthrough began; null when it records none. */
        Long videoStart;
        /** What the server has heard, one answer per call, the last repeated; none: the app doesn't tell. */
        final List<com.vaadin.testing.unified.ViewportSize> heard = new java.util.ArrayList<>();

        private List<com.vaadin.testing.unified.spi.ConsoleMessage> drain(
                java.util.function.Predicate<com.vaadin.testing.unified.spi.ConsoleMessage> kept) {
            List<com.vaadin.testing.unified.spi.ConsoleMessage> read = console.stream().filter(kept).toList();
            console.clear();
            return read;
        }

        AdapterSession proxy() {
            return (AdapterSession) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[] { AdapterSession.class }, (proxy, method, args) -> {
                        calls.add(method.getName() + (args == null ? "" : java.util.Arrays.asList(args)));
                        return switch (method.getName()) {
                            case "writeFailureEvidence" -> {
                                if (evidenceFailure != null) {
                                    throw evidenceFailure;
                                }
                                if (evidenceText != null) {
                                    Path tree = ((Path) args[0]).resolve(args[1] + ".tree.txt");
                                    Files.createDirectories(tree.getParent());
                                    Files.writeString(tree, evidenceText);
                                    yield com.vaadin.testing.unified.spi.Evidence.of(List.of(tree));
                                }
                                yield com.vaadin.testing.unified.spi.Evidence.of(evidence != null ? evidence
                                        : List.of(((Path) args[0]).resolve(args[1] + ".png")));
                            }
                            case "writeStepSnapshot" -> com.vaadin.testing.unified.spi.Evidence.of(
                                    List.of(((Path) args[0]).resolve(args[1] + ".png")));
                            case "testEnded" -> traces ? List.of(((Path) args[0]).resolve("trace.zip")) : List.of();
                            case "tracesSteps" -> traces;
                            case "unwrap", "queryParameter" -> Optional.empty();
                            case "heardViewport" -> heard.isEmpty() ? Optional.empty()
                                    : Optional.of(heard.size() == 1 ? heard.get(0) : heard.remove(0));
                            case "measureLayout" -> {
                                if (layout == null) {
                                    throw new UnsupportedOperationException("this Testing Tool can't measure the layout");
                                }
                                yield layout;
                            }
                            case "setViewport" -> {
                                if (cannotSetViewport != null) {
                                    throw new UnsupportedOperationException(cannotSetViewport);
                                }
                                yield null;
                            }
                            case "find" -> found;
                            // another window records into the same list
                            case "openWindow", "openAsUser", "openNewSession" -> proxy;
                            case "isAt" -> false;
                            case "browserName" -> browser;
                            case "videoStartNanos" -> videoStart == null ? java.util.OptionalLong.empty()
                                    : java.util.OptionalLong.of(videoStart);
                            case "consoleMessages" -> drain(m -> true);
                            case "leftOutOfReplay" -> leftOut;
                            case "consoleErrors" -> drain(m -> m.level().equals("ERROR")).stream()
                                    .map(com.vaadin.testing.unified.spi.ConsoleMessage::text).toList();
                            default -> null;
                        };
                    });
        }
    }

    final FakeSession session = new FakeSession();
    final List<AdapterContext> opened = new ArrayList<>();

    @TempDir
    Path evidenceDir;

    static final TestLifecycle.TestId SAVES = new TestLifecycle.TestId("demo.ProfileTest", "saves", "saves", null);

    private TestLifecycle lifecycle(String tool) {
        return lifecycle(tool, Map.of());
    }

    private TestLifecycle lifecycle(String tool, Map<String, String> more) {
        return lifecycle(tool, more, new java.util.Properties(), Map.of());
    }

    /** With the test JVM's system properties and environment the Replay line is written from. */
    private TestLifecycle lifecycle(String tool, Map<String, String> more, java.util.Properties system,
            Map<String, String> env) {
        Map<String, String> all = new java.util.HashMap<>(more);
        all.putAll(Map.of(Settings.TOOL, tool, Settings.EVIDENCE_DIR, evidenceDir.toString(),
                Settings.USER_STEPS_LOG, "none"));
        Settings settings = Settings.from(ConfigurationSource.of(all));
        return new TestLifecycle(settings, t -> new TestingToolAdapter() {
            @Override
            public TestingTool tool() {
                return t;
            }

            @Override
            public AdapterSession open(AdapterContext context) {
                opened.add(context);
                return session.proxy();
            }
        }, system, env);
    }

    /** What a Test Runner without JUnit would hand the adapter. */
    record PlainContext(Class<?> test, Method method) implements AdapterContext {
        @Override public Optional<String> configuration(String key) { return Optional.empty(); }
        @Override public Duration timeout() { return Duration.ofSeconds(1); }
        @Override public Optional<Class<?>> testClass() { return Optional.of(test); }
        @Override public Optional<Method> testMethod() { return Optional.ofNullable(method); }
        @Override public <T extends AutoCloseable> T runScoped(Class<T> key, Supplier<T> create) { return create.get(); }
        @Override public Optional<Object> springContext() { return Optional.empty(); }
    }

    // ---------------------------------------------------------------- sample tests (plain classes, never run)

    @Retention(RetentionPolicy.RUNTIME)
    @RequiresBrowser
    @interface VisualCheck {}

    @RequiresBrowser
    interface BrowserOnly {}

    static class Plain {
        void anyTool() {}

        @RequiresBrowser
        void inBrowser() {}

        @RequiresTestingTool(TestingTool.SELENIUM)
        void onSelenium() {}

        @VisualCheck
        void throughMetaAnnotation() {}
    }

    @RequiresBrowser
    static class BrowserClass {
        void anything() {}
    }

    static class ImplementsBrowserOnly implements BrowserOnly {
        void anything() {}
    }

    static class ExtendsBrowserClass extends BrowserClass {}

    private static Method method(Class<?> type, String name) throws NoSuchMethodException {
        return type.getDeclaredMethod(name);
    }

    // ---------------------------------------------------------------- Capabilities

    @Test
    void decidesFromTheMethodsCapabilities() throws Exception {
        TestLifecycle browserless = lifecycle("browserless");
        assertTrue(browserless.decide(method(Plain.class, "anyTool"), Plain.class).runs());
        assertEquals(new TestLifecycle.Decision(false, "Requires a real browser, this run uses BROWSERLESS"),
                browserless.decide(method(Plain.class, "inBrowser"), Plain.class));
        assertEquals(new TestLifecycle.Decision(false, "Requires [SELENIUM], this run uses BROWSERLESS"),
                browserless.decide(method(Plain.class, "onSelenium"), Plain.class));
        assertFalse(browserless.decide(method(Plain.class, "throughMetaAnnotation"), Plain.class).runs());

        TestLifecycle playwright = lifecycle("playwright");
        assertEquals(new TestLifecycle.Decision(true, "Runs on PLAYWRIGHT"),
                playwright.decide(method(Plain.class, "inBrowser"), Plain.class));
        assertFalse(playwright.decide(method(Plain.class, "onSelenium"), Plain.class).runs());
    }

    @Test
    void decidesFromTheClassesCapabilities() throws Exception {
        TestLifecycle browserless = lifecycle("browserless");
        assertFalse(browserless.decide(BrowserClass.class, BrowserClass.class).runs());
        assertFalse(browserless.decide(method(BrowserClass.class, "anything"), BrowserClass.class).runs());
        assertFalse(browserless.decide(method(ImplementsBrowserOnly.class, "anything"), ImplementsBrowserOnly.class).runs());
        // a base class's Capabilities apply to the test classes that extend it
        assertFalse(browserless.decide(ExtendsBrowserClass.class, ExtendsBrowserClass.class).runs());
        assertFalse(browserless.decide(method(BrowserClass.class, "anything"), ExtendsBrowserClass.class).runs());
    }

    // ---------------------------------------------------------------- the Parity Check (ADR 0033)

    @ParityCheck
    static class InParityCheck {
        void anything() {}
    }

    static class ExtendsInParityCheck extends InParityCheck {}

    static class PartlyInParityCheck {
        @ParityCheck
        void marked() {}

        void unmarked() {}
    }

    static class WithNestedParityCheck {
        @ParityCheck
        class Nested {
            void anything() {}
        }
    }

    @Test
    void vaadin8RunsOnlyTheParityCheck() throws Exception {
        TestLifecycle vaadin8 = lifecycle("vaadin8");
        TestLifecycle.Decision skipped = vaadin8.decide(method(Plain.class, "anyTool"), Plain.class);
        assertEquals(new TestLifecycle.Decision(false, "Not part of the Parity Check: the Vaadin 8 Testing Tool"
                + " (vaadin.testing.tool=vaadin8) runs only the tests marked @ParityCheck"), skipped);
        assertFalse(vaadin8.decide(Plain.class, Plain.class).runs(), "a class with no marked test");

        assertEquals(new TestLifecycle.Decision(true, "Runs on VAADIN_8"),
                vaadin8.decide(method(InParityCheck.class, "anything"), InParityCheck.class));
        assertTrue(vaadin8.decide(InParityCheck.class, InParityCheck.class).runs());
        assertTrue(vaadin8.decide(ExtendsInParityCheck.class, ExtendsInParityCheck.class).runs(), "inherited");
        assertTrue(vaadin8.decide(method(InParityCheck.class, "anything"), ExtendsInParityCheck.class).runs());

        // a class runs when some of its tests are marked; the unmarked ones are skipped
        assertTrue(vaadin8.decide(PartlyInParityCheck.class, PartlyInParityCheck.class).runs());
        assertTrue(vaadin8.decide(method(PartlyInParityCheck.class, "marked"), PartlyInParityCheck.class).runs());
        assertFalse(vaadin8.decide(method(PartlyInParityCheck.class, "unmarked"), PartlyInParityCheck.class).runs());

        assertTrue(vaadin8.decide(WithNestedParityCheck.class, WithNestedParityCheck.class).runs());
        assertTrue(vaadin8.decide(method(WithNestedParityCheck.Nested.class, "anything"),
                WithNestedParityCheck.Nested.class).runs());

        // a real browser, and still only what the other Capabilities allow
        assertFalse(vaadin8.decide(method(BrowserClass.class, "anything"), BrowserClass.class).runs());
    }

    @Test
    void aTestMarkedParityCheckSaysSoInItsUserStepsJsonAndAnUnmarkedOneLeavesTheFieldOut() throws Exception {
        assertTrue(TestLifecycle.marksParityCheck(method(InParityCheck.class, "anything"), InParityCheck.class));
        assertTrue(TestLifecycle.marksParityCheck(method(InParityCheck.class, "anything"), ExtendsInParityCheck.class));
        assertTrue(TestLifecycle.marksParityCheck(method(PartlyInParityCheck.class, "marked"), PartlyInParityCheck.class));
        assertFalse(TestLifecycle.marksParityCheck(method(PartlyInParityCheck.class, "unmarked"),
                PartlyInParityCheck.class), "a marked method beside it doesn't mark it");
        assertTrue(TestLifecycle.marksParityCheck(method(WithNestedParityCheck.Nested.class, "anything"),
                WithNestedParityCheck.Nested.class));
        assertFalse(TestLifecycle.marksParityCheck(method(Plain.class, "anyTool"), Plain.class));

        Path json = evidenceDir.resolve("ProfileTest").resolve("saves").resolve("user-steps.json");
        TestLifecycle.OpenTest marked = lifecycle("browserless")
                .open(new PlainContext(Plain.class, method(Plain.class, "anyTool")), new StepRecorder(), SAVES);
        marked.close(null, new TestLifecycle.TestId("demo.ProfileTest", "saves", "saves", null, true));
        assertTrue(Files.readString(json).contains("\"tool\": \"browserless\",\n  \"parityCheck\": true,"),
                Files.readString(json));

        TestLifecycle.OpenTest unmarked = lifecycle("browserless")
                .open(new PlainContext(Plain.class, method(Plain.class, "anyTool")), new StepRecorder(), SAVES);
        unmarked.close(null, SAVES);
        assertFalse(Files.readString(json).contains("parityCheck"), "optional fields are left out");
    }

    @Test
    void otherToolsRunMarkedAndUnmarkedTestsAlike() throws Exception {
        for (String tool : List.of("browserless", "playwright", "selenium")) {
            TestLifecycle lifecycle = lifecycle(tool);
            assertTrue(lifecycle.decide(method(PartlyInParityCheck.class, "unmarked"), PartlyInParityCheck.class).runs());
            assertTrue(lifecycle.decide(method(InParityCheck.class, "anything"), InParityCheck.class).runs());
        }
    }

    @Test
    void parityCheckIsTaggedForTheBuild() {
        org.junit.jupiter.api.Tag tag = ParityCheck.class.getAnnotation(org.junit.jupiter.api.Tag.class);
        assertEquals("parity-check", tag.value());
        assertEquals(ParityCheck.TAG, tag.value());
    }

    // ---------------------------------------------------------------- View Diffs (ADR 0027)

    /** How many views the test took: each is one call for every Wrapper type at once. */
    private long views() {
        return session.calls.stream().filter(c -> c.startsWith("findEach")).count();
    }

    @Test
    void aVideoIsAskedForAtTheTestsViewportOnlyWhenTheSettingIsOn() throws Exception {
        lifecycle("playwright").open(new PlainContext(Plain.class, method(Plain.class, "anyTool")), new StepRecorder(),
                SAVES).close(null, SAVES);
        assertEquals(Optional.empty(), opened.get(0).video());

        lifecycle("playwright", Map.of(Settings.VIDEO, "on", Settings.VIEWPORT, "800x600"))
                .open(new PlainContext(Plain.class, method(Plain.class, "anyTool")), new StepRecorder(), SAVES)
                .close(null, SAVES);
        assertEquals(Optional.of(new com.vaadin.testing.unified.ViewportSize("", 800, 600)), opened.get(1).video());
    }

    @Test
    void aSessionThatRecordsTheVideoGivesItsStartAndOneThatDoesntSaysWhy() throws Exception {
        session.videoStart = 42L;
        StepRecorder recorded = new StepRecorder();
        lifecycle("playwright", Map.of(Settings.VIDEO, "on"))
                .open(new PlainContext(Plain.class, method(Plain.class, "anyTool")), recorded, SAVES).close(null, SAVES);
        assertTrue(recorded.videoRecorded());
        assertNull(recorded.videoMissing());

        session.videoStart = null;
        StepRecorder missing = new StepRecorder();
        lifecycle("browserless", Map.of(Settings.VIDEO, "on"))
                .open(new PlainContext(Plain.class, method(Plain.class, "anyTool")), missing, SAVES).close(null, SAVES);
        assertFalse(missing.videoRecorded());
        assertEquals("Video Walkthrough needs Playwright: Browserless has no browser to record;"
                + " run with -Dvaadin.testing.tool=playwright", missing.videoMissing());
        assertEquals("Video Walkthrough needs Playwright: selenium can't record one;"
                + " run with -Dvaadin.testing.tool=playwright", TestLifecycle.videoMissing(TestingTool.SELENIUM));
    }

    @Test
    void viewDiffsAreOnByDefaultWithAViewBeforeEachActionAndOneWhenTheTestMethodReturns() throws Exception {
        StepRecorder steps = new StepRecorder();
        TestLifecycle.OpenTest test = lifecycle("browserless")
                .open(new PlainContext(Plain.class, method(Plain.class, "anyTool")), steps, SAVES);

        test.page().navigate("profile");
        test.page().navigate("people");
        assertEquals(2, views());
        test.testReturned();
        assertEquals(3, views());
        test.close(null, SAVES);

        assertEquals(3, views());
        assertTrue(steps.entries().stream().allMatch(e -> ((StepRecorder.Step) e).viewDiff() != null));
    }

    @Test
    void aTestThatPassesWithoutBeingToldItReturnedEndsItsLastViewDiffWhenItCloses() throws Exception {
        StepRecorder steps = new StepRecorder();
        TestLifecycle.OpenTest test = lifecycle("browserless")
                .open(new PlainContext(Plain.class, method(Plain.class, "anyTool")), steps, SAVES);

        test.page().navigate("profile");
        test.close(null, SAVES);

        assertEquals(2, views());
        assertNotNull(((StepRecorder.Step) steps.entries().get(0)).viewDiff());
    }

    @Test
    void aFailedTestTakesNoViewAfterTheFailure() throws Exception {
        StepRecorder steps = new StepRecorder();
        TestLifecycle.OpenTest test = lifecycle("browserless")
                .open(new PlainContext(Plain.class, method(Plain.class, "anyTool")), steps, SAVES);

        test.page().navigate("profile");
        assertEquals(1, views());
        test.close(new AssertionError("expected"), SAVES);

        // the failure's own Findable View, for failure.view.txt, is the only one after it
        assertEquals(2, views());
        assertEquals(null, ((StepRecorder.Step) steps.entries().get(0)).viewDiff());
    }

    @Test
    void changedByTakesNoViewOfItsOwnButComparesTheOneTakenForTheEvidence() throws Exception {
        StepRecorder steps = new StepRecorder();
        TestLifecycle.OpenTest test = lifecycle("browserless")
                .open(new PlainContext(Plain.class, method(Plain.class, "anyTool")), steps, SAVES);
        com.vaadin.testing.unified.UnifiedAssertionError failure = new com.vaadin.testing.unified.UnifiedAssertionError(
                com.vaadin.testing.unified.internal.failures.FailureParts.of("exactly one button “Save”", "none"),
                null);

        test.page().navigate("profile");
        test.close(failure, SAVES);

        // one before the action, one for failure.view.txt, which Changed by compares (ChangedByTest)
        assertEquals(2, views());
        // this fake page has no component: the navigation opened the first page, with nothing before it to change
        assertEquals(Optional.empty(), failure.getChangedBy());
    }

    @Test
    void viewDiffsOffTakeNoViewAtAll() throws Exception {
        StepRecorder steps = new StepRecorder();
        TestLifecycle.OpenTest test = lifecycle("browserless", Map.of(Settings.VIEW_DIFFS, "off"))
                .open(new PlainContext(Plain.class, method(Plain.class, "anyTool")), steps, SAVES);

        test.page().navigate("profile");
        test.testReturned();
        test.close(null, SAVES);

        assertEquals(0, views());
        assertEquals(null, ((StepRecorder.Step) steps.entries().get(0)).viewDiff());
    }

    @Test
    void aReplayTakesTheViewsOfItsScenarioWhateverTheSettingSays() throws Exception {
        failedRun("browserless", null, "1");
        TestLifecycle lifecycle = lifecycle("browserless", Map.of(Settings.REPLAY_STEP, "9",
                Settings.REPLAY_HEADLESS, "true", Settings.VIEW_DIFFS, "off"));
        StepRecorder steps = new StepRecorder();
        TestLifecycle.OpenTest test = lifecycle.open(new PlainContext(Plain.class, null), steps, SAVES);

        test.page().navigate("profile");
        test.close(null, SAVES);

        assertNotNull(((StepRecorder.Step) steps.entries().get(0)).viewDiff());
    }

    // ---------------------------------------------------------------- open and close

    @Test
    void opensATestAndClosesItWithoutEvidenceWhenItPasses() throws Exception {
        PlainContext context = new PlainContext(Plain.class, method(Plain.class, "anyTool"));
        TestLifecycle.OpenTest test = lifecycle("playwright", Map.of(Settings.VIEW_DIFFS, "off"))
                .open(context, new StepRecorder());

        assertSame(context, opened.get(0));
        UnifiedPage page = test.page();
        assertNotNull(page);
        page.navigate("profile");

        assertEquals(List.of(), test.close(null, SAVES));
        // the console is read after each User Step, and once more when the test ends
        assertEquals(List.of("setViewport[1280 × 720]", "browserName", "tracesSteps", "navigate[profile]", "consoleErrors", "consoleErrors",
                "testEnded[" + evidenceDir.resolve("ProfileTest").resolve("saves") + ", false]", "close"), session.calls);
        // a passing test still gets its User Steps report
        assertTrue(Files.exists(evidenceDir.resolve("ProfileTest").resolve("saves").resolve("user-steps.txt")));
        assertTrue(Files.exists(evidenceDir.resolve("ProfileTest").resolve("saves").resolve("user-steps.json")));
    }

    // ---------------------------------------------------------------- Findings that fail (ADR 0037)

    @Test
    void aPassingTestWithoutACheckOnlyReportsItByDefault() throws Exception {
        StepRecorder steps = new StepRecorder();
        TestLifecycle.OpenTest test = lifecycle("browserless").open(new PlainContext(Plain.class, null), steps, SAVES);
        step(steps, "click button “Save”");

        assertEquals(List.of(), test.close(null, SAVES));
        assertTrue(userStepsJson("saves").contains("\"status\": \"passed\""), userStepsJson("saves"));
    }

    @Test
    void noCheckFailFailsAPassingTestThatEndsWithoutACheckWhenItCloses() throws Exception {
        StepRecorder steps = new StepRecorder();
        TestLifecycle.OpenTest test = lifecycle("browserless", Map.of(Settings.FINDINGS_NO_CHECK, "fail"))
                .open(new PlainContext(Plain.class, null), steps, SAVES);
        steps.check(() -> com.vaadin.testing.unified.internal.steps.Phrase.template("see", "see text “Profile”", null, List.of()), null,
                () -> null);
        step(steps, "click button “Save”");

        com.vaadin.testing.unified.internal.steps.FindingFailure failure = assertThrows(
                com.vaadin.testing.unified.internal.steps.FindingFailure.class, () -> test.close(null, SAVES));

        assertTrue(failure.getMessage().startsWith("The test passed, but a Finding fails it: No check after: "
                + "click button “Save” (vaadin.testing.findings.no-check=fail)."), failure.getMessage());
        // a failure like any other: in the reports, with its evidence and the User Steps
        String json = userStepsJson("saves");
        assertTrue(json.contains("\"status\": \"failed\""), json);
        assertTrue(Files.exists(evidenceDir.resolve("ProfileTest").resolve("saves").resolve("failure.view.txt")));
        assertTrue(java.util.Arrays.stream(failure.getSuppressed())
                .anyMatch(s -> s.getMessage().startsWith("User Steps (")), "the User Steps are on the failure");
        // no step failed: nothing held before a failing step, but the scenario keeps its own line
        assertFalse(java.util.Arrays.stream(failure.getSuppressed())
                .anyMatch(s -> s.getMessage().startsWith("Replay: ")));
        assertTrue(json.contains("\"replay\": "), json);
    }

    @Test
    void noCheckFailLeavesATestThatEndsOnACheckOrUsedTheEscapeHatchAlone() throws Exception {
        StepRecorder checked = new StepRecorder();
        TestLifecycle.OpenTest test = lifecycle("browserless", Map.of(Settings.FINDINGS_NO_CHECK, "fail"))
                .open(new PlainContext(Plain.class, null), checked, SAVES);
        step(checked, "click button “Save”");
        checked.check(() -> com.vaadin.testing.unified.internal.steps.Phrase.template("see", "see text “Saved”", null, List.of()), null,
                () -> null);
        assertEquals(List.of(), test.close(null, SAVES));

        StepRecorder escaped = new StepRecorder();
        test = lifecycle("browserless", Map.of(Settings.FINDINGS_NO_CHECK, "fail"))
                .open(new PlainContext(Plain.class, null), escaped, SAVES);
        step(escaped, "click button “Save”");
        escaped.gap("Escape Hatch", null);
        step(escaped, "click button “Close”");
        assertEquals(List.of(), test.close(null, SAVES));
        assertTrue(userStepsJson("saves").contains("\"status\": \"passed\""), userStepsJson("saves"));
    }

    @Test
    void errorsFailFailsAPassingTestThatLoggedAnErrorUnlessTheRegexIgnoresIt() throws Exception {
        session.console.add(new com.vaadin.testing.unified.spi.ConsoleMessage("ERROR", "Uncaught TypeError: x"));
        TestLifecycle.OpenTest test = lifecycle("playwright", Map.of(Settings.FINDINGS_ERRORS, "fail"))
                .open(new PlainContext(Plain.class, null), new StepRecorder(), SAVES);
        test.page().navigate("profile");

        com.vaadin.testing.unified.internal.steps.FindingFailure failure = assertThrows(
                com.vaadin.testing.unified.internal.steps.FindingFailure.class, () -> test.close(null, SAVES));
        assertTrue(failure.getMessage().startsWith("The test passed, but a Finding fails it: 1 error logged: "
                + "console ERROR: Uncaught TypeError: x (vaadin.testing.findings.errors=fail)."), failure.getMessage());
        assertEquals("close", session.calls.get(session.calls.size() - 1), "the session is closed all the same");

        session.console.add(new com.vaadin.testing.unified.spi.ConsoleMessage("ERROR", "Uncaught TypeError: x"));
        TestLifecycle.OpenTest ignoring = lifecycle("playwright", Map.of(Settings.FINDINGS_ERRORS, "fail",
                Settings.USER_STEPS_IGNORED_ERRORS, "TypeError")).open(new PlainContext(Plain.class, null),
                new StepRecorder(), SAVES);
        ignoring.page().navigate("profile");
        assertEquals(List.of(), ignoring.close(null, SAVES));
    }

    @Test
    void aFailedTestKeepsItsOwnFailureWhateverTheFindings() throws Exception {
        session.console.add(new com.vaadin.testing.unified.spi.ConsoleMessage("ERROR", "Uncaught TypeError: x"));
        TestLifecycle.OpenTest test = lifecycle("playwright", Map.of(Settings.FINDINGS_ERRORS, "fail",
                Settings.FINDINGS_NO_CHECK, "fail")).open(new PlainContext(Plain.class, null), new StepRecorder(), SAVES);
        AssertionError failure = new AssertionError("expected 'Saved'");

        test.close(failure, SAVES);

        assertEquals("expected 'Saved'", failure.getMessage());
    }

    @Test
    void aMistypedFindingsSettingFailsTheTestWhenItOpens() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> lifecycle("browserless", Map.of(Settings.FINDINGS_ERRORS, "warn"))
                        .open(new PlainContext(Plain.class, null), new StepRecorder(), SAVES));
        assertEquals("vaadin.testing.findings.errors: expected report or fail, got warn", e.getMessage());
    }

    @Test
    void writesTheFailureEvidenceOnAFailedTestAndNamesItOnTheFailure() throws Exception {
        TestLifecycle.OpenTest test = lifecycle("playwright").open(new PlainContext(Plain.class, null), new StepRecorder());
        AssertionError failure = new AssertionError("expected 'Saved'");

        Path saves = evidenceDir.resolve("ProfileTest").resolve("saves");
        Files.createDirectories(saves);
        Files.writeString(saves.resolve("failure.tree.txt"), "an earlier run's, on Browserless");

        List<Path> evidence = test.close(failure, SAVES);

        // all of it in the test's own evidence directory, next to its User Steps
        Path view = saves.resolve("failure.view.txt");
        assertEquals(List.of(saves.resolve("failure.png"), view), evidence);
        assertFalse(Files.exists(saves.resolve("failure.tree.txt")), "an earlier run's evidence is gone");
        // the Findable View, on every Testing Tool; this fake page has nothing to find
        assertEquals("Findable view of “/” on playwright at Viewport 1280 × 720: no component a Unified UI Test can find\n",
                Files.readString(view));
        assertTrue(Files.readString(saves.resolve("user-steps.json"))
                .contains("\"evidence\": [\n      \"failure.png\",\n      \"failure.view.txt\"\n    ]"),
                Files.readString(saves.resolve("user-steps.json")));
        assertEquals(List.of("setViewport[1280 × 720]", "consoleErrors", "writeFailureEvidence[" + saves + ", failure, null]",
                "testEnded[" + evidenceDir.resolve("ProfileTest").resolve("saves") + ", true]", "close"),
                session.calls.stream().filter(call -> !call.startsWith("find[") && !call.startsWith("findEach[")
                        && !call.startsWith("findTemplates[")
                        && !call.startsWith("measureLayout[")
                        && !call.equals("currentPath")
                        && !call.equals("browserName")).toList()); // the Findable View's reads
        Throwable[] suppressed = failure.getSuppressed();
        assertEquals(2, suppressed.length);
        assertEquals("Failure evidence: " + saves.resolve("failure.png").toAbsolutePath() + ", "
                + view.toAbsolutePath(), suppressed[0].getMessage());
        assertEquals(0, suppressed[0].getStackTrace().length);
        assertTrue(suppressed[1].getMessage().startsWith("User Steps (" + saves.toAbsolutePath() + "):\n"),
                suppressed[1].getMessage());
    }

    @Test
    void userStepsJsonNamesTheBrowserAndTheInvocationARunCanBeRebuiltFrom() throws Exception {
        session.browser = "webkit";
        TestLifecycle.TestId second = new TestLifecycle.TestId("demo.ProfileTest", "saves", "[2] Alan", 2);
        TestLifecycle.OpenTest test = lifecycle("playwright").open(new PlainContext(Plain.class, null),
                new StepRecorder(), second);

        test.close(null, second);

        String json = Files.readString(evidenceDir.resolve("ProfileTest").resolve("saves[2]").resolve("user-steps.json"));
        assertTrue(json.contains("\"browser\": \"webkit\""), json);
        assertTrue(json.contains("\"invocation\": 2"), json);
    }

    @Test
    void browserlessNamesNoBrowser() throws Exception {
        TestLifecycle.OpenTest test = lifecycle("browserless").open(new PlainContext(Plain.class, null),
                new StepRecorder(), SAVES);

        test.close(null, SAVES);

        String json = Files.readString(evidenceDir.resolve("ProfileTest").resolve("saves").resolve("user-steps.json"));
        assertFalse(json.contains("\"browser\""), json);
        assertFalse(json.contains("\"invocation\""), json);
    }

    @Test
    @org.junit.jupiter.api.Timeout(30)
    void aReplayWritesItsEvidenceAndReportInItsOwnDirectoryAndLeavesTheRunAlone() throws Exception {
        Path original = evidenceDir.resolve("ProfileTest").resolve("saves");
        Files.createDirectories(original);
        Files.writeString(original.resolve("user-steps.json"), "the run being replayed");
        Path earlier = evidenceDir.resolve("replay").resolve("ProfileTest.saves").resolve("old.txt");
        Files.createDirectories(earlier.getParent());
        Files.writeString(earlier, "an earlier Replay");
        // step 9 never comes: the test runs to its end without holding
        TestLifecycle lifecycle = lifecycle("browserless", Map.of(Settings.REPLAY_STEP, "9"));
        TestLifecycle.OpenTest test = lifecycle.open(new PlainContext(Plain.class, null), new StepRecorder(), SAVES);
        test.page().navigate("profile");

        test.close(null, SAVES);

        Path replay = evidenceDir.resolve("replay").resolve("ProfileTest.saves");
        assertEquals("the run being replayed", Files.readString(original.resolve("user-steps.json")));
        assertFalse(Files.exists(earlier), "an earlier Replay of the scenario is replaced");
        assertTrue(Files.exists(replay.resolve("ProfileTest").resolve("saves").resolve("user-steps.json")));
        assertTrue(Files.exists(replay.resolve("summary.json")), "the Replay's own report");
        assertTrue(Files.exists(replay.resolve("report.html")));
        assertFalse(Files.exists(evidenceDir.resolve("summary.json")), "the run's report is not touched");
    }

    /** The run being replayed: its {@code user-steps.json}, and its run's report, as a local failure leaves them. */
    private Path failedRun(String tool, String browser, String failedAt) throws Exception {
        Path original = evidenceDir.resolve("ProfileTest").resolve("saves");
        Files.createDirectories(original);
        Files.writeString(original.resolve("user-steps.json"), "{\"schemaVersion\": 1, \"testClass\": \"demo.ProfileTest\","
                + " \"testMethod\": \"saves\", \"displayName\": \"saves\", \"tool\": \"" + tool + "\""
                + (browser == null ? "" : ", \"browser\": \"" + browser + "\"") + ", \"commit\": \"8b04e77aa\","
                + " \"status\": \"failed\", \"startedAt\": \"2026-11-29T14:02:31Z\","
                + " \"failure\": {\"type\": \"java.lang.AssertionError\", \"stepIndex\": \"" + failedAt + "\"},"
                + " \"steps\": []}");
        Files.writeString(evidenceDir.resolve("report.html"), "the run's report");
        Files.writeString(evidenceDir.resolve("summary.json"), "the run's summary");
        return original;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> replayObject(Path replay) throws Exception {
        Map<String, Object> summary = (Map<String, Object>) com.vaadin.testing.unified.internal.steps.JsonReader
                .parse(Files.readString(replay.resolve("summary.json")));
        return (Map<String, Object>) summary.get("replay");
    }

    @Test
    @org.junit.jupiter.api.Timeout(30)
    void aLocalReplayLinksBackToTheRunItReplaysAndGivesItsVerdict() throws Exception {
        failedRun("browserless", null, "1");
        // headless: a Replay for a person would move to Playwright, another tool (#778)
        TestLifecycle lifecycle = lifecycle("browserless", Map.of(Settings.REPLAY_STEP, "9",
                Settings.REPLAY_HEADLESS, "true"));
        TestLifecycle.OpenTest test = lifecycle.open(new PlainContext(Plain.class, null), new StepRecorder(), SAVES);
        test.page().navigate("profile");

        test.close(null, SAVES);

        Path replay = evidenceDir.resolve("replay").resolve("ProfileTest.saves");
        // the header its report.html and summary.md open with, the original run's report linked
        Map<String, Object> object = withoutNulls(replayObject(replay));
        String header = String.join("\n", (List<String>) object.remove("header"));
        assertTrue(header.contains("Replay of ProfileTest › saves, set to hold before step 9, which it never reached"),
                header);
        assertTrue(header.contains("Original run: ../../report.html (failed at User Step 1, 2026-11-29 14:02 UTC)"),
                header);
        assertEquals("../../report.html", object.remove("reportPage"));
        assertTrue(header.contains("Verdict: flaky — passed on the same machine, tool and browser"), header);
        assertEquals(Map.of("of", "ProfileTest#saves", "heldBefore", "9", "tool", "browserless", "verdict", "flaky",
                "origin", Map.of("report", "../../summary.json", "commit", "8b04e77", "ci", false),
                "edited", List.of(), "retried", List.of(), "bypassed", List.of(),
                "handActions", List.of()), object);
        assertTrue(Files.readString(replay.resolve("report.html")).startsWith("<!doctype html>"));
        assertTrue(replayObject(replay).containsKey("browser"), "browser is null on Browserless, not left out");
        assertEquals("the run's report", Files.readString(evidenceDir.resolve("report.html")), "never changed");
    }

    @Test
    @org.junit.jupiter.api.Timeout(30)
    void aReplayFromCiNamesTheCommitAndHasNoReportToLinkTo() throws Exception {
        // a local run of the scenario is no evidence of the CI run
        failedRun("browserless", null, "1");
        TestLifecycle lifecycle = lifecycle("browserless", Map.of(Settings.REPLAY_STEP, "9",
                Settings.REPLAY_COMMIT, "3f2a9c1", Settings.REPLAY_ORIGIN, "browserless,failed:1",
                Settings.REPLAY_HEADLESS, "true"));
        TestLifecycle.OpenTest test = lifecycle.open(new PlainContext(Plain.class, null), new StepRecorder(), SAVES);
        test.page().navigate("profile");

        test.close(null, SAVES);

        Path replay = evidenceDir.resolve("replay").resolve("ProfileTest.saves");
        List<String> header = (List<String>) replayObject(replay).get("header");
        assertTrue(header.contains("  Original run: CI at 3f2a9c1 (its report is in the CI run's artifacts)"),
                header.toString());
        assertTrue(replayObject(replay).containsKey("reportPage") && replayObject(replay).get("reportPage") == null,
                "nothing to link to");
        Map<String, Object> origin = (Map<String, Object>) replayObject(replay).get("origin");
        assertTrue(origin.containsKey("report") && origin.get("report") == null, origin.toString());
        assertEquals("3f2a9c1", origin.get("commit"));
        assertEquals(true, origin.get("ci"));
        assertEquals("passes-locally", replayObject(replay).get("verdict"));
    }

    private static Map<String, Object> withoutNulls(Map<String, Object> map) {
        Map<String, Object> copy = new java.util.HashMap<>();
        map.forEach((k, v) -> {
            if (v != null) {
                copy.put(k, v instanceof Map<?, ?> m ? withoutNulls((Map<String, Object>) m) : v);
            }
        });
        return copy;
    }

    // ---------------------------------------------------------------- a Replay's window (#778)

    /** The Testing Tools opened, in order. */
    final List<TestingTool> openedTools = new ArrayList<>();

    /** A lifecycle whose run has no adapter for {@code missing}, as without its module on the classpath. */
    private TestLifecycle lifecycleWithout(TestingTool missing, String tool, Map<String, String> more) {
        Map<String, String> all = new java.util.HashMap<>(more);
        all.putAll(Map.of(Settings.TOOL, tool, Settings.EVIDENCE_DIR, evidenceDir.toString(),
                Settings.USER_STEPS_LOG, "none"));
        return new TestLifecycle(Settings.from(ConfigurationSource.of(all)), t -> {
            if (t == missing) {
                throw new IllegalStateException("No adapter for vaadin.testing.tool=" + t.name().toLowerCase());
            }
            return new TestingToolAdapter() {
                @Override
                public TestingTool tool() {
                    return t;
                }

                @Override
                public AdapterSession open(AdapterContext context) {
                    opened.add(context);
                    openedTools.add(t);
                    return session.proxy();
                }
            };
        }, new java.util.Properties(), Map.of());
    }

    /** What {@code run} printed to the build's output. */
    private static String printed(Runnable run) {
        java.io.PrintStream out = System.out;
        java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
        System.setOut(new java.io.PrintStream(bytes, true, java.nio.charset.StandardCharsets.UTF_8));
        try {
            run.run();
        } finally {
            System.setOut(out);
        }
        return bytes.toString(java.nio.charset.StandardCharsets.UTF_8);
    }

    @Test
    @org.junit.jupiter.api.Timeout(30)
    void aReplayForAPersonTurnsTheTestingToolsHeadlessSettingOff() {
        TestLifecycle lifecycle = lifecycleWithout(null, "selenium", Map.of(Settings.REPLAY_STEP, "9"));

        TestLifecycle.OpenTest test = lifecycle.open(new PlainContext(Plain.class, null), new StepRecorder(), SAVES);
        test.close(null, SAVES);

        assertEquals(Optional.of("false"), opened.get(0).configuration("vaadin.testing.selenium.headless"));
    }

    @Test
    @org.junit.jupiter.api.Timeout(30)
    void anAiAgentsReplayLeavesTheTestingToolHeadless() {
        TestLifecycle lifecycle = lifecycleWithout(null, "selenium",
                Map.of(Settings.REPLAY_STEP, "9", Settings.REPLAY_HEADLESS, "true"));

        TestLifecycle.OpenTest test = lifecycle.open(new PlainContext(Plain.class, null), new StepRecorder(), SAVES);
        test.close(null, SAVES);

        assertEquals(Optional.empty(), opened.get(0).configuration("vaadin.testing.selenium.headless"));
    }

    @Test
    @org.junit.jupiter.api.Timeout(30)
    void aBrowserlessFailureIsReplayedForAPersonInAVisiblePlaywrightBrowser() {
        TestLifecycle lifecycle = lifecycleWithout(null, "browserless", Map.of(Settings.REPLAY_STEP, "9"));

        String output = printed(() -> lifecycle.open(new PlainContext(Plain.class, null), new StepRecorder(), SAVES)
                .close(null, SAVES));

        assertEquals(List.of(TestingTool.PLAYWRIGHT), openedTools);
        assertEquals(Optional.of("false"), opened.get(0).configuration("vaadin.testing.playwright.headless"));
        assertTrue(output.contains("Replay of a Browserless failure in a visible Playwright browser"), output);
        assertEquals(TestingTool.PLAYWRIGHT, lifecycle.settings().tool());
    }

    @Test
    @org.junit.jupiter.api.Timeout(30)
    void withoutPlaywrightABrowserlessReplayHoldsTheBrowserlessJvm() {
        TestLifecycle lifecycle = lifecycleWithout(TestingTool.PLAYWRIGHT, "browserless",
                Map.of(Settings.REPLAY_STEP, "9"));

        String output = printed(() -> lifecycle.open(new PlainContext(Plain.class, null), new StepRecorder(), SAVES)
                .close(null, SAVES));

        assertEquals(List.of(TestingTool.BROWSERLESS), openedTools);
        assertTrue(output.contains("Replay of a Browserless failure on Browserless, with the JVM held and the console "
                + "page only: add org.vaadin.addons:unified-test-playwright to see it in a visible browser"), output);
    }

    @Test
    @org.junit.jupiter.api.Timeout(30)
    void anAiAgentsReplayOfABrowserlessFailureStaysOnBrowserless() {
        TestLifecycle lifecycle = lifecycleWithout(null, "browserless",
                Map.of(Settings.REPLAY_STEP, "9", Settings.REPLAY_HEADLESS, "true"));

        lifecycle.open(new PlainContext(Plain.class, null), new StepRecorder(), SAVES).close(null, SAVES);

        assertEquals(List.of(TestingTool.BROWSERLESS), openedTools);
    }

    @Test
    @org.junit.jupiter.api.Timeout(30)
    void aRunThatIsNoReplayIsLeftAsItIs() {
        TestLifecycle lifecycle = lifecycleWithout(null, "browserless", Map.of());

        lifecycle.open(new PlainContext(Plain.class, null), new StepRecorder(), SAVES).close(null, SAVES);

        assertEquals(List.of(TestingTool.BROWSERLESS), openedTools);
        assertEquals(Optional.empty(), opened.get(0).configuration("vaadin.testing.browserless.headless"));
    }

    @Test
    @org.junit.jupiter.api.Timeout(30)
    void aReplayKeepsASnapshotAndTheFindableViewAfterEveryStepWithoutBeingAsked() throws Exception {
        TestLifecycle lifecycle = lifecycle("playwright", Map.of(Settings.REPLAY_STEP, "9"));
        TestLifecycle.OpenTest test = lifecycle.open(new PlainContext(Plain.class, null), new StepRecorder(), SAVES);

        test.page().navigate("profile");
        test.page().navigate("people");
        test.close(null, SAVES);

        Path steps = evidenceDir.resolve("replay").resolve("ProfileTest.saves").resolve("ProfileTest").resolve("saves")
                .resolve("steps");
        assertTrue(session.calls.contains("writeStepSnapshot[" + steps + ", 001, null]"), session.calls.toString());
        assertTrue(session.calls.contains("writeStepSnapshot[" + steps + ", 002, null]"), session.calls.toString());
        assertTrue(Files.readString(steps.resolve("001.view.txt")).startsWith("Findable view of "));
        assertTrue(Files.exists(steps.resolve("002.view.txt")));
        String json = Files.readString(steps.getParent().resolve("user-steps.json"));
        assertTrue(json.contains("\"view\": \"steps/001.view.txt\""), json);
        assertTrue(json.contains("\"view\": \"steps/002.view.txt\""), json);
    }

    @Test
    @org.junit.jupiter.api.Timeout(30)
    void aReplayTellsTheTestingToolToRecordEverythingAndKeepsEveryConsoleMessage() throws Exception {
        session.console.add(new com.vaadin.testing.unified.spi.ConsoleMessage("INFO", "Vaadin started"));
        session.console.add(new com.vaadin.testing.unified.spi.ConsoleMessage("ERROR", "Uncaught TypeError: x"));
        TestLifecycle lifecycle = lifecycle("playwright", Map.of(Settings.REPLAY_STEP, "9"));
        TestLifecycle.OpenTest test = lifecycle.open(new PlainContext(Plain.class, null), new StepRecorder(), SAVES);

        test.page().navigate("profile");
        test.close(null, SAVES);

        assertTrue(opened.get(0).replay(), "the Testing Tool records its trace and network requests");
        String text = Files.readString(evidenceDir.resolve("replay").resolve("ProfileTest.saves").resolve("ProfileTest")
                .resolve("saves").resolve("user-steps.txt"));
        assertTrue(text.contains("console INFO: Vaadin started"), text);
        assertTrue(text.contains("console ERROR: Uncaught TypeError: x"), text);
    }

    @Test
    @org.junit.jupiter.api.Timeout(30)
    void aReplayNamesWhatTheTestingToolLeftOutAndTheApplicationsPackagesItLogsAtDebug() throws Exception {
        session.leftOut.put(com.vaadin.testing.unified.spi.ReplayEvidence.TRACE, "Browserless has no browser");
        TestLifecycle lifecycle = lifecycle("browserless", Map.of(Settings.REPLAY_STEP, "9"));
        TestLifecycle.OpenTest test = lifecycle.open(new PlainContext(Plain.class, null), new StepRecorder(), SAVES);

        test.page().navigate("profile");
        test.close(null, SAVES);

        String json = Files.readString(evidenceDir.resolve("replay").resolve("ProfileTest.saves").resolve("ProfileTest")
                .resolve("saves").resolve("user-steps.json"));
        assertTrue(json.contains("\"replayEvidence\": {\n    \"debugPackages\": [\n      \"com.vaadin.testing.unified.internal\"\n    ],\n"
                + "    \"leftOut\": [\n      {\n        \"evidence\": \"trace\",\n        \"why\": \"Browserless has no browser\"\n"
                + "      }\n    ]\n  }"), json);
    }

    @Test
    void aRunThatIsNoReplayAsksForNothingMoreAndKeepsOnlyTheConsolesErrors() throws Exception {
        session.console.add(new com.vaadin.testing.unified.spi.ConsoleMessage("INFO", "Vaadin started"));
        session.console.add(new com.vaadin.testing.unified.spi.ConsoleMessage("ERROR", "Uncaught TypeError: x"));
        TestLifecycle.OpenTest test = lifecycle("playwright").open(new PlainContext(Plain.class, null),
                new StepRecorder(), SAVES);

        test.page().navigate("profile");
        test.close(null, SAVES);

        assertFalse(opened.get(0).replay());
        assertFalse(Files.readString(evidenceDir.resolve("ProfileTest").resolve("saves").resolve("user-steps.json"))
                .contains("replayEvidence"));
        String text = Files.readString(evidenceDir.resolve("ProfileTest").resolve("saves").resolve("user-steps.txt"));
        assertFalse(text.contains("Vaadin started"), text);
        assertTrue(text.contains("console ERROR: Uncaught TypeError: x"), text);
    }

    @Test
    void aRunThatIsNoReplayKeepsNoFindableViewPerStep() {
        TestLifecycle.OpenTest test = lifecycle("playwright", Map.of(Settings.USER_STEPS_SNAPSHOTS, "true"))
                .open(new PlainContext(Plain.class, null), new StepRecorder(), SAVES);

        test.page().navigate("profile");
        test.close(null, SAVES);

        assertFalse(Files.exists(evidenceDir.resolve("ProfileTest").resolve("saves").resolve("steps")
                .resolve("001.view.txt")));
    }

    @Test
    @org.junit.jupiter.api.Timeout(30)
    void aReplayHoldsOnlyInTheInvocationAskedFor() {
        TestLifecycle.TestId first = new TestLifecycle.TestId("demo.ProfileTest", "saves", "[1] Alan", 1);
        TestLifecycle lifecycle = lifecycle("browserless",
                Map.of(Settings.REPLAY_STEP, "1", Settings.REPLAY_INVOCATION, "2"));
        TestLifecycle.OpenTest test = lifecycle.open(new PlainContext(Plain.class, null), new StepRecorder(), first);

        // step 1 of invocation 1 runs on: only [2] is held
        test.page().navigate("profile");
        test.close(null, first);

        assertTrue(Files.exists(evidenceDir.resolve("replay").resolve("ProfileTest.saves[1]").resolve("ProfileTest")
                .resolve("saves[1]").resolve("user-steps.json")), "its evidence still goes to the Replay's directory");
    }

    // ---------------------------------------------------------------- the last run's failed scenarios (#782)

    /** The last run's {@code summary.json}: {@code Plain#anyTool} and {@code ProfileTest#saves} failed. */
    private void lastRunFailed() throws IOException {
        Files.writeString(evidenceDir.resolve("summary.json"), """
                {"schemaVersion": 1, "scenarios": [
                  {"testClass": "%s", "testMethod": "anyTool", "status": "failed",
                   "failure": {"replay": "mvn test -Dtest='Plain#anyTool' -Dvaadin.testing.replay.step=2"}},
                  {"testClass": "%s", "testMethod": "inBrowser", "status": "passed"},
                  {"testClass": "demo.ProfileTest", "testMethod": "saves", "status": "failed",
                   "failure": {"replay": "mvn test -Dtest='ProfileTest#saves' -Dvaadin.testing.replay.step=1"}}]}
                """.formatted(Plain.class.getName(), Plain.class.getName()));
    }

    @Test
    void replayingTheFailedScenariosSkipsEveryOtherTest() throws Exception {
        lastRunFailed();
        TestLifecycle lifecycle = lifecycle("browserless", Map.of(Settings.REPLAY_FAILED, "true"));

        assertTrue(lifecycle.decide(Plain.class, Plain.class).runs());
        assertTrue(lifecycle.decide(Plain.class.getDeclaredMethod("anyTool"), Plain.class).runs());
        TestLifecycle.Decision passed = lifecycle.decide(Plain.class.getDeclaredMethod("inBrowser"), Plain.class);
        assertFalse(passed.runs());
        assertEquals("Not a failed scenario of the last run", passed.reason());
        assertFalse(lifecycle.decide(ExtendsBrowserClass.class, ExtendsBrowserClass.class).runs(), "a class without a failed scenario");
    }

    @Test
    void replayingTheFailedScenariosSkipsTheInvocationsThatPassed() throws Exception {
        Files.writeString(evidenceDir.resolve("summary.json"), """
                {"schemaVersion": 1, "scenarios": [
                  {"testClass": "%s", "testMethod": "anyTool", "invocation": 2, "status": "failed",
                   "failure": {"replay": "mvn test -Dtest='Plain#anyTool' -Dvaadin.testing.replay.step=2"}}]}
                """.formatted(Plain.class.getName()));
        TestLifecycle lifecycle = lifecycle("browserless", Map.of(Settings.REPLAY_FAILED, "true"));
        Method anyTool = Plain.class.getDeclaredMethod("anyTool");

        assertTrue(lifecycle.decide(anyTool, Plain.class, null).runs(), "the parameterized test itself");
        assertFalse(lifecycle.decide(anyTool, Plain.class, 1).runs());
        assertTrue(lifecycle.decide(anyTool, Plain.class, 2).runs());
    }

    @Test
    void withNothingToReplayEveryTestIsSkippedAndSaysWhy() throws Exception {
        TestLifecycle lifecycle = lifecycle("browserless", Map.of(Settings.REPLAY_FAILED, "true"));

        TestLifecycle.Decision decision = lifecycle.decide(Plain.class, Plain.class);

        assertFalse(decision.runs());
        assertEquals("Nothing to replay: no summary.json in " + evidenceDir.toAbsolutePath() + ": run the tests first",
                decision.reason());
    }

    @Test
    void aRunWithoutReplayFailedRunsEveryTestAsBefore() throws Exception {
        lastRunFailed();

        assertTrue(lifecycle("playwright").decide(Plain.class.getDeclaredMethod("inBrowser"), Plain.class).runs());
        assertTrue(lifecycle("browserless").decide(Plain.class.getDeclaredMethod("anyTool"), Plain.class).runs());
        assertTrue(lifecycle("playwright").decide(ExtendsBrowserClass.class, ExtendsBrowserClass.class).runs());
    }

    @Test
    @org.junit.jupiter.api.Timeout(30)
    void eachFailedScenarioHoldsBeforeItsOwnStepAndEndAllSkipsTheRest() throws Exception {
        lastRunFailed();
        TestLifecycle lifecycle = lifecycle("browserless",
                Map.of(Settings.REPLAY_FAILED, "true", Settings.REPLAY_HEADLESS, "true"));
        Path replayDir = evidenceDir.resolve("replay").resolve("ProfileTest.saves");

        java.util.concurrent.atomic.AtomicReference<String> output = new java.util.concurrent.atomic.AtomicReference<>();
        java.util.concurrent.CompletableFuture<Throwable> test = java.util.concurrent.CompletableFuture.supplyAsync(() -> {
            Throwable[] failure = new Throwable[1];
            output.set(printed(() -> {
                TestLifecycle.OpenTest open = lifecycle.open(new PlainContext(Plain.class, null), new StepRecorder(),
                        SAVES);
                try {
                    open.page().navigate("profile");
                } catch (Throwable t) {
                    failure[0] = t;
                }
                open.close(failure[0], SAVES);
            }));
            return failure[0];
        });
        Path consoleJson = replayDir.resolve("console.json");
        while (!Files.exists(consoleJson) && !test.isDone()) {
            Thread.sleep(10);
        }
        assertTrue(Files.exists(consoleJson), "held before step 1 of ProfileTest#saves, the step its Replay line names");
        consoleCommand(consoleJson, "end all");

        assertTrue(test.get(10, java.util.concurrent.TimeUnit.SECONDS) instanceof StepRecorder.ReplayEnded);
        assertTrue(output.get().contains("Replay held before User Step 1"), output.get());
        assertTrue(output.get().contains("end all)"), output.get());
        TestLifecycle.Decision next = lifecycle.decide(Plain.class.getDeclaredMethod("anyTool"), Plain.class);
        assertFalse(next.runs(), "the remaining failed scenario is skipped");
        assertEquals("The Replay of the last run's failed scenarios was ended with end all", next.reason());
    }

    @Test
    @org.junit.jupiter.api.Timeout(30)
    void aReplayEndedWhereItHeldSaysItHeldThereInItsHeader() throws Exception {
        failedRun("browserless", null, "1");
        TestLifecycle lifecycle = lifecycle("browserless", Map.of(Settings.REPLAY_STEP, "1",
                Settings.REPLAY_HEADLESS, "true"));
        Path replayDir = evidenceDir.resolve("replay").resolve("ProfileTest.saves");

        java.util.concurrent.atomic.AtomicReference<String> output = new java.util.concurrent.atomic.AtomicReference<>();
        java.util.concurrent.CompletableFuture<Throwable> test = java.util.concurrent.CompletableFuture.supplyAsync(() -> {
            Throwable[] failure = new Throwable[1];
            output.set(printed(() -> {
                TestLifecycle.OpenTest open = lifecycle.open(new PlainContext(Plain.class, null), new StepRecorder(),
                        SAVES);
                try {
                    open.page().navigate("profile");
                } catch (Throwable t) {
                    failure[0] = t;
                }
                open.close(failure[0], SAVES);
            }));
            return failure[0];
        });
        Path consoleJson = replayDir.resolve("console.json");
        while (!Files.exists(consoleJson) && !test.isDone()) {
            Thread.sleep(10);
        }
        assertTrue(Files.exists(consoleJson), "held before step 1");
        consoleCommand(consoleJson, "end");

        assertTrue(test.get(10, java.util.concurrent.TimeUnit.SECONDS) instanceof StepRecorder.ReplayEnded);
        String header = "Replay of ProfileTest › saves, held before User Step 1 of 1";
        assertTrue(output.get().contains(header + "\n"), output.get());
        assertTrue(Files.readString(replayDir.resolve("summary.json")).contains(header), "summary.json, for report.html");
        assertTrue(Files.readString(replayDir.resolve("summary.md")).contains(header), "summary.md");
        assertFalse(output.get().contains("never reached"), output.get());
    }

    /** Sends a command to a held Replay through its {@code console.json}, as {@code UnifiedConsole.java} does. */
    private static String consoleCommand(Path consoleJson, String command) throws Exception {
        String json = Files.readString(consoleJson);
        java.util.regex.Matcher port = java.util.regex.Pattern.compile("\"port\": (\\d+)").matcher(json);
        java.util.regex.Matcher token = java.util.regex.Pattern.compile("\"token\": \"([0-9a-f]+)\"").matcher(json);
        assertTrue(port.find() && token.find(), json);
        java.net.http.HttpClient client = java.net.http.HttpClient.newBuilder()
                .proxy(java.net.http.HttpClient.Builder.NO_PROXY).build();
        return client.send(java.net.http.HttpRequest.newBuilder(
                java.net.URI.create("http://127.0.0.1:" + port.group(1) + "/command"))
                .header("X-Replay-Token", token.group(1))
                .POST(java.net.http.HttpRequest.BodyPublishers.ofString(command)).build(),
                java.net.http.HttpResponse.BodyHandlers.ofString()).body();
    }

    @Test
    void aUnifiedFailureNamesItsEvidenceDirectoryAndFiles() {
        TestLifecycle.OpenTest test = lifecycle("playwright").open(new PlainContext(Plain.class, null),
                new StepRecorder(), SAVES);
        com.vaadin.testing.unified.UnifiedAssertionError failure = new com.vaadin.testing.unified.UnifiedAssertionError(
                com.vaadin.testing.unified.internal.failures.FailureParts.of("exactly one button “Save”", "none"),
                null);

        test.close(failure, SAVES);

        String directory = evidenceDir.resolve("ProfileTest").resolve("saves").toString().replace('\\', '/') + "/";
        assertEquals(List.of("failure.png", "failure.view.txt"), failure.getEvidenceFiles());
        assertTrue(failure.getMessage().endsWith("  Evidence      " + directory + "  (failure.png, failure.view.txt)"),
                failure.getMessage());
    }

    @Test
    void theDisplayNameTheAuthorWroteIsNotMaskedButAnInvocationsIs() throws Exception {
        TestLifecycle.TestId authored = new TestLifecycle.TestId("demo.LoginTest", "logout",
                "A signed-in barista logs out", null);
        TestLifecycle.TestId invocation = new TestLifecycle.TestId("demo.LoginTest", "logout", "[1] barista", 1);
        for (TestLifecycle.TestId id : List.of(authored, invocation)) {
            TestLifecycle.OpenTest test = lifecycle("browserless").open(new PlainContext(Plain.class, null),
                    new StepRecorder(), id);
            test.page().secret("barista");
            com.vaadin.testing.unified.UnifiedAssertionError failure = new com.vaadin.testing.unified.UnifiedAssertionError(
                    com.vaadin.testing.unified.internal.failures.FailureParts.of("“barista” signed in", "none"),
                    null);

            test.close(failure, id);

            String shown = id == authored ? "A signed-in barista logs out" : "[1] ••••";
            Path dir = lifecycle("browserless").testEvidenceDir(id);
            assertTrue(Files.readString(dir.resolve("user-steps.txt")).startsWith("✘ LoginTest › " + shown + "   "),
                    Files.readString(dir.resolve("user-steps.txt")));
            assertTrue(Files.readString(dir.resolve("user-steps.json")).contains("\"displayName\": \"" + shown + "\""),
                    Files.readString(dir.resolve("user-steps.json")));
            assertTrue(failure.getMessage().contains(shown), failure.getMessage());
            assertTrue(failure.getMessage().contains("“••••” signed in"), failure.getMessage());
        }
    }

    @Test
    void theTestingToolsTextEvidenceHidesTheSecretsAsTheReportsDo() throws Exception {
        session.evidenceText = "Location: /review?token=60b4c2\n└── MockedUI[]\n";
        TestLifecycle.OpenTest test = lifecycle("browserless").open(new PlainContext(Plain.class, null),
                new StepRecorder(), SAVES);
        test.page().navigate("review?token=" + test.page().secret("60b4c2"));

        test.close(new AssertionError("expected 'Saved'"), SAVES);

        Path dir = lifecycle("browserless").testEvidenceDir(SAVES);
        assertEquals("Location: /review?token=••••\n└── MockedUI[]\n",
                Files.readString(dir.resolve("failure.tree.txt")));
        assertTrue(Files.readString(dir.resolve("user-steps.txt")).contains("open “review?token=••••”"),
                Files.readString(dir.resolve("user-steps.txt")));
    }

    @Test
    void keepsTheTestsOwnFailureWhenTheEvidenceCannotBeWritten() {
        session.evidenceFailure = new IOException("disk full");
        TestLifecycle.OpenTest test = lifecycle("selenium").open(new PlainContext(Plain.class, null), new StepRecorder());
        AssertionError failure = new AssertionError("expected 'Saved'");

        // the Findable View is written all the same
        assertEquals(List.of(evidenceDir.resolve("ProfileTest").resolve("saves").resolve("failure.view.txt")),
                test.close(failure, SAVES));

        assertEquals("expected 'Saved'", failure.getMessage());
        assertEquals("Failure evidence could not be written: java.io.IOException: disk full",
                failure.getSuppressed()[0].getMessage());
        assertTrue(session.calls.contains("close"));
    }

    @Test
    void takesASnapshotAfterEveryUserStepWhenAskedAndListsItInTheJson() throws Exception {
        Path steps = evidenceDir.resolve("ProfileTest").resolve("saves").resolve("steps");
        Files.createDirectories(steps);
        Files.writeString(steps.resolve("009.png"), "an earlier run's");
        TestLifecycle.OpenTest test = lifecycle("playwright", Map.of(Settings.USER_STEPS_SNAPSHOTS, "true"))
                .open(new PlainContext(Plain.class, null), new StepRecorder(), SAVES);

        test.page().navigate("profile");
        test.page().navigate("people");
        test.close(null, SAVES);

        assertTrue(session.calls.contains("writeStepSnapshot[" + steps + ", 001, null]"), session.calls.toString());
        assertTrue(session.calls.contains("writeStepSnapshot[" + steps + ", 002, null]"), session.calls.toString());
        assertFalse(Files.exists(steps.resolve("009.png")));
        String json = Files.readString(steps.getParent().resolve("user-steps.json"));
        assertTrue(json.contains("\"snapshot\": \"steps/001.png\""), json);
        assertTrue(json.contains("\"snapshot\": \"steps/002.png\""), json);
    }

    @Test
    void takesNoSnapshotsByDefault() {
        TestLifecycle.OpenTest test = lifecycle("playwright").open(new PlainContext(Plain.class, null),
                new StepRecorder(), SAVES);

        test.page().navigate("profile");
        test.close(null, SAVES);

        assertFalse(session.calls.stream().anyMatch(c -> c.startsWith("writeStepSnapshot")), session.calls.toString());
    }

    @Test
    void groupsATracingSessionsActionsByUserStepAndUserTask() {
        session.traces = true;
        TestLifecycle.OpenTest test = lifecycle("playwright").open(new PlainContext(Plain.class, null),
                new StepRecorder(), SAVES);
        AssertionError failure = new AssertionError("expected 'Saved'");

        test.page().step("Open the profile", () -> test.page().navigate("profile"));
        test.close(failure, SAVES);

        List<String> trace = session.calls.stream().filter(c -> c.startsWith("step")).toList();
        assertEquals(List.of("stepStarted[Open the profile]", "stepStarted[open “profile”]", "stepEnded", "stepEnded"),
                trace);
        // the kept trace is named on the failure
        assertTrue(java.util.Arrays.stream(failure.getSuppressed()).anyMatch(s -> s.getMessage().equals(
                "Recording: " + evidenceDir.resolve("ProfileTest").resolve("saves").resolve("trace.zip")
                        .toAbsolutePath())), java.util.Arrays.toString(failure.getSuppressed()));
    }

    @Test
    void namesTheEvidenceDirectoryOfARepeatedTest() {
        TestLifecycle.TestId third = new TestLifecycle.TestId("demo.ProfileTest$Nested", "saves", "saves", 3);
        assertEquals(evidenceDir.resolve("ProfileTest$Nested").resolve("saves[3]"),
                lifecycle("browserless").testEvidenceDir(third));
    }

    @Test
    void namesTheMissingAdapterDependency() {
        TestLifecycle lifecycle = TestLifecycle.create(Settings.from(ConfigurationSource.of(Map.of(Settings.TOOL, "selenium"))));
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> lifecycle.open(new PlainContext(Plain.class, null), new StepRecorder()));
        assertEquals("No adapter for vaadin.testing.tool=selenium. Add the test dependency"
                + " org.vaadin.addons:unified-test-selenium (its version is in unified-test-bom).", e.getMessage());
    }

    // ---------------------------------------------------------------- the Replay line

    private static void step(StepRecorder steps, String text) {
        steps.action(() -> com.vaadin.testing.unified.internal.steps.Phrase.of(text, null), null, () -> {});
    }

    private static void failingStep(StepRecorder steps, String text, Throwable failure) {
        steps.action(() -> com.vaadin.testing.unified.internal.steps.Phrase.of(text, null), null, () -> {
            throw failure instanceof AssertionError a ? a : new AssertionError(failure);
        });
    }

    private static com.vaadin.testing.unified.UnifiedAssertionError unifiedFailure() {
        return new com.vaadin.testing.unified.UnifiedAssertionError(
                com.vaadin.testing.unified.internal.failures.FailureParts.of("exactly one button “Save”", "none"), null);
    }

    private String userStepsJson(String methodDir) throws IOException {
        return Files.readString(evidenceDir.resolve("ProfileTest").resolve(methodDir).resolve("user-steps.json"));
    }

    @Test
    void aFailurePrintsAReplayLineThatHoldsBeforeTheFailedStep() throws Exception {
        session.browser = "webkit";
        StepRecorder steps = new StepRecorder();
        TestLifecycle.OpenTest test = lifecycle("playwright").open(new PlainContext(Plain.class, null), steps, SAVES);
        com.vaadin.testing.unified.UnifiedAssertionError failure = unifiedFailure();
        step(steps, "open ProfileView");
        assertThrows(AssertionError.class, () -> steps.group("Save the profile", null,
                () -> failingStep(steps, "click button “Save”", failure)));

        test.close(failure, SAVES);

        String line = "mvn test -Dtest='ProfileTest#saves' -Dvaadin.testing.replay.step=2.1"
                + " -Dvaadin.testing.tool=playwright -Dvaadin.testing.playwright.browser=webkit"
                + " -Dvaadin.testing.viewport=1280x720";
        assertTrue(failure.getMessage().endsWith("\n  Replay        " + line), failure.getMessage());
        assertTrue(userStepsJson("saves").contains("\"replay\": \"" + line + "\""), userStepsJson("saves"));
    }

    @Test
    void anotherFailureGetsTheLineAsEvidenceAndAFailedBackendStepIsHeldBeforeAsAWhole() throws Exception {
        StepRecorder steps = new StepRecorder();
        TestLifecycle.OpenTest test = lifecycle("browserless").open(new PlainContext(Plain.class, null), steps, SAVES);
        AssertionError failure = new AssertionError("expected 1 person, was 0");
        step(steps, "open ProfileView");
        assertThrows(AssertionError.class, () -> steps.backend("profile is stored", null, () -> {
            step(steps, "open AuditView");
            failingStep(steps, "see text “Saved”", failure);
        }));

        test.close(failure, SAVES);

        String line = "mvn test -Dtest='ProfileTest#saves' -Dvaadin.testing.replay.step=2"
                + " -Dvaadin.testing.tool=browserless";
        assertEquals(List.of("Replay: " + line), java.util.Arrays.stream(failure.getSuppressed())
                .map(Throwable::getMessage).filter(m -> m.startsWith("Replay")).toList());
        assertTrue(userStepsJson("saves").contains("\"replay\": \"" + line + "\""), userStepsJson("saves"));
    }

    @Test
    void aFailureOutsideAnyStepHoldsBeforeTheLastStepAndATestWithoutStepsHasNoLine() throws Exception {
        StepRecorder steps = new StepRecorder();
        TestLifecycle.OpenTest test = lifecycle("browserless").open(new PlainContext(Plain.class, null), steps, SAVES);
        step(steps, "open ProfileView");
        step(steps, "click button “Save”");
        AssertionError failure = new AssertionError("expected 1 person, was 0");

        test.close(failure, SAVES);

        assertTrue(userStepsJson("saves").contains("\"replay\": \"mvn test -Dtest='ProfileTest#saves'"
                + " -Dvaadin.testing.replay.step=2 -Dvaadin.testing.tool=browserless\""), userStepsJson("saves"));

        TestLifecycle.OpenTest empty = lifecycle("browserless").open(new PlainContext(Plain.class, null),
                new StepRecorder(), SAVES);
        AssertionError early = new AssertionError("failed before any User Step");
        empty.close(early, SAVES);
        assertFalse(userStepsJson("saves").contains("\"replay\""), userStepsJson("saves"));
        assertTrue(java.util.Arrays.stream(early.getSuppressed()).noneMatch(e -> e.getMessage().startsWith("Replay")));
    }

    /** What a Replay throws to stop the test at {@code end}. */
    static final class EndedByTheReplay extends RuntimeException implements StepRecorder.ReplayEnded {
        EndedByTheReplay() {
            super("Replay ended: ended by the end command");
        }
    }

    @Test
    void aTestTheReplayEndedHasNoLine() throws Exception {
        StepRecorder steps = new StepRecorder();
        TestLifecycle.OpenTest test = lifecycle("browserless").open(new PlainContext(Plain.class, null), steps, SAVES);
        step(steps, "open ProfileView");
        EndedByTheReplay ended = new EndedByTheReplay();

        test.close(ended, SAVES);

        assertFalse(userStepsJson("saves").contains("\"replay\""), userStepsJson("saves"));
    }

    @Test
    void underGradleTheLineSaysItNeedsTheForwardingSnippet() throws Exception {
        java.util.Properties gradleWorker = new java.util.Properties();
        gradleWorker.setProperty("org.gradle.test.worker", "1");
        StepRecorder steps = new StepRecorder();
        TestLifecycle.OpenTest test = lifecycle("browserless", Map.of(), gradleWorker, Map.of())
                .open(new PlainContext(Plain.class, null), steps, SAVES);
        com.vaadin.testing.unified.UnifiedAssertionError failure = unifiedFailure();
        assertThrows(AssertionError.class, () -> failingStep(steps, "click button “Save”", failure));

        test.close(failure, SAVES);

        assertTrue(failure.getMessage().endsWith("\n  Replay        ./gradlew test --tests 'demo.ProfileTest.saves'"
                + " -Dvaadin.testing.replay.step=1 -Dvaadin.testing.tool=browserless"
                + "\n                needs the build.gradle snippet that forwards -D to the tests:"
                + " https://parttio.github.io/unified-testing-tool/guide/ci-setup/#replaying-a-ci-failure"),
                failure.getMessage());
    }

    @Test
    void aPassingTestHasNoFailureLineButItsScenarioHasOneForTheReportsCopyButtons() throws Exception {
        session.browser = "firefox";
        StepRecorder steps = new StepRecorder();
        TestLifecycle.OpenTest test = lifecycle("playwright").open(new PlainContext(Plain.class, null), steps, SAVES);
        steps.group("Sign in", null, () -> step(steps, "open LoginView"));
        step(steps, "open ProfileView");

        test.close(null, SAVES);

        String json = userStepsJson("saves");
        assertFalse(json.contains("\"failure\""), json);
        // held before the first User Step: inside the User Task, whose heading is not a stop
        assertTrue(json.contains("\"replay\": \"mvn test -Dtest='ProfileTest#saves' -Dvaadin.testing.replay.step=1.1"
                + " -Dvaadin.testing.tool=playwright -Dvaadin.testing.playwright.browser=firefox"
                + " -Dvaadin.testing.viewport=1280x720\""), json);
    }

    static class Timed {
        @org.junit.jupiter.api.Timeout(5)
        void timed() {}

        void untimed() {}
    }

    @Test
    void aLineFromCiCarriesTheCommitTheInvocationTheSettingsPassedWithDashDAndSwitchesJUnitTimeoutsOff()
            throws Exception {
        session.browser = "chrome";
        java.util.Properties system = new java.util.Properties();
        system.setProperty(Settings.TOOL, "selenium");
        system.setProperty(Settings.TIMEOUT, "20s");
        system.setProperty("user.home", "/home/ci");
        TestLifecycle.TestId second = new TestLifecycle.TestId("demo.ProfileTest", "saves", "[2] Alan", 2);
        StepRecorder steps = new StepRecorder();
        TestLifecycle.OpenTest test = lifecycle("selenium", Map.of(), system, Map.of("GITHUB_ACTIONS", "true"))
                .open(new PlainContext(Timed.class, method(Timed.class, "timed")), steps, second);
        AssertionError failure = new AssertionError("expected 1 person, was 0");
        assertThrows(AssertionError.class, () -> failingStep(steps, "click button “Save”", failure));

        test.close(failure, second);

        String commit = Revision.fromGit(Path.of("").toAbsolutePath()).map(Revision::shortCommit).orElseThrow();
        assertTrue(userStepsJson("saves[2]").contains("\"replay\": \"mvn test -Dtest='ProfileTest#saves'"
                + " -Dvaadin.testing.replay.step=1 -Dvaadin.testing.replay.invocation=2"
                + " -Dvaadin.testing.replay.commit=" + commit
                + " -Dvaadin.testing.replay.origin=selenium/chrome,failed:1 -Dvaadin.testing.tool=selenium"
                + " -Dvaadin.testing.selenium.browser=chrome -Dvaadin.testing.viewport=1280x720"
                + " -Djunit.jupiter.execution.timeout.mode=disabled -Dvaadin.testing.timeout=20s\""),
                userStepsJson("saves[2]"));
    }

    @Test
    void aJUnitDefaultTimeoutAlsoSwitchesTimeoutsOffButNotWithoutOne() throws Exception {
        for (Map<String, String> config : List.of(Map.of("junit.jupiter.execution.timeout.default", "5 m"),
                Map.<String, String>of())) {
            StepRecorder steps = new StepRecorder();
            TestLifecycle.OpenTest test = lifecycle("browserless", config)
                    .open(new PlainContext(Timed.class, method(Timed.class, "untimed")), steps, SAVES);
            AssertionError failure = new AssertionError("expected 1 person, was 0");
            assertThrows(AssertionError.class, () -> failingStep(steps, "click button “Save”", failure));

            test.close(failure, SAVES);

            assertEquals(!config.isEmpty(), userStepsJson("saves").contains("timeout.mode=disabled"),
                    userStepsJson("saves"));
        }
    }
}
