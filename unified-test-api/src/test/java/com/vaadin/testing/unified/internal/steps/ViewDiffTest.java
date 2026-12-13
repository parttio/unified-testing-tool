package com.vaadin.testing.unified.internal.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.internal.FindableView.ViewComponent;
import com.vaadin.testing.unified.spi.ElementFacts.Node;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The View Diff of an action (ADR 0027): the View Changes between the view before it and the view before the next
 * action, one line per component.
 */
class ViewDiffTest {

    private static Node node(int id) {
        return new Node(1, id);
    }

    private static ViewComponent c(Node key, String kind, String name, String value, String... states) {
        return new ViewComponent(key, kind, name, value, List.of(states));
    }

    private static ViewDiff.View view(ViewComponent... components) {
        return new ViewDiff.View("people", List.of(components));
    }

    private static List<String> lines(ViewDiff.View before, ViewDiff.View after) {
        return lines(before, after, Phrase.of("click", null));
    }

    private static List<String> lines(ViewDiff.View before, ViewDiff.View after, Phrase action) {
        return ViewDiff.between(before, after, action).changes().stream().map(ViewDiff.ViewChange::text).toList();
    }

    @Test
    void theSameComponentWithAnotherStateIsOneChangedLine() {
        assertEquals(List.of("~ button “Save”: enabled → disabled"),
                lines(view(c(node(9), "button", "Save", null)), view(c(node(9), "button", "Save", null, "disabled"))));
    }

    @Test
    void eachViewChangeHasItsComponentsKeyAndChangedStates() {
        ViewDiff.ViewChange change = ViewDiff.between(view(c(node(9), "button", "Save", null)),
                view(c(node(9), "button", "Saving…", null, "disabled")), null).changes().get(0);

        assertEquals(new ViewDiff.ViewChange(ViewDiff.Change.CHANGED, node(9), "button", "Save",
                List.of(new ViewDiff.StateChange("name", "“Save”", "“Saving…”"),
                        new ViewDiff.StateChange("disabled", "enabled", "disabled")),
                0, "~ button “Save” → “Saving…”: enabled → disabled"), change);
    }

    /** A view that also read inside the Template {@code template} (#943). */
    private static ViewDiff.View inTemplate(String template, List<ViewComponent> page, ViewComponent... inside) {
        return new ViewDiff.View("people", page, java.util.Map.of(template, List.of(inside)));
    }

    @Test
    void aChangeInsideATemplateBothViewsReadIsAViewChange() {
        ViewDiff.View before = inTemplate("panel", List.of(), c(node(20), "button", "Apply", null, "disabled"));
        ViewDiff.View after = inTemplate("panel", List.of(), c(node(20), "button", "Apply", null));

        assertEquals(List.of("~ button “Apply”: disabled → enabled"), lines(before, after));
    }

    @Test
    void whatIsInsideATemplateOnlyOneViewReadIsNoChange() {
        ViewDiff.View before = view(c(node(9), "button", "Help", null));
        ViewDiff.View after = inTemplate("panel", List.of(c(node(9), "button", "Help", null)),
                c(node(20), "button", "Apply", null, "disabled"));

        assertTrue(ViewDiff.between(before, after, null).changedNothing());
    }

    /**
     * A Template one view couldn't read is a line after the View Changes, so its action isn't Changed nothing: a
     * change inside it wasn't seen (#1014).
     */
    @Test
    void aTemplateAViewCouldntReadIsSaidAfterTheViewChanges() {
        ViewDiff.View before = inTemplate("orders panel", List.of(c(node(9), "button", "Add", null)),
                c(node(20), "button", "Apply", null));
        ViewDiff.View after = new ViewDiff.View("people", List.of(c(node(9), "button", "Add", null, "disabled")),
                java.util.Map.of(), java.util.Map.of("orders panel", "2 match"));

        ViewDiff diff = ViewDiff.between(before, after, null);
        assertEquals(List.of("~ button “Add”: enabled → disabled",
                "? orders panel: not read (2 match)"), diff.listed());
        assertEquals(List.of("? orders panel: not read (2 match)"), diff.notRead());

        ViewDiff quiet = ViewDiff.between(before, new ViewDiff.View("people",
                List.of(c(node(9), "button", "Add", null)), java.util.Map.of(),
                java.util.Map.of("orders panel", "2 match")), null);
        assertTrue(quiet.changes().isEmpty(), quiet.toString());
        assertTrue(!quiet.changedNothing() && !quiet.onlyStated(), "not read is not changed nothing");
    }

