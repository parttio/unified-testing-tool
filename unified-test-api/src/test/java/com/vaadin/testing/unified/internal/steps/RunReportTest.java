package com.vaadin.testing.unified.internal.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** {@code report.html}: {@code summary.md}'s sections in a browser, from the same {@code user-steps.json}. */
class RunReportTest {

    private static ScenarioResult scenario(String json, String evidence) {
        return ScenarioResult.parse(json, "target/surefire-reports/unified-evidence/" + evidence + "/");
    }

    private static List<ScenarioResult> run() {
        return List.of(scenario(RunSummaryTest.ORDER_FAILED, "OrderTest/totals"),
                scenario(RunSummaryTest.EDIT_PERSON, "EditPersonTest/editsAPerson"),
                scenario(RunSummaryTest.CHECKOUT_FAILED, "CheckoutTest$AsGuest/paysByCard"),
                scenario(RunSummaryTest.ABORTED, "OrderTest/onlyOnFriday"));
    }

    private static final ChangedFiles CHANGES = ChangedFiles.of("origin/main",
            List.of("unified-test-demo/src/test/java/demo/tasks/PeopleTasks.java",
                    "unified-test-demo/src/test/java/demo/CheckoutTest.java"),
            List.of(), Map.of("unified-test-demo/src/test/java/demo/CheckoutTest.java",
                    "class CheckoutTest { void other() {} }"));

    private static String report(ChangedFiles changes) {
        return new RunReport(new RunSummary("Playwright", run(), 2, changes),
                s -> s.testMethod().equals("paysByCard") ? List.of("demo.CheckoutTest$AsGuest.paysByCard.png")
                        : List.of())
                .html();
    }

    @Test
    void aScenarioShowsTheViewportItRanAt() {
        String atPhone = RunSummaryTest.EDIT_PERSON.replaceFirst("\"tool\": \"([a-z]+)\",",
                "\"tool\": \"$1\", \"viewport\": {\"name\": \"phone\", \"width\": 375, \"height\": 667, \"fixed\": true},");
        String html = new RunReport(new RunSummary("Playwright", List.of(scenario(atPhone, "EditPersonTest/editsAPerson"),
                scenario(RunSummaryTest.EDIT_PERSON.replace("editsAPerson", "plain"), "EditPersonTest/plain")), 0, null),
                s -> List.of()).html();

        assertTrue(html.contains("<span class=\"class\">EditPersonTest</span> <span class=\"badge viewport\" "
                + "title=\"The Viewport this scenario ran at\">phone 375 × 667</span>"), html);
        assertEquals(1, html.split("badge viewport").length - 1, html);
    }

    @Test
    void aRecordedScenarioLinksItsVideoWalkthroughAndItsVideoAndOneNotRecordedSaysWhy() {
        String recorded = RunSummaryTest.EDIT_PERSON.replaceFirst("\"tool\": \"([a-z]+)\",",
                "\"tool\": \"$1\", \"video\": {\"file\": \"video.webm\"},");
        String missing = RunSummaryTest.EDIT_PERSON.replace("editsAPerson", "plain").replaceFirst(
                "\"tool\": \"([a-z]+)\",", "\"tool\": \"$1\", \"video\": {\"missing\": \"Video Walkthrough needs "
                        + "Playwright: selenium can't record one; run with -Dvaadin.testing.tool=playwright\"},");
        String html = new RunReport(new RunSummary("Playwright", List.of(scenario(recorded, "EditPersonTest/editsAPerson"),
                scenario(missing, "EditPersonTest/plain")), 0, null), s -> List.of()).html();

        assertTrue(html.contains("<a class=\"badge video\" href=\"walkthrough.html#EditPersonTest/editsAPerson/\""),
                html);
        assertTrue(html.contains("<a href=\"EditPersonTest/editsAPerson/video.webm\">video.webm</a>"), html);
        assertEquals(1, html.split("badge video").length - 1, html);
        assertTrue(html.contains("<p class=\"why\">Video Walkthrough needs Playwright: selenium can&#39;t record one; "
                + "run with -Dvaadin.testing.tool=playwright</p>"), html);
    }

