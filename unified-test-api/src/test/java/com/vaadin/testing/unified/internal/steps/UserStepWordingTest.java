package com.vaadin.testing.unified.internal.steps;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.testing.unified.component.UnifiedEmailField;
import com.vaadin.testing.unified.component.UnifiedPasswordField;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.UserStepVerb;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedCheckbox;
import com.vaadin.testing.unified.component.UnifiedComboBox;
import com.vaadin.testing.unified.component.UnifiedDateTimePicker;
import com.vaadin.testing.unified.component.UnifiedDiv;
import com.vaadin.testing.unified.component.UnifiedNativeInput;
import com.vaadin.testing.unified.component.UnifiedVideo;
import com.vaadin.testing.unified.component.UnifiedConfirmDialog;
import com.vaadin.testing.unified.component.UnifiedContainer;
import com.vaadin.testing.unified.component.UnifiedDialog;
import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.component.UnifiedLogin;
import com.vaadin.testing.unified.component.UnifiedTabs;
import com.vaadin.testing.unified.component.UnifiedList;
import com.vaadin.testing.unified.component.UnifiedMenuBar;
import com.vaadin.testing.unified.component.UnifiedMessageInput;
import com.vaadin.testing.unified.component.UnifiedMultiSelectComboBox;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.component.UnifiedUpload;
import com.vaadin.testing.unified.internal.Wrappers;
import com.vaadin.testing.unified.internal.steps.StepRecorder.Gap;
import com.vaadin.testing.unified.internal.steps.StepRecorder.Group;
import com.vaadin.testing.unified.internal.steps.StepRecorder.Status;
import com.vaadin.testing.unified.internal.steps.StepRecorder.Step;
import com.vaadin.testing.unified.query.CommonFilters;
import com.vaadin.testing.unified.query.LabelFilter;
import java.lang.reflect.Method;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

/** User Steps in words (spec chapter 12, "User Steps"): kinds, verbs, names, brackets, scope, masking, gaps. */
public class UserStepWordingTest {

    private final FakePage fake = new FakePage();

    /** An add-on Wrapper with its own kind and verb. */
    @UnifiedComponent(value = Button.class, kind = "star rating")
    public interface UnifiedStars extends UnifiedWrapper, CommonFilters<UnifiedStars>, LabelFilter<UnifiedStars> {
        @UserStepVerb("give {value} stars to")
        default void rate(int stars) { element().click(); }

        @UserStepVerb("reset")
        default void clearRating() { element().click(); }

        /** No act(): a void non-getter, so still a User Step, with the verb from its name. */
        default void setFavourite(boolean favourite) { }
    }

    /** An add-on Wrapper without overrides: kind and verb from its names. */
    @UnifiedComponent(Button.class)
    public interface UnifiedThumbsUp extends UnifiedWrapper, CommonFilters<UnifiedThumbsUp> {
        default void giveThumb() { element().click(); }
    }

    /** A Wrapper for a password field: what is typed into it never reaches the reports. */
    @UnifiedComponent(PasswordField.class)
    public interface UnifiedSecretField extends UnifiedWrapper, CommonFilters<UnifiedSecretField>,
            LabelFilter<UnifiedSecretField> {
        default void setValue(String value) { element().setValueAsUser(value); }
    }

    private List<String> texts() {
        return fake.steps.entries().stream().map(e -> switch (e) {
            case Step s -> s.phrase().render();
            case Group g -> "group " + g.name();
            case Gap g -> g.text();
        }).toList();
    }

    @Test
    void aNewSessionOpensAsSuchAndItsWindowIsCountedApartFromWindows() {
        fake.page.openWindow();
        UnifiedPage other = fake.page.openNewSession();
        other.openNewSession();

        assertEquals(List.of("open window 2", "open a new session", "open a new session"), texts());
        assertEquals(List.of("", "", "session 2"), fake.steps.entries().stream()
                .map(e -> ((Step) e).window() == null ? "" : ((Step) e).window()).toList());
    }

    @Test
    void wrapperActionsReadAsVerbKindNameValue() {
        fake.add("vaadin-text-field", "label", "Name")
                .add("vaadin-button", "text", "Save")
                .add("vaadin-checkbox", "label", "Terms");

        fake.page.find(UnifiedTextField.class).withLabel("Name").setValue("Alan M. Turing");
        fake.page.find(UnifiedTextField.class).withLabel("Name").clear();
        fake.page.find(UnifiedButton.class).withText("Save").click();
        fake.page.find(UnifiedCheckbox.class).withLabel("Terms").check();
        fake.page.find(UnifiedCheckbox.class).withLabel("Terms").setChecked(false);
        fake.page.find(UnifiedButton.class).withText("Save").element().click();

        assertEquals(List.of(
                "fill text field “Name” with “Alan M. Turing”",
                "clear text field “Name”",
                "click button “Save”",
                "check checkbox “Terms”",
                "uncheck checkbox “Terms”",
                "click button “Save”"), texts());
    }

    @Test
    void aHoverAndADoubleClickReadAsTheUserDoesThem() {
        fake.add("span", "text", "Test").add("video", "id", "recording");

        UnifiedSpan word = fake.page.find(UnifiedSpan.class).withText("Test");
        word.hover();
        word.element().hover();
        UnifiedContainer video = fake.page.find(UnifiedContainer.class).withId("recording");
        video.doubleClick();
        video.element().doubleClick();

        assertEquals(List.of(
                "hover span “Test”",
                "hover span “Test”",
                "double-click container (id “recording”)",
                "double-click container (id “recording”)"), texts());
        assertEquals(List.of("hover span", "hover span", "doubleClick video", "doubleClick video"), fake.actions);
    }

    @Test
    void aFocusAndWhereFocusIsReadAsTheUserSeesThem() {
        fake.add("vaadin-button", "text", "Help").add("span", "text", "How to use", "focused", "true");

        UnifiedButton help = fake.page.find(UnifiedButton.class).withText("Help");
        help.focus();
        help.element().focus();
        assertThat(fake.page.find(UnifiedSpan.class).withText("How to use")).hasFocus();

        assertEquals(List.of(
                "focus button “Help”",
                "focus button “Help”",
                "see span “How to use” focused"), texts());
        assertEquals(List.of("focus vaadin-button", "focus vaadin-button"), fake.actions);
    }

    @Test
    void aNativeInputReadsAsATextField() {
        fake.add("input", "label", "City").add("input", "type", "checkbox", "label", "Deliver it");

        UnifiedNativeInput city = fake.page.find(UnifiedNativeInput.class).withLabel("City");
        city.setValue("Turku");
        assertThat(city).hasValue("Turku");
        // a checkbox <input> is no text field
        assertThat(fake.page.find(UnifiedNativeInput.class).withLabel("Deliver it")).doesNotExist();

        assertEquals(List.of(
                "fill text field “City” with “Turku”",
                "see text field “City” with value “Turku”",
                "see no text field “Deliver it”"), texts());
    }

    @Test
    void aVideoReadsAsTheUserSeesIt() {
        FakePage browser = new FakePage(TestingTool.PLAYWRIGHT, null);
        browser.add("video", "label", "How to cook lentils", "readyState", "1");

        UnifiedVideo video = browser.page.find(UnifiedVideo.class).withAccessibleName("How to cook lentils");
        assertThat(video).isLoaded();
        video.seek(0.6);

        assertEquals(List.of(
                "see video “How to cook lentils” loaded",
                "seek to “0.6” s in video “How to cook lentils”"),
                browser.steps.entries().stream().map(e -> ((Step) e).phrase().render()).toList());
        assertEquals(List.of("property currentTime=0.6"), browser.actions);
    }

    @Test
    void whatAVideoPlaysNeedsARealBrowser() {
        fake.add("video", "src", "lentils.webm");

        UnifiedVideo video = fake.page.find(UnifiedVideo.class);
        assertEquals("lentils.webm", video.getSource());
        UnsupportedOperationException e = assertThrows(UnsupportedOperationException.class, video::isLoaded);
        assertTrue(e.getMessage().startsWith("UnifiedVideo.isLoaded needs a real browser"), e.getMessage());
        assertThrows(UnsupportedOperationException.class, () -> video.seek(1));
        assertThrows(UnsupportedOperationException.class, () -> assertThat(video).isLoaded());
    }

