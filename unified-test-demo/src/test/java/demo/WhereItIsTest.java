package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.testing.unified.Box;
import com.vaadin.testing.unified.RequiresBrowser;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedDiv;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Where a component is: before another, on every Testing Tool, and its box over another, in a browser (#1136). */
@UnifiedSpringBootTest
class WhereItIsTest {

    // --8<-- [start:isBefore]
    @Test
    @DisplayName("The ingredients come before the method")
    void theIngredientsComeFirst(UnifiedPage page) {
        page.navigate(RecipeView.class);

        assertThat(page.find(UnifiedParagraph.class).withId("ingredients"))
                .isBefore(page.find(UnifiedParagraph.class).withId("method"));
    }
    // --8<-- [end:isBefore]

    // --8<-- [start:isAt]
    @Test
    @RequiresBrowser
    @DisplayName("The label marks the pot on the photo, a quarter across and halfway down")
    void theLabelMarksThePot(UnifiedPage page) {
        page.navigate(RecipeView.class);
        UnifiedDiv photo = page.find(UnifiedDiv.class).withId("photo");

        assertThat(page.find(UnifiedSpan.class).withId("pot")).isAt(photo, 0.25, 0.5, 0.5, 0.25);

        Box box = photo.element().getBox();
        assertEquals(16.0 / 9, box.width() / box.height(), 0.01);
    }
    // --8<-- [end:isAt]
}
