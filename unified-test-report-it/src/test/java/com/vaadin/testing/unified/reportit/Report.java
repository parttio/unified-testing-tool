package com.vaadin.testing.unified.reportit;

import com.vaadin.testing.unified.Scope;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.component.UnifiedAside;
import com.vaadin.testing.unified.component.UnifiedContainer;
import com.vaadin.testing.unified.component.UnifiedHeading;
import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.component.UnifiedList;
import com.vaadin.testing.unified.component.UnifiedListItem;
import com.vaadin.testing.unified.component.UnifiedNativeButton;
import com.vaadin.testing.unified.component.UnifiedNav;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedSpan;
import java.time.Duration;
import java.util.List;

/**
 * The Unified Report's lookups, and the way in to a served review, for its Unified UI Tests: structure only, the
 * checks stay in the tests.
 */
final class Report {

    /** A job runs a build, the stand-in's included: longer than an action's default wait. */
    static final Duration JOB = Duration.ofSeconds(20);

    private Report() {
    }

    /** Opens the review as {@code mvn unified:review} prints it, then the report at {@code hash}, its buttons on. */
    static void openServed(UnifiedPage page, LiveReview.Review review, String hash) {
        page.navigate("/?token=" + page.secret(review.token()));
        if (!hash.isEmpty()) {
            page.navigate("report.html" + hash);
        }
    }

    /**
     * The breadcrumb's list, from the run's page to this one: {@code assertThat(Report.crumbs(page)).hasItems("To do",
     * "2. Fix a failing test")}.
     */
    static UnifiedList crumbs(UnifiedPage page) {
        return page.find(UnifiedNav.class).withAccessibleName("Breadcrumb").find(UnifiedList.class);
    }

    /** The breadcrumb's Back: to where the page was opened from. */
    static UnifiedLink back(UnifiedPage page) {
        return page.find(UnifiedLink.class).withId("crumb-back");
    }

    /** The page's title, such as {@code All tests}. */
    static UnifiedHeading title(UnifiedPage page) {
        return page.find(UnifiedHeading.class).withLevel(2).withClassName("view-title");
    }

    /** The page's one line of what it is for, and what to do next. */
    static UnifiedParagraph intro(UnifiedPage page) {
        return page.find(UnifiedParagraph.class).withId("intro");
    }

    /** The top bar's words on the run, such as {@code Playwright run · … · 3 of 5 tests passed, 2 failed}. */
    static UnifiedParagraph runWords(UnifiedPage page) {
        return page.find(UnifiedParagraph.class).withId("run-words");
    }

    /** The main menu's item for a page of the run: {@code home} (To do), {@code all}, {@code video}, {@code compare}. */
    static UnifiedLink menu(UnifiedPage page, String item) {
        return page.find(UnifiedNav.class).withAccessibleName("Main menu").find(UnifiedLink.class)
                .withAttribute("data-item", item);
    }

    /** The screenshot in {@code where}: a link that opens it, its image and the boxes drawn on it inside. */
    static UnifiedLink shot(Scope where) {
        return where.find(UnifiedLink.class).withClassName("shot");
    }

    /** The Step Target's box, drawn over a screenshot or the video, at fractions of it. */
    static UnifiedSpan stepTarget(Scope where) {
        return where.find(UnifiedSpan.class).withClassName("target");
    }

    /** The one of these links marked as the page shown, {@code aria-current="page"}. */
    static UnifiedLink current(UnifiedLink links) {
        return links.withAttribute("aria-current", "page");
    }

    /**
     * The main menu's list of the run's pages, each item its label and its count: {@code
     * assertThat(Report.mainMenu(page)).hasItemsContaining("To do", "All tests", "Videos")}.
     */
    static UnifiedList mainMenu(UnifiedPage page) {
        return page.find(UnifiedNav.class).withAccessibleName("Main menu").find(UnifiedList.class);
    }

    /** What the main menu's item counts, such as {@code 2 left}. */
    static UnifiedSpan menuCount(UnifiedPage page, String item) {
        return menu(page, item).find(UnifiedSpan.class).withClassName("count");
    }

    /** The open To-do's stage button, from 0 (Understand) to 3 (Recheck). */
    static UnifiedNativeButton stage(UnifiedPage page, int stage) {
        return page.find(UnifiedList.class).withAccessibleName("Stages").find(UnifiedNativeButton.class)
                .withAttribute("data-stage", String.valueOf(stage));
    }

    /** A tab of See it: {@code steps}, {@code page}, {@code view}, {@code changes} or {@code video}. */
    static UnifiedNativeButton tab(UnifiedPage page, String tab) {
        return page.find(UnifiedNativeButton.class).withAttribute("role", "tab").withAttribute("data-tab", tab);
    }

    /** Test details' side: the test, its failure, its To-dos and its steps. */
    static UnifiedAside side(UnifiedPage page) {
        return page.find(UnifiedAside.class).withAccessibleName("The test");
    }

    /** The line to run that a button showed in {@code box}: not the code a step's title quotes. */
    static LineToRun lineToRun(Scope box) {
        return box.find(LineToRun.class).withClassName("replay-line");
    }

    /** The rows of the To do list, in order. */
    static List<UnifiedListItem> toDoRows(UnifiedPage page) {
        return toDos(page).find(UnifiedListItem.class).withClassName("g-item").all();
    }

    /** The home page's list of To-dos. */
    static UnifiedList toDos(UnifiedPage page) {
        return page.find(UnifiedList.class).withId("todos");
    }

    /** The number of the To-do whose title has {@code text}, as the home page numbers it. */
    static int toDo(UnifiedPage page, String text) {
        UnifiedListItem item = toDos(page).find(UnifiedListItem.class).withClassName("g-item").withTextContaining(text);
        return Integer.parseInt(item.find(UnifiedSpan.class).withClassName("g-num").getText().strip());
    }

    /** The open To-do's card: the stage it shows. */
    static UnifiedContainer card(UnifiedPage page) {
        return page.find(UnifiedContainer.class).withClassName("g-card");
    }

    /** The box under a button of the card that shows its job's output, such as {@code recheck}'s. */
    static UnifiedContainer job(UnifiedPage page, String job) {
        return card(page).find(UnifiedContainer.class).withAttribute("data-job", job);
    }

    /** A job's result in its box that has {@code text}, once the job has ended. */
    static UnifiedWrapper result(Scope box, String text) {
        return box.find(UnifiedParagraph.class).withTextContaining(text).withTimeout(JOB);
    }

    /** The open To-do's chip that says what this session's rechecks found, such as {@code ✓ Fixed, rechecked}. */
    static UnifiedSpan chip(UnifiedPage page, String text) {
        return page.find(UnifiedSpan.class).withText(text);
    }

    /** The paragraph that says once a recheck fixed the open To-do. */
    static UnifiedWrapper fixedNote(UnifiedPage page) {
        return page.find(UnifiedParagraph.class).withId("fixed-note").withTimeout(JOB);
    }
}
