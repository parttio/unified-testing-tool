package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedHeading;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Hover and double-click on every Testing Tool (#1137): the application's listeners hear the pointer. */
@UnifiedSpringBootTest
class PointerTest {

    // --8<-- [start:hover]
    @Test
    @DisplayName("The user rests the pointer on a word to read its definition, and moves on")
    void hoversAWord(UnifiedPage page) {
        page.navigate(RecipeView.class);
        UnifiedParagraph definition = page.find(UnifiedParagraph.class)
                .withText("Simmer: cook just below the boil, with small bubbles.");
        assertThat(definition).doesNotExist();

        page.find(UnifiedSpan.class).withText("simmer").hover();
        assertThat(definition).isVisible();

        // the pointer moves to another component: the word hears it leave
        page.find(UnifiedParagraph.class).withText("Serves four.").hover();
        assertThat(definition).doesNotExist();
    }
    // --8<-- [end:hover]

    // --8<-- [start:doubleClick]
    @Test
    @DisplayName("The user double-clicks a recipe's title to keep it as a favourite")
    void doubleClicksATitle(UnifiedPage page) {
        page.navigate(RecipeView.class);
        UnifiedParagraph favourite = page.find(UnifiedParagraph.class).withId("favourite");

        assertThat(favourite).hasText("Not a favourite");

        page.find(UnifiedHeading.class).withText("Lentil soup").doubleClick();
        assertThat(favourite).hasText("A favourite");
    }
    // --8<-- [end:doubleClick]
}
