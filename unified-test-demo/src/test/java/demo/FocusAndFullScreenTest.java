package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.RequiresBrowser;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Where focus is, on every Testing Tool, and what is in full screen, in a browser (#1138). */
@UnifiedSpringBootTest
class FocusAndFullScreenTest {

    // --8<-- [start:hasFocus]
    @Test
    @DisplayName("Adding a note takes the user to it, ready to type")
    void addingANoteFocusesIt(UnifiedPage page) {
        page.navigate(RecipeView.class);
        UnifiedButton addNote = page.find(UnifiedButton.class).withText("Add a note");

        addNote.focus();
        assertThat(addNote).hasFocus();

        addNote.click();
        assertThat(page.find(UnifiedTextField.class).withLabel("Note")).hasFocus();
    }
    // --8<-- [end:hasFocus]

    // --8<-- [start:isFullScreen]
    @Test
    @RequiresBrowser
    @DisplayName("Cook mode puts the method in full screen, and a double-click leaves it")
    void cookModeIsFullScreen(UnifiedPage page) {
        page.navigate(RecipeView.class);
        UnifiedParagraph method = page.find(UnifiedParagraph.class).withId("method");
        UnifiedButton cookMode = page.find(UnifiedButton.class).withText("Cook mode");
        assertThat(method).isNotFullScreen();

        cookMode.click();
        assertThat(method).isFullScreen();

        method.doubleClick();
        assertThat(method).isNotFullScreen();
    }
    // --8<-- [end:isFullScreen]
}