    @Test
    void aMeasuredStepShowsItsLayoutFindingsEachWithItsBoxOnTheScreenshot() {
        String measured = RunSummaryTest.EDIT_PERSON
                .replaceFirst("\"tool\": \"([a-z]+)\",", "\"tool\": \"$1\", \"viewport\": {\"name\": \"phone\", "
                        + "\"width\": 375, \"height\": 667, \"fixed\": true},")
                .replaceFirst("\"text\": \"open People\", \"verb\": \"open\",", "\"text\": \"open People\", "
                        + "\"verb\": \"open\", \"layout\": {\"point\": 1, \"screenshot\": \"layout/001.png\", \"findings\": ["
                        + "{\"kind\": \"scroll\", \"text\": \"the page scrolls sideways by 40 px\", \"box\": [0, 0, 375, 667]},"
                        + "{\"kind\": \"clipped\", \"text\": \"the 1st button is clipped by div#box\", "
                        + "\"box\": [37.5, 66.7, 75, 66.7]}]},");
        String html = new RunReport(new RunSummary("Playwright", List.of(scenario(measured, "EditPersonTest/editsAPerson")),
                0, null), s -> List.of()).html();

        assertTrue(html.contains("<div class=\"finding\">⇿ the page scrolls sideways by 40 px <a class=\"snap\" "
                + "href=\"EditPersonTest/editsAPerson/layout/001.png\" data-image data-highlight=\"0 0 1 1\">screenshot</a>"
                + "</div>"), html);
        assertTrue(html.contains("<div class=\"finding\">▭ the 1st button is clipped by div#box <a class=\"snap\" "
                + "href=\"EditPersonTest/editsAPerson/layout/001.png\" data-image data-highlight=\"0.1 0.1 0.2 0.1\">"
                + "screenshot</a></div>"), html);
        assertTrue(html.contains("<span class=\"badge findings\">2 Layout Findings</span>"), html);
    }

    @Test
    void sectionsComeInSummaryOrderWithPassingHidden() {
        String html = report(CHANGES);

        int header = html.indexOf("<h1>Unified UI Tests <span class=\"tool\">Playwright</span></h1>");
        int changed = html.indexOf("<section id=\"changed\">");
        int failed = html.indexOf("<section id=\"failed\">");
        int passing = html.indexOf("<section id=\"passing\" hidden>");
        assertTrue(header >= 0 && header < changed && changed < failed && failed < passing, html);
        assertTrue(html.contains("1 passed</span><span class=\"count failed\">2 failed</span>"
                + "<span class=\"count skipped\">3 skipped</span>"), html);
        assertTrue(html.contains("Show passing (1)"), html);
        // the passing scenario is in the hidden section, folded
        String passingSection = html.substring(passing, html.indexOf("</section>", passing));
        assertTrue(passingSection.contains("Editing a person updates the grid"), passingSection);
        assertFalse(passingSection.matches("(?s).*<details class=\"scenario[^>]* open>.*"), passingSection);
        // aborted scenarios count as skipped only
        assertFalse(html.contains("onlyOnFriday\""), html);
    }

    @Test
    void passingScenariosWithoutACheckHaveASectionAndABadge() {
        // without its Escape Hatch gap, which would make it an Escape Hatch scenario
        String endsOnAnAction = RunSummaryTest.EDIT_PERSON.replace("\"verb\": \"see\"", "\"verb\": \"click\"")
                .replace("\"reason\": \"Escape Hatch\"", "\"reason\": \"waitUntil\"");
        String html = new RunReport(new RunSummary("Playwright",
                List.of(scenario(endsOnAnAction, "EditPersonTest/editsAPerson")), 0, null), s -> List.of()).html();

        int failed = html.indexOf("<section id=\"failed\">");
        int unchecked = html.indexOf("<section id=\"unchecked\">");
        int passing = html.indexOf("<section id=\"passing\" hidden>");
        assertTrue(failed < unchecked && unchecked < passing, html);
        String section = html.substring(unchecked, passing);
        assertTrue(section.contains("1 passing scenario ends on User Steps that nothing checks"), section);
        assertTrue(section.contains("<span class=\"badge unchecked\">no check</span>"), section);
        assertTrue(section.contains("<p class=\"why\">no check after: “see notification “Saved””</p>"), section);
        // a run whose scenarios all end on a check has no such section
        assertFalse(report(null).contains("id=\"unchecked\""));
    }

