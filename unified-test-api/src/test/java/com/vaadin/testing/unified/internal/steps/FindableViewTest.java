package com.vaadin.testing.unified.internal.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Tag;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.component.UnifiedDialog;
import com.vaadin.testing.unified.internal.FindableView;
import com.vaadin.testing.unified.spi.ElementFacts;
import com.vaadin.testing.unified.query.CommonFilters;
import com.vaadin.testing.unified.query.TextFilter;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The Findable View ({@code describe()}) on a fake page. Public for its custom Wrapper. */
public class FindableViewTest {

    private final FakePage fake = new FakePage();
    private final UnifiedPage page = fake.page;

    // ---------------------------------------------------------------- Reach, in a browser (ADR 0011)

    private static final com.vaadin.testing.unified.ViewportSize PHONE =
            new com.vaadin.testing.unified.ViewportSize("phone", 375, 667);

    /** The layout script's result with these matches for the first target, the Findable View's first type. */
    private static String layout(String matchesOfEveryTarget) {
        return "{\"findings\":[],\"matches\":" + matchesOfEveryTarget + ",\"appLayouts\":[],\"menuBars\":[]}";
    }

    @Test
    void inABrowserTheViewSaysWhichViewportItDescribes() {
        FakePage browser = new FakePage(com.vaadin.testing.unified.TestingTool.PLAYWRIGHT, PHONE);
        browser.add("vaadin-button", "text", "Save");
        browser.layout = layout("[]");

        assertEquals("Findable view of “/people” on playwright at Viewport phone 375 × 667: 1 component",
                browser.page.describe().lines().findFirst().orElseThrow());
    }

    @Test
    void inABrowserEachLineSaysWhatClipsCoversOrHidesItsComponent() {
        FakePage browser = new FakePage(com.vaadin.testing.unified.TestingTool.PLAYWRIGHT, PHONE);
        browser.add("vaadin-button", "text", "Save").add("vaadin-button", "text", "Delete")
                .add("vaadin-button", "text", "Share", "visible", "false").add("vaadin-button", "text", "Help");
        browser.reaches.put("vaadin-button", List.of("behind:the AppLayout drawer", "clipped:div#box",
                "hidden:the MenuBar overflow", "after scroll"));

        assertEquals(List.of(
                "button “Save” (behind the AppLayout drawer)  page.find(UnifiedButton.class).withText(\"Save\")",
                "button “Delete” (clipped)               page.find(UnifiedButton.class).withText(\"Delete\")",
                "button “Share” (hidden in the MenuBar overflow)  page.find(UnifiedButton.class).withText(\"Share\")",
                "button “Help”                           page.find(UnifiedButton.class).withText(\"Help\")"),
                lines(browser.page.describe()));
    }

    @Test
    void aCoverTheViewListsIsNamedAsTheViewNamesIt() {
        FakePage browser = new FakePage(com.vaadin.testing.unified.TestingTool.PLAYWRIGHT, PHONE);
        browser.add("vaadin-button", "text", "Save").add("vaadin-button", "text", "Menu");
        browser.reaches.put("vaadin-button", List.of("behind#vaadin-button@1", "visible"));

        assertEquals("button “Save” (behind button “Menu”)  page.find(UnifiedButton.class).withText(\"Save\")",
                lines(browser.page.describe()).get(0));
    }

    @Test
    void whenTheScriptAndTheLookupDisagreeOnHowManyThereAreTheLinesSayNothingOfReach() {
        FakePage browser = new FakePage(com.vaadin.testing.unified.TestingTool.PLAYWRIGHT, PHONE);
        browser.add("vaadin-button", "text", "Save").add("vaadin-button", "text", "Delete");
        browser.reaches.put("vaadin-button", List.of("clipped:div#box"));

        assertEquals(List.of("button “Save”    page.find(UnifiedButton.class).withText(\"Save\")",
                "button “Delete”  page.find(UnifiedButton.class).withText(\"Delete\")"), lines(browser.page.describe()));
    }

    @Test
    void clickingAComponentSomethingCoversFailsSayingWhatCoversIt() {
        FakePage browser = new FakePage(com.vaadin.testing.unified.TestingTool.PLAYWRIGHT, PHONE);
        browser.add("vaadin-button", "text", "Save");
        RuntimeException intercepted = new RuntimeException("<div part=\"backdrop\"> intercepts pointer events");
        browser.clickError = intercepted;
        browser.subjectReach = "behind:the AppLayout drawer";

        com.vaadin.testing.unified.UnifiedAssertionError e = org.junit.jupiter.api.Assertions.assertThrows(
                com.vaadin.testing.unified.UnifiedAssertionError.class,
                () -> browser.page.find(com.vaadin.testing.unified.component.UnifiedButton.class).withText("Save").click());

        assertEquals("a reachable button with text “Save”", e.getExpected());
        assertEquals("behind the AppLayout drawer", e.getFound());
        org.junit.jupiter.api.Assertions.assertSame(intercepted, e.getCause());
    }

    @Test
    void withLayoutChecksAMeasuredStepListsThePagesComponentsWithTheirReach() throws Exception {
        FakePage browser = new FakePage(com.vaadin.testing.unified.TestingTool.PLAYWRIGHT, PHONE);
        browser.steps.layoutChecks(false, null);
        browser.add("vaadin-button", "text", "Save").add("vaadin-button", "text", "Menu", "visible", "false");
        browser.reaches.put("vaadin-button", List.of("behind#vaadin-button@1", "hidden:the AppLayout drawer"));

        browser.page.navigate("people");

        browser.steps.finish();
        tools.jackson.databind.JsonNode components = new tools.jackson.databind.ObjectMapper().readTree(
                new UserStepsReport("demo.PeopleTest", "opens", "opens", "playwright", "passed", null, browser.steps)
                        .json()).get("steps").get(0).get("layout").get("components");
        assertEquals("[{\"line\":\"button “Save”\",\"reach\":\"behind\",\"by\":\"button “Menu”\"},"
                + "{\"line\":\"button “Menu”\",\"reach\":\"hidden\",\"by\":\"the AppLayout drawer\"}]",
                components.toString());
    }

