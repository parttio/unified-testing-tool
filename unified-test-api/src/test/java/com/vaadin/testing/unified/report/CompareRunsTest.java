package com.vaadin.testing.unified.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import com.vaadin.testing.unified.internal.steps.JsonReader;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** {@link CompareRuns}: the Testing Tools' runs compared from their evidence directories, after they ended. */
class CompareRunsTest {

    private static final String COMMIT = "1f5fbf0000000000000000000000000000000abc";

    @TempDir
    Path dir;

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream log = new ByteArrayOutputStream();

    /** One Testing Tool's evidence artifact, as its CI job uploaded it: a module's path, a test, the run's summary. */
    private Path evidence(String tool, String status, String lastStep, String commit) throws Exception {
        Path evidence = dir.resolve("unified-evidence-" + tool).resolve("app/target/surefire-reports/unified-evidence");
        Path test = evidence.resolve("EditPersonTest/edits/user-steps.json");
        Files.createDirectories(test.getParent());
        Files.writeString(test, """
                {"schemaVersion": 1, "testClass": "demo.EditPersonTest", "testMethod": "edits",
                 "displayName": "Editing a person updates the grid", "tool": "%s", "status": "%s",
                 "startedAt": "2026-11-16T10:00:05Z", "durationMs": 1,%s
                 "steps": [{"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open", "status": "passed"},
                           {"type": "step", "index": "2", "number": 2, "text": "%s", "verb": "see", "status": "%s"}]}
                """.formatted(tool, status, status.equals("failed") ? """
                         "failure": {"type": "com.vaadin.testing.unified.UnifiedAssertionError",
                                     "expected": "notification “Saved”", "found": "none", "stepIndex": "2"},""" : "",
                lastStep, status));
        Files.writeString(evidence.resolve("summary.json"), "{\"schemaVersion\": 1, \"tool\": \"" + tool
                + "\", \"commit\": \"" + commit + "\", \"scenarios\": []}");
        return dir.resolve("unified-evidence-" + tool);
    }

    private int run(Path summary, Path... directories) throws Exception {
        return CompareRuns.run(List.of(directories), dir.resolve("compared"), summary == null ? null : summary.toString(),
                new PrintStream(out, true, StandardCharsets.UTF_8), new PrintStream(log, true, StandardCharsets.UTF_8));
    }

    @Test
    void eachTestingToolIsComparedWithBrowserlessAndTheResultGoesToTheJobSummary() throws Exception {
        Path browserless = evidence("browserless", "passed", "see notification “Saved”", COMMIT);
        Path playwright = evidence("playwright", "failed", "see notification “Saved”", COMMIT);
        Path selenium = evidence("selenium", "passed", "see notification “Saved Alan”", "9".repeat(40));
        Path summary = dir.resolve("job-summary.md");
        Files.writeString(summary, "### An earlier step's summary\n");

        int status = run(summary, selenium, playwright, browserless, dir.resolve("not-uploaded"));

        assertEquals(0, status, "it reports: a difference fails nothing");
        String md = out.toString(StandardCharsets.UTF_8);
        assertEquals("""
                ### Unified UI Tests · Testing Tools compared

                #### Playwright compared with Browserless

                1 scenario ran on both Testing Tools: 1 ends differently, 0 take different User Steps.

                Both runs are of commit `1f5fbf0`.

                **Editing a person updates the grid (EditPersonTest)** · failed on Playwright, passed on Browserless

                - On Playwright: `UnifiedAssertionError: Expected notification “Saved”, found none`

                #### Selenium compared with Browserless

                1 scenario ran on both Testing Tools: 0 end differently, 1 takes different User Steps.

                **Not the same code.** This run is of commit `9999999`, the Browserless run of commit `1f5fbf0`. \
                A difference below may come from the code, not from the Testing Tool.

                **Editing a person updates the grid (EditPersonTest)** · passed on both, different User Steps

                - Parts at step 2: `see notification “Saved Alan”` on Selenium, `see notification “Saved”` on Browserless
                """, md);
        assertEquals("### An earlier step's summary\n" + md + "\n", Files.readString(summary));
        assertTrue(log.toString(StandardCharsets.UTF_8).contains("No evidence in " + dir.resolve("not-uploaded")));
    }

