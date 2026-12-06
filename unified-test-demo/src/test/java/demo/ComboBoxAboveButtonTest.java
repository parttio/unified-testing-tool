package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedComboBox;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * A click on the button right below a combo box, just after an item is picked, reaches the button on every Testing
 * Tool (#983): the pick returns once the drop-down is closed, its closing animation included.
 */
@UnifiedSpringBootTest
class ComboBoxAboveButtonTest {

    @Test
    @DisplayName("The user picks each type in turn and clicks Add Pet right after each pick")
    void clicksTheButtonBelowRightAfterEachPick(UnifiedPage page) {
        page.navigate(ComboBoxAboveButtonView.class);
        UnifiedComboBox type = page.find(UnifiedComboBox.class).withLabel("Type");
        UnifiedButton add = page.find(UnifiedButton.class).withText("Add Pet");
        UnifiedSpan added = page.find(UnifiedSpan.class).withId("added");

        // each pick leaves the drop-down closing for a short while; picking six times makes a race with it likely
        for (String item : List.of("bird", "cat", "dog", "hamster", "lizard", "snake")) {
            type.selectItem(item);
            add.click();
            assertThat(added).hasText("Added a " + item);
        }
    }
}
