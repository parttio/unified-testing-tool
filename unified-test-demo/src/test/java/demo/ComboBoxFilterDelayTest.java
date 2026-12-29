package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.microsoft.playwright.Page;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedComboBox;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The Playwright adapter doesn't wait out Flow's filter delay (#1244). The delay is set far beyond the adapter's
 * timeout, so a test that waited for it would fail rather than be slow.
 */
@UnifiedSpringBootTest
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
class ComboBoxFilterDelayTest {

    private static final String TEN_MINUTES = "el => { el._filterTimeout = 600000; }";

    /** As if a later Flow renamed the field the adapter reads: it finds none, and Flow's own delay applies. */
    private static final String NO_DEBOUNCER = """
            el => Object.defineProperty(el, '_filterDebouncer', { get: () => undefined, set: () => {} })""";

    @Test
    @DisplayName("Text typed into a combo box picks an item without waiting for the filter delay")
    void typedTextIsSentAtOnce(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox street = street(page, TEN_MINUTES);

        street.typeText("Yliopistonkatu");

        assertThat(street).hasSelectedItem("Yliopistonkatu");
    }

    @Test
    @DisplayName("A filter typed into a combo box finds its items without waiting for the filter delay")
    void typedFilterIsSentAtOnce(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox street = street(page, TEN_MINUTES);

        street.typeFilter("Lin");
        assertThat(street).hasItems();
        street.typeFilter("Linn");

        assertThat(street).hasItems("Linnankatu", "Linnanpuisto");
    }

    @Test
    @DisplayName("An item is picked without waiting for the filter delay")
    void pickedItemIsAskedForAtOnce(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox street = street(page, TEN_MINUTES);

        street.selectItem("Linnankatu");

        assertThat(street).hasSelectedItem("Linnankatu");
    }

    @Test
    @DisplayName("When Flow's filter delay can't be skipped, the items are waited for")
    void waitsWhenTheDelayCannotBeSkipped(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox street = street(page, NO_DEBOUNCER);

        street.typeFilter("Linn");
        assertThat(street).hasItems("Linnankatu", "Linnanpuisto");
        street.typeText("Yliopistonkatu");
        assertThat(street).hasSelectedItem("Yliopistonkatu");
        street.selectItem("Linnankatu");

        assertThat(street).hasSelectedItem("Linnankatu");
    }

    private static UnifiedComboBox street(UnifiedPage page, String setUp) {
        page.unwrap(Page.class).getByLabel("Street").first()
                .evaluate("(input, setUp) => (0, eval)(setUp)(input.closest('vaadin-combo-box'))", setUp);
        return page.find(UnifiedComboBox.class).withLabel("Street");
    }
}
