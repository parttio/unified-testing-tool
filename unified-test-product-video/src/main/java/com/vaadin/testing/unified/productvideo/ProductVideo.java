package com.vaadin.testing.unified.productvideo;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.vaadin.testing.unified.playwright.PlaywrightPace;
import com.vaadin.testing.unified.playwright.PlaywrightRecording;
import com.vaadin.testing.unified.HasEscapeHatch;
import com.vaadin.testing.unified.UnifiedPage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

/**
 * A Product Video (ADR 0042): narration and callouts drawn into the page while a Unified UI Test runs, so that
 * the recording Playwright makes of it carries them and plays on its own, as a product demo, a user-guide clip
 * or a release-notes video. It is re-recorded on every run, so it never goes stale when the UI changes.
 *
 * <pre>{@code
 * ProductVideo video = ProductVideo.of(page).saveAs(Path.of("target/videos/edit-profile.webm"));
 * video.title("Editing a profile", "What's new in 25.4");
 * page.navigate(PeopleView.class);
 * video.narrate("Open a person to edit their profile");
 * page.find(UnifiedGrid.class).row().withCellText("Name", "Alan Turing").click();
 * video.scene(Pace.SLOW, () -> page.find(UnifiedTextField.class).withLabel("Name").setValue("Alan M. Turing"));
 * try (var callout = video.annotate(page.find(UnifiedButton.class).withText("Save"), "New in 25.4")) {
 *     video.narrate("Save keeps your changes");
 * }
 * video.outro("Try it in 25.4");
 * }</pre>
 *
 * Record it on Playwright with {@code -Dvaadin.testing.video=on} and the usual test filter: the video is the
 * test's {@code video.webm} in its evidence directory.
 *
 * <p>A narration line and a callout are not User Steps and not checks: the User Steps and the run summary don't
 * show them. While the page is recorded, each holds the run long enough to read it, so the video has the pace of
 * its text; when it isn't, on Playwright without a recording or on Browserless and Selenium, nothing is drawn and
 * nothing waits, and the test runs as an ordinary test.
 *
 * <p>The overlay is one element outside {@code <body>}, in a closed shadow root that lets clicks pass, so the
 * test's lookups and clicks don't meet it. A full page load clears it, a route change in the application doesn't:
 * narrate again after a reload.
 */
public final class ProductVideo {

    /** How long a line is held: a glance, then about 240 words a minute, and never less than the minimum. */
    private static final long HOLD_BASE_MILLIS = 800;
    private static final long HOLD_PER_WORD_MILLIS = 250;
    private static final long MIN_HOLD_MILLIS = 1500;
    /**
     * How long a synthetic voice takes to say a line, measured with eSpeak NG at the voice script's 165 words a
     * minute (#1201): a digit is a word when spoken, and so is the point, comma or colon inside a number.
     */
    private static final long SPEECH_BASE_MILLIS = 400;
    private static final long SPEECH_PER_CHARACTER_MILLIS = 65;
    private static final long SPEECH_PER_DIGIT_MILLIS = 350;
    private static final long SPEECH_PER_PAUSE_MILLIS = 200;
    /** A title card is held at least this long: it has to be seen before it is read. */
    private static final long MIN_TITLE_MILLIS = 2000;

    private static final String OVERLAY = read("overlay.js");

    private final Page page;
    /** How fast the window acts, from the Playwright adapter; null for a bare Playwright page. */
    private final PlaywrightPace pace;
    /** The window's recording, from the Playwright adapter: the captions' clock; null without one. */
    private final PlaywrightRecording recording;
    /** The narration lines with their times, written as WebVTT when the page closes (#1102). */
    private final Captions lines = new Captions();
    /** Where {@link #saveAs(Path)} keeps the video too: its captions go beside each. */
    private final java.util.List<Path> savedAs = new java.util.concurrent.CopyOnWriteArrayList<>();
    /** Whether it draws whatever the page: true for the module's tests. */
    private final boolean drawing;
    private final AtomicInteger ids = new AtomicInteger();
    /** Where the caption is drawn. */
    private volatile CaptionPlace captionPlace = CaptionPlace.BOTTOM;
    /** Whether narration lines are drawn, or only held. */
    private volatile boolean captions = true;

