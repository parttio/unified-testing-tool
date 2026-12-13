package com.vaadin.testing.unified.reportit;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.BaseUrl;
import com.vaadin.testing.unified.Box;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.Viewport;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedDiv;
import com.vaadin.testing.unified.component.UnifiedHeading;
import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.component.UnifiedList;
import com.vaadin.testing.unified.component.UnifiedListItem;
import com.vaadin.testing.unified.component.UnifiedNativeButton;
import com.vaadin.testing.unified.component.UnifiedSection;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.component.UnifiedVideo;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * The report's video player, opened from disk (#1083): a recording plays with its steps as chapters, the step list
 * and the video follow each other, a pick pauses it where that step starts, and its own full screen keeps the Step
 * Target, the caption and the chapters. {@code VideoTest}'s steps start at 0, 0.6 and 1.2 s; {@code SignUpTest}'s at
 * 0 and 0.6 s, the second failing.
 */
@UnifiedUITest
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
@ExtendWith(DiskReport.class)
@BaseUrl(provider = DiskReport.class)
class VideoPlayerTest {

    @Test
    @DisplayName("A recorded test plays its video from disk, with its steps as chapters")
    void playsItsVideoFromDisk(UnifiedPage page) {
        page.navigate("report.html");
        assertThat(Report.menu(page, "video")).hasTextContaining("Videos");

        page.navigate("report.html#view=video&scenario=VideoTest/plays/");
        UnifiedDiv player = player(page);
        UnifiedVideo video = loaded(page, player);
        // the player is the page's: no link to a Video Walkthrough page
        assertThat(page.find(UnifiedLink.class).where(l -> String.valueOf(l.getAttribute("href")).contains("walkthrough.html")))
                .doesNotExist();

        // picking a step seeks the video to where it starts
        step(page, "3").click();
        page.waitUntil(() -> Math.abs(video.getCurrentTime() - 1.2) < 0.05);
        assertThat(caption(player)).hasTextContaining("see text “Gone”");

        // the video's position picks the step, which shows its target on the video
        video.seek(0.8);
        assertThat(selectedStep(page)).hasTextContaining("click button “Go”");
        assertThat(page).hasUrlContaining("&step=2");
        assertThat(caption(player)).hasTextContaining("click button “Go”");
        UnifiedSpan target = Report.stepTarget(player);
        assertThat(target).isVisible().isPlacedAt(video, 0.25, 0.5, 0.5, 0.25);

        // h hides the Step Target
        page.pressKey("h");
        assertThat(target).isHidden();

        // played, it goes through the steps, holding on each, and the step list follows
        step(page, "1").click();
        hold(player, 800).click();
        play(player).click();
        assertThat(selectedStep(page)).hasTextContaining("click button “Go”");
        // it holds on the step it reached
        assertThat(player.find(UnifiedSpan.class).withClassName("hold")).isVisible();
        assertThat(selectedStep(page).withTimeout(Duration.ofSeconds(5))).hasTextContaining("see text “Gone”");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("Picking a step while the video plays pauses it there, and keeps that step")
    void pickingAStepPausesThere(UnifiedPage page) {
        page.navigate("report.html#view=video&scenario=VideoTest/plays/");
        UnifiedDiv player = player(page);
        UnifiedVideo video = loaded(page, player);
        hold(player, 0).click();

        // each step, picked while the video plays: it pauses where that step starts, not on the step before, and stays
        for (String[] at : new String[][] {{"1", "0", "open Video"}, {"2", "0.6", "click button “Go”"}, {"3", "1.2", "see text “Gone”"}}) {
            step(page, "1").click();
            play(player).click();
            page.waitUntil(() -> !video.isPaused() && video.getCurrentTime() > 0.1);
            step(page, at[0]).click();
            page.waitUntil(() -> video.isPaused() && !video.isSeeking());
            assertEquals(Double.parseDouble(at[1]), video.getCurrentTime(), 0.05, "step " + at[0]);
            // the step picked stays picked
            assertThat(selectedStep(page)).hasTextContaining(at[2]);
            assertThat(caption(player)).hasTextContaining(at[2]);
            assertThat(play(player)).hasText("Play");
            assertEquals(Double.parseDouble(at[1]), video.getCurrentTime(), 0.05, "step " + at[0] + ", still");
        }

        // a seek that lands a frame before the step picked keeps it picked: the video is still on it
        step(page, "2").click();
        video.seek(0.57);
        page.waitUntil(() -> !video.isSeeking());
        assertThat(selectedStep(page)).hasTextContaining("click button “Go”");
        // its Step Target with it
        assertThat(Report.stepTarget(player)).isVisible();

        // Play goes on from the step picked
        play(player).click();
        assertThat(selectedStep(page)).hasTextContaining("see text “Gone”");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("A chapter picked while the video plays or holds pauses it there")
    void aChapterPickedPausesThere(UnifiedPage page) {
        page.navigate("report.html#todo=2&stage=1&tab=video");
        UnifiedList chapters = page.find(UnifiedList.class).withClassName("g-chapters");
        List<UnifiedNativeButton> chapter = chapters.find(UnifiedNativeButton.class).all();
        UnifiedDiv player = player(page);
        UnifiedVideo video = loaded(page, player);
        for (int n = 0; n < chapter.size(); n++) {
            chapter.get(0).click();
            play(player).click();
            // the second step is reached and held on: a pick in the hold pauses too, and Play stays Play
            if (n == 1) {
                assertThat(player.find(UnifiedSpan.class).withClassName("hold")).isVisible();
            } else {
                page.waitUntil(() -> !video.isPaused() && video.getCurrentTime() > 0.1);
            }
            chapter.get(n).click();
            page.waitUntil(video::isPaused);
            assertEquals(n == 0 ? 0 : 0.6, video.getCurrentTime(), 0.05, "chapter " + (n + 1));
            // the chapter picked stays picked
            assertThat(chapters.find(UnifiedNativeButton.class).withAttribute("aria-pressed", "true")).hasText(chapter.get(n).getText());
            assertThat(play(player)).hasText("Play");
            assertThat(player.find(UnifiedSpan.class).withClassName("hold")).isHidden();
        }
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("The full screen is the player's, with its Step Target, caption and chapters")
    // a screen taller than the page's column is wide, as the raw test had: the full screen's video is then bigger
    @Viewport(width = 1400, height = 900)
    void theFullScreenIsThePlayers(UnifiedPage page) {
        page.navigate("report.html#todo=2&stage=1&tab=video");
        UnifiedDiv player = player(page);
        UnifiedVideo video = loaded(page, player);
        // the video's own full screen and picture in picture are hidden
        assertThat(video.withAttribute("controlslist", "nofullscreen")).exists();
        assertThat(video).hasProperty("disablePictureInPicture", true);

        Box small = video.element().getBox();

        UnifiedNativeButton fullScreen = player.find(UnifiedNativeButton.class).withClassName("fullscreen");
        assertThat(fullScreen).hasText("⛶ Full screen");
        fullScreen.click();
        // the page's full screen is the player, its chapters with it, not the video alone
        UnifiedDiv screen = fullScreenBox(page);
        assertThat(screen).isFullScreen();
        assertThat(player.withClassName("fs")).exists();
        assertThat(fullScreen.withAttribute("aria-pressed", "true")).hasText("⛶ Exit full screen");
        UnifiedList chapters = page.find(UnifiedList.class).withClassName("g-chapters");
        chapters.find(UnifiedNativeButton.class).withTextContaining("fill text field").click();
        page.waitUntil(() -> !video.isSeeking() && Math.abs(video.getCurrentTime() - 0.6) < 0.05);
        // the Step Target is in the full screen, on the video, which is bigger, and its stage has the video's shape
        assertThat(Report.stepTarget(player)).isVisible().isPlacedAt(video, 0.25, 0.5, 0.5, 0.25);
        Box big = video.element().getBox();
        assertTrue(big.width() > small.width(), big + " is bigger than " + small);
        assertEquals(16.0 / 9, big.width() / big.height(), 0.02, "no letterbox: " + big);
        assertThat(caption(player)).isVisible();
        assertThat(caption(player)).hasTextContaining("fill text field “E-mail”");

        // Space plays and pauses in it, and a chapter picked pauses there
        page.pressKey(" ");
        assertThat(play(player)).hasText("Pause");
        chapters.find(UnifiedNativeButton.class).withTextContaining("open Sign Up").click();
        page.waitUntil(() -> video.isPaused() && video.getCurrentTime() < 0.05);
        assertThat(chapters.find(UnifiedNativeButton.class).withTextContaining("open Sign Up").withAttribute("aria-pressed", "true")).exists();
        assertThat(screen).isFullScreen();
        assertThat(player.withClassName("fs")).exists();

        // a double-click on the video leaves it, as it enters it: a user's gesture, which a full screen needs
        video.doubleClick();
        assertThat(screen).isNotFullScreen();
        assertThat(player.withClassName("fs")).doesNotExist();
        assertThat(fullScreen.withAttribute("aria-pressed", "false")).hasText("⛶ Full screen");
        video.doubleClick();
        assertThat(screen).isFullScreen();
        assertThat(player.withClassName("fs")).exists();
        assertThat(fullScreen.withAttribute("aria-pressed", "true")).hasText("⛶ Exit full screen");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    @Test
    @DisplayName("Test details' player stays in full screen as it goes from step to step")
    void staysInFullScreenFromStepToStep(UnifiedPage page) {
        page.navigate("report.html#view=video&scenario=VideoTest/plays/");
        UnifiedDiv player = player(page);
        loaded(page, player);
        hold(player, 0).click();
        page.pressKey("f");
        // the player's own full screen, its chapters with it, as in the coach
        UnifiedDiv screen = fullScreenBox(page);
        assertThat(screen).isFullScreen();
        assertThat(player.withClassName("fs")).exists();
        assertThat(page.find(UnifiedList.class).withClassName("g-chapters")).isVisible();
        page.pressKey(" ");
        assertThat(selectedStep(page)).hasTextContaining("see text “Gone”");
        // a step reached keeps the full screen
        assertThat(screen).isFullScreen();
        assertThat(player.withClassName("fs")).exists();
        assertThat(caption(player)).hasTextContaining("see text “Gone”");
        page.pressKey("ArrowUp");
        assertThat(caption(player)).hasTextContaining("click button “Go”");
        assertThat(Report.stepTarget(player)).isVisible();
        assertThat(screen).isFullScreen();
        // leaving it, the step's evidence catches up with the step the video is on
        page.pressKey("f");
        assertThat(screen).isNotFullScreen();
        assertThat(page.find(UnifiedSection.class).withAccessibleName("The step’s evidence").find(UnifiedHeading.class).withLevel(2))
                .hasTextContaining("step 2 of 3");
        assertThat(page).hasNoErrors().hasNoRequestsOutside("file:");
    }

    private static UnifiedDiv player(UnifiedPage page) {
        return page.find(UnifiedDiv.class).withClassName("player");
    }

    /** What the player puts in full screen: the player with its chapters beside it. */
    private static UnifiedDiv fullScreenBox(UnifiedPage page) {
        return page.find(UnifiedDiv.class).withClassName("g-player");
    }

    /** The player's video, once the browser has read its length. */
    private static UnifiedVideo loaded(UnifiedPage page, UnifiedDiv player) {
        UnifiedVideo video = player.find(UnifiedVideo.class);
        assertThat(video).isLoaded();
        assertTrue(video.getDuration() > 1, "its length: " + video.getDuration());
        return video;
    }

    private static UnifiedDiv caption(UnifiedDiv player) {
        return player.find(UnifiedDiv.class).withClassName("caption");
    }

    private static UnifiedButton play(UnifiedDiv player) {
        return player.find(UnifiedButton.class).withClassName("play");
    }

    /** The button that sets how long the player holds on each step: 0 for none. */
    private static UnifiedNativeButton hold(UnifiedDiv player, int ms) {
        return player.find(UnifiedNativeButton.class).withAttribute("data-ms", String.valueOf(ms));
    }

    /** A step of the side's list, by its index. */
    private static UnifiedListItem step(UnifiedPage page, String index) {
        return Report.side(page).find(UnifiedListItem.class).withAttribute("role", "option").withAttribute("data-i", index);
    }

    private static UnifiedListItem selectedStep(UnifiedPage page) {
        return Report.side(page).find(UnifiedListItem.class).withAttribute("role", "option").withAttribute("aria-selected", "true");
    }
}
