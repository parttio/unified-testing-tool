package com.vaadin.testing.unified.playwright;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.microsoft.playwright.Page;
import com.vaadin.testing.unified.ViewportSize;
import com.vaadin.testing.unified.spi.AdapterContext;
import com.vaadin.testing.unified.spi.AdapterSession;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The Video Walkthrough Playwright records of a test's first window, at its Viewport (ADR 0036). */
class PlaywrightVideoTest {

    private final PlaywrightParallelRunTest.Run run = new PlaywrightParallelRunTest.Run();

    @AfterEach
    void stop() throws Exception {
        run.close();
    }

    private AdapterContext context(ViewportSize video) {
        AdapterContext base = run.context();
        return new AdapterContext() {
            @Override public Optional<String> configuration(String key) { return base.configuration(key); }
            @Override public Duration timeout() { return base.timeout(); }
            @Override public Optional<Class<?>> testClass() { return base.testClass(); }
            @Override public Optional<Method> testMethod() { return base.testMethod(); }
            @Override public <T extends AutoCloseable> T runScoped(Class<T> key, Supplier<T> create) {
                return base.runScoped(key, create);
            }
            @Override public Optional<Object> springContext() { return Optional.empty(); }
            @Override public Optional<ViewportSize> video() { return Optional.ofNullable(video); }
        };
    }

    @Test
    void theFirstWindowIsRecordedAtTheViewportAndKeptWhenTheSessionCloses(@TempDir Path dir) throws Exception {
        long opened = System.nanoTime();
        AdapterSession session = new PlaywrightAdapter().open(context(ViewportSize.of(640, 360)));
        long start;
        try {
            start = session.videoStartNanos().orElseThrow();
            Page page = session.unwrap(Page.class).orElseThrow();
            assertEquals(640, page.viewportSize().width);
            assertEquals(360, page.viewportSize().height);
            page.setContent("<button id='save'>Save</button>");
            page.waitForTimeout(300);
            session.openWindow(); // another window of the same context: recorded by Playwright, not kept

            assertTrue(session.testEnded(dir, false).isEmpty(), "the video is written when the page has closed");
            assertFalse(Files.exists(dir.resolve(AdapterSession.VIDEO_FILE)));
        } finally {
            session.close();
        }

        // the video began with the page, after the session was asked for and before it was given
        assertTrue(start >= opened - 1_000_000_000L && start <= System.nanoTime(), "start " + start);
        Path video = dir.resolve(AdapterSession.VIDEO_FILE);
        byte[] head = Arrays.copyOf(Files.readAllBytes(video), 4);
        assertArrayEquals(new byte[] { 0x1A, 0x45, (byte) 0xDF, (byte) 0xA3 }, head, "a WebM file");
        try (var files = Files.list(dir)) {
            assertEquals(1, files.count(), "only the first window's video");
        }
    }

    @Test
    void withoutAVideoAskedForNothingIsRecorded(@TempDir Path dir) throws Exception {
        AdapterSession session = new PlaywrightAdapter().open(context(null));
        try {
            assertTrue(session.videoStartNanos().isEmpty());
            session.testEnded(dir, false);
        } finally {
            session.close();
        }
        assertFalse(Files.exists(dir.resolve(AdapterSession.VIDEO_FILE)));
    }
}