    @Test
    void aBackendStepShowsAsAHeadingOverTheUserStepsInsideIt() {
        String backend = RunSummaryTest.EDIT_PERSON.replace("\"type\": \"group\"", "\"type\": \"backend\"")
                .replace("\"name\": \"Edit Alan Turing\"",
                        "\"name\": \"order is stored\", \"text\": \"backend: order is stored\"");
        assertTrue(backend.contains("backend: order is stored"), backend);
        String html = new RunReport(new RunSummary("Playwright",
                List.of(scenario(backend, "EditPersonTest/editsAPerson")), 0, null), s -> List.of()).html();

        int heading = html.indexOf("<li class=\"group backend\"><details open><summary>");
        int name = html.indexOf("backend: order is stored", heading);
        int inside = html.indexOf("fill text field", name);
        assertTrue(heading >= 0 && name > heading && inside > name, html);
    }

    private static final String EDIT_PERSON_LINE = "mvn test -Dtest='EditPersonTest#editsAPerson'"
            + " -Dvaadin.testing.replay.step=1 -Dvaadin.testing.tool=playwright"
            + " -Dvaadin.testing.playwright.browser=chromium";

    private static String withReplay(String json, String line) {
        return json.replaceFirst("\"status\": \"passed\",", "\"status\": \"passed\", \"replay\": \""
                + line.replace("\\", "\\\\") + "\",");
    }

    private static String reportOf(String json) {
        return new RunReport(new RunSummary("Playwright", List.of(scenario(json, "EditPersonTest/editsAPerson")), 0,
                null), s -> List.of()).html();
    }

    @Test
    void everyUserStepOfAPassingScenarioHasAButtonThatCopiesItsReplayLineButAUserTaskHeadingHasNone() {
        String html = reportOf(withReplay(RunSummaryTest.EDIT_PERSON, EDIT_PERSON_LINE));

        assertTrue(html.contains("<button type=\"button\" class=\"copy\" aria-label=\"Copy the Replay line that"
                + " holds before User Step 3\" data-replay=\"mvn test -Dtest=&#39;EditPersonTest#editsAPerson&#39;"
                + " -Dvaadin.testing.replay.step=3 -Dvaadin.testing.tool=playwright"
                + " -Dvaadin.testing.playwright.browser=chromium\">⧉</button>"), html);
        assertTrue(html.contains("holds before User Step 1\""), html);
        assertTrue(html.contains("holds before User Step 2.1\" data-replay=\"mvn test"
                + " -Dtest=&#39;EditPersonTest#editsAPerson&#39; -Dvaadin.testing.replay.step=2.1 "), html);
        // the User Task “Edit Alan Turing” (2) is not a stop
        assertFalse(html.contains("holds before User Step 2\""), html);
        assertEquals(3, html.split("aria-label=\"Copy the Replay line", -1).length - 1, html);
        // where it says “Copied”, or “Select and copy” when the clipboard is refused
        assertTrue(html.contains("<span class=\"copied\" role=\"status\"></span>"), html);
    }

    @Test
    void aBackendStepHasAButtonAndTheUserStepsInsideItHaveNoneSinceAReplayRunsItAsOneUnit() {
        String backend = RunSummaryTest.EDIT_PERSON.replace("\"type\": \"group\"", "\"type\": \"backend\"")
                .replace("\"name\": \"Edit Alan Turing\"",
                        "\"name\": \"order is stored\", \"text\": \"backend: order is stored\"");

        String html = reportOf(withReplay(backend, EDIT_PERSON_LINE));

        assertTrue(html.contains("aria-label=\"Copy the Replay line that holds before Backend Step 2\""
                + " data-replay=\"mvn test -Dtest=&#39;EditPersonTest#editsAPerson&#39; -Dvaadin.testing.replay.step=2 "),
                html);
        assertFalse(html.contains("Step 2.1\""), html);
    }

