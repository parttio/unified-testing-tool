package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedNotification;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.productvideo.ProductVideo;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * A Product Video (ADR 0042): an ordinary Unified UI Test whose narration and callouts are drawn into the video
 * when it is recorded on Playwright. Elsewhere it runs as the test it is.
 *
 * <pre>
 * mvn test -Dvaadin.testing.tool=playwright -Dvaadin.testing.video=on -Dtest=ProfileProductVideoTest
 * </pre>
 */
// --8<-- [start:test]
@UnifiedSpringBootTest
class ProfileProductVideoTest {

    @Test
    @DisplayName("The user fills in their profile and saves it")
    void savesTheProfile(UnifiedPage page) {
        // the notification opens at the bottom: the caption goes to the top
        ProductVideo video = ProductVideo.of(page).captionsAt(ProductVideo.CaptionPlace.TOP)
                .saveAs(Path.of("target/product-videos/profile.webm")); // besides the evidence directory's video.webm
        video.title("Your profile", "Name and email in one place");
        page.navigate(ProfileView.class);
        video.narrate("Your profile holds your name and your email");

        // typed key by key, so the viewer can follow
        video.scene(ProductVideo.Pace.SLOW, () -> {
            page.find(UnifiedTextField.class).withLabel("Name").setValue("Alice");
            page.find(UnifiedTextField.class).withLabel("Email").setValue("alice@example.com");
        });

        UnifiedButton save = page.find(UnifiedButton.class).withText("Save");
        try (var callout = video.annotate(save, "Saves both at once")) {
            video.narrate("Save keeps your changes");
        }
        save.click();

        assertThat(page.find(UnifiedNotification.class)).hasText("Saved Alice");
        video.narrate("A notification confirms it");
        video.endNarration();
        video.outro("That's it");
    }
}
// --8<-- [end:test]