    /** Where a Product Video draws its caption. */
    public enum CaptionPlace {
        /** At the bottom centre, the default. */
        BOTTOM,
        /** At the top centre: for an application whose notifications open at the bottom. */
        TOP
    }

    private ProductVideo(Page page, PlaywrightPace pace, PlaywrightRecording recording, boolean drawing) {
        this.page = page;
        this.pace = pace;
        this.recording = recording;
        this.drawing = drawing;
        if (recording != null && page != null) {
            // the video and its file are complete once the page has closed, after the test
            page.onClose(closed -> writeCaptions());
        }
    }

    /**
     * The Product Video of each open page, so that every {@link #of(UnifiedPage)} of a test shares its lines; a page
     * leaves it when it closes.
     */
    private static final Map<Page, ProductVideo> OF_PAGE = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * How fast a scene acts: a pause before each action (a click, a value set, a key pressed, a focus) and the time
     * between two keys typed into a text field. A text value is typed key by key only into a plain text field, an
     * email or password field or a text area; any other field is set as usual.
     */
    public record Pace(Duration beforeAction, Duration perKey) {

        /** Slow enough to follow: 0.6 s before each action, 80 ms a key, about 12 keys a second. */
        public static final Pace SLOW = new Pace(Duration.ofMillis(600), Duration.ofMillis(80));

        /** The test's own speed. */
        public static final Pace NORMAL = new Pace(Duration.ZERO, Duration.ZERO);

        public Pace {
            Objects.requireNonNull(beforeAction, "beforeAction");
            Objects.requireNonNull(perKey, "perKey");
            if (beforeAction.isNegative() || perKey.isNegative()) {
                throw new IllegalArgumentException("A pace can't be negative: " + beforeAction + ", " + perKey);
            }
        }
    }

    /**
     * The Product Video of this page, the test's first window. It draws only while Playwright records the page; on
     * another Testing Tool, or without {@code -Dvaadin.testing.video=on}, every call does nothing.
     */
    public static ProductVideo of(UnifiedPage page) {
        Objects.requireNonNull(page, "page");
        Page playwright = page.tryUnwrap(Page.class).orElse(null);
        if (playwright == null) {
            return new ProductVideo(null, null, null, false);
        }
        return OF_PAGE.computeIfAbsent(playwright, p -> {
            p.onClose(OF_PAGE::remove);
            return new ProductVideo(p, page.tryUnwrap(PlaywrightPace.class).orElse(null),
                    page.tryUnwrap(PlaywrightRecording.class).orElse(null), false);
        });
    }

    /** The Product Video of a Playwright page: it draws when the page is recorded. */
    static ProductVideo of(Page page) {
        return new ProductVideo(page, null, null, false);
    }

    /** A Product Video that draws whether or not its page is recorded, and waits as if it were: for tests. */
    static ProductVideo drawing(Page page) {
        return new ProductVideo(Objects.requireNonNull(page, "page"), null, null, true);
    }

    /** Like {@link #drawing(Page)}, with the adapter's pace: for tests. */
    static ProductVideo drawing(Page page, PlaywrightPace pace) {
        return new ProductVideo(Objects.requireNonNull(page, "page"), pace, null, true);
    }

    /** Like {@link #drawing(Page)}, with a recording's clock and file, so it writes captions: for tests. */
    static ProductVideo drawing(Page page, PlaywrightRecording recording) {
        return new ProductVideo(Objects.requireNonNull(page, "page"), null, recording, true);
    }

    /** Whether this page is recorded, so that narration and callouts are drawn and held. */
    public boolean isRecording() {
        return drawing || recorded(page);
    }

    /**
     * Whether Playwright records the page. Every page has a {@link Page#video()}; one that isn't recorded fails to
     * give its path. Connected to a remote browser, no path is given either way: that page counts as recorded.
     */
    static boolean recorded(Page page) {
        if (page == null || page.video() == null) {
            return false;
        }
        try {
            page.video().path();
            return true;
        } catch (com.microsoft.playwright.PlaywrightException e) {
            return !String.valueOf(e.getMessage()).contains("has not been started");
        }
    }