    @Test
    void aFailedScenarioFromBeforeTheScenarioLineCopiesItsFailuresLineReAimed() {
        String html = new RunReport(new RunSummary("Playwright",
                List.of(scenario(RunSummaryTest.CHECKOUT_FAILED, "CheckoutTest$AsGuest/paysByCard")), 0, null),
                s -> List.of()).html();

        assertTrue(html.contains("aria-label=\"Copy the Replay line that holds before User Step 1.1\" data-replay=\""
                + "mvn test -Dtest=&#39;CheckoutTest$AsGuest#paysByCard&#39; -Dvaadin.testing.replay.step=1.1"
                + " -Dvaadin.testing.tool=playwright\""), html);
    }

    @Test
    void aGradleLineSaysItNeedsTheForwardingSnippetAndAScenarioWithoutALineHasNoButtons() {
        String gradle = "./gradlew test --tests 'demo.EditPersonTest.editsAPerson' -Dvaadin.testing.replay.step=1"
                + " -Dvaadin.testing.tool=playwright";

        String html = reportOf(withReplay(RunSummaryTest.EDIT_PERSON, gradle));

        assertTrue(html.contains(" data-note=\"needs the build.gradle snippet that forwards -D to the tests\""
                + " data-href=\"https://parttio.github.io/unified-testing-tool/guide/ci-setup/#replaying-a-ci-failure\""),
                html);
        assertFalse(reportOf(RunSummaryTest.EDIT_PERSON).contains("class=\"copy\""));
    }

    @Test
    void aScenarioCanBeRunAgainWithTheEvidenceItLacksByCopyingItsLine() {
        String recorded = withReplay(RunSummaryTest.EDIT_PERSON, EDIT_PERSON_LINE).replaceFirst(
                "\"tool\": \"([a-z]+)\",", "\"tool\": \"$1\", \"video\": {\"file\": \"video.webm\"},");

        String html = reportOf(recorded);

        // it has its video: a snapshot per step and the trace are offered, the first one's line on the button
        assertTrue(html.contains("<span class=\"run-again\">Run again with <select aria-label=\"The evidence to run"
                + " this scenario again with\"><option value=\"mvn test -Dtest=&#39;EditPersonTest#editsAPerson&#39;"
                + " -Dvaadin.testing.tool=playwright -Dvaadin.testing.playwright.browser=chromium"
                + " -Dvaadin.testing.user-steps.snapshots=true\" data-hint=\"\">a screenshot after every User Step"
                + "</option><option value=\"mvn test -Dtest=&#39;EditPersonTest#editsAPerson&#39;"
                + " -Dvaadin.testing.tool=playwright -Dvaadin.testing.playwright.browser=chromium"
                + " -Dvaadin.testing.playwright.trace=on\" data-hint=\"\">Playwright&#39;s trace</option></select>"),
                html);
        assertTrue(html.contains("aria-label=\"Copy the build command that runs this scenario again with this "
                + "evidence\" data-copy=\"mvn test -Dtest=&#39;EditPersonTest#editsAPerson&#39;"
                + " -Dvaadin.testing.tool=playwright -Dvaadin.testing.playwright.browser=chromium"
                + " -Dvaadin.testing.user-steps.snapshots=true\">⧉</button>"), html);
        assertFalse(html.contains("vaadin.testing.video=on"), html);
        // without a Replay line, nothing to copy
        assertFalse(reportOf(RunSummaryTest.EDIT_PERSON).contains("<span class=\"run-again\">"));
    }

    @Test
    void aVideoFromAnotherToolSaysItRunsOnPlaywright() {
        String selenium = withReplay(RunSummaryTest.EDIT_PERSON.replace("\"tool\": \"playwright\"",
                "\"tool\": \"selenium\""), "mvn test -Dtest='EditPersonTest#editsAPerson'"
                        + " -Dvaadin.testing.replay.step=1 -Dvaadin.testing.tool=selenium"
                        + " -Dvaadin.testing.selenium.browser=chrome");

        String html = reportOf(selenium);

        assertTrue(html.contains("<option value=\"mvn test -Dtest=&#39;EditPersonTest#editsAPerson&#39;"
                + " -Dvaadin.testing.tool=playwright -Dvaadin.testing.video=on\" data-hint=\"runs on Playwright, not"
                + " Selenium, so what happened there may not happen again\">a Video Walkthrough</option>"), html);
        assertTrue(html.contains("<span class=\"hint\">runs on Playwright, not Selenium, so what happened there may"
                + " not happen again</span>"), html);
    }

