package demo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedDialog;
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
                "text field “Email”                      page.find(UnifiedTextField.class).withLabel(\"Email\")",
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
        assertEquals(List.of("text field “Email”  not unique: 2 alike",
                "text field “Email”  not unique: 2 alike; one in dialog “Change email”:"
                        + " page.find(UnifiedDialog.class).withHeaderTitle(\"Change email\").find(UnifiedTextField.class)"
                        + ".withLabel(\"Email\")"), emails);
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
