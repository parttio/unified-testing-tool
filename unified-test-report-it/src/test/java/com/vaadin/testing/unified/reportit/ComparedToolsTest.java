package com.vaadin.testing.unified.reportit;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static com.vaadin.testing.unified.reportit.ComparedRuns.Runs.OPEN;
import static com.vaadin.testing.unified.reportit.ComparedRuns.Runs.scenario;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.BaseUrl;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedContainer;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedHeading;
import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.component.UnifiedList;
import com.vaadin.testing.unified.component.UnifiedListItem;
import com.vaadin.testing.unified.component.UnifiedNativeButton;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedSection;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.productvideo.ProductVideo;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Runs of two Testing Tools compared (#1035, #1057, #1094), opened from disk: a Parity Check of a Vaadin 8 app and
 * its migration, and two Testing Tools of one app. Their differences are To-dos, Compare is a table of tests × runs,
 * and each test opens from its own run.
 */
@UnifiedUITest
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
@ExtendWith(ComparedRuns.class)
@BaseUrl(provider = ComparedRuns.class)
class ComparedToolsTest {

    @Test
    @DisplayName("A Parity Check is its To-dos, and each test opens from its own run, with its texts")
    void aParityCheck(UnifiedPage page, ComparedRuns.Runs runs) {
        Path vaadin8 = runs.run("vaadin8", "vaadin8", scenario("vaadin8", "passed", "", "", """
                {"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open", "status": "passed"},
                {"type": "step", "index": "2", "number": 2, "text": "see notification “Saved”", "verb": "see", "status": "passed"}"""));
        Path browserless = runs.run("browserless", "browserless", scenario("browserless", "failed", "", """
                 "failure": {"type": "com.vaadin.testing.unified.UnifiedAssertionError",
                             "expected": "notification “Saved”", "found": "none", "stepIndex": "2"},""", """
                {"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open", "status": "passed",
                 "snapshot": "steps/001.tree.txt"},
                {"type": "step", "index": "2", "number": 2, "text": "see notification “Saved”", "verb": "see", "status": "failed"}"""));
        runs.write(browserless, "EditPersonTest/edits/steps/001.tree.txt", """
                Location: /people

                └── VerticalLayout[]
                    └── Button[text='Save']  ← this step
                """);
        assertEquals(0, runs.compare(vaadin8, browserless));
        page.navigate("report.html");

        // the top bar names both runs, and the main menu lists each with its counts (#1081)
        assertTrue(Report.runWords(page).getText().startsWith("Runs compared on Vaadin 8 and Browserless · "), Report.runWords(page).getText());
        UnifiedList list = page.find(UnifiedList.class).withClassName("runs");
        assertThat(list).hasTextContaining("Vaadin 8 (reference)");
        assertThat(list).hasTextContaining("Browserless");
        // the comparison's summary.json, with its To-dos
        assertThat(page.find(UnifiedLink.class).withHref("summary.json")).isVisible();
        // the Parity Check is its To-dos (#1057), its verdict a line over them, and Compare in the main menu (#1094)
        assertThat(Report.mainMenu(page)).hasItemsContaining("To do", "All tests", "Compare");
        assertThat(Report.menuCount(page, "compare")).hasText("1 difference");
        assertThat(page.find(UnifiedParagraph.class).withClassName("g-compared"))
                .hasTextContaining("Browserless compared with Vaadin 8: Parity: 0 of 1 test passes on both apps");
        assertThat(Report.toDoRows(page).get(0)).hasTextContaining("Passes on Vaadin 8, fails on Browserless");

        // the Compare page: the old app first, Only differences on, the verdict above the table (#1094)
        Report.menu(page, "compare").click();
        assertThat(Report.title(page)).hasText("Compare the old app and the migrated one");
        assertThat(page.find(UnifiedParagraph.class).withClassName("cmp-verdict")).hasTextContaining("Parity: 0 of 1 test passes on both apps");
        assertThat(page.find(UnifiedParagraph.class).withClassName("cmp-sentence")).hasText("1 test ran on both. It ends differently.");
        NativeTable table = page.find(NativeTable.class);
        assertEquals(List.of("Test", "Vaadin 8\nreference · the old app", "Browserless\nthe migrated app · no browser", "Both runs"),
                table.getColumnHeaders());
        List<NativeTableRow> rows = table.rows();
        assertEquals(1, rows.size());
        assertThat(table.find(NativeTableRow.class).withClassName("diff")).exists();
        assertEquals(List.of("✓ passed", "✘ failed at step 2", "See both →"), rows.get(0).getCells());
        Report.menu(page, "all").click();

        // every test of both runs, each with its Testing Tool and its To-do
        UnifiedGrid grid = page.find(UnifiedGrid.class).withAccessibleName("All tests");
        assertThat(grid.row().withCellTextContaining("To-do", "Passes on Vaadin 8, fails on Browserless")).exists();
        assertThat(grid.row().withCellTextContaining("Test", "Vaadin 8")).exists();
        grid.row().withCellTextContaining("Test", "Editing a person").withCellTextContaining("Test", "Browserless").click();
        assertThat(Report.side(page)).hasTextContaining("On Browserless");
        assertThat(page).hasUrlContaining("unified-evidence-browserless");
        assertThat(evidence(page)).hasTextContaining("On Vaadin 8");

        // its tree is in its run's report-texts.js, which names no test: the page that loaded it keys it
        Report.side(page).find(UnifiedListItem.class).withAttribute("role", "option").withAttribute("data-i", "1").click();
        assertThat(evidence(page).find(UnifiedLink.class).withText("steps/001.tree.txt")).exists();
        assertThat(evidence(page).find(UnifiedContainer.class).withAttribute("role", "treeitem").withClassName("target"))
                .hasTextContaining("Button");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("Runs compared open on their To-dos, and a difference shows both runs parting, with the Parity Check's hint")
    void runsComparedOpenOnTheirToDos(UnifiedPage page, ComparedRuns.Runs runs) {
        Path vaadin8 = runs.run("vaadin8", "vaadin8", scenario("vaadin8", "passed", "", "", OPEN + """
                ,
                {"type": "step", "index": "2", "number": 2, "text": "click button “Save”", "verb": "click", "status": "passed"},
                {"type": "step", "index": "3", "number": 3, "text": "see notification “Saved”", "verb": "see", "status": "passed"}"""));
        Path playwright = runs.run("playwright", "playwright", scenario("playwright", "failed", "", """
                 "failure": {"type": "com.vaadin.testing.unified.UnifiedAssertionError", "stepIndex": "2",
                             "expected": "exactly one button with text “Save”", "found": "none",
                             "nearMisses": ["button “Save all”"],
                             "suggestion": "find(UnifiedButton.class).withText(\\"Save all\\")"},""", OPEN + """
                ,
                {"type": "step", "index": "2", "number": 2, "text": "click button “Save”", "verb": "click", "status": "failed"}"""));
        assertEquals(0, runs.compare(vaadin8, playwright));
        page.navigate("report.html");

        assertThat(page.find(UnifiedParagraph.class).withId("headline")).hasText("1 test differs on another Testing Tool. 1 thing to do.");
        assertThat(page.find(UnifiedParagraph.class).withClassName("g-sub")).hasTextContaining("on Vaadin 8 and Playwright");
        // the same To do list as a run's: what to do, its kind in words, its test on its Testing Tool, why
        assertEquals(1, Report.toDoRows(page).size());
        UnifiedListItem todo = Report.toDoRows(page).get(0);
        assertThat(todo.find(UnifiedHeading.class)).hasText("1. Make a test end the same on Vaadin 8");
        assertThat(todo.find(UnifiedSpan.class).withClassName("g-kind")).hasText("Differs on another Testing Tool");
        assertThat(todo.find(UnifiedContainer.class).withClassName("g-where")).hasTextContaining("on Playwright");
        assertThat(todo.find(UnifiedContainer.class).withClassName("g-reason")).hasTextContaining("Passes on Vaadin 8, fails on Playwright at step 2");
        assertThat(todo.find(UnifiedLink.class).withText("Start →")).exists();
        // its view, on the map
        page.find(UnifiedLink.class).withId("map-link").click();
        assertThat(page.find(UnifiedSection.class).withAccessibleName("People").find(UnifiedLink.class)).hasTextContaining("Passes on Vaadin 8");
        Report.back(page).click();

        todo.find(UnifiedLink.class).withText("Start →").click();
        UnifiedContainer card = Report.card(page);
        assertThat(card.find(UnifiedParagraph.class).withTextContaining("It ran on"))
                .hasTextContaining("It ran on Vaadin 8 and on Playwright, in a Parity Check, and passed on Vaadin 8, failed on Playwright");

        card.find(UnifiedNativeButton.class).withText("Next: See it →").click();
        UnifiedSection reference = side(card, "Vaadin 8");
        UnifiedSection other = side(card, "Playwright");
        // each in the shared steps list (#1094): Playwright fails at step 2 and stops, so they part at step 3, where
        // Vaadin 8 runs on
        assertThat(reference.find(UnifiedHeading.class)).hasTextContaining("reference · passed");
        assertThat(other.find(UnifiedHeading.class)).hasTextContaining("failed at step 2");
        assertThat(other.find(UnifiedListItem.class).withClassName("fails")).hasTextContaining("click button “Save”");
        assertThat(other.find(UnifiedListItem.class).withClassName("fails")).hasTextContaining("✘ failed");
        assertThat(other.find(UnifiedListItem.class).withClassName("part")).hasTextContaining("no more steps");
        assertThat(other.find(UnifiedListItem.class).withClassName("part")).hasTextContaining("⑂ the runs part here");
        assertThat(reference.find(UnifiedListItem.class).withClassName("part")).hasTextContaining("see notification “Saved”");
        assertThat(reference.find(UnifiedListItem.class).withClassName("part")).hasTextContaining("⑂ the runs part here");
        assertThat(reference.find(UnifiedListItem.class)).hasCount(3);
        assertThat(other.find(UnifiedParagraph.class).withText("Step 3 didn’t run.")).exists();
        assertThat(card.find(UnifiedParagraph.class).withClassName("g-hint")).hasTextContaining("keep the Vaadin 8 app's visible texts");
        // each side opens its own run, and the browser's Back brings the Compare page back as it was (#1142)
        reference.find(UnifiedLink.class).withText("This test on Vaadin 8 →").click();
        assertThat(Report.side(page)).hasTextContaining("On Vaadin 8");
        assertThat(page).hasUrlContaining("unified-evidence-vaadin8");
        assertThat(Report.back(page)).hasText("← Back to the to-do");
        page.goBack();
        assertThat(side(Report.card(page), "Vaadin 8")).exists();

        // Recheck: both Testing Tools again, the migrated app compared with Vaadin 8
        Report.stage(page, 3).click();
        Report.card(page).find(ReportButton.class).showingItsLine().click();
        LineToRun line = Report.lineToRun(Report.card(page));
        assertThat(line).hasTextContaining("-Dvaadin.testing.tool=vaadin8 -Dvaadin.testing.evidence-dir=target/unified-recheck/vaadin8; ");
        assertTrue(line.getText().endsWith("-Dvaadin.testing.user-steps.compare-dir=target/unified-recheck/vaadin8"), line.getText());
        assertThat(Report.card(page)).hasTextContaining("target/unified-recheck/playwright/report.html");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("Two Testing Tools are one table of tests and runs, whose difference opens both runs parting at the same step")
    void twoTestingToolsAreOneTable(UnifiedPage page, ComparedRuns.Runs runs) {
        browserlessAndPlaywright(runs);
        page.navigate("report.html");

        // Compare in the main menu, its count in words, and a link to it under the To-dos
        assertThat(Report.menuCount(page, "compare")).hasText("1 difference");
        assertThat(page.find(UnifiedLink.class).withId("compare-link")).hasTextContaining("1 difference");
        Report.menu(page, "compare").click();
        assertThat(Report.title(page)).hasText("Compare two Testing Tools");
        assertThat(Report.intro(page)).hasTextContaining("Every test on each of two Testing Tools, one row each, the reference first.");
        assertThat(Report.crumbs(page)).hasItems("Compare");
        assertThat(page.find(UnifiedParagraph.class).withClassName("cmp-sentence"))
                .hasText("2 tests ran on both. 1 ends the same; 1 ends differently. 1 test ran on Browserless only, so it can’t be compared.");
        NativeTable table = page.find(NativeTable.class);
        assertEquals(List.of("Test", "Browserless\nreference · no browser", "Playwright", "Both runs"), table.getColumnHeaders());

        // Only differences: the one test that differs, highlighted, with what its To-do says
        UnifiedNativeButton onlyDifferences = page.find(UnifiedNativeButton.class).withId("only-differences");
        assertThat(onlyDifferences.withAttribute("aria-pressed", "true")).hasText("Only differences 1");
        UnifiedNativeButton all = page.find(UnifiedNativeButton.class).withId("all-tests");
        assertThat(all).hasText("All 3");
        NativeTableRow diff = table.find(NativeTableRow.class).withClassName("diff");
        assertThat(table.find(NativeTableRow.class).withClassName("same")).doesNotExist();
        assertTrue(diff.getHeader().startsWith("Editing a person\nEditPersonTest › edits\nPasses on Browserless, fails on Playwright at step 3"),
                diff.getHeader());
        assertEquals(List.of("✓ passed", "✘ failed at step 3", "See both →"), diff.getCells());

        // All: every test, the one that ran on Browserless only not run on Playwright
        all.click();
        assertThat(table.find(NativeTableRow.class).withClassName("same")).hasCount(2);
        List<NativeTableRow> rows = table.rows();
        assertEquals(3, rows.size());
        assertEquals(List.of("✓ passed", "✓ passed", ""), rows.get(1).getCells());
        assertEquals(List.of("✓ passed", "not run", ""), rows.get(2).getCells());

        // a cell opens Test details for that test on that run, whose Back returns to Compare
        diff.find(UnifiedLink.class).withTextContaining("failed at step 3").click();
        assertThat(Report.side(page)).hasTextContaining("On Playwright");
        assertThat(page).hasUrlContaining("unified-evidence-playwright");
        assertThat(Report.crumbs(page)).hasItems("Compare", "Test details");
        assertThat(Report.back(page)).hasText("← Back to Compare");
        Report.back(page).click();
        // All, as it was left
        assertThat(table.find(NativeTableRow.class).withClassName("same")).hasCount(2);
        onlyDifferences.click();
        assertThat(table.find(NativeTableRow.class).withClassName("same")).doesNotExist();

        // See both: the To-do's Both runs, each run a panel of its steps, parting at step 2 in both
        diff.find(UnifiedLink.class).withText("See both →").click();
        assertThat(Report.tab(page, "both").withAttribute("aria-selected", "true")).hasText("Both runs");
        assertThat(page).hasUrlContaining("tab=both");
        assertThat(Report.crumbs(page)).hasItems("Compare", "1. Make a test end the same on Browserless");
        assertThat(Report.current(Report.menu(page, "compare"))).exists();
        UnifiedContainer card = Report.card(page);
        assertThat(card.find(UnifiedParagraph.class).withText("The runs take the same steps up to step 1, then part at step 2.")).exists();
        for (String tool : List.of("Browserless", "Playwright")) {
            UnifiedListItem part = side(card, tool).find(UnifiedListItem.class).withClassName("part");
            assertThat(part).hasCount(1);
            assertThat(part.find(UnifiedSpan.class).withClassName("num")).hasText("2");
            assertThat(part).hasTextContaining("⑂ the runs part here");
            assertThat(side(card, tool).find(UnifiedLink.class).withText("This test on " + tool + " →")).exists();
        }
        assertThat(side(card, "Browserless").find(UnifiedListItem.class).withClassName("part")).hasTextContaining("click button “Save”");
        assertThat(side(card, "Playwright").find(UnifiedListItem.class).withClassName("part")).hasTextContaining("click button “Save all”");
        assertThat(side(card, "Playwright").find(UnifiedListItem.class).withClassName("fails")).hasTextContaining("Expected notification “Saved”, found none.");
        // each panel opens that test on that run; Back returns to the To-do, and the To-do's Back to Compare
        side(card, "Browserless").find(UnifiedLink.class).withText("This test on Browserless →").click();
        assertThat(Report.side(page)).hasTextContaining("On Browserless");
        assertThat(page).hasUrlContaining("unified-evidence-browserless");
        Report.back(page).click();
        assertThat(side(Report.card(page), "Browserless")).exists();
        assertThat(Report.back(page)).hasText("← Back to Compare");
        Report.back(page).click();
        assertThat(page.find(NativeTable.class)).exists();
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("Two runs compared show the one test that ends differently, and the step where the runs part")
    void comparesTwoRuns(UnifiedPage page, ComparedRuns.Runs runs) {
        // the report's Product Video "Compare runs" (#1110): drawn only when recorded
        ProductVideo video = ProductVideo.of(page).saveAs(Path.of("target/product-videos/compare-runs.webm"));
        video.title("Compare runs", "The same tests on two Testing Tools, and where the runs part");
        browserlessAndPlaywright(runs);
        page.navigate("report.html");

        video.narrate("The same tests ran on Browserless and on Playwright. One report compares both runs.");
        UnifiedLink compare = Report.menu(page, "compare");
        ProductVideoClips.click(video, compare, compare::click, "1 difference",
                "Compare shows every test on both runs.");
        assertThat(Report.title(page)).hasText("Compare two Testing Tools");
        NativeTableRow diff = page.find(NativeTable.class).find(NativeTableRow.class).withClassName("diff");
        assertThat(diff).hasTextContaining("Passes on Browserless, fails on Playwright at step 3");
        try (var row = video.annotate(diff, "Ends differently")) {
            // held longer than its reading time: spoken, it runs past it
            video.narrate("Only differences: one test passes on Browserless, and fails on Playwright.",
                    Duration.ofSeconds(5));
        }

        UnifiedLink both = diff.find(UnifiedLink.class).withText("See both →");
        video.narrate("See both puts the two runs side by side.", Duration.ofSeconds(3));
        ProductVideoClips.click(video, both, both::click, "", "");
        UnifiedContainer card = Report.card(page);
        assertThat(card.find(UnifiedParagraph.class)
                .withText("The runs take the same steps up to step 1, then part at step 2.")).exists();
        UnifiedListItem part = side(card, "Playwright").find(UnifiedListItem.class).withClassName("part");
        assertThat(part).hasTextContaining("click button “Save all”");
        // the runs' steps fill the bottom of the page: the caption goes to the top
        video.captionsAt(ProductVideo.CaptionPlace.TOP);
        video.narrate("They take the same steps up to step 1, then part at step 2.");
        try (var where = video.annotate(part, "Clicks “Save all”, not “Save”")) {
            video.narrate("On Playwright, the test clicked another button. That is where to look.");
        }
        video.endNarration();
        video.outro("Compare runs", "Read where the runs part");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    /**
     * Two Testing Tools' runs of one app, compared, Browserless the reference: {@code EditPersonTest} passes on
     * Browserless and fails on Playwright, whose step 2 clicks another button; one more test runs the same on both, and
     * one ran on Browserless only.
     */
    private static void browserlessAndPlaywright(ComparedRuns.Runs runs) {
        String save = """
                ,
                {"type": "step", "index": "2", "number": 2, "text": "click button “Save”", "verb": "click", "status": "passed"},
                {"type": "step", "index": "3", "number": 3, "text": "see notification “Saved”", "verb": "see", "status": "passed"}""";
        Path browserless = runs.run("browserless", "browserless", scenario("browserless", "passed", "", "", OPEN + save));
        Path playwright = runs.run("playwright", "playwright", scenario("playwright", "failed", "", """
                 "failure": {"type": "com.vaadin.testing.unified.UnifiedAssertionError", "stepIndex": "3",
                             "expected": "notification “Saved”", "found": "none"},""", OPEN + """
                ,
                {"type": "step", "index": "2", "number": 2, "text": "click button “Save all”", "verb": "click", "status": "passed"},
                {"type": "step", "index": "3", "number": 3, "text": "see notification “Saved”", "verb": "see", "status": "failed"}"""));
        // a test that runs the same on both, and one that ran on Browserless only
        runs.test(browserless, "PeopleTest/lists", scenario("PeopleTest", "lists", "Listing people", "browserless", "passed", "", "", OPEN));
        runs.test(playwright, "PeopleTest/lists", scenario("PeopleTest", "lists", "Listing people", "playwright", "passed", "", "", OPEN));
        runs.test(browserless, "PeopleTest/sorts", scenario("PeopleTest", "sorts", "Sorting people", "browserless", "passed", "", "", OPEN));
        assertEquals(0, runs.compare(browserless, playwright));
    }

    /** A run's panel in See it's Both runs. */
    private static UnifiedSection side(UnifiedContainer card, String run) {
        return card.find(UnifiedSection.class).withAccessibleName("On " + run);
    }

    private static UnifiedSection evidence(UnifiedPage page) {
        return page.find(UnifiedSection.class).withAccessibleName("The step’s evidence");
    }
}
