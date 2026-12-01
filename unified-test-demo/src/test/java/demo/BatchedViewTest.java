package demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedEmailField;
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

    private static FindableView.ViewComponent email(UnifiedPage page) {
        return batched(page).stream().filter(c -> c.kind().equals("email field")).findFirst().orElseThrow();
    }

    private static List<FindableView.ViewComponent> batched(UnifiedPage page) {
        return FindableView.batched(((UnifiedPageImpl) page).run());
    }

    /**
     * Each line of {@code describe()} has the batched view's component at its place: its kind, name, value and every
     * state. Every component has a key of its own.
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
                assertTrue(line.contains(state), where + ": " + line + " has no " + state + " of " + c);
            }
            assertNotNull(c.key(), where + ": " + c + " has no key");
            assertTrue(keys.add(c.key()), where + ": " + c + " has another's key");
        }
    }
}