    @Test
    void escapeHatchScenariosComeAfterTheOthersWithTheirOwnBadge() {
        String escapes = RunSummaryTest.EDIT_PERSON.replace("\"verb\": \"see\"", "\"verb\": \"click\"");
        String noCheck = escapes.replace("editsAPerson", "savesOnly").replace("Editing a person updates the grid",
                "Saving only").replace("\"reason\": \"Escape Hatch\"", "\"reason\": \"where(..) condition\"");
        String html = new RunReport(new RunSummary("Playwright", List.of(scenario(escapes, "EditPersonTest/editsAPerson"),
                scenario(noCheck, "EditPersonTest/savesOnly")), 0, null), s -> List.of()).html();

        int unchecked = html.indexOf("<section id=\"unchecked\">");
        String section = html.substring(unchecked, html.indexOf("<section id=\"passing\" hidden>"));
        assertTrue(section.contains("1 passing scenario ends on User Steps that nothing checks"), section);
        int lead = section.indexOf("1 more used the Escape Hatch and ends on User Steps the report sees no check for.");
        int listed = section.indexOf("Saving only");
        int escapeHatch = section.indexOf("Editing a person updates the grid");
        assertTrue(listed >= 0 && listed < lead && lead < escapeHatch, section);
        String escapeHatchOne = section.substring(escapeHatch);
        assertTrue(escapeHatchOne.contains("<span class=\"badge escape-hatch\">Escape Hatch</span>"), escapeHatchOne);
        assertFalse(escapeHatchOne.contains("badge unchecked"), escapeHatchOne);
        assertEquals(1, section.split("badge unchecked", -1).length - 1, section);

        // only Escape Hatch scenarios: the section holds just them
        String alone = new RunReport(new RunSummary("Playwright", List.of(scenario(escapes, "EditPersonTest/editsAPerson")),
                0, null), s -> List.of()).html();
        assertTrue(alone.contains("1 passing scenario used the Escape Hatch and ends on User Steps the report sees no check for."),
                alone);
        assertFalse(alone.contains("ends on User Steps that nothing checks"), alone);
        assertTrue(alone.contains("<code>page.backendStep(..)</code>"), alone);
        assertFalse(alone.contains("Migration Marker"), alone);
    }

    @Test
    void aChangedScenarioSaysWhyAndShowsItsDiffWithASwitchToTheFullSteps() {
        BaseRun base = BaseRun.of(List.of(scenario(RunSummaryTest.EDIT_PERSON_BASE, "EditPersonTest/editsAPerson")),
                "playwright");
        String html = new RunReport(new RunSummary("Playwright", run(), 0, CHANGES, base), s -> List.of()).html();

        assertTrue(html.contains("<input type=\"checkbox\" id=\"show-diff\" checked> Diff against base run"), html);
        String changed = html.substring(html.indexOf("<section id=\"changed\">"), html.indexOf("<section id=\"failed\">"));
        assertTrue(changed.contains("<details class=\"scenario passed has-diff\""), changed);
        assertTrue(changed.contains("<span class=\"diffstat\"><span class=\"add\">+2</span> <span class=\"del\">−3</span>"
                + " against the base run</span>"), changed);
        assertTrue(changed.contains("<p class=\"why\">Called from changed files: <code>PeopleTasks.java</code> (editPerson)</p>"),
                changed);
        assertTrue(changed.contains("<span class=\"del\">-    fill text field “Name” with “Alan Turing”</span>"
                + "<span class=\"add\">+    fill text field “Name” with “Alan M. Turing”</span>"), changed);
        // the full steps stay in the page, for the switch; a new scenario has no why and no diff
        assertTrue(changed.contains("<ol class=\"steps\">"), changed);
        String checkout = changed.substring(changed.indexOf("A guest pays by card"),
                changed.indexOf("Editing a person updates the grid"));
        assertFalse(checkout.contains("class=\"why\""), checkout);
        // the failed and passing sections show the steps only
        assertEquals(1, html.split("<pre class=\"diff\"", -1).length - 1, html);
    }

    @Test
    void withoutABaseRunThereIsNoDiffSwitch() {
        assertFalse(report(CHANGES).contains("id=\"show-diff\""));
        assertFalse(new RunReport(new RunSummary("Playwright", run(), 0, CHANGES, BaseRun.NONE), s -> List.of()).html()
                .contains("id=\"show-diff\""));
    }

