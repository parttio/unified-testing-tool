package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedConfirmDialog;
import com.vaadin.testing.unified.component.UnifiedDialog;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * A closed dialog added to a layout stays in a browser's page, content and all; neither it nor its content is part
 * of the page a lookup sees, on every Testing Tool (#706).
 */
@UnifiedSpringBootTest
class LayoutDialogsTest {

    @Test
    @DisplayName("A page-wide lookup doesn't match the content of a closed dialog added to the layout")
    void aPageWideLookupSkipsTheContentOfAClosedDialog(UnifiedPage page) {
        page.navigate(LayoutDialogsView.class);
        UnifiedButton save = page.find(UnifiedButton.class).withText("Save");
        assertThat(save).doesNotExist();

        page.find(UnifiedButton.class).withText("Edit 1").click();
        save.click();
        assertThat(page.find(UnifiedDialog.class).withHeaderTitle("Edit 1")).isClosed();
        page.find(UnifiedButton.class).withText("Edit 2").click();
        save.click();

        assertThat(page.find(UnifiedSpan.class).withId("status")).hasText("Saved Edit 2");
        assertThat(save).doesNotExist();
    }

    @Test
    @DisplayName("A page-wide lookup doesn't match the content of a closed confirm dialog added to the layout")
    void aPageWideLookupSkipsTheContentOfAClosedConfirmDialog(UnifiedPage page) {
        page.navigate(LayoutDialogsView.class);
        UnifiedButton delete = page.find(UnifiedButton.class).withText("Delete");
        assertThat(delete).doesNotExist();

        page.find(UnifiedButton.class).withText("Delete 1").click();
        delete.click();
        assertThat(page.find(UnifiedConfirmDialog.class).withHeaderTitle("Delete 1?")).isClosed();
        page.find(UnifiedButton.class).withText("Delete 2").click();
        delete.click();

        assertThat(page.find(UnifiedSpan.class).withId("status")).hasText("Deleted item 2");
        assertThat(delete).doesNotExist();
    }

    @Test
    @DisplayName("A hidden button outside any overlay is still found")
    void aHiddenButtonOutsideAnOverlayIsStillFound(UnifiedPage page) {
        page.navigate(LayoutDialogsView.class);
        UnifiedButton hideMe = page.find(UnifiedButton.class).withText("Hide me");

        hideMe.click();

        assertThat(hideMe).isHidden();
    }
}