    @Test
    void whatIsInFullScreenReadsAsTheUserSeesIt() {
        FakePage browser = new FakePage(TestingTool.PLAYWRIGHT, null);
        browser.add("div", "id", "player", "fullScreen", "true").add("div", "id", "chapters");

        assertThat(browser.page.find(UnifiedDiv.class).withId("player")).isFullScreen();
        assertThat(browser.page.find(UnifiedDiv.class).withId("chapters")).isNotFullScreen();

        assertEquals(List.of(
                "see div (id “player”) full screen",
                "see div (id “chapters”) not full screen"),
                browser.steps.entries().stream().map(e -> ((Step) e).phrase().render()).toList());
    }

    @Test
    void fullScreenNeedsARealBrowser() {
        fake.add("div", "id", "player");

        UnsupportedOperationException e = assertThrows(UnsupportedOperationException.class,
                () -> assertThat(fake.page.find(UnifiedDiv.class).withId("player")).isFullScreen());
        assertTrue(e.getMessage().startsWith("isFullScreen needs a real browser"), e.getMessage());
    }

    @Test
    void whatComesBeforeAnotherReadsAsTheUserSeesIt() {
        fake.add("div", "id", "changed-filter").add("ul", "id", "todos");

        assertThat(fake.page.find(UnifiedDiv.class).withId("changed-filter"))
                .isBefore(fake.page.find(UnifiedList.class).withId("todos"));

        assertEquals(List.of("see div (id “changed-filter”) before list (id “todos”)"), texts());
    }

    @Test
    void aComponentAfterTheOtherFailsSayingItIsAfter() {
        fake.add("ul", "id", "todos").add("div", "id", "changed-filter");

        com.vaadin.testing.unified.UnifiedAssertionError e = assertThrows(
                com.vaadin.testing.unified.UnifiedAssertionError.class,
                () -> assertThat(fake.page.find(UnifiedDiv.class).withId("changed-filter").withTimeout(Duration.ZERO))
                        .isBefore(fake.page.find(UnifiedList.class).withId("todos")));

        assertEquals("after", e.getFound());
        assertTrue(e.getMessage().contains("to be before"), e.getMessage());
    }

    @Test
    void aBoxOverAnotherReadsWhereItIsAsFractionsOfIt() {
        FakePage browser = new FakePage(TestingTool.PLAYWRIGHT, null);
        browser.add("video", "box", "100,50,640,360").add("span", "className", "target", "box", "260,230,320,90");

        assertThat(browser.page.find(UnifiedSpan.class).withClassName("target"))
                .isPlacedAt(browser.page.find(UnifiedVideoStandIn.class), 0.25, 0.5, 0.5, 0.25);

        assertEquals(List.of("see span (class name “target”) at left 25%, top 50%, 50% × 25% of video"),
                browser.steps.entries().stream().map(e -> ((Step) e).phrase().render()).toList());
    }

    @Test
    void aBoxElsewhereFailsWithWhereItIs() {
        FakePage browser = new FakePage(TestingTool.PLAYWRIGHT, null);
        browser.add("video", "box", "100,50,640,360").add("span", "className", "target", "box", "100,50,320,90");

        com.vaadin.testing.unified.UnifiedAssertionError e = assertThrows(
                com.vaadin.testing.unified.UnifiedAssertionError.class,
                () -> assertThat(browser.page.find(UnifiedSpan.class).withClassName("target").withTimeout(Duration.ZERO))
                        .isPlacedAt(browser.page.find(UnifiedVideoStandIn.class), 0.25, 0.5, 0.5, 0.25));

        assertTrue(e.getFound().startsWith("left 0%, top 0%, 50% × 25%"), e.getFound());
    }

    @Test
    void aBoxNeedsARealBrowser() {
        fake.add("video").add("span", "className", "target");

        UnsupportedOperationException e = assertThrows(UnsupportedOperationException.class,
                () -> assertThat(fake.page.find(UnifiedSpan.class).withClassName("target"))
                        .isPlacedAt(fake.page.find(UnifiedVideoStandIn.class), 0.25, 0.5, 0.5, 0.25));
        assertTrue(e.getMessage().startsWith("isPlacedAt needs a real browser"), e.getMessage());
    }

    /** A video, as a test's own Custom Wrapper finds one. */
    @UnifiedComponent(value = com.vaadin.flow.component.Component.class, tag = "video", kind = "video")
    public interface UnifiedVideoStandIn extends UnifiedWrapper, CommonFilters<UnifiedVideoStandIn> {
    }

    @Test
    void aLinkClickThatNavigatesIsFollowedByTheOpenStep() {
        fake.add("a", "text", "Top", "href", "#top").add("a", "text", "Users", "href", "users");

        fake.page.find(UnifiedLink.class).withText("Top").click(); // stays on the page
        fake.onClick = () -> fake.path = "users";
        fake.page.find(UnifiedLink.class).withHref("users").click();

        assertEquals(List.of(
                "click link “Top”",
                "click link (href “users”)",
                "open “users”"), texts());
        assertEquals(List.of("click a", "click a"), fake.actions);
    }

    @Test
    void aTabHoldingALinkIsFollowedAndTheOpenStepFollows() {
        fake.add("vaadin-tabs", "tabs", "Orders,Users", "links", "Users", "selected", "Orders");

        fake.page.find(UnifiedTabs.class).selectTab("Orders"); // a plain tab: selected, stays on the page
        fake.onClick = () -> fake.path = "users";
        fake.page.find(UnifiedTabs.class).selectTab("Users"); // the browser clicks the tab's link

        assertEquals(List.of(
                "select tab “Orders” in tabs",
                "select tab “Users” in tabs",
                "open “users”"), texts());
        assertEquals(List.of("select Orders", "click a"), fake.actions);
    }

    @Test
    void nestedWrapperCallsAndGettersAreNotSteps() {
        fake.add("vaadin-checkbox", "label", "Terms", "checked", "false");
        UnifiedCheckbox terms = fake.page.find(UnifiedCheckbox.class).withLabel("Terms");

        terms.check(); // calls setChecked(true), then element().setValueAsUser(true)
        assertTrue(terms.isChecked()); // a getter: not a step
        terms.getLabel();

        assertEquals(List.of("check checkbox “Terms”"), texts());
        assertEquals(1, fake.steps.stepCount());
    }

    @Test
    void otherFiltersGoInBracketsAndTheScopeNamesTheContainer() {
        fake.add("vaadin-button", "text", "Save", "testId", "billing")
                .add("vaadin-dialog", "headerTitle", "Edit person")
                .add("vaadin-text-field", "label", "Email", "placeholder", "you@example.com");

        fake.page.find(UnifiedButton.class).withText("Save").withTestId("billing").click();
        fake.page.find(UnifiedButton.class).withTestId("billing").visible().click();
        UnifiedDialog dialog = fake.page.find(UnifiedDialog.class).withHeaderTitle("Edit person");
        dialog.find(UnifiedButton.class).withText("Save").click();
        dialog.find(UnifiedTextField.class).withPlaceholder("you@example.com").setValue("a@b.c");
        fake.page.find(UnifiedButton.class).withTextContaining("Sav").click();
        fake.page.find(UnifiedButton.class).all().get(0).click();

        assertEquals(List.of(
                "click button “Save” (test id “billing”)",
                "click button (test id “billing”, visible)",
                "click button “Save” in dialog “Edit person”",
                "fill text field (placeholder “you@example.com”) with “a@b.c” in dialog “Edit person”",
                "click button (text containing “Sav”)",
                "click the 1st button"), texts());
    }

    @Test
    void aConfirmDialogsAnswerNamesTheDialogByItsHeaderOrItsText() {
        fake.add("vaadin-confirm-dialog", "header", "Delete order?", "message", "It can't be restored.",
                "opened", "true", "buttons", "CONFIRM=Delete,REJECT=Keep,CANCEL=Back");
        fake.add("vaadin-confirm-dialog", "message", "Leave the page?", "opened", "true", "buttons", "CONFIRM=Leave",
                "testId", "leave");

        fake.page.find(UnifiedConfirmDialog.class).withHeaderTitle("Delete order?").confirm();
        fake.page.find(UnifiedConfirmDialog.class).withTextContaining("restored").reject();
        fake.page.find(UnifiedConfirmDialog.class).withHeaderTitle("Delete order?").cancel();
        fake.page.find(UnifiedConfirmDialog.class).withTestId("leave").confirm();

        assertEquals(List.of(
                "confirm “Delete order?”",
                "reject “Delete order?” (text containing “restored”)",
                "cancel “Delete order?”",
                "confirm “Leave the page?” (test id “leave”)"), texts());
        assertEquals(List.of("press CONFIRM", "press REJECT", "press CANCEL", "press CONFIRM"), fake.actions);
    }

