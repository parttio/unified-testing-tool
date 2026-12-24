package demo;

import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.customfield.CustomField;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * An electricity tariff whose fields are {@link CustomField}s that show the label of a field inside them (#1203), as
 * the superfields add-on's {@code SuperDoubleField} does.
 */
@AnonymousAllowed
@Route("tariff")
public class TariffView extends VerticalLayout {

    /** A custom field that puts its label on the text field inside it, and has none of its own. */
    static class PriceField extends CustomField<String> {
        private final TextField amount = new TextField();

        PriceField(String label) {
            amount.setLabel(label);
            add(amount);
        }

        @Override
        protected String generateModelValue() { return amount.getValue(); }

        @Override
        protected void setPresentationValue(String value) { amount.setValue(value); }
    }

    /** The same with a tag of its own, as an add-on's field has. */
    @Tag("addon-price-field")
    static class AddonPriceField extends PriceField {
        AddonPriceField(String label) { super(label); }
    }

    /** A custom field around two labelled fields. */
    static class PeriodField extends CustomField<String> {
        private final TextField from = new TextField("From");
        private final TextField to = new TextField("To");

        PeriodField() { add(from, to); }

        @Override
        protected String generateModelValue() { return from.getValue() + "-" + to.getValue(); }

        @Override
        protected void setPresentationValue(String value) { }
    }

    public TariffView() {
        AddonPriceField fixed = new AddonPriceField("Fixed price");
        Span summary = new Span();
        summary.setId("tariff-summary");
        fixed.addValueChangeListener(e -> summary.setText("Fixed price " + e.getValue()));

        PriceField margin = new PriceField("Margin");

        PriceField monthly = new PriceField("Amount");
        monthly.setLabel("Monthly fee");

        PriceField discount = new PriceField("Discount");
        TextField code = new TextField("Discount code");
        code.setVisible(false);
        discount.getElement().appendChild(code.getElement());

        add(fixed, margin, monthly, new PeriodField(), discount, summary);
    }
}
