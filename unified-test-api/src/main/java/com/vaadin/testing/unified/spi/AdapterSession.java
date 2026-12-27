package com.vaadin.testing.unified.spi;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.RouteParameters;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.internal.RoutePaths;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * One test on one Testing Tool. The core handles laziness, waiting and retries; the session finds
 * components as they are now and acts on them.
 */
public interface AdapterSession extends AutoCloseable {

    /** The Video Walkthrough's file in the test's evidence directory (ADR 0036). */
    String VIDEO_FILE = "video.webm";

    /** The components matching the spec right now, in document order. No waiting. */
    List<UnifiedElement> find(QuerySpec spec);

    /**
     * Each query's matches, in the order given, as {@link #find} finds them: what the Findable View asks for every
     * Wrapper type at once (ADR 0027). A Testing Tool should find them in fewer walks or round trips than one per
     * query: Browserless in one walk of the component tree, a browser by first asking the page, in one script, which
     * queries can have a match at all. The default runs {@link #find} for each.
     */
    default List<List<UnifiedElement>> findEach(List<QuerySpec> specs) {
        return specs.stream().map(this::find).toList();
    }

    /**
     * What the batched view of View Diffs reads (ADR 0027, #872): the page's path as {@link #currentPath} gives it,
     * null when it can't be read, and the {@link #facts} of each query's matches, in the order given, as
     * {@link #findEach} finds them. It needs no elements, so a browser should read the path, run the lookups and
     * read the facts of every match in one round trip (#880). The default reads the path with {@link #currentPath},
     * finds the matches with {@link #findEach}, then reads the facts of each query's matches with one {@link #facts}
     * call, none for a query that finds nothing.
     */
    default ViewFacts viewFacts(List<QuerySpec> specs) {
        String path;
        try {
            path = currentPath();
        } catch (RuntimeException e) {
            path = null;
        }
        return new ViewFacts(path, findEach(specs).stream()
                .map(found -> found.isEmpty() ? List.<ElementFacts>of() : facts(found)).toList());
    }

    /**
     * The Templates in a scope right now, not entering them (spec 04, "Templates"), for failure messages and the
     * Findable View: elements with a shadow root of the application's own, not Vaadin's components or dev tools
     * ({@code vaadin-*}, {@code copilot-*}); on Browserless, the {@code LitTemplate}s. Those inside another
     * Template are not in it. {@code parent} and {@code inTemplate} are as in {@link QuerySpec}. The default finds
     * none, so that an adapter outside this repository keeps compiling.
     */
    default List<UnifiedElement> findTemplates(UnifiedElement parent, boolean inTemplate) {
        return List.of();
    }

    void navigate(Class<? extends Component> view);
    void navigate(Class<? extends Component> view, Object urlParameter);
    void navigate(Class<? extends Component> view, RouteParameters parameters);

    /**
     * The view with a query string ({@code RouteParameters.empty()} when the route has none). The default opens the
     * path the annotations give ({@link RoutePaths}), so that an adapter outside this repository keeps compiling.
     */
    default void navigate(Class<? extends Component> view, RouteParameters parameters, QueryParameters query) {
        navigate(RoutePaths.pathOf(view, parameters, query));
    }

    void navigate(String path);
    void reload();

    /**
     * The browser's Back in this window, waiting as {@link #navigate(String)} does; nothing when there is nothing to go
     * back to. The default can't, so that an adapter outside this repository keeps compiling.
     */
    default void goBack() {
        throw new UnsupportedOperationException(getClass().getSimpleName() + " can't go back in the history");
    }

    /** The browser's Forward in this window, as {@link #goBack()}. */
    default void goForward() {
        throw new UnsupportedOperationException(getClass().getSimpleName() + " can't go forward in the history");
    }

    boolean isAt(Class<? extends Component> view);
    /** Current path relative to the base URL, without leading slash or query string. */
    String currentPath();
    Optional<String> queryParameter(String name);

    /**
     * The page's whole address as the browser shows it ({@code location.href}): its scheme, host and port, path, query
     * string and fragment, also on a page outside the Base URL (#1129). The default can't read it and throws, as a
     * Testing Tool without a browser does, so that an adapter outside this repository keeps compiling.
     */
    default String currentUrl() {
        throw new UnsupportedOperationException(getClass().getSimpleName() + " can't read the page's whole URL");
    }