    @Test
    void aConfirmDialogIsFoundByPartOfItsMessageAsTheCoreContainingFiltersFindIt() {
        // issue #1175: case-insensitive, the message's whitespace normalised
        fake.add("vaadin-confirm-dialog", "header", "Leave?", "message", " Leave  the\npage without saving? ",
                "opened", "true", "buttons", "CONFIRM=Leave");

        fake.page.find(UnifiedConfirmDialog.class).withTextContaining("the page WITHOUT").confirm();
        assertThat(fake.page.find(UnifiedConfirmDialog.class).withTextContaining("leave the")).exists();
        assertThat(fake.page.find(UnifiedConfirmDialog.class).withTextContaining("restored")).doesNotExist();

        assertEquals(List.of(
                "confirm “Leave?” (text containing “the page WITHOUT”)",
                "see confirm dialog (text containing “leave the”)",
                "see no confirm dialog (text containing “restored”)"), texts());
        assertEquals(List.of("press CONFIRM"), fake.actions);
    }

    @Test
    void aConfirmDialogsAnswerNamesTheDialogByItsTextAsTheUserReadsIt() {
        // issue #1181: the header or message the application set, stripped, each run of whitespace one space
        fake.add("vaadin-confirm-dialog", "message", " Leave  the\npage? ", "opened", "true", "buttons",
                "CONFIRM=Leave", "testId", "leave");
        fake.add("vaadin-confirm-dialog", "header", "\tDelete\n order? ", "message", "It can't be restored.",
                "opened", "true", "buttons", "CONFIRM=Delete", "testId", "delete");

        fake.page.find(UnifiedConfirmDialog.class).withTestId("leave").confirm();
        fake.page.find(UnifiedConfirmDialog.class).withTestId("delete").confirm();

        assertEquals(List.of(
                "confirm “Leave the page?” (test id “leave”)",
                "confirm “Delete order?” (test id “delete”)"), texts());
    }

    @Test
    void aConfirmDialogIsFoundByAPatternOfItsMessage() {
        // issue #1166: a message with a count or a name the test only partly knows
        fake.add("vaadin-confirm-dialog", "header", "Delete orders?", "message", "Delete  3 orders?", "opened", "true",
                "buttons", "CONFIRM=Delete,CANCEL=Back");
        fake.add("vaadin-confirm-dialog", "message", "Leave the page?", "opened", "true", "buttons", "CONFIRM=Leave");

        fake.page.find(UnifiedConfirmDialog.class).withTextMatching("Delete \\d+ orders\\?").confirm();
        fake.page.find(UnifiedConfirmDialog.class)
                .withTextMatching(java.util.regex.Pattern.compile("leave .+", java.util.regex.Pattern.CASE_INSENSITIVE))
                .confirm();
        assertThat(fake.page.find(UnifiedConfirmDialog.class).withTextMatching("Leave")).doesNotExist();

        assertEquals(List.of(
                "confirm “Delete orders?” (text matching “Delete \\d+ orders\\?”)",
                "confirm “Leave the page?” (text matching “(?i)leave .+”)",
                "see no confirm dialog (text matching “Leave”)"), texts());
        assertEquals(List.of("press CONFIRM", "press CONFIRM"), fake.actions);

        // a pattern that finds none suggests no lookup: the text it stands for changes (ADR 0051)
        AssertionError error = assertThrows(AssertionError.class, () -> fake.page.find(UnifiedConfirmDialog.class)
                .withTimeout(Duration.ofMillis(50)).withTextMatching("Leave").confirm());
        assertFalse(error.getMessage().contains("Did you mean"), error.getMessage());
    }

    @Test
    void aConfirmDialogPatternABrowserWouldReadOtherwiseFailsAtTheCall() {
        fake.add("vaadin-confirm-dialog", "message", "Leave the page?", "opened", "true", "buttons", "CONFIRM=Leave");

        assertThrows(java.util.regex.PatternSyntaxException.class,
                () -> fake.page.find(UnifiedConfirmDialog.class).withTextMatching("Leave (\\w+"));
        assertThrows(IllegalArgumentException.class,
                () -> fake.page.find(UnifiedConfirmDialog.class).withTextMatching("\\p{L}+ the page\\?"));
        assertThrows(IllegalArgumentException.class, () -> fake.page.find(UnifiedConfirmDialog.class)
                .withTextMatching(java.util.regex.Pattern.compile("Leave", java.util.regex.Pattern.COMMENTS)));
        assertEquals(List.of(), texts());
    }

    @Test
    void aConfirmDialogWithoutTheButtonFailsListingTheButtonsItHas() {
        fake.add("vaadin-confirm-dialog", "header", "Discard draft?", "opened", "true",
                "buttons", "CONFIRM=Discard,CANCEL=Keep editing");

        AssertionError error = assertThrows(AssertionError.class,
                () -> fake.page.find(UnifiedConfirmDialog.class).withHeaderTitle("Discard draft?").reject());

        assertTrue(error.getMessage().contains("to press the Reject button of confirm dialog “Discard draft?”"),
                error.getMessage());
        assertTrue(error.getMessage().contains("no Reject button; its buttons: Confirm “Discard”, Cancel “Keep editing”"),
                error.getMessage());
        assertEquals(List.of(), fake.actions);
    }

    @Test
    void signingInNamesTheUserNeverThePassword() {
        fake.add("vaadin-login-overlay", "title", "Bakery", "opened", "true");

        fake.page.find(UnifiedLogin.class).login("barista@vaadin.com", "coffee-beans");
        fake.page.find(UnifiedLogin.class).withTitle("Bakery").forgotPassword();

        assertEquals(List.of(
                "sign in as “barista@vaadin.com” in login",
                "press “Forgot password” in login “Bakery”"), texts());
        assertEquals(List.of("login barista@vaadin.com coffee-beans", "forgot password"), fake.actions);
    }

    @Test
    void aLoginPasswordIsNotSearchedForInOtherTexts() {
        fake.add("vaadin-login-overlay", "opened", "true");

        fake.page.find(UnifiedLogin.class).login("barista@vaadin.com", "barista");

        assertEquals("sign in as “barista@vaadin.com” in login", fake.steps.mask(texts().get(0)));
        assertEquals("A signed-in barista logs out", fake.steps.mask("A signed-in barista logs out"));
    }

    @Test
    void aPasswordEqualToItsUserNameLeavesTheUserNameReadable() {
        fake.add("vaadin-login-overlay", "opened", "true");

        fake.page.find(UnifiedLogin.class).login("admin", "admin");

        assertEquals("sign in as “admin” in login", fake.steps.mask(texts().get(0)));
        assertEquals("Log in as admin, open Administration", fake.steps.mask("Log in as admin, open Administration"));
    }

    @Test
    void anotherSecretInsideAUserNameIsStillMaskedThere() {
        fake.add("vaadin-login-overlay", "opened", "true");
        fake.page.secret("vaadin");

        fake.page.find(UnifiedLogin.class).login("barista@vaadin.com", "barista");

        assertEquals("sign in as “barista@••••.com” in login", fake.steps.mask(texts().get(0)));
    }

    @Test
    void anAdaptersFailureWhileSigningInIsReportedAsThrown() {
        fake.add("vaadin-login-form");

        RuntimeException error = assertThrows(RuntimeException.class,
                () -> fake.page.find(UnifiedLogin.class).login("barista@vaadin.com", "boom"));

        assertEquals(List.of("sign in as “barista@vaadin.com” in login"), texts());
        // the tool never writes the password; an error that echoes it is shown as it was thrown (ADR 0025)
        assertEquals("the form rejected barista@vaadin.com/boom", fake.steps.mask(error.getMessage()));
    }

