package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.flow.component.checkbox.Switch;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedCheckbox;
import com.vaadin.testing.unified.component.UnifiedGenericComponent;
import com.vaadin.testing.unified.component.UnifiedHeading;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedRadioButtonGroup;
import com.vaadin.testing.unified.component.UnifiedSection;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Hover and double-click on every Testing Tool (#1137): the application's listeners hear the pointer. A single click
 * is told apart from a double-click, as a browser does (#1155), and bubbles to
 * its ancestors' click listeners (#1168). Checking a checkbox, picking a radio button and turning a switch on are
 * clicks (#1178).
 */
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

    @Test
    @DisplayName("A single click on a recipe's title only hints at the double-click")
    void clicksATitleOnce(UnifiedPage page) {
        page.navigate(RecipeView.class);
        UnifiedParagraph favourite = page.find(UnifiedParagraph.class).withId("favourite");

        // Flow's click-count filters: a single click runs the single-click listener, not the double-click one
        page.find(UnifiedHeading.class).withText("Lentil soup").click();
        assertThat(favourite).hasText("Double-click to keep it as a favourite");
    }

    @Test
    @DisplayName("A single click on a tip marks it as read, and doesn't pin it")
    void clicksATipOnce(UnifiedPage page) {
        page.navigate(RecipeView.class);
        UnifiedParagraph tipState = page.find(UnifiedParagraph.class).withId("tip-state");

        page.find(UnifiedSection.class).withText("Tip: add a squeeze of lemon at the end.").click();
        assertThat(tipState).hasText("Tip read");
    }

    @Test
    @DisplayName("The user clicks the words of a step, and the step is ticked off")
    void clicksTheWordsOfAStep(UnifiedPage page) {
        page.navigate(RecipeView.class);

        // the click bubbles from the words to the step's own click listener, as in a browser (#1168)
        page.find(UnifiedSpan.class).withText("Chop the onion").click();
        assertThat(page.find(UnifiedParagraph.class).withId("step-state")).hasText("Step done");
    }

    @Test
    @DisplayName("The user saves the recipe, and the card around the button hears the click once")
    void savesTheRecipe(UnifiedPage page) {
        page.navigate(RecipeView.class);

        // a listener on the button, then one on its card, a Composite: each runs once, as in a browser (#1168)
        page.find(UnifiedButton.class).withText("Save the recipe").click();
        assertThat(page.find(UnifiedParagraph.class).withId("heard")).hasText("Heard by the button, then the card");
    }

    @Test
    @DisplayName("The user ticks lentils off the shopping list, and the list hears the click")
    void ticksAnIngredientOff(UnifiedPage page) {
        page.navigate(RecipeView.class);
        UnifiedCheckbox lentils = page.find(UnifiedCheckbox.class).withLabel("Red lentils");
        UnifiedParagraph shopping = page.find(UnifiedParagraph.class).withId("shopping");

        // a user checks a checkbox with a click: the checkbox's click listener, then the list's (#1178)
        lentils.click();
        assertThat(lentils).isChecked();
        assertThat(shopping).hasText("Heard by the checkbox, then the list");
    }

    @Test
    @DisplayName("The user picks a stock, and the list hears the click")
    void picksAStock(UnifiedPage page) {
        page.navigate(RecipeView.class);
        UnifiedRadioButtonGroup stock = page.find(UnifiedRadioButtonGroup.class).withLabel("Stock");

        // picking a radio button is a click on it, which bubbles to the group and the list (#1178)
        stock.selectItem("Vegetable");
        assertThat(stock).hasSelectedItem("Vegetable");
        assertThat(page.find(UnifiedParagraph.class).withId("shopping")).hasText("Heard by the stock, then the list");
    }

    @Test
    @DisplayName("The user switches soaking on, and the list hears the click")
    void switchesSoakingOn(UnifiedPage page) {
        page.navigate(RecipeView.class);
        UnifiedGenericComponent soak = page.findComponent(Switch.class).withLabel("Soak overnight");

        // a switch has no Wrapper of its own: its element's click toggles it and bubbles (#1178)
        soak.element().click();
        assertThat(page.find(UnifiedParagraph.class).withId("shopping"))
                .hasText("Heard by the switch, then the list");
        assertEquals(true, soak.element().getPropertyBoolean("checked"));
    }
}