    /**
     * Shows {@code text} as the caption at the bottom of the video, in place of the one shown, and holds the run
     * long enough to read it or for a voice to say it: {@link #narrationTime(String)}. The caption stays until the
     * next line or {@link #endNarration()}.
     */
    public void narrate(String text) {
        narrate(text, narrationTime(text));
    }

    /** Like {@link #narrate(String)}, held for {@code hold} instead; {@link Duration#ZERO} to go on at once. */
    public void narrate(String text, Duration hold) {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(hold, "hold");
        if (!isRecording()) {
            return;
        }
        if (captions) {
            page.evaluate("a => (" + OVERLAY + ")().narrate(a.text, a.place)",
                    Map.of("text", text, "place", captionPlace.name()));
        }
        if (recording != null) {
            lines.start(text, recording.nowMillis()); // in the captions file, drawn or not
        }
        hold(hold);
    }

    /**
     * Draws the caption at {@code place} from now on, the line shown included once the next one is narrated.
     * {@link CaptionPlace#BOTTOM} by default.
     */
    public ProductVideo captionsAt(CaptionPlace place) {
        captionPlace = Objects.requireNonNull(place, "place");
        return this;
    }

    /**
     * Whether narration lines are drawn as captions; on by default. Off, a line is still held for its
     * narration time, so the video keeps its pace without text: to voice it over, for instance. Turning them off
     * takes the caption shown away.
     */
    public ProductVideo captions(boolean shown) {
        captions = shown;
        if (!shown) {
            endNarration();
        }
        return this;
    }

    /**
     * Covers the page with a title card saying {@code text}, holds it long enough to read, at least 2 s, then takes
     * it away. Use it as the video's intro, before the first navigation, so the video opens on it, or between two
     * scenes. The card hides the application, its caption and its callouts while it is shown. To end the video on a
     * card, use {@link #outro(String)}.
     */
    public void title(String text) {
        title(text, "");
    }

    /** Like {@link #title(String)}, with a smaller {@code subtitle} under it. */
    public void title(String text, String subtitle) {
        Objects.requireNonNull(subtitle, "subtitle");
        Duration read = readingTime(text + " " + subtitle);
        title(text, subtitle, read.toMillis() < MIN_TITLE_MILLIS ? Duration.ofMillis(MIN_TITLE_MILLIS) : read);
    }

    /** Like {@link #title(String, String)}, held for {@code hold} instead. */
    public void title(String text, String subtitle, Duration hold) {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(subtitle, "subtitle");
        Objects.requireNonNull(hold, "hold");
        if (!isRecording() || text.isBlank()) {
            return;
        }
        showTitle(text, subtitle);
        if (recording != null) {
            lines.cover(recording.nowMillis());
        }
        try {
            hold(hold);
        } finally {
            if (!page.isClosed()) {
                page.evaluate("() => (" + OVERLAY + ")().title('')");
                if (recording != null) {
                    lines.uncover(recording.nowMillis());
                }
            }
        }
    }

    /** Takes the caption away. */
    public void endNarration() {
        if (isRecording()) {
            page.evaluate("() => (" + OVERLAY + ")().narrate('', null)");
            if (recording != null) {
                lines.end(recording.nowMillis());
            }
        }
    }

    /**
     * Outlines {@code component}, a wrapper or a Unified Element, with a callout saying {@code text} above it, and
     * holds the run long enough to read it. The callout follows the component while it moves and stays until it is
     * {@linkplain Annotation#remove() removed}, or {@link #clearAnnotations()}. An empty {@code text} outlines the
     * component alone.
     */
    public Annotation annotate(HasEscapeHatch component, String text) {
        return annotate(component, text, readingTime(text));
    }

    /** Like {@link #annotate(HasEscapeHatch, String)}, held for {@code hold} instead. */
    public Annotation annotate(HasEscapeHatch component, String text, Duration hold) {
        Objects.requireNonNull(component, "component");
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(hold, "hold");
        if (!isRecording()) {
            return () -> { };
        }
        return annotate(locatorOf(component), text, hold);
    }

    /**
     * Outlines a part of {@code component} that has no component of its own, such as an item of a chart's legend,
     * with a callout like {@link #annotate(HasEscapeHatch, String)}'s. {@code part} picks it with Playwright, starting
     * from the component:
     *
     * <pre>{@code
     * video.annotate(chart, c -> c.getByText("Wind production"), "Wind, hour by hour");
     * }</pre>
     *
     * It has to find one element. It isn't called when the page isn't recorded, so the test still runs on every
     * Testing Tool.
     */
    public Annotation annotate(HasEscapeHatch component, Function<Locator, Locator> part, String text) {
        return annotate(component, part, text, readingTime(text));
    }