    @Test
    void aFormThatPostsFailsWithoutABrowserBeforeSigningIn() {
        fake.add("vaadin-login-form", "action", "login", "postsForms", "false");

        AssertionError error = assertThrows(AssertionError.class,
                () -> fake.page.find(UnifiedLogin.class).login("barista@vaadin.com", "coffee-beans"));

        assertTrue(error.getMessage().contains("to sign in through login"), error.getMessage());
        assertTrue(error.getMessage().contains("a login form that posts to “login”, which BROWSERLESS can't submit"),
                error.getMessage());
        assertTrue(error.getMessage().contains("@RequiresBrowser"), error.getMessage());
        assertTrue(error.getMessage().contains("@WithMockUser"), error.getMessage());
        assertFalse(error.getMessage().contains("coffee-beans"), error.getMessage());
        assertEquals(List.of(), fake.actions);
    }

    @Test
    void forgotPasswordFailsWhenTheButtonIsHidden() {
        fake.add("vaadin-login-form", "noForgotPassword", "true");

        AssertionError error = assertThrows(AssertionError.class,
                () -> fake.page.find(UnifiedLogin.class).forgotPassword());

        assertTrue(error.getMessage().contains("no “Forgot password” button"), error.getMessage());
        assertEquals(List.of(), fake.actions);
    }

    @Test
    void customFiltersReadAsThemselvesInFailuresToo() {
        fake.add("vaadin-dialog", "headerTitle", "Edit person");
        UnifiedDialog dialog = fake.page.find(UnifiedDialog.class).withHeaderTitle("Edit person");

        assertEquals("UnifiedDialog[UnifiedDialog.withHeaderTitle(\"Edit person\")]", dialog.toString());
        assertEquals("dialog “Edit person”", StepTarget.of(Wrappers.lazyElementOf(dialog)).render(false));
    }

    @Test
    void kindsAreTheWrapperTypeInPlainWords() {
        assertEquals("combo box", StepTarget.kindOf(UnifiedComboBox.class));
        assertEquals("select", StepTarget.kindOf(com.vaadin.testing.unified.component.UnifiedSelect.class));
        assertEquals("multi-select combo box", StepTarget.kindOf(UnifiedMultiSelectComboBox.class));
        assertEquals("date-time picker", StepTarget.kindOf(UnifiedDateTimePicker.class));
        assertEquals("text field", StepTarget.kindOf(UnifiedTextField.class));
        assertEquals("menu bar", StepTarget.kindOf(UnifiedMenuBar.class));
        assertEquals("thumbs up", StepTarget.kindOf(UnifiedThumbsUp.class));
        assertEquals("HTML view", StepTarget.kindOf(HTMLView.class));
        assertEquals(List.of("Multi", "Select", "Combo", "Box"), StepTarget.splitWords("MultiSelectComboBox"));
    }

    interface HTMLView {}

    @Test
    void findComponentReadsAsTheComponentClass() {
        fake.add("vaadin-button", "text", "Cancel");

        fake.page.findComponent(Button.class).withText("Cancel").element().click();

        assertEquals(List.of("click button “Cancel”"), texts());
    }

    @Test
    void addOnWrappersTakeKindAndVerbFromTheirNamesOrAnnotations() {
        fake.add("vaadin-button", "label", "Quality");

        fake.page.find(UnifiedStars.class).withLabel("Quality").rate(4);
        fake.page.find(UnifiedStars.class).withLabel("Quality").clearRating();
        fake.page.find(UnifiedStars.class).withLabel("Quality").setFavourite(true);
        fake.page.find(UnifiedThumbsUp.class).giveThumb();

        assertEquals(List.of(
                "give “4” stars to star rating “Quality”",
                "reset star rating “Quality”",
                "set favourite star rating “Quality” with “true”",
                "give thumb thumbs up"), texts());
    }

    @Test
    void theVerbTableCoversTheCoreSet() throws Exception {
        fake.add("vaadin-combo-box", "label", "Role")
                .add("vaadin-menu-bar", "testId", "menu")
                .add("vaadin-upload", "testId", "receipt")
                .add("vaadin-multi-select-combo-box", "label", "Tags")
                .add("vaadin-message-input", "testId", "chat");

        assertEquals("choose “Admin” in combo box “Role”",
                phrase(fake.page.find(UnifiedComboBox.class).withLabel("Role"), "selectItem", "Admin"));
        assertEquals("fill combo box “Role” with “Guest”",
                phrase(fake.page.find(UnifiedComboBox.class).withLabel("Role"), "typeText", "Guest"));
        assertEquals("type filter “Ad” in combo box “Role”",
                phrase(fake.page.find(UnifiedComboBox.class).withLabel("Role"), "typeFilter", "Ad"));
        assertEquals("select “a”, “b” in multi-select combo box “Tags”",
                phrase(fake.page.find(UnifiedMultiSelectComboBox.class).withLabel("Tags"), "selectItems",
                        (Object) new String[] { "a", "b" }));
        assertEquals("click “File › Export” in menu bar (test id “menu”)",
                phrase(fake.page.find(UnifiedMenuBar.class).withTestId("menu"), "clickItem", "File",
                        new String[] { "Export" }));
        assertEquals("upload “receipt.pdf” to upload (test id “receipt”)",
                phrase(fake.page.find(UnifiedUpload.class).withTestId("receipt"), "upload", "receipt.pdf",
                        "application/pdf", new byte[1]));
        assertEquals("send “Hello” in message input (test id “chat”)",
                phrase(fake.page.find(UnifiedMessageInput.class).withTestId("chat"), "send", "Hello"));
    }

    private static String phrase(UnifiedWrapper wrapper, String method, Object... args) throws Exception {
        Class<?> type = wrapper.getClass().getInterfaces()[0];
        Method m = java.util.Arrays.stream(type.getMethods())
                .filter(x -> x.getName().equals(method) && x.getParameterCount() == args.length)
                .findFirst().orElseThrow();
        return Phrases.forWrapperCall(type, Wrappers.lazyElementOf(wrapper), m, args).render();
    }

    @Test
    void assertionsReadSeeOrSeeNo() {
        fake.add("vaadin-text-field", "label", "Name", "value", "Alan")
                .add("vaadin-notification", "text", "Saved Alan")
                .add("vaadin-button", "text", "Delete")
                .add("vaadin-button", "text", "Delete")
                .add("vaadin-checkbox", "label", "Terms", "checked", "true");

        assertThat(fake.page.find(UnifiedTextField.class).withLabel("Name")).hasValue("Alan");
        assertThat(fake.page.find(UnifiedNotification.class)).hasText("Saved Alan");
        assertThat(fake.page.find(UnifiedButton.class).withText("Archive")).doesNotExist();
        assertThat(fake.page.find(UnifiedButton.class).withText("Delete")).hasCount(2);
        assertThat(fake.page.find(UnifiedCheckbox.class).withLabel("Terms")).isChecked();
        assertThat(fake.page).isAt(com.vaadin.flow.component.html.Div.class);
        assertThat(fake.page).hasTitle("People");

        assertEquals(List.of(
                "see text field “Name” with value “Alan”",
                "see notification “Saved Alan”",
                "see no button “Archive”",
                "see 2 buttons “Delete”",
                "see checkbox “Terms” checked",
                "see Div",
                "see title “People”"), texts());
    }

    @Test
    void aTextPatternReadsAsSeeWithTextMatching() {
        // issue #1130: a text with a time in it
        fake.add("vaadin-button", "text", "Recheck 2, 10:42")
                .add("vaadin-notification", "text", "Saved at 10:42");

        assertThat(fake.page.find(UnifiedButton.class).withTextContaining("Recheck 2"))
                .hasTextMatching("Recheck 2, \\d\\d:\\d\\d")
                .hasTextMatching(java.util.regex.Pattern.compile("RECHECK \\d, .+", java.util.regex.Pattern.CASE_INSENSITIVE));
        assertThat(fake.page.find(UnifiedNotification.class)).hasTextMatching("Saved at \\d\\d:\\d\\d");

        assertEquals(List.of("see button (text containing “Recheck 2”) with text matching “Recheck 2, \\d\\d:\\d\\d”",
                "see button (text containing “Recheck 2”) with text matching “RECHECK \\d, .+”",
                "see notification with text matching “Saved at \\d\\d:\\d\\d”"), texts());
    }