    @Test
    void changedInThisPrMarksNewAndChangedScenarios() {
        String html = report(CHANGES);
        String changed = html.substring(html.indexOf("<section id=\"changed\">"),
                html.indexOf("<section id=\"failed\">"));

        assertTrue(changed.contains("2 scenarios call code changed since <code>origin/main</code>."), changed);
        assertTrue(changed.contains("A guest pays by card</span> <span class=\"class\">CheckoutTest.AsGuest</span>"
                + " <span class=\"badge new\">new</span>"), changed);
        assertTrue(changed.contains("<span class=\"badge changed\">changed</span>"), changed);
        assertTrue(html.contains("<input type=\"checkbox\" id=\"changed-only\">"), html);
    }

    @Test
    void leavesOutChangedInThisPrWithoutABaseRef() {
        String html = report(null);

        assertFalse(html.contains("id=\"changed\""), html);
        assertFalse(html.contains("id=\"changed-only\""), html);
        assertTrue(html.indexOf("<section id=\"failed\">") < html.indexOf("<section id=\"passing\" hidden>"));
    }

    @Test
    void showsTheFailureWithItsNearMissesAndSuggestion() {
        String html = report(null);
        String checkout = html.substring(html.indexOf("A guest pays by card"));

        assertTrue(checkout.contains("<dt>Failed at</dt><dd>User Step 2: click button “Pay `now`”</dd>"), checkout);
        assertTrue(checkout.contains("<dt>Expected</dt><dd>exactly one button with text “Pay now”</dd>"), checkout);
        assertTrue(checkout.contains("<dt>Found</dt><dd>none</dd>"), checkout);
        assertTrue(checkout.contains("<dt>Nearby</dt><dd>button “Pay_now”, button “Cancel”</dd>"), checkout);
        assertTrue(checkout.contains("<dt>Did you mean</dt><dd><code>find(UnifiedButton.class).withText("
                + "&quot;Pay_now&quot;)</code></dd>"), checkout);
        assertTrue(checkout.contains("<li class=\"step failed\"><span class=\"idx\">1.2</span>"), checkout);
        // a failure outside any User Step shows its error line
        assertTrue(html.contains("<dt>Failed at</dt><dd>outside any User Step</dd>"), html);
        assertTrue(html.contains("<dt>Error</dt><dd><code>AssertionFailedError: expected: &lt;3&gt; but was: "
                + "&lt;4&gt;</code></dd>"), html);
    }

    @Test
    void linksEvidenceRelativeToTheReport() {
        String html = report(null);

        assertTrue(html.contains("<a href=\"CheckoutTest$AsGuest/paysByCard/user-steps.txt\">user-steps.txt</a>"),
                html);
        assertTrue(html.contains("<img src=\"demo.CheckoutTest$AsGuest.paysByCard.png\""), html);
        assertTrue(html.contains("<a href=\"EditPersonTest/editsAPerson/user-steps.json\">"), html);
        assertEquals("UsersTest/savesAll%5B2%5D/a%20b%C3%A9", RunReport.href("UsersTest/savesAll[2]/a bé"));
    }

    @Test
    void escapesEveryValue() {
        String json = RunSummaryTest.EDIT_PERSON
                .replace("Editing a person updates the grid", "<b>bold</b> & \\\"quoted\\\"")
                .replace("open People", "fill text field “Name” with “<script>alert(1)</script>”");
        String html = new RunReport(new RunSummary("Browserless",
                List.of(scenario(json, "EditPersonTest/editsAPerson")), 0, null), s -> List.of()).html();

        assertFalse(html.contains("<script>alert"), html);
        assertFalse(html.contains("<b>bold"), html);
        assertTrue(html.contains("“&lt;script&gt;alert(1)&lt;/script&gt;”"), html);
        assertTrue(html.contains("&lt;b&gt;bold&lt;/b&gt; &amp; &quot;quoted&quot;"), html);
        // one script element: the report's own
        assertEquals(1, html.split("<script>", -1).length - 1, html);
    }

