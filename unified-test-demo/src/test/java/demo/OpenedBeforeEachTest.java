package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.flow.component.html.H2;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedComboBox;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;

/** The view a {@code @BeforeEach} opens is where the test starts: both are given the same page (#1227). */
@UnifiedSpringBootTest
class OpenedBeforeEachTest {

    // --8<-- [start:openedBeforeEach]
    @BeforeEach
    void open(UnifiedPage page) {
        page.navigate(ComboBoxAboveButtonView.class);
    }

    @Test
    @DisplayName("The user adds a bird")
    void addsABird(UnifiedPage page) {
        page.find(UnifiedComboBox.class).withLabel("Type").selectItem("bird");
        page.find(UnifiedButton.class).withText("Add Pet").click();

        assertThat(page.find(UnifiedSpan.class).withId("added")).hasText("Added a bird");
    }
    // --8<-- [end:openedBeforeEach]

    @Test
    @DisplayName("The next test starts with nothing added")
    void startsAnew(UnifiedPage page) {
        assertThat(page).isAt(ComboBoxAboveButtonView.class);
        assertThat(page.find(UnifiedSpan.class).withText("Added a bird")).doesNotExist();
    }

    @Nested
    @WithMockUser(roles = "ADMIN")
    class AsAnAdmin {

        @BeforeEach
        void openAdminArea(UnifiedPage page) {
            page.navigate(AdminView.class);
        }

        @Test
        @DisplayName("An admin starts in the admin area")
        void startsInTheAdminArea(UnifiedPage page) {
            assertThat(page).isAt(AdminView.class);
            assertThat(page.findComponent(H2.class)).isVisible();
        }
    }
}