    /** One Testing Tool's run at a Viewport, its open step measured: a CI matrix job's evidence. */
    private Path atViewport(String name, int width, int height, String status, String findings, String components)
            throws Exception {
        Path evidence = dir.resolve("unified-evidence-" + name).resolve("unified-evidence");
        Path test = evidence.resolve("EditPersonTest/edits/user-steps.json");
        Files.createDirectories(test.getParent());
        Files.writeString(test, """
                {"schemaVersion": 1, "testClass": "demo.EditPersonTest", "testMethod": "edits",
                 "displayName": "Editing a person", "tool": "playwright", "status": "%s",
                 "viewport": {"name": "%s", "width": %d, "height": %d, "fixed": false},
                 "startedAt": "2026-11-16T10:00:05Z", "durationMs": 1,
                 "steps": [{"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open",
                            "status": "passed", "layout": {"point": 1, "screenshot": "layout/001.png",
                            "findings": [%s], "components": [%s]}}]}
                """.formatted(status, name, width, height, findings, components));
        return dir.resolve("unified-evidence-" + name);
    }

    @Test
    void runsOfOneTestingToolAtSeveralViewportsAreAViewportComparisonInTheUnifiedReport() throws Exception {
        Path desktop = atViewport("desktop", 1280, 720, "passed", "",
                "{\"line\": \"button “Save”\", \"reach\": \"visible\"}, {\"line\": \"button “Export”\", \"reach\": \"visible\"}");
        Path phone = atViewport("phone", 375, 667, "failed",
                "{\"kind\": \"scroll\", \"text\": \"the page scrolls sideways by 40 px\", \"box\": [0, 0, 375, 667]}",
                "{\"line\": \"button “Save”\", \"reach\": \"visible\"}");
        Path page = dir.resolve("comparison");

        int status = CompareRuns.run(List.of(phone, desktop), page, null,
                new PrintStream(out, true, StandardCharsets.UTF_8), new PrintStream(log, true, StandardCharsets.UTF_8));

        assertEquals(0, status, log.toString(StandardCharsets.UTF_8));
        String md = out.toString(StandardCharsets.UTF_8);
        assertTrue(md.contains("### Unified UI Tests · Viewports compared on Playwright\n"), md);
        assertTrue(md.contains("| Scenario | desktop 1280 × 720 | phone 375 × 667 |\n|---|---|---|\n"
                + "| Editing a person (EditPersonTest) | ✔ | ✘ fails · 1 ⚠ · 1 lost |\n"), md);
        assertTrue(md.contains("- phone 375 × 667, point 1 (open People): ⚠ the page scrolls sideways by 40 px\n"), md);
        assertTrue(md.contains("- phone 375 × 667, point 1 (open People): lost button “Export”, needs review\n"), md);
        assertTrue(Files.isRegularFile(page.resolve("viewport-comparison.json")));
        assertFalse(Files.exists(page.resolve("viewport-comparison.html")));
        // the Unified Report opens it: every run at every Viewport, each read from where it is
        assertTrue(Files.isRegularFile(page.resolve("report.html")));
        String data = Files.readString(page.resolve("data.js"));
        assertTrue(data.contains("\"../unified-evidence-phone/unified-evidence/EditPersonTest/edits/\": {"), data);
        assertTrue(data.contains("\"../unified-evidence-desktop/unified-evidence/EditPersonTest/edits/\": {"), data);
        assertTrue(data.contains("viewportComparisons: [{"), data);
        assertTrue(data.contains("\"evidenceDirs\": {\n"), data);
        assertTrue(log.toString(StandardCharsets.UTF_8).contains("Compared in the Unified Report: "
                + page.resolve("report.html").toUri()), log.toString(StandardCharsets.UTF_8));
    }

    @Test
    void oneTestingToolAloneIsNothingToCompare() throws Exception {
        assertEquals(2, run(null, evidence("playwright", "passed", "see notification “Saved”", COMMIT)));
        assertEquals("", out.toString(StandardCharsets.UTF_8));
        assertTrue(log.toString(StandardCharsets.UTF_8).contains("Nothing to compare: only playwright ran"));
    }

    @Test
    void withoutBrowserlessTheFirstTestingToolByNameIsTheReference() throws Exception {
        run(null, evidence("selenium", "passed", "see notification “Saved”", COMMIT),
                evidence("playwright", "passed", "see notification “Saved”", COMMIT));

        String md = out.toString(StandardCharsets.UTF_8);
        assertTrue(md.contains("#### Selenium compared with Playwright\n\n1 scenario ran on both Testing Tools: same "
                + "result and same User Steps on each.\n\nBoth runs are of commit `1f5fbf0`.\n"), md);
    }

