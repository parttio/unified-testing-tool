package com.vaadin.testing.unified.internal.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.internal.logs.ServerLogs;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * A Replay a person took over (ADR 0026, #937): what is logged afterwards is the exploration's, in moments, and the
 * Replay's {@code user-steps.json}, {@code user-steps.txt}, {@code report.html} and verdict say so.
 */
class TakenOverTest {

    private static final Logger SERVICE = LoggerFactory.getLogger("demo.PersonService");

    @TempDir
    Path directory;

    private final FakePage fake = new FakePage()
            .add("vaadin-text-field", "label", "Name")
            .add("vaadin-button", "text", "Save");

    private UserStepsReport report() {
        fake.steps.finish();
        // ended by the person's end, as a Replay ends a test
        return new UserStepsReport("demo.EditPersonTest", "editsAPerson", "Edits", "playwright", "failed", new Ended(),
                fake.steps);
    }

    /** How a Replay ends the test it holds. */
    private static final class Ended extends RuntimeException implements StepRecorder.ReplayEnded {
        Ended() {
            super("Replay ended: ended by the end command");
        }
    }

    /** The scenario's first step ran, then a person took the Replay over before step 2 and explored. */
    private void explore() {
        fake.steps.viewDiffs(ViewDiff.viewer(fake.page.run()));
        fake.steps.snapshotsInto(directory.resolve(StepRecorder.SNAPSHOT_DIR));
        fake.steps.replayEvidence(new StepRecorder.ReplayEvidence(List.of(), Map.of()));
        try (ServerLogs.Listening listening = ServerLogs.start(fake.steps, ServerLogs.Level.WARN)) {
            fake.page.navigate(UserStepWordingTest.PeopleView.class);
            SERVICE.warn("Cache miss");                                    // the step's own late effect
            fake.steps.takenOver("2");

            // the person clicks around by hand: a button appears, the server and the browser complain
            fake.add("vaadin-button", "text", "Delete");
            SERVICE.error("Could not delete Alan");
            fake.console.add("TypeError: row is undefined");
            assertTrue(fake.steps.explored(3, true));
            assertFalse(fake.steps.explored(0, true), "nothing happened since the last moment");

            SERVICE.warn("Session about to expire");                       // no hand action: the Replay ends
            assertTrue(fake.steps.explored(0, false));
        }
    }

    @Test
    void whatIsLoggedAfterTheTakeOverGoesToItsMomentsNotToTheStepThatRanLast() throws Exception {
        explore();

        List<StepRecorder.Moment> moments = fake.steps.moments();
        assertEquals(2, moments.size());
        StepRecorder.Moment first = moments.get(0);
        assertEquals(3, first.handActions());
        assertEquals("steps/taken-over-1.png", first.screenshot());
        assertTrue(first.changes().stream().anyMatch(c -> c.contains("Delete")), first.changes().toString());
        assertEquals(List.of("server ERROR PersonService: Could not delete Alan", "console ERROR: TypeError: row is undefined"),
                first.logs().stream().map(StepRecorder.LogLine::text).toList());
        StepRecorder.Moment last = moments.get(1);
        assertEquals(0, last.handActions());
        assertNull(last.screenshot(), "the Replay ended without the page");
        assertNull(last.changes());
        assertEquals(List.of("server WARN PersonService: Session about to expire"),
                last.logs().stream().map(StepRecorder.LogLine::text).toList());

        JsonNode json = new ObjectMapper().readTree(report().json());
        assertEquals(List.of("server WARN PersonService: Cache miss"),
                json.get("steps").get(0).get("logs").valueStream().map(l -> l.get("text").asString()).toList(),
                "the step keeps only what was logged before the take-over");
        JsonNode taken = json.get("replayEvidence").get("takenOver");
        assertEquals("2", taken.get("before").asString());
        assertEquals(3, taken.get("moments").get(0).get("handActions").asInt());
        assertEquals("steps/taken-over-1.png", taken.get("moments").get(0).get("screenshot").asString());
        assertTrue(taken.get("moments").get(0).get("changes").size() > 0);
        assertEquals("Could not delete Alan",
                taken.get("moments").get(0).get("logs").get(0).get("message").asString());
        assertFalse(taken.get("moments").get(1).has("changes"));
    }

    @Test
    void userStepsTxtListsTheMomentsAfterTheSteps() {
        explore();

        List<String> lines = report().text().lines().skip(1)
                .map(l -> l.replaceFirst("\\d\\d:\\d\\d:\\d\\d", "hh:mm:ss")).toList();
        assertEquals(List.of(
                "   1  open People",
                "      ⚠ server WARN PersonService: Cache miss",
                "   " + UserStepsReport.TAKEN_OVER_MARK + " taken over before step 2, explored by hand: 2 moments",
                "      hh:mm:ss · 3 hand actions",
                "         + button “Delete”",
                "         ⚠ server ERROR PersonService: Could not delete Alan",
                "         ⚠ console ERROR: TypeError: row is undefined",
                "      hh:mm:ss · no hand action",
                "         ⚠ server WARN PersonService: Session about to expire",
                "   ✘ Ended: Replay ended: ended by the end command"), lines.subList(0, lines.size() - 1));
    }

    @Test
    void theReplaysVerdictIsTakenOverAndItsReportListsTheMoments() {
        explore();
        ScenarioResult replay = ScenarioResult.parse(report().json(), "replay/EditPersonTest.editsAPerson/");

        ReplayReport report = ReplayReport.of(replay, ReplayReport.Origin.unknown(), "2", "visible",
                new ReplayReport.Held("2", false, "click button “Save”"));

        assertEquals("taken-over", report.verdict(), "even with nothing known about the run it replays");
        assertEquals("2", report.takenOverAt());
        assertEquals("  Verdict: taken-over — a person took it over before step 2 and explored by hand (2 moments of "
                + "evidence). The test has no pass or fail of its own after it", report.header().get(3));

        String html = new RunReport(new RunSummary("Playwright", List.of(replay), 0, null), s -> List.of(), report).html();
        assertTrue(html.contains("<section class=\"taken-over\" id=\"taken-over\">\n<h3>Taken over before step 2</h3>"),
                html);
        assertTrue(html.contains("3 hand actions · <a href=\"replay/EditPersonTest.editsAPerson/steps/taken-over-1.png\">"
                + "screenshot</a>"), html);
        assertTrue(html.contains("Could not delete Alan"), html);
        assertTrue(html.contains("<a href=\"#taken-over\">below the steps</a>"), html);
    }

    @Test
    void withoutATakeOverNothingIsRecordedAsAMoment() {
        fake.page.navigate(UserStepWordingTest.PeopleView.class);

        assertFalse(fake.steps.explored(2, true));
        assertEquals(List.of(), fake.steps.moments());
        assertNull(fake.steps.takenOverAt());
    }
}
