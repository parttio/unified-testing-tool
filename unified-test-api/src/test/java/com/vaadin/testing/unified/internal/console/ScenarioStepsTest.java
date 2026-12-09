package com.vaadin.testing.unified.internal.console;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** The scenario's step list the Unified Console shows (#897): the original run's steps, and where the Replay is. */
class ScenarioStepsTest {

    /**
     * The original run, which passed: a User Task “Edit Alan Turing's name”, then a Backend Step with a User Step
     * inside, an Escape Hatch gap and a check.
     */
    static final String PASSED = """
            {"schemaVersion": 1, "testClass": "demo.EditPersonTest", "testMethod": "renamesAPerson",
             "status": "passed",
             "steps": [
               {"type": "step", "index": "1", "number": 1, "text": "open PeopleView", "verb": "open"},
               {"type": "group", "index": "2", "name": "Edit Alan Turing's name", "steps": [
                 {"type": "step", "index": "2.1", "number": 2, "text": "click row “Alan Turing”", "verb": "click"},
                 {"type": "step", "index": "2.2", "number": 3, "text": "click button “Save”", "verb": "click"}
               ]},
               {"type": "backend", "index": "3", "name": "person is stored", "text": "backend: person is stored",
                "steps": [{"type": "step", "index": "3.1", "number": 4, "text": "open AuditView", "verb": "open"}]},
               {"type": "gap", "text": "3 calls outside the Unified API", "reason": "Escape Hatch", "count": 3},
               {"type": "step", "index": "4", "number": 5, "text": "see notification “Saved”", "verb": "see"}
             ]}
            """;

    /** The original run, which failed at step 2.2: it recorded nothing after it. */
    static final String FAILED = """
            {"schemaVersion": 1, "testClass": "demo.EditPersonTest", "testMethod": "renamesAPerson",
             "status": "failed",
             "failure": {"type": "com.vaadin.testing.unified.UnifiedAssertionError",
                         "message": "The user renames a person\\nExpected exactly one button “Save”, found none",
                         "stepIndex": "2.2", "stepNumber": 3,
                         "expected": "exactly one button “Save”", "found": "none"},
             "steps": [
               {"type": "step", "index": "1", "number": 1, "text": "open PeopleView", "verb": "open"},
               {"type": "group", "index": "2", "name": "Edit Alan Turing's name", "steps": [
                 {"type": "step", "index": "2.1", "number": 2, "text": "click row “Alan Turing”", "verb": "click"},
                 {"type": "step", "index": "2.2", "number": 3, "text": "click button “Save”", "verb": "click",
                  "status": "failed"}
               ]}
             ]}
            """;

    @Test
    void beforeTheReplayRunsEveryStepOfTheOriginalRunIsStillToCome() {
        ScenarioSteps steps = ScenarioSteps.of(PASSED);

        assertEquals("{\"steps\": ["
                + "{\"index\": \"1\", \"words\": \"open PeopleView\", \"kind\": \"action\", \"state\": \"toCome\"}, "
                + "{\"index\": \"2.1\", \"words\": \"click row “Alan Turing”\", \"kind\": \"action\", \"state\": \"toCome\", "
                + "\"taskIndex\": \"2\", \"task\": \"Edit Alan Turing's name\"}, "
                + "{\"index\": \"2.2\", \"words\": \"click button “Save”\", \"kind\": \"action\", \"state\": \"toCome\", "
                + "\"taskIndex\": \"2\", \"task\": \"Edit Alan Turing's name\"}, "
                + "{\"index\": \"3\", \"words\": \"person is stored\", \"kind\": \"backend\", \"state\": \"toCome\"}, "
                + "{\"index\": \"4\", \"words\": \"see notification “Saved”\", \"kind\": \"assertion\", \"state\": \"toCome\"}], "
                + "\"stepsKnown\": true, \"stepCount\": 5}", steps.json().toString());
    }