    @Test
    void aReplayMarksTheLineOfItsHeldStepsTarget() {
        fake.add("vaadin-text-field", "label", "Name")
                .add("vaadin-button", "text", "Save");
        com.vaadin.testing.unified.UnifiedElement save = com.vaadin.testing.unified.internal.Wrappers.lazyElementOf(
                page.find(com.vaadin.testing.unified.component.UnifiedButton.class).withText("Save")).tryConcrete()
                .orElseThrow();

        assertEquals("""
                Findable view of “/people” on browserless: 2 components
                text field “Name”  page.find(UnifiedTextField.class).withLabel("Name")
                button “Save”      page.find(UnifiedButton.class).withText("Save")   ← held step
                """, com.vaadin.testing.unified.internal.FindableView.ofPage(
                        ((com.vaadin.testing.unified.internal.UnifiedPageImpl) page).run(), save));
    }

    @Test
    void eachComponentWithItsNameStateAndLookup() {
        fake.add("vaadin-text-field", "label", "Name", "value", "Alan Turing")
                .add("vaadin-text-field", "label", "Email")
                .add("vaadin-button", "text", "Save", "enabled", "false")
                .add("vaadin-button", "text", "Cancel")
                .add("vaadin-checkbox", "label", "Active", "checked", "true");

        assertEquals("""
                Findable view of “/people” on browserless: 5 components
                text field “Name” = “Alan Turing”  page.find(UnifiedTextField.class).withLabel("Name")
                text field “Email”                 page.find(UnifiedTextField.class).withLabel("Email")
                checkbox “Active” (checked)        page.find(UnifiedCheckbox.class).withLabel("Active")
                button “Save” (disabled)           page.find(UnifiedButton.class).withText("Save")
                button “Cancel”                    page.find(UnifiedButton.class).withText("Cancel")
                """, page.describe());
    }

    @Test
    void aKindWhoseLookupFailsIsNamedWithTheErrorRatherThanLeftOut() {
        fake.add("vaadin-button", "text", "Save");
        fake.findErrors.put("a", new UnsupportedOperationException("Browserless can't read this link's text\nmore"));

        assertEquals("""
                Findable view of “/people” on browserless: 1 component
                button “Save”  page.find(UnifiedButton.class).withText("Save")
                Not listed: link (UnsupportedOperationException: Browserless can't read this link's text)
                """, page.describe());
    }

    @Test
    void aMessageListShowsItsMessageCount() {
        fake.add("vaadin-message-list", "messages", "Assistant:Hi!|You:Soup|Assistant:Here is a recipe.");

        assertEquals(List.of("message list, 3 messages  page.find(UnifiedMessageList.class)"), lines(page.describe()));
    }

    @Test
    void aSummaryReadWithTheFactsIsPrintedWithoutAskingTheGridOrTheMessageList() {
        fake.summariesInFacts = true;
        fake.add("vaadin-grid", "headers", "Name,,Email", "rows", "Alan|1|alan@x;Ada|2|ada@x")
                .add("vaadin-message-list", "messages", "Assistant:Hi!|You:Soup");

        assertEquals(List.of("grid, 2 rows: Name, Email  page.find(UnifiedGrid.class)",
                "message list, 2 messages   page.find(UnifiedMessageList.class)"),
                lines(page.describe()));
        assertEquals(List.of(List.of("2 rows: Name, Email"), List.of("2 messages")),
                FindableView.batched(fake.page.run()).stream().map(FindableView.ViewComponent::states).toList());
        assertEquals(List.of(), fake.summaryReads);
    }

    @Test
    void aComponentsOwnPartIsLeftOutButAFieldTheApplicationAddsIsListed() {
        fake.add("vaadin-message-input")
                .add("vaadin-text-area", "label", "Message", "internalPart", "true")
                .add("vaadin-text-area", "label", "Notes");

        assertEquals(List.of(
                "text area “Notes”  page.find(UnifiedTextArea.class).withLabel(\"Notes\")",
                "message input      page.find(UnifiedMessageInput.class)"), lines(page.describe()));
    }

    @Test
    void aComponentWithoutANameIsFoundByItsTestId() {
        fake.add("vaadin-button", "text", "Save").add("vaadin-button", "data-testid", "close");

        assertEquals(List.of(
                "button “Save”                      page.find(UnifiedButton.class).withText(\"Save\")",
                "button (no name; test id “close”)  page.find(UnifiedButton.class).withTestId(\"close\")"),
                lines(page.describe()));
    }

    @Test
    void aDecorationAScreenReaderSkipsIsNoUnnamedControl() {
        fake.add("vaadin-button", "data-testid", "marker", "decorative", "true")
                .add("vaadin-button", "data-testid", "close");

        assertEquals(List.of(
                "button                             page.find(UnifiedButton.class).withTestId(\"marker\")",
                "button (no name; test id “close”)  page.find(UnifiedButton.class).withTestId(\"close\")"),
                lines(page.describe()));
    }