    /** Like {@link #annotate(HasEscapeHatch, Function, String)}, held for {@code hold} instead. */
    public Annotation annotate(HasEscapeHatch component, Function<Locator, Locator> part, String text, Duration hold) {
        Objects.requireNonNull(component, "component");
        Objects.requireNonNull(part, "part");
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(hold, "hold");
        if (!isRecording()) {
            return () -> { };
        }
        return annotate(part.apply(locatorOf(component)), text, hold);
    }

    private static Locator locatorOf(HasEscapeHatch component) {
        return component.tryUnwrap(Locator.class).orElseThrow(() -> new IllegalArgumentException(
                "A callout needs a component on the page, a wrapper or a Unified Element: got " + component));
    }

    /** A callout on what a Playwright locator finds. */
    Annotation annotate(Locator locator, String text, Duration hold) {
        if (!isRecording()) {
            return () -> { };
        }
        String id = "c" + ids.incrementAndGet();
        locator.evaluate("(element, a) => (" + OVERLAY + ")().annotate(element, a.id, a.text)",
                Map.of("id", id, "text", text));
        hold(hold);
        return () -> {
            if (!page.isClosed()) {
                page.evaluate("id => (" + OVERLAY + ")().remove(id)", id);
            }
        };
    }

    /**
     * Covers the page with a closing title card saying {@code text}, held like {@link #title(String)}, and leaves it
     * there, so the video ends on it rather than on the application while the test closes. Call it last.
     */
    public void outro(String text) {
        outro(text, "");
    }

    /** Like {@link #outro(String)}, with a smaller {@code subtitle} under it. */
    public void outro(String text, String subtitle) {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(subtitle, "subtitle");
        if (!isRecording() || text.isBlank()) {
            return;
        }
        showTitle(text, subtitle);
        if (recording != null) {
            lines.end(recording.nowMillis()); // the video ends on the card
        }
        Duration read = readingTime(text + " " + subtitle);
        hold(read.toMillis() < MIN_TITLE_MILLIS ? Duration.ofMillis(MIN_TITLE_MILLIS) : read);
    }

    private void showTitle(String text, String subtitle) {
        page.evaluate("a => (" + OVERLAY + ")().title(a.text, a.subtitle)", Map.of("text", text, "subtitle", subtitle));
    }

    /**
     * Runs {@code steps}, a scene of the test, at {@code pace}, then goes back to the pace before. Only while the
     * page is recorded: otherwise the steps run at the test's own speed. The steps stay the test's User Steps, and
     * Auto-Wait and the checks keep their speed: only the actions slow down.
     *
     * <pre>{@code
     * video.scene(Pace.SLOW, () -> {
     *     page.find(UnifiedTextField.class).withLabel("Name").setValue("Alice");
     *     page.find(UnifiedButton.class).withText("Save").click();
     * });
     * }</pre>
     */
    public void scene(Pace pace, Runnable steps) {
        Objects.requireNonNull(pace, "pace");
        Objects.requireNonNull(steps, "steps");
        if (this.pace == null || !isRecording()) {
            steps.run();
            return;
        }
        Duration before = this.pace.beforeAction();
        Duration perKey = this.pace.perKey();
        this.pace.set(pace.beforeAction(), pace.perKey());
        try {
            steps.run();
        } finally {
            this.pace.set(before, perKey);
        }
    }

    /**
     * Also keeps the video as {@code file} when the test ends, besides the test's {@code video.webm} in its evidence
     * directory: for docs or release notes that pick up the new recording on every run. A relative path is resolved
     * against the working directory, the module's directory under Maven and Gradle. Its folders are created; a file
     * already there is replaced. The video is kept whether the test passes or fails, since a failing test's video
     * ends on its failure: check the test passed before publishing it. Nothing without a recording.
     */
    public ProductVideo saveAs(Path file) {
        Objects.requireNonNull(file, "file");
        if (!isRecording()) {
            return this;
        }
        Path target = file.toAbsolutePath().normalize();
        savedAs.add(target);
        // the video is complete only once its page has closed, after the test; Playwright saves it from there
        page.onClose(closed -> save(closed, target));
        return this;
    }

