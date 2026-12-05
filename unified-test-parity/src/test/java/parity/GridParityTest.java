package parity;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.UnifiedUITest;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The demo's grid tests, run unchanged on the Vaadin 8 copy and on the Vaadin 25 demo. A column found by its id is
 * not in the Parity Check ({@link GridColumnByIdTest}): a Vaadin 8 Grid doesn't put its columns' ids in the page.
 */
@UnifiedUITest
@ParityCheck
class GridParityTest {
    static UnifiedGrid grid(UnifiedPage page, String testId) {
        page.navigate("users");
        return page.find(UnifiedGrid.class).withTestId(testId);
    }

    @Test
    @DisplayName("The users grid shows 120 rows under Name, Email, Role and Actions")
    void readsCountHeadersAndCells(UnifiedPage page) {
        UnifiedGrid users = grid(page, "users");

        assertThat(users).hasRowCount(120);
        assertEquals(List.of("Name", "Email", "Role", "Actions"), users.getColumnHeaders());
        assertThat(users).hasColumnHeaders("Name", "Email", "Role", "Actions").hasColumn("Email")
                .doesNotHaveColumn("Phone");
        assertThat(users.row(0)).hasCellText("Name", "User 1").hasCellText("Email", "user1@example.com");
    }

    @Test
    @DisplayName("The user finds User 110's row far down the grid by its name")
    void findsARowByWhatItShows(UnifiedPage page) {
        UnifiedGrid users = grid(page, "users");

        // far beyond the first page: loaded lazily
        UnifiedGrid.UnifiedGridRow row = users.row().withCellText("Name", "User 110");

        assertEquals(109, row.getIndex());
        assertThat(row).hasCellText("Email", "user110@example.com").hasCellText("Role", "Admin");
    }

    @Test
    @DisplayName("The user selects the Editor row in a User Task named after the row")
    void namesAUserTaskAfterARow(UnifiedPage page) {
        UnifiedGrid roles = grid(page, "roles");
        UnifiedGrid.UnifiedGridRow editor = roles.row().withCellText("Role", "Editor");

        page.step("Select " + editor, editor::select);

        assertEquals("row where Role is “Editor” in grid (test id “roles”)", editor.toString());
        assertThat(editor).isSelected();
    }

    @Test
    @DisplayName("Showing the archive date adds an Archived on column, hiding it takes it away")
    void waitsForAColumnToComeAndGo(UnifiedPage page) {
        UnifiedGrid archived = grid(page, "archived");

        page.find(UnifiedButton.class).withText("Show archive date").click();
        assertThat(archived).hasColumn("Archived on").hasColumnHeaders("Name", "Archived on");

        page.find(UnifiedButton.class).withText("Hide archive date").click();
        assertThat(archived).doesNotHaveColumn("Archived on").hasColumnHeaders("Name");
    }

    @Test
    @DisplayName("A row is found by a cell's text in any column")
    void findsARowByCellTextInAnyColumn(UnifiedPage page) {
        UnifiedGrid users = grid(page, "users");

        // "user110@example.com" is in the Email column, "User 110" in the Name column
        assertEquals(109, users.row().withCellText("user110@example.com").getIndex());
        assertEquals(109, users.row().withCellText("User 110").getIndex());
        assertThat(users.row().withCellText("user110@example")).doesNotExist();
    }

    @Test
    @DisplayName("A cell is read by the index of its column")
    void readsACellByColumnIndex(UnifiedPage page) {
        UnifiedGrid users = grid(page, "users");

        assertEquals("User 1", users.row(0).getCellText(0));
        assertEquals("user110@example.com", users.row().withCellText("Name", "User 110").getCellText(1));
    }

    @Test
    @DisplayName("Only one user with an email starting with user11 is an admin")
    void combinesCellFilters(UnifiedPage page) {
        UnifiedGrid users = grid(page, "users");

        // "user11" matches user11 and user110..user119 (11 rows); only user110 of them is an Admin
        assertThat(users.row().withCellTextContaining("Email", "user11")).hasCount(11);
        // ...Containing ignores case
        assertThat(users.row().withCellTextContaining("Email", "USER11@")).hasCount(1);
        assertThat(users.row().withCellTextContaining("Email", "user11").withCellText("Role", "Admin")).hasCount(1);
        assertThat(users.row().withCellText("Name", "Nobody")).doesNotExist();
    }

    @Test
    @DisplayName("The same column is found by its header and by its index")
    void readsColumnsByHeaderAndIndex(UnifiedPage page) {
        UnifiedGrid roles = grid(page, "roles");

        assertThat(roles.column("Role")).hasCellTexts("Admin", "Editor", "Viewer");
        assertThat(roles.column(1)).hasCellTexts("Ada", "Bob", "Cy");
    }

    @Test
    @DisplayName("A whole column reads as its cells do, in a lazy grid and in a column of buttons")
    void readsAColumnAsItsCells(UnifiedPage page) {
        UnifiedGrid users = grid(page, "users");

        for (String header : List.of("Name", "Actions")) {
            List<String> texts = users.column(header).getCellTexts();
            assertEquals(120, texts.size(), header);
            for (int row : List.of(0, 59, 119)) {
                assertEquals(users.row(row).getCellText(header), texts.get(row), header + " of row " + row);
            }
        }
    }

    @Test
    @DisplayName("The user sorts the roles by Role, descending then ascending")
    void sortsAColumn(UnifiedPage page) {
        UnifiedGrid roles = grid(page, "roles");

        roles.column("Role").sort(SortDirection.DESCENDING);
        assertThat(roles.column("Role")).isSortedDescending().hasCellTexts("Viewer", "Editor", "Admin");

        roles.column("Role").sort(SortDirection.ASCENDING);
        assertThat(roles.column("Role")).isSortedAscending().hasCellTexts("Admin", "Editor", "Viewer");
    }

    @Test
    @DisplayName("The user opens User 3's details, resets the password there and closes them")
    void opensAndClosesRowDetails(UnifiedPage page) {
        UnifiedGrid users = grid(page, "users");
        UnifiedGrid.UnifiedGridRow third = users.row(2);
        assertThat(third).hasDetailsClosed();

        third.toggleDetails();
        assertThat(third).hasDetailsOpen();
        third.details().find(UnifiedButton.class).withText("Reset password").click();
        assertThat(page.find(UnifiedNotification.class).withText("Password reset for User 3")).isOpen();
        // the rows below the details are still found where they are
        assertThat(users.row(3)).hasCellText("Name", "User 4");

        third.toggleDetails();
        assertThat(third).hasDetailsClosed();
    }

    @Test
    @DisplayName("The user opens Owner 4 from the owners list, whose lookup read it to the last owner")
    void clicksAButtonInARowScrolledOutOfView(UnifiedPage page) {
        page.navigate("parity-owners");
        UnifiedGrid owners = page.find(UnifiedGrid.class).withTestId("owners");

        // 14 owners, 10 shown: the lookup reads them all, which scrolls the grid down to the last one. Owner 4's row
        // is still drawn on Vaadin 8, but above the grid's body, under its header (#968).
        owners.row().withCellText("Name", "Owner 4").cell("Name").find(UnifiedButton.class).withText("Owner 4")
                .click();

        assertThat(page.find(UnifiedNotification.class).withText("Opened Owner 4")).isOpen();
    }

    @Test
    @DisplayName("The archived users grid is empty")
    void knowsAnEmptyGrid(UnifiedPage page) {
        assertThat(grid(page, "archived")).isEmpty();
    }
}