    @Test
    void aComponentWhoseOnlyUniqueValueIsItsIdIsFoundByIt() {
        fake.add("vaadin-button", "id", "save")
                .add("vaadin-button", "id", "cancel")
                .add("vaadin-button", "text", "Edit", "id", "edit")
                .add("vaadin-button", "text", "Edit", "id", "edit-2");

        assertEquals(List.of(
                "button (no name; id “save”)  page.find(UnifiedButton.class).withId(\"save\")",
                "button (no name; id “cancel”)  page.find(UnifiedButton.class).withId(\"cancel\")",
                "button “Edit”  page.find(UnifiedButton.class).withId(\"edit\")",
                "button “Edit”  page.find(UnifiedButton.class).withId(\"edit-2\")"),
                lines(page.describe()).stream().map(l -> l.replaceAll(" {2,}", "  ")).toList());
    }

    @Test
    void anIdComesAfterTheNamesAndTheTestIdOutsideATemplate() {
        fake.add("vaadin-button", "text", "Save", "id", "save")
                .add("vaadin-button", "data-testid", "close", "id", "close-button");

        assertEquals(List.of(
                "button “Save”  page.find(UnifiedButton.class).withText(\"Save\")",
                "button (no name; test id “close”)  page.find(UnifiedButton.class).withTestId(\"close\")"),
                lines(page.describe()).stream().map(l -> l.replaceAll(" {2,}", "  ")).toList());
    }

    @Test
    void flowsRootIdIsNeverSuggested() {
        fake.add("vaadin-button", "id", "ROOT-2521314").add("vaadin-button", "id", "save");

        assertEquals(List.of(
                "button (no name)  not unique: 2 alike",
                "button (no name; id “save”)  page.find(UnifiedButton.class).withId(\"save\")"),
                lines(page.describe()).stream().map(l -> l.replaceAll(" {2,}", "  ")).toList());
    }

    @Tag("order-details")
    public static class OrderDetails extends Component {
    }

    @Test
    void insideATemplateTheIdComesFirst() {
        // the fake page ignores scopes but for a test id: the template's components are "in" it
        fake.add("order-details", "testId", "details")
                .add("vaadin-button", "text", "Save", "id", "save", "in", "details")
                .add("vaadin-button", "id", "cancel", "in", "details")
                .add("vaadin-button", "text", "Help", "in", "details");

        assertEquals(List.of(
                "button “Save”  find(UnifiedButton.class).withId(\"save\")",
                "button (no name; id “cancel”)  find(UnifiedButton.class).withId(\"cancel\")",
                "button “Help”  find(UnifiedButton.class).withText(\"Help\")"),
                lines(page.findTemplate(OrderDetails.class).describe()).stream()
                        .map(l -> l.replaceAll(" {2,}", "  ")).toList());
    }

    @Test
    void insideATemplateAWrapperWithANamingFilterOfItsOwnIsListed() {
        // the id comes first and a Wrapper's own naming filter (withSummaryText) after it: once a
        // NullPointerException, "Not listed: details", whatever its summary (#942)
        fake.add("order-details", "testId", "details")
                .add("vaadin-details", "id", "shipping", "in", "details");

        assertEquals(List.of("details  find(UnifiedDetails.class).withId(\"shipping\")"),
                lines(page.findTemplate(OrderDetails.class).describe()).stream()
                        .map(l -> l.replaceAll(" {2,}", "  ")).toList());
    }

    @Test
    void twoAlikeAreToldApartByAnotherFilterOrShownAsNotUnique() {
        fake.add("vaadin-button", "text", "Save", "data-testid", "billing-save")
                .add("vaadin-button", "text", "Save", "data-testid", "shipping-save")
                .add("vaadin-text-field", "label", "City")
                .add("vaadin-text-field", "label", "City");

        assertEquals(List.of(
                "text field “City”  not unique: 2 alike",
                "text field “City”  not unique: 2 alike",
                "button “Save”      page.find(UnifiedButton.class).withTestId(\"billing-save\")",
                "button “Save”      page.find(UnifiedButton.class).withTestId(\"shipping-save\")"),
                lines(page.describe()));
    }

    @Test
    void aContainerHintCountsWhatItHoldsAndIsLeftOutWhenEveryRowSharesIt() {
        fake.add("vaadin-form-layout", "testId", "billing")
                .add("vaadin-button", "text", "Save", "in", "billing")
                .add("vaadin-button", "text", "Save", "in", "billing")
                .add("vaadin-button", "text", "Save")
                // three rows with the same test id, a Pin button in each (#522)
                .add("vaadin-horizontal-layout", "testId", "meal-row")
                .add("vaadin-horizontal-layout", "testId", "meal-row")
                .add("vaadin-horizontal-layout", "testId", "meal-row")
                .add("vaadin-text-field", "label", "Pin", "in", "meal-row")
                .add("vaadin-text-field", "label", "Pin", "in", "meal-row")
                .add("vaadin-text-field", "label", "Pin", "in", "meal-row");

        assertEquals(List.of(
                "text field “Pin”  not unique: 3 alike",
                "text field “Pin”  not unique: 3 alike",
                "text field “Pin”  not unique: 3 alike",
                "button “Save”     not unique: 3 alike; 2 in container (test id “billing”)",
                "button “Save”     not unique: 3 alike; 2 in container (test id “billing”)",
                "button “Save”     not unique: 3 alike"), lines(page.describe()));
    }

    @Test
    void plainHtmlThatSaysItIsClickableIsListedWithWhy() {
        fake.add("span", "text", "Week of 2026-11-16", "role", "button")
                .add("div", "text", "Mon", "role", "tab")
                .add("div", "text", "Tue", "role", "Tab ")
                .add("article", "text", "Pancakes", "tabindex", "0")
                // not listed: focusable by script only, a role nobody clicks, and plain ones
                .add("span", "text", "Skip", "tabindex", "-1")
                .add("div", "text", "Layout", "role", "presentation")
                .add("div", "text", "Just text")
                // a role and a tabindex: listed once, for its role
                .add("span", "text", "Help", "role", "link", "tabindex", "0");

        assertEquals(List.of(
                "div “Mon” (role tab)  page.find(UnifiedDiv.class).withText(\"Mon\")",
                "div “Tue” (role tab)  page.find(UnifiedDiv.class).withText(\"Tue\")",
                "span “Week of 2026-11-16” (role button)  page.find(UnifiedSpan.class).withText(\"Week of 2026-11-16\")",
                "span “Help” (role link)  page.find(UnifiedSpan.class).withText(\"Help\")",
                "article “Pancakes” (focusable)  page.find(UnifiedArticle.class).withText(\"Pancakes\")"),
                lines(page.describe()).stream().map(l -> l.replaceAll(" {2,}", "  ")).toList());
    }