    @Test
    void aTextThatNeverMatchesFailsWithThePatternAndTheTextSeen() {
        fake.add("vaadin-button", "text", "Recheck 2, 10:42");
        UnifiedButton recheck = fake.page.find(UnifiedButton.class).withTextContaining("Recheck");

        AssertionError error = assertThrows(AssertionError.class,
                () -> assertThat(recheck).hasTextMatching("Recheck \\d, \\d\\d"));

        assertTrue(error.getMessage().contains("to have text matching “Recheck \\d, \\d\\d”"), error.getMessage());
        assertTrue(error.getMessage().contains("“Recheck 2, 10:42”"), error.getMessage());
        // part of the text matching is not enough
        assertThrows(AssertionError.class, () -> assertThat(recheck).hasTextMatching("\\d\\d:\\d\\d"));
    }

    @Test
    void aLookupByATextPatternReadsAsTextMatching() {
        // issue #1149: find a component by a text with a time in it
        fake.add("vaadin-button", "text", "Recheck 2, 10:42").add("vaadin-button", "text", "Recheck everything");

        fake.page.find(UnifiedButton.class).withTextMatching("Recheck \\d+, \\d\\d:\\d\\d").click();
        assertThat(fake.page.find(UnifiedButton.class)
                .withTextMatching(java.util.regex.Pattern.compile("recheck \\d.*", java.util.regex.Pattern.CASE_INSENSITIVE)))
                .exists();
        assertThat(fake.page.find(UnifiedButton.class).withTextMatching("Recheck .+")).hasCount(2);

        assertEquals(List.of("click button (text matching “Recheck \\d+, \\d\\d:\\d\\d”)",
                "see button (text matching “(?i)recheck \\d.*”)",
                "see 2 buttons (text matching “Recheck .+”)"), texts());
    }

    @Test
    void anInvalidLookupPatternFailsAtTheCall() {
        fake.add("vaadin-button", "text", "Save");

        assertThrows(java.util.regex.PatternSyntaxException.class,
                () -> fake.page.find(UnifiedButton.class).withTextMatching("Save (\\d+"));
        assertThrows(IllegalArgumentException.class, () -> fake.page.find(UnifiedButton.class)
                .withTextMatching(java.util.regex.Pattern.compile("Save", java.util.regex.Pattern.COMMENTS)));
        assertEquals(List.of(), texts());
    }

    @Test
    void anInvalidTextPatternFailsAtTheCallWithoutWaiting() {
        fake.add("vaadin-button", "text", "Save");
        long start = System.nanoTime();

        assertThrows(java.util.regex.PatternSyntaxException.class,
                () -> assertThat(fake.page.find(UnifiedButton.class)).hasTextMatching("Save (\\d+"));

        assertTrue(System.nanoTime() - start < 150_000_000L, "waited for the timeout");
        assertEquals(List.of(), texts());
    }

    @Test
    void aPathPatternReadsAsSeePathMatching() {
        // issue #610
        fake.path = "products/42";

        assertThat(fake.page).hasPathMatching("products/\\d+")
                .hasPathMatching(java.util.regex.Pattern.compile("PRODUCTS/.+", java.util.regex.Pattern.CASE_INSENSITIVE));

        assertEquals(List.of("see path matching “products/\\d+”", "see path matching “PRODUCTS/.+”"), texts());
    }

    @Test
    void aPathThatNeverMatchesFailsWithThePatternAndThePathsSeen() {
        fake.path = "products";

        AssertionError error = assertThrows(AssertionError.class,
                () -> assertThat(fake.page).hasPathMatching("products/\\d+"));

        assertTrue(error.getMessage().contains("the page to have path matching “products/\\d+”"), error.getMessage());
        assertTrue(error.getMessage().contains("“products”"), error.getMessage());

        fake.path = "products/42/edit"; // part of the path matching is not enough
        assertThrows(AssertionError.class, () -> assertThat(fake.page).hasPathMatching("products/\\d+"));
    }

    @Test
    void aLeadingSlashOnEitherSideDoesNotAffectThePathMatch() {
        fake.path = "/products/42";
        assertThat(fake.page).hasPathMatching("products/\\d+");

        fake.path = "products/42";
        assertThat(fake.page).hasPathMatching("/products/\\d+")
                .hasPathMatching(java.util.regex.Pattern.compile("/PRODUCTS/\\d+", java.util.regex.Pattern.CASE_INSENSITIVE));

        assertEquals(List.of("see path matching “products/\\d+”", "see path matching “products/\\d+”",
                "see path matching “PRODUCTS/\\d+”"), texts());
    }

    @Test
    void theWholeUrlReadsAsSeeUrl() {
        // issue #1129: a page outside the Base URL, and the fragment, where the path sees neither
        FakePage browser = new FakePage(TestingTool.PLAYWRIGHT, null);
        browser.url = "http://localhost:41234/report.html#todo=1&stage=1";

        assertThat(browser.page).hasUrl("http://localhost:41234/report.html#todo=1&stage=1")
                .hasUrlContaining("report.html#todo=1")
                .hasUrlMatching("http://localhost:\\d+/report\\.html#.*")
                .hasUrlMatching(java.util.regex.Pattern.compile("HTTP://LOCALHOST:.+", java.util.regex.Pattern.CASE_INSENSITIVE))
                .hasFragment("todo=1&stage=1")
                .hasFragment("#todo=1&stage=1");

        assertEquals(List.of("see URL “http://localhost:41234/report.html#todo=1&stage=1”",
                "see URL containing “report.html#todo=1”",
                "see URL matching “http://localhost:\\d+/report\\.html#.*”",
                "see URL matching “HTTP://LOCALHOST:.+”",
                "see fragment “todo=1&stage=1”",
                "see fragment “todo=1&stage=1”"),
                browser.steps.entries().stream().map(e -> ((Step) e).phrase().render()).toList());
    }

    @Test
    void aUrlPatternMustMatchTheWholeUrl() {
        FakePage browser = new FakePage(TestingTool.PLAYWRIGHT, null);
        browser.url = "http://localhost:41234/report.html";

        AssertionError error = assertThrows(AssertionError.class,
                () -> assertThat(browser.page).hasUrlMatching("report\\.html"));

        assertTrue(error.getMessage().contains("the page to have URL matching “report\\.html”"), error.getMessage());
        assertTrue(error.getMessage().contains("“http://localhost:41234/report.html”"), error.getMessage());
    }

    @Test
    void aUrlWithoutAFragmentHasTheEmptyOne() {
        FakePage browser = new FakePage(TestingTool.PLAYWRIGHT, null);
        browser.url = "http://localhost:41234/report.html";

        assertThat(browser.page).hasFragment("");
        AssertionError error = assertThrows(AssertionError.class,
                () -> assertThat(browser.page).hasFragment("todo=1"));

        assertTrue(error.getMessage().contains("the page to have fragment “todo=1”"), error.getMessage());
    }

    @Test
    void noRequestOutsideTheApplicationReadsAsSeeNoRequests() {
        // issue #1131: the application's own requests, and the URLs a test lets the page request besides
        FakePage browser = new FakePage(TestingTool.PLAYWRIGHT, null);
        browser.steps.baseUrl("http://localhost:8080");
        browser.requested.addAll(List.of("http://localhost:8080/people", "http://localhost:8080/VAADIN/build/app.js",
                "data:image/png;base64,iVBOR", "blob:http://localhost:8080/1f2e", "file:///tmp/run/report.html"));

        assertThat(browser.page).hasNoRequestsOutside("file:")
                .hasNoRequestsOutside("file:///tmp/run/", "https://cdn.example.com/");

        assertEquals(List.of("see no requests outside the application and “file:”",
                "see no requests outside the application and “file:///tmp/run/”, “https://cdn.example.com/”"),
                browser.steps.entries().stream().map(e -> ((Step) e).phrase().render()).toList());
    }

    @Test
    void aRequestOutsideTheApplicationFailsWithItsUrl() {
        FakePage browser = new FakePage(TestingTool.PLAYWRIGHT, null);
        browser.steps.baseUrl("http://localhost:8080");
        browser.requested.addAll(List.of("http://localhost:8080/people", "https://fonts.example.com/inter.css",
                "http://localhost:80801/elsewhere", "https://cdn.example.com/lib.js"));

        AssertionError error = assertThrows(AssertionError.class,
                () -> assertThat(browser.page).hasNoRequestsOutside());

        assertTrue(error.getMessage().contains("no request outside the application (http://localhost:8080)"),
                error.getMessage());
        assertTrue(error.getMessage().contains("3: https://fonts.example.com/inter.css; http://localhost:80801/elsewhere;"
                + " https://cdn.example.com/lib.js"), error.getMessage());
        assertEquals(List.of("see no requests outside the application"),
                browser.steps.entries().stream().map(e -> ((Step) e).phrase().render()).toList());
    }

