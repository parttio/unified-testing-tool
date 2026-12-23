package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedCheckbox;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedRadioButtonGroup;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Checking an option of a CheckboxGroup changes the group's value, on every Testing Tool (#1199). */
@UnifiedSpringBootTest
class CheckboxGroupTest {

    // --8<-- [start:checksOptions]
    @Test
    @DisplayName("The user ticks the costs to count, and unticks one")
    void checksOptions(UnifiedPage page) {
        page.navigate(CostsView.class);
        UnifiedParagraph counted = page.find(UnifiedParagraph.class).withId("counted");

        page.find(UnifiedCheckbox.class).withLabel("Fixed price").check();
        page.find(UnifiedCheckbox.class).withLabel("Transfer").check();
        assertThat(counted).hasText("Fixed price, Spot price, Transfer");

        page.find(UnifiedCheckbox.class).withLabel("Fixed price").uncheck();
        assertThat(counted).hasText("Spot price, Transfer");
    }
    // --8<-- [end:checksOptions]

    @Test
    @DisplayName("Clicking an option is a change of the group by the user")
    void clicksAnOption(UnifiedPage page) {
        page.navigate(CostsView.class);
        UnifiedCheckbox transfer = page.find(UnifiedCheckbox.class).withLabel("Transfer");

        transfer.click();

        assertThat(transfer).isChecked();
        assertThat(page.find(UnifiedParagraph.class).withId("changes")).hasText("By the user, from Spot price");
    }

    @Test
    @DisplayName("Clicking an option of a read-only group changes nothing")
    void clicksAnOptionOfAReadOnlyGroup(UnifiedPage page) {
        page.navigate(CostsView.class);
        UnifiedCheckbox tax = page.find(UnifiedCheckbox.class).withLabel("Electricity tax");

        tax.element().click(); // Playwright's own check() fails when a click changes nothing

        assertThat(tax).isNotChecked();
    }

    @Test
    @DisplayName("An option that can't change is disabled, and stays checked")
    void aDisabledOptionStaysChecked(UnifiedPage page) {
        page.navigate(CostsView.class);
        UnifiedCheckbox spot = page.find(UnifiedCheckbox.class).withLabel("Spot price");

        assertThat(spot).isDisabled();
        assertThrows(AssertionError.class, spot::uncheck);
        assertThat(spot).isChecked();
        assertThat(page.find(UnifiedParagraph.class).withId("counted")).hasText("Spot price");
    }

    @Test
    @DisplayName("A tariff that isn't offered is a disabled radio button")
    void aDisabledRadioButton(UnifiedPage page) {
        page.navigate(CostsView.class);

        var tariffs = page.find(UnifiedRadioButtonGroup.class).withLabel("Tariff").element()
                .findDescendants("vaadin-radio-button");

        assertEquals(List.of(true, false), tariffs.stream().map(UnifiedElement::isEnabled).toList());
    }
}