    @Test
    void plainHtmlThatShowsTheUserAMessageIsListedByItsRole() {
        fake.add("div", "text", "A View Change", "role", "tooltip")
                .add("div", "text", "Saved", "role", "status")
                .add("span", "text", "Card declined", "role", "alert");

        assertEquals(List.of(
                "div “A View Change” (role tooltip)  page.find(UnifiedDiv.class).withText(\"A View Change\")",
                "div “Saved” (role status)  page.find(UnifiedDiv.class).withText(\"Saved\")",
                "span “Card declined” (role alert)  page.find(UnifiedSpan.class).withText(\"Card declined\")"),
                lines(page.describe()).stream().map(l -> l.replaceAll(" {2,}", "  ")).toList());
    }

    @Test
    void aStateThePageMarksWithAriaIsPrinted() {
        fake.add("vaadin-button", "text", "Bold", "aria-pressed", "true")
                .add("vaadin-button", "text", "Italic", "aria-pressed", "false")
                .add("li", "text", "Step 2", "role", "option", "aria-selected", "true")
                .add("li", "text", "Step 3", "role", "option", "aria-selected", "false")
                .add("span", "text", "To do", "role", "link", "aria-current", "page")
                .add("span", "text", "Fix", "role", "link", "aria-current", "true")
                .add("span", "text", "Recheck", "role", "link", "aria-current", "false")
                .add("div", "text", "Help", "role", "button", "aria-expanded", "true");

        assertEquals(List.of(
                "button “Bold” (pressed)  page.find(UnifiedButton.class).withText(\"Bold\")",
                "button “Italic”  page.find(UnifiedButton.class).withText(\"Italic\")",
                "div “Help” (expanded; role button)  page.find(UnifiedDiv.class).withText(\"Help\")",
                "span “To do” (current page; role link)  page.find(UnifiedSpan.class).withText(\"To do\")",
                "span “Fix” (current; role link)  page.find(UnifiedSpan.class).withText(\"Fix\")",
                "span “Recheck” (role link)  page.find(UnifiedSpan.class).withText(\"Recheck\")",
                "list item “Step 2” (selected; role option)  page.find(UnifiedListItem.class).withText(\"Step 2\")",
                "list item “Step 3” (role option)  page.find(UnifiedListItem.class).withText(\"Step 3\")"),
                lines(page.describe()).stream().map(l -> l.replaceAll(" {2,}", "  ")).toList());
    }

    @Test
    void focusIsInAViewDiffsViewButNotPrinted() {
        // a click focuses its button in Playwright but not in Selenium: the same view reads the same (#1170)
        fake.add("vaadin-button", "text", "Add a note").add("vaadin-text-field", "label", "Note", "focused", "true");

        assertTrue(lines(page.describe()).stream().noneMatch(l -> l.contains("focused")), page.describe());
        assertEquals(List.of(List.of("focused"), List.of()), ViewDiff.View.of(fake.page.run()).components().stream()
                .map(FindableView.ViewComponent::states).toList());
    }

    @Test
    void theAriaStatesAVaadinComponentSetsOnItselfAreNotPrintedTwice() {
        // a drawer toggle's aria-expanded is its app layout's drawer, which the app layout's line says
        fake.add("vaadin-drawer-toggle", "aria-label", "Menu", "accessibleName", "Menu", "aria-expanded", "true");

        assertTrue(lines(page.describe()).stream().noneMatch(l -> l.contains("expanded")), page.describe());
    }

    @Test
    void aClickableOnesTextSharedWithAPlainOneIsNoLookupOfItsOwn() {
        fake.add("span", "text", "Save", "role", "button")
                .add("span", "text", "Save");

        assertEquals(List.of("span “Save” (role button)  not unique: 2 alike"), lines(page.describe()).stream().map(l -> l.replaceAll(" {2,}", "  ")).toList());
    }

    @Test
    void alikeComponentsAreToldApartByADataAttributeOnlyTheirsHas() {
        fake.add("vaadin-button", "text", "Pin", "data-pin-date", "2026-11-23", "data-kind", "meal")
                .add("vaadin-button", "text", "Pin", "data-pin-date", "2026-11-24", "data-kind", "meal")
                .add("vaadin-button", "text", "Save", "data-testid", "save", "data-kind", "form")
                .add("vaadin-button", "text", "Save", "data-testid", "save", "data-kind", "form");

        assertEquals(List.of(
                // data-kind is shared, data-pin-date is not: the first attribute only this one has
                "button “Pin”  page.find(UnifiedButton.class).withText(\"Pin\").withAttribute(\"data-pin-date\", \"2026-11-23\")",
                "button “Pin”  page.find(UnifiedButton.class).withText(\"Pin\").withAttribute(\"data-pin-date\", \"2026-11-24\")",
                // the test id is a name of its own, and no data-* attribute tells these apart
                "button “Save”  not unique: 2 alike",
                "button “Save”  not unique: 2 alike"),
                lines(page.describe()).stream().map(l -> l.replaceAll(" {2,}", "  ")).toList());
    }

