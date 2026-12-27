package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedComboBox;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** What a user types into a combo box: a custom value, or a filter for its items (#1225). */
@UnifiedSpringBootTest
class ComboBoxTypingTest {

    // --8<-- [start:typesACustomValue]
    @Test
    @DisplayName("The user enters a city the list doesn't have")
    void typesACustomValue(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        page.find(UnifiedComboBox.class).withLabel("City").typeText("Oulu");

        assertThat(page.find(UnifiedSpan.class).withId("added")).hasText("New city Oulu");
    }
    // --8<-- [end:typesACustomValue]

    // --8<-- [start:typesAFilter]
    @Test
    @DisplayName("The user types the start of a street and picks one of those offered")
    void typesAFilter(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox street = page.find(UnifiedComboBox.class).withLabel("Street");

        street.typeFilter("Lin");
        assertThat(street).hasItems();

        street.typeFilter("Linn");
        assertThat(street).hasItems("Linnankatu", "Linnanpuisto");

        street.selectItem("Linnankatu");
        assertThat(street).hasSelectedItem("Linnankatu");
    }
    // --8<-- [end:typesAFilter]

    @Test
    @DisplayName("A filter alone chooses nothing")
    void aFilterCommitsNothing(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox city = page.find(UnifiedComboBox.class).withLabel("City");

        city.typeFilter("t");

        assertThat(city).hasItems("Turku", "Tampere").hasNoSelectedItem();
        assertEquals("Nothing added", text(page, "added"));
    }

    @Test
    @DisplayName("Text that names an item, in any case, picks that item")
    void textOfAnItemPicksIt(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox city = page.find(UnifiedComboBox.class).withLabel("City");
        UnifiedComboBox country = page.find(UnifiedComboBox.class).withLabel("Country");

        city.typeText("turku");
        assertThat(city).hasSelectedItem("Turku");
        assertEquals("Nothing added", text(page, "added"));

        country.typeText("France");
        assertThat(country).hasSelectedItem("France");
        assertThat(page.find(UnifiedSpan.class).withId("chosen")).hasText("Country France");
    }

    @Test
    @DisplayName("Text that names an item picks it from a list the server filters")
    void textOfAnItemTheServerFinds(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox street = page.find(UnifiedComboBox.class).withLabel("Street");

        street.typeText("Yliopistonkatu");

        assertThat(street).hasSelectedItem("Yliopistonkatu");
    }

    @Test
    @DisplayName("A combo box that takes a partial match picks the first one")
    void aPartialMatchIsPicked(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox region = page.find(UnifiedComboBox.class).withLabel("Region");

        region.typeText("la");

        assertThat(region).hasSelectedItem("Lapland");
    }

    @Test
    @DisplayName("Emptying the text empties the combo box")
    void emptyTextClears(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox country = page.find(UnifiedComboBox.class).withLabel("Country");
        country.selectItem("France");

        country.typeText("");

        assertThat(country).hasNoSelectedItem();
    }

    @Test
    @DisplayName("A combo box that takes its items only turns other text down, and keeps its value")
    void aComboBoxWithoutCustomValuesTurnsTextDown(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox country = page.find(UnifiedComboBox.class).withLabel("Country");
        country.selectItem("France");

        AssertionError failure = assertThrows(AssertionError.class, () -> country.typeText("Atlantis"));

        assertTrue(failure.getMessage().contains("doesn't allow custom values"), failure.getMessage());
        assertTrue(failure.getMessage().contains("“Atlantis”"), failure.getMessage());
        assertThat(country).hasSelectedItem("France").hasItems("Finland", "France", "Germany");
    }

    @Test
    @DisplayName("Nothing is typed into a read-only combo box")
    void aReadOnlyComboBoxTakesNoText(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox planet = page.find(UnifiedComboBox.class).withLabel("Planet");

        for (org.junit.jupiter.api.function.Executable typing : List.<org.junit.jupiter.api.function.Executable>of(
                () -> planet.typeText("Mars"), () -> planet.typeFilter("Mars"))) {
            Throwable failure = assertThrows(Throwable.class, typing);
            assertTrue(failure.getMessage().contains("read-only"), failure.getMessage());
        }
        assertThat(planet).hasSelectedItem("Earth");
    }

    @Test
    @DisplayName("Leaving the combo box after typing a filter commits the text before the click is heard")
    void leavingAfterAFilterCommitsIt(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        page.find(UnifiedComboBox.class).withLabel("City").typeFilter("Oulu");

        page.find(UnifiedButton.class).withText("Save").click();

        assertThat(page.find(UnifiedSpan.class).withId("saved")).hasText("Saved with: New city Oulu");
    }

    @Test
    @DisplayName("Leaving a combo box that takes its items only forgets the filter")
    void leavingAfterAFilterForgetsIt(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox country = page.find(UnifiedComboBox.class).withLabel("Country");
        country.typeFilter("Fr");
        assertThat(country).hasItems("France");

        page.find(UnifiedButton.class).withText("Save").click();

        assertThat(country).hasNoSelectedItem().hasItems("Finland", "France", "Germany");
    }

    @Test
    @DisplayName("An item the filter hides can still be picked by its name")
    void picksAnItemTheFilterHides(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox country = page.find(UnifiedComboBox.class).withLabel("Country");
        country.typeFilter("Fr");

        country.selectItem("Germany");

        assertThat(country).hasSelectedItem("Germany").hasItems("Finland", "France", "Germany");
    }

    @Test
    @DisplayName("Picking in another combo box leaves the one a filter was typed into")
    void pickingElsewhereLeavesTheFilter(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox city = page.find(UnifiedComboBox.class).withLabel("City");
        city.typeFilter("Turku");

        page.find(UnifiedComboBox.class).withLabel("Country").selectItem("France");

        assertThat(city).hasSelectedItem("Turku");
        assertThat(page.find(UnifiedSpan.class).withId("chosen")).hasText("Country France");
    }

    @Test
    @DisplayName("Clearing a combo box drops the filter typed into it")
    void clearDropsTheFilter(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox city = page.find(UnifiedComboBox.class).withLabel("City");
        city.selectItem("Paris");
        city.typeFilter("Oulu");

        city.clear();

        assertThat(city).hasNoSelectedItem().hasItems("Paris", "Turku", "Tampere");
        assertEquals("Nothing added", text(page, "added"));
    }

    @Test
    @DisplayName("Characters the combo box blocks can't be typed")
    void blockedCharactersFail(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox postcode = page.find(UnifiedComboBox.class).withLabel("Postcode");
        postcode.selectItem("20100");

        assertThrows(RuntimeException.class, () -> postcode.typeText("Oulu"));
        assertThrows(RuntimeException.class, () -> postcode.typeFilter("33x"));

        assertThat(postcode).hasSelectedItem("20100").hasItems("20100", "33100");
        assertEquals("Nothing added", text(page, "added"));
    }

    @Test
    @DisplayName("A text two items share picks the first of them")
    void aSharedLabelPicksTheFirst(UnifiedPage page) {
        page.navigate(CityPickerView.class);

        page.find(UnifiedComboBox.class).withLabel("Namesake").typeText("Springfield");

        assertThat(page.find(UnifiedSpan.class).withId("chosen")).hasText("Namesake 1");
    }

    @Test
    @DisplayName("Typing the custom value the combo box already has changes nothing")
    void theSelectedValueIsKept(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox tag = page.find(UnifiedComboBox.class).withLabel("Tag");

        tag.typeText("Blue");
        assertThat(tag).hasSelectedItem("Blue");
        tag.typeText("blue");

        assertThat(tag).hasSelectedItem("Blue");
        assertThat(page.find(UnifiedSpan.class).withId("added")).hasText("Tag 1: Blue");
    }

    @Test
    @DisplayName("A partial match is picked only from an open drop-down")
    void aPartialMatchNeedsTheDropDown(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox region = page.find(UnifiedComboBox.class).withLabel("Region without auto-open");

        assertThrows(AssertionError.class, () -> region.typeText("la"));
        region.typeText("Lapland");

        assertThat(region).hasSelectedItem("Lapland");
    }

    @Test
    @DisplayName("Enter commits the text typed, Escape drops it, and Tab leaves with it")
    void keysAfterAFilter(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox city = page.find(UnifiedComboBox.class).withLabel("City");
        UnifiedButton save = page.find(UnifiedButton.class).withText("Save");
        UnifiedSpan added = page.find(UnifiedSpan.class).withId("added");

        city.typeFilter("Kemi");
        city.element().pressKey("Escape");
        save.click();
        assertEquals("Nothing added", added.getText());

        city.typeFilter("Oulu");
        city.element().pressKey("Enter");
        assertThat(added).hasText("New city Oulu");

        city.typeFilter("Vaasa");
        page.pressKey("Tab");
        assertThat(added).hasText("New city Vaasa");

        city.typeFilter("turku");
        page.pressKey("Enter");
        assertThat(city).hasSelectedItem("Turku");
    }

    @Test
    @DisplayName("Escape on a text that names an item: the first takes its highlight off, the second drops the text")
    void escapeOnAnItem(UnifiedPage page) {
        page.navigate(CityPickerView.class);
        UnifiedComboBox country = page.find(UnifiedComboBox.class).withLabel("Country");
        UnifiedComboBox region = page.find(UnifiedComboBox.class).withLabel("Region without auto-open");
        UnifiedButton save = page.find(UnifiedButton.class).withText("Save");

        country.typeFilter("France");
        country.element().pressKey("Escape");
        country.element().pressKey("Escape");
        save.click();
        assertThat(country).hasNoSelectedItem();

        region.typeFilter("Lapland");
        region.element().pressKey("Escape");
        save.click();
        assertThat(region).hasNoSelectedItem();

        country.typeFilter("France");
        country.element().pressKey("Escape");
        country.element().pressKey("Enter");
        assertThat(country).hasNoSelectedItem();
        save.click();
        assertThat(country).hasSelectedItem("France");

        UnifiedComboBox city = page.find(UnifiedComboBox.class).withLabel("City");
        city.typeFilter("Turku");
        city.element().pressKey("Escape");
        city.element().pressKey("Enter");
        save.click();
        assertThat(city).hasNoSelectedItem();
        assertEquals("Nothing added", text(page, "added"));

        city.typeFilter("Oulu");
        page.pressKey("Shift+Tab");
        assertThat(page.find(UnifiedSpan.class).withId("added")).hasText("New city Oulu");
    }

    private static String text(UnifiedPage page, String id) {
        return page.find(UnifiedSpan.class).withId(id).getText();
    }
}