    /**
     * Every URL this page's browser requested since the test started, once each, in the order they were first
     * requested: its documents, scripts, styles, images, fonts and fetches, also those of the other windows of the
     * same browser, and also a request that failed (#1131). What {@code hasNoRequestsOutside(..)} checks. The default
     * can't tell and throws, as a Testing Tool without a browser does, so that an adapter outside this repository
     * keeps compiling.
     */
    default List<String> requestedUrls() {
        throw new UnsupportedOperationException(getClass().getSimpleName() + " can't tell which requests the page sent");
    }

    /**
     * The page's title as it is now: what the browser shows on the tab ({@code document.title}), or on Browserless
     * the title the UI last set ({@code @PageTitle}, {@code HasDynamicTitle}, {@code Page.setTitle(..)}). The
     * default can't read it and throws, so that an adapter outside this repository keeps compiling.
     */
    default String title() {
        throw new UnsupportedOperationException(getClass().getSimpleName() + " can't read the page's title");
    }

    /** Called between retries: lets pending server work run (Browserless: UI.access tasks and signals). */
    void sync();

    /**
     * Called after every user action, once the action has waited for its round trip: waits for what the round
     * trip set going in the page and doesn't wait for. In a browser, the address bar change of a server-side
     * navigation, which Flow makes after handling the response (spec 05, Auto-Wait). The default does nothing.
     */
    default void settle() {
    }

    /**
     * Called before every user action, with the element it acts on: a combo box the test typed a filter into
     * ({@link SelectionAccess#typeFilter}) is left, as a user's click elsewhere leaves it, unless the action is on that
     * combo box itself. It then takes the text as {@link SelectionAccess#typeText} does, or drops it (#1225). The
     * default does nothing, for a Testing Tool that types no filter.
     */
    default void leaveTypedFilter(UnifiedElement actedOn) {
    }

    void pressKey(String key);
    void screenshot(Path file);

    /**
     * Writes what a developer needs to see why a test failed (browsers: a screenshot; Browserless: the
     * component tree) into {@code directory}, with file names starting with {@code name}: the core passes the
     * test's evidence directory and {@code failure}, so a screenshot is {@code failure.png}.
     *
     * @param target the Step Target of the step that failed, as this session found it; null when the failure
     *        was no step's, or its step singled out nothing
     * @return the files written, and where the screenshot shows the Step Target
     */
    Evidence writeFailureEvidence(Path directory, String name, UnifiedElement target) throws java.io.IOException;

    /**
     * Evidence of the page right after one User Step, when {@code vaadin.testing.user-steps.snapshots} is on:
     * written into {@code directory}, with file names starting with {@code name}. Browsers: a screenshot of the
     * viewport, with the box of the step's Step Target; Browserless: the component tree, with the Step Target's
     * line marked. The default writes nothing.
     *
     * @param target the element the step acted on or checked, as this session found it; null when it singled out
     *        none
     * @return the files written, and where the screenshot shows the Step Target
     */
    default Evidence writeStepSnapshot(Path directory, String name, UnifiedElement target) throws java.io.IOException {
        return Evidence.of(List.of());
    }

    /**
     * The errors the browser's console got since this was last called, oldest first: what the page logged with
     * {@code console.error} and the exceptions no script caught. The Unified API asks after every User Step and
     * shows them under it. A Testing Tool without a browser, or that can't read the console, has none.
     */
    default List<String> consoleErrors() {
        return List.of();
    }

    /**
     * Every message the browser's console got since this or {@link #consoleErrors()} was last called, oldest first,
     * with its level: what a Replay keeps instead of the errors only (ADR 0026). The default gives the errors only;
     * a Testing Tool that can read the other messages overrides it, and {@link #leftOutOfReplay()} says when it can't.
     */
    default List<ConsoleMessage> consoleMessages() {
        return consoleErrors().stream().map(error -> new ConsoleMessage("ERROR", error)).toList();
    }

    /**
     * The kinds of evidence a Replay asks for that this session can't record, each with why, in words for the
     * Replay's report ({@code "Selenium can't record the browser's network requests"}). Empty when it records them
     * all. The default records none of them.
     */
    default java.util.Map<ReplayEvidence, String> leftOutOfReplay() {
        java.util.Map<ReplayEvidence, String> leftOut = new java.util.EnumMap<>(ReplayEvidence.class);
        for (ReplayEvidence evidence : ReplayEvidence.values()) {
            leftOut.put(evidence, getClass().getSimpleName() + " doesn't record it");
        }
        return leftOut;
    }

    /**
     * Whether this session records a trace of its own whose actions it can group by User Step
     * ({@link #stepStarted}, {@link #stepEnded}): Playwright with {@code vaadin.testing.playwright.trace} on.
     */
    default boolean tracesSteps() {
        return false;
    }

