package com.vaadin.testing.unified.internal.steps;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.ViewportSize;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.internal.console.Replay;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

/**
 * The Unified Console's {@code run} and {@code simulate} (ADR 0026, #907), on a fake page held by a real Replay and
 * driven through its endpoint, as {@code UnifiedConsole.java} drives it: the held step's own code, its four checks,
 * an assertion evaluated, an edit run and recorded, Did you mean, and code it can't read.
 */
@Timeout(30)
class ConsoleRunSimulateTest {

    static final String NAME = "page.find(UnifiedTextField.class).withLabel(\"Name\")";
    static final String SAVE = "page.find(UnifiedButton.class).withText(\"Save\")";

    @TempDir
    Path directory;

    FakePage fake = new FakePage();
    final ByteArrayOutputStream output = new ByteArrayOutputStream();
    final HttpClient client = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY).build();
    Replay replay;
    CompletableFuture<Throwable> test;
    /** The value step 3 expects. */
    String expectedName = "Ada";

    @AfterEach
    void closeTheReplay() {
        if (replay != null) {
            replay.close();
        }
    }

    /**
     * <pre>
     * 1  type “Ada” into text field “Name”
     * 2  click button “Save”
     * 3  see text field “Name” with value “Ada” ({@link #expectedName})
     * 4  backend: person is stored
     * 5  open AuditView               (returns a value, has no code)
     * </pre>
     */
    private void scenario() {
        fake.page.find(UnifiedTextField.class).withLabel("Name").setValue("Ada");
        fake.page.find(UnifiedButton.class).withText("Save").click();
        assertThat(fake.page.find(UnifiedTextField.class).withLabel("Name")).hasValue(expectedName);
        fake.steps.backend("person is stored", null, () -> { });
        fake.steps.action(() -> Phrase.of("open AuditView", null), null, () -> "a value the test uses");
    }

    private void start(String target) throws Exception {
        fake.add("vaadin-text-field", "label", "Name", "value", "Alan").add("vaadin-button", "text", "Save");
        replay = new Replay(target, "EditPersonTest#renamesAPerson", directory, Duration.ofMinutes(15),
                new PrintStream(output, true, StandardCharsets.UTF_8));
        replay.page(fake.page);
        fake.steps.holds(replay);
        test = CompletableFuture.supplyAsync(() -> {
            Throwable failure = null;
            try {
                scenario();
            } catch (Throwable t) {
                failure = t;
            }
            fake.steps.holds(null);
            replay.testEnded(failure == null ? "passed" : "failed");
            return failure;
        }, r -> {
            // a thread of its own: a test that fails while held leaves it held, which a shared pool would wait for
            Thread thread = new Thread(r, "held test");
            thread.setDaemon(true);
            thread.start();
        });
        awaitHeld();
    }

    // ---------------------------------------------------------------- the held step's code

    @Test
    void theHeldStepsOwnCodeIsInTheStatusAnswer() throws Exception {
        start("2");

        assertEquals("{\"held\": \"before User Step 2: click button “Save”\", \"code\": \"" + json(SAVE)
                + ".click()\", \"target\": \"marked in the Findable View (describe)\", \"steps\": ",
                send("status").replaceFirst("\\[.*", ""), "where it is held, then the scenario's steps (#897)");
        assertTrue(output().contains("The held step's code: " + SAVE + ".click()"), output());

        String answer = send("step");
        assertTrue(answer.contains("\"heldBefore\": \"3\""), answer);
        assertTrue(answer.contains("\"code\": \"assertThat(" + json(NAME) + ").hasValue(\\\"Ada\\\")\""), answer);
    }

    // ---------------------------------------------------------------- simulate

    @Test
    void simulateOnAClickChecksItsTargetAndActsOnNothing() throws Exception {
        start("2");

        String answer = send("simulate");

        assertTrue(answer.startsWith("{\"simulated\": \"" + json(SAVE) + ".click()\", \"kind\": \"action\", "
                + "\"lookup\": {\"matches\": 1, \"found\": [\"button “Save”  " + json(SAVE) + "\"]}, \"checks\": ["
                + "{\"check\": \"found and unique\", \"result\": \"passed\"}, "
                + "{\"check\": \"visible\", \"result\": \"passed\"}, "
                + "{\"check\": \"enabled\", \"result\": \"passed\"}, "
                + "{\"check\": \"not covered\", \"result\": \"passed\", \"why\": \"Browserless has no layout: nothing "
                + "covers a component\"}], \"spotlighted\": false, \"spotlight\": \"skipped: Browserless has no page "
                + "to draw on\"}"), answer);
        // nothing was clicked, and nothing recorded: no step, so no View Change
        assertFalse(clicked(), fake.actions.toString());
        assertFalse(fake.lines().contains("click"), fake.lines());
        assertTrue(send("status").contains("before User Step 2"));
    }

    @Test
    void simulateNamesEachCheckThatFails() throws Exception {
        start("2");
        fake.components.get(1).put("enabled", "false");

        String answer = send("simulate");

        assertTrue(answer.contains("{\"check\": \"enabled\", \"result\": \"failed\", \"found\": \"disabled\"}"),
                answer);
        assertTrue(answer.contains("{\"check\": \"visible\", \"result\": \"passed\"}"), answer);
    }

    @Test
    void simulateInABrowserChecksWhatCoversTheTarget() throws Exception {
        fake = new FakePage(TestingTool.PLAYWRIGHT, ViewportSize.of(1280, 800));
        fake.subjectReach = "behind:the AppLayout drawer";
        start("2");

        String answer = send("simulate");

        assertTrue(answer.contains("{\"check\": \"not covered\", \"result\": \"failed\", \"found\": \"behind the "
                + "AppLayout drawer\"}"), answer);
        assertTrue(answer.contains("\"spotlight\": \"not shown: the Replay has no window to draw in\""), answer);
    }

    @Test
    void simulateOnAFailingAssertionAnswersExpectedAndActualAndStaysHeld() throws Exception {
        start("3");

        String answer = send("simulate assertThat(" + NAME + ").hasValue(\"Bob\")");

        assertEquals("{\"simulated\": \"assertThat(" + json(NAME) + ").hasValue(\\\"Bob\\\")\", \"kind\": "
                + "\"assertion\", \"lookup\": {\"matches\": 1, \"found\": [\"text field “Name” = “Ada”  "
                + json(NAME) + "\"]}, \"result\": \"failed\", \"expected\": \"text field “Name” to have value "
                + "“Bob”\", \"actual\": \"“Ada”\"}", answer);
        assertTrue(send("status").startsWith("{\"held\": \"before User Step 3"));
        // the held step's own assertion passes
        assertTrue(send("simulate").endsWith("\"result\": \"passed\"}"));
        assertFalse(fake.lines().contains("see text field"), fake.lines());
    }

    @Test
    void aBackendStepCantBeSimulated() throws Exception {
        start("4");

        assertEquals("{\"error\": \"a Backend Step can't be simulated: it runs as one unit\"}", send("simulate"));
        assertEquals("{\"error\": \"a Backend Step can't be simulated: it runs as one unit\"}",
                send("simulate " + SAVE + ".click()"));
        assertEquals("{\"error\": \"a Backend Step runs as one unit: its code can't be given; run or step runs it as "
                + "the test has it\"}", send("run " + SAVE + ".click()"));
    }

    // ---------------------------------------------------------------- run

    @Test
    void nothingRunsInPlaceOfAStepWithoutCode() throws Exception {
        start("5");

        assertEquals("{\"error\": \"the held step's code isn't code the console reads, so nothing can run in its "
                + "place; run or step runs it as the test has it\"}", send("run " + SAVE + ".click()"));
        assertTrue(send("run").startsWith("{\"ran\": \"5\", \"result\": \"passed\", \"ended\": \"passed\""));
        assertNull(test.get(10, TimeUnit.SECONDS));
    }

    @Test
    void runWithAnEditedExpectedValueThatPassesMovesOnAndIsRecordedEdited() throws Exception {
        expectedName = "Alan";
        start("3");

        String edited = "assertThat(" + NAME + ").hasValue(\"Ada\")";
        String answer = send("run " + edited);

        assertTrue(answer.startsWith("{\"ran\": \"3\", \"result\": \"passed\", \"edited\": \"" + json(edited)
                + "\", \"heldBefore\": \"4\""), answer);
        // the console page's sidebar tags it (#899)
        String status = send("status");
        assertTrue(status.contains("\"index\": \"3\", \"words\": \"see text field “Name” with value “Alan”\", "
                + "\"kind\": \"assertion\", \"state\": \"ran\", \"edited\": true}"), status);
        assertEquals(1, status.split("\"edited\": true").length - 1, status);
        send("resume");
        assertNull(test.get(10, TimeUnit.SECONDS));
        String json = new UserStepsReport("demo.FakeTest", "test", "test", "browserless", "passed", null, fake.steps)
                .json();
        assertTrue(json.contains("\"text\": \"see text field “Name” with value “Ada”\""), json);
        assertTrue(json.contains("\"edited\": \"" + json(edited) + "\""), json);
        assertEquals(1, json.split("\"edited\"").length - 1, json);
    }

    @Test
    void anEditAfterAFailureThatPassesMovesOnMarkedEditedAndRetried() throws Exception {
        expectedName = "Bob";
        start("3");
        assertTrue(send("step").contains("\"heldBefore\": \"3\", \"held\": true"));

        String edited = "assertThat(" + NAME + ").hasValue(\"Ada\")";
        String answer = send("run " + edited);

        assertTrue(answer.startsWith("{\"ran\": \"3\", \"result\": \"passed\", \"edited\": \"" + json(edited)
                + "\", \"retried\": true, \"note\": "), answer);
        assertTrue(answer.contains("\"heldBefore\": \"4\""), answer);
        send("resume");
        assertNull(test.get(10, TimeUnit.SECONDS));
        String json = userSteps("passed");
        assertEquals(1, json.split("\"text\": \"see text field").length - 1, json);
        assertTrue(json.contains("\"edited\": \"" + json(edited) + "\""), json);
        assertTrue(json.contains("\"retried\": true"), json);
        assertFalse(json.contains("\"status\": \"failed\""), json);
    }

    @Test
    void anEditThatFailsStaysHeldBeforeTheSameStep() throws Exception {
        start("3");

        String edited = "assertThat(" + NAME + ").hasValue(\"Zed\")";
        String answer = send("run " + edited);

        assertTrue(answer.startsWith("{\"ran\": \"3\", \"result\": \"failed\", \"edited\": \"" + json(edited)
                + "\", \"failure\": \"UnifiedAssertionError: "), answer);
        assertTrue(answer.contains("\"heldBefore\": \"3\", \"held\": true"), answer);
        assertTrue(answer.contains("\"code\": \"assertThat(" + json(NAME) + ").hasValue(\\\"Ada\\\")\""),
                "the held step's own code again: " + answer);
        // the test's own assertion passes: run goes on with it
        assertTrue(send("run").startsWith("{\"ran\": \"3\", \"result\": \"passed\", \"retried\": true"));
        send("resume");
        assertNull(test.get(10, TimeUnit.SECONDS));
        String json = userSteps("passed");
        assertEquals(1, json.split("\"text\": \"see text field").length - 1, json);
        assertFalse(json.contains("\"edited\""), "the step that passed is the test's own: " + json);
    }

    private String userSteps(String status) {
        return new UserStepsReport("demo.FakeTest", "test", "test", "browserless", status, null, fake.steps).json();
    }

    @Test
    void runWithoutCodeOrWithTheStepsOwnRunsItAsTheTestHasIt() throws Exception {
        start("2");

        String answer = send("run " + SAVE + "  .click() ;");

        assertTrue(answer.startsWith("{\"ran\": \"2\", \"result\": \"passed\", \"heldBefore\": \"3\""), answer);
        assertTrue(clicked(), fake.actions.toString());
        assertTrue(send("run").startsWith("{\"ran\": \"3\", \"result\": \"passed\", \"heldBefore\": \"4\""));
        send("resume");
        assertNull(test.get(10, TimeUnit.SECONDS));
        String json = new UserStepsReport("demo.FakeTest", "test", "test", "browserless", "passed", null, fake.steps)
                .json();
        assertFalse(json.contains("\"edited\""), json);
    }

    @Test
    void anEditedActionRunsInTheStepsPlace() throws Exception {
        fake.add("vaadin-button", "text", "Cancel");
        start("2");

        String answer = send("run page.find(UnifiedButton.class).withText(\"Cancel\").click()");

        assertTrue(answer.startsWith("{\"ran\": \"2\", \"result\": \"passed\", \"edited\": "), answer);
        send("resume");
        assertNull(test.get(10, TimeUnit.SECONDS));
        assertTrue(fake.lines().contains("click button “Cancel”"), fake.lines());
        assertFalse(fake.lines().contains("click button “Save”"), fake.lines());
    }

    // ---------------------------------------------------------------- lookups and code it can't read

    @Test
    void aMisspeltLabelAnswersDidYouMean() throws Exception {
        start("2");

        String answer = send("simulate page.find(UnifiedButton.class).withText(\"Sav\").click()");

        assertTrue(answer.contains("\"lookup\": {\"matches\": 0, \"didYouMean\": [\"" + json(SAVE) + "\"]}"), answer);
        assertTrue(answer.contains("{\"check\": \"found and unique\", \"result\": \"failed\", \"found\": \"found none\"}"),
                answer);
        // a candidate is offered, never run in the code's place
        assertTrue(send("status").contains("before User Step 2"));
    }

    @Test
    void findTakesAStepsCodeAndAnswersForItsLookup() throws Exception {
        start("2");

        // the console page's live Found line under the held step's code (#899)
        String found = "{\"matches\": 1, \"found\": [\"button “Save”  " + json(SAVE) + "\"]}";
        assertEquals(found, send("find " + SAVE + ".click()"));
        assertEquals(found, send("find " + SAVE));
        assertEquals("{\"matches\": 1, \"found\": [\"text field “Name” = “Ada”  " + json(NAME) + "\"]}",
                send("find assertThat(" + NAME + ").hasValue(\"Ada\")"));
        assertTrue(send("find page.find(UnifiedButton.class).withText(\"Sav\").click()")
                .startsWith("{\"matches\": 0, \"didYouMean\": [\"" + json(SAVE) + "\"]"));
        // nothing was clicked
        assertFalse(clicked(), fake.actions.toString());
        // code it can't read: the lookup's own answer
        assertTrue(send("find page.find(UnifiedButton.class).withText(").startsWith("{\"error\""));
    }

    @Test
    void severalMatchesAreEachListed() throws Exception {
        fake.add("vaadin-button", "text", "Save");
        start("2");

        String answer = send("simulate page.find(UnifiedButton.class).click()");

        assertTrue(answer.contains("\"lookup\": {\"matches\": 2"), answer);
        assertTrue(answer.contains("{\"check\": \"found and unique\", \"result\": \"failed\", \"found\": \"found 2\"}"),
                answer);
    }

    @Test
    void codeItCantReadIsAnsweredAndTheReplayStaysHeld() throws Exception {
        start("2");

        assertEquals("{\"error\": \"can't read this code at character 1, “saveButton.click()”: only lookups on page "
                + "can be run here; “saveButton” is a variable of the test\"}", send("run saveButton.click()"));
        assertEquals("{\"error\": \"can't read this code at character 1, “System.exit(1)”: only lookups on page can "
                + "be run here; “System” is a variable of the test\"}", send("simulate System.exit(1)"));
        String answer = send("run " + SAVE + ".clik()");
        assertTrue(answer.startsWith("{\"error\": \"can't run this code: UnifiedButton has no action clik (did you mean "
                + "click?); its actions: "), answer);
        assertTrue(send("run " + NAME + ".getValue()").startsWith("{\"error\": \"can't run this code: getValue(..) of "
                + "UnifiedTextField reads a value"));
        assertEquals("{\"error\": \"can't run this code: a lookup alone runs nothing; add an action, such as .click(), "
                + "or simulate it\"}", send("run " + SAVE));
        assertTrue(send("simulate assertThat(" + NAME + ").hasValue(\"a\").isValid()")
                .contains("one assertion at a time"));

        assertTrue(send("status").startsWith("{\"held\": \"before User Step 2"));
        assertFalse(clicked(), fake.actions.toString());
    }

    // ---------------------------------------------------------------- the console

    private void awaitHeld() throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
        while (!(replay.held() && Files.exists(directory.resolve("console.json")))) {
            if (System.nanoTime() > deadline || test.isDone()) {
                throw new AssertionError("not held; output:\n" + output() + (test.isDone() ? test.get() : ""));
            }
            Thread.sleep(10);
        }
    }

    private String send(String command) throws Exception {
        String json = Files.readString(directory.resolve("console.json"));
        Matcher port = Pattern.compile("\"port\": (\\d+)").matcher(json);
        Matcher token = Pattern.compile("\"token\": \"([0-9a-f]+)\"").matcher(json);
        assertTrue(port.find() && token.find(), json);
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port.group(1) + "/command"))
                .header("X-Replay-Token", token.group(1)).POST(HttpRequest.BodyPublishers.ofString(command)).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString()).body().strip();
    }

    private boolean clicked() {
        return fake.actions.stream().anyMatch(a -> a.startsWith("click"));
    }

    private String output() {
        return output.toString(StandardCharsets.UTF_8);
    }

    /** Java code as a JSON string has it. */
    private static String json(String code) {
        return code.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
