package com.vaadin.testing.unified.reportit;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static com.vaadin.testing.unified.reportit.ComparedRuns.Runs.OPEN;
import static com.vaadin.testing.unified.reportit.ComparedRuns.Runs.scenario;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.BaseUrl;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedContainer;
import com.vaadin.testing.unified.component.UnifiedHeading;
import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.component.UnifiedListItem;
import com.vaadin.testing.unified.component.UnifiedNativeButton;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedSection;
import com.vaadin.testing.unified.component.UnifiedSpan;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Runs of one Testing Tool at two Viewports compared (#1094, #1097), opened from disk: the Compare page says in words
 * what each size did, what a size loses is a To-do on its view, and each measuring point shows both sizes.
 */
@UnifiedUITest
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
@ExtendWith(ComparedRuns.class)
@BaseUrl(provider = ComparedRuns.class)
class ComparedViewportsTest {

    private static final String DESKTOP = "\"viewport\": {\"name\": \"desktop\", \"width\": 1280, \"height\": 720, \"fixed\": false},";
    private static final String PHONE = "\"viewport\": {\"name\": \"phone\", \"width\": 375, \"height\": 667, \"fixed\": false},";

    @Test
    @DisplayName("Viewports are the Compare page, whose cells say in words what each size did and open that run")
    void viewportsAreTheComparePage(UnifiedPage page, ComparedRuns.Runs runs) {
        String desktopSteps = """
                {"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open", "status": "passed",
                 "layout": {"point": 1, "screenshot": "layout/001.png", "findings": [],
                  "components": [{"line": "button “Save”", "reach": "visible"}, {"line": "button “Menu”", "reach": "visible"},
                                 {"line": "button “Export”", "reach": "visible"}]}},
                {"type": "step", "index": "2", "number": 2, "text": "click side nav item “Plan”", "verb": "click", "status": "passed"}""";
        String phoneSteps = """
                {"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open", "status": "passed",
                 "layout": {"point": 1, "screenshot": "layout/001.png",
                  "findings": [{"kind": "scroll", "text": "the page scrolls sideways by 40 px", "box": [0, 0, 375, 667]}],
                  "components": [{"line": "button “Save”", "reach": "visible"},
                                 {"line": "button “Menu”", "reach": "hidden", "by": "the AppLayout drawer"}]}},
                {"type": "step", "index": "2", "number": 2, "text": "open the drawer", "verb": "open", "status": "failed"}""";
        Path desktop = runs.run("desktop", "playwright", scenario("playwright", "passed", DESKTOP, "", desktopSteps));
        Path phone = runs.run("phone", "playwright", scenario("playwright", "failed", PHONE, "", phoneSteps));
        // a test that runs the same at both sizes
        runs.test(desktop, "PeopleTest/lists", scenario("PeopleTest", "lists", "Listing people", "playwright", "passed", DESKTOP, "", OPEN));
        runs.test(phone, "PeopleTest/lists", scenario("PeopleTest", "lists", "Listing people", "playwright", "passed", PHONE, "", OPEN));
        runs.png(desktop, "EditPersonTest/edits/layout/001.png", 640, 360);
        runs.png(phone, "EditPersonTest/edits/layout/001.png", 375, 667);
        assertEquals(0, runs.compare(desktop, phone));
        assertFalse(Files.exists(desktop.getParent().resolve("compared/viewport-comparison.html")));
        // the Viewports table of before is the Compare page now (#1094): its old link opens it
        page.navigate("report.html#view=viewports-playwright");

        assertThat(Report.title(page)).hasText("Compare 2 Viewports on Playwright");
        // its line of what it is for and what to do next, its words underlined (#1084)
        assertThat(Report.intro(page)).hasTextContaining("Next: pick a cell to open that test on that run");
        assertEquals(List.of("Test", "Viewport", "Layout Finding"), terms(Report.intro(page).find(UnifiedSpan.class).withClassName("term").all()));
        // runs compared at Viewports have something to compare: Compare in the main menu, with its count in words (#1081)
        assertThat(Report.menuCount(page, "compare")).hasText("1 difference");
        assertThat(Report.current(Report.menu(page, "compare"))).exists();
        assertThat(Report.crumbs(page)).hasItems("Compare");
        assertThat(page.find(UnifiedParagraph.class).withClassName("cmp-sentence"))
                .hasText("2 tests ran at both sizes. 1 ends the same; 1 ends differently.");
        NativeTable table = page.find(NativeTable.class);
        assertEquals(List.of("Test", "desktop 1280 × 720\nreference · the widest", "phone 375 × 667\non Playwright", "Both runs"),
                table.getColumnHeaders());

        // only the test that differs, highlighted, its cells in words, with its Layout Finding beside
        assertEquals(1, table.rows().size());
        NativeTableRow diff = table.find(NativeTableRow.class).withClassName("diff");
        assertEquals(List.of("✓ passed", "✘ failed at step 2 · lost a component · 1 Layout Finding · other steps from step 2",
                "See both →"), diff.getCells());

        // All: every test
        page.find(UnifiedNativeButton.class).withId("all-tests").click();
        assertThat(table.find(NativeTableRow.class).withClassName("same")).exists();
        assertEquals(2, table.rows().size());
        assertEquals(List.of("✓ passed", "✓ passed", ""), table.rows().get(1).getCells());

        // a cell opens that test at that Viewport, Back returns to the Compare page as it was
        diff.find(UnifiedLink.class).withTextContaining("failed at step 2").click();
        assertThat(Report.side(page)).hasTextContaining("phone 375 × 667");
        assertThat(page).hasUrlContaining("unified-evidence-phone");
        assertThat(Report.crumbs(page)).hasItems("Compare", "Test details");
        Report.back(page).click();
        assertThat(table.find(NativeTableRow.class).withClassName("same")).exists();

        // See both: the lost button's To-do, on both sizes, from where it comes back to Compare
        diff.find(UnifiedLink.class).withText("See both →").click();
        UnifiedContainer card = Report.card(page);
        assertEquals(2, card.find(UnifiedContainer.class).withClassName("g-shots").find(NativeImage.class).all().size());
        assertThat(Report.tab(page, "sizes").withAttribute("aria-selected", "true")).hasText("Both sizes");
        assertThat(Report.back(page)).hasText("← Back to Compare");
        Report.tab(page, "both").click();
        UnifiedSection widest = card.find(UnifiedSection.class).withAccessibleName("On desktop 1280 × 720");
        UnifiedSection phoneSide = card.find(UnifiedSection.class).withAccessibleName("On phone 375 × 667");
        assertThat(widest.find(UnifiedHeading.class)).hasTextContaining("desktop 1280 × 720");
        assertThat(phoneSide.find(UnifiedListItem.class).withClassName("part")).hasTextContaining("open the drawer");
        assertThat(widest.find(UnifiedListItem.class).withClassName("part")).hasTextContaining("click side nav item “Plan”");
        Report.back(page).click();
        assertThat(page.find(NativeTable.class)).exists();
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("A Viewport cell and a Viewport To-do show every point at each size, what is lost explained, and where the steps part")
    void everyPointAtEachSize(UnifiedPage page, ComparedRuns.Runs runs) {
        String desktopSteps = """
                {"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open", "status": "passed",
                 "layout": {"point": 1, "screenshot": "layout/001.png", "findings": [],
                  "components": [{"line": "button “Save”", "reach": "visible"}, {"line": "button “Menu”", "reach": "visible"},
                                 {"line": "button “Export”", "reach": "visible"}]}},
                {"type": "step", "index": "2", "number": 2, "text": "click button “Edit”", "verb": "click", "status": "passed",
                 "layout": {"point": 2, "screenshot": "layout/002.png", "findings": [],
                  "components": [{"line": "button “Pay”", "reach": "visible"}]}},
                {"type": "step", "index": "3", "number": 3, "text": "click side nav item “Plan”", "verb": "click", "status": "passed",
                 "layout": {"point": 3, "findings": [], "components": []}}""";
        String phoneSteps = """
                {"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open", "status": "passed",
                 "layout": {"point": 1, "screenshot": "layout/001.png",
                  "findings": [{"kind": "scroll", "text": "the page scrolls sideways by 40 px", "box": [0, 0, 375, 667]}],
                  "components": [{"line": "button “Save”", "reach": "visible"},
                                 {"line": "button “Menu”", "reach": "hidden", "by": "the AppLayout drawer"}]}},
                {"type": "step", "index": "2", "number": 2, "text": "click button “Edit”", "verb": "click", "status": "passed",
                 "layout": {"point": 2, "screenshot": "layout/002.png", "findings": [],
                  "components": [{"line": "button “Pay”", "reach": "clipped", "by": "div.footer"}]}},
                {"type": "step", "index": "3", "number": 3, "text": "open the drawer", "verb": "open", "status": "passed",
                 "layout": {"point": 3, "findings": [], "components": []}}""";
        Path desktop = runs.run("desktop", "playwright", scenario("playwright", "passed", DESKTOP, "", desktopSteps));
        Path phone = runs.run("phone", "playwright", scenario("playwright", "passed", PHONE, "", phoneSteps));
        for (String n : List.of("001", "002")) {
            runs.png(desktop, "EditPersonTest/edits/layout/" + n + ".png", 640, 360);
            runs.png(phone, "EditPersonTest/edits/layout/" + n + ".png", 375, 667);
        }
        assertEquals(0, runs.compare(desktop, phone));

        // a Compare cell at a Viewport: Test details at that size, At each Viewport in its side panel (#1097)
        page.navigate("report.html#view=compare");
        page.find(NativeTable.class).rows().get(0).find(UnifiedLink.class).withTextContaining("passed but lost 2 components").click();
        UnifiedSection part = Report.side(page).find(UnifiedSection.class).withClassName("vp-part");
        assertThat(part.find(UnifiedHeading.class)).hasText("At each Viewport");
        assertEquals(List.of("Viewport", "Layout Finding", "Step"), terms(part.find(UnifiedSpan.class).withClassName("term").all()));
        List<NativeDetails> points = part.find(NativeDetails.class).withClassName("vp-point").all();
        assertEquals(3, points.size());
        // every measuring point, with its step
        assertTrue(points.get(0).getSummaryText().startsWith("Point 1 · step 1: open People"), points.get(0).getSummaryText());
        assertTrue(points.get(1).getSummaryText().startsWith("Point 2 · step 2: click button “Edit”"), points.get(1).getSummaryText());
        assertTrue(points.get(2).getSummaryText().startsWith("Point 3 · step 3: click side nav item “Plan”"), points.get(2).getSummaryText());
        // point 1: its Layout Finding, the lost button and the one the AppLayout drawer hides, explained, not lost
        assertThat(points.get(0).find(UnifiedListItem.class).withClassName("finding")).hasText("⚠ the page scrolls sideways by 40 px at phone 375 × 667");
        assertThat(points.get(0).find(UnifiedListItem.class).withClassName("lost")).hasText("− button “Export” missing at phone 375 × 667, needs review");
        assertThat(points.get(0).find(UnifiedListItem.class).withClassName("explained"))
                .hasTextContaining("◌ button “Menu” hidden in the AppLayout drawer at phone 375 × 667: explained");
        List<NativeImage> shots = points.get(0).find(NativeImage.class).all();
        assertEquals(2, shots.size());
        assertThat(points.get(0).find(UnifiedContainer.class).withClassName("vp-shots")).hasTextContaining("desktop 1280 × 720 (widest)");
        page.waitUntil(() -> shots.get(1).isLoaded());
        // the phone's screenshot, read from its run's directory
        assertEquals(375, shots.get(1).getNaturalWidth());
        assertThat(points.get(1).find(UnifiedListItem.class).withClassName("lost")).hasText("− button “Pay” clipped by div.footer at phone 375 × 667, needs review");
        // the step where the sizes' steps part, and the point after it, not compared
        assertThat(part.find(UnifiedParagraph.class).withClassName("vp-fork")).hasText("⑂ At phone 375 × 667 the steps part from the widest’s at step 3:"
                + " open the drawer where the widest has click side nav item “Plan”. The points after it aren’t compared at phone 375 × 667.");
        assertThat(points.get(2)).hasTextContaining("not compared");
        // a point's step picks it
        points.get(1).find(UnifiedNativeButton.class).withClassName("vp-step").click();
        assertThat(page.find(UnifiedHeading.class).withText("After step 2 of 3: click button “Edit”")).exists();
        assertThat(Report.side(page).find(UnifiedListItem.class).withAttribute("role", "option").withAttribute("aria-selected", "true"))
                .hasTextContaining("click button “Edit”");

        // See both: the Viewport's To-do, Both sizes: the same part, the point it is about open, the others folded
        Report.back(page).click();
        page.find(NativeTable.class).rows().get(0).find(UnifiedLink.class).withText("See both →").click();
        UnifiedSection sizes = Report.card(page).find(UnifiedSection.class).withClassName("vp-part");
        assertThat(Report.tab(page, "sizes").withAttribute("aria-selected", "true")).hasText("Both sizes");
        assertThat(sizes.find(UnifiedHeading.class)).hasText("At each Viewport");
        assertThat(sizes.find(NativeDetails.class).withClassName("vp-point")).hasCount(3);
        NativeDetails about = sizes.find(NativeDetails.class).withClassName("vp-point").opened();
        assertThat(about).hasCount(1);
        assertThat(about.find(UnifiedListItem.class).withClassName("lost")).hasTextContaining("at phone 375 × 667, needs review");
        List<NativeDetails> all = sizes.find(NativeDetails.class).withClassName("vp-point").all();
        assertThat(all.get(0).find(UnifiedListItem.class).withClassName("explained")).hasTextContaining("button “Menu”");
        assertThat(sizes.find(UnifiedParagraph.class).withClassName("vp-fork")).hasTextContaining("at step 3: open the drawer");
        assertThat(all.get(2)).hasTextContaining("not compared");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("What a Viewport loses is a To-do on its view, whose coach shows the widest and that size")
    void whatAViewportLosesIsAToDo(UnifiedPage page, ComparedRuns.Runs runs) {
        String measured = """
                {"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open", "status": "passed",
                 "layout": {"point": 1, "screenshot": "layout/001.png", "findings": [%s], "components": [%s]}}""";
        Path desktop = runs.run("desktop", "playwright", scenario("playwright", "passed", DESKTOP, "",
                measured.formatted("", "{\"line\": \"button “Pay”\", \"reach\": \"visible\"}")));
        Path phone = runs.run("phone", "playwright", scenario("playwright", "passed", PHONE, "",
                measured.formatted("", "{\"line\": \"button “Pay”\", \"reach\": \"clipped\", \"by\": \"div.footer\"}")));
        runs.png(desktop, "EditPersonTest/edits/layout/001.png", 640, 360);
        runs.png(phone, "EditPersonTest/edits/layout/001.png", 375, 667);
        assertEquals(0, runs.compare(desktop, phone));
        page.navigate("report.html");

        UnifiedListItem todo = Report.toDoRows(page).get(0);
        assertThat(todo.find(UnifiedContainer.class).withClassName("g-reason")).hasTextContaining("button “Pay” clipped by div.footer at phone 375 × 667");
        assertThat(todo.find(UnifiedHeading.class)).hasText("1. Keep a component within reach at phone 375 × 667");
        assertThat(todo.find(UnifiedSpan.class).withClassName("g-kind")).hasText("Lost at a Viewport");

        todo.find(UnifiedLink.class).withText("Start →").click();
        Report.card(page).find(UnifiedNativeButton.class).withText("Next: See it →").click();
        UnifiedContainer shots = Report.card(page).find(UnifiedContainer.class).withClassName("g-shots");
        List<NativeImage> images = shots.find(NativeImage.class).all();
        assertEquals(2, images.size());
        assertThat(shots).hasTextContaining("desktop 1280 × 720 (widest)");
        assertThat(shots).hasTextContaining("phone 375 × 667");
        page.waitUntil(() -> images.get(0).isLoaded() && images.get(1).isLoaded());
        // each screenshot, read from its run's directory
        assertEquals(640, images.get(0).getNaturalWidth());
        assertEquals(375, images.get(1).getNaturalWidth());
        assertThat(Report.card(page).find(UnifiedListItem.class).withClassName("lost")).hasTextContaining("button “Pay”");

        // every test at every Viewport, on the Compare page
        Report.card(page).find(UnifiedLink.class).withAttribute("data-view-link", "compare").click();
        assertThat(page.find(NativeTable.class)).exists();

        page.navigate("report.html#todo=1&stage=3");
        Report.card(page).find(ReportButton.class).showingItsLine().click();
        LineToRun line = Report.lineToRun(Report.card(page));
        assertThat(line).hasTextContaining("-Dvaadin.testing.viewport=phone:375x667");
        assertThat(line).hasTextContaining("CompareRuns");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    private static List<String> terms(List<UnifiedSpan> words) {
        return words.stream().map(w -> w.element().getAttribute("data-term")).toList();
    }
}