    @Test
    void stepsThatRanAreRanTheHeldOneIsHeldAndTheRestAreToCome() {
        ScenarioSteps steps = ScenarioSteps.of(PASSED);
        steps.before("1", "open PeopleView", false, null, null);
        steps.before("2.1", "click row “Alan Turing”", false, "2", "Edit Alan Turing's name");
        steps.held("2.1");

        assertEquals(java.util.List.of("1 ran", "2.1 held", "2.2 toCome", "3 toCome", "4 toCome"), states(steps));
        assertEquals(2, steps.heldStep());
        assertEquals(", \"heldStep\": 2, \"stepCount\": 5}", tail(steps.json().toString(), ", \"heldStep\""));
    }

    @Test
    void aStepThatRanWithAViewKeptAfterItSaysSoForTheSnapshot() {
        ScenarioSteps steps = ScenarioSteps.of(PASSED);
        steps.before("1", "open PeopleView", false, null, null);
        steps.before("2.1", "click row “Alan Turing”", false, "2", "Edit Alan Turing's name");
        steps.before("2.2", "click button “Save”", false, "2", "Edit Alan Turing's name");
        steps.before("3", "backend: person is stored", true, null, null);
        steps.before("4", "see notification “Saved”", false, null, null);
        steps.held("4");

        // 2.1 ran but its view couldn't be read; the held step has one from an earlier attempt, and isn't offered
        String json = steps.json(java.util.Set.of("1", "2.2", "3", "4")::contains).toString();
        assertEquals(true, json.contains("{\"index\": \"1\", \"words\": \"open PeopleView\", \"kind\": \"action\", "
                + "\"state\": \"ran\", \"view\": true}"), json);
        assertEquals(true, json.contains("\"state\": \"ran\", \"taskIndex\": \"2\", \"task\": \"Edit Alan Turing's name\"}, "
                + "{\"index\": \"2.2\""), json);
        assertEquals(true, json.contains("\"index\": \"2.2\", \"words\": \"click button “Save”\", \"kind\": \"action\", "
                + "\"state\": \"ran\", \"view\": true, \"taskIndex\""), json);
        // a Backend Step runs as one unit: no view of its own
        assertEquals(true, json.contains("{\"index\": \"3\", \"words\": \"person is stored\", \"kind\": \"backend\", "
                + "\"state\": \"ran\"}"), json);
        assertEquals(true, json.contains("\"kind\": \"assertion\", \"state\": \"held\"}"), json);
    }

    @Test
    void aStepThatFailedInTheReplayIsFailed() {
        ScenarioSteps steps = ScenarioSteps.of(PASSED);
        steps.before("1", "open PeopleView", false, null, null);
        steps.before("2.1", "click row “Alan Turing”", false, "2", "Edit Alan Turing's name");
        steps.before("2.2", "click button “Save”", false, "2", "Edit Alan Turing's name");
        steps.failed("2.2");
        steps.held(null);

        assertEquals(java.util.List.of("1 ran", "2.1 ran", "2.2 failed", "3 toCome", "4 toCome"), states(steps));
    }

    @Test
    void theStepTheOriginalRunFailedAtIsMarkedAndTheStepsAfterItAreUnknown() {
        ScenarioSteps steps = ScenarioSteps.of(FAILED);
        steps.before("1", "open PeopleView", false, null, null);
        steps.held("1");

        assertEquals("{\"steps\": ["
                + "{\"index\": \"1\", \"words\": \"open PeopleView\", \"kind\": \"action\", \"state\": \"held\"}, "
                + "{\"index\": \"2.1\", \"words\": \"click row “Alan Turing”\", \"kind\": \"action\", \"state\": \"toCome\", "
                + "\"taskIndex\": \"2\", \"task\": \"Edit Alan Turing's name\"}, "
                + "{\"index\": \"2.2\", \"words\": \"click button “Save”\", \"kind\": \"action\", \"state\": \"toCome\", "
                + "\"taskIndex\": \"2\", \"task\": \"Edit Alan Turing's name\", "
                + "\"originalFailure\": \"Expected exactly one button “Save”, found none\"}], "
                + "\"stepsKnown\": false, \"stepsNote\": \"" + ScenarioSteps.AFTER_FAILURE + "\", \"heldStep\": 1}",
                steps.json().toString());
    }