    @Test
    void aComponentInATemplatesLightDomIsComparedOnceAsThePages() {
        ViewDiff.View before = inTemplate("panel", List.of(c(node(9), "button", "Help", null)),
                c(node(9), "button", "Help", null));
        ViewDiff.View after = inTemplate("panel", List.of(c(node(9), "button", "Help", null, "disabled")),
                c(node(9), "button", "Help", null, "disabled"));

        assertEquals(List.of("~ button “Help”: enabled → disabled"), lines(before, after));
    }

    @Test
    void nothingChangedIsAnEmptyViewDiff() {
        ViewDiff.View view = view(c(node(9), "button", "Save", null), c(node(7), "text field", "Name", "Alan"));

        assertTrue(ViewDiff.between(view, view(c(node(9), "button", "Save", null),
                c(node(7), "text field", "Name", "Alan")), null).changedNothing());
    }

    @Test
    void aRenameIsAChangeOfTheSameComponentNotOneVanishingAndAnotherAppearing() {
        assertEquals(List.of("~ button “Save” → “Saving…”: enabled → disabled"),
                lines(view(c(node(9), "button", "Save", null)),
                        view(c(node(9), "button", "Saving…", null, "disabled"))));
    }

    @Test
    void aComponentThatAppearsOrVanishesIsOneLineWithAllItsStates() {
        assertEquals(List.of("+ text field “Email” = “a@” (invalid: “Enter a valid email”; required)",
                "+ grid, 3 rows: Name", "- button “Delete”"),
                lines(view(c(node(9), "button", "Delete", null)),
                        view(c(node(7), "text field", "Email", "a@", "invalid: “Enter a valid email”", "required"),
                                c(node(8), "grid", null, null, "3 rows: Name"))));
    }

    @Test
    void becomingHiddenIsAChangeNotAVanishing() {
        assertEquals(List.of("~ button “Menu”: visible → hidden"),
                lines(view(c(node(9), "button", "Menu", null)), view(c(node(9), "button", "Menu", null, "hidden"))));
    }

    @Test
    void everyChangedStateOfAComponentIsOnItsOneLine() {
        assertEquals(List.of("~ text field “Email”: valid → invalid (“Enter a valid email”); “a@” → “a@b”",
                "~ tab sheet: selected tab “Profile” → “Security”", "~ checkbox “Active”: checked → unchecked",
                "~ grid: 12 → 13 rows", "~ message list: 2 → 3 messages"),
                lines(view(c(node(1), "text field", "Email", "a@"),
                        c(node(2), "tab sheet", null, null, "selected tab “Profile”"),
                        c(node(3), "checkbox", "Active", null, "checked"),
                        c(node(4), "grid", null, null, "12 rows: Name, Email"),
                        c(node(5), "message list", null, null, "2 messages")),
                        view(c(node(1), "text field", "Email", "a@b", "invalid: “Enter a valid email”"),
                                c(node(2), "tab sheet", null, null, "selected tab “Security”"),
                                c(node(3), "checkbox", "Active", null),
                                c(node(4), "grid", null, null, "13 rows: Name, Email"),
                                c(node(5), "message list", null, null, "3 messages"))));
    }

    @Test
    void aStateThePageMarksWithAriaIsAChange() {
        assertEquals(List.of("~ button “Bold”: not pressed → pressed", "~ list item “Step 2”: selected → not selected",
                "~ list item “Step 3”: not selected → selected", "~ span “Fix”: not current → current step",
                "~ button “Help”: collapsed → expanded"),
                lines(view(c(node(1), "button", "Bold", null), c(node(2), "list item", "Step 2", null, "selected"),
                        c(node(3), "list item", "Step 3", null), c(node(4), "span", "Fix", null),
                        c(node(5), "button", "Help", null)),
                        view(c(node(1), "button", "Bold", null, "pressed"), c(node(2), "list item", "Step 2", null),
                                c(node(3), "list item", "Step 3", null, "selected"),
                                c(node(4), "span", "Fix", null, "current step"),
                                c(node(5), "button", "Help", null, "expanded"))));
        assertEquals(List.of("~ span “Fix”: current page → current step"),
                lines(view(c(node(4), "span", "Fix", null, "current page")),
                        view(c(node(4), "span", "Fix", null, "current step"))));
    }

