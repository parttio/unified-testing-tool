package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedBigDecimalField;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedEmailField;
import com.vaadin.testing.unified.component.UnifiedIntegerField;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * DRAFT, NOT FOR MERGE: one deliberate problem per kind the Unified Report shows, to try the Review Server on a real
 * CI run.
 *
 * <ol>
 * <li>Did you mean: the application renamed "Billing e-mail" to "Billing email"; two tests still use the old label
 * and fail the same way, one problem with a decision.</li>
 * <li>An application bug: the total uses 14 % VAT instead of 24 %.</li>
 * <li>CI only: sending says "queued" on GitHub Actions, "sent" anywhere else; a recheck here passes with nothing
 * changed, so it is flaky.</li>
 * <li>Proves nothing: "Mark as draft" changes nothing.</li>
 * <li>Unnamed Controls: the print and copy icon buttons have no name.</li>
 * <li>Ends without a check.</li>
 * </ol>
 */
@UnifiedSpringBootTest
class InvoiceTest {

    @Test
    @DisplayName("The user enters the billing e-mail and keeps it")
    void entersTheBillingEmail(UnifiedPage page) {
        page.navigate(InvoiceView.class);

        page.find(UnifiedEmailField.class).withLabel("Billing e-mail").setValue("billing@acme.example");

        assertThat(page.find(UnifiedEmailField.class).withLabel("Billing e-mail")).hasValue("billing@acme.example");
    }

    @Test
    @DisplayName("A new invoice starts with no billing e-mail")
    void startsWithNoBillingEmail(UnifiedPage page) {
        page.navigate(InvoiceView.class);

        assertThat(page.find(UnifiedEmailField.class).withLabel("Billing e-mail")).hasValue("");
    }

    @Test
    @DisplayName("The user orders 3 items at 10 € and sees the total with 24 % VAT")
    void computesTheTotalWithVat(UnifiedPage page) {
        page.navigate(InvoiceView.class);

        page.find(UnifiedIntegerField.class).withLabel("Quantity").setValue(3);
        page.find(UnifiedBigDecimalField.class).withLabel("Unit price").setValue(new BigDecimal("10.00"));
        page.find(UnifiedButton.class).withText("Compute total").click();

        assertThat(page.find(UnifiedNotification.class)).hasText("Total: 37.20 €");
    }

    @Test
    @DisplayName("The user sends the invoice and sees it was sent to the customer")
    void sendsTheInvoice(UnifiedPage page) {
        page.navigate(InvoiceView.class);

        page.find(UnifiedTextField.class).withLabel("Customer").setValue("Acme");
        page.find(UnifiedButton.class).withText("Send invoice").click();

        assertThat(page.find(UnifiedNotification.class)).hasText("Invoice sent to Acme");
    }

    @Test
    @DisplayName("The user marks the invoice as a draft")
    void marksAsDraft(UnifiedPage page) {
        page.navigate(InvoiceView.class);

        page.find(UnifiedTextField.class).withLabel("Customer").setValue("Acme");
        page.find(UnifiedButton.class).withText("Mark as draft").click();

        assertThat(page.find(UnifiedTextField.class).withLabel("Customer")).hasValue("Acme");
    }

    @Test
    @DisplayName("The user fills in the customer and computes the total")
    void computesWithoutChecking(UnifiedPage page) {
        page.navigate(InvoiceView.class);

        page.find(UnifiedTextField.class).withLabel("Customer").setValue("Acme");
        page.find(UnifiedIntegerField.class).withLabel("Quantity").setValue(1);
        page.find(UnifiedBigDecimalField.class).withLabel("Unit price").setValue(new BigDecimal("5.00"));
        page.find(UnifiedButton.class).withText("Compute total").click();
    }
}