    /** A User Step or User Task starts, in its words; only called when {@link #tracesSteps()}. */
    default void stepStarted(String text) {
    }

    /** The User Step or User Task last started has ended, passed or failed. */
    default void stepEnded() {
    }

    /**
     * When the Video Walkthrough this session records began, on {@link System#nanoTime()}'s clock: the instant its
     * first frame shows (ADR 0036). Empty when it records none, as the default says. A User Step's place in the
     * video is its start less this.
     */
    default java.util.OptionalLong videoStartNanos() {
        return java.util.OptionalLong.empty();
    }

    /**
     * The Step Target's box in the video, in fractions of the viewport, read when a User Step singles it out, before
     * it acts (ADR 0036); null without one, as the default says. One round trip, never waiting.
     */
    default Highlight videoBox(UnifiedElement target) {
        return null;
    }

    /**
     * The test has ended, before {@link #close()}: keep what the session recorded for it, such as Playwright's
     * trace, in the test's evidence directory. The default keeps nothing. A Video Walkthrough is written by
     * {@link #close()} as {@value #VIDEO_FILE}, since a recording is complete only once its page has closed.
     *
     * @param failed whether the test failed
     * @return the files written
     */
    default List<Path> testEnded(Path testEvidenceDirectory, boolean failed) throws java.io.IOException {
        return List.of();
    }

    /**
     * Sets this page's Viewport exactly, and returns once the browser has applied it, without waiting for the
     * server (ADR 0011). The core calls it as soon as a page opens, before its first navigation, and for
     * {@code UnifiedPage.setViewport}. A Testing Tool that can't set an exact size throws
     * {@link UnsupportedOperationException} saying why, as the default does: the core then skips, warns or fails.
     */
    default void setViewport(com.vaadin.testing.unified.ViewportSize size) {
        throw new UnsupportedOperationException(getClass().getSimpleName() + " can't set a Viewport");
    }

    /**
     * The window size the server last heard for this page's UI, where the app tells: the test-only endpoint
     * {@code HeardViewport.PATH} of {@code @UnifiedSpringBootTest}. {@code UnifiedPage.setViewport} waits until it is
     * the new size (#760). Empty when the app doesn't serve the endpoint or the page has no Vaadin UI, as the
     * default says: the core then waits Flow's 300 ms resize debounce instead. One round trip, no waiting.
     */
    default java.util.Optional<com.vaadin.testing.unified.ViewportSize> heardViewport() {
        return java.util.Optional.empty();
    }

    /**
     * Runs the core's layout script ({@link LayoutScript#SOURCE}) in this page, unchanged, with
     * {@link LayoutScript#argument} for {@code targets} and the {@code subject}'s own element (null for none), and
     * returns the JSON string it returns (ADR 0011). One round trip, no waiting. A Testing Tool without a browser
     * throws {@link UnsupportedOperationException}, as the default does.
     */
    default String measureLayout(java.util.List<LayoutScript.Target> targets, com.vaadin.testing.unified.UnifiedElement subject) {
        throw new UnsupportedOperationException(getClass().getSimpleName() + " can't measure the layout");
    }

    // ---------------------------------------------------------------- a Replay for a person (#778)

    /**
     * Opens {@code url}, the Unified Console's page, in a second window of this session's browser, beside the test's
     * page and outside its session (no cookies shared), while a Replay holds the test. This session closes it when
     * it closes. Called on the test thread.
     *
     * @return whether that window is still open, asked on the test thread; null when the Testing Tool can't open one,
     *         as the default says (Browserless): the build prints the URL instead
     */
    default java.util.function.BooleanSupplier openSideWindow(String url) {
        return null;
    }

    /**
     * Whether a person closed the window of this session's page, or its whole browser: that ends a Replay. One
     * round trip at most, no waiting, never throwing. The default: never, as on Browserless.
     */
    default boolean windowClosed() {
        return false;
    }

    /**
     * Spotlights {@code target} on the live page as the report spotlights a Step Target (ADR 0010): everything else
     * dimmed, an accent outline with a white halo, following the element as the page scrolls. It lets every event
     * through, and {@link #clearSpotlight} takes it away before anything runs on the page again. Run with
     * {@link Spotlight#SHOW}.
     *
     * @return whether it is shown; false when the Testing Tool has no page to draw on, as the default says
     */
    default boolean spotlight(UnifiedElement target) {
        return false;
    }

    /** Takes {@link #spotlight}'s spotlight away, with {@link Spotlight#CLEAR}. The default does nothing. */
    default void clearSpotlight() {
    }