    @Test
    void aGridWhoseColumnsChangedShowsItsWholeSummary() {
        assertEquals(List.of("~ grid: 12 rows: Name, Email → 12 rows: Name"),
                lines(view(c(node(4), "grid", null, null, "12 rows: Name, Email")),
                        view(c(node(4), "grid", null, null, "12 rows: Name"))));
    }

    // ---------------------------------------------------------------- containers

    private static ViewComponent in(Node container, Node key, String kind, String name) {
        return new ViewComponent(key, kind, name, null, List.of(), container);
    }

    @Test
    void aContainerThatAppearsIsOneLineCountingWhatIsInside() {
        assertEquals(List.of("+ dialog “Edit person” (3 components)"),
                lines(view(c(node(1), "button", "Edit", null)),
                        view(c(node(1), "button", "Edit", null), c(node(20), "dialog", "Edit person", null),
                                in(node(20), node(21), "text field", "Name"),
                                in(node(20), node(22), "details", "More"),
                                in(node(22), node(23), "text field", "Phone"))));
    }

    @Test
    void aContainerThatVanishesIsOneLineCountingWhatWasInside() {
        assertEquals(List.of("~ button “Edit”: disabled → enabled", "- dialog “Edit person” (1 component)"),
                lines(view(c(node(1), "button", "Edit", null, "disabled"), c(node(20), "dialog", "Edit person", null),
                        in(node(20), node(21), "text field", "Name")),
                        view(c(node(1), "button", "Edit", null))));
    }

    @Test
    void aComponentAddedToAContainerThatWasThereIsItsOwnLine() {
        assertEquals(List.of("+ text field “Phone”"),
                lines(view(c(node(20), "dialog", "Edit person", null)),
                        view(c(node(20), "dialog", "Edit person", null), in(node(20), node(23), "text field",
                                "Phone"))));
    }

    // ---------------------------------------------------------------- left out, and the path

    @Test
    void aNewPathIsTheOnlyLineWithTheNewViewsComponentsCounted() {
        ViewDiff diff = ViewDiff.between(view(c(node(1), "button", "Edit", null)),
                new ViewDiff.View("profile", List.of(c(node(30), "text field", "Name", "Ada"),
                        c(node(31), "button", "Save", null))), Phrase.of("click", null));

        assertEquals(List.of("~ path “/people” → “/profile” (2 components)"),
                diff.changes().stream().map(ViewDiff.ViewChange::text).toList());
        assertEquals(List.of(new ViewDiff.StateChange("path", "/people", "/profile")), diff.changes().get(0).states());
    }

    @Test
    void aNotificationVanishingIsNoViewChangeButOneAppearingIs() {
        ViewComponent saved = c(node(40), "notification", "Saved", null);
        ViewComponent deleted = c(node(41), "notification", "Deleted", null);

        assertEquals(List.of("+ notification “Deleted”"), lines(view(saved), view(deleted)));
    }

    @Test
    void aNotificationClosingWhileItStaysInThePageIsNoViewChangeEither() {
        // its timed close leaves it in the page, not opened, for its closing animation: the same as vanishing
        ViewComponent open = c(node(40), "notification", "Saved", null);
        ViewComponent closing = c(node(40), "notification", "Saved", null, "hidden");

        assertEquals(List.of(), lines(view(open), view(closing)));
        assertEquals(List.of("~ notification “Saved”: hidden → visible"), lines(view(closing), view(open)),
                "a notification opened again is a View Change");
    }

