package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.testing.unified.RequiresBrowser;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedAccordionPanel;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedComboBox;
import com.vaadin.testing.unified.component.UnifiedEmailField;
import com.vaadin.testing.unified.component.UnifiedMultiSelectComboBox;
import com.vaadin.testing.unified.component.UnifiedTabSheet;
import com.vaadin.testing.unified.component.UnifiedDetails;
import com.vaadin.testing.unified.component.UnifiedDialog;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The Findable View ({@code describe()}) reads the same on every Testing Tool: the same components, names, states
 * and lookups (spec chapter 12, "Findable View"). Only the header names the Testing Tool.
 */
@UnifiedSpringBootTest
class FindableViewTest {

    @Test
    @DisplayName("The profile lists its fields and buttons with the lookup that finds each")
    void listsEachComponentWithItsLookup(UnifiedPage page) {
        page.navigate(ProfileView.class);

        assertEquals(List.of(
                "text field “Name”                       page.find(UnifiedTextField.class).withLabel(\"Name\")",
                "text field “Email” (required)           page.find(UnifiedTextField.class).withLabel(\"Email\")",
                "text field (no name; placeholder “Nickname”)  page.find(UnifiedTextField.class).withPlaceholder(\"Nickname\")",
                "button “Save”                           page.find(UnifiedButton.class).withText(\"Save\")",
                "button “Delete account”                 page.find(UnifiedButton.class).withAccessibleName(\"Delete account\")",
                "button “Archive” (disabled)             page.find(UnifiedButton.class).withText(\"Archive\")",
                "button “Change email”                   page.find(UnifiedButton.class).withText(\"Change email\")"),
                lines(page.describe()));
    }

    @Test
    @DisplayName("A chat lists its message list and message input, and the text area the application added, but not"
            + " the message input's own text area")
    void listsAChatButNotTheMessageInputsOwnTextArea(UnifiedPage page) {
        page.navigate(ChatView.class);

        assertEquals(List.of(
                "text area “Notes”        page.find(UnifiedTextArea.class).withLabel(\"Notes\")",
                "message list, 1 message  page.find(UnifiedMessageList.class)",
                "message input            page.find(UnifiedMessageInput.class)"),
                lines(page.describe()));
    }

    @Test
    @DisplayName("Plain HTML that says it is clickable is listed, with why; a click listener alone is not")
    void listsClickablePlainHtml(UnifiedPage page) {
        page.navigate(ClickablesView.class);

        assertEquals(List.of(
                "div “Mon” (role tab)  page.find(UnifiedDiv.class).withText(\"Mon\")",
                "span “Week of 2026-11-16” (role button)  page.find(UnifiedSpan.class).withText(\"Week of 2026-11-16\")",
                "article “Pancakes” (focusable)  page.find(UnifiedArticle.class).withText(\"Pancakes\")"),
                lines(page.describe()).stream().map(l -> l.replaceAll(" {2,}", "  ")).toList());
    }

    @Test
    @DisplayName("A named image is listed with its lookup; a decorative one and the one that names a link are not (#1200)")
    void listsANamedImage(UnifiedPage page) {
        page.navigate(ImagesView.class);

        assertEquals(List.of(
                "link “Prices this week”  page.find(UnifiedLink.class).withAccessibleName(\"Prices this week\")",
                "image “Liukuri”  page.find(UnifiedImage.class).withAccessibleName(\"Liukuri\")"),
                lines(page.describe()).stream().map(l -> l.replaceAll(" {2,}", "  ")).toList());
    }

    @Test
    @DisplayName("Alike buttons are told apart by the data attribute only each of them has")
    void findsAlikeButtonsByADataAttribute(UnifiedPage page) {
        page.navigate(PinsView.class);

        assertEquals(List.of(
                "button “Pin”  page.find(UnifiedButton.class).withText(\"Pin\").withAttribute(\"data-pin-date\", \"2026-11-23\")",
                "button “Pin”  page.find(UnifiedButton.class).withText(\"Pin\").withAttribute(\"data-pin-date\", \"2026-11-24\")",
                "button “Pin”  page.find(UnifiedButton.class).withText(\"Pin\").withAttribute(\"data-pin-date\", \"2026-11-25\")"),
                lines(page.describe()).stream().map(l -> l.replaceAll(" {2,}", "  ")).toList());
    }