    @Test
    void aDataAttributeStillTellsThemApartUnderFlowsRoot() {
        // a browser sees Flow's root, ROOT-<n>, as the nearest ancestor with an id: never a container to name
        fake.add("vaadin-button", "text", "Pin", "data-pin-date", "2026-11-23", "inId", "ROOT-2521314")
                .add("vaadin-button", "text", "Pin", "data-pin-date", "2026-11-24", "inId", "ROOT-2521314");

        assertEquals(List.of(
                "button “Pin”  page.find(UnifiedButton.class).withText(\"Pin\").withAttribute(\"data-pin-date\", \"2026-11-23\")",
                "button “Pin”  page.find(UnifiedButton.class).withText(\"Pin\").withAttribute(\"data-pin-date\", \"2026-11-24\")"),
                lines(page.describe()).stream().map(l -> l.replaceAll(" {2,}", "  ")).toList());
    }

    @Test
    void aSecretValueIsMasked() {
        fake.add("vaadin-text-field", "label", "API key", "value", page.secret("s3cr3t-key"));

        assertEquals(List.of("text field “API key” = “••••”  page.find(UnifiedTextField.class).withLabel(\"API key\")"),
                lines(page.describe()));
    }

    @Test
    void anEmptyPageSaysSo() {
        assertEquals("Findable view of “/people” on browserless: no component a Unified UI Test can find\n",
                page.describe());
    }

    @Test
    void aContainersViewHasLookupsOnTheContainer() {
        fake.add("vaadin-dialog", "headerTitle", "Edit person").add("vaadin-text-field", "label", "Name");

        String view = page.find(UnifiedDialog.class).withHeaderTitle("Edit person").describe();

        // the fake page ignores scopes, so the dialog is in its own view here
        assertEquals("""
                Findable view inside dialog “Edit person” on browserless; lookups are on it: 2 components
                dialog “Edit person”  find(UnifiedDialog.class).withHeaderTitle("Edit person")
                text field “Name”     find(UnifiedTextField.class).withLabel("Name")
                """, view);
    }

    @Test
    void aGridWithoutANameIsNoAccessibilityFindingButADialogIs() {
        fake.add("vaadin-dialog", "text", "CancelSave").add("vaadin-grid").add("vaadin-button");

        assertEquals(List.of(
                "dialog (no name)  page.find(UnifiedDialog.class)",
                "button (no name)  page.find(UnifiedButton.class)",
                "grid              page.find(UnifiedGrid.class)"), lines(page.describe()));
    }

    @Test
    void aComponentInAnOpenDialogIsShownWithTheDialogsLookup() {
        fake.add("vaadin-dialog", "headerTitle", "Change email")
                .add("vaadin-button", "text", "Save").add("vaadin-button", "text", "Save");

        // the fake page ignores scopes: both buttons are "in" the dialog, so it can't tell them apart either
        assertEquals(List.of(
                "dialog “Change email”  page.find(UnifiedDialog.class).withHeaderTitle(\"Change email\")",
                "button “Save”          not unique: 2 alike",
                "button “Save”          not unique: 2 alike"), lines(page.describe()));
    }

    @Test
    void describingIsNotAUserStep() {
        fake.add("vaadin-button", "text", "Save");

        page.describe();

        assertEquals("(no User Steps)", fake.lines().strip());
    }

    @Tag("star-rating")
    public static class StarRating extends Component {
    }

    @UnifiedComponent(value = StarRating.class, kind = "star rating")
    public interface UnifiedStarRating extends UnifiedWrapper, CommonFilters<UnifiedStarRating>,
            TextFilter<UnifiedStarRating> {
    }

    @Test
    void aCustomWrapperIsListedOnceTheRunHasFoundIt() {
        fake.add("star-rating", "text", "Quality");
        page.find(UnifiedStarRating.class);

        assertEquals(List.of("star rating “Quality”  page.find(UnifiedStarRating.class).withText(\"Quality\")"), lines(page.describe()));
    }

    // ---------------------------------------------------------------- states a user sees change (ADR 0027)

    @Test
    void aFieldSaysWhenItIsInvalidWithItsErrorMessageRequiredOrReadOnly() {
        fake.add("vaadin-text-field", "label", "Email", "value", "a@", "invalid", "true",
                        "errorMessage", "Enter a valid email", "required", "true")
                .add("vaadin-text-field", "label", "Phone", "invalid", "true")
                .add("vaadin-text-field", "label", "Total", "value", "12", "readonly", "true");

        assertEquals(List.of(
                "text field “Email” = “a@” (invalid: “Enter a valid email”; required)  page.find(UnifiedTextField.class).withLabel(\"Email\")",
                "text field “Phone” (invalid)            page.find(UnifiedTextField.class).withLabel(\"Phone\")",
                "text field “Total” = “12” (read-only)   page.find(UnifiedTextField.class).withLabel(\"Total\")"),
                lines(page.describe()));
    }

    @Test
    void aSelectionFieldShowsTheLabelsOfItsSelectedItemsAndWhetherItIsOpened() {
        fake.add("vaadin-combo-box", "label", "Country", "selectedItems", "Finland", "opened", "true")
                .add("vaadin-multi-select-combo-box", "label", "Tags", "selectedItems", "Urgent,Home")
                .add("vaadin-radio-group", "label", "Size", "selectedItems", "Large")
                .add("vaadin-combo-box", "label", "City");

        assertEquals(List.of(
                "combo box “Country” = “Finland” (opened)  page.find(UnifiedComboBox.class).withLabel(\"Country\")",
                "combo box “City”                        page.find(UnifiedComboBox.class).withLabel(\"City\")",
                "multi-select combo box “Tags” = “Urgent, Home”  page.find(UnifiedMultiSelectComboBox.class).withLabel(\"Tags\")",
                "radio button group “Size” = “Large”     page.find(UnifiedRadioButtonGroup.class).withLabel(\"Size\")"),
                lines(page.describe()));
    }

