package parity;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedAccordionPanel;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedDialog;
import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.component.UnifiedMenuBar;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.component.UnifiedTabSheet;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The menus, links, dialogs, tab sheets and accordions of ADR 0031's subset, run unchanged on the Vaadin 8 copy's
 * widgets view (MenuBar, Link, Window, TabSheet, Accordion) and on its migrated twin in the demo. Labels are spans
 * that keep the class {@code v-label}.
 */
@UnifiedUITest
@ParityCheck
class WidgetsParityTest {

    @Test
    @DisplayName("The menu bar lists File, Edit and Help, and their submenus")
    void readsAMenuBar(UnifiedPage page) {
        page.navigate("parity-widgets");
        UnifiedMenuBar menu = page.find(UnifiedMenuBar.class).withItem("File");

        assertEquals(List.of("File", "Edit", "Help"), menu.getItems());
        assertEquals(List.of("New", "Export"), menu.getItems("File"));
        assertEquals(List.of("PDF", "CSV"), menu.getItems("File", "Export"));
        assertFalse(menu.isItemEnabled("Edit", "Undo"));
        assertTrue(menu.isItemEnabled("Edit", "Redo"));
    }

    @Test
    @DisplayName("The user exports a PDF through File, Export")
    void clicksANestedMenuItem(UnifiedPage page) {
        page.navigate("parity-widgets");

        page.find(UnifiedMenuBar.class).clickItem("File", "Export", "PDF");

        assertThat(page.find(UnifiedNotification.class).withText("Exported PDF")).isOpen();
    }

    @Test
    @DisplayName("The Vaadin link points at vaadin.com")
    void readsALink(UnifiedPage page) {
        page.navigate("parity-widgets");

        UnifiedLink vaadin = page.find(UnifiedLink.class).withText("Vaadin");

        assertEquals("https://vaadin.com/", vaadin.getHref());
        assertEquals("Vaadin", vaadin.getText());
    }

    @Test
    @DisplayName("The user confirms the order in the dialog")
    void actsInADialog(UnifiedPage page) {
        page.navigate("parity-widgets");
        page.find(UnifiedButton.class).withText("Open dialog").click();

        UnifiedDialog dialog = page.find(UnifiedDialog.class).withHeaderTitle("Confirm order");
        assertTrue(dialog.isOpen());
        assertEquals("Confirm order", dialog.getHeaderTitle());
        assertThat(dialog.find(UnifiedSpan.class).withClassName("v-label").withText("Place the order?")).exists();
        dialog.find(UnifiedButton.class).withText("Confirm").click();

        assertThat(page.find(UnifiedNotification.class).withText("Order confirmed")).isOpen();
        assertThat(page.find(UnifiedDialog.class)).doesNotExist();
    }

    @Test
    @DisplayName("The user closes the dialog with Escape")
    void closesADialog(UnifiedPage page) {
        page.navigate("parity-widgets");
        page.find(UnifiedButton.class).withText("Open dialog").click();

        page.find(UnifiedDialog.class).withHeaderTitle("Confirm order").close();

        assertThat(page.find(UnifiedDialog.class)).doesNotExist();
    }

    @Test
    @DisplayName("The user switches from the Profile tab to the Security tab")
    void selectsATab(UnifiedPage page) {
        page.navigate("parity-widgets");
        UnifiedTabSheet settings = page.find(UnifiedTabSheet.class).withId("settings");

        assertEquals(List.of("Profile", "Security", "Billing"), settings.getTabs());
        assertEquals("Profile", settings.getSelectedTab());

        settings.selectTab("Security");

        assertEquals("Security", settings.getSelectedTab());
        assertThat(settings.content().find(UnifiedSpan.class).withClassName("v-label")
                .withText("Security settings")).exists();
    }

    @Test
    @DisplayName("The user opens the Payment panel, which closes Shipping")
    void opensAnAccordionPanel(UnifiedPage page) {
        page.navigate("parity-widgets");
        UnifiedAccordionPanel shipping = page.find(UnifiedAccordionPanel.class).withSummaryText("Shipping");
        UnifiedAccordionPanel payment = page.find(UnifiedAccordionPanel.class).withSummaryText("Payment");

        assertTrue(shipping.isOpen());
        assertFalse(payment.isOpen());

        payment.open();

        assertTrue(payment.isOpen());
        assertFalse(shipping.isOpen());
        assertThat(payment.content().find(UnifiedSpan.class).withClassName("v-label").withText("Payment method"))
                .exists();
    }
}