    /**
     * Whether the page's notifications close on a timer of their own, {@code duration} ms after they open, so one
     * may close while a check on it waits (#1072): that check then reads the page's view once while the notification
     * is there, for its failure's {@code Changed by}. False by default: on Browserless no timer runs, and a Testing
     * Tool whose view reads act on the page, such as Vaadin 8's tooltip reads, which move the pointer and so close a
     * humanized notification, must not read the view while such a check waits.
     */
    default boolean notificationsCloseOnATimer() {
        return false;
    }

    /**
     * While a Replay holds the test thread (#890): keeps every open notification of the page open, with
     * {@link HeldNotifications#KEEP_OPEN}, until {@link #letNotificationsClose}. Never throwing. The default does
     * nothing, as on Browserless, whose notifications have no timer of their own.
     */
    default void keepNotificationsOpen() {
    }

    /**
     * Before the held test thread acts again: gives the notifications {@link #keepNotificationsOpen} kept open their
     * duration back, with {@link HeldNotifications#LET_CLOSE}. Never throwing. The default does nothing.
     */
    default void letNotificationsClose() {
    }

    /**
     * Pick in browser (#903): lets a person pick one of {@code targets} by clicking it on the live page, with
     * {@link Pick#START}. Hovering outlines the target under the pointer, named by its label; the click never
     * reaches the application. {@link #picked} says what was picked, and {@link #stopPick} takes the layer away.
     * Called on the test thread while a Replay holds it, and returns at once.
     *
     * @param targets the components that can be picked, in the console grid's order; null for a row with none
     * @param labels what the outline names each, in the same order
     * @return whether picking started; false when the Testing Tool has no page to pick in, as the default says
     */
    default boolean startPick(List<UnifiedElement> targets, List<String> labels) {
        return false;
    }

    /**
     * Where {@link #startPick}'s pick is, with {@link Pick#STATE}: {@link Pick#PICKING}, {@link Pick#CANCELLED}
     * (Esc, or the page is gone or navigated), or the index of the target picked. One round trip, never throwing.
     */
    default int picked() {
        return Pick.CANCELLED;
    }

    /** Stops {@link #startPick}'s pick, with {@link Pick#STOP}. The default does nothing. */
    default void stopPick() {
    }

    /**
     * How many hand actions a person made in the page since this was last called, with {@link HandActions#COUNT}:
     * what a Replay taken over (#937) watches, on the test thread, while the person explores. One round trip, never
     * throwing. -1 when the Testing Tool has no page a person acts in, as the default says (Browserless).
     */
    default int handActions() {
        return -1;
    }

    /** Another window of the same user and session. This session closes it when it closes. */
    AdapterSession openWindow();

    /**
     * Starts watching for a window this session's page opens, such as by a click on a link with
     * {@code target="_blank"}, until the watch is closed (#1129). A window opened before the call isn't one. The
     * window found is of the same user and session, and this session closes it when it closes. The default can't
     * watch and throws, so that an adapter outside this repository keeps compiling.
     */
    default WindowWatch watchWindows() {
        throw new UnsupportedOperationException(getClass().getSimpleName() + " can't reach a window the page opens");
    }

    /** A window of another user, in a session of its own. This session closes it when it closes. */
    AdapterSession openAsUser(String username, String... roles);

    /**
     * A window in a new session of its own, with nobody signed in, whatever the test's user. This session closes
     * it when it closes.
     */
    AdapterSession openNewSession();

    /**
     * For failure messages only (Near Misses, several matches): what each element shows a user, in the order
     * given. Testing Tools with a round trip per read should read them all at once. The default reads each value
     * through the Unified Element and knows no ancestors.
     */
    default List<ElementFacts> facts(List<UnifiedElement> elements) {
        return elements.stream().map(ElementFacts::read).toList();
    }

    /**
     * The JavaScript calls whose answer the application still waits for and this Testing Tool never gives by itself,
     * in the order they were sent, for a failure's {@code Waiting} line (#1226): each one's script, whole, since the
     * core masks secret values in it before it shortens it. Read once, when a call fails. In a browser every call is
     * answered, so the default is empty.
     */
    default List<String> waitingJavaScript() {
        return List.of();
    }

    /** The browser, as a failure message names it ({@code chromium}), or null without one. */
    default String browserName() {
        return null;
    }

    /** The Testing Tool's own page-level object of the given type, if it has one. */
    <T> Optional<T> unwrap(Class<T> type);

    @Override
    void close();
}