    @Test
    void aRequestUnderAnAllowedPrefixDoesNotCount() {
        FakePage browser = new FakePage(TestingTool.PLAYWRIGHT, null);
        browser.steps.baseUrl("http://localhost:8080");
        browser.requested.addAll(List.of("https://cdn.example.com/lib.js", "https://cdn.example.com.evil.test/x.js"));

        AssertionError error = assertThrows(AssertionError.class,
                () -> assertThat(browser.page).hasNoRequestsOutside("https://cdn.example.com/"));

        assertTrue(error.getMessage().contains("no request outside the application (http://localhost:8080) and"
                + " “https://cdn.example.com/”"), error.getMessage());
        assertTrue(error.getMessage().contains("1: https://cdn.example.com.evil.test/x.js"), error.getMessage());
    }

    @Test
    void theRequestsNeedARealBrowser() {
        UnsupportedOperationException e = assertThrows(UnsupportedOperationException.class,
                () -> assertThat(fake.page).hasNoRequestsOutside());
        assertTrue(e.getMessage().startsWith("hasNoRequestsOutside needs a real browser"), e.getMessage());
        assertThrows(UnsupportedOperationException.class, () -> assertThat(fake.page).hasNoRequestsOutside("file:"));
        assertEquals(List.of(), texts());
    }

    @Test
    void theWholeUrlNeedsARealBrowser() {
        UnsupportedOperationException e = assertThrows(UnsupportedOperationException.class,
                () -> assertThat(fake.page).hasFragment("top"));
        assertTrue(e.getMessage().startsWith("hasFragment needs a real browser"), e.getMessage());
        assertThrows(UnsupportedOperationException.class, () -> assertThat(fake.page).hasUrl("http://localhost/"));
        assertThrows(UnsupportedOperationException.class, () -> assertThat(fake.page).hasUrlContaining("people"));
        assertThrows(UnsupportedOperationException.class, () -> assertThat(fake.page).hasUrlMatching(".*"));
        assertEquals(List.of(), texts());
    }

    @Test
    void aWindowOpenedByALinkFollowsItsClick() {
        // issue #1129: the click's own step, then the check that the window opened, which the test then works in
        fake.add("a", "text", "Help", "href", "help", "target", "_blank");
        fake.onClick = () -> fake.windowOpened = true;

        com.vaadin.testing.unified.UnifiedPage help = fake.page.windowOpenedBy(
                () -> fake.page.find(UnifiedLink.class).withText("Help").click());
        assertThat(help).hasPath("people");

        assertEquals(List.of("click link “Help”", "see window 2 open", "see path “people”"), texts());
        assertEquals(List.of("watch", "unwatch"), fake.watches);
    }

    @Test
    void anActionThatOpensNoWindowFailsTheCheck() {
        fake.add("a", "text", "Help", "href", "help");

        AssertionError error = assertThrows(AssertionError.class, () -> fake.page.windowOpenedBy(
                () -> fake.page.find(UnifiedLink.class).withText("Help").click()));

        assertTrue(error.getMessage().contains("a window opened by the action, as window 2"), error.getMessage());
        assertEquals(List.of("click link “Help”", "see window 2 open"), texts());
        assertEquals(List.of("watch", "unwatch"), fake.watches);
    }

    @Test
    void anInvalidPathPatternFailsAtTheCallWithoutWaiting() {
        long start = System.nanoTime();

        assertThrows(java.util.regex.PatternSyntaxException.class, () -> assertThat(fake.page).hasPathMatching("products/(\\d+"));

        assertTrue(System.nanoTime() - start < 150_000_000L, "waited for the timeout");
        assertEquals(List.of(), texts());
    }

    @Test
    void menuBarAssertionsReadAsSeeWithItems() {
        fake.add("vaadin-menu-bar", "testId", "menu", "items", "File,Help", "items File", "Export,Print",
                "items File/Export", "PDF,CSV", "disabled", "File/Print");
        UnifiedMenuBar menu = fake.page.find(UnifiedMenuBar.class).withTestId("menu");

        assertThat(menu).hasItems("File", "Help").hasItems(List.of("File", "Export"), "PDF", "CSV")
                .hasItem("File", "Export", "CSV").hasItemEnabled("File", "Export").hasItemDisabled("File", "Print");

        assertEquals(List.of(
                "see menu bar (test id “menu”) with items “File”, “Help”",
                "see menu bar (test id “menu”) with items under “File › Export” “PDF”, “CSV”",
                "see menu bar (test id “menu”) with item “File › Export › CSV”",
                "see menu bar (test id “menu”) with enabled item “File › Export”",
                "see menu bar (test id “menu”) with disabled item “File › Print”"), texts());
    }

    /** A breadcrumb: a list of three items, their text spaced as a page's markup spaces it. */
    private UnifiedList breadcrumb() {
        fake.add("ol", "testId", "crumbs");
        fake.add("li", "in", "crumbs", "text", "\n  To do ");
        fake.add("li", "in", "crumbs", "text", "1. Fix a  failing test");
        fake.add("li", "in", "crumbs", "text", "Replay before step 2, 10:42");
        return fake.page.find(UnifiedList.class).withTestId("crumbs");
    }

    @Test
    void aListsItemsReadAsSeeWithItems() {
        // issue #1139
        UnifiedList crumbs = breadcrumb();

        assertThat(crumbs).hasItems("To do", "1. Fix a failing test", "Replay before step 2, 10:42")
                .hasItemsContaining("To do", "1. ", "Replay before step 2, ")
                .hasItemsMatching("To do", "1\\. .+", "Replay before step 2, \\d\\d:\\d\\d");

        assertEquals(List.of(
                "see list (test id “crumbs”) with items “To do”, “1. Fix a failing test”, “Replay before step 2, 10:42”",
                "see list (test id “crumbs”) with items containing “To do”, “1. ”, “Replay before step 2, ”",
                "see list (test id “crumbs”) with items matching “To do”, “1\\. .+”, “Replay before step 2, \\d\\d:\\d\\d”"),
                texts());
    }

    @Test
    void aLookupInsideALinkNamesTheLink() {
        // issue #1134: a menu item made of a label and a count
        fake.add("a", "text", "People 12", "testId", "people");
        fake.add("span", "in", "people", "text", "12", "className", "count");
        UnifiedLink people = fake.page.find(UnifiedLink.class).withText("People 12");

        assertThat(people.find(UnifiedSpan.class).withClassName("count")).hasText("12");

        assertEquals(List.of("see span “12” (class name “count”) in link “People 12”"), texts());
    }

    @Test
    void aListWithoutItemsReadsAsSeeWithNoItems() {
        fake.add("ul", "testId", "shopping");

        assertThat(fake.page.find(UnifiedList.class).withTestId("shopping")).hasItems();

        assertEquals(List.of("see list (test id “shopping”) with no items"), texts());
    }

    @Test
    void aListsItemsCheckEveryItemInOrder() {
        UnifiedList quick = breadcrumb().withTimeout(Duration.ofMillis(200));

        // another order, one item fewer or more, or a part of an item is not enough
        AssertionError error = assertThrows(AssertionError.class,
                () -> assertThat(quick).hasItems("1. Fix a failing test", "To do", "Replay before step 2, 10:42"));
        assertTrue(error.getMessage().contains("to have items [“1. Fix a failing test”, “To do”"), error.getMessage());
        assertTrue(error.getMessage().contains("[“To do”, “1. Fix a failing test”, “Replay before step 2, 10:42”]"),
                error.getMessage());
        assertThrows(AssertionError.class, () -> assertThat(quick).hasItems("To do", "1. Fix a failing test"));
        assertThrows(AssertionError.class, () -> assertThat(quick).hasItems("To do"));
        assertThrows(AssertionError.class, () -> assertThat(quick).hasItems());
        assertThrows(AssertionError.class, () -> assertThat(quick).hasItemsContaining("To do", "1. "));
        assertThrows(AssertionError.class, () -> assertThat(quick).hasItemsContaining("1. ", "To do", "Replay"));
        // a part is read as an item is: its whitespace normalised
        assertThat(quick).hasItemsContaining(" To  do", "Fix a\n failing", "Replay");
        // a pattern matches the whole item
        assertThrows(AssertionError.class, () -> assertThat(quick).hasItemsMatching("To", "1\\. .+", "Replay.+"));
    }

