package com.vaadin.testing.unified.internal.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.internal.steps.ScenarioResult;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The Unified Report as the run writes it (ADR 0039): its page and the page's files, the run's data as one script,
 * and each scenario's text evidence as another, which a page opened from a file can load where it can't fetch.
 */
class UnifiedReportTest {

    @TempDir
    Path evidence;

    private static final String SUMMARY = "{\"schemaVersion\": 1, \"tool\": \"browserless\", \"scenarios\": []}\n";

    private ScenarioResult scenario(String dir, String failureEvidence) throws Exception {
        Path scenarioDir = evidence.resolve(dir);
        Files.createDirectories(scenarioDir.resolve("steps"));
        String json = """
                {"schemaVersion": 1, "testClass": "demo.PeopleTest", "testMethod": "edits", "status": "failed",
                 "failure": {"type": "java.lang.AssertionError", "message": "no", "evidence": [%s]},
                 "steps": [
                  {"type": "step", "index": "1", "number": 1, "text": "open People", "snapshot": "steps/001.tree.txt"},
                  {"type": "group", "name": "Edit", "steps": [
                    {"type": "step", "index": "2.1", "number": 2, "text": "click button “Save”",
                     "snapshot": "steps/002.tree.txt", "view": "steps/002.view.txt"}]},
                  {"type": "step", "index": "3", "number": 3, "text": "escape", "snapshot": "../../outside.txt"}
                 ]}
                """.formatted(failureEvidence);
        Files.writeString(scenarioDir.resolve("user-steps.json"), json);
        return ScenarioResult.parse(json, scenarioDir.toString());
    }

    @Test
    void writesThePageItsFilesAndTheRunsDataWithEachUserStepsJsonAsItIs() throws Exception {
        ScenarioResult s = scenario("PeopleTest/edits", "");

        UnifiedReport.write(evidence, SUMMARY, List.of(s));

        assertTrue(Files.readString(evidence.resolve("report.html")).contains("<script defer src=\"data.js\"></script>"));
        for (String asset : UnifiedReport.ASSETS) {
            assertTrue(Files.size(evidence.resolve("report").resolve(asset)) > 0, asset);
        }
        String data = Files.readString(evidence.resolve("data.js"), StandardCharsets.UTF_8);
        assertTrue(data.contains("window.unifiedReport = {summary: " + SUMMARY.strip() + ",\nuserSteps: {"), data);
        assertTrue(data.contains("\"PeopleTest/edits/\": " + Files.readString(evidence.resolve("PeopleTest/edits/user-steps.json")).strip()),
                data);
        assertTrue(data.endsWith("\n}};\n"), data);
    }

    @Test
    void aScenariosTextsAreTheTreesAndViewsItsStepsAndFailureNameAndNothingOutsideItsDirectory() throws Exception {
        ScenarioResult s = scenario("PeopleTest/edits", "\"failure.view.txt\", \"failure.png\", \"gone.txt\"");
        Path dir = evidence.resolve("PeopleTest/edits");
        Files.writeString(dir.resolve("steps/001.tree.txt"), "Location: /people\n\n└── UI[]\n");
        Files.writeString(dir.resolve("steps/002.tree.txt"), "└── Button[text='Save']  ← this step\n");
        Files.writeString(dir.resolve("steps/002.view.txt"), "button “Save”\n");
        Files.writeString(dir.resolve("failure.view.txt"), "a line and \"quotes\" \\ and </script>");
        Files.writeString(evidence.resolve("outside.txt"), "not the scenario's");

        UnifiedReport.write(evidence, SUMMARY, List.of(s));

        String texts = Files.readString(dir.resolve(UnifiedReport.TEXTS_FILE), StandardCharsets.UTF_8);
        assertTrue(texts.startsWith("unifiedReport.texts(document.currentScript, {\n"), texts);
        assertTrue(texts.contains("\"steps/001.tree.txt\": \"Location: /people\\n\\n└── UI[]\\n\""), texts);
        assertTrue(texts.contains("\"steps/002.tree.txt\": "), "a User Task's step: " + texts);
        assertTrue(texts.contains("\"steps/002.view.txt\": \"button “Save”\\n\""), texts);
        assertTrue(texts.contains("\"failure.view.txt\": \"a line\\u2028and \\\"quotes\\\" \\\\ and </script>\""), texts);
        assertFalse(texts.contains("gone.txt"), "a file that isn't there: " + texts);
        assertFalse(texts.contains("failure.png"), "a picture stays a file: " + texts);
        assertFalse(texts.contains("outside"), texts);
    }

    @Test
    void aTextTooLargeToLoadIsLeftForItsLink() throws Exception {
        ScenarioResult s = scenario("PeopleTest/edits", "\"failure.view.txt\"");
        Files.writeString(evidence.resolve("PeopleTest/edits/failure.view.txt"), "x".repeat((int) UnifiedReport.MAX_TEXT_BYTES + 1));

        UnifiedReport.write(evidence, SUMMARY, List.of(s));

        assertFalse(Files.readString(evidence.resolve("PeopleTest/edits/report-texts.js")).contains("failure.view.txt"));
    }

    @Test
    void quotesAsAScriptStringLiteral() {
        assertEquals("\"a\\\"b\\\\c\\nd\\te\\u0001\\u2028\\u2029“f”\"",
                UnifiedReport.quote("a\"b\\c\nd\te\u0001  “f”"));
    }
}