    @Test
    void theValueAFillStatesIsLeftOutUnlessTheApplicationAlteredIt() {
        StepTarget amount = StepTarget.of("decimal field").withName("Amount");
        StepTarget name = StepTarget.of("text field").withName("Name");

        assertEquals(List.of("~ decimal field “Amount”: “” → “1 000”"),
                lines(view(c(node(1), "decimal field", "Amount", null)),
                        view(c(node(1), "decimal field", "Amount", "1 000")),
                        Phrase.of("fill", amount, List.of("1000"))));
        assertEquals(List.of(), lines(view(c(node(2), "text field", "Name", "Alan")),
                view(c(node(2), "text field", "Name", "Ada")), Phrase.of("fill", name, List.of("Ada"))));
        assertEquals(List.of("~ text field “Name”: valid → invalid (“Required”)"),
                lines(view(c(node(2), "text field", "Name", "Alan")),
                        view(c(node(2), "text field", "Name", null, "invalid: “Required”")),
                        Phrase.of("clear", name)));
    }

    @Test
    void theStateACheckOrATabSelectionStatesIsLeftOut() {
        StepTarget active = StepTarget.of("checkbox").withName("Active");
        StepTarget tabs = StepTarget.of("tab sheet");

        assertEquals(List.of(), lines(view(c(node(3), "checkbox", "Active", null)),
                view(c(node(3), "checkbox", "Active", null, "checked")), Phrase.of("check", active)));
        assertEquals(List.of(), lines(view(c(node(2), "tab sheet", null, null, "selected tab “Profile”")),
                view(c(node(2), "tab sheet", null, null, "selected tab “Security”")),
                Phrase.template("select", "select tab {value} in", tabs, List.of("Security"))));
    }

    @Test
    void focusMovingIsOneChangeOnTheComponentItMovedTo() {
        // a click whose listener focuses a field: the field gets focus, the button it left is no line (#1170)
        assertEquals(List.of("~ text field “Note”: not focused → focused"),
                lines(view(c(node(1), "button", "Add a note", null, "focused"), c(node(2), "text field", "Note", null)),
                        view(c(node(1), "button", "Add a note", null), c(node(2), "text field", "Note", null, "focused"))));
        // with another change, focus is none: a browser moves it on its own as a dialog opens or closes
        assertEquals(List.of("~ text field “Note”: hidden → visible", "- dialog “Delete?”"), lines(
                view(c(node(1), "button", "Delete", null), c(node(2), "text field", "Note", null, "hidden"),
                        c(node(3), "dialog", "Delete?", null, "focused")),
                view(c(node(1), "button", "Delete", null, "focused"), c(node(2), "text field", "Note", null, "focused"))));
        assertEquals(List.of("+ dialog “Delete?”"), lines(view(c(node(1), "button", "Delete", null, "focused")),
                view(c(node(1), "button", "Delete", null), c(node(3), "dialog", "Delete?", null, "focused"))),
                "focus on what appeared is part of its appearing");
        // focus leaving for nothing listed is no View Change
        assertEquals(List.of(), lines(view(c(node(1), "button", "Help", null, "focused")),
                view(c(node(1), "button", "Help", null))));
    }

    @Test
    void focusOnTheComponentTheActionActedOnIsLeftOut() {
        StepTarget help = StepTarget.of("button").withName("Help");
        StepTarget name = StepTarget.of("text field").withName("Name");
        ViewDiff.View unfocused = view(c(node(1), "button", "Help", null));
        ViewDiff.View focused = view(c(node(1), "button", "Help", null, "focused"));

        // a focus states it, as a fill states the value it typed
        ViewDiff focus = ViewDiff.between(unfocused, focused, Phrase.of("focus", help));
        assertEquals(List.of(), focus.changes());
        assertTrue(focus.stated());
        // a click focuses its button on one Testing Tool and not another: no change, so a missed one changed nothing
        assertTrue(ViewDiff.between(unfocused, focused, Phrase.of("click", help)).changedNothing());
        assertEquals(List.of(), lines(view(c(node(2), "text field", "Name", null)),
                view(c(node(2), "text field", "Name", "Ada", "focused")), Phrase.of("fill", name, List.of("Ada"))));
        // a Step Target without a name is any component of its kind, as a read resolves it
        StepTarget toggle = StepTarget.of("drawer toggle");
        assertTrue(ViewDiff.between(view(c(node(3), "drawer toggle", "Menu", null)),
                view(c(node(3), "drawer toggle", "Menu", null, "focused")), Phrase.of("focus", toggle)).onlyStated());
        // focus the application moved to another component is a View Change
        assertEquals(List.of("~ text field “Name”: not focused → focused"), lines(
                view(c(node(1), "button", "Help", null), c(node(2), "text field", "Name", null)),
                view(c(node(1), "button", "Help", null), c(node(2), "text field", "Name", null, "focused")),
                Phrase.of("click", help)));
    }