    /** {@link #evidence}, the test marked {@code @ParityCheck}, as its {@code user-steps.json} records it. */
    private Path parityEvidence(String tool, String status, String lastStep) throws Exception {
        Path run = evidence(tool, status, lastStep, COMMIT);
        Path test = run.resolve("app/target/surefire-reports/unified-evidence/EditPersonTest/edits/user-steps.json");
        Files.writeString(test, Files.readString(test).replace("\"status\":", "\"parityCheck\": true, \"status\":"));
        return run;
    }

    @Test
    void aVaadin8RunIsTheReferenceAheadOfBrowserlessAndEachSectionIsAParityCheck() throws Exception {
        Path browserless = parityEvidence("browserless", "passed", "see notification “Saved”");
        Path playwright = parityEvidence("playwright", "failed", "see notification “Saved”");
        Path vaadin8 = parityEvidence("vaadin8", "passed", "see notification “Saved”");

        assertEquals(0, run(null, browserless, playwright, vaadin8));

        assertEquals("""
                ### Unified UI Tests · Testing Tools compared

                #### Parity Check: Browserless (migrated app) compared with Vaadin 8

                Parity: 1 of 1 scenario passes on both apps; 0 fail on the migrated app only; 0 fail on Vaadin 8 only

                Both runs are of commit `1f5fbf0`.

                #### Parity Check: Playwright (migrated app) compared with Vaadin 8

                Parity: 0 of 1 scenario pass on both apps; 1 fails on the migrated app only; 0 fail on Vaadin 8 only

                Both runs are of commit `1f5fbf0`.

                ##### Fails on the migrated app only

                **Editing a person updates the grid (EditPersonTest)** · failed on Playwright, passed on Vaadin 8

                - On Playwright: `UnifiedAssertionError: Expected notification “Saved”, found none`
                """, out.toString(StandardCharsets.UTF_8));
    }

    @Test
    void theComparisonIsAUnifiedReportOfEveryRunWithAParityCheckForEachMigratedOne() throws Exception {
        Path browserless = parityEvidence("browserless", "passed", "see notification “Saved”");
        Path playwright = parityEvidence("playwright", "failed", "see notification “Saved”");
        Path vaadin8 = parityEvidence("vaadin8", "passed", "see notification “Saved”");

        assertEquals(0, run(null, browserless, playwright, vaadin8));

        Path report = dir.resolve("compared");
        assertTrue(Files.isRegularFile(report.resolve("report.html")));
        assertTrue(Files.isRegularFile(report.resolve("report/report.js")));
        String data = Files.readString(report.resolve("data.js"));
        // the reference first, each run's own counts, all of them together
        assertTrue(data.contains("\"tool\": \"vaadin8\",\n  \"reference\": \"vaadin8\",\n  \"runs\": [\n    {\n"
                + "      \"tool\": \"vaadin8\""), data);
        assertTrue(data.contains("\"passed\": 2,\n  \"failed\": 1,"), data);
        // each migrated run's Parity Check, the scenarios keyed by where they are from the report
        assertTrue(data.contains("\"of\": \"playwright\",\n      \"tool\": \"vaadin8\""), data);
        assertTrue(data.contains("\"of\": \"browserless\",\n      \"tool\": \"vaadin8\""), data);
        assertTrue(data.contains("\"evidenceDir\": \"../unified-evidence-playwright/app/target/surefire-reports/"
                + "unified-evidence/EditPersonTest/edits/\",\n                \"sides\""), data);
        assertTrue(data.contains("\"../unified-evidence-vaadin8/app/target/surefire-reports/unified-evidence/"
                + "EditPersonTest/edits/\": {"), data);
        assertTrue(data.contains("viewportComparisons: []"), data);
        String texts = Files.readString(playwright.resolve(
                "app/target/surefire-reports/unified-evidence/EditPersonTest/edits/report-texts.js"));
        assertTrue(texts.startsWith("unifiedReport.texts(document.currentScript, {"), texts);
    }

    @Test
    void aVaadin8RunWithoutMarkedScenariosSaysSo() throws Exception {
        run(null, evidence("vaadin8", "passed", "see notification “Saved”", COMMIT),
                evidence("browserless", "passed", "see notification “Saved”", COMMIT));

        String md = out.toString(StandardCharsets.UTF_8);
        assertTrue(md.contains("Parity: 0 of 0 scenarios pass on both apps; 0 fail on the migrated app only; 0 fail on"
                + " Vaadin 8 only\n\nBoth runs are of commit `1f5fbf0`.\n\nNo scenario that ran on both apps is marked"
                + " `@ParityCheck`.\n"), md);
    }

