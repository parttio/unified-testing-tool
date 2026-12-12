package com.vaadin.testing.unified.internal.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.internal.steps.JsonReader;
import com.vaadin.testing.unified.internal.steps.ScenarioResult;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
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

    /** The report's glossary, glossary.js, as its entries: a word, the name the code gives it, a definition. */
    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> glossary() throws Exception {
        String js = new String(UnifiedReport.class.getResourceAsStream("glossary.js").readAllBytes(), StandardCharsets.UTF_8);
        String json = js.substring(js.indexOf("window.unifiedGlossary = ") + "window.unifiedGlossary = ".length(),
                js.lastIndexOf(';'));
        return (List<Map<String, Object>>) JsonReader.parse(json);
    }

    @Test
    void everyWordOfTheGlossaryHasADefinitionInPlainWords() throws Exception {
        List<Map<String, Object>> entries = glossary();
        assertTrue(entries.size() >= 10, "about fifteen words: " + entries.size());
        Set<String> words = new HashSet<>();
        for (Map<String, Object> entry : entries) {
            String word = String.valueOf(entry.get("term"));
            assertFalse(word.isBlank(), "a word: " + entry);
            assertTrue(words.add(word), "once: " + word);
            String def = String.valueOf(entry.get("def"));
            assertTrue(def.strip().length() >= 20, "a definition for " + word + ": " + def);
            assertTrue(entry.containsKey("also"), word);
        }
    }

    /** Every word the report underlines, term('…'), has its entry: the definitions under the words and in Help agree. */
    @Test
    void everyWordTheReportUnderlinesHasAnEntryInItsGlossary() throws Exception {
        Set<String> words = new HashSet<>();
        glossary().forEach(entry -> words.add(String.valueOf(entry.get("term"))));
        String js = new String(UnifiedReport.class.getResourceAsStream("report.js").readAllBytes(), StandardCharsets.UTF_8);
        Matcher m = Pattern.compile("\\bterm\\(\\s*(['\"`])((?:(?!\\1).)*)\\1").matcher(js);
        List<String> used = new ArrayList<>(), missing = new ArrayList<>();
        while (m.find()) {
            used.add(m.group(2));
            if (!words.contains(m.group(2))) {
                missing.add(m.group(2));
            }
        }
        assertTrue(used.size() >= 10, "the report underlines its words: " + used);
        assertEquals(List.of(), missing, "words the report underlines without an entry in glossary.js");
        // and only with a word: term(x) of a variable couldn't be checked here
        assertFalse(Pattern.compile("\\bterm\\(\\s*[^'\"`\\s]").matcher(js.replace("const term = (t, shown)", "")).find(),
                "term(..) is called with a word, in quotes");
    }
}