    // ---------------------------------------------------------------- without keys

    @Test
    void componentsWithoutAKeyAreMatchedByKindAndName() {
        assertEquals(List.of("~ button “Save”: enabled → disabled"),
                lines(view(c(null, "button", "Save", null), c(null, "button", "Cancel", null)),
                        view(c(null, "button", "Save", null, "disabled"), c(null, "button", "Cancel", null))));
    }

    @Test
    void alikeComponentsWithoutAKeyThatDidNotChangeAreNoViewChange() {
        assertEquals(List.of("+ button “Remove”"),
                lines(view(c(null, "button", "Remove", null), c(null, "button", "Remove", null, "disabled")),
                        view(c(null, "button", "Remove", null), c(null, "button", "Remove", null),
                                c(null, "button", "Remove", null, "disabled"))));
    }

    @Test
    void aComponentWithoutAKeyThatCantBeToldApartVanishesAndAppears() {
        assertEquals(List.of("+ button “Remove” (disabled)", "+ button “Remove” (disabled)", "- button “Remove”",
                "- button “Remove”"),
                lines(view(c(null, "button", "Remove", null), c(null, "button", "Remove", null)),
                        view(c(null, "button", "Remove", null, "disabled"),
                                c(null, "button", "Remove", null, "disabled"))));
    }

    // ---------------------------------------------------------------- a container a User Step named (#1162)

    private static final String LIVE = "container (class name “g-live”)";

    /** A view that read the container {@link #LIVE}, as a User Step named it. */
    private static ViewDiff.View named(ViewDiff.Container live) {
        return new ViewDiff.View("people", List.of(), java.util.Map.of(), java.util.Map.of(),
                java.util.Map.of(LIVE, live));
    }

    private static ViewDiff.Container shown(String text) {
        return ViewDiff.Container.shown("container", text);
    }

    @Test
    void textAddedToAContainerAStepNamedIsAChangedLineThatSaysWhatWasAdded() {
        List<ViewDiff.ViewChange> changes = ViewDiff.between(named(shown("Live: held before step 2")),
                named(shown("Live: held before step 2 Card declined: the card was refused")), null).changes();

        assertEquals(List.of("~ container (class name “g-live”): text adds “Card declined: the card was refused”"),
                changes.stream().map(ViewDiff.ViewChange::text).toList());
        assertEquals(LIVE, changes.get(0).container());
    }

    @Test
    void aChangedWordInAContainerIsShownWholeNotAsTheCharactersThatDiffer() {
        assertEquals(List.of("~ container (class name “g-live”): text “3” → “13”"),
                lines(named(shown("Saved 3 orders")), named(shown("Saved 13 orders"))));
        assertEquals(List.of("~ container (class name “g-live”): text loses “No change to apply”"),
                lines(named(shown("Pick one No change to apply")), named(shown("Pick one"))));
    }

    @Test
    void aContainerThatAppearsVanishesOrHidesIsALineOfItsOwn() {
        ViewDiff.Container absent = ViewDiff.Container.absent("container");
        assertEquals(List.of("+ container (class name “g-live”): text “Card declined”"),
                lines(named(absent), named(shown("Card declined"))));
        assertEquals(List.of("- container (class name “g-live”)"), lines(named(shown("Card declined")), named(absent)));
        assertEquals(List.of("~ container (class name “g-live”): visible → hidden"),
                lines(named(shown("Card declined")), named(ViewDiff.Container.hidden("container"))));
        assertEquals(List.of("~ container (class name “g-live”): hidden → visible"),
                lines(named(ViewDiff.Container.hidden("container")), named(shown("Card declined"))));
    }

    @Test
    void aContainerOnlyOneViewReadOrThatDidNotChangeIsNoChange() {
        assertEquals(List.of(), lines(view(), named(shown("Card declined"))));
        assertEquals(List.of(), lines(named(shown("Card declined")), named(shown("Card declined"))));
        assertEquals(List.of(), lines(named(ViewDiff.Container.hidden("container")),
                named(ViewDiff.Container.hidden("container"))));
    }
}