    @Test
    void linksEachStepsSnapshotAndTheTrace() {
        String json = RunSummaryTest.EDIT_PERSON
                .replace("\"text\": \"open People\", \"verb\": \"open\",",
                        "\"text\": \"open People\", \"verb\": \"open\", \"snapshot\": \"steps/001.png\",")
                .replace("\"verb\": \"fill\",", "\"verb\": \"fill\", \"snapshot\": \"steps/002.tree.txt\",");
        String html = new RunReport(new RunSummary("Playwright", List.of(scenario(json, "EditPersonTest/editsAPerson")),
                0, null), s -> List.of("EditPersonTest/editsAPerson/trace.zip")).html();

        assertTrue(html.contains("<a class=\"snap\" href=\"EditPersonTest/editsAPerson/steps/001.png\" data-image>"
                + "screenshot</a>"), html);
        // a component tree links its readable page, which the script opens under the step
        assertTrue(html.contains("<a class=\"snap\" href=\"EditPersonTest/editsAPerson/steps/002.tree.html\" "
                + "data-tree>tree</a>"), html);
        // a screenshot opens in the viewer (ReportViewerTest drives it), a tree under its step
        assertTrue(html.contains("<div class=\"viewer\" id=\"viewer\""), html);
        // a passing scenario links its trace too, and the trace is not shown as failure evidence
        assertTrue(html.contains(" · <a href=\"EditPersonTest/editsAPerson/trace.zip\""), html);
        assertFalse(html.contains("class=\"evidence\""), html);
    }

    @Test
    void aReplaysScenarioListsItsEvidenceWithLinksAndSaysWhatTheTestingToolLeftOut() {
        String json = RunSummaryTest.EDIT_PERSON
                .replace("\"futureField\"", "\"replayEvidence\": {\"debugPackages\": [\"demo\"], \"leftOut\": ["
                        + "{\"evidence\": \"trace\", \"why\": \"Browserless has no browser to trace\"},"
                        + "{\"evidence\": \"network\", \"why\": \"Browserless has no browser that makes requests\"},"
                        + "{\"evidence\": \"console\", \"why\": \"Browserless has no browser console\"}]}, \"futureField\"")
                .replace("\"text\": \"open People\", \"verb\": \"open\",", "\"text\": \"open People\", \"verb\": \"open\", "
                        + "\"snapshot\": \"steps/001.tree.txt\", \"view\": \"steps/001.view.txt\", \"logs\": ["
                        + "{\"source\": \"server\", \"level\": \"DEBUG\", \"text\": \"server DEBUG PersonService: Loaded 3\"}],");
        String html = new RunReport(new RunSummary("Browserless", List.of(scenario(json, "EditPersonTest/editsAPerson")),
                0, null), s -> List.of()).html();

        assertTrue(html.contains("<a class=\"snap\" href=\"EditPersonTest/editsAPerson/steps/001.view.txt\">view</a>"),
                html);
        assertTrue(html.contains("<div class=\"log info-line\">· server DEBUG PersonService: Loaded 3</div>"), html);
        assertTrue(html.contains("<h3>Evidence of this Replay</h3>"), html);
        assertTrue(html.contains("<li>The application's log lines, down to DEBUG for <code>demo</code>: under each step"
                + "</li>"), html);
        assertTrue(html.contains("<li class=\"left-out\">Playwright's trace: <strong>left out</strong>, Browserless has no "
                + "browser to trace</li>"), html);
        assertTrue(html.contains("<li class=\"left-out\">Every browser console message: <strong>left out</strong>, "
                + "Browserless has no browser console</li>"), html);
    }

    @Test
    void aReplayOnPlaywrightLinksItsTraceAndNetworkRequests() {
        String json = RunSummaryTest.EDIT_PERSON.replace("\"futureField\"",
                "\"replayEvidence\": {\"debugPackages\": [\"demo\"], \"leftOut\": []}, \"futureField\"");
        String html = new RunReport(new RunSummary("Playwright", List.of(scenario(json, "EditPersonTest/editsAPerson")),
                0, null), s -> List.of("EditPersonTest/editsAPerson/trace.zip",
                        "EditPersonTest/editsAPerson/network.txt")).html();

        assertTrue(html.contains("<li>Playwright's trace: <a href=\"EditPersonTest/editsAPerson/trace.zip\" title="),
                html);
        assertTrue(html.contains("<li>Network requests: <a href=\"EditPersonTest/editsAPerson/network.txt\">network.txt"
                + "</a>"), html);
        assertTrue(html.contains("<li>Every browser console message: under each step</li>"), html);
        assertFalse(html.contains("left-out\""), html);
        assertFalse(html.contains("class=\"evidence\""), "a recording is no failure evidence");
    }