    /**
     * Writes the narration lines as WebVTT beside each copy of the video: the evidence directory's
     * {@code video.vtt}, and one beside each {@link #saveAs(Path)} file. Nothing when no line was narrated.
     */
    private void writeCaptions() {
        long end = recording.nowMillis();
        java.util.List<Path> files = new java.util.ArrayList<>();
        recording.file().map(Captions::beside).ifPresent(files::add);
        savedAs.stream().map(Captions::beside).forEach(files::add);
        for (Path file : files) {
            try {
                lines.write(file, end);
            } catch (IOException | RuntimeException e) {
                System.err.println("The Product Video's captions could not be written to " + file + ": " + e);
            }
        }
        if (files.isEmpty()) {
            lines.end(end);
        }
    }

    /** The narration lines so far, with their times in the video: for tests. */
    java.util.List<Captions.Cue> cues() {
        return lines.cues();
    }

    private static void save(Page closed, Path target) {
        try {
            if (target.getParent() != null) {
                Files.createDirectories(target.getParent());
            }
            closed.video().saveAs(target);
        } catch (IOException | RuntimeException e) {
            System.err.println("The Product Video could not be kept as " + target + ": " + e);
        }
    }

    /** Takes every callout away. */
    public void clearAnnotations() {
        if (isRecording()) {
            page.evaluate("() => (" + OVERLAY + ")().clear()");
        }
    }

    /**
     * How long it takes to read a text, which holds a callout or a title card: 0.8 s and 0.25 s a word, at least
     * 1.5 s. An empty text isn't held.
     */
    public static Duration readingTime(String text) {
        String trimmed = text == null ? "" : text.strip();
        if (trimmed.isEmpty()) {
            return Duration.ZERO;
        }
        int words = trimmed.split("\\s+").length;
        return Duration.ofMillis(Math.max(MIN_HOLD_MILLIS, HOLD_BASE_MILLIS + HOLD_PER_WORD_MILLIS * words));
    }

    /**
     * How long a narration line is held: its {@link #readingTime(String)}, or the time a synthetic voice takes to
     * say it when that is longer, so that the video can be voiced over. The voice's time counts characters, digits
     * and pauses rather than words: "13.5" is one word to read and three to say.
     */
    public static Duration narrationTime(String text) {
        Duration reading = readingTime(text);
        if (reading.isZero()) {
            return reading;
        }
        Duration speech = speechTime(text.strip());
        return speech.compareTo(reading) > 0 ? speech : reading;
    }

    private static Duration speechTime(String line) {
        long millis = SPEECH_BASE_MILLIS;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (Character.isWhitespace(c)) {
                continue;
            }
            millis += Character.isDigit(c) ? SPEECH_PER_DIGIT_MILLIS : SPEECH_PER_CHARACTER_MILLIS;
            boolean last = i == line.length() - 1;
            if (".,:".indexOf(c) >= 0 && i > 0 && !last
                    && Character.isDigit(line.charAt(i - 1)) && Character.isDigit(line.charAt(i + 1))) {
                millis += SPEECH_PER_DIGIT_MILLIS; // "point", in 13.5
            } else if (".,:;!?".indexOf(c) >= 0 && (last || Character.isWhitespace(line.charAt(i + 1)))) {
                millis += SPEECH_PER_PAUSE_MILLIS;
            }
        }
        return Duration.ofMillis(millis);
    }

    private static void hold(Duration hold) {
        if (hold.isNegative() || hold.isZero()) {
            return;
        }
        try {
            Thread.sleep(hold.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** A callout shown on a component: remove it, or let try-with-resources do so. */
    @FunctionalInterface
    public interface Annotation extends AutoCloseable {

        /** Takes the callout away; nothing if it is gone already. */
        void remove();

        @Override
        default void close() {
            remove();
        }
    }

    private static String read(String name) {
        try (InputStream in = ProductVideo.class.getResourceAsStream(name)) {
            if (in == null) {
                throw new IllegalStateException("Missing " + name + " next to " + ProductVideo.class.getName());
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).strip();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
