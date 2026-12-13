package com.vaadin.testing.unified.reportit;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.BaseUrl;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedAside;
import com.vaadin.testing.unified.component.UnifiedContainer;
import com.vaadin.testing.unified.component.UnifiedDetails;
import com.vaadin.testing.unified.component.UnifiedHeading;
import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.component.UnifiedList;
import com.vaadin.testing.unified.component.UnifiedListItem;
import com.vaadin.testing.unified.component.UnifiedNativeButton;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedSection;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.component.UnifiedVideo;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * A To-do's coach (ADR 0041), opened from disk: its four stages, the parts it shares with Test details (#1083), and
 * the way back to where it was opened from.
 */
@UnifiedUITest
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
@ExtendWith(DiskReport.class)
@BaseUrl(provider = DiskReport.class)
class CoachTest {

    @Test
    @DisplayName("A To-do's coach walks its test through Understand, See it, Fix and Recheck, from disk")
    void walksItsTestThrough(UnifiedPage page) {
        page.navigate("report.html#todo=1");
        UnifiedContainer card = Report.card(page);
        assertThat(card.find(UnifiedParagraph.class).withTextContaining("checks that")).hasTextContaining("CheckoutTest › pays checks that A guest pays");
        UnifiedSection failure = card.find(UnifiedSection.class).withAccessibleName("The failure");
        assertThat(failure).hasTextContaining("Failed at step 2 of 2");
        assertThat(failure).hasTextContaining("click button “Pay”");
        // the coach says it is experimental too
        assertThat(page.find(UnifiedParagraph.class).withClassName("g-experimental")).isVisible();

        // the stages are a wizard's: each with what it is for, the current one marked, those before it seen, not done
        assertThat(Report.stage(page, 0)).hasText("1. Understand What went wrong");
        assertThat(Report.stage(page, 1)).hasTextContaining("2. See it");
        assertThat(Report.stage(page, 2)).hasTextContaining("3. Fix");
        assertThat(Report.stage(page, 3)).hasTextContaining("4. Recheck");
        assertThat(Report.stage(page, 0).withAttribute("aria-current", "step")).exists();

        card.find(UnifiedNativeButton.class).withText("Next: See it →").click();
        assertThat(Report.stage(page, 1).withAttribute("aria-current", "step")).exists();
        assertThat(page).hasFragment("todo=1&stage=1");
        assertThat(Report.stage(page, 0).withClassName("seen")).exists();
        assertThat(Report.stage(page, 1).withClassName("on")).exists();
        assertThat(Report.stage(page, 2).withClassName("seen")).doesNotExist();
        assertThat(Report.stage(page, 3).withClassName("seen")).doesNotExist();
        UnifiedListItem marked = card.find(UnifiedList.class).withAccessibleName("User Steps").find(UnifiedListItem.class).withClassName("fails");
        assertThat(marked).hasTextContaining("click button “Pay”");
        // no video: the page at the failing step is the failure's screenshot, and the Video tab offers to record one
        UnifiedNativeButton pageTab = Report.tab(page, "page");
        assertThat(pageTab).hasText("The page at step 2: screenshot");
        pageTab.click();
        assertThat(Report.shot(card).find(NativeImage.class).withAttribute("src", "CheckoutTest/pays/failure.png")).exists();
        Report.tab(page, "video").click();
        assertThat(card.find(UnifiedParagraph.class).withTextContaining("This run kept no video")).exists();

        card.find(UnifiedNativeButton.class).withText("Next: Fix →").click();
        card.find(ReportButton.class).showingItsLine().click();
        assertThat(card.find(UnifiedParagraph.class).withText("Copy it. Paste it to your AI Agent, in the project:")).exists();
        LineToRun ask = Report.lineToRun(card);
        assertThat(ask).hasTextContaining("CheckoutTest#pays");
        assertThat(ask).hasTextContaining("change nothing yet");

        card.find(UnifiedNativeButton.class).withText("Next: Recheck →").click();
        card.find(ReportButton.class).showingItsLine().click();
        assertThat(card.find(UnifiedParagraph.class).withText("Copy it. Run it in the project:")).exists();
        assertThat(Report.lineToRun(card)).hasText("mvn test -Dtest='CheckoutTest#pays'");
        card.find(UnifiedNativeButton.class).withText("Next To-do: Fix a failing test →").click();
        assertThat(Report.stage(page, 0).withAttribute("aria-current", "step")).exists();
        assertThat(Report.crumbs(page)).hasItems("To do", "2. Fix a failing test");
        assertThat(page).hasFragment("todo=2");

        page.pressKey("Escape");
        assertThat(page.find(UnifiedParagraph.class).withId("headline")).exists();
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("A Did you mean offers its decision, and the video marks the failing step")
    void aDidYouMean(UnifiedPage page) {
        page.navigate("report.html#todo=2&stage=1&tab=view");
        UnifiedSpan hit = page.find(UnifiedContainer.class).withClassName("g-tab").find(UnifiedSpan.class).withClassName("hit");
        assertThat(hit).hasCount(1);
        assertThat(hit).hasTextContaining("text field “Email”");

        Report.tab(page, "video").click();
        UnifiedList chapters = page.find(UnifiedList.class).withClassName("g-chapters");
        assertThat(chapters.find(UnifiedNativeButton.class)).hasCount(2);
        UnifiedNativeButton failing = chapters.find(UnifiedNativeButton.class).withClassName("bad");
        assertThat(failing).hasTextContaining("fill text field “E-mail” with “ann@example.com”");
        assertThat(failing).hasTextContaining("failed here");
        UnifiedVideo video = page.find(UnifiedVideo.class);
        assertThat(video).isLoaded();
        assertTrue(video.getDuration() > 1, "its length: " + video.getDuration());
        // the failing step marked on the timeline
        assertThat(page.find(UnifiedContainer.class).withClassName("g-timeline").find(UnifiedContainer.class).withClassName("bad")).hasCount(1);
        assertThat(page.find(UnifiedNativeButton.class).withText("Replay before step 2")).exists();
        chapters.find(UnifiedNativeButton.class).withTextContaining("open Sign Up").click();
        page.waitUntil(() -> video.getCurrentTime() < 0.1);
        assertThat(chapters.find(UnifiedNativeButton.class).withTextContaining("open Sign Up").withAttribute("aria-pressed", "true")).exists();

        Report.card(page).find(UnifiedNativeButton.class).withText("Next: Fix →").click();
        UnifiedNativeButton changeTheTest = page.find(UnifiedNativeButton.class).withText("“Email” is right: change the test");
        assertThat(changeTheTest).exists();
        assertThat(page.find(UnifiedNativeButton.class).withText("“E-mail” is right: change the application back")).exists();
        changeTheTest.click();
        assertThat(Report.card(page).find(UnifiedParagraph.class).withTextContaining("ApplyDidYouMean")).exists();
        assertThat(Report.lineToRun(Report.card(page))).hasTextContaining("rewrite.activeRecipes");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("A To-do's page and a test's details say where they are, and Back returns to the coach it came from")
    void whereTheyAreAndBack(UnifiedPage page) {
        page.navigate("report.html#todo=2&stage=1&tab=steps");
        assertThat(Report.card(page)).exists();
        assertThat(Report.crumbs(page)).hasItems("To do", "2. Fix a failing test");
        assertThat(Report.back(page)).hasText("← Back to the To do list");
        // a To-do's page is under To do
        assertThat(Report.current(Report.menu(page, "home"))).exists();

        UnifiedLink details = page.find(UnifiedLink.class).withId("open-details");
        assertThat(details).hasText("Open the full test details");
        details.click();
        UnifiedAside side = Report.side(page);
        assertThat(side.find(UnifiedHeading.class).withClassName("side-title")).hasTextContaining("A visitor signs up");
        assertThat(Report.crumbs(page)).hasItems("To do", "2. Fix a failing test", "Test details");
        // the coach it came from, in its link
        assertThat(page).hasUrlContaining("scenario=SignUpTest%2FtypesEmail%2F")
                .hasUrlContaining("todo=2&stage=1&tab=steps");
        assertThat(Report.back(page)).hasText("← Back to the to-do");
        assertThat(Report.current(Report.menu(page, "home"))).exists();

        Report.back(page).click();
        // back to the stage and the tab it was opened from
        assertThat(Report.stage(page, 1).withClassName("on")).exists();
        assertThat(Report.tab(page, "steps").withAttribute("aria-selected", "true")).exists();
        assertThat(page).hasFragment("todo=2&stage=1&tab=steps");

        // so does Escape, and a test's page opened from a list goes back to that list
        details.click();
        assertThat(Report.side(page).find(UnifiedHeading.class).withClassName("side-title")).hasTextContaining("A visitor signs up");
        page.pressKey("Escape");
        assertThat(Report.stage(page, 1).withClassName("on")).exists();
        assertThat(Report.tab(page, "steps").withAttribute("aria-selected", "true")).exists();
        assertThat(page).hasFragment("todo=2&stage=1&tab=steps");

        page.navigate("report.html#view=all&scenario=PeopleTest/edits/");
        assertThat(Report.back(page)).hasText("← Back to All tests");
        assertThat(Report.crumbs(page)).hasItems("All tests", "Test details");
        Report.back(page).click();
        assertThat(Report.title(page)).hasText("All tests");
        assertThat(page).hasFragment("view=all");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("The coach and Test details show the same steps, with the same parts in the same order")
    void theSameParts(UnifiedPage page) {
        for (String[] at : new String[][] {{"1", "CheckoutTest/pays/"}, {"2", "SignUpTest/typesEmail/"}}) {
            page.navigate("report.html#todo=" + at[0] + "&stage=1");
            UnifiedContainer card = Report.card(page);
            UnifiedList coachSteps = card.find(UnifiedList.class).withAccessibleName("User Steps");
            assertThat(coachSteps).exists();
            List<String> tabs = page.find(UnifiedContainer.class).withAttribute("role", "tablist")
                    .find(UnifiedNativeButton.class).all().stream().map(b -> b.getText().strip()).toList();
            assertEquals("Steps", tabs.get(0), tabs.toString());
            List<String> steps = texts(coachSteps.find(UnifiedSpan.class).withClassName("txt").all());
            String why = coachSteps.find(UnifiedContainer.class).withClassName("why").element().getText();
            String failure = card.find(UnifiedSection.class).withAccessibleName("The failure").element().getText();

            page.navigate("report.html#scenario=" + at[1] + "&step=2");
            UnifiedAside side = Report.side(page);
            assertThat(side).exists();
            List<String> sections = page.find(UnifiedSection.class).withId("step").find(UnifiedDetails.class).all().stream()
                    .map(d -> d.getSummaryText().strip()).toList();
            List<String> shared = tabs.subList(1, tabs.size());
            assertEquals(at[0].equals("2")
                    ? List.of("What the test could find at step 2", "What step 2 changed", "Video")
                    : List.of("The page at step 2: screenshot", "What step 2 changed", "Video"), names(shared));
            // each part's summary is its name, then a hint
            for (int i = 0; i < shared.size(); i++) {
                assertTrue(sections.get(i).startsWith(names(shared).get(i)),
                        "the same parts in the same order for step 2 of " + at[1] + ": " + sections);
            }
            // one name for one part: the Findable View is what the test could find, never the page
            for (String name : names(shared)) {
                assertTrue(!(name.startsWith("The page") && name.contains("find")), name);
                assertTrue(!name.contains("when it failed"), name);
            }
            UnifiedList sideSteps = side.find(UnifiedList.class).withAccessibleName("User Steps");
            // the same steps list: each step in its item, retried, then their texts exactly
            assertThat(sideSteps).hasItemsContaining(steps.toArray(String[]::new));
            assertEquals(steps, texts(sideSteps.find(UnifiedSpan.class).withClassName("txt").all()), "the same steps list");
            assertEquals(why, sideSteps.find(UnifiedContainer.class).withClassName("why").element().getText(),
                    "the failing step's why, the same");
            assertEquals(failure, side.find(UnifiedSection.class).withAccessibleName("The failure").element().getText(),
                    "the same failure card");
        }

        // See it's tabs are a tab list: the arrow keys move between them
        page.navigate("report.html#todo=2&stage=1&tab=steps");
        UnifiedNativeButton steps = Report.tab(page, "steps");
        assertThat(steps.withAttribute("aria-selected", "true").withAttribute("aria-controls", "tab-panel")).exists();
        steps.focus();
        steps.element().pressKey("ArrowRight");
        assertThat(Report.tab(page, "view").withAttribute("aria-selected", "true")).exists();
        assertThat(page.find(UnifiedContainer.class).withAttribute("role", "tabpanel").find(UnifiedSpan.class).withClassName("hit")).hasTextContaining("text field “Email”");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("The coach shows the test it was opened from, even the second of its To-do")
    void theSecondTestOfItsToDo(UnifiedPage page, DiskReport.Run run) {
        // a second test with the same Did you mean: one To-do, of two tests
        run.signUpTwice();
        page.navigate("report.html");
        int n = Report.toDo(page, "SignUpTest");
        assertThat(Report.toDoRows(page).get(n - 1).find(UnifiedHeading.class)).hasText(n + ". Fix 2 failing tests");
        page.navigate("report.html#todo=" + n);
        assertThat(page.find(UnifiedSpan.class).withText("SignUpTest › typesEmail · test 1 of 2")).exists();

        // Test details of the second test: Continue this to-do opens its coach on that test, not on the first
        page.navigate("report.html#view=all&scenario=SignUpTest/typesEmailAgain/");
        UnifiedLink go = Report.side(page).find(UnifiedSection.class).withAccessibleName("Its To-dos").find(UnifiedLink.class);
        assertThat(go).hasCount(1);
        assertThat(go.withAccessibleName("Continue this to-do: " + n + ". Fix 2 failing tests")).exists();
        go.click();
        assertThat(page.find(UnifiedSpan.class).withText("SignUpTest › typesEmailAgain · test 2 of 2")).exists();
        assertThat(page).hasUrlContaining("#todo=" + n + "&test=SignUpTest%2FtypesEmailAgain%2F");
        assertThat(Report.card(page)).hasTextContaining("checks that A visitor signs up again");

        // See it shows that test, and its full details are that test's, whose Back returns to the coach on it
        Report.card(page).find(UnifiedNativeButton.class).withText("Next: See it →").click();
        assertThat(page).hasUrlContaining("#todo=" + n + "&stage=1&test=SignUpTest%2FtypesEmailAgain%2F");
        page.find(UnifiedLink.class).withId("open-details").click();
        assertThat(Report.side(page).find(UnifiedHeading.class).withClassName("side-title")).hasTextContaining("A visitor signs up again");
        assertThat(page).hasUrlContaining("scenario=SignUpTest%2FtypesEmailAgain%2F");
        Report.back(page).click();
        assertThat(Report.stage(page, 1).withClassName("on")).exists();
        assertThat(page).hasUrlContaining("#todo=" + n + "&stage=1&test=SignUpTest%2FtypesEmailAgain%2F");
        assertThat(page.find(UnifiedSpan.class).withText("SignUpTest › typesEmailAgain · test 2 of 2")).exists();

        // the coach links the To-do's other test, and opens on it
        Report.stage(page, 0).click();
        Report.card(page).find(UnifiedLink.class).withText("SignUpTest › typesEmail").click();
        assertThat(page.find(UnifiedSpan.class).withText("SignUpTest › typesEmail · test 1 of 2")).exists();
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    private static List<String> texts(List<UnifiedSpan> spans) {
        return spans.stream().map(s -> s.element().getText().strip()).toList();
    }

    /** The names of See it's tabs, without the marks after them: the Video tab's {@code next} and {@code ○}. */
    private static List<String> names(List<String> tabs) {
        return tabs.stream().map(t -> t.replaceAll("\\s+(next|○).*$", "").strip()).toList();
    }
}
