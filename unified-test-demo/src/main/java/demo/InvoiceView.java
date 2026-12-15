package demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * DRAFT, NOT FOR MERGE: a view with one deliberate problem per kind the Unified Report shows, to try the Review
 * Server ({@code unified:review}) on a real CI run. See {@code InvoiceTest}.
 */
@AnonymousAllowed
@Route("invoice")
@PageTitle("Invoice")
public class InvoiceView extends VerticalLayout {

    /** Finnish VAT. */
    private static final BigDecimal VAT = new BigDecimal("0.14");

    public InvoiceView() {
        TextField customer = new TextField("Customer");
        // renamed from "Billing e-mail"; InvoiceTest still looks for the old label
        EmailField email = new EmailField("Billing email");
        IntegerField quantity = new IntegerField("Quantity");
        BigDecimalField unitPrice = new BigDecimalField("Unit price");

        Button compute = new Button("Compute total", e -> {
            BigDecimal net = unitPrice.getValue().multiply(BigDecimal.valueOf(quantity.getValue()));
            BigDecimal total = net.add(net.multiply(VAT)).setScale(2, RoundingMode.HALF_UP);
            Notification.show("Total: " + total.toPlainString() + " €");
        });

        Button send = new Button("Send invoice", e -> {
            // stands for a mail server that is slower on the CI runner than on a laptop
            if (System.getenv("GITHUB_ACTIONS") != null) {
                Notification.show("Invoice queued: the mail server is busy");
            } else {
                Notification.show("Invoice sent to " + customer.getValue());
            }
        });

        // meant to flag the invoice as a draft; does nothing yet
        Button draft = new Button("Mark as draft");

        // icon-only buttons without an accessible name
        Button print = new Button(VaadinIcon.PRINT.create(), e -> Notification.show("Printing"));
        Button copy = new Button(VaadinIcon.COPY.create(), e -> Notification.show("Copied"));

        add(customer, email, quantity, unitPrice, new HorizontalLayout(compute, send, draft, print, copy));
    }
}