    @Test
    void tabsShowTheirSelectedTabAndADetailsWhetherItIsOpened() {
        fake.add("vaadin-tabsheet", "tabs", "Orders,Users", "selected", "Users")
                .add("vaadin-details", "opened", "true")
                .add("vaadin-details");

        assertEquals(List.of(
                "tab sheet (selected tab “Users”)",
                "details (opened)",
                "details"),
                lines(page.describe()).stream().map(l -> l.substring(0, l.indexOf("  ")).strip()).toList());
    }

    // ---------------------------------------------------------------- the batched view (ADR 0027)

    @Test
    void theBatchedViewHasEachComponentsKeyKindNameValueAndStatesButNoLookupOrReach() {
        FakePage browser = new FakePage(com.vaadin.testing.unified.TestingTool.PLAYWRIGHT, PHONE);
        browser.add("vaadin-text-field", "label", "Email", "value", "a@", "invalid", "true", "node", "1:7")
                .add("vaadin-button", "text", "Save", "enabled", "false", "node", "1:9")
                .add("vaadin-button", "text", "Menu", "visible", "false")
                .add("div", "text", "Mon", "role", "tab", "node", "1:12");
        browser.reaches.put("vaadin-button", List.of("clipped:div#box", "visible"));

        assertEquals(List.of(
                new FindableView.ViewComponent(new ElementFacts.Node(1, 7), "text field", "Email", "a@",
                        List.of("invalid")),
                new FindableView.ViewComponent(new ElementFacts.Node(1, 9), "button", "Save", null,
                        List.of("disabled")),
                new FindableView.ViewComponent(null, "button", "Menu", null, List.of("hidden")),
                new FindableView.ViewComponent(new ElementFacts.Node(1, 12), "div (role tab)", "Mon", null,
                        List.of())),
                FindableView.batched(browser.page.run()).stream().map(c -> new FindableView.ViewComponent(c.key(),
                        c.kind(), c.name(), c.value(), c.states(), c.container())).toList());
    }

    @Test
    void theBatchedViewsLookupsAreTheOnesDescribePrintsComputedOnlyWhenAsked() {
        lookupsAreTheOnesDescribePrints(fake);
    }

    @Test
    void inABrowserTheBatchedViewsLookupsFromTheOneCallAreTheOnesDescribePrints() {
        FakePage browser = new FakePage(com.vaadin.testing.unified.TestingTool.PLAYWRIGHT, PHONE);
        browser.summariesInFacts = true;
        lookupsAreTheOnesDescribePrints(browser);
    }

    /** The batched view's lookups (#831), on a Testing Tool: the ones describe() prints, and no lookup is run. */
    private static void lookupsAreTheOnesDescribePrints(FakePage on) {
        on.add("vaadin-text-field", "label", "Name", "value", "Alan")
                .add("vaadin-text-field", "label", "Email")
                .add("vaadin-button", "text", "Save")
                .add("vaadin-button", "text", "Save")
                .add("vaadin-grid", "rows", "3");
        on.reaches.put("vaadin-button", List.of("visible", "visible"));
        List<String> printed = lines(on.page.describe()).stream().map(l -> l.substring(l.indexOf("  ")).strip())
                .toList();
        int finds = on.finds.size();

        List<FindableView.ViewComponent> view = FindableView.batched(on.page.run());
        int batchedFinds = on.finds.size() - finds;
        List<String> codes = view.stream().map(c -> c.lookup().code(java.util.function.UnaryOperator.identity()))
                .toList();

        assertEquals(List.of("page.find(UnifiedTextField.class).withLabel(\"Name\")",
                "page.find(UnifiedTextField.class).withLabel(\"Email\")", "page.find(UnifiedGrid.class)"),
                codes.stream().filter(java.util.Objects::nonNull).toList());
        assertTrue(printed.containsAll(codes.stream().filter(java.util.Objects::nonNull).toList()), printed.toString());
        assertEquals(2, codes.stream().filter(java.util.Objects::isNull).count(), "the two Save buttons: " + codes);
        assertEquals(batchedFinds, on.finds.size() - finds, "no lookup is run to compute them");
    }

    @Test
    void theBatchedViewListsTheSameComponentsAndStatesAsDescribe() {
        fake.add("vaadin-combo-box", "label", "Country", "selectedItems", "Finland", "opened", "true")
                .add("vaadin-text-field", "label", "Name", "value", "Alan", "required", "true")
                .add("vaadin-checkbox", "label", "Active", "checked", "true")
                .add("vaadin-grid", "rows", "3");

        List<String> described = lines(page.describe()).stream().map(l -> l.substring(0, l.indexOf("  ")).strip())
                .toList();

        assertEquals(described, FindableView.batched(fake.page.run()).stream().map(FindableViewTest::line).toList());
    }

    /** A batched view's component as the Findable View's line describes it. */
    private static String line(FindableView.ViewComponent c) {
        List<String> states = new java.util.ArrayList<>(c.states());
        String summary = !states.isEmpty() && states.get(0).matches("\\d+ (rows?|messages?).*") ? states.remove(0)
                : null;
        boolean checked = states.remove("checked");
        // a clickable plain component's why, which the line puts after its states, before hidden
        String kind = c.kind();
        if (kind.endsWith(")")) {
            int why = kind.indexOf(" (");
            states.add(states.contains("hidden") ? states.size() - 1 : states.size(),
                    kind.substring(why + 2, kind.length() - 1));
            kind = kind.substring(0, why);
        }
        return kind + (c.name() == null ? "" : " “" + c.name() + "”")
                + (c.value() == null ? "" : " = “" + c.value() + "”") + (checked ? " (checked)" : "")
                + (summary == null ? "" : ", " + summary)
                + (states.isEmpty() ? "" : " (" + String.join("; ", states) + ")");
    }

