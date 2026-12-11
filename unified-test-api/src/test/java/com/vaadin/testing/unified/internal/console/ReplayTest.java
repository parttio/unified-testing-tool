package com.vaadin.testing.unified.internal.console;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.internal.steps.Phrase;
import com.vaadin.testing.unified.internal.steps.StepRecorder;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

/**
 * A Replay held on a test thread of its own, driven the way an AI Agent drives it: through the endpoint whose port
 * and token are in {@code console.json}. The scenario is recorded straight into a {@link StepRecorder}.
 */
@Timeout(30)
class ReplayTest {

    @TempDir
    Path directory;

    final StepRecorder steps = new StepRecorder();
    /** What the scenario did, in order: the entries that ran, and how the test ended. */
    final List<String> ran = Collections.synchronizedList(new ArrayList<>());
    final ByteArrayOutputStream output = new ByteArrayOutputStream();
    final HttpClient client = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY).build();
    Replay replay;
    CompletableFuture<Throwable> test;
    /** What the lookup of step 2.1, click row “Alan Turing”, finds while it is held; null: the step has no target. */
    volatile List<com.vaadin.testing.unified.UnifiedElement> rows;
    /** The person's window, for a Replay for a person; null for an AI Agent's. */
    FakeWindow window;
    /** {@code vaadin.testing.replay.driver} for the Replay; null: not set. */
    String driver;
    /** Whether the page has notifications the Replay keeps open while held (#890): noted in {@link #ran}. */
    boolean notifications;
    /** What step 2.2 throws when it fails. */
    volatile java.util.function.Supplier<AssertionError> saveFailure =
            () -> new AssertionError("Expected exactly one button “Save”, found none");
    /** How many more times step 2.2 fails, when it fails at all. */
    final java.util.concurrent.atomic.AtomicInteger saveFailuresLeft = new java.util.concurrent.atomic.AtomicInteger(
            Integer.MAX_VALUE);
    /** How many more times Backend Step 3 fails. */
    final java.util.concurrent.atomic.AtomicInteger backendFailuresLeft = new java.util.concurrent.atomic.AtomicInteger();

    @AfterEach
    void closeTheReplay() {
        if (replay != null) {
            if (replay.held() && replay.endpoint() != null) {
                // a test that leaves its Replay held would keep a pool thread held until the idle timeout
                try {
                    send("end");
                } catch (Exception e) {
                    // closed below
                }
            }
            replay.close();
        }
    }

    // ---------------------------------------------------------------- the scenario

    /**
     * <pre>
     * 1  open PeopleView
     * 2  Edit Alan Turing's name       (User Task)
     *    2.1  click row “Alan Turing”
     *    2.2  click button “Save”      (fails when told to)
     * 3  backend: person is stored     (Backend Step, with a User Step inside)
     * 4  see notification “Saved”
     * </pre>
     */
    private void scenario(boolean saveFails) {
        step("open PeopleView");
        steps.group("Edit Alan Turing's name", null, () -> {
            if (rows != null) {
                steps.aim(() -> rows);
            }
            step("click row “Alan Turing”");
            if (saveFails) {
                steps.action(() -> Phrase.of("click button “Save”", null), null, () -> {
                    ran.add("click button “Save”");
                    if (saveFailuresLeft.getAndDecrement() > 0) {
                        throw saveFailure.get();
                    }
                });
            } else {
                step("click button “Save”");
            }
        });
        steps.backend("person is stored", null, () -> {
            ran.add("backend: person is stored");
            step("open AuditView");
            if (backendFailuresLeft.getAndDecrement() > 0) {
                throw new IllegalStateException("the person was not stored");
            }
        });
        step("see notification “Saved”");
    }

    /** What a pick picks from (#903): the page's rows, and their components; null: the Replay reads its page. */
    private java.util.function.Function<List<com.vaadin.testing.unified.UnifiedElement>,
            com.vaadin.testing.unified.internal.FindableView.Rows> pickTargets;

    /** The original run's {@code user-steps.json}; null: none on this machine. */
    private String replayOriginal;

    /** What an action changed, by its index, as the recorder answers it; null: no View Diffs. */
    private java.util.function.Function<String, List<String>> viewChanges;

    private void step(String text) {
        steps.action(() -> Phrase.of(text, null), null, () -> {
            ran.add(text);
        });
        if (kept != null) {
            String index = lastIndex();
            kept.put(index, new com.vaadin.testing.unified.internal.FindableView.Rows("Findable view of “/people”",
                    List.of(new com.vaadin.testing.unified.internal.FindableView.Row("text field", "Name",
                            "value “" + index + "”", "page.find(UnifiedTextField.class).withLabel(\"Name\")", 0, true,
                            false)),
                    List.of()));
        }
    }

    /** The index of the last User Step the recorder recorded. */
    private String lastIndex() {
        List<String> indexes = new ArrayList<>();
        collect(steps.entries(), indexes);
        return indexes.get(indexes.size() - 1);
    }

    private static void collect(List<StepRecorder.Entry> entries, List<String> indexes) {
        for (StepRecorder.Entry e : entries) {
            if (e instanceof StepRecorder.Step step) {
                indexes.add(step.index());
            } else if (e instanceof StepRecorder.Group group) {
                collect(group.children(), indexes);
            }
        }
    }

    /** Runs the scenario on a test thread of its own, with a Replay that holds before {@code target}. */
    private void start(String target, boolean saveFails) {
        start(target, saveFails, Duration.ofMinutes(15));
    }

    private void start(String target, boolean saveFails, Duration idleTimeout) {
        start(target, saveFails, idleTimeout, false);
    }

    /** {@code oneOfSeveral}: a Replay of one of the last run's failed scenarios (#782). */
    private void start(String target, boolean saveFails, Duration idleTimeout, boolean oneOfSeveral) {
        replay = new Replay(target, "EditPersonTest#renamesAPerson", directory, idleTimeout,
                new PrintStream(output, true, StandardCharsets.UTF_8));
        if (oneOfSeveral) {
            replay.oneOfSeveral();
        }
        replay.page(page());
        if (viewChanges != null) {
            replay.viewChanges(viewChanges);
        }
        if (kept != null) {
            replay.viewsAfter(kept::get, kept::containsKey);
        }
        if (window != null) {
            replay.window(window);
        }
        if (driver != null) {
            replay.driver(driver);
        }
        if (pickTargets != null) {
            replay.pickTargets(pickTargets);
        }
        if (notifications) {
            replay.notifications(new Replay.Notifications() {
                @Override
                public void keepOpen() {
                    ran.add("notifications kept open");
                }

                @Override
                public void letClose() {
                    ran.add("notifications let close");
                }
            });
        }
        if (replayOriginal != null) {
            replay.originalRun(replayOriginal);
        }
        steps.holds(replay);
        test = CompletableFuture.supplyAsync(() -> {
            Throwable failure = null;
            try {
                scenario(saveFails);
            } catch (Throwable t) {
                failure = t;
            }
            steps.holds(null);
            replay.testEnded(failure == null ? "passed" : "failed");
            ran.add(failure == null ? "passed" : "failed: " + failure.getMessage());
            return failure;
        });
    }

    private static UnifiedPage page() {
        return (UnifiedPage) Proxy.newProxyInstance(ReplayTest.class.getClassLoader(), new Class<?>[] { UnifiedPage.class },
                (proxy, method, args) -> switch (method.getName()) {
                    case "describe" -> "Findable view of “/people”: 1 component\n"
                            + "button “Save”  page.find(UnifiedButton.class).withText(\"Save\")\n";
                    case "toString" -> "page";
                    default -> null;
                });
    }

    // ---------------------------------------------------------------- the console

    /** Waits until the Replay is held and its files are written. */
    private void awaitHeld() throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
        while (!(replay.held() && Files.exists(directory.resolve(ConsoleEndpoint.CONSOLE_JSON)))) {
            if (System.nanoTime() > deadline || test.isDone()) {
                throw new AssertionError("not held; output:\n" + output());
            }
            Thread.sleep(10);
        }
    }

    private String send(String command) throws Exception {
        return send(command, token()).body().strip();
    }

    private HttpResponse<String> send(String command, String token) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port() + "/command"))
                .POST(HttpRequest.BodyPublishers.ofString(command));
        if (token != null) {
            request.header(ConsoleEndpoint.TOKEN_HEADER, token);
        }
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    /** A command as {@code UnifiedConsole.java} sends it: the AI Agent's (#905). */
    private String sendAsAgent(String command) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port() + "/command"))
                .header(ConsoleEndpoint.TOKEN_HEADER, token()).header(ConsoleEndpoint.FROM_HEADER, "agent")
                .POST(HttpRequest.BodyPublishers.ofString(command)).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString()).body().strip();
    }

    private String consoleJson() throws Exception {
        return Files.readString(directory.resolve(ConsoleEndpoint.CONSOLE_JSON));
    }

    private int port() throws Exception {
        Matcher m = Pattern.compile("\"port\": (\\d+)").matcher(consoleJson());
        assertTrue(m.find(), consoleJson());
        return Integer.parseInt(m.group(1));
    }

    private String token() throws Exception {
        Matcher m = Pattern.compile("\"token\": \"([0-9a-f]+)\"").matcher(consoleJson());
        assertTrue(m.find(), consoleJson());
        return m.group(1);
    }

    private String output() {
        return output.toString(StandardCharsets.UTF_8);
    }

    /** A status without the scenario's steps: where the Replay is held. */
    /** The status up to where the Replay's report is, which every status names (#1036), and its steps. */
    private static String where(String status) {
        int report = status.indexOf(", \"report\": ");
        int steps = status.indexOf(", \"steps\": ");
        int end = report >= 0 ? report : steps;
        return end < 0 ? status : status.substring(0, end) + "}";
    }

    // ---------------------------------------------------------------- holding

    @Test
    void holdsBeforeTheChosenStepAndSaysHowToSendCommands() throws Exception {
        start("2.1", false);
        awaitHeld();

        assertEquals(List.of("open PeopleView"), List.copyOf(ran));
        assertTrue(output().contains("Replay held before User Step 2.1: click row “Alan Turing”"), output());
        assertTrue(output().contains("Send commands: java "), output());
        assertTrue(output().contains(ConsoleEndpoint.CONSOLE_PROGRAM + " <command>"), output());
        send("end");
    }

    @Test
    void describeAnswersTheFindableViewAsLines() throws Exception {
        start("2.1", false);
        awaitHeld();

        assertEquals("{\"view\": [\"Findable view of “/people”: 1 component\", "
                + "\"button “Save”  page.find(UnifiedButton.class).withText(\\\"Save\\\")\"]}", send("describe"));
        send("end");
    }

    @Test
    void describeRowsOfAPageThatIsNoUnifiedPageSaysToDescribeItAsText() throws Exception {
        start("2.1", false);
        awaitHeld();

        assertEquals("{\"error\": \"this page can't be described as rows; describe answers it as text\"}",
                send("describe rows"));
        send("end");
    }

    /** The views kept after each step, by its index, when {@link #keepViewsAfter} turned them on; null: none. */
    private volatile java.util.Map<String, com.vaadin.testing.unified.internal.FindableView.Rows> kept;

    /** Keeps, after each step, the page with a text field “Name” whose value is the step's index (#902). */
    private void keepViewsAfter() {
        kept = new java.util.concurrent.ConcurrentHashMap<>();
    }

    @Test
    void describeRowsAfterAStepAnswersThePageAsItWasRightAfterIt() throws Exception {
        keepViewsAfter();
        start("2.2", false);
        awaitHeld();

        assertEquals("{\"after\": \"1\", \"header\": \"Findable view of “/people”\", \"rows\": [{\"kind\": "
                + "\"text field\", \"name\": \"Name\", \"state\": \"value “1”\", \"lookup\": "
                + "\"page.find(UnifiedTextField.class).withLabel(\\\"Name\\\")\", \"depth\": 0, \"interactive\": true, "
                + "\"held\": false}], \"notListed\": []}", send("describe rows after 1"));
        assertTrue(send("describe rows after 2.1").contains("\"state\": \"value “2.1”\""));
        send("end");
    }

    @Test
    void describeRowsAfterAStepWithNoViewSaysSo() throws Exception {
        keepViewsAfter();
        start("2.2", false);
        awaitHeld();

        assertEquals("{\"error\": \"no view of the page was kept after step 2.2: only a User Step that ran in this "
                + "Replay has one, not a Backend Step\"}", send("describe rows after 2.2"));
        assertEquals("{\"error\": \"describe rows answers the page now; describe rows after <index>, such as "
                + "describe rows after 2.1, the page right after that step\"}", send("describe rows after"));
        send("end");
    }

    @Test
    void statusMarksTheStepsThatRanWithAViewAfterThem() throws Exception {
        keepViewsAfter();
        start("2.2", false);
        awaitHeld();

        String status = send("status");
        assertTrue(status.contains("{\"index\": \"1\", \"words\": \"open PeopleView\", \"kind\": \"action\", "
                + "\"state\": \"ran\", \"view\": true}"), status);
        assertTrue(status.contains("\"index\": \"2.2\", \"words\": \"click button “Save”\", \"kind\": \"action\", "
                + "\"state\": \"held\", \"taskIndex\""), status);
        send("end");
    }

    @Test
    void stepRunsTheHeldStepAndHoldsBeforeTheNextOne() throws Exception {
        start("1", false);
        awaitHeld();

        assertEquals("{\"ran\": \"1\", \"result\": \"passed\", \"heldBefore\": \"2.1\", "
                + "\"next\": \"User Step 2.1: click row “Alan Turing”\"}", send("step"));
        assertEquals(List.of("open PeopleView"), List.copyOf(ran));
        send("end");
    }

    @Test
    void stepAnswersWithWhatTheActionChanged() throws Exception {
        viewChanges = index -> index.equals("1") ? List.of("~ path “/” → “/people” (2 components)")
                : index.equals("2.1") ? List.of() : null;
        start("1", false);
        awaitHeld();

        assertEquals("{\"ran\": \"1\", \"result\": \"passed\", "
                + "\"changes\": [\"~ path “/” → “/people” (2 components)\"], \"heldBefore\": \"2.1\", "
                + "\"next\": \"User Step 2.1: click row “Alan Turing”\"}", send("step"));
        assertEquals("{\"ran\": \"2.1\", \"result\": \"passed\", \"changes\": [], \"heldBefore\": \"2.2\", "
                + "\"next\": \"User Step 2.2: click button “Save”\"}", send("step"));
        send("end");
    }

    @Test
    void finishAnswersWithoutChanges() throws Exception {
        viewChanges = index -> List.of("+ notification “Saved”");
        start("2.1", false);
        awaitHeld();

        assertEquals("{\"ran\": \"2.1\", \"result\": \"passed\", \"heldBefore\": \"3\", "
                + "\"next\": \"Backend Step 3: backend: person is stored\"}", send("finish"));
        send("end");
    }

    @Test
    void aBackendStepRunsAsOneUnitWithTheUserStepsInside() throws Exception {
        start("3", false);
        awaitHeld();
        assertTrue(output().contains("Replay held before Backend Step 3: backend: person is stored"), output());

        assertEquals("{\"ran\": \"3\", \"result\": \"passed\", \"heldBefore\": \"4\", "
                + "\"next\": \"User Step 4: see notification “Saved”\"}", send("step"));
        assertTrue(ran.contains("open AuditView"), ran.toString());
        send("end");
    }

    @Test
    void finishRunsToTheEndOfTheUserTask() throws Exception {
        start("2.1", false);
        awaitHeld();

        assertEquals("{\"ran\": \"2.1\", \"result\": \"passed\", \"heldBefore\": \"3\", "
                + "\"next\": \"Backend Step 3: backend: person is stored\"}", send("finish"));
        assertEquals(List.of("open PeopleView", "click row “Alan Turing”", "click button “Save”"), List.copyOf(ran));
        send("end");
    }

    @Test
    void finishOutsideAUserTaskSaysSo() throws Exception {
        start("1", false);
        awaitHeld();

        assertEquals("{\"error\": \"the held step is in no User Task; use step or resume\"}", send("finish"));
        assertTrue(replay.held());
        send("end");
    }

    @Test
    void aFailedStepStaysHeldBeforeItSoThePageCanBeLookedAt() throws Exception {
        start("2.2", true);
        awaitHeld();

        assertEquals("{\"ran\": \"2.2\", \"result\": \"failed\", \"failure\": \"AssertionError: Expected exactly one "
                + "button “Save”, found none\", \"heldBefore\": \"2.2\", \"held\": true, \"next\": \"User Step 2.2: click "
                + "button “Save”\"}", send("step"));
        assertTrue(send("describe").startsWith("{\"view\": "));
        assertEquals("{\"held\": \"before User Step 2.2: click button “Save”\", \"failure\": \"AssertionError: Expected "
                + "exactly one button “Save”, found none\", \"bypassable\": true}", where(send("status")));
        assertTrue(output().contains("Replay held before User Step 2.2: click button “Save”, which failed: "
                + "AssertionError: Expected exactly one button “Save”, found none"), output());
        assertTrue(output().contains("bypass"), output());

        assertEquals("{\"ended\": true}", send("end"));
        Throwable failure = test.get(10, TimeUnit.SECONDS);
        assertInstanceOf(AssertionError.class, failure, "the test is reported as it was: its own failure");
        assertEquals("Expected exactly one button “Save”, found none", failure.getMessage());
        String json = userSteps("failed");
        assertEquals(1, json.split("\"text\": \"click button “Save”\"").length - 1, json);
        assertTrue(json.contains("\"status\": \"failed\""), json);
        assertFalse(json.contains("\"retried\""), json);
    }

    @Test
    void theIdleTimeoutAfterAFailureEndsTheTestWithThatFailure() throws Exception {
        start("2.2", true, Duration.ofMillis(500));
        awaitHeld();
        send("step");

        Throwable failure = test.get(10, TimeUnit.SECONDS);

        assertInstanceOf(AssertionError.class, failure);
        assertEquals("Expected exactly one button “Save”, found none", failure.getMessage());
        assertTrue(output().contains("ended: no command for"), output());
    }

    @Test
    void aUnifiedFailureIsAnsweredWithItsSummaryNotItsScenario() throws Exception {
        saveFailure = () -> {
            com.vaadin.testing.unified.internal.failures.FailureParts parts =
                    com.vaadin.testing.unified.internal.failures.FailureParts.of("exactly one button “Save”", "none");
            parts.scenario("The user renames a person and saves");
            return new com.vaadin.testing.unified.UnifiedAssertionError(parts, null);
        };
        start("2.2", true);
        awaitHeld();

        assertTrue(send("step").startsWith("{\"ran\": \"2.2\", \"result\": \"failed\", \"failure\": "
                + "\"UnifiedAssertionError: Expected exactly one button “Save”, found none\", \"heldBefore\": \"2.2\""));
        assertTrue(output().contains("which failed: UnifiedAssertionError: Expected exactly one button “Save”, found "
                + "none"), output());
        send("end");
    }

    @Test
    void notificationsStayOpenWhileHeldAndCloseOnceTheTestActsAgain() throws Exception {
        notifications = true;
        saveFailuresLeft.set(1);
        start("2.1", true);
        awaitHeld();
        assertEquals(List.of("open PeopleView", "notifications kept open"), ran);

        // commands that don't let the test act keep them open: bypass is refused before a failure
        send("status");
        send("describe");
        send("find page.find(UnifiedButton.class).withText(\"Save\")");
        send("simulate");
        send("bypass");
        assertEquals(List.of("open PeopleView", "notifications kept open"), ran);

        // step lets them close before the step runs, and keeps them open again once it holds
        assertTrue(send("step").contains("\"heldBefore\": \"2.2\""));
        assertEquals(List.of("open PeopleView", "notifications kept open", "notifications let close",
                "click row “Alan Turing”", "notifications kept open"), ran);

        // a step that fails stays held: open again
        assertTrue(send("step").contains("\"held\": true"));
        assertEquals(List.of("notifications let close", "click button “Save”", "notifications kept open"),
                ran.subList(5, ran.size()));

        send("resume");
        assertNull(test.get(10, TimeUnit.SECONDS));
        assertEquals(List.of("notifications let close", "click button “Save”", "backend: person is stored",
                "open AuditView", "see notification “Saved”", "passed"), ran.subList(8, ran.size()));
    }

    @Test
    void endLetsNotificationsCloseToo() throws Exception {
        notifications = true;
        start("2.1", false);
        awaitHeld();
        send("end");
        test.get(10, TimeUnit.SECONDS);
        assertEquals(List.of("open PeopleView", "notifications kept open", "notifications let close"),
                ran.subList(0, 3));
    }

    @Test
    void aRetryThatPassesMovesOnAndTheStepIsMarkedRetried() throws Exception {
        saveFailuresLeft.set(1);
        start("2.2", true);
        awaitHeld();
        send("step");

        assertEquals("{\"ran\": \"2.2\", \"result\": \"passed\", \"retried\": true, \"note\": \"the page is as the "
                + "failed attempt left it: a retry doesn't roll it back\", \"heldBefore\": \"3\", \"next\": \"Backend Step "
                + "3: backend: person is stored\"}", send("step"));
        assertTrue(send("status").contains("\"task\": \"Edit Alan Turing's name\", \"marks\": [\"retried\"]}"),
                "the step list marks it retried (#900)");

        send("resume");
        assertNull(test.get(10, TimeUnit.SECONDS));
        assertEquals(2, ran.stream().filter("click button “Save”"::equals).count(), ran.toString());
        String json = userSteps("passed");
        assertEquals(1, json.split("\"text\": \"click button “Save”\"").length - 1, "one entry, the retry: " + json);
        assertTrue(json.contains("\"index\": \"2.2\""), json);
        assertFalse(json.contains("\"index\": \"2.3\""), json);
        assertFalse(json.contains("\"status\": \"failed\""), json);
        assertEquals(1, json.split("\"retried\": true").length - 1, json);
    }

    @Test
    void aRetryThatFailsAgainStaysHeldBeforeTheSameStep() throws Exception {
        start("2.2", true);
        awaitHeld();
        send("step");

        String answer = send("run");

        assertTrue(answer.startsWith("{\"ran\": \"2.2\", \"result\": \"failed\", \"retried\": true, \"note\": "),
                answer);
        assertTrue(answer.contains("\"heldBefore\": \"2.2\", \"held\": true"), answer);
        send("end");
        assertInstanceOf(AssertionError.class, test.get(10, TimeUnit.SECONDS));
        String json = userSteps("failed");
        assertEquals(1, json.split("\"text\": \"click button “Save”\"").length - 1, json);
        assertTrue(json.contains("\"retried\": true"), json);
    }

    @Test
    void bypassBeforeTheHeldStepFailedIsRefused() throws Exception {
        start("2.2", true);
        awaitHeld();

        assertEquals("{\"error\": \"bypass moves past a step only after it failed while held; step runs it\"}",
                send("bypass"));
        String status = send("status");
        assertTrue(status.startsWith("{\"held\": \"before User Step 2.2"));
        assertFalse(status.contains("bypassable"), "the console page shows no Bypass before a failure: " + status);
        assertEquals(List.of("open PeopleView", "click row “Alan Turing”"), List.copyOf(ran));
        send("end");
    }

    @Test
    void bypassAfterAFailureMovesOnWithoutRunningTheStepAndMarksItBypassed() throws Exception {
        start("2.2", true);
        awaitHeld();
        send("step");

        assertEquals("{\"bypassed\": \"2.2\", \"heldBefore\": \"3\", \"next\": \"Backend Step 3: backend: person is "
                + "stored\"}", send("bypass"));
        assertTrue(send("status").contains("{\"index\": \"2.2\", \"words\": \"click button “Save”\", \"kind\": \"action\", "
                + "\"state\": \"ran\", \"taskIndex\": \"2\", \"task\": \"Edit Alan Turing's name\", \"marks\": [\"bypassed\"]}"),
                "the step list marks it bypassed (#900)");

        send("resume");
        assertNull(test.get(10, TimeUnit.SECONDS), "a bypassed step's failure doesn't fail the test");
        assertEquals(1, ran.stream().filter("click button “Save”"::equals).count(), ran.toString());
        String json = userSteps("passed");
        assertEquals(1, json.split("\"bypassed\": true").length - 1, json);
        assertTrue(json.contains("\"index\": \"3\""), json);
    }

    @Test
    void finishStopsHeldAtTheFirstFailure() throws Exception {
        start("2.1", true);
        awaitHeld();

        String answer = send("finish");

        assertTrue(answer.startsWith("{\"ran\": \"2.1\", \"result\": \"failed\", \"failure\": "), answer);
        assertTrue(answer.contains("\"heldBefore\": \"2.2\", \"held\": true"), answer);
        assertFalse(ran.contains("backend: person is stored"), ran.toString());
        send("end");
    }

    // ---------------------------------------------------------------- run-to (#904)

    @Test
    void runToRunsEveryStepBeforeItAndHoldsBeforeIt() throws Exception {
        start("1", false);
        awaitHeld();

        assertEquals("{\"ran\": \"1\", \"result\": \"passed\", \"heldBefore\": \"3\", "
                + "\"next\": \"Backend Step 3: backend: person is stored\"}", send("run-to 3"));
        assertEquals(List.of("open PeopleView", "click row “Alan Turing”", "click button “Save”"), List.copyOf(ran));
        assertTrue(where(send("status")).startsWith("{\"held\": \"before Backend Step 3: "), send("status"));
        send("end");
    }

    @Test
    void runToStopsHeldAtTheFirstFailure() throws Exception {
        start("1", true);
        awaitHeld();

        String answer = send("run-to 4");

        assertTrue(answer.startsWith("{\"ran\": \"1\", \"result\": \"failed\", \"failure\": \"AssertionError: "
                + "Expected exactly one button “Save”, found none\", \"heldBefore\": \"2.2\", \"held\": true"), answer);
        assertFalse(ran.contains("backend: person is stored"), ran.toString());
        assertTrue(replay.held());
        assertEquals("{\"held\": \"before User Step 2.2: click button “Save”\", \"failure\": \"AssertionError: Expected "
                + "exactly one button “Save”, found none\", \"bypassable\": true}", where(send("status")));
        send("end");
    }

    @Test
    void runToAStepThatRanOrIsHeldIsRefusedAndStaysHeld() throws Exception {
        start("2.2", false);
        awaitHeld();

        assertEquals("{\"error\": \"step 2.1 has run: run-to only goes forward; going back to it is a new Replay "
                + "(-Dvaadin.testing.replay.step=2.1)\"}", send("run-to 2.1"));
        assertEquals("{\"error\": \"the Replay is held before step 2.2: step runs it\"}", send("run-to 2.2"));
        assertEquals("{\"error\": \"run-to takes the index of a step still to come, such as run-to 4\"}",
                send("run-to"));
        assertEquals("{\"error\": \"“four” is no step index: run-to takes one, such as run-to 4 or run-to 2.1\"}",
                send("run-to four"));
        assertTrue(replay.held());
        assertEquals(List.of("open PeopleView", "click row “Alan Turing”"), List.copyOf(ran));
        send("end");
    }

    @Test
    void runToAStepInsideABackendStepHoldsBeforeTheBackendStep() throws Exception {
        start("1", false);
        awaitHeld();

        assertTrue(send("run-to 3.1").contains("\"heldBefore\": \"3\""));
        assertFalse(ran.contains("backend: person is stored"), ran.toString());
        assertEquals("{\"error\": \"step 3.1 is inside Backend Step 3, which runs as one unit: step runs it\"}",
                send("run-to 3.1"));
        send("end");
    }

    @Test
    void runToTheHeldStepWrittenWithALeadingZeroIsRefusedToo() throws Exception {
        start("2.2", false);
        awaitHeld();

        assertEquals("{\"error\": \"the Replay is held before step 2.2: step runs it\"}", send("run-to 02.02"));
        assertTrue(send("run-to 04").contains("\"heldBefore\": \"4\""));
        send("end");
    }

    @Test
    void withEveryStepKnownRunToPastTheLastStepIsRefused() throws Exception {
        replayOriginal = """
                {"status": "passed", "steps": [
                  {"type": "step", "index": "1", "text": "open PeopleView", "verb": "open"},
                  {"type": "step", "index": "4", "text": "see notification “Saved”", "verb": "see"}]}
                """;
        start("1", false);
        awaitHeld();

        assertEquals("{\"error\": \"there is no step 9: the last one is 4; resume runs the rest\"}", send("run-to 9"));
        assertTrue(replay.held());
        send("end");
    }

    @Test
    void withoutTheStepsKnownRunToPastTheLastStepRunsTheTestToItsEnd() throws Exception {
        start("1", false);
        awaitHeld();

        assertEquals("{\"ran\": \"1\", \"result\": \"passed\", \"ended\": \"passed\"}", send("run-to 9"));
        assertNull(test.get(10, TimeUnit.SECONDS));
    }

    @Test
    void resumeAfterAFailureRunsTheStepAgainAndTheRestWithoutHolding() throws Exception {
        start("2.2", true);
        awaitHeld();
        send("step");

        assertEquals("{\"resumed\": true}", send("resume"));

        assertInstanceOf(AssertionError.class, test.get(10, TimeUnit.SECONDS), "it failed again, and nothing held");
        assertEquals(2, ran.stream().filter("click button “Save”"::equals).count(), ran.toString());
    }

    @Test
    void aFailedBackendStepStaysHeldBeforeItAndRunsAgainAsOneUnit() throws Exception {
        backendFailuresLeft.set(1);
        start("3", false);
        awaitHeld();

        String answer = send("step");

        assertTrue(answer.startsWith("{\"ran\": \"3\", \"result\": \"failed\", \"failure\": \"IllegalStateException: "
                + "the person was not stored\", \"heldBefore\": \"3\", \"held\": true"), answer);
        assertTrue(send("step").startsWith("{\"ran\": \"3\", \"result\": \"passed\", \"retried\": true"));
        send("resume");
        assertNull(test.get(10, TimeUnit.SECONDS));
        String json = userSteps("passed");
        assertEquals(1, json.split("\"name\": \"person is stored\"").length - 1, json);
        assertEquals(1, json.split("\"text\": \"open AuditView\"").length - 1, json);
        assertTrue(json.contains("\"index\": \"3.1\""), json);
        assertFalse(json.contains("\"index\": \"5\""), json);
    }

    /** The scenario's {@code user-steps.json}, as the recorder has it now. */
    private String userSteps(String status) {
        return new com.vaadin.testing.unified.internal.steps.UserStepsReport("demo.EditPersonTest", "renamesAPerson",
                "renames a person", "browserless", status, null, steps).json();
    }

    @Test
    void resumeRunsTheRestWithoutHolding() throws Exception {
        start("1", false);
        awaitHeld();

        assertEquals("{\"resumed\": true}", send("resume"));

        assertNull(test.get(10, TimeUnit.SECONDS));
        assertEquals("passed", ran.get(ran.size() - 1));
        assertTrue(output().contains("ended: the test passed"), output());
    }

    @Test
    void endStopsTheTestAtOnce() throws Exception {
        start("2.1", false);
        awaitHeld();

        assertEquals("{\"ended\": true}", send("end"));

        Throwable failure = test.get(10, TimeUnit.SECONDS);
        assertInstanceOf(Replay.Ended.class, failure);
        assertEquals("Replay ended: ended by the end command", failure.getMessage());
        assertEquals(List.of("open PeopleView"), ran.subList(0, ran.size() - 1));
        assertEquals(new com.vaadin.testing.unified.internal.steps.ReplayReport.Held("2.1", false, "click row “Alan Turing”"), replay.heldBefore(),
                "the report says it held there, though the step never ran");
    }

    @Test
    void stepAfterTheLastStepAnswersHowTheTestEnded() throws Exception {
        start("4", false);
        awaitHeld();

        assertEquals("{\"ran\": \"4\", \"result\": \"passed\", \"ended\": \"passed\"}", send("step"));
        assertNull(test.get(10, TimeUnit.SECONDS));
    }

    @Test
    void withoutACommandForTheIdleTimeoutItEndsAsEndDoes() throws Exception {
        start("1", false, Duration.ofMillis(300));

        Throwable failure = test.get(10, TimeUnit.SECONDS);

        assertInstanceOf(Replay.Ended.class, failure);
        assertTrue(output().contains("ended: no command for 0 s"), output());
        assertEquals(List.of(), ran.subList(0, ran.size() - 1));
        assertEquals(new com.vaadin.testing.unified.internal.steps.ReplayReport.Held("1", false, "open PeopleView"), replay.heldBefore());
    }

    // ---------------------------------------------------------------- one of several failed scenarios (#782)

    @Test
    void oneOfSeveralScenariosOffersEndAll() throws Exception {
        start("1", false, Duration.ofMinutes(15), true);
        awaitHeld();

        assertTrue(output().contains("(step, run ['<code>'], simulate ['<code>'], bypass, finish, run-to <index>, describe, find '<lookup>', status, resume, end, end all)"), output());
        assertEquals("{\"held\": \"before User Step 1: open PeopleView\", \"endAll\": true}", where(replay.status()));
        send("end");
    }

    @Test
    void endMovesOnToTheNextScenario() throws Exception {
        start("1", false, Duration.ofMinutes(15), true);
        awaitHeld();

        assertEquals("{\"ended\": true}", send("end"));

        assertInstanceOf(Replay.Ended.class, test.get(10, TimeUnit.SECONDS));
        assertFalse(replay.endedAll(), "the build goes on to the next failed scenario");
    }

    @Test
    void endAllEndsThisScenarioAndSkipsTheRest() throws Exception {
        start("1", false, Duration.ofMinutes(15), true);
        awaitHeld();

        assertEquals("{\"ended\": true, \"endedAll\": true}", send("end all"));

        assertInstanceOf(Replay.Ended.class, test.get(10, TimeUnit.SECONDS));
        assertTrue(replay.endedAll());
        assertTrue(output().contains("ended by the end all command: the remaining failed scenarios are skipped"),
                output());
        assertEquals(new com.vaadin.testing.unified.internal.steps.ReplayReport.Held("1", false, "open PeopleView"), replay.heldBefore());
    }

    @Test
    void endBeforeABackendStepSaysItHeldBeforeABackendStep() throws Exception {
        start("3", false);
        awaitHeld();

        send("end");

        assertInstanceOf(Replay.Ended.class, test.get(10, TimeUnit.SECONDS));
        assertEquals(new com.vaadin.testing.unified.internal.steps.ReplayReport.Held("3", true, "backend: person is stored"), replay.heldBefore());
    }

    @Test
    void withoutACommandForTheIdleTimeoutNoOneIsThereSoTheRestAreSkippedToo() throws Exception {
        start("1", false, Duration.ofMillis(300), true);

        assertInstanceOf(Replay.Ended.class, test.get(10, TimeUnit.SECONDS));
        assertTrue(replay.endedAll());
    }

    @Test
    void aSingleScenariosReplayOffersNoEndAll() throws Exception {
        start("1", false);
        awaitHeld();

        assertTrue(output().contains("(step, run ['<code>'], simulate ['<code>'], bypass, finish, run-to <index>, describe, find '<lookup>', status, resume, end)"), output());
        assertEquals("{\"held\": \"before User Step 1: open PeopleView\"}", where(replay.status()));
        send("end");
    }

    @Test
    void aTestThatNeverReachesTheStepSaysNothingWasHeld() throws Exception {
        start("9", false);

        assertNull(test.get(10, TimeUnit.SECONDS));
        assertTrue(output().contains("the test passed before reaching step 9; nothing was held"), output());
        assertNull(replay.heldBefore());
        assertFalse(Files.exists(directory.resolve(ConsoleEndpoint.CONSOLE_JSON)));
    }

    @Test
    void findRunsTheLookupItIsGivenAndSaysWhichPartItCantRead() throws Exception {
        start("1", false);
        awaitHeld();

        // the page itself is a fake here: what find answers on a page is in ConsoleFindTest
        assertEquals("{\"error\": \"the lookup can't be read at character 41, “Save)”: “Save” in the arguments of "
                + "withText is Java the console can't run: give strings in quotes, numbers, true, false or X.class\"}",
                send("find page.find(UnifiedButton.class).withText(Save)"));
        assertTrue(replay.held());
        send("end");
    }

    @Test
    void anUnknownCommandNamesTheCommands() throws Exception {
        start("1", false);
        awaitHeld();

        assertEquals("{\"error\": \"unknown command “jump 3”; the commands are step, run, simulate, bypass, finish, run-to, describe, find, status, pick, take-over, resume and end\"}",
                send("jump 3"));
        send("end");
    }

    // ---------------------------------------------------------------- the endpoint and its files

    @Test
    void aRequestWithoutTheTokenIsRefused() throws Exception {
        start("1", false);
        awaitHeld();

        HttpResponse<String> response = send("describe", "not-the-token");

        assertEquals(403, response.statusCode());
        assertTrue(replay.held());
        send("end");
    }

    @Test
    void aRequestForAnotherHostIsRefused() throws Exception {
        start("1", false);
        awaitHeld();
        // a page on evil.example resolved to 127.0.0.1 (DNS rebinding) sends its own host name
        try (java.net.Socket socket = new java.net.Socket("127.0.0.1", port())) {
            socket.getOutputStream().write(("POST /command HTTP/1.1\r\nHost: evil.example\r\n"
                    + ConsoleEndpoint.TOKEN_HEADER + ": " + token() + "\r\nContent-Length: 8\r\nConnection: close\r\n\r\n"
                    + "describe").getBytes(StandardCharsets.US_ASCII));
            String answer = new String(socket.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(answer.startsWith("HTTP/1.1 403"), answer);
        }
        send("end");
    }

    @Test
    void theFilesAreTheOwnersOnlyAndGoneWhenTheReplayEnds() throws Exception {
        start("1", false);
        awaitHeld();
        Path program = directory.resolve(ConsoleEndpoint.CONSOLE_PROGRAM);
        assertTrue(Files.readString(program).contains("127.0.0.1:" + port()));
        if (Files.getFileStore(directory).supportsFileAttributeView("posix")) {
            assertEquals("rw-------", PosixFilePermissions.toString(Files.getPosixFilePermissions(program)));
            assertEquals("rw-------", PosixFilePermissions.toString(
                    Files.getPosixFilePermissions(directory.resolve(ConsoleEndpoint.CONSOLE_JSON))));
        }

        send("resume");
        test.get(10, TimeUnit.SECONDS);

        assertFalse(Files.exists(program));
        assertFalse(Files.exists(directory.resolve(ConsoleEndpoint.CONSOLE_JSON)));
    }

    @Test
    void theConsoleProgramSendsOneCommandWithTheJdkOnly() throws Exception {
        start("1", false);
        awaitHeld();
        Path java = Path.of(System.getProperty("java.home"), "bin", "java");

        Process process = new ProcessBuilder(java.toString(), directory.resolve(ConsoleEndpoint.CONSOLE_PROGRAM).toString(),
                "step").redirectErrorStream(true).start();
        String answer = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

        assertTrue(process.waitFor(20, TimeUnit.SECONDS));
        assertEquals("{\"ran\": \"1\", \"result\": \"passed\", \"heldBefore\": \"2.1\", "
                + "\"next\": \"User Step 2.1: click row “Alan Turing”\"}", answer.lines()
                        .filter(l -> l.startsWith("{")).findFirst().orElse(answer));
        send("end");
    }

    @Test
    void theConsoleProgramSaysWhenNoReplayIsHeld() throws Exception {
        Path program = directory.resolve(ConsoleEndpoint.CONSOLE_PROGRAM);
        // a port nothing listens on: the files a killed JVM left behind
        int closed;
        try (java.net.ServerSocket socket = new java.net.ServerSocket(0)) {
            closed = socket.getLocalPort();
        }
        Files.writeString(program, ConsoleEndpoint.program(closed, "0"));
        Path java = Path.of(System.getProperty("java.home"), "bin", "java");

        Process process = new ProcessBuilder(java.toString(), program.toString(), "describe").redirectErrorStream(true)
                .start();
        String answer = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

        assertTrue(process.waitFor(20, TimeUnit.SECONDS));
        assertEquals(1, process.exitValue());
        assertTrue(answer.contains("{\"error\": \"no Replay is held here (it ended or was killed)\"}"), answer);
    }

    // ---------------------------------------------------------------- a Replay for a person

    /** The visible browser and the console page, as the Testing Tool would show them to a person. */
    static final class FakeWindow implements Replay.Window {
        final List<String> calls = Collections.synchronizedList(new ArrayList<>());
        /** Whether the Testing Tool can open a second window: not on Browserless. */
        volatile boolean canOpen = true;
        volatile boolean canSpotlight = true;
        volatile boolean consolePageOpen;
        volatile boolean browserClosed;

        @Override
        public boolean openConsolePage(String url) {
            calls.add("open " + url);
            consolePageOpen = canOpen;
            return canOpen;
        }

        @Override
        public boolean consolePageOpen() {
            return consolePageOpen;
        }

        @Override
        public boolean browserClosed() {
            return browserClosed;
        }

        @Override
        public boolean spotlight(com.vaadin.testing.unified.UnifiedElement target) {
            calls.add("spotlight " + target);
            return canSpotlight;
        }

        @Override
        public void clearSpotlight() {
            calls.add("clear spotlight");
        }

        /** Whether it has a page to pick in (#903): not on Browserless. */
        volatile boolean canPick;
        /** Where the person's pick is, as the page answers it. */
        volatile int picked = com.vaadin.testing.unified.spi.Pick.PICKING;

        @Override
        public boolean canPick() {
            return canPick;
        }

        @Override
        public boolean startPick(List<com.vaadin.testing.unified.UnifiedElement> targets, List<String> labels) {
            calls.add("start pick " + targets + " " + labels);
            return true;
        }

        @Override
        public int picked() {
            return picked;
        }

        @Override
        public void stopPick() {
            calls.add("stop pick");
        }

        /** The person's hand actions in the replayed page not yet asked for (#937). */
        final java.util.concurrent.atomic.AtomicInteger hands = new java.util.concurrent.atomic.AtomicInteger();

        @Override
        public int handActions() {
            return canPick ? hands.getAndSet(0) : -1;
        }
    }

    // ---------------------------------------------------------------- taken over (#937)

    /** What the Replay told the exploration, in order: {@code started 2.1}, {@code moment 3 with page}. */
    final List<String> explored = Collections.synchronizedList(new ArrayList<>());

    /** A person's Replay in a browser, with an exploration that notes what it is told. */
    private void startToTakeOver(String target, boolean saveFails, Duration idleTimeout) {
        window = new FakeWindow();
        window.canPick = true;
        start(target, saveFails, idleTimeout);
        replay.exploration(new Replay.Exploration() {
            @Override
            public void started(String index) {
                explored.add("started " + index);
            }

            @Override
            public boolean moment(int handActions, boolean withPage) {
                explored.add("moment " + handActions + (withPage ? " with page" : " without page"));
                return true;
            }
        });
    }

    private void awaitExplored(String what) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (!explored.contains(what)) {
            if (System.nanoTime() > deadline) {
                throw new AssertionError("never “" + what + "”: " + explored);
            }
            Thread.sleep(10);
        }
    }

    @Test
    void takeOverEndsTheTestWhereItIsHeldAndLeavesOnlyCommandsThatReadOrEnd() throws Exception {
        startToTakeOver("2.1", false, Duration.ofMinutes(15));
        awaitHeld();
        assertTrue(replay.status().contains("\"takeOver\": true"), replay.status());

        String answer = send("take-over");

        assertTrue(answer.startsWith("{\"takenOver\": \"2.1\", \"note\": \"the test runs no more steps"), answer);
        assertEquals(List.of("started 2.1"), List.copyOf(explored));
        assertTrue(output().contains("taken over before User Step 2.1: click row “Alan Turing”: explore the application"),
                output());
        String status = where(replay.status());
        assertTrue(status.contains("\"held\": \"taken over before User Step 2.1: click row “Alan Turing”\""), status);
        assertTrue(status.contains("\"takenOver\": \"2.1\", \"explored\": 0"), status);
        assertFalse(status.contains("takeOver\": true"), status);
        assertTrue(replay.status().contains("{\"index\": \"2.1\", \"words\": \"click row “Alan Turing”\", "
                + "\"kind\": \"action\", \"state\": \"takenOver\""), "it never ran: " + replay.status());
        assertEquals("{\"error\": \"the Replay was taken over at step 2.1: the test runs no more steps; describe, find, "
                + "pick, status and end are left\"}", send("step"));
        assertTrue(send("take-over").contains("taken over at step 2.1"));
        assertTrue(send("describe").contains("Findable view"), "describe still reads the page");

        assertEquals("{\"ended\": true}", send("end"));
        Throwable failure = test.get(10, TimeUnit.SECONDS);
        assertInstanceOf(Replay.Ended.class, failure);
        assertEquals(List.of("open PeopleView"), ran.subList(0, ran.size() - 1), "no step ran after the take-over");
        assertEquals("2.1", replay.takenOverAt());
        assertEquals("moment 0 with page", explored.get(explored.size() - 1), "the end records what is left");
    }

    @Test
    void handActionsRecordAMomentOnceThePageSettles() throws Exception {
        startToTakeOver("2.1", false, Duration.ofMinutes(15));
        awaitHeld();
        send("take-over");

        window.hands.addAndGet(3);
        awaitExplored("moment 3 with page");

        assertTrue(replay.status().contains("\"explored\": 1"), replay.status());
        send("end");
        test.get(10, TimeUnit.SECONDS);
    }

    @Test
    void handActionsKeepTheIdleTimeoutOffUntilThePersonStops() throws Exception {
        startToTakeOver("2.1", false, Duration.ofMillis(800));
        awaitHeld();
        send("take-over");

        long until = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(1600);
        while (System.nanoTime() < until) {
            window.hands.incrementAndGet();
            Thread.sleep(100);
        }
        assertFalse(test.isDone(), "the person is there: " + output());

        Throwable failure = test.get(10, TimeUnit.SECONDS);
        assertInstanceOf(Replay.Ended.class, failure);
        assertTrue(output().contains("ended: no command or hand action for 0 s"), output());
    }

    @Test
    void aFailedHeldStepTakenOverEndsAsEndedNotWithItsFailure() throws Exception {
        startToTakeOver("2.2", true, Duration.ofMinutes(15));
        awaitHeld();
        send("step");
        assertTrue(replay.status().contains("\"failure\""), replay.status());

        send("take-over");
        assertFalse(where(replay.status()).contains("\"failure\""), replay.status());
        send("end");

        assertInstanceOf(Replay.Ended.class, test.get(10, TimeUnit.SECONDS),
                "a person explored after it: the step's failure isn't how the test ended");
    }

    @Test
    void closingTheBrowserAfterATakeOverRecordsTheLastMomentWithoutThePage() throws Exception {
        startToTakeOver("2.1", false, Duration.ofMinutes(15));
        awaitHeld();
        send("take-over");

        window.browserClosed = true;

        assertInstanceOf(Replay.Ended.class, test.get(10, TimeUnit.SECONDS));
        assertEquals("moment 0 without page", explored.get(explored.size() - 1));
    }

    @Test
    void takeOverIsRefusedWithoutAPersonsBrowser() throws Exception {
        start("2.1", false);
        awaitHeld();
        assertEquals("{\"error\": \"take-over needs a person's window: this Replay has none "
                + "(vaadin.testing.replay.headless)\"}", send("take-over"));
        assertFalse(replay.status().contains("takeOver"), replay.status());
        send("end");
        test.get(10, TimeUnit.SECONDS);
    }

    @Test
    void takeOverIsRefusedOnBrowserless() throws Exception {
        window = new FakeWindow();
        start("2.1", false);
        awaitHeld();
        assertEquals("{\"error\": \"take-over needs a browser to explore in: Browserless has none\"}",
                send("take-over"));
        send("end");
        test.get(10, TimeUnit.SECONDS);
    }

    @Test
    void takeOverIsRefusedWhileReplayingTheLastRunsFailedScenarios() throws Exception {
        window = new FakeWindow();
        window.canPick = true;
        start("2.1", false, Duration.ofMinutes(15), true);
        awaitHeld();
        assertTrue(send("take-over").contains("isn't offered while replaying the last run's failed scenarios"));
        send("end");
        test.get(10, TimeUnit.SECONDS);
    }

    private static com.vaadin.testing.unified.UnifiedElement element(String name) {
        return (com.vaadin.testing.unified.UnifiedElement) Proxy.newProxyInstance(ReplayTest.class.getClassLoader(),
                new Class<?>[] { com.vaadin.testing.unified.UnifiedElement.class },
                (proxy, method, args) -> method.getName().equals("toString") ? name : null);
    }

    private String consoleUrl() throws Exception {
        return "http://127.0.0.1:" + port() + "/?token=" + token();
    }

    private HttpResponse<String> get(String path) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port() + path)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private void awaitOutput(String text) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (!output().contains(text)) {
            if (System.nanoTime() > deadline) {
                throw new AssertionError("never printed “" + text + "”; output:\n" + output());
            }
            Thread.sleep(10);
        }
    }

    @Test
    void aReplayForAPersonOpensTheConsolePageAsASecondWindowAndPrintsItsUrl() throws Exception {
        window = new FakeWindow();
        start("1", false);
        awaitHeld();

        assertEquals(List.of("open " + consoleUrl()), List.copyOf(window.calls));
        assertTrue(output().contains("  Console page: " + consoleUrl()), output());
        send("end");
    }

    @Test
    void onBrowserlessThereIsNoSecondWindowAndTheBuildPrintsTheConsoleUrl() throws Exception {
        window = new FakeWindow();
        window.canOpen = false;
        start("1", false);
        awaitHeld();

        assertTrue(output().contains("  Console page: " + consoleUrl() + "   (open it in a browser)"), output());
        send("end");
    }

    @Test
    void theConsolePageIsServedWithTheTokenInItsUrl() throws Exception {
        window = new FakeWindow();
        start("1", false);
        awaitHeld();

        HttpResponse<String> page = get("/?token=" + token());

        assertEquals(200, page.statusCode());
        assertTrue(page.headers().firstValue("Content-Type").orElse("").startsWith("text/html"), page.headers().toString());
        assertTrue(page.body().contains("<title>Replay · "), page.body());
        assertTrue(page.body().contains("<vaadin-app-layout id=\"app\">"), "the Unified Report's layout (#1036)");
        assertTrue(page.headers().firstValue("Access-Control-Allow-Origin").isEmpty(), "no CORS");
        assertEquals(403, get("/?token=not-the-token").statusCode());
        assertEquals(403, get("/").statusCode());
        send("end");
    }

    @Test
    void theConsolePageLoadsEverythingFromItsEndpointAndConnectsOnlyToIt() throws Exception {
        window = new FakeWindow();
        start("1", false);
        awaitHeld();

        HttpResponse<String> page = get("/?token=" + token());

        // no inline script but the import map, allowed by its hash (#933)
        String body = page.body();
        int start = body.indexOf("<script type=\"importmap\">") + "<script type=\"importmap\">".length();
        String importMap = body.substring(start, body.indexOf("</script>", start));
        String hash = java.util.Base64.getEncoder().encodeToString(java.security.MessageDigest.getInstance("SHA-256")
                .digest(importMap.getBytes(StandardCharsets.UTF_8)));
        // nothing from the network (#1036): the theme's font and icons are data: URLs in its stylesheet
        assertEquals("default-src 'none'; script-src 'self' 'sha256-" + hash + "'; "
                + "style-src 'self' 'unsafe-inline'; font-src data:; "
                + "img-src data:; connect-src 'self'; frame-ancestors 'none'; base-uri 'none'",
                page.headers().firstValue("Content-Security-Policy").orElse(""));
        assertEquals(3, body.split("<script").length - 1,
                "the import map, the components and the page's first module, from the endpoint: " + body);
        assertEquals("no-referrer", page.headers().firstValue("Referrer-Policy").orElse(""),
                "no link sends on the page's URL, which holds the token");
        assertFalse(body.contains("https://"), "nothing from the network: " + body);
        HttpResponse<String> components = get("/report/live-components.js?token=" + token());
        assertEquals(200, components.statusCode());
        assertTrue(components.body().startsWith("/* Vaadin web components "), "the bundle in the jar");
        assertTrue(get("/report/lit.js?token=" + token()).body().contains("window.UnifiedLit"));
        assertEquals(200, get("/report/aura.css?token=" + token()).statusCode());
        assertEquals(403, get("/report/aura.css").statusCode(), "the token, as for the page");
        assertEquals(404, get("/report/report.js?token=" + token()).statusCode(), "only the files the page uses");
        send("end");
    }

    @Test
    void theConsolePagesOwnModulesAreServedWithTheTokenAndMappedWithIt() throws Exception {
        window = new FakeWindow();
        start("1", false);
        awaitHeld();

        HttpResponse<String> module = get("/console/store.js?token=" + token());
        assertEquals(200, module.statusCode());
        assertTrue(module.headers().firstValue("Content-Type").orElse("").startsWith("text/javascript"));
        assertEquals("nosniff", module.headers().firstValue("X-Content-Type-Options").orElse(""));
        assertTrue(module.body().contains("export const state"), module.body());
        assertTrue(get("/console/live.css?token=" + token()).headers().firstValue("Content-Type").orElse("")
                .startsWith("text/css"));
        assertEquals(403, get("/console/store.js").statusCode(), "the token, as for the page");
        assertEquals(404, get("/console/nothing.js?token=" + token()).statusCode());
        assertEquals(404, get("/console/../live.html?token=" + token()).statusCode());
        // a module's imports of another resolve to its entry in the import map, which carries the token
        String page = get("/?token=" + token()).body();
        assertTrue(page.contains("\"/console/store.js\": \"/console/store.js?token=" + token() + "\""), page);
        assertTrue(page.contains("<script type=\"module\" src=\"/console/main.js?token=" + token() + "\"></script>"), page);
        send("end");
    }

    @Test
    void theConsolePageForAnotherHostIsRefused() throws Exception {
        window = new FakeWindow();
        start("1", false);
        awaitHeld();
        try (java.net.Socket socket = new java.net.Socket("127.0.0.1", port())) {
            socket.getOutputStream().write(("GET /?token=" + token() + " HTTP/1.1\r\nHost: evil.example:" + port()
                    + "\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
            String answer = new String(socket.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(answer.startsWith("HTTP/1.1 403"), answer);
        }
        send("end");
    }

    @Test
    void theConsolePageSendsTheSameCommandsWithTheTokenInItsUrl() throws Exception {
        window = new FakeWindow();
        start("1", false);
        awaitHeld();

        HttpResponse<String> answer = client.send(HttpRequest.newBuilder(
                URI.create("http://127.0.0.1:" + port() + "/command?token=" + token()))
                .POST(HttpRequest.BodyPublishers.ofString("step")).build(), HttpResponse.BodyHandlers.ofString());

        assertEquals("{\"ran\": \"1\", \"result\": \"passed\", \"heldBefore\": \"2.1\", "
                + "\"next\": \"User Step 2.1: click row “Alan Turing”\"}", answer.body().strip());
        send("end");
    }

    @Test
    void theStatusNamesTheReportTheReplayWritesWhenItEnds() throws Exception {
        window = new FakeWindow();
        start("1", false);
        awaitHeld();

        String status = get("/status?token=" + token()).body();
        String report = directory.resolve("report.html").toAbsolutePath().normalize().toString();
        assertTrue(status.contains("\"report\": \"" + report.replace("\\", "\\\\") + "\""), status);
        send("end");
    }

    @Test
    void theConsolePageReadsWhereTheReplayIsHeld() throws Exception {
        window = new FakeWindow();
        start("2.1", false);
        awaitHeld();

        assertEquals("{\"held\": \"before User Step 2.1: click row “Alan Turing”\"}",
                where(get("/status?token=" + token()).body().strip()));
        send("end");
    }

    @Test
    void anAiAgentsReplayServesNoConsolePage() throws Exception {
        start("1", false);
        awaitHeld();

        // without a console page, a token in the URL isn't one
        assertEquals(403, get("/?token=" + token()).statusCode());
        assertFalse(output().contains("Console page"), output());
        send("end");
    }

    @Test
    void closingTheBrowserEndsTheReplay() throws Exception {
        window = new FakeWindow();
        start("2.1", false);
        awaitHeld();

        window.browserClosed = true;

        Throwable failure = test.get(10, TimeUnit.SECONDS);
        assertInstanceOf(Replay.Ended.class, failure);
        assertEquals("Replay ended: the browser was closed", failure.getMessage());
        assertTrue(output().contains("ended: the browser was closed"), output());
    }

    @Test
    void closingTheConsolePageLeavesTheReplayHeldAndPrintsItsUrlAgain() throws Exception {
        window = new FakeWindow();
        start("2.1", false);
        awaitHeld();

        window.consolePageOpen = false;

        awaitOutput("The console page was closed; the Replay is still held. Reopen it: " + consoleUrl());
        assertTrue(replay.held());
        send("end");
    }

    @Test
    void theHeldStepsTargetIsSpotlightedWhenItsLookupFindsOne() throws Exception {
        window = new FakeWindow();
        rows = List.of(element("row “Alan Turing”"));
        start("2.1", false);
        awaitHeld();

        assertTrue(window.calls.contains("spotlight row “Alan Turing”"), window.calls.toString());
        assertTrue(output().contains("  The held step's target is spotlighted on the page"), output());
        assertEquals("{\"held\": \"before User Step 2.1: click row “Alan Turing”\", "
                + "\"target\": \"spotlighted on the page\"}", where(get("/status?token=" + token()).body().strip()));

        send("step");
        assertEquals("clear spotlight", window.calls.get(window.calls.size() - 1), "gone before the step runs");
        send("end");
    }

    @Test
    void whenTheHeldStepsLookupFindsSeveralTheConsoleSaysHowMany() throws Exception {
        window = new FakeWindow();
        rows = List.of(element("row 1"), element("row 2"), element("row 3"));
        start("1", false);
        awaitHeld();

        assertEquals("{\"ran\": \"1\", \"result\": \"passed\", \"heldBefore\": \"2.1\", "
                + "\"next\": \"User Step 2.1: click row “Alan Turing”\", "
                + "\"target\": \"held step's lookup finds 3 matches\"}", send("step"));
        // the answer comes as the Replay holds again, just before it prints where
        awaitOutput("  held step's lookup finds 3 matches");
        assertTrue(window.calls.stream().noneMatch(c -> c.startsWith("spotlight")), window.calls.toString());
        send("end");
    }

    @Test
    void whenTheHeldStepsLookupFindsNothingTheConsoleSaysSo() throws Exception {
        rows = List.of();
        start("2.1", false);
        awaitHeld();

        assertTrue(output().contains("  held step's lookup finds no match"), output());
        send("end");
    }

    @Test
    void onBrowserlessTheTargetIsMarkedInTheFindableViewInstead() throws Exception {
        window = new FakeWindow();
        window.canSpotlight = false;
        rows = List.of(element("row “Alan Turing”"));
        start("2.1", false);
        awaitHeld();

        assertTrue(output().contains("  The held step's target is marked in the Findable View (describe)"), output());
        send("end");
    }

    // ---------------------------------------------------------------- the scenario's steps (#897)

    @Test
    void theStatusListsTheOriginalRunsStepsAndWhereTheReplayIsAndUpdatesAfterStep() throws Exception {
        window = new FakeWindow();
        replayOriginal = ScenarioStepsTest.FAILED;
        start("2.2", false);
        awaitHeld();

        String status = get("/status?token=" + token()).body().strip();
        assertEquals(List.of("1 ran", "2.1 ran", "2.2 held"), states(status));
        assertTrue(status.contains("{\"index\": \"2.2\", \"words\": \"click button “Save”\", \"kind\": \"action\", "
                + "\"state\": \"held\", \"taskIndex\": \"2\", \"task\": \"Edit Alan Turing's name\", "
                + "\"originalFailure\": \"Expected exactly one button “Save”, found none\"}"), status);
        assertTrue(status.endsWith("\"stepsKnown\": false, \"stepsNote\": \"" + ScenarioSteps.AFTER_FAILURE
                + "\", \"heldStep\": 3}"), status);

        send("step");
        status = get("/status?token=" + token()).body().strip();
        assertEquals(List.of("1 ran", "2.1 ran", "2.2 ran", "3 held"), states(status), "known once reached");
        assertTrue(status.startsWith("{\"held\": \"before Backend Step 3: backend: person is stored\""), status);
        assertTrue(status.endsWith("\"heldStep\": 4}"), status);
        send("end");
    }

    @Test
    void withoutAnEarlierRunTheStatusListsTheStepsRunSoFarAndSaysSo() throws Exception {
        window = new FakeWindow();
        start("2.1", false);
        awaitHeld();

        String status = get("/status?token=" + token()).body().strip();
        assertEquals(List.of("1 ran", "2.1 held"), states(status));
        assertTrue(status.endsWith("\"stepsKnown\": false, \"stepsNote\": \"" + ScenarioSteps.UNKNOWN
                + "\", \"heldStep\": 2}"), status);
        send("end");
    }

    @Test
    void theStatusNamesTheTestingToolAndBrowser() throws Exception {
        window = new FakeWindow();
        start("1", false);
        awaitHeld();
        replay.ranOn("Playwright", "chromium");

        assertEquals("{\"held\": \"before User Step 1: open PeopleView\", \"tool\": \"Playwright\", "
                + "\"browser\": \"chromium\"}", where(get("/status?token=" + token()).body().strip()));
        send("end");
    }

    @Test
    void anAiAgentGetsTheSameStepsWithTheStatusCommand() throws Exception {
        replayOriginal = ScenarioStepsTest.PASSED;
        start("2.1", false);
        awaitHeld();

        String steps = send("status");
        assertTrue(steps.startsWith("{\"held\": \"before User Step 2.1: click row “Alan Turing”\""), steps);
        assertEquals(List.of("1 ran", "2.1 held", "2.2 toCome", "3 toCome", "4 toCome"), states(steps));
        assertTrue(steps.endsWith("\"stepsKnown\": true, \"heldStep\": 2, \"stepCount\": 5}"), steps);
        assertTrue(replay.held(), "status leaves it held");
        send("end");
    }

    /** {@code "2.1 held"}: each row's index and state, in order. */
    private static List<String> states(String json) {
        Matcher m = Pattern.compile("\"index\": \"([^\"]+)\".*?\"state\": \"(\\w+)\"").matcher(json);
        List<String> states = new ArrayList<>();
        while (m.find()) {
            states.add(m.group(1) + " " + m.group(2));
        }
        return states;
    }

    // ---------------------------------------------------------------- Pick in browser (#903)

    /** The page as a pick sees it: a button, then the Last name field inside a form, which has no component. */
    private void pickablePage() {
        pickTargets = elements -> {
            elements.add(element("button Save"));
            elements.add(null);
            elements.add(element("text field Last name"));
            return new com.vaadin.testing.unified.internal.FindableView.Rows("Findable view of “/people”", List.of(
                    new com.vaadin.testing.unified.internal.FindableView.Row("button", "Save", "",
                            "page.find(UnifiedButton.class).withText(\"Save\")", 0, true, false),
                    new com.vaadin.testing.unified.internal.FindableView.Row("form layout", null, "", "not unique: 2 alike",
                            0, false, false),
                    new com.vaadin.testing.unified.internal.FindableView.Row("text field", "Last name", "value “Lovelace”",
                            "page.find(UnifiedTextField.class).withLabel(\"Last name\")", 1, true, false)),
                    List.of());
        };
    }

    private CompletableFuture<String> sendLater(String command) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return send(command);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        });
    }

    private void awaitCall(String prefix) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        while (window.calls.stream().noneMatch(c -> c.startsWith(prefix))) {
            if (System.nanoTime() > deadline) {
                throw new AssertionError("never called “" + prefix + "”: " + window.calls);
            }
            Thread.sleep(10);
        }
    }

    @Test
    void pickAnswersWithTheRowOfTheComponentThePersonClicks() throws Exception {
        window = new FakeWindow();
        window.canPick = true;
        pickablePage();
        start("1", false);
        awaitHeld();

        CompletableFuture<String> pick = sendLater("pick");
        awaitCall("start pick");
        assertTrue(window.calls.contains("start pick [button Save, null, text field Last name] [button “Save”, "
                + "form layout, text field “Last name”]"), window.calls.toString());
        assertFalse(pick.isDone(), "waits for the person's click");
        assertTrue(send("status").startsWith("{\"held\": \"before User Step 1"), "other commands are answered meanwhile");
        window.picked = 2;

        assertEquals("{\"picked\": {\"kind\": \"text field\", \"name\": \"Last name\", \"state\": \"value “Lovelace”\", "
                + "\"lookup\": \"page.find(UnifiedTextField.class).withLabel(\\\"Last name\\\")\", \"depth\": 1, "
                + "\"interactive\": true, \"held\": false}, \"row\": 2}", pick.get(10, TimeUnit.SECONDS));
        assertEquals("stop pick", window.calls.get(window.calls.size() - 1));
        assertTrue(replay.held(), "picking runs nothing");
        assertEquals(List.of(), List.copyOf(ran), "nothing ran");
        send("end");
    }

    @Test
    void escInThePageOrPickCancelStopsThePick() throws Exception {
        window = new FakeWindow();
        window.canPick = true;
        pickablePage();
        start("1", false);
        awaitHeld();

        CompletableFuture<String> escaped = sendLater("pick");
        awaitCall("start pick");
        window.picked = com.vaadin.testing.unified.spi.Pick.CANCELLED;
        assertEquals("{\"pick\": \"cancelled\"}", escaped.get(10, TimeUnit.SECONDS));

        window.picked = com.vaadin.testing.unified.spi.Pick.PICKING;
        window.calls.clear();
        CompletableFuture<String> pressedAgain = sendLater("pick");
        awaitCall("start pick");
        assertEquals("{\"pick\": \"cancelled\"}", send("pick cancel"));
        assertEquals("{\"pick\": \"cancelled\"}", pressedAgain.get(10, TimeUnit.SECONDS));
        assertTrue(window.calls.contains("stop pick"), window.calls.toString());
        assertEquals("{\"pick\": \"nothing to cancel\"}", send("pick cancel"));
        send("end");
    }

    @Test
    void aCommandThatActsStopsThePickBeforeItRuns() throws Exception {
        window = new FakeWindow();
        window.canPick = true;
        pickablePage();
        start("1", false);
        awaitHeld();

        CompletableFuture<String> pick = sendLater("pick");
        awaitCall("start pick");
        String stepped = send("step");

        assertEquals("{\"pick\": \"cancelled\"}", pick.get(10, TimeUnit.SECONDS));
        assertTrue(stepped.contains("\"ran\": \"1\", \"result\": \"passed\""), stepped);
        send("end");
    }

    @Test
    void theStatusOffersPickOnlyWhereThereIsABrowserToPickIn() throws Exception {
        window = new FakeWindow();
        window.canPick = true;
        start("1", false);
        awaitHeld();

        assertTrue(where(send("status")).contains("\"pick\": true"), send("status"));
        send("end");
    }

    @Test
    void onBrowserlessPickIsRefused() throws Exception {
        window = new FakeWindow();
        window.canOpen = false;
        start("1", false);
        awaitHeld();

        assertFalse(where(send("status")).contains("\"pick\""), send("status"));
        assertEquals("{\"error\": \"pick needs a browser to pick in: Browserless has none; use the Page now grid\"}",
                send("pick"));
        assertFalse(window.calls.stream().anyMatch(c -> c.startsWith("start pick")), window.calls.toString());
        send("end");
    }

    @Test
    void anAiAgentsReplayHasNoPick() throws Exception {
        start("1", false);
        awaitHeld();

        assertEquals("{\"error\": \"pick needs a person's window: this Replay has none "
                + "(vaadin.testing.replay.headless)\"}", send("pick"));
        send("end");
    }

    // ---------------------------------------------------------------- pairing (#905)

    /** A person's Replay, held before 2.1, with a browser whose hand actions are counted. */
    private void startPaired() throws Exception {
        window = new FakeWindow();
        window.canPick = true;
        start("2.1", false);
        awaitHeld();
    }

    @Test
    void thePersonDrivesTheirReplayAndTheAgentCanOnlyReadAndTalk() throws Exception {
        startPaired();

        String refused = sendAsAgent("step");
        assertTrue(refused.contains("\"error\": \"the person drives this Replay: step is theirs"), refused);
        assertTrue(refused.contains("\"driver\": \"person\""), refused);
        assertTrue(sendAsAgent("describe").contains("\"view\""));
        assertEquals("{\"noted\": 3}", sendAsAgent("note 'the dialog never opens'"));

        assertTrue(send("step").contains("\"result\": \"passed\""));
    }

    @Test
    void onlyThePersonHandsTheDriveToTheAgentAndTakesItBack() throws Exception {
        startPaired();

        assertTrue(sendAsAgent("drive").contains("only the person changes who drives"));
        assertEquals("{\"driver\": \"agent\"}", send("let-agent-drive"));
        assertTrue(replay.status().contains("\"driver\": \"agent\""), replay.status());

        assertTrue(send("step").contains("the AI Agent drives this Replay: press Drive to drive it yourself"));
        assertTrue(sendAsAgent("step").contains("\"result\": \"passed\""));

        assertEquals("{\"driver\": \"person\"}", send("drive"));
        assertTrue(sendAsAgent("step").contains("the person drives this Replay"));
    }

    @Test
    void theAgentHearsThePersonInItsNextAnswerOnly() throws Exception {
        startPaired();
        send("let-agent-drive");
        send("note 'look at the dialog first'");

        String first = sendAsAgent("status");
        assertTrue(first.contains("\"fromPerson\": [\"the AI Agent drives now: act as you see fit\", "
                + "\"note: look at the dialog first\"]"), first);
        assertFalse(sendAsAgent("status").contains("fromPerson"));
    }

    @Test
    void theAgentCanBeSetToDriveFirst() throws Exception {
        driver = "agent";
        startPaired();

        assertTrue(replay.status().contains("\"driver\": \"agent\""), replay.status());
        assertTrue(sendAsAgent("step").contains("\"result\": \"passed\""));
    }

    @Test
    void aHeadlessReplayIsTheAgentsWhateverItsCommandsSay() throws Exception {
        start("2.1", false);
        awaitHeld();

        assertTrue(send("step").contains("\"result\": \"passed\""));
        assertTrue(send("drive").contains("no person is in this Replay"));
    }

    @Test
    void thePageUsedByHandWhileHeldWarnsBothSidesOnceAndMarksTheStep() throws Exception {
        startPaired();
        window.hands.set(2);

        String person = send("status");
        assertTrue(person.contains("\"warning\": \"the page was used by hand before step 2.1: it may no longer be "
                + "the test's\""), person);
        assertFalse(send("status").contains("warning"));
        String agent = sendAsAgent("status");
        assertTrue(agent.contains("\"warning\""), agent);
        assertTrue(agent.contains("the page was used by hand before step 2.1"), agent);
        assertEquals(List.of("2.1"), replay.handActionsBefore());
        assertTrue(replay.status().contains("\"handActions\": [\"2.1\"]"), replay.status());
    }

    @Test
    void theConversationIsKeptForThePageAndSavedWithTheEvidence() throws Exception {
        startPaired();
        sendAsAgent("note 'app bug: Save reverts the name'");
        send("step");

        HttpRequest read = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port() + "/conversation?after=0"))
                .header(ConsoleEndpoint.TOKEN_HEADER, token()).GET().build();
        String conversation = client.send(read, HttpResponse.BodyHandlers.ofString()).body();
        assertTrue(conversation.startsWith("{\"driver\": \"person\", \"entries\": [{\"number\": 1"), conversation);
        assertTrue(conversation.contains("\"from\": \"agent\", \"kind\": \"note\", \"text\": \"app bug: Save "
                + "reverts the name\""), conversation);
        assertTrue(conversation.contains("\"from\": \"person\", \"kind\": \"command\", \"text\": \"step\", "
                + "\"answer\": {"), conversation);

        String saved = Files.readString(directory.resolve(Replay.CONVERSATION_JSON));
        assertTrue(saved.contains("app bug: Save reverts the name"), saved);
        assertTrue(replay.status().contains("\"said\": 2"), replay.status());
    }

    @Test
    void thePersonsCommandsFromTheServedReportAreKeptReadsTooAsThePersonsFromTheReport() throws Exception {
        startPaired();
        // as the Review Server sends the live panel's commands (#1068)
        HttpRequest find = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port() + "/command"))
                .header(ConsoleEndpoint.TOKEN_HEADER, token()).header(ConsoleEndpoint.FROM_HEADER, Pairing.VIA_REPORT)
                .POST(HttpRequest.BodyPublishers.ofString("describe")).build();
        assertTrue(client.send(find, HttpResponse.BodyHandlers.ofString()).body().contains("\"view\""));
        // the console page's own read is not kept: it has its own line for it
        send("describe");

        HttpRequest read = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port() + "/conversation?after=0"))
                .header(ConsoleEndpoint.TOKEN_HEADER, token()).GET().build();
        String conversation = client.send(read, HttpResponse.BodyHandlers.ofString()).body();
        assertTrue(conversation.contains("\"from\": \"person\", \"kind\": \"command\", \"text\": \"describe\", "
                + "\"via\": \"report\", \"answer\": {"), conversation);
        assertEquals(1, conversation.split("\"kind\": \"command\"").length - 1, conversation);
        // the AI Agent hears what the person did from the report
        String agent = sendAsAgent("status");
        assertTrue(agent.contains("\"fromPerson\": [\"ran describe\"]"), agent);
    }
}