    /**
     * The steps after the original run's failure are another run's that passed, each saying whose: they may not be
     * the ones the Replay runs, whose own words replace them as it reaches them (#922).
     */
    @Test
    void theStepsAfterTheOriginalFailureAreTakenFromAnotherRunThatPassed() {
        ScenarioSteps steps = ScenarioSteps.of(FAILED, PASSED, "the Browserless run");
        steps.before("1", "open PeopleView", false, null, null);
        steps.held("1");

        assertEquals("{\"steps\": ["
                + "{\"index\": \"1\", \"words\": \"open PeopleView\", \"kind\": \"action\", \"state\": \"held\"}, "
                + "{\"index\": \"2.1\", \"words\": \"click row “Alan Turing”\", \"kind\": \"action\", \"state\": \"toCome\", "
                + "\"taskIndex\": \"2\", \"task\": \"Edit Alan Turing's name\"}, "
                + "{\"index\": \"2.2\", \"words\": \"click button “Save”\", \"kind\": \"action\", \"state\": \"toCome\", "
                + "\"taskIndex\": \"2\", \"task\": \"Edit Alan Turing's name\", "
                + "\"originalFailure\": \"Expected exactly one button “Save”, found none\"}, "
                + "{\"index\": \"3\", \"words\": \"person is stored\", \"kind\": \"backend\", \"state\": \"toCome\", "
                + "\"from\": \"the Browserless run\"}, "
                + "{\"index\": \"4\", \"words\": \"see notification “Saved”\", \"kind\": \"assertion\", "
                + "\"state\": \"toCome\", \"from\": \"the Browserless run\"}], "
                + "\"stepsKnown\": false, \"stepsNote\": \"" + ScenarioSteps.borrowed("the Browserless run")
                + "\", \"heldStep\": 1}", steps.json().toString());

        steps.before("2.1", "click row “Alan Turing”", false, "2", "Edit Alan Turing's name");
        steps.before("2.2", "click button “Save”", false, "2", "Edit Alan Turing's name");
        steps.before("3", "backend: person is saved", true, null, null);
        steps.held("3");
        String json = steps.json().toString();
        assertTrue(json.contains("{\"index\": \"3\", \"words\": \"person is saved\", \"kind\": \"backend\", "
                + "\"state\": \"held\"}"), json);
        assertTrue(json.contains("\"index\": \"4\", \"words\": \"see notification “Saved”\", \"kind\": \"assertion\", "
                + "\"state\": \"toCome\", \"from\": \"the Browserless run\""), json);
    }

    @Test
    void anotherRunThatFailedTooTellsNothing() {
        ScenarioSteps steps = ScenarioSteps.of(FAILED, FAILED, "the Base Run");

        assertEquals(java.util.List.of("1 toCome", "2.1 toCome", "2.2 toCome"), states(steps));
        assertTrue(steps.json().toString().contains(ScenarioSteps.AFTER_FAILURE), steps.json().toString());
    }

    @Test
    void stepsAfterTheOriginalFailureAreListedOnceTheReplayReachesThem() {
        ScenarioSteps steps = ScenarioSteps.of(FAILED);
        steps.before("1", "open PeopleView", false, null, null);
        steps.before("2.1", "click row “Alan Turing”", false, "2", "Edit Alan Turing's name");
        steps.before("2.2", "click button “Save”", false, "2", "Edit Alan Turing's name");
        steps.before("3", "backend: person is stored", true, null, null);
        steps.held("3");

        assertEquals(java.util.List.of("1 ran", "2.1 ran", "2.2 ran", "3 held"), states(steps));
    }

