package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.RequiresBrowser;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedEmailField;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedPasswordField;
import com.vaadin.testing.unified.internal.FindableView;
import com.vaadin.testing.unified.internal.UnifiedPageImpl;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The batched view a View Diff compares (ADR 0027) lists the same components, names and states as the Findable View
 * on every Testing Tool, each with the Flow state node that tells it apart from the others. It is internal: this
 * test reaches it through the page's run.
 */
@UnifiedSpringBootTest
class BatchedViewTest {

    private static final List<Class<? extends Component>> VIEWS = List.of(ProfileView.class, ChatView.class,
            ClickablesView.class, PinsView.class, CheckoutView.class, IncidentView.class, OrderView.class,
            AccountView.class, PreferencesView.class, PeopleView.class, ExpenseView.class, LayoutAppLayoutView.class,
            EmailSignUpView.class);

    @Test
    @DisplayName("The batched view of each page lists what describe() lists, each component with its own key")
    void listsWhatDescribeListsWithAKeyEach(UnifiedPage page) {
        for (Class<? extends Component> view : VIEWS) {
            page.navigate(view);
            assertSameAsDescribe(page, view.getSimpleName());
        }
    }

    @Test
    @DisplayName("An open dialog, invalid fields and a notification are in the batched view as describe() has them")
    void listsDialogsInvalidFieldsAndNotifications(UnifiedPage page) {
        page.navigate(ProfileView.class);
        page.find(UnifiedButton.class).withText("Change email").click();
        assertSameAsDescribe(page, "ProfileView with its dialog");

        page.navigate(EmailSignUpView.class);
        page.find(UnifiedButton.class).withText("Sign up").click();
        assertSameAsDescribe(page, "EmailSignUpView, invalid");

        page.find(UnifiedEmailField.class).withLabel("Email").setValue("ada@example.com");
        page.find(UnifiedPasswordField.class).withLabel("Password").setValue("correct horse");
        page.find(UnifiedButton.class).withText("Sign up").click();
        assertSameAsDescribe(page, "EmailSignUpView, welcomed");
    }

    @Test
    @DisplayName("Each grid is summed up by its rows and column headers the same on every Testing Tool, as describe()")
    void sumsUpEachGrid(UnifiedPage page) {
        page.navigate(UsersView.class);

        // lazy with a filter row, multi-select with a column without a header, empty, grouped headers, a hidden
        // column, a renderer column without a header, headers with hidden text (#842)
        assertEquals(List.of("120 rows: Name, Email, Role, Actions", "3 rows: Role", "0 rows: Name",
                "2 rows: Action, Task", "3 rows: Name, Role, Email", "2 rows: Name", "2 rows: Name", "2 rows: Order",
                "2 rows: Name, Role"),
                batched(page).stream().filter(c -> c.kind().equals("grid")).map(c -> c.states().get(0)).toList());
        assertSameAsDescribe(page, "UsersView");
    }

    @Test
    @DisplayName("Components inside grid cells are left out, so each Testing Tool lists the same components (#850)")
    void leavesOutComponentsInGridCells(UnifiedPage page) {
        page.navigate(UsersView.class);

        // a browser draws only some rows' Edit buttons, Browserless has every row's: neither is listed, nor the
        // other grids' Done and Remove buttons; the filter field in a header row is
        assertEquals(List.of("text field", "button “Show archive date”", "grid", "grid", "grid", "grid", "grid",
                "grid", "grid", "grid", "grid"),
                batched(page).stream().map(c -> c.name() == null ? c.kind() : c.kind() + " “" + c.name() + "”")
                        .toList());
        assertSameAsDescribe(page, "UsersView");
    }

    @Test
    @DisplayName("A component keeps its key when its state changes")
    void aComponentKeepsItsKey(UnifiedPage page) {
        page.navigate(EmailSignUpView.class);
        FindableView.ViewComponent before = email(page);

        page.find(UnifiedButton.class).withText("Sign up").click();
        FindableView.ViewComponent after = email(page);

        assertEquals(before.key(), after.key());
        assertEquals(List.of("required"), before.states());
        assertEquals(List.of("invalid: “Enter a valid email address”", "required"), after.states());
    }

    @Test
    @RequiresBrowser // the card's box is a browser's; Browserless reads the notification's own state
    @DisplayName("An open notification is visible while its card's box isn't yet, as during its opening animation")
    void anOpenNotificationIsVisibleWhateverItsCardsBox(UnifiedPage page) {
        page.navigate(PeopleView.class);
        page.find(UnifiedGrid.class).row().withCellText("Name", "Alan Turing").click();
        page.find(UnifiedButton.class).withText("Save").click();
        assertThat(page.find(UnifiedNotification.class)).hasText("Saved Alan Turing");

        // the card a notification renders apart from itself can measure as not shown while it animates in: its
        // visibility is its notification's opened, which is set at once (a View Diff read "+ notification … (hidden)")
        script(page, "document.querySelector('vaadin-notification-card').style.visibility = 'hidden'");

        FindableView.ViewComponent notification = batched(page).stream()
                .filter(c -> c.kind().equals("notification")).findFirst().orElseThrow();
        assertFalse(notification.states().contains("hidden"), notification.toString());
    }

    /** Runs a script through the Escape Hatch of either browser Testing Tool. */
    private static void script(UnifiedPage page, String body) {
        page.tryUnwrap(com.microsoft.playwright.Page.class)
                .<Object>map(playwright -> playwright.evaluate("() => { " + body + "; return true; }"))
                .or(() -> page.tryUnwrap(org.openqa.selenium.WebDriver.class)
                        .map(driver -> ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(body + "; return true;")))
                .orElseThrow();
    }

    private static FindableView.ViewComponent email(UnifiedPage page) {
        return batched(page).stream().filter(c -> c.kind().equals("email field")).findFirst().orElseThrow();
    }

    private static List<FindableView.ViewComponent> batched(UnifiedPage page) {
        return FindableView.batched(((UnifiedPageImpl) page).run());
    }

    /**
     * Each line of {@code describe()} has the batched view's component at its place: its kind, name, value and every
     * state but focus. Every component has a key of its own.
     */
    private static void assertSameAsDescribe(UnifiedPage page, String where) {
        String view = page.describe();
        List<String> lines = view.lines().skip(1).filter(l -> !l.startsWith("Template <")).toList();
        List<FindableView.ViewComponent> batched = batched(page);
        assertEquals(lines.size(), batched.size(), where + ":\n" + view + "\n" + batched);
        Set<Object> keys = new HashSet<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            FindableView.ViewComponent c = batched.get(i);
            String kind = c.kind().replaceAll(" \\(.*\\)$", "");
            String words = c.name() == null ? kind : kind + " “" + c.name() + "”";
            assertTrue(line.startsWith(words), where + ": " + line + " is not " + c);
            if (c.value() != null) {
                assertTrue(line.contains(" = “" + c.value()), where + ": " + line + " has no value of " + c);
            }
            for (String state : c.states()) {
                if (state.equals("focused")) {
                    continue; // where focus is: a View Diff's, which describe() doesn't print (#1170)
                }
                assertTrue(line.contains(state), where + ": " + line + " has no " + state + " of " + c);
            }
            assertNotNull(c.key(), where + ": " + c + " has no key");
            assertTrue(keys.add(c.key()), where + ": " + c + " has another's key");
        }
    }
}
