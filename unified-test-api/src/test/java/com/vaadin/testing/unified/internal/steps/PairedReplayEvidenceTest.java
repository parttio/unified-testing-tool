package com.vaadin.testing.unified.internal.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * A Replay a person and an AI Agent paired on (ADR 0026, #905): who drove last, the steps the page was used by hand
 * before while held, and the conversation go into its {@code user-steps.json}; a pass after hand actions is
 * {@code passed-with-changes}; {@code summary.json} and {@code report.html} say so.
 */
class PairedReplayEvidenceTest {

    @TempDir
    Path directory;

    private final FakePage fake = new FakePage().add("vaadin-button", "text", "Save");

    /** The scenario passed, with the AI Agent driving last and the page used by hand before step 1. */
    private ScenarioResult paired() {
        fake.steps.replayEvidence(new StepRecorder.ReplayEvidence(List.of(), Map.of()));
        fake.page.navigate(UserStepWordingTest.PeopleView.class);
        fake.steps.handActionsBefore("1");
        fake.steps.driver("agent");
        fake.steps.conversation(List.of(
                Map.of("at", "2026-12-08T10:00:00Z", "from", "agent", "kind", "note", "text", "Save never enables"),
                Map.of("at", "2026-12-08T10:00:05Z", "from", "person", "kind", "hands", "text", "1"),
                Map.of("at", "2026-12-08T10:00:09Z", "from", "person", "kind", "driver", "text", "agent"),
                Map.of("at", "2026-12-08T10:00:12Z", "from", "agent", "kind", "command", "text", "step")));
        fake.steps.finish();
        String json = new UserStepsReport("demo.EditPersonTest", "editsAPerson", "Edits", "playwright", "passed",
                null, fake.steps).json();
        return ScenarioResult.parse(json, "replay/EditPersonTest.editsAPerson/");
    }

    private static ReplayReport report(ScenarioResult replay) {
        ReplayReport.Origin failed = new ReplayReport.Origin("../../summary.json", "../../report.html", "3f2a9c1",
                false, "playwright", "chromium", "failed", "1", null);
        return ReplayReport.of(replay, failed, "1", "visible", null);
    }

    @Test
    void userStepsJsonKeepsWhoDroveTheHandActionsAndTheConversation() throws Exception {
        paired();

        JsonNode evidence = new ObjectMapper().readTree(json()).get("replayEvidence");
        assertEquals("agent", evidence.get("driver").asString());
        assertEquals("1", evidence.get("handActionsBefore").get(0).asString());
        assertEquals(4, evidence.get("conversation").size());
        assertEquals("Save never enables", evidence.get("conversation").get(0).get("text").asString());
        assertFalse(evidence.get("conversation").get(0).has("answer"), "the answers stay in conversation.json");
    }

    private String json() {
        return new UserStepsReport("demo.EditPersonTest", "editsAPerson", "Edits", "playwright", "passed", null,
                fake.steps).json();
    }

    @Test
    void aPassAfterTheHeldPageWasUsedByHandIsPassedWithChanges() {
        ReplayReport report = report(paired());

        assertEquals(List.of("1"), report.changes().handActions());
        assertEquals("passed-with-changes", report.verdict());
        assertTrue(report.header().get(3).contains("the page used by hand before step 1"), report.header().get(3));
        assertEquals("agent", report.driver());
    }

    @Test
    @SuppressWarnings("unchecked")
    void summaryJsonSaysWhoDroveAndWhereThePageWasUsedByHand() {
        ScenarioResult replay = paired();
        String json = new RunSummaryJson(new RunSummary("Playwright", List.of(replay), 0, null), s -> List.of(),
                Map.of(), report(replay)).json();
        Map<String, Object> run = (Map<String, Object>) JsonReader.parse(json);
        Map<String, Object> r = (Map<String, Object>) run.get("replay");

        assertEquals("agent", r.get("driver"));
        assertEquals(List.of("1"), r.get("handActions"));
        assertEquals("passed-with-changes", r.get("verdict"));
    }

    @Test
    void reportHtmlShowsTheConversationAfterTheSteps() {
        ScenarioResult replay = paired();

        String html = new RunReport(new RunSummary("Playwright", List.of(replay), 0, null), s -> List.of(),
                report(replay)).html();
        assertTrue(html.contains("<section class=\"conversation\" id=\"conversation\">\n<h3>Conversation</h3>\n"
                + "<p class=\"why\">The AI Agent drove last.</p>"), html);
        assertTrue(html.contains("<strong>AI Agent</strong> Save never enables</li>"), html);
        assertTrue(html.contains("<strong>Person</strong> used the page by hand before step 1</li>"), html);
        assertTrue(html.contains("<strong>Person</strong> let the AI Agent drive</li>"), html);
        assertTrue(html.contains("<strong>AI Agent</strong> ran <code>step</code></li>"), html);
        assertTrue(html.contains("<a href=\"#conversation\">below the steps</a>"), html);
    }
}
