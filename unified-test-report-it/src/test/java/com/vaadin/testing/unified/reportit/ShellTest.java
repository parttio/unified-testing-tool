package com.vaadin.testing.unified.reportit;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.BaseUrl;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedAppLayout;
import com.vaadin.testing.unified.component.UnifiedDrawerToggle;
import com.vaadin.testing.unified.component.UnifiedContainer;
import com.vaadin.testing.unified.component.UnifiedDiv;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedHeader;
import com.vaadin.testing.unified.component.UnifiedHeading;
import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.component.UnifiedList;
import com.vaadin.testing.unified.component.UnifiedListItem;
import com.vaadin.testing.unified.component.UnifiedMain;
import com.vaadin.testing.unified.component.UnifiedNativeButton;
import com.vaadin.testing.unified.component.UnifiedNav;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedSection;
import com.vaadin.testing.unified.component.UnifiedSpan;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * The shell around a run's report (#1081), opened from disk: the top bar's words on the run, the main menu with what
 * it counts, the breadcrumb, Help with the glossary (#1084), the underlined words, each page's one line of what it is
 * for, and the drawer a narrow page folds the menu into.
 */
@UnifiedUITest
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
@ExtendWith(DiskReport.class)
@BaseUrl(provider = DiskReport.class)
class ShellTest {

    @Test
    @DisplayName("Every guided page names the run in words, with a main menu that counts what it lists")
    void namesTheRunWithAMenuThatCounts(UnifiedPage page) {
        page.navigate("report.html");
        assertThat(page.find(UnifiedParagraph.class).withId("headline")).exists();
        // landmarks: the top bar, the main menu, the breadcrumb and the page
        assertThat(page.find(UnifiedHeader.class).withClassName("topbar")).hasCount(1);
        assertThat(page.find(UnifiedNav.class).withAccessibleName("Main menu")).hasCount(1);
        assertThat(page.find(UnifiedNav.class).withAccessibleName("Breadcrumb")).hasCount(1);
        assertThat(page.find(UnifiedMain.class)).hasCount(1);

        String words = Report.runWords(page).getText();
        assertTrue(words.startsWith("Playwright run · "), words);
        assertTrue(words.endsWith(" · 3 of 5 tests passed, 2 failed"), words);
        assertFalse(words.contains("commit"), "no commit when summary.json has none: " + words);

        // To do, All tests and Videos; no Compare without a base or runs compared
        assertThat(Report.mainMenu(page)).hasItemsMatching("To do .+", "All tests .+", "Videos .+");
        assertThat(Report.menuCount(page, "home")).hasText("2 left");
        // as many as the top bar counts
        assertThat(Report.menuCount(page, "all")).hasText("5 tests");
        assertThat(Report.menuCount(page, "video")).hasText("2 videos");
        assertThat(Report.current(Report.menu(page, "home"))).exists();
        assertThat(Report.current(page.find(UnifiedNav.class).withAccessibleName("Main menu").find(UnifiedLink.class))).hasCount(1);
        // Help, at the bottom of the menu
        UnifiedNativeButton help = page.find(UnifiedNativeButton.class).withId("help-toggle");
        assertThat(help).isVisible();
        // its “?” marker is drawn by CSS and hidden from screen readers: no Unnamed Control (#1132)
        assertThat(page).hasNoUnnamedComponents();
        // a wide page shows the menu, and no button for it
        assertThat(page.find(UnifiedAppLayout.class)).isNotOverlay();
        assertThat(page.find(UnifiedDrawerToggle.class)).isHidden();
        assertThat(Report.crumbs(page)).hasItems("To do");
        assertThat(page.find(UnifiedNav.class).withAccessibleName("Breadcrumb").find(UnifiedSpan.class)
                .withAttribute("aria-current", "page")).hasText("To do");
        assertThat(experimental(page)).isVisible();

        Report.menu(page, "all").click();
        assertThat(Report.title(page)).hasText("All tests");
        assertThat(page).hasFragment("view=all");
        assertThat(Report.current(Report.menu(page, "all"))).exists();
        assertThat(Report.crumbs(page)).hasItems("All tests");
        assertThat(page.find(UnifiedSpan.class).withId("count")).hasText("5 of 5");
        // the notice is on every page
        assertThat(experimental(page)).isVisible();

        help.click();
        UnifiedSection panel = page.find(UnifiedSection.class).withId("help");
        assertThat(panel).isVisible();
        assertThat(help.withAttribute("aria-expanded", "true")).exists();
        page.find(UnifiedNativeButton.class).withId("help-close").click();
        assertThat(panel).isHidden();
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("Help in the main menu says how to use the report in four lines, with its glossary and the guide")
    void helpSaysHowToUseTheReport(UnifiedPage page) {
        page.navigate("report.html");
        UnifiedNativeButton toggle = page.find(UnifiedNativeButton.class).withId("help-toggle");
        toggle.click();
        UnifiedSection help = page.find(UnifiedSection.class).withId("help");
        assertThat(help).isVisible();
        assertThat(toggle.withAttribute("aria-expanded", "true")).exists();
        // it opens on its title, where a screen reader starts reading
        assertThat(help.find(UnifiedHeading.class).withId("help-title")).hasFocus();
        assertThat(help.find(UnifiedHeading.class).withText("How to use this report")).exists();
        UnifiedListItem how = help.find(UnifiedList.class).withId("help-how").find(UnifiedListItem.class);
        // four lines
        assertThat(how).hasCount(4);
        assertTrue(how.all().get(0).getText().startsWith("To do lists what this run asks of you"), how.all().get(0).getText());
        assertThat(how.all().get(1)).hasTextContaining("Understand, See it, Fix and Recheck");

        // the glossary: every word, with the same definition as under the underlined words
        Map<String, String> glossary = Glossary.read();
        assertTrue(glossary.size() >= 10, glossary.toString());
        List<UnifiedDiv> words = help.find(UnifiedContainer.class).withId("help-words").find(UnifiedDiv.class).all();
        assertEquals(glossary.size(), words.size());
        List<String> dts = new ArrayList<>();
        for (UnifiedDiv word : words) {
            String dt = text(word.element().findChildren("dt"));
            String dd = text(word.element().findChildren("dd"));
            String term = glossary.keySet().stream().filter(dt::startsWith)
                    .max(java.util.Comparator.comparingInt(String::length)).orElse(dt);
            assertEquals(glossary.get(term), dd, dt);
            dts.add(dt);
        }
        // with the name the code gives it
        assertTrue(dts.contains("Step (User Step)"), dts.toString());
        assertThat(help.find(UnifiedLink.class).withId("help-guide"))
                .hasHref("https://parttio.github.io/unified-testing-tool/guide/reports-and-failures/");

        // Esc closes it, back on the Help button, and stays on the page
        page.pressKey("Escape");
        assertThat(help).isHidden();
        assertThat(toggle).hasFocus();
        assertThat(toggle.withAttribute("aria-expanded", "false")).exists();
        assertThat(page.find(UnifiedParagraph.class).withId("headline")).isVisible();
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("An underlined word shows its definition on focus and on hover, and Esc closes it")
    void anUnderlinedWordShowsItsDefinition(UnifiedPage page) {
        page.navigate("report.html#todo=1");
        assertThat(Report.card(page)).exists();
        Map<String, String> glossary = Glossary.read();
        UnifiedSpan word = Report.intro(page).find(UnifiedSpan.class).withClassName("term").withAttribute("data-term", "To-do");
        UnifiedDiv tip = page.find(UnifiedDiv.class).withId("term-tip");
        assertThat(tip).isHidden();

        // the keyboard: Tab reaches it, and its definition shows, as a tooltip and as its description
        word.focus();
        assertThat(tip.withAttribute("role", "tooltip")).isVisible();
        assertThat(tip).hasText(glossary.get("To-do"));
        assertThat(word.withAttribute("tabindex", "0")).exists();
        // a screen reader reads the definition as the word's description
        assertThat(page.find(UnifiedContainer.class).withId(word.element().getAttribute("aria-describedby")))
                .hasText(glossary.get("To-do"));
        // Esc closes the definition, and only that: the coach stays
        page.pressKey("Escape");
        assertThat(tip).isHidden();
        assertThat(Report.card(page)).isVisible();

        // the mouse: resting on a word shows its definition, and moving off it hides it
        UnifiedSpan test = Report.intro(page).find(UnifiedSpan.class).withClassName("term").withAttribute("data-term", "Test");
        test.hover();
        assertThat(tip).isVisible();
        assertThat(tip).hasText(glossary.get("Test"));
        Report.runWords(page).hover();
        assertThat(tip).isHidden();
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("Each guided page opens with one line of what it is for, and each underlined word has its definition")
    void eachPageSaysWhatItIsFor(UnifiedPage page) {
        Map<String, String> pages = new LinkedHashMap<>();
        pages.put("", "What this run asks of you");
        pages.put("#view=map", "Each view of the app");
        pages.put("#todo=1", "One To-do, a failing test, in four stages");
        pages.put("#todo=1&stage=1", "look at the steps");
        pages.put("#todo=1&stage=2", "change the code");
        pages.put("#todo=1&stage=3", "run the test again");
        pages.put("#todo=1&scenario=CheckoutTest/pays/", "Everything the run kept for this test");
        pages.put("#view=all", "Every test of this run");
        pages.put("#view=video", "The tests recorded on video");
        pages.put("#view=unchecked", "Later: passing tests");
        Map<String, String> glossary = Glossary.read();
        Set<String> used = new TreeSet<>();
        for (var at : pages.entrySet()) {
            page.navigate("report.html" + at.getKey());
            assertThat(Report.intro(page)).hasTextContaining(at.getValue());
            // one line, with what to do next
            assertThat(page.find(UnifiedParagraph.class).withClassName("intro")).hasCount(1);
            assertThat(Report.intro(page)).hasTextContaining("Next:");
            // every underlined word, on every guided page, has its definition: no word without an entry
            for (UnifiedSpan word : page.find(UnifiedSpan.class).withClassName("term").all()) {
                String key = word.element().getAttribute("data-term");
                assertTrue(glossary.containsKey(key), "“" + key + "” on " + at.getKey() + " has no entry in glossary.js");
                assertFalse(glossary.get(key).isBlank(), key);
                assertEquals(glossary.get(key), page.find(UnifiedContainer.class).withId(word.element().getAttribute("aria-describedby"))
                        .element().getText(), key);
                used.add(key);
            }
        }
        assertTrue(used.containsAll(List.of("Test", "Step", "To-do", "Recheck", "Replay", "Video", "Later", "Step Target",
                "What the test could find", "Review Server")), used.toString());
        // the Videos page is named as the menu names it
        page.navigate("report.html#view=video");
        assertThat(Report.title(page)).hasText("Videos");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("Below about 50rem the main menu folds into a drawer the keyboard opens")
    void aNarrowPageFoldsTheMenu(UnifiedPage page) {
        page.setViewport(700, 900);
        page.navigate("report.html");
        assertThat(page.find(UnifiedParagraph.class).withId("headline")).exists();
        UnifiedAppLayout app = page.find(UnifiedAppLayout.class);
        assertThat(app).isOverlay();
        // the menu is folded away
        assertThat(Report.menu(page, "all")).isHidden();
        // a button, named, opens the main menu, and the keyboard reaches it
        UnifiedDrawerToggle toggle = page.find(UnifiedDrawerToggle.class).withAccessibleName("Show or hide the main menu");
        assertThat(toggle).isVisible();
        toggle.focus();
        toggle.element().pressKey("Enter");
        assertThat(app).isDrawerOpened();
        // the drawer slides in
        assertThat(Report.menu(page, "all")).isInViewport();
        Report.menu(page, "all").click();
        assertThat(Report.title(page)).hasText("All tests");
        assertThat(app).isDrawerClosed();
        assertThat(Report.crumbs(page)).hasItems("All tests");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("The guided pages say To-do and test, never problem or scenario")
    void sayToDoAndTest(UnifiedPage page) {
        // ADR 0041: a person reads To-do and test; problem and scenario are words of the code
        List<String> pages = new ArrayList<>();
        page.navigate("report.html");
        assertThat(page.find(UnifiedParagraph.class).withId("headline")).exists();
        pages.add("home: " + text(page));
        for (int stage = 0; stage < 4; stage++) {
            page.navigate("report.html#todo=2&stage=" + stage);
            assertThat(Report.stage(page, stage).withAttribute("aria-current", "step")).exists();
            pages.add("To-do 2, stage " + stage + ": " + text(page));
        }
        page.navigate("report.html#view=all");
        assertThat(page.find(UnifiedGrid.class).withAccessibleName("All tests")).hasRowCount(5);
        pages.add("all tests: " + text(page));
        page.navigate("report.html#scenario=CheckoutTest/pays/");
        assertThat(Report.side(page)).exists();
        pages.add("a test: " + text(page));

        assertTrue(pages.get(0).contains("Fix a failing test"), pages.get(0));
        for (String text : pages) {
            String lower = text.toLowerCase(Locale.ROOT);
            assertFalse(lower.contains("problem"), text);
            assertFalse(lower.contains("scenario"), text);
        }
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    /** What the page shows a person: the app's visible text. */
    private static String text(UnifiedPage page) {
        return page.find(UnifiedAppLayout.class).element().getVisibleText();
    }

    private static String text(List<UnifiedElement> elements) {
        return elements.isEmpty() ? "" : elements.get(0).getText().strip();
    }

    private static UnifiedParagraph experimental(UnifiedPage page) {
        return page.find(UnifiedParagraph.class).withClassName("g-experimental");
    }
}