    @Test
    @DisplayName("Two fields with the same label are found through the containers that tell them apart")
    void findsAlikeFieldsThroughTheirContainers(UnifiedPage page) {
        page.navigate(CheckoutView.class);

        assertEquals(List.of(
                "text field “Street”  page.find(UnifiedContainer.class).withTestId(\"billing\").find(UnifiedTextField.class).withLabel(\"Street\")",
                "text field “City”    page.find(UnifiedContainer.class).withTestId(\"billing\").find(UnifiedTextField.class).withLabel(\"City\")",
                "text field “Street”  page.find(UnifiedContainer.class).withId(\"shipping\").find(UnifiedTextField.class).withLabel(\"Street\")",
                "text field “City”    page.find(UnifiedContainer.class).withId(\"shipping\").find(UnifiedTextField.class).withLabel(\"City\")",
                "button “Save”        page.find(UnifiedButton.class).withText(\"Save\")",
                "button “Cancel”      page.find(UnifiedButton.class).withText(\"Cancel\")"),
                lines(page.describe()));
    }

    @Test
    @DisplayName("A labelled custom field is listed by its label, with the lookup that finds it (#693)")
    void listsALabelledCustomFieldByItsLabel(UnifiedPage page) {
        page.navigate(IncidentView.class);

        assertEquals(List.of(
                "custom field “Date of report”  page.find(UnifiedCustomField.class).withLabel(\"Date of report\")",
                "custom field “Severity”  page.find(UnifiedCustomField.class).withLabel(\"Severity\")"),
                lines(page.describe()).stream().filter(l -> l.startsWith("custom field"))
                        .map(l -> l.replaceAll(" {2,}", "  ")).toList());
    }

    @Test
    @DisplayName("An open dialog describes what is inside it, and the page names the dialog for what is in both")
    void describesAnOpenDialog(UnifiedPage page) {
        page.navigate(ProfileView.class);
        page.find(UnifiedButton.class).withText("Change email").click();
        UnifiedDialog dialog = page.find(UnifiedDialog.class).withHeaderTitle("Change email");

        String view = dialog.describe();

        assertEquals("Findable view inside dialog “Change email” on " + tool(view) + "; lookups are on it: 3"
                + " components", view.lines().findFirst().orElseThrow());
        assertEquals(List.of(
                "text field “Email”  find(UnifiedTextField.class).withLabel(\"Email\")",
                "button “Cancel”     find(UnifiedButton.class).withText(\"Cancel\")",
                "button “Save”       find(UnifiedButton.class).withText(\"Save\")"), lines(view));
        // the dialog's field is found through the dialog; the profile's own Email field is not in it (#658)
        List<String> emails = lines(page.describe()).stream().filter(l -> l.startsWith("text field “Email”"))
                .map(l -> l.replaceAll(" {2,}", "  ")).toList();
        assertEquals(List.of("text field “Email” (required)  not unique: 2 alike",
                "text field “Email”  not unique: 2 alike; one in dialog “Change email”:"
                        + " page.find(UnifiedDialog.class).withHeaderTitle(\"Change email\").find(UnifiedTextField.class)"
                        + ".withLabel(\"Email\")"), emails);
    }

    @Test
    @DisplayName("A grid's cells are summed up in its line, but a cell describes its components (#850)")
    void leavesOutComponentsInGridCellsButACellListsThem(UnifiedPage page) {
        page.navigate(UsersView.class);

        String view = page.describe();
        assertEquals(List.of(), lines(view).stream().filter(l -> l.startsWith("button “Edit")
                || l.startsWith("button “Done") || l.startsWith("button “Remove")).toList(), view);
        assertEquals(List.of("grid, 120 rows: Name, Email, Role, Actions  page.find(UnifiedGrid.class)"
                + ".withTestId(\"users\")"), lines(view).stream().filter(l -> l.contains("\"users\""))
                        .map(l -> l.replaceAll(" {2,}", "  ")).toList());

        UnifiedGrid users = page.find(UnifiedGrid.class).withTestId("users");
        assertEquals(List.of("button “Edit”  find(UnifiedButton.class).withText(\"Edit\")"),
                lines(users.row(0).cell("Actions").describe()).stream().map(l -> l.replaceAll(" {2,}", "  "))
                        .toList());
        // lookups still find a cell's components
        assertEquals("Edit", users.row(0).cell("Actions").find(UnifiedButton.class).getText());

        // a row's details are in a cell too
        users.row(0).toggleDetails();
        assertEquals(List.of(), descriptions(page.describe()).stream().filter(l -> l.contains("Reset password"))
                .toList());
    }

    @Test
    @RequiresBrowser // Browserless can't search inside row details
    @DisplayName("A row's details describe their components, which the page leaves out (#850)")
    void rowDetailsListTheirComponents(UnifiedPage page) {
        page.navigate(UsersView.class);
        UnifiedGrid users = page.find(UnifiedGrid.class).withTestId("users");
        users.row(0).toggleDetails();

        assertEquals(List.of("button “Reset password”  find(UnifiedButton.class).withText(\"Reset password\")"),
                lines(users.row(0).details().describe()).stream().filter(l -> l.startsWith("button"))
                        .map(l -> l.replaceAll(" {2,}", "  ")).toList());
        assertEquals(List.of(), descriptions(page.describe()).stream().filter(l -> l.contains("Reset password"))
                .toList());
    }