    @Test
    void aStepThatFailedAndIsHeldBeforeAgainIsHeld() {
        ScenarioSteps steps = ScenarioSteps.of(PASSED);
        steps.before("1", "open PeopleView", false, null, null);
        steps.failed("1");
        steps.before("1", "open PeopleView", false, null, null);
        steps.held("1");

        assertEquals(java.util.List.of("1 held", "2.1 toCome", "2.2 toCome", "3 toCome", "4 toCome"), states(steps));
    }

    @Test
    void aFailureInsideABackendStepMarksTheBackendStep() {
        String failed = FAILED.strip().replace("\"stepIndex\": \"2.2\"", "\"stepIndex\": \"3.1\"");
        String failedInside = failed.substring(0, failed.length() - 2) + ", {\"type\": \"backend\", \"index\": \"3\", "
                + "\"name\": \"person is stored\", \"steps\": [{\"type\": \"step\", \"index\": \"3.1\", "
                + "\"text\": \"open AuditView\"}]}]}";

        String json = ScenarioSteps.of(failedInside).json().toString();

        assertEquals("{\"index\": \"3\", \"words\": \"person is stored\", \"kind\": \"backend\", \"state\": \"toCome\", "
                + "\"originalFailure\": \"Expected exactly one button “Save”, found none\"}",
                between(json, "{\"index\": \"3\"", "}"));
    }

    @Test
    void aFailureThatIsNoUnifiedFailureIsNamedByItsTypeAndFirstLine() {
        String plain = FAILED.replace("com.vaadin.testing.unified.UnifiedAssertionError", "java.lang.IllegalStateException")
                .replace("\"expected\": \"exactly one button “Save”\", \"found\": \"none\"", "\"x\": 1")
                .replace("The user renames a person\\n", "");

        String json = ScenarioSteps.of(plain).json().toString();

        assertEquals("\"originalFailure\": \"IllegalStateException: Expected exactly one button “Save”, found none\"}",
                between(json, "\"originalFailure\"", "}"));
    }

    @Test
    void withoutAnEarlierRunOnlyTheStepsRunSoFarAreKnownAndItSaysSo() {
        ScenarioSteps steps = ScenarioSteps.of(null);
        steps.before("1", "open PeopleView", false, null, null);
        steps.before("2", "backend: person is stored", true, null, null);
        steps.before("3", "see notification “Saved”", false, null, null);
        steps.held("3");

        assertEquals("{\"steps\": ["
                + "{\"index\": \"1\", \"words\": \"open PeopleView\", \"kind\": \"action\", \"state\": \"ran\"}, "
                + "{\"index\": \"2\", \"words\": \"person is stored\", \"kind\": \"backend\", \"state\": \"ran\"}, "
                + "{\"index\": \"3\", \"words\": \"see notification “Saved”\", \"kind\": \"assertion\", \"state\": \"held\"}], "
                + "\"stepsKnown\": false, \"stepsNote\": \"" + ScenarioSteps.UNKNOWN + "\", \"heldStep\": 3}",
                steps.json().toString());
    }

    @Test
    void aStepTheOriginalRunDidntHaveIsAddedWhereItsIndexPutsIt() {
        ScenarioSteps steps = ScenarioSteps.of(PASSED);
        steps.before("1", "open PeopleView", false, null, null);
        steps.before("2.1", "click row “Alan Turing”", false, "2", "Edit Alan Turing's name");
        steps.before("2.2", "click button “Save”", false, "2", "Edit Alan Turing's name");
        steps.before("2.3", "click button “Close”", false, "2", "Edit Alan Turing's name");
        steps.held("2.3");

        assertEquals(java.util.List.of("1 ran", "2.1 ran", "2.2 ran", "2.3 held", "3 toCome", "4 toCome"),
                states(steps));
        assertEquals(4, steps.heldStep());
    }

    @Test
    void theWordsOfAStepThatRanAreTheReplaysOwn() {
        ScenarioSteps steps = ScenarioSteps.of(PASSED);
        steps.before("1", "open PersonView", false, null, null);
        steps.held("1");

        assertEquals("{\"index\": \"1\", \"words\": \"open PersonView\", \"kind\": \"action\", \"state\": \"held\"}",
                between(steps.json().toString(), "{\"index\": \"1\"", "}"));
    }

