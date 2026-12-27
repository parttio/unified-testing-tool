package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.UnifiedAssertionError;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedNativeButton;
import com.vaadin.testing.unified.component.UnifiedSelect;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Flow's Select (#1224): items by the label the user sees, on every Testing Tool. */
@UnifiedSpringBootTest
class SelectTest {

    // --8<-- [start:picksAnItem]
    @Test
    @DisplayName("The user sorts the products by price")
    void picksAnItem(UnifiedPage page) {
        page.navigate(SelectView.class);
        UnifiedSelect sort = page.find(UnifiedSelect.class).withLabel("Sort by");

        sort.selectItem("Price");

        assertThat(sort).hasSelectedItem("Price");
        assertThat(sort).hasItems("Name", "Price", "Price, highest first");
    }
    // --8<-- [end:picksAnItem]

    @Test
    @DisplayName("Each order the user picks reaches the server as the user's change")
    void theServerHearsEachPick(UnifiedPage page) {
        page.navigate(SelectView.class);
        UnifiedSelect sort = page.find(UnifiedSelect.class).withLabel("Sort by");
        UnifiedSpan heard = page.find(UnifiedSpan.class).withId("heard");

        sort.selectItem("Price, highest first");
        assertThat(heard).hasText("Sort PRICE_DOWN, by the user: true");
        sort.selectItem("Price");
        assertThat(heard).hasText("Sort PRICE, by the user: true");
        sort.selectItem("Price"); // selected already: stays so
        assertThat(sort).hasSelectedItem("Price");
        assertEquals("Price", sort.getSelectedItem());
    }

    @Test
    @DisplayName("The list starts unsorted, with 20 items per page")
    void readsTheInitialSelection(UnifiedPage page) {
        page.navigate(SelectView.class);
        UnifiedSelect sort = page.find(UnifiedSelect.class).withPlaceholder("Pick an order");

        assertThat(sort).hasNoSelectedItem();
        assertNull(sort.getSelectedItem());
        assertEquals("Pick an order", sort.getPlaceholder());
        assertThat(sort).hasLabel("Sort by");
        assertThat(sort).isValid();
        UnifiedSelect perPage = page.find(UnifiedSelect.class).withLabel("Items per page");
        assertThat(perPage).hasSelectedItem("20");
        assertEquals(List.of("10", "20", "50"), perPage.getItems());
    }

    @Test
    @DisplayName("The user empties the category with the drop-down's \"Any category\"")
    void clearsWithTheEmptySelectionItem(UnifiedPage page) {
        page.navigate(SelectView.class);
        UnifiedSelect category = page.find(UnifiedSelect.class).withLabel("Category");
        assertThat(category).hasSelectedItem("Books");
        assertThat(category).hasItems("Books", "Games");

        category.clear();

        assertThat(category).hasNoSelectedItem();
        assertThat(page.find(UnifiedSpan.class).withId("heard")).hasText("Category null, by the user: true");
        category.clear(); // empty already: stays so
        category.selectItem("Games");
        assertThat(category).hasSelectedItem("Games");
    }

    @Test
    @DisplayName("A select without an empty item can't be emptied")
    void cannotClearWithoutAnEmptySelectionItem(UnifiedPage page) {
        page.navigate(SelectView.class);
        UnifiedSelect perPage = page.find(UnifiedSelect.class).withLabel("Items per page");

        Throwable e = assertThrows(Throwable.class, () -> perPage.withTimeout(Duration.ofSeconds(1)).clear());

        assertTrue(messages(e).contains("has no empty selection item"), messages(e));
        assertThat(perPage).hasSelectedItem("20");
    }

    @Test
    @DisplayName("A way of delivery drawn by the application is picked by the text it shows")
    void picksARenderedItem(UnifiedPage page) {
        page.navigate(SelectView.class);
        UnifiedSelect delivery = page.find(UnifiedSelect.class).withLabel("Delivery");
        assertThat(delivery).hasItems("Standard delivery new", "Express delivery new", "Drone delivery new");

        delivery.selectItem("Express delivery new");

        assertThat(delivery).hasSelectedItem("Express delivery new");
        assertThat(page.find(UnifiedSpan.class).withId("heard")).hasText("Delivery Express, by the user: true");

        page.find(UnifiedNativeButton.class).withText("Seen").click(); // hides each item's "new" on the server

        assertThat(delivery).hasItems("Standard delivery", "Express delivery", "Drone delivery");
        delivery.selectItem("Standard delivery");
        assertThat(delivery).hasSelectedItem("Standard delivery");
    }

    @Test
    @DisplayName("A budget is picked by the label Java formatted, no-break space included")
    void picksALabelWithANoBreakSpace(UnifiedPage page) {
        page.navigate(SelectView.class);
        UnifiedSelect budget = page.find(UnifiedSelect.class).withLabel("Budget");

        budget.selectItem("20,00\u00a0€");

        assertThat(budget).hasSelectedItem("20,00\u00a0€");
        assertThat(budget).hasItems("10,00\u00a0€", "20,00\u00a0€");
    }

    @Test
    @DisplayName("Drone delivery is offered but disabled, so the user can't pick it")
    void aDisabledItemCannotBePicked(UnifiedPage page) {
        page.navigate(SelectView.class);
        UnifiedSelect delivery = page.find(UnifiedSelect.class).withLabel("Delivery");

        Throwable e = assertThrows(Throwable.class,
                () -> delivery.withTimeout(Duration.ofSeconds(1)).selectItem("Drone delivery new"));

        assertTrue(messages(e).contains("“Drone delivery new” is disabled"), messages(e));
        assertThat(delivery).hasNoSelectedItem();
        delivery.selectItem("Standard delivery new"); // the drop-down isn't left in the way
        assertThat(delivery).hasSelectedItem("Standard delivery new");
    }

    @Test
    @DisplayName("The currency is read-only, so the user can't pick another one")
    void aReadOnlySelectCannotBeChanged(UnifiedPage page) {
        page.navigate(SelectView.class);
        UnifiedSelect currency = page.find(UnifiedSelect.class).withLabel("Currency");

        Throwable e = assertThrows(Throwable.class,
                () -> currency.withTimeout(Duration.ofSeconds(1)).selectItem("USD"));

        assertTrue(messages(e).contains("is read-only"), messages(e));
        assertThat(currency).hasSelectedItem("EUR");
        assertThat(currency).hasItems("EUR", "USD");
    }

    @Test
    @DisplayName("Sorting by an order that isn't offered fails, listing the orders there are")
    void anUnknownItemFailsWithTheAvailableItems(UnifiedPage page) {
        page.navigate(SelectView.class);
        UnifiedSelect sort = page.find(UnifiedSelect.class).withLabel("Sort by");

        UnifiedAssertionError e = assertThrows(UnifiedAssertionError.class, () -> sort.selectItem("Weight"));

        assertEquals("item “Weight” in select “Sort by”", e.getExpected());
        assertEquals(Set.of("item “Name”", "item “Price”", "item “Price, highest first”"),
                Set.copyOf(e.getNearMisses()), e.getMessage());
    }

    private static String messages(Throwable e) {
        StringBuilder all = new StringBuilder();
        for (Throwable t = e; t != null; t = t.getCause()) {
            all.append(t.getMessage()).append('\n');
        }
        return all.toString();
    }
}
