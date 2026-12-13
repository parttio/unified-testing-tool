package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.component.UnifiedNav;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** {@code UnifiedLink} is a Scope (#1134): a test looks inside a link made of parts, on every Testing Tool. */
@UnifiedSpringBootTest
class LinkPartsTest {

    // --8<-- [start:looksInsideALink]
    @Test
    @DisplayName("The People menu item counts 12")
    void readsAPartOfALink(UnifiedPage page) {
        page.navigate(LinkPartsView.class);
        UnifiedLink people = page.find(UnifiedLink.class).withHref("people");

        assertThat(people.find(UnifiedSpan.class).withClassName("count")).hasText("12");
    }
    // --8<-- [end:looksInsideALink]

    @Test
    @DisplayName("Each menu item has its own count, read inside it")
    void eachLinkHasItsOwnParts(UnifiedPage page) {
        page.navigate(LinkPartsView.class);
        UnifiedNav menu = page.find(UnifiedNav.class).withAccessibleName("Menu");

        List<String> counts = menu.find(UnifiedLink.class).all().stream()
                .map(link -> link.find(UnifiedSpan.class).withClassName("count").getText()).toList();

        assertEquals(List.of("3", "3", "12"), counts);
        assertThat(menu.find(UnifiedLink.class).withText("Profile 3").find(UnifiedSpan.class).withText("Profile"))
                .exists();
    }

    @Test
    @DisplayName("A link still follows where it goes after a test looked inside it")
    void followsALinkLookedInto(UnifiedPage page) {
        page.navigate(LinkPartsView.class);
        UnifiedLink people = page.find(UnifiedLink.class).withHref("people");
        assertThat(people.find(UnifiedSpan.class).withClassName("count")).hasText("12");

        people.click();

        assertThat(page).isAt(PeopleView.class);
    }

    @Test
    @DisplayName("The Findable View finds a count that two menu items share through its link")
    void theFindableViewLooksInsideALink(UnifiedPage page) {
        page.navigate(LinkPartsView.class);
        // the Findable View lists plain spans only once the test has looked one up
        page.find(UnifiedSpan.class).withText("12").getText();

        List<String> threes = page.describe().lines().skip(1).filter(l -> l.startsWith("span “3”"))
                .map(l -> l.replaceAll(" {2,}", "  ")).toList();

        assertEquals(List.of(
                "span “3”  not unique: 2 alike; one in link “Profile 3”: page.find(UnifiedLink.class)"
                        + ".withText(\"Profile 3\").find(UnifiedSpan.class).withText(\"3\")",
                "span “3”  not unique: 2 alike; one in link “Notes 3”: page.find(UnifiedLink.class)"
                        + ".withText(\"Notes 3\").find(UnifiedSpan.class).withText(\"3\")"), threes);
    }
}