    @Test
    void aStepRunAgainAfterItFailedIsRetriedAndEditedWhenOtherCodeRanInItsPlace() {
        ScenarioSteps steps = ScenarioSteps.of(PASSED);
        steps.before("1", "open PeopleView", false, null, null);
        steps.failed("1");
        steps.before("1", "open PeopleView", false, null, null);
        steps.held("1");
        steps.retried("1");
        steps.edited("1");
        steps.held(null);

        assertEquals("{\"index\": \"1\", \"words\": \"open PeopleView\", \"kind\": \"action\", \"state\": \"ran\", "
                + "\"marks\": [\"edited\", \"retried\"]}", between(steps.json().toString(), "{\"index\": \"1\"", "}"));
    }

    @Test
    void aRetryWithTheStepsOwnCodeTakesTheEditedAttemptsPlace() {
        ScenarioSteps steps = ScenarioSteps.of(PASSED);
        steps.before("1", "open PeopleView", false, null, null);
        steps.edited("1");
        steps.failed("1");
        steps.before("1", "open PeopleView", false, null, null);
        steps.retried("1");

        assertEquals(java.util.List.of("retried"), marks(steps, "1"));
    }

    @Test
    void aBypassedStepIsBypassedAndKeepsTheMarksOfItsFailedAttempt() {
        ScenarioSteps steps = ScenarioSteps.of(PASSED);
        steps.before("1", "open PeopleView", false, null, null);
        steps.failed("1");
        steps.before("1", "open PeopleView", false, null, null);
        steps.retried("1");
        steps.edited("1");
        steps.failed("1");
        steps.before("1", "open PeopleView", false, null, null);
        steps.bypassed("1");

        assertEquals(java.util.List.of("edited", "retried", "bypassed"), marks(steps, "1"));
        assertEquals(java.util.List.of(), marks(steps, "2.1"), "a step with no mark has none");
    }

    @Test
    void indexesAreOrderedByTheirNumbersNotAsText() {
        ScenarioSteps steps = ScenarioSteps.of(null);
        for (int i = 1; i <= 10; i++) {
            steps.before(String.valueOf(i), "step " + i, false, null, null);
        }
        steps.before("2.10", "step 2.10", false, null, null);
        steps.before("2.9", "step 2.9", false, null, null);

        assertEquals(java.util.List.of("1", "2", "2.9", "2.10", "3", "4", "5", "6", "7", "8", "9", "10"),
                states(steps).stream().map(s -> s.substring(0, s.indexOf(' '))).toList());
    }

    @Test
    void anUnreadableOriginalRunCountsAsNone() {
        assertEquals("{\"steps\": [], \"stepsKnown\": false, \"stepsNote\": \"" + ScenarioSteps.UNKNOWN + "\"}",
                ScenarioSteps.of("not json").json().toString());
    }

    /** The row's {@code marks}; empty when it has none. */
    private static java.util.List<String> marks(ScenarioSteps steps, String index) {
        String json = steps.json().toString();
        String row = between(json, "{\"index\": \"" + index + "\"", "}");
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"marks\": \\[([^\\]]*)]").matcher(row);
        if (!m.find()) {
            return java.util.List.of();
        }
        return java.util.Arrays.stream(m.group(1).split(", ")).map(w -> w.replace("\"", "")).toList();
    }

    private static java.util.List<String> states(ScenarioSteps steps) {
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("\"index\": \"([^\"]+)\".*?\"state\": \"(\\w+)\"").matcher(steps.json().toString());
        java.util.List<String> states = new java.util.ArrayList<>();
        while (m.find()) {
            states.add(m.group(1) + " " + m.group(2));
        }
        return states;
    }

    private static String tail(String text, String from) {
        return text.substring(text.indexOf(from));
    }

    private static String between(String text, String from, String to) {
        int start = text.indexOf(from);
        return text.substring(start, text.indexOf(to, start) + to.length());
    }
}