    @Test
    void inABrowserAComponentUnderFlowsRootKeepsItsContainer() {
        // in a browser the nearest ancestor with an id is often Flow's root, ROOT-<n> (#881)
        FakePage browser = new FakePage(com.vaadin.testing.unified.TestingTool.PLAYWRIGHT, PHONE);
        browser.summariesInFacts = true;
        ViewDiff.View before = new ViewDiff.View("people", FindableView.batched(browser.page.run()));
        browser.add("vaadin-date-time-picker", "label", "Arrival", "node", "1:3", "inId", "ROOT-2521314")
                .add("vaadin-date-picker", "label", "Date", "node", "1:7", "ancestors", "1:3", "inId",
                        "ROOT-2521314");

        ViewDiff.View after = new ViewDiff.View("people", FindableView.batched(browser.page.run()));

        assertEquals(List.of("+ date-time picker “Arrival” (1 component)"),
                ViewDiff.between(before, after, null).changes().stream().map(ViewDiff.ViewChange::text).toList());
    }

    @Test
    void inABrowserTheBatchedViewReadsEveryTypesFactsInOneCallAndFindsNoElement() {
        FakePage browser = new FakePage(com.vaadin.testing.unified.TestingTool.PLAYWRIGHT, PHONE);
        browser.summariesInFacts = true;
        browser.add("vaadin-text-field", "label", "Email", "value", "a@", "invalid", "true", "node", "1:7")
                .add("vaadin-button", "text", "Save", "enabled", "false", "node", "1:9");

        List<FindableView.ViewComponent> view = FindableView.batched(browser.page.run());

        assertEquals(List.of(
                new FindableView.ViewComponent(new ElementFacts.Node(1, 7), "text field", "Email", "a@",
                        List.of("invalid")),
                new FindableView.ViewComponent(new ElementFacts.Node(1, 9), "button", "Save", null,
                        List.of("disabled"))), view.stream().map(c -> new FindableView.ViewComponent(c.key(),
                                c.kind(), c.name(), c.value(), c.states(), c.container(), c.grid())).toList());
        assertEquals(List.of("page.find(UnifiedTextField.class).withLabel(\"Email\")",
                "page.find(UnifiedButton.class).withText(\"Save\")"),
                view.stream().map(c -> c.lookup().code(java.util.function.UnaryOperator.identity())).toList(),
                "the lookups describe() prints, from the facts of the one call (#831)");
        assertEquals(List.of("viewFacts"), browser.finds);
    }

    @Test
    void inABrowserTheViewReadsThePathInTheSameCallAsTheFacts() {
        FakePage browser = new FakePage(com.vaadin.testing.unified.TestingTool.PLAYWRIGHT, PHONE);
        browser.summariesInFacts = true;
        browser.path = "people/42";
        browser.add("vaadin-button", "text", "Save", "node", "1:9");

        ViewDiff.View view = ViewDiff.View.of(browser.page.run());

        assertEquals("people/42", view.path());
        assertEquals(List.of("Save"), view.components().stream().map(FindableView.ViewComponent::name).toList());
        assertEquals(List.of("viewFacts"), browser.finds);
        assertEquals(0, browser.pathReads.get());
    }

    @Test
    void inABrowserWhoseViewScriptFailsTheViewReadsThePathOnItsOwn() {
        FakePage browser = new FakePage(com.vaadin.testing.unified.TestingTool.PLAYWRIGHT, PHONE);
        browser.summariesInFacts = true;
        browser.viewFactsError = new IllegalStateException("the page navigated away");
        browser.add("vaadin-button", "text", "Save", "node", "1:9");

        ViewDiff.View view = ViewDiff.View.of(browser.page.run());

        assertEquals("people", view.path());
        assertEquals(List.of("Save"), view.components().stream().map(FindableView.ViewComponent::name).toList());
        assertEquals(1, browser.pathReads.get());
    }

    @Test
    void withoutABrowserTheViewReadsThePathOnItsOwn() {
        fake.add("vaadin-button", "text", "Save");

        ViewDiff.View view = ViewDiff.View.of(fake.page.run());

        assertEquals("people", view.path());
        assertEquals(1, fake.pathReads.get());
        assertEquals(List.of("findEach"), fake.finds);
    }

    @Test
    void inABrowserATypeTheBatchedViewReadsThroughItsElementsIsFoundAgainOnlyWhenTheFactsFoundOne() {
        FakePage browser = new FakePage(com.vaadin.testing.unified.TestingTool.PLAYWRIGHT, PHONE);
        browser.summariesInFacts = true;
        // a dialog is named by its header title, read through the Wrapper; a div is listed by its role
        browser.add("vaadin-dialog", "headerTitle", "Edit", "opened", "true", "node", "1:3")
                .add("vaadin-button", "text", "Save", "node", "1:9")
                .add("div", "text", "Mon", "role", "tab", "node", "1:12");

        List<String> described = lines(browser.page.describe()).stream()
                .map(l -> l.substring(0, l.indexOf("  ")).strip()).toList();
        browser.finds.clear();
        List<FindableView.ViewComponent> view = FindableView.batched(browser.page.run());

        assertEquals(described, view.stream().map(FindableViewTest::line).toList());
        // the dialog's lookup, and the div's by role and by tabindex
        assertEquals(List.of("viewFacts", "find", "find", "find"), browser.finds);
    }