    @Test
    void anInvalidItemPatternFailsAtTheCallWithoutWaiting() {
        UnifiedList crumbs = breadcrumb();
        long start = System.nanoTime();

        assertThrows(java.util.regex.PatternSyntaxException.class,
                () -> assertThat(crumbs).hasItemsMatching("To do", "1\\. (.+"));

        assertTrue(System.nanoTime() - start < 150_000_000L, "waited for the timeout");
        assertEquals(List.of(), texts());
    }

    @Test
    void aMissingColumnReadsAsWithout() {
        fake.add("vaadin-grid", "testId", "archived");
        StepTarget grid = StepTarget.of(Wrappers.lazyElementOf(
                fake.page.find(com.vaadin.testing.unified.component.UnifiedGrid.class).withTestId("archived")));

        assertEquals("see grid (test id “archived”) with column “Archived on”",
                Phrases.forCheck(grid, "to have column", "Archived on").render());
        assertEquals("see grid (test id “archived”) without column “Archived on”",
                Phrases.forCheck(grid, "not to have column", "Archived on").render());
    }

    @Test
    void pageStepsReadAsTheUserWouldSayThem() {
        fake.page.navigate(PeopleView.class);
        fake.page.navigate("profile?tab=2");
        fake.page.pressKey("Escape");
        fake.page.goBack();
        fake.page.goForward();

        assertEquals(List.of("open People", "open “profile?tab=2”", "press “Escape”", "go back", "go forward"),
                texts());
    }

    @Test
    void openingTheRootRouteReadsSlashHoweverItIsSpelled() {
        fake.page.navigate("");
        fake.page.navigate("/");
        fake.page.navigate("users");

        assertEquals(List.of("open “/”", "open “/”", "open “users”"), texts());
    }

    @Test
    void aLinkClickBackToTheRootRouteReadsOpenSlash() {
        fake.add("a", "text", "Home", "href", "");
        fake.path = "users";
        fake.onClick = () -> fake.path = "";
        fake.page.find(UnifiedLink.class).withText("Home").click();

        assertEquals(List.of("click link “Home”", "open “/”"), texts());
    }

    static class PeopleView extends com.vaadin.flow.component.html.Div {}

    @Test
    void openingAViewWithQueryParametersNamesThem() {
        // issue #370
        fake.page.navigate(PeopleView.class, com.vaadin.flow.router.QueryParameters.of("week", "2026-11-02"));
        fake.page.navigate(PeopleView.class, new com.vaadin.flow.router.RouteParameters("owner", "ada"),
                com.vaadin.flow.router.QueryParameters.of("week", "2026-11-02"));
        fake.page.navigate(PeopleView.class, com.vaadin.flow.router.QueryParameters.empty());

        assertEquals(List.of("open People with “week=2026-11-02”", "open People with “owner=ada, week=2026-11-02”",
                "open People"), texts());
    }

    @Test
    void passwordValuesAndSecretsAreMasked() {
        fake.add("vaadin-password-field", "label", "Password")
                .add("vaadin-text-field", "label", "API key", "value", "k-123");

        fake.page.find(UnifiedSecretField.class).withLabel("Password").setValue("hunter2");
        fake.page.find(UnifiedTextField.class).withLabel("API key").setValue(fake.page.secret("k-123"));
        assertThat(fake.page.find(UnifiedTextField.class).withLabel("API key")).hasValue("k-123");

        String lines = fake.lines();
        assertTrue(lines.contains("fill secret field “Password” with “••••”"), lines);
        assertTrue(lines.contains("fill text field “API key” with “••••”"), lines);
        assertTrue(lines.contains("see text field “API key” with value “••••”"), lines);
        assertFalse(lines.contains("hunter2") || lines.contains("k-123"), lines);
        String json = new UserStepsReport("demo.FakeTest", "test", "test", "browserless", "passed", null,
                fake.steps).json();
        assertFalse(json.contains("hunter2") || json.contains("k-123"), json);
    }

    @Test
    void aSecretInAPathIsMaskedWhereTheStepOpensIt() {
        fake.page.navigate("review?token=" + fake.page.secret("60b4c2"));
        fake.page.navigate(fake.page.secret("magic/7f3e"));

        String lines = fake.lines();
        assertTrue(lines.contains("open “review?token=••••”"), lines);
        assertTrue(lines.contains("open “••••”"), lines);
        assertFalse(lines.contains("60b4c2") || lines.contains("7f3e"), lines);
        String json = new UserStepsReport("demo.FakeTest", "test", "test", "browserless", "passed", null,
                fake.steps).json();
        assertFalse(json.contains("60b4c2") || json.contains("7f3e"), json);
    }

    /** The Core Set's password field hides what is typed into it, and its values in a failed check (#555). */
    @Test
    void corePasswordFieldIsMaskedInStepsAndFailures() {
        fake.add("vaadin-password-field", "label", "Password", "value", "hunter")
                .add("vaadin-email-field", "label", "Email");

        fake.page.find(UnifiedPasswordField.class).withLabel("Password").setValue("hunter2");
        fake.page.find(UnifiedEmailField.class).withLabel("Email").setValue("ada@example.com");
        AssertionError error = assertThrows(AssertionError.class,
                () -> assertThat(fake.page.find(UnifiedPasswordField.class).withLabel("Password")).hasValue("hunter3"));

        String lines = fake.lines();
        assertTrue(lines.contains("fill password field “Password” with “••••”"), lines);
        assertTrue(lines.contains("fill email field “Email” with “ada@example.com”"), lines);
        assertTrue(lines.contains("see password field “Password” with value “••••”"), lines);
        assertFalse(lines.contains("hunter"), lines);
        assertTrue(error.getMessage().contains("password field “Password” to have value “••••”"), error.getMessage());
        assertFalse(error.getMessage().contains("hunter"), error.getMessage());
    }

    /** Only a password field's value is hidden: its label and error message are application text (#944). */
    @Test
    void aPasswordFieldsErrorMessageAndLabelAreShownInClear() {
        String rule = "need 6 or more chars, mixing digits, lowercase and uppercase letters";
        fake.add("vaadin-password-field", "label", "Password", "value", "abc", "invalid", "true",
                "errorMessage", rule);

        UnifiedPasswordField field = fake.page.find(UnifiedPasswordField.class).withLabel("Password");
        field.setValue("abc");
        assertThat(field).isInvalid().hasErrorMessage(rule).hasLabel("Password");
        AssertionError error = assertThrows(AssertionError.class,
                () -> assertThat(field).hasErrorMessage("too short"));

        assertEquals(List.of("fill password field “Password” with “••••”",
                "see password field “Password” invalid",
                "see password field “Password” with error message “" + rule + "”",
                "see password field “Password” with label “Password”",
                "see password field “Password” with error message “too short”"), texts());
        assertTrue(error.getMessage().contains("“too short”"), error.getMessage());
        String json = new UserStepsReport("demo.FakeTest", "test", "test", "browserless", "passed", null,
                fake.steps).json();
        assertTrue(json.contains(rule), json);
        assertFalse(fake.lines().contains("“abc”") || json.contains("“abc”") || json.contains("\"abc\""), json);
    }

    /**
     * On a password field, a named key, the element's text and a CSS value aren't the password: they read as they
     * are, and the step agrees with its failure. A key that types a character could be part of the password (#991,
     * #1016).
     */
    @Test
    void aPasswordFieldsNamedKeysTextAndCssValuesAreShownInClear() {
        FakePage browser = new FakePage(com.vaadin.testing.unified.TestingTool.PLAYWRIGHT,
                com.vaadin.testing.unified.ViewportSize.of(1280, 800));
        browser.add("vaadin-password-field", "label", "Password", "value", "hunter2", "text", "Show password",
                "css color", "rgb(0, 0, 0)");

        UnifiedPasswordField field = browser.page.find(UnifiedPasswordField.class).withLabel("Password");
        field.element().pressKey("Enter");
        field.element().pressKey("Control+A");
        field.element().pressKey("a");
        field.element().pressKey("Shift+H");
        assertThat(field).hasText("Show password").hasTextContaining("Show").hasTextMatching("Show \\w+");
        AssertionError error = assertThrows(AssertionError.class,
                () -> assertThat(field).hasCssValue("color", "rgb(255, 0, 0)"));

        List<String> texts = browser.steps.entries().stream().filter(Step.class::isInstance)
                .map(e -> ((Step) e).phrase().render()).toList();
        assertEquals(List.of("press “Enter” on password field “Password”",
                "press “Control+A” on password field “Password”",
                "press “••••” on password field “Password”",
                "press “••••” on password field “Password”",
                "see password field “Password” with text “Show password”",
                "see password field “Password” with text containing “Show”",
                "see password field “Password” with text matching “Show \\w+”",
                "see password field “Password” with CSS color “rgb(255, 0, 0)”"), texts);
        assertTrue(error.getMessage().contains("“rgb(255, 0, 0)”"), error.getMessage());
        assertTrue(error.getMessage().contains("rgb(0, 0, 0)"), error.getMessage());
    }