    @Test
    @DisplayName("A field that failed validation says so with its error message, and a required field says it is")
    void listsInvalidAndRequiredFields(UnifiedPage page) {
        page.navigate(EmailSignUpView.class);
        page.find(UnifiedEmailField.class).withLabel("Email").setValue("ada@");
        page.find(UnifiedButton.class).withText("Sign up").click();

        assertEquals(List.of(
                "email field “Email” = “ada@” (invalid: “Enter a valid email address”; required)",
                "password field “Password” (invalid: “The password is too short”)",
                "button “Sign up”"),
                descriptions(page.describe()));
    }

    // --8<-- [start:selectionStates]
    @Test
    @DisplayName("A selection field shows the labels of its selected items")
    void listsSelectedItems(UnifiedPage page) {
        page.navigate(OrderView.class);
        page.find(UnifiedComboBox.class).withLabel("Country").selectItem("Germany");
        page.find(UnifiedMultiSelectComboBox.class).withLabel("Toppings").selectItems("Olives", "Cheese");

        assertEquals(List.of(
                "combo box “Country” = “Germany”",
                "combo box “Coupon” = “SPRING”",
                "combo box “Airport”",
                "multi-select combo box “Toppings” = “Olives, Cheese”",
                "radio button group “Size” = “Medium”",
                "button “Order”"),
                descriptions(page.describe()));
    }
    // --8<-- [end:selectionStates]

    @Test
    @DisplayName("A tab sheet shows its selected tab")
    void listsTheSelectedTab(UnifiedPage page) {
        page.navigate(AccountView.class);
        page.find(UnifiedTabSheet.class).selectTab("Security");

        assertEquals("tab sheet (selected tab “Security”)", descriptions(page.describe()).stream()
                .filter(l -> l.startsWith("tab sheet")).findFirst().orElseThrow());
    }

    @Test
    @DisplayName("An accordion's panels are listed as accordion panels, apart from the details, on every Testing Tool"
            + " (#838)")
    void listsAccordionPanelsApartFromDetails(UnifiedPage page) {
        page.navigate(ExpenseView.class);

        // the accordion opens its first panel, which Browserless reads from the accordion as a browser shows it
        assertEquals(List.of(
                "details “Advanced”  page.find(UnifiedDetails.class).withSummaryText(\"Advanced\")",
                "accordion panel “Travel” (opened)  page.find(UnifiedAccordionPanel.class).withSummaryText(\"Travel\")",
                "accordion panel “Lodging”  page.find(UnifiedAccordionPanel.class).withSummaryText(\"Lodging\")"),
                lines(page.describe()).stream().map(l -> l.replaceAll(" {2,}", "  "))
                        .filter(l -> l.startsWith("details") || l.startsWith("accordion panel")).toList());
        // a details lookup finds the details, not the panels
        assertThat(page.find(UnifiedDetails.class)).hasCount(1);
    }

    @Test
    @DisplayName("A field in a closed details or accordion panel is listed as hidden, on every Testing Tool (#864)")
    void listsTheContentOfAClosedPanelAsHidden(UnifiedPage page) {
        page.navigate(ExpenseView.class);
        List<String> fields = List.of("Cost center", "Destination", "Hotel");

        assertEquals(List.of("text field “Cost center” (hidden)", "text field “Destination”",
                "text field “Hotel” (hidden)"), textFields(page, fields));

        page.find(UnifiedDetails.class).withSummaryText("Advanced").open();
        page.find(UnifiedAccordionPanel.class).withSummaryText("Lodging").open();

        assertEquals(List.of("text field “Cost center”", "text field “Destination” (hidden)",
                "text field “Hotel”"), textFields(page, fields));
    }

    private static List<String> textFields(UnifiedPage page, List<String> labels) {
        return descriptions(page.describe()).stream()
                .filter(l -> labels.stream().anyMatch(label -> l.startsWith("text field “" + label + "”"))).toList();
    }

    /** Each line's description, without its lookup. */
    private static List<String> descriptions(String view) {
        return lines(view).stream().map(l -> l.split(" {2,}")[0].strip()).toList();
    }

    /** {@code browserless}, {@code playwright (chromium)}: the Testing Tool as the header names it. */
    private static String tool(String view) {
        String header = view.lines().findFirst().orElseThrow();
        return header.substring(header.indexOf(" on ") + 4, header.indexOf(";"));
    }

    /** The view without its header line. */
    private static List<String> lines(String view) {
        return view.lines().skip(1).toList();
    }
}
