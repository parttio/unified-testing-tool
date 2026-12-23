package demo;

import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.util.Set;
import java.util.stream.Collectors;

/** What an electricity bill counts: groups with an option that can't change, and a read-only one (#1199). */
@AnonymousAllowed
@Route("costs")
public class CostsView extends VerticalLayout {

    public CostsView() {
        Paragraph counted = new Paragraph();
        counted.setId("counted");
        Paragraph changes = new Paragraph("No change");
        changes.setId("changes");

        CheckboxGroup<String> costs = new CheckboxGroup<>("Costs", "Spot price", "Fixed price", "Transfer");
        costs.setItemEnabledProvider(cost -> !"Spot price".equals(cost));
        costs.setValue(Set.of("Spot price"));
        counted.setText(sorted(costs.getValue()));
        costs.addValueChangeListener(e -> {
            counted.setText(sorted(e.getValue()));
            changes.setText((e.isFromClient() ? "By the user" : "By the application") + ", from "
                    + sorted(e.getOldValue()));
        });

        CheckboxGroup<String> taxes = new CheckboxGroup<>("Taxes", "VAT", "Electricity tax");
        taxes.setValue(Set.of("VAT"));
        taxes.setReadOnly(true);

        RadioButtonGroup<String> tariff = new RadioButtonGroup<>("Tariff", "Hourly", "Monthly");
        tariff.setItemEnabledProvider(t -> !"Monthly".equals(t));

        add(costs, counted, changes, taxes, tariff);
    }

    private static String sorted(Set<String> costs) {
        return costs.stream().sorted().collect(Collectors.joining(", "));
    }
}