    @Test
    void aScenarioOfNoReplayListsNoReplayEvidence() {
        assertFalse(report(null).contains("Evidence of this Replay"));
    }

    /** The checkout scenario, its steps with screenshots: one boxed, one whose target is gone; its failure boxed. */
    private static String highlighted() {
        String json = RunSummaryTest.CHECKOUT_FAILED
                .replace("\"stepNumber\": 2,", "\"stepNumber\": 2, \"highlight\": {\"x\": 0.1, \"y\": 0.25, "
                        + "\"width\": 0.3, \"height\": 0.05},")
                .replace("\"text\": \"open Checkout\", \"verb\": \"open\",", "\"text\": \"open Checkout\", \"verb\": "
                        + "\"open\", \"snapshot\": \"steps/001.png\", \"highlight\": {\"x\": 0.5, \"y\": 0.125, "
                        + "\"width\": 0.25, \"height\": 0.0625},")
                .replace("\"verb\": \"click\",", "\"verb\": \"click\", \"snapshot\": \"steps/002.png\", "
                        + "\"highlight\": {\"missing\": \"gone\"},");
        return new RunReport(new RunSummary("Playwright", List.of(scenario(json, "CheckoutTest$AsGuest/paysByCard")),
                0, null), s -> List.of("demo.CheckoutTest$AsGuest.paysByCard.png")).html();
    }

    @Test
    void aStepsScreenshotLinkCarriesItsStepTargetsBoxOrWhyThereIsNone() {
        String html = highlighted();

        assertTrue(html.contains("<a class=\"snap\" href=\"CheckoutTest$AsGuest/paysByCard/steps/001.png\" "
                + "data-image data-highlight=\"0.5 0.125 0.25 0.0625\">screenshot</a>"), html);
        assertTrue(html.contains("<a class=\"snap\" href=\"CheckoutTest$AsGuest/paysByCard/steps/002.png\" "
                + "data-image data-missing=\"gone\">screenshot</a>"), html);
    }

    @Test
    void theFailuresScreenshotShowsTheSpotlightInline() {
        String html = highlighted();
        String evidence = html.substring(html.indexOf("<div class=\"evidence\">"));

        assertTrue(evidence.startsWith("<div class=\"evidence\">\n<a class=\"shot\" "
                + "href=\"demo.CheckoutTest$AsGuest.paysByCard.png\" data-image data-highlight=\"0.1 0.25 0.3 0.05\">"
                + "<img src=\"demo.CheckoutTest$AsGuest.paysByCard.png\""), evidence);
        assertTrue(evidence.contains("<span class=\"spot\" style=\"left:10%;top:25%;width:30%;height:5%\"></span>"
                + "</a>"), evidence);
    }

    @Test
    void aReportWithHighlightsCanTurnThemOff() {
        assertTrue(highlighted().contains("<label><input type=\"checkbox\" id=\"highlight\" checked> "
                + "highlight step targets</label>"));
        assertFalse(report(null).contains("id=\"highlight\""), "no highlights, no switch");
    }

    @Test
    void showsAFailuresComponentTreeInThePageWithItsTextLinked() {
        String html = new RunReport(new RunSummary("Browserless", run(), 0, null),
                s -> s.testMethod().equals("paysByCard") ? List.of("demo.CheckoutTest$AsGuest.paysByCard.tree.txt")
                        : List.of()).html();

        assertTrue(html.contains("<iframe class=\"tree-frame\" src=\"demo.CheckoutTest$AsGuest.paysByCard.tree.html\""),
                html);
        assertTrue(html.contains("<a href=\"demo.CheckoutTest$AsGuest.paysByCard.tree.txt\">"), html);
    }

    @Test
    void writesDurationsAsPeopleRead() {
        assertEquals("850 ms", RunReport.duration(850));
        assertEquals("1.2 s", RunReport.duration(1200));
        assertEquals("2 min 5 s", RunReport.duration(125_000));
    }
}
