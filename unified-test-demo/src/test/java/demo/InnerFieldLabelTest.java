package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedCustomField;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** A CustomField with no label of its own is found by the label of the one field inside it (#1203). */
@UnifiedSpringBootTest
class InnerFieldLabelTest {

    // --8<-- [start:findsAnAddonFieldByItsInnerLabel]
    @Test
    @DisplayName("The user sets the price in an add-on's field that shows its label on the field inside it")
    void findsAnAddonFieldByItsInnerLabel(UnifiedPage page) {
        page.navigate(TariffView.class);

        page.findComponent(TariffView.AddonPriceField.class).withLabel("Fixed price")
                .find(UnifiedTextField.class).setValue("7.5");

        assertThat(page.find(UnifiedSpan.class).withId("tariff-summary")).hasText("Fixed price 7.5");
    }
    // --8<-- [end:findsAnAddonFieldByItsInnerLabel]

    @Test
    @DisplayName("A custom field is found by the label of its one inner field, or a part of it")
    void findsACustomFieldByItsInnerLabel(UnifiedPage page) {
        page.navigate(TariffView.class);

        assertThat(page.find(UnifiedCustomField.class).withLabel("Margin")).exists();
        assertThat(page.find(UnifiedCustomField.class).withLabelContaining("marg")).exists();
        assertThat(page.find(UnifiedTextField.class).withLabel("Margin")).exists();
    }

    @Test
    @DisplayName("A custom field with a label of its own is not found by its inner field's label")
    void itsOwnLabelWins(UnifiedPage page) {
        page.navigate(TariffView.class);

        assertThat(page.find(UnifiedCustomField.class).withLabel("Monthly fee")).exists();
        assertThat(page.find(UnifiedCustomField.class).withLabel("Amount")).doesNotExist();
    }

    @Test
    @DisplayName("A custom field around two fields is not found by the label of either")
    void severalInnerFieldsLabelNothing(UnifiedPage page) {
        page.navigate(TariffView.class);

        assertThat(page.find(UnifiedTextField.class).withLabel("From")).exists();
        assertThat(page.find(UnifiedCustomField.class).withLabel("From")).doesNotExist();
        assertThat(page.find(UnifiedCustomField.class).withLabel("To")).doesNotExist();
    }

    @Test
    @DisplayName("An invisible inner field doesn't count: the one the user sees labels the custom field")
    void anInvisibleInnerFieldDoesNotCount(UnifiedPage page) {
        page.navigate(TariffView.class);

        assertThat(page.find(UnifiedCustomField.class).withLabel("Discount")).exists();
        assertThat(page.find(UnifiedCustomField.class).withLabel("Discount code")).doesNotExist();
    }
}