    // ------------------------------------------------------------------ the comparison's problems (#1057)

    @SuppressWarnings("unchecked")
    private Map<String, Object> summaryJson(Path out) throws Exception {
        return (Map<String, Object>) JsonReader.parse(Files.readString(out.resolve("summary.json")));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> map(Object o) {
        return (Map<String, Object>) o;
    }

    private static List<?> list(Object o) {
        return (List<?>) o;
    }

    @Test
    void eachScenarioThatDiffersOnAnotherTestingToolIsAProblemInTheComparisonsSummaryJson() throws Exception {
        Path browserless = evidence("browserless", "passed", "see notification “Saved”", COMMIT);
        Path playwright = evidence("playwright", "failed", "see notification “Saved”", COMMIT);
        Path selenium = evidence("selenium", "passed", "see notification “Saved Alan”", COMMIT);

        assertEquals(0, run(null, selenium, playwright, browserless));

        Map<String, Object> summary = summaryJson(dir.resolve("compared"));
        assertEquals("1 test differs on another Testing Tool. 2 things to do, in this order.", summary.get("headline"));
        List<?> problems = list(summary.get("todos"));
        assertEquals(2, problems.size(), problems.toString());
        String playwrightDir = "../unified-evidence-playwright/app/target/surefire-reports/unified-evidence/EditPersonTest/edits/";
        String browserlessDir = "../unified-evidence-browserless/app/target/surefire-reports/unified-evidence/EditPersonTest/edits/";

        Map<String, Object> ends = map(problems.get(0));
        assertEquals("compared", ends.get("kind"));
        assertEquals("Passes on Browserless, fails on Playwright at step 2", ends.get("title"));
        assertEquals("On Playwright: Expected notification “Saved”, found none.", ends.get("detail"));
        assertEquals(List.of("People"), ends.get("views"));
        assertEquals(List.of(playwrightDir), ends.get("scenarios"));
        Map<String, Object> compared = map(ends.get("compared"));
        assertEquals("playwright", compared.get("tool"));
        assertEquals("browserless", compared.get("with"));
        // both sides, the passing one first, each with its User Steps and where it failed
        Map<String, Object> passing = map(list(compared.get("sides")).get(0));
        Map<String, Object> failing = map(list(compared.get("sides")).get(1));
        assertEquals("browserless", passing.get("tool"));
        assertEquals(browserlessDir, passing.get("evidenceDir"));
        assertEquals(List.of("open People", "see notification “Saved”"), passing.get("steps"));
        assertEquals("failed", failing.get("status"));
        assertEquals(2L, ((Number) failing.get("failedAt")).longValue());
        assertEquals(true, failing.get("here"));
        // the line that runs it again on both, the reference first, the other compared with it
        assertEquals("mvn test -Dtest='EditPersonTest#edits' -Dvaadin.testing.tool=browserless"
                + " -Dvaadin.testing.evidence-dir=target/unified-recheck/browserless;"
                + " mvn test -Dtest='EditPersonTest#edits' -Dvaadin.testing.tool=playwright"
                + " -Dvaadin.testing.evidence-dir=target/unified-recheck/playwright"
                + " -Dvaadin.testing.user-steps.compare-dir=target/unified-recheck/browserless", compared.get("recheck"));

        Map<String, Object> steps = map(problems.get(1));
        assertEquals("Passes on both, but Selenium takes other User Steps from step 2", steps.get("title"));
        assertEquals(Map.of("step", 2L, "here", "see notification “Saved Alan”", "there", "see notification “Saved”"),
                map(steps.get("compared")).get("partsAt"));
        // the report opens on them
        assertTrue(Files.readString(dir.resolve("compared/data.js")).contains("\"headline\": \"1 test differs on another Testing Tool."));
    }

    @Test
    void aParityChecksProblemCarriesTheMigrationConstraintItsFailurePointsAt() throws Exception {
        Path vaadin8 = parityEvidence("vaadin8", "passed", "see notification “Saved”");
        Path playwright = parityEvidence("playwright", "failed", "see notification “Saved”");
        Path test = playwright.resolve("app/target/surefire-reports/unified-evidence/EditPersonTest/edits/user-steps.json");
        Files.writeString(test, Files.readString(test).replace("\"expected\": \"notification “Saved”\"",
                "\"expected\": \"exactly one button with text “Save”\", \"nearMisses\": [\"button “Save all”\"],"
                        + " \"suggestion\": \"find(UnifiedButton.class).withText(\\\"Save all\\\")\""));

        assertEquals(0, run(null, vaadin8, playwright));

        Map<String, Object> p = map(list(summaryJson(dir.resolve("compared")).get("todos")).get(0));
        assertEquals("Passes on Vaadin 8, fails on Playwright at step 2", p.get("title"));
        Map<String, Object> compared = map(p.get("compared"));
        assertEquals(true, compared.get("parityCheck"));
        assertEquals("keep the Vaadin 8 app's visible texts (Migration Constraint). Did you mean"
                + " `find(UnifiedButton.class).withText(\"Save all\")`?", compared.get("hint"));
        // Vaadin 8 runs first: the migrated app is compared with it
        assertTrue(((String) compared.get("recheck")).startsWith("mvn test -Dtest='EditPersonTest#edits'"
                + " -Dvaadin.testing.tool=vaadin8 -Dvaadin.testing.evidence-dir=target/unified-recheck/vaadin8; "),
                (String) compared.get("recheck"));
    }

    @Test
    void whatAViewportLosesAndItsLayoutFindingsAreProblemsWithBothScreenshots() throws Exception {
        Path desktop = atViewport("desktop", 1280, 720, "passed", "",
                "{\"line\": \"button “Save”\", \"reach\": \"visible\"}, {\"line\": \"button “Export”\", \"reach\": \"visible\"}");
        Path phone = atViewport("phone", 375, 667, "passed",
                "{\"kind\": \"scroll\", \"text\": \"the page scrolls sideways by 40 px\", \"box\": [0, 0, 375, 667]}",
                "{\"line\": \"button “Save”\", \"reach\": \"visible\"}, {\"line\": \"button “Export”\", \"reach\": \"clipped\", \"by\": \"div.toolbar\"}");
        Path out = dir.resolve("comparison");

        assertEquals(0, CompareRuns.run(List.of(phone, desktop), out, null,
                new PrintStream(this.out, true, StandardCharsets.UTF_8), new PrintStream(log, true, StandardCharsets.UTF_8)));

        Map<String, Object> summary = summaryJson(out);
        assertEquals("No test fails, but 1 test loses something at a Viewport. 2 things to do, in this order.", summary.get("headline"));
        List<?> problems = list(summary.get("todos"));
        Map<String, Object> lost = map(problems.get(0));
        assertEquals("viewport", lost.get("kind"));
        assertEquals("button “Export” clipped by div.toolbar at phone 375 × 667", lost.get("title"));
        assertEquals(List.of("People"), lost.get("views"));
        String phoneDir = "../unified-evidence-phone/unified-evidence/EditPersonTest/edits/";
        assertEquals(List.of(phoneDir), lost.get("scenarios"));
        Map<String, Object> viewport = map(lost.get("viewport"));
        assertEquals("phone 375 × 667", viewport.get("size"));
        assertEquals("desktop 1280 × 720", viewport.get("reference"));
        assertEquals("button “Export”", viewport.get("line"));
        List<?> shots = list(viewport.get("shots"));
        assertEquals("../unified-evidence-desktop/unified-evidence/EditPersonTest/edits/layout/001.png",
                map(shots.get(0)).get("screenshot"));
        assertEquals(phoneDir + "layout/001.png", map(shots.get(1)).get("screenshot"));
        String recheck = (String) viewport.get("recheck");
        assertTrue(recheck.startsWith("mvn test -Dtest='EditPersonTest#edits' -Dvaadin.testing.tool=playwright"
                + " -Dvaadin.testing.viewport=desktop:1280x720 -Dvaadin.testing.evidence-dir=target/unified-recheck/viewport-desktop; "),
                recheck);
        assertTrue(recheck.endsWith("; mvn exec:java -Dexec.mainClass=com.vaadin.testing.unified.report.CompareRuns"
                + " -Dexec.classpathScope=test -Dexec.args='--out target/unified-recheck/viewports"
                + " target/unified-recheck/viewport-desktop target/unified-recheck/viewport-phone'"), recheck);

        Map<String, Object> finding = map(problems.get(1));
        assertEquals("the page scrolls sideways by 40 px at phone 375 × 667", finding.get("title"));
        assertEquals("A Layout Finding at point 1 (open People); the widest, desktop 1280 × 720, doesn't have it.",
                finding.get("detail"));
    }
}