    @Test
    void namedKeysAreTheOnesThatTypeNoCharacter() {
        for (String key : List.of("Enter", "Tab", "ArrowDown", "Escape", "Control+A", "Meta+v", "Control++", "F2")) {
            assertTrue(Phrases.namedKey(new Object[] { key }), key);
        }
        for (String key : List.of("a", "7", "+", "Shift+A", "shift+a", "é", "😀")) {
            assertFalse(Phrases.namedKey(new Object[] { key }), key);
        }
    }

    @Test
    void longValuesAreCut() {
        fake.add("vaadin-text-field", "label", "Notes");
        String value = "x".repeat(100);

        fake.page.find(UnifiedTextField.class).withLabel("Notes").setValue(value);

        assertEquals(List.of("fill text field “Notes” with “" + "x".repeat(79) + "…”"), texts());
        assertEquals(80, Phrase.cut(value).length());
        assertEquals("short", Phrase.cut("short"));
    }

    @Test
    void callsTheRecorderCantSeeAreOneGapLinePerRun() {
        fake.add("vaadin-button", "text", "Save");
        UnifiedButton save = fake.page.find(UnifiedButton.class).withText("Save");

        save.tryUnwrap(Button.class);
        fake.page.tryUnwrap(Object.class);
        save.element().tryUnwrap(Button.class);
        save.click();
        fake.page.waitUntil(() -> save.isVisible());
        fake.page.waitUntil(() -> true);
        fake.page.find(UnifiedButton.class).where(e -> true).click();

        assertEquals(List.of(
                "… 3 calls outside the Unified API (Escape Hatch)",
                "click button “Save”",
                "… 2 calls outside the Unified API (waitUntil)",
                "… 1 call outside the Unified API (where(..) condition)",
                "click button (matching a condition)"), texts());
    }

    @Test
    void theApiReachingItsOwnTypesIsNoGap() {
        fake.add("vaadin-button", "text", "Save");

        fake.page.find(UnifiedButton.class).withText("Save").tryUnwrap(com.vaadin.testing.unified.spi.GridAccess.class);

        assertEquals(List.of(), texts());
    }

    @Test
    void stepsNestAndNumberTheirUserSteps() {
        fake.add("vaadin-button", "text", "Save");
        UnifiedButton save = fake.page.find(UnifiedButton.class).withText("Save");

        save.click();
        fake.page.step("Edit Alan Turing", () -> {
            save.click();
            fake.page.step("Save the form", save::click);
            save.click();
        });
        save.click();

        assertEquals("""
                   1  click button “Save”
                   2  Edit Alan Turing
                      2.1  click button “Save”
                      2.2  Save the form
                         2.2.1  click button “Save”
                      2.3  click button “Save”
                   3  click button “Save”
                """, fake.lines());
        Group group = (Group) fake.steps.entries().get(1);
        assertEquals("UserStepWordingTest.java", group.callSite().file());
        assertEquals("stepsNestAndNumberTheirUserSteps", group.callSite().method());
        Step inner = (Step) ((Group) group.children().get(1)).children().get(0);
        assertEquals("2.2.1", inner.index());
        assertEquals(3, inner.number());
    }

    @Test
    void aFailureInsideAStepPointsAtTheStepFirstThenTheInnerLine() {
        UnifiedButton missing = fake.page.find(UnifiedButton.class).withText("Missing");

        AssertionError error = assertThrows(AssertionError.class,
                () -> fake.page.step("Outer", () -> fake.page.step("Inner", missing::click)));

        Step failed = fake.steps.stepThatThrew(error);
        assertEquals("1.1.1", failed.index());
        assertEquals(Status.FAILED, failed.status());
        assertSame(error, failed.error());
        List<CallSite> path = failed.codePath();
        assertEquals(3, path.size(), path.toString());
        assertTrue(path.get(0).line() < path.get(1).line() || path.get(0).line() == path.get(1).line(),
                path.toString());
        path.forEach(site -> assertEquals("UserStepWordingTest.java", site.file()));
        assertEquals(2, fake.steps.groupsThatThrew(error).size());
        assertTrue(fake.lines().contains("1.1.1  click button “Missing”   ✘"), fake.lines());
    }

    /** JUnit's own frames (AssertionFailureBuilder, Assertions) are not the line inside the step. */
    @Test
    void aJUnitAssertionFailingInsideAStepPointsAtTheAssertionsLine() {
        int[] assertionLine = new int[1];
        AssertionError error = null;
        // not in an assertThrows, as a test has none around it: JUnit 6.1 cuts the frames below the outermost assertion
        try {
            fake.page.step("Check the case", () -> {
                assertionLine[0] = new Throwable().getStackTrace()[0].getLineNumber() + 1;
                assertEquals("a", "b");
            });
        } catch (AssertionError e) {
            error = e;
        }
        assertNotNull(error);

        List<CallSite> path = new UserStepsReport("demo.FakeTest", "test", "test", "browserless", "failed", error,
                fake.steps).codePath();
        assertEquals(2, path.size(), path.toString());
        CallSite inner = path.get(1);
        assertEquals("UserStepWordingTest.java", inner.file(), inner.toString());
        assertEquals(assertionLine[0], inner.line(), inner.toString());
        assertEquals("aJUnitAssertionFailingInsideAStepPointsAtTheAssertionsLine", inner.method());
    }

    /** AssertJ, Hamcrest and opentest4j frames are skipped like JUnit's. */
    @Test
    void anAssertJFailurePointsAtTheTestsLineNotAssertJs() {
        AssertionError error = new AssertionError("expected a but was b");
        error.setStackTrace(new StackTraceElement[] {
                new StackTraceElement("org.opentest4j.AssertionFailedError", "<init>", "AssertionFailedError.java", 40),
                new StackTraceElement("org.assertj.core.error.ShouldBeEqual", "newAssertionError", "ShouldBeEqual.java",
                        104),
                new StackTraceElement("org.assertj.core.api.AbstractAssert", "isEqualTo", "AbstractAssert.java", 201),
                new StackTraceElement("org.hamcrest.MatcherAssert", "assertThat", "MatcherAssert.java", 20),
                new StackTraceElement("demo.EditPersonIT", "lambda$editPerson$0", "EditPersonIT.java", 119),
                new StackTraceElement("com.vaadin.testing.unified.UnifiedPage", "step", "UnifiedPage.java", 50)});

        assertEquals("EditPersonIT.java:119 (editPerson)", CallSite.of(error).orElseThrow().toString());
    }

    /** The expected items in the test's order, so two runs of a scenario word the step alike. */
    @Test
    void selectedItemsAreNamedInTheTestsOrder() {
        FakePage fake = new FakePage().add("vaadin-multi-select-combo-box", "label", "Toppings");
        var toppings = fake.page.find(com.vaadin.testing.unified.component.UnifiedMultiSelectComboBox.class)
                .withLabel("Toppings");

        // the fake page has no selection to read, so the check fails; its step is recorded all the same
        org.junit.jupiter.api.Assertions.assertThrows(Throwable.class, () -> com.vaadin.testing.unified.assertion
                .UnifiedAssertions.assertThat(toppings).hasSelectedItems("Olives", "Ham", "Cheese", "Basil", "Corn", "Egg"));

        org.junit.jupiter.api.Assertions.assertTrue(fake.lines().contains("see multi-select combo box “Toppings” with "
                + "selected items “Olives”, “Ham”, “Cheese”, “Basil”, “Corn”, “Egg”"), fake.lines());
    }
}
