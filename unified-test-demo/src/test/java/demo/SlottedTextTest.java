package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * A child in a named slot (a button's prefix or suffix) is a child like any other: its text is part of the
 * component's text, in DOM order, and {@code withText(..)} matches the text {@code getText()} reads, on every
 * Testing Tool (#283). Flow puts the prefix after the button's own text in the DOM.
 */
@UnifiedSpringBootTest
class SlottedTextTest {

    // --8<-- [start:prefixIsPartOfTheText]
    @Test
    @DisplayName("A button's prefix is part of its text, so withText(..) needs it and withAccessibleName(..) doesn't")
    void prefixIsPartOfTheText(UnifiedPage page) {
        page.navigate(SlottedTextView.class);

        // new Button("Save") with setPrefixComponent(new Span("1."))
        UnifiedButton save = page.find(UnifiedButton.class).withAccessibleName("Save");
        assertEquals("Save1.", save.getText());
        assertThat(page.find(UnifiedButton.class).withText("Save1.")).exists();
        assertThat(page.find(UnifiedButton.class).withText("Save")).doesNotExist();
        assertThat(page.find(UnifiedButton.class).withTextContaining("Save")).exists();
    }
    // --8<-- [end:prefixIsPartOfTheText]

    @Test
    @DisplayName("withText(..) finds a button with a prefix by the text getText() reads")
    void prefixedButtonIsFoundByItsText(UnifiedPage page) {
        page.navigate(SlottedTextView.class);

        UnifiedButton save = page.find(UnifiedButton.class).withTextContaining("Save");
        assertEquals(save.getText(), page.find(UnifiedButton.class).withText(save.getText()).getText());
    }

    @Test
    @DisplayName("A button's suffix is part of its text, after the button's own")
    void suffixIsPartOfTheText(UnifiedPage page) {
        page.navigate(SlottedTextView.class);

        UnifiedButton inbox = page.find(UnifiedButton.class).withAccessibleName("Inbox");
        assertEquals("Inbox(3)", inbox.getText());
        assertThat(page.find(UnifiedButton.class).withText("Inbox(3)")).exists();
        assertThat(page.find(UnifiedButton.class).withText("Inbox")).doesNotExist();
        assertThat(page.find(UnifiedButton.class).withTextContaining("Inbox")).exists();
        assertThat(page.find(UnifiedButton.class).withTextContaining("(3)")).exists();
    }

    @Test
    @DisplayName("The Findable View suggests withText(..) with the slotted text, and that lookup finds the button")
    void findableViewSuggestsLookupsThatFindThem(UnifiedPage page) {
        page.navigate(SlottedTextView.class);

        assertEquals(List.of(
                "button “Save1.”    page.find(UnifiedButton.class).withText(\"Save1.\")",
                "button “Inbox(3)”  page.find(UnifiedButton.class).withText(\"Inbox(3)\")"),
                page.describe().lines().skip(1).toList());
        assertThat(page.find(UnifiedButton.class).withText("Save1.")).exists();
        assertThat(page.find(UnifiedButton.class).withText("Inbox(3)")).exists();
    }
}
