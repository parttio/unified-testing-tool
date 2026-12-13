package com.vaadin.testing.unified.reportit;

import com.vaadin.testing.unified.Scope;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.component.UnifiedContainer;
import com.vaadin.testing.unified.component.UnifiedList;
import com.vaadin.testing.unified.component.UnifiedListItem;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedSpan;
import java.time.Duration;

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
