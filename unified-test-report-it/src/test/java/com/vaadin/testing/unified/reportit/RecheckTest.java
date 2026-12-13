package com.vaadin.testing.unified.reportit;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.BaseUrl;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedContainer;
import com.vaadin.testing.unified.component.UnifiedHeading;
import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.component.UnifiedList;
import com.vaadin.testing.unified.component.UnifiedListItem;
import com.vaadin.testing.unified.component.UnifiedNativeButton;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedSection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Recheck, the last stage of a To-do (ADR 0041, #1047): a served report runs the To-do's test again, and tells a
 * flaky pass from a fix, a doubt left in the evidence from one gone.
 */
@UnifiedUITest
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
@ExtendWith(LiveReview.class)
@BaseUrl(provider = LiveReview.class)
class RecheckTest {

    @Test
    @DisplayName("A recheck that passes with nothing changed is flaky, one after a change is fixed")
    void flakyOrFixed(UnifiedPage page, LiveReview.Review review) {
        Report.openServed(page, review, "");
        assertThat(page.find(UnifiedContainer.class).withId("serve")).doesNotExist();
        int menu = Report.toDo(page, "see text “Orders”");
        int checkout = Report.toDo(page, "click button “Pay”");

        page.navigate("report.html#todo=" + menu + "&stage=3");
        page.find(UnifiedNativeButton.class).withText("Recheck now").click();
        UnifiedContainer box = Report.job(page, "recheck");
        assertThat(Report.result(box, "Passes now, with nothing changed")).exists();
        UnifiedParagraph history = page.find(UnifiedParagraph.class).withClassName("g-history");
        assertThat(Report.chip(page, "Passes now, with nothing changed: flaky, not fixed")).exists();
        assertThat(history).hasTextContaining("passes now, with nothing changed");

        page.navigate("report.html#todo=" + checkout + "&stage=3");
        UnifiedNativeButton recheck = page.find(UnifiedNativeButton.class).withText("Recheck now");
        recheck.click();
        assertThat(Report.result(box, "Still fails")).exists();
        assertThat(history).hasTextContaining("nothing changed");

        page.backendStep("the developer adds the receipt check to CheckoutTest",
                () -> review.change("src/test/java/demo/CheckoutTest.java", "class CheckoutTest { /* receipt */ }\n"));
        recheck.click();
        assertThat(Report.fixedNote(page)).exists();
        assertThat(Report.result(box, "Passes now")).exists();
        assertThat(Report.chip(page, "✓ Fixed, rechecked")).exists();
        assertThat(history).hasTextContaining("CheckoutTest.java");

        page.find(UnifiedLink.class).withId("crumb-back").click();
        UnifiedContainer fixed = page.find(UnifiedContainer.class).withId("fixed");
        assertThat(fixed.find(UnifiedList.class).withClassName("g-done-list").find(UnifiedListItem.class)).hasCount(1);
        assertThat(fixed.find(UnifiedHeading.class)).hasTextContaining("Done in this session");
        assertThat(fixed).hasTextContaining("click button “Pay”");
        assertThat(Report.toDos(page).find(UnifiedListItem.class).withTextContaining("click button “Pay”")).doesNotExist();
        assertThat(Report.toDos(page)).hasTextContaining("flaky, not fixed");
        assertThat(page.find(UnifiedContainer.class).withId("progress")).hasTextContaining("1 of 5 done in this session");
        assertThat(Report.toDos(page).find(UnifiedLink.class).withClassNames("g-go", "pri")).hasCount(1);
        assertThat(Report.toDos(page).find(UnifiedListItem.class).withClassName("next").find(UnifiedLink.class)
                .withClassName("g-go")).hasTextContaining("Start");

        UnifiedSection everything = page.find(UnifiedSection.class).withAccessibleName("Recheck everything");
        everything.find(UnifiedNativeButton.class).withText("Recheck everything").click();
        assertThat(Report.result(everything, "4 passed, 1 failed")).exists();
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("A doubt and Unnamed Controls move under Fixed after a change and a recheck, not after a recheck alone")
    void doubtsLeaveAfterAChange(UnifiedPage page, LiveReview.Review review) {
        Report.openServed(page, review, "");
        int doubt = Report.toDo(page, "A step changes nothing: click button “Save”");
        int unnamed = Report.toDo(page, "2 controls have no name");

        // rechecks with nothing changed: they pass, as before, and their evidence still has the To-do
        page.navigate("report.html#todo=" + doubt + "&stage=3");
        assertThat(Report.card(page)).hasTextContaining("A recheck with nothing changed doesn’t move it");
        UnifiedNativeButton recheck = page.find(UnifiedNativeButton.class).withText("Recheck now");
        recheck.click();
        UnifiedContainer box = Report.job(page, "recheck");
        assertThat(Report.result(box, "Passes, but its evidence still has the To-do")).exists();
        assertThat(Report.chip(page, "Rechecked: its evidence still has it")).exists();
        page.navigate("report.html#todo=" + unnamed + "&stage=3");
        recheck.click();
        assertThat(Report.result(box, "Passes, but its evidence still has the To-do")).exists();
        page.find(UnifiedLink.class).withId("crumb-back").click();
        UnifiedContainer fixed = page.find(UnifiedContainer.class).withId("fixed");
        assertThat(fixed).hasTextContaining("Nothing yet");
        assertThat(fixed.find(UnifiedListItem.class)).doesNotExist();
        assertThat(Report.toDos(page)).hasTextContaining("click button “Save”");
        assertThat(Report.toDos(page)).hasTextContaining("2 controls have no name");

        // the developer's own changes: an assertion on what Save changed, names for the icon buttons
        page.backendStep("the developer asserts the notification in ProfileTest", () -> review
                .change("src/test/java/demo/ProfileTest.java", "class ProfileTest { /* assert the notification */ }\n"));
        page.navigate("report.html#todo=" + doubt + "&stage=3");
        recheck.click();
        assertThat(Report.fixedNote(page)).exists();
        assertThat(Report.result(box, "Passes, and the To-do is gone from its evidence")).exists();
        assertThat(Report.chip(page, "✓ Fixed, rechecked")).exists();

        page.backendStep("the developer names the icon buttons of OrdersView", () -> review.change(
                "src/main/java/demo/OrdersView.java",
                "class OrdersView { /* trash.setAriaLabel(\"Delete\"); edit.setAriaLabel(\"Edit\"); */ }\n"));
        page.navigate("report.html#todo=" + unnamed + "&stage=3");
        recheck.click();
        assertThat(Report.fixedNote(page)).exists();

        page.find(UnifiedLink.class).withId("crumb-back").click();
        assertThat(fixed.find(UnifiedList.class).withClassName("g-done-list").find(UnifiedListItem.class)).hasCount(2);
        assertThat(fixed).hasTextContaining("click button “Save”");
        assertThat(fixed).hasTextContaining("2 controls have no name");
        assertThat(Report.toDos(page).find(UnifiedListItem.class).withTextContaining("click button “Save”")).doesNotExist();
        assertThat(Report.toDos(page).find(UnifiedListItem.class).withTextContaining("2 controls have no name"))
                .doesNotExist();
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }
}
