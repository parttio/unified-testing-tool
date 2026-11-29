package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.vaadin.testing.unified.UnifiedAssertionError;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedCustomField;
import com.vaadin.testing.unified.component.UnifiedDatePicker;
import com.vaadin.testing.unified.component.UnifiedRadioButtonGroup;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** An application's own CustomFields: the label is on the custom field, not on the Flow field inside it (#693). */
@UnifiedSpringBootTest
class CustomFieldTest {

    // --8<-- [start:setsTheDateInsideALabelledCustomField]
    @Test
    @DisplayName("The user sets the date inside the custom field labelled “Date of report”")
    void setsTheDateInsideALabelledCustomField(UnifiedPage page) {
        page.navigate(IncidentView.class);
        UnifiedCustomField reportDate = page.find(UnifiedCustomField.class).withLabel("Date of report");

        reportDate.find(UnifiedDatePicker.class).setValue(LocalDate.of(2026, 11, 23));

        assertThat(page.find(UnifiedSpan.class).withId("incident-summary")).hasText("Reported 2026-11-23, severity not set");
        assertEquals(LocalDate.of(2026, 11, 23), reportDate.find(UnifiedDatePicker.class).getValue());
        assertThat(reportDate).hasLabel("Date of report").isValid();
        assertEquals("The day the incident was reported", reportDate.getHelperText());
    }
    // --8<-- [end:setsTheDateInsideALabelledCustomField]

    @Test
    @DisplayName("The user picks an option inside the custom field labelled “Severity”")
    void selectsAnOptionInsideALabelledCustomField(UnifiedPage page) {
        page.navigate(IncidentView.class);
        UnifiedCustomField severity = page.find(UnifiedCustomField.class).withLabel("Severity");

        severity.find(UnifiedRadioButtonGroup.class).selectItem("High");

        assertThat(page.find(UnifiedSpan.class).withId("incident-summary")).hasText("Reported on no date, severity High");
        assertEquals("High", severity.find(UnifiedRadioButtonGroup.class).getSelectedItem());
    }

    @Test
    @DisplayName("A misspelt custom field label fails naming the custom fields nearby by their labels")
    void aMisspeltLabelNamesTheCustomFieldsNearby(UnifiedPage page) {
        page.navigate(IncidentView.class);
        UnifiedCustomField misspelt = page.find(UnifiedCustomField.class).withLabel("Date of reprot")
                .withTimeout(Duration.ofSeconds(1));

        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class, misspelt::getHelperText);

        assertEquals("exactly one custom field labelled “Date of reprot”", failure.getExpected(), failure.getMessage());
        assertEquals(List.of("custom field “Date of report”", "custom field “Severity”"), failure.getNearMisses(),
                failure.getMessage());
        assertEquals("find(UnifiedCustomField.class).withLabel(\"Date of report\")", failure.getSuggestion().orElseThrow(),
                failure.getMessage());
    }

    @Test
    @DisplayName("A date picker looked up by its custom field's label fails pointing at the custom field")
    void anInnerFieldLookedUpByTheCustomFieldsLabelPointsAtTheCustomField(UnifiedPage page) {
        page.navigate(IncidentView.class);
        UnifiedDatePicker picker = page.find(UnifiedDatePicker.class).withLabel("Date of report")
                .withTimeout(Duration.ofSeconds(1));

        UnifiedAssertionError failure = assertThrows(UnifiedAssertionError.class, picker::getValue);

        assertEquals(List.of("custom field “Date of report”"), failure.getNearMisses(), failure.getMessage());
        assertEquals("find(UnifiedCustomField.class).withLabel(\"Date of report\")",
                failure.getSuggestion().orElseThrow(), failure.getMessage());
    }
}