    @Test
    void inABrowserTheBatchedViewListsTheSameComponentsAndStatesAsDescribe() {
        FakePage browser = new FakePage(com.vaadin.testing.unified.TestingTool.PLAYWRIGHT, PHONE);
        browser.summariesInFacts = true;
        browser.add("vaadin-combo-box", "label", "Country", "selectedItems", "Finland", "opened", "true")
                .add("vaadin-text-field", "label", "Name", "value", "Alan", "required", "true")
                .add("vaadin-checkbox", "label", "Active", "checked", "true")
                .add("vaadin-message-list", "messages", "Hi|Hello");

        List<String> described = lines(browser.page.describe()).stream()
                .map(l -> l.substring(0, l.indexOf("  ")).strip()).toList();
        browser.finds.clear();

        assertEquals(described, FindableView.batched(browser.page.run()).stream().map(FindableViewTest::line)
                .toList());
        assertEquals(List.of("viewFacts"), browser.finds);
    }

    @Test
    void theViewFindsEveryTypeInOneCallToTheTestingTool() {
        fake.add("vaadin-button", "text", "Save").add("vaadin-text-field", "label", "Name");

        page.describe();
        FindableView.batched(fake.page.run());

        assertEquals(List.of(), fake.finds.stream().filter(f -> !f.equals("findEach")).toList());
        assertEquals(2, fake.finds.size());
    }

    @Test
    void aLargeViewIsCut() {
        for (int i = 0; i < 105; i++) {
            fake.add("vaadin-button", "text", "Button " + i);
        }

        List<String> lines = lines(page.describe());

        assertEquals(101, lines.size());
        assertEquals("… and 5 more: describe a container to see them", lines.get(100));
    }

    // ---------------------------------------------------------------- rows, for the console page's grid (#898)

    @Test
    void theRowsOfThePageHaveTheKindNameStateAndLookupOfEachComponent() {
        fake.add("vaadin-text-field", "label", "Name", "value", "Alan Turing", "required", "true")
                .add("vaadin-button", "text", "Save", "enabled", "false")
                .add("vaadin-checkbox", "label", "Active", "checked", "true");

        FindableView.Rows rows = FindableView.rowsOfPage(fake.page.run(), null);

        assertEquals("Findable view of “/people” on browserless", rows.header());
        assertEquals(List.of(
                new FindableView.Row("text field", "Name", "value “Alan Turing”; required",
                        "page.find(UnifiedTextField.class).withLabel(\"Name\")", 0, true, false),
                new FindableView.Row("checkbox", "Active", "checked",
                        "page.find(UnifiedCheckbox.class).withLabel(\"Active\")", 0, true, false),
                new FindableView.Row("button", "Save", "disabled",
                        "page.find(UnifiedButton.class).withText(\"Save\")", 0, true, false)), rows.rows());
    }

    @Test
    void aComponentsRowFollowsItsContainersOneLevelDeeper() {
        fake.add("vaadin-dialog", "headerTitle", "Edit person", "node", "1:3")
                .add("vaadin-text-field", "label", "Name", "node", "1:7", "ancestors", "1:5,1:3")
                .add("vaadin-button", "text", "Close", "node", "1:2")
                .add("vaadin-button", "text", "Save", "node", "1:9", "ancestors", "1:3");

        List<FindableView.Row> rows = FindableView.rowsOfPage(fake.page.run(), null).rows();

        assertEquals(List.of("dialog Edit person 0", "text field Name 1", "button Save 1", "button Close 0"),
                rows.stream().map(r -> r.kind() + " " + r.name() + " " + r.depth()).toList());
        // the text view keeps its order
        assertEquals(List.of("dialog", "text", "button “Close”", "button “Save”"), lines(page.describe()).stream()
                .map(l -> l.startsWith("button") ? l.substring(0, l.indexOf('”') + 1) : l.split(" ")[0]).toList());
    }

    @Test
    void containersAndPlainTextAreNotInteractiveButPlainHtmlThatSaysItIsClickableIs() {
        page.find(com.vaadin.testing.unified.component.UnifiedSpan.class).withText("Last saved");
        fake.add("vaadin-dialog", "headerTitle", "Edit person")
                .add("vaadin-notification", "text", "Saved")
                .add("vaadin-button", "text", "Save")
                .add("span", "text", "Last saved")
                .add("div", "text", "Mon", "role", "tab");

        List<String> interactive = FindableView.rowsOfPage(fake.page.run(), null).rows().stream()
                .map(r -> r.kind() + (r.interactive() ? " interactive" : "")).toList();

        assertTrue(interactive.contains("dialog"), interactive.toString());
        assertTrue(interactive.contains("notification"), interactive.toString());
        assertTrue(interactive.contains("button interactive"), interactive.toString());
        assertTrue(interactive.contains("span"), interactive.toString());
        assertTrue(interactive.contains("div interactive"), interactive.toString());
    }

    @Test
    void theRowOfAReplaysHeldStepsTargetIsMarked() {
        fake.add("vaadin-text-field", "label", "Name").add("vaadin-button", "text", "Save");
        com.vaadin.testing.unified.UnifiedElement save = com.vaadin.testing.unified.internal.Wrappers.lazyElementOf(
                page.find(com.vaadin.testing.unified.component.UnifiedButton.class).withText("Save")).tryConcrete()
                .orElseThrow();

        assertEquals(List.of(false, true), FindableView.rowsOfPage(fake.page.run(), save).rows().stream()
                .map(FindableView.Row::held).toList());
    }

    @Test
    void theRowsAreNotCutAsTheTextViewIs() {
        for (int i = 0; i < 105; i++) {
            fake.add("vaadin-button", "text", "Button " + i);
        }

        assertEquals(105, FindableView.rowsOfPage(fake.page.run(), null).rows().size());
    }

    /** The view without its header line. */
    private static List<String> lines(String view) {
        List<String> lines = List.of(view.split("\n"));
        return lines.subList(1, lines.size());
    }
}
