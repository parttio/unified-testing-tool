package demo;

import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.time.LocalDate;

/**
 * An incident report whose fields are the application's own {@link CustomField}s (#693): the label is on the
 * custom field, and the Flow field inside it has none.
 */
@AnonymousAllowed
@Route("incident")
public class IncidentView extends VerticalLayout {

    /** A date field as an application writes one: a CustomField around a DatePicker with no label. */
    static class ReportDateField extends CustomField<LocalDate> {
        private final DatePicker picker = new DatePicker();

        ReportDateField(String label) {
            setLabel(label);
            setHelperText("The day the incident was reported");
            add(picker);
        }

        @Override
        protected LocalDate generateModelValue() { return picker.getValue(); }

        @Override
        protected void setPresentationValue(LocalDate value) { picker.setValue(value); }
    }

    /** An option field: a CustomField around a RadioButtonGroup with no label. */
    static class SeverityField extends CustomField<String> {
        private final RadioButtonGroup<String> group = new RadioButtonGroup<>();

        SeverityField(String label) {
            setLabel(label);
            group.setItems("Low", "High");
            add(group);
        }

        @Override
        protected String generateModelValue() { return group.getValue(); }

        @Override
        protected void setPresentationValue(String value) { group.setValue(value); }
    }

    public IncidentView() {
        ReportDateField reportDate = new ReportDateField("Date of report");
        SeverityField severity = new SeverityField("Severity");
        Span summary = new Span();
        summary.setId("incident-summary");
        reportDate.addValueChangeListener(e -> summary.setText(summary(e.getValue(), severity.getValue())));
        severity.addValueChangeListener(e -> summary.setText(summary(reportDate.getValue(), e.getValue())));
        add(reportDate, severity, summary);
    }

    /** What the custom fields' values are: {@code Reported 2026-11-23, severity High}. */
    private static String summary(LocalDate reported, String severity) {
        return "Reported " + (reported == null ? "on no date" : reported) + ", severity "
                + (severity == null ? "not set" : severity);
    }
}
