package com.vaadin.testing.unified.internal.console;

import com.vaadin.testing.unified.UnifiedAssertionError;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.internal.FindableView;
import com.vaadin.testing.unified.internal.UnifiedPageImpl;
import com.vaadin.testing.unified.internal.steps.ReplayReport;
import com.vaadin.testing.unified.internal.steps.StepRecorder;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * One test's Replay (ADR 0026): runs it until the chosen User Step or Backend Step, then holds the test thread there
 * and answers the Unified Console's commands, one at a time, on that thread.
 * <ul>
 * <li>{@code step} runs the held entry and holds again before the next one; a Backend Step runs as one unit.</li>
 * <li>{@code finish} runs to the end of the innermost User Task the held entry is in.</li>
 * <li>{@code run-to <index>} runs every entry before the given one and holds before it (#904); a step inside a
 * Backend Step holds before the Backend Step, which runs as one unit.</li>
 * <li>{@code describe} answers the Findable View of the page; {@code describe rows} answers it as rows, for the
 * console page's grid (#898); {@code describe rows after <index>} answers the page as it was right after that step
 * ran in this Replay, from the view the Replay kept then, not the live page (#902).</li>
 * <li>{@code find <lookup>} runs a lookup as the Findable View prints it on the page as it is now ({@link Find}).</li>
 * <li>{@code run [code]} runs the held step, or the given code in its place: on a pass it holds before the next
 * entry, as {@code step} does, and code that differs from the step's own is recorded as <em>edited</em>
 * ({@link HeldCode}, #907).</li>
 * <li>{@code simulate [code]} runs the held step's code, or the given code, so that the page sees nothing: an
 * action's target is found and checked, an assertion is evaluated; it stays held.</li>
 * <li>{@code status} answers where it is held, with the held step's own code, and the scenario's steps:
 * which ran, which is held, which are still to come (#897).</li>
 * <li>{@code bypass}, held before a step that failed, moves past it without running it again (#908).</li>
 * <li>{@code resume} runs the rest of the test without holding; {@code end} stops it at once.</li>
 * <li>{@code end all}, in a Replay of one of the last run's failed scenarios (#782), stops it and skips the rest.</li>
 * <li>{@code take-over}, in a person's Replay with a browser, ends the test where it is held so the person can explore
 * the application by hand (ADR 0026, #937): the test runs no more steps, and only {@code describe}, {@code find},
 * {@code pick}, {@code status} and {@code end} are left. While the person explores, each time the page settles after
 * their hand actions the {@link Exploration} records a moment of evidence; hand actions keep the idle timeout off.</li>
 * </ul>
 * A step that fails once the Replay let it go keeps the Replay held before that same step, on the page as the failed
 * attempt left it (#908): it can be run again, edited or not, which takes the failed attempt's place in the
 * recorder, or bypassed; {@code finish} and {@code run-to} stop there too. {@code end}, and anything else that
 * ends the Replay there, lets the step's failure go on, so the test is reported as it was. Without a command for the
 * idle timeout, it ends as {@code end} does. The endpoint and its files exist only while the Replay can be held.
 * <p>
 * Held before a User Step, it runs the step's lookup without acting (#763): one match is spotlighted on the live
 * page, or marked in the Findable View where there is no page to draw on (Browserless); otherwise the console says
 * that the lookup finds no match or several.
 * <p>
 * While held, the page's open notifications stay open (#890): their auto-close is paused when it holds and given back,
 * a whole duration, before anything lets the test thread act again ({@link Notifications}). Other timers of the page
 * keep running.
 * <p>
 * A Replay for a person has a {@link Window} (#778): the console page opens as a second window of the replayed
 * page's browser, or the build prints its URL. Closing the browser ends the Replay; closing the console page
 * doesn't, and the build prints its URL again. An AI Agent's Replay ({@code vaadin.testing.replay.headless}) has
 * none, and serves no console page.
 */
public final class Replay implements StepRecorder.Holds {

    /** What the Replay does at the next entry. */
    private enum Mode {
        /** Runs until the target entry. */
        TO_TARGET,
        /** Holds before the next entry. */
        STEP,
        /** Holds before the next entry after the User Task {@link #finishing} ends. */
        FINISH,
        /** Holds before {@link #runToTarget}, or the first entry after it, or the Backend Step it is in. */
        RUN_TO,
        /** Runs the rest without holding. */
        RESUMED,
        /** Was told to end: unwinds the test. */
        ENDED
    }

    /**
     * What a person sees of a Replay: the replayed page's browser window, and the console page beside it. Every
     * method is called on the test thread, while the Replay is held.
     */
    public interface Window {
        /** Opens the console page as a second window of the browser; false when the Testing Tool has none. */
        boolean openConsolePage(String url);

        /** Whether the console page {@link #openConsolePage} opened is still open. */
        boolean consolePageOpen();

        /** Whether the person closed the replayed page's browser. */
        boolean browserClosed();

        /** Spotlights the held step's target on the live page, as the report does; false when it can't. */
        boolean spotlight(UnifiedElement target);

        /** Takes the spotlight away again, before anything runs on the page. */
        void clearSpotlight();

        /** Whether a person can pick a component in the replayed page (#903): not on Browserless, which has none. */
        default boolean canPick() {
            return false;
        }

        /**
         * Lets the person pick one of {@code targets} by clicking it in the replayed page; the click never reaches
         * the application. Returns at once.
         *
         * @param targets the components that can be picked, in the order of the rows; null for a row with none
         * @param labels what the outline names each, in the same order
         * @return whether picking started
         */
        default boolean startPick(List<UnifiedElement> targets, List<String> labels) {
            return false;
        }

        /**
         * Where the pick is: {@link com.vaadin.testing.unified.spi.Pick#PICKING},
         * {@link com.vaadin.testing.unified.spi.Pick#CANCELLED}, or the index of the target picked.
         */
        default int picked() {
            return com.vaadin.testing.unified.spi.Pick.CANCELLED;
        }

        /** Stops picking, before anything runs on the page. */
        default void stopPick() {
        }

        /**
         * How many hand actions (clicks, keys, typing, scrolling) the person made in the replayed page since this was
         * last asked, for a Replay taken over (#937); -1 when it can't tell, as on Browserless, which has no page.
         */
        default int handActions() {
            return -1;
        }
    }

    /**
     * What a Replay taken over records while the person explores by hand (ADR 0026, #937): the evidence it keeps on
     * recording, in moments, in the order they happened. Every method is called on the test thread, and never throws.
     */
    public interface Exploration {
        /**
         * The Replay was taken over before the entry at {@code index}: what is logged from now on is the
         * exploration's, not that of the step that ran last.
         */
        void started(String index);

        /**
         * One moment of the exploration: the page settled after {@code handActions} hand actions, or the Replay ends.
         * It gets the log lines and console messages since the last moment, and, when {@code withPage}, a screenshot
         * and what changed on the page since the last moment.
         *
         * @return whether a moment was recorded: false when nothing happened since the last one
         */
        boolean moment(int handActions, boolean withPage);
    }

    /**
     * The replayed page's notifications, whose auto-close stops while the Replay is held (#890), for a person's
     * Replay and an AI Agent's alike. Every method is called on the test thread, and never throws.
     */
    public interface Notifications {
        /** Keeps every open notification of the page open until {@link #letClose}. */
        void keepOpen();

        /** Gives the notifications {@link #keepOpen} kept open their duration back, before the test acts again. */
        void letClose();
    }

    /** How often a held Replay looks whether the person closed a window, or, taken over, made a hand action. */
    private static final Duration WATCH = Duration.ofMillis(250);
    /** How long the page stays without a hand action before a Replay taken over records a moment (#937). */
    static final Duration SETTLE = Duration.ofSeconds(1);
    /** The commands left once the Replay is taken over (#937): they only read, or end it. */
    private static final java.util.Set<String> AFTER_TAKE_OVER = java.util.Set.of("describe", "find", "status", "pick",
            "end");
    /** An index as the recorder numbers entries: {@code 4}, {@code 2.1}. */
    private static final Pattern INDEX = Pattern.compile("\\d+(\\.\\d+)*");

    /** A command from the Unified Console, answered on the test thread. */
    /** One command, from the person or the AI Agent (#905). */
    record Command(String line, CompletableFuture<String> answer, Pairing.Side from) {
        Command(String line, CompletableFuture<String> answer) {
            this(line, answer, Pairing.Side.PERSON);
        }
    }

    /** Thrown on the test thread when the Replay ends it before its end. */
    public static final class Ended extends RuntimeException implements StepRecorder.ReplayEnded {
        Ended(String message) {
            super(message, null, false, false);
        }
    }

    private final String target;
    private final String scenario;
    private final Path directory;
    private final Duration idleTimeout;
    private final PrintStream out;
    private final BlockingQueue<Command> commands = new LinkedBlockingQueue<>();
    /** The User Tasks and Backend Steps open now, innermost first. */
    private final Deque<StepRecorder.Group> open = new ArrayDeque<>();

    private UnifiedPage page;
    private Mode mode = Mode.TO_TARGET;
    private StepRecorder.Group finishing;
    /** The index {@code run-to} runs to (#904). */
    private String runToTarget;
    /** The entry the last {@code step}, {@code finish} or {@code run-to} released, and the command waiting for what it did. */
    private String released;
    private CompletableFuture<String> waiting;
    /** Whether {@code step} released it, one entry; {@code finish} runs several, and says none's changes. */
    private boolean releasedOne;
    private volatile java.util.function.Function<String, List<String>> viewChanges;
    private boolean failedSinceRelease;
    private boolean held;
    private ConsoleEndpoint endpoint;
    /** Who drives, and the conversation of both sides (#905). */
    private final Pairing pairing = new Pairing();
    /** {@code vaadin.testing.replay.driver}: who drives a person's Replay first; null, the person. */
    private String driverSetting;
    /** The steps before which the page was used by hand while held, in order (#905). */
    private final java.util.Set<String> handActionsBefore = new java.util.LinkedHashSet<>();
    /** The name of the saved conversation, in the Replay's directory. */
    public static final String CONVERSATION_JSON = "conversation.json";
    private Window window;
    /** The page's notifications, kept open while held; none on Browserless, whose notifications have no timer. */
    private Notifications notifications;
    /** Whether the console page is open, as far as the Replay knows; false: it was closed, or never opened. */
    private boolean consolePageOpen;
    private boolean spotlighted;
    private volatile boolean browserClosed;
    /** Where the Replay is held now, for the console page; null while it runs. */
    private volatile String heldWhere;
    /** What the held step's lookup found, in words; null when the held step singles out nothing. */
    private volatile String targetNote;
    /** The held step's one target, which {@code describe} marks; null otherwise. */
    private volatile UnifiedElement heldTarget;
    /** Whether this is one of the last run's failed scenarios, replayed one after another (#782). */
    private boolean oneOfSeveral;
    /** Whether {@code end all}, or the idle timeout, ended it: the remaining failed scenarios are skipped. */
    private boolean endedAll;
    /** Where it held before the entry it was set to hold before; null until it held there. */
    private ReplayReport.Held heldAtTarget;
    /** The scenario's steps, and where the Replay is among them (#897). */
    private volatile ScenarioSteps scenarioSteps = ScenarioSteps.of(null);
    /** The Testing Tool it runs on, as the console names it ({@code Playwright}); null when not known. */
    private volatile String tool;
    /** The browser it runs in ({@code chromium}); null without one, or when not known. */
    private volatile String browser;
    /** The held step's own code, as {@code run} and {@code simulate} read it; null when it can't be written so. */
    private volatile String heldCode;
    /** Whether the held entry is a Backend Step, which runs as one unit. */
    private boolean heldBackend;
    /**
     * Whether {@code run} is running code in the held step's place: its step doesn't hold, and its failure goes back
     * to {@code run}, which stays held.
     */
    private boolean runningCode;
    /** Whether that code ran, in place of the step the Replay is held before, which then doesn't run. */
    private boolean replaced;
    /** The code the last {@code run} ran in the step's place, for its answer; null when the step's own ran. */
    private String editedCode;
    /** Held before a step that failed (#908): its failure, which goes on if the Replay ends there; null otherwise. */
    private Throwable failure; // read and written on the test thread only
    /** The held step's failure in one line, for the console page; null while it has none. */
    private volatile String failureLine;
    /** Whether the failed step can be bypassed: a step that returns a value the test uses can't. */
    private volatile boolean bypassable;
    /** Whether the last command runs a step again after it failed while held, for its answer. */
    private boolean retrying;
    /** The step the last {@code bypass} moved past, for its answer; null otherwise. */
    private String bypassedStep;
    /** The held entry, in words, as the answers name it: {@code User Step 3: click button “Save”}. */
    private String heldNext;
    /** The held step's lookup, which the spotlight is aimed with again after an edit failed; null without one. */
    private Supplier<List<UnifiedElement>> heldLookup;
    /** Whether the person's window can pick a component in the replayed page (#903). */
    private volatile boolean pickable;
    /** A {@code pick} waiting for the person's click (#903): its answer; null otherwise. Test thread only. */
    private CompletableFuture<String> picking;
    /** The rows that pick picks from, in the order of its targets. Test thread only. */
    private List<FindableView.Row> pickRows = List.of();
    /** The page's rows, and their components into the list given, for a pick; null: the page can't be read so. */
    private java.util.function.Function<List<UnifiedElement>, FindableView.Rows> pickTargets = this::rowsWithElements;

    /**
     * @param target the index of the entry to hold before, {@code "3"}
     * @param scenario the test, as the output names it
     * @param directory the Replay's own directory, where {@code console.json} and {@code UnifiedConsole.java} go
     * @param idleTimeout how long a held Replay waits for a command
     * @param out where the Replay says what it does: the build's output
     */
    public Replay(String target, String scenario, Path directory, Duration idleTimeout, PrintStream out) {
        this.target = target;
        this.scenario = scenario;
        this.directory = directory;
        this.idleTimeout = idleTimeout;
        this.out = out;
    }

    /**
     * {@code vaadin.testing.replay.driver}: {@code agent} lets the AI Agent drive a person's Replay from the start,
     * while the person watches (#905); {@code person} or null, the person drives. A headless Replay's Driver is the
     * AI Agent whatever it says.
     */
    public void driver(String setting) {
        if (setting != null) {
            Pairing.Side.of(setting); // fails early on a typo
        }
        driverSetting = setting;
    }

    /** The pairing of this Replay: who drives, and what was said (#905). */
    public Pairing pairing() {
        return pairing;
    }

    /** The steps before which the page was used by hand while held, in order (#905). */
    public List<String> handActionsBefore() {
        synchronized (handActionsBefore) {
            return List.copyOf(handActionsBefore);
        }
    }

    /** A person's window: the console page and the spotlight. Without one, the Replay is an AI Agent's. */
    public void window(Window window) {
        this.window = window;
        this.pickable = window != null && window.canPick();
    }

    /** The page's notifications, which stay open while the Replay is held (#890). */
    public void notifications(Notifications notifications) {
        this.notifications = notifications;
    }

    /** What a pick picks from, in place of the page's Findable View: for tests, whose page is no real one. */
    void pickTargets(java.util.function.Function<List<UnifiedElement>, FindableView.Rows> pickTargets) {
        this.pickTargets = pickTargets;
    }

    /**
     * Makes it one of the last run's failed scenarios, replayed one after another (#782): {@code end} and
     * {@code resume} let the build go on to the next one, {@code end all} skips the rest, and so does the idle
     * timeout, since no one is there.
     */
    public void oneOfSeveral() {
        this.oneOfSeveral = true;
    }

    /** Whether {@code end all}, or the idle timeout, ended it: the remaining failed scenarios are skipped. */
    public boolean endedAll() {
        return endedAll;
    }

    /**
     * What an action changed, by its index: the lines {@code user-steps.txt} lists under it, null for an entry with
     * no View Diff ({@link StepRecorder#viewChangesSoFar}). A {@code step} answer carries them as {@code changes}.
     */
    public void viewChanges(java.util.function.Function<String, List<String>> viewChanges) {
        this.viewChanges = viewChanges;
    }

    /**
     * The original run of the scenario: its {@code user-steps.json}, which tells the steps still to come (#897).
     * Without it, the console lists only the steps run so far. Before the test runs.
     *
     * @param userSteps the original run's {@code user-steps.json}; null when it isn't on this machine
     */
    public void originalRun(String userSteps) {
        this.scenarioSteps = ScenarioSteps.of(userSteps);
    }

    /**
     * {@link #originalRun(String)}, with another run of the scenario that tells the steps after the original run's
     * failure, when that one passed (#922).
     *
     * @param otherUserSteps that run's {@code user-steps.json}; null for none
     * @param otherRun that run in words: {@code the Browserless run}, {@code the Base Run}
     */
    public void originalRun(String userSteps, String otherUserSteps, String otherRun) {
        this.scenarioSteps = ScenarioSteps.of(userSteps, otherUserSteps, otherRun);
    }

    /**
     * The Testing Tool and browser it runs on, as the console's top bar names them.
     *
     * @param tool the Testing Tool, {@code Playwright}
     * @param browser the browser, {@code chromium}; null without one
     */
    public void ranOn(String tool, String browser) {
        this.tool = tool;
        this.browser = browser;
    }

    /**
     * The page's view right after each User Step that ran in this Replay, as the recorder keeps it (#902): what
     * {@code describe rows after <index>} answers, and which steps the console page offers.
     */
    private record ViewsAfter(java.util.function.Function<String, FindableView.Rows> after,
            java.util.function.Predicate<String> has) {
    }

    /** Where the views after each step come from; null: none are kept. */
    private volatile ViewsAfter viewsAfter;

    /**
     * The views of the page after each step that ran, for {@code describe rows after <index>} (#902).
     *
     * @param after the rows of the page right after the step with this index; null when no view was kept
     * @param has whether a view was kept after the step with this index; called from any thread, holding no lock
     */
    public void viewsAfter(java.util.function.Function<String, FindableView.Rows> after,
            java.util.function.Predicate<String> has) {
        this.viewsAfter = new ViewsAfter(after, has);
    }

    /** The page {@code describe} and {@code find} answer about. */
    public void page(UnifiedPage page) {
        this.page = page;
    }

    /** What a Replay taken over records while the person explores (#937); without it, take-over records nothing. */
    public void exploration(Exploration exploration) {
        this.exploration = exploration;
    }

    // ---------------------------------------------------------------- taken over (#937)

    private Exploration exploration;
    /** The index of the entry the Replay was taken over before; null until it is. */
    private volatile String takenOverAt;
    /** Its number among the scenario's steps, as the console page shows it; 0 when not known. */
    private volatile int takenOverStep;
    /** How many moments the exploration recorded, for the console page. */
    private volatile int moments;
    /** The hand actions since the last moment; test thread only. */
    private int handActions;
    /** When the last hand action was seen; test thread only. */
    private long lastHandAction;

    /** The index of the entry it was taken over before; null when it never was. */
    public String takenOverAt() {
        return takenOverAt;
    }

    // ---------------------------------------------------------------- the recorder's hooks

    @Override
    public boolean before(String index, Supplier<String> text, boolean backend,
            Supplier<List<UnifiedElement>> lookup, Supplier<String> code) {
        if (insideBackendStep() || runningCode) {
            return false;
        }
        String said = text.get();
        StepRecorder.Group task = innermostUserTask();
        scenarioSteps.before(index, said, backend, task == null ? null : task.index(), task == null ? null : task.name());
        boolean hold = switch (mode) {
            case TO_TARGET -> index.equals(target);
            case STEP -> true;
            case FINISH -> !open.contains(finishing);
            case RUN_TO -> reaches(index, runToTarget);
            case RESUMED, ENDED -> false;
        };
        if (!hold) {
            return false;
        }
        String what = (backend ? "Backend Step " : "User Step ") + index + ": " + said;
        // before anything answers that it holds: a notification open now is still open for whoever looks (#890)
        keepNotificationsOpen();
        try {
            heldLookup = lookup;
            aimAt(lookup);
            heldBackend = backend;
            heldNext = what;
            heldCode = readable(code == null ? null : code.get());
            answerWaiting(heldAnswer(index));
            hold("before " + what, index,
                    mode == Mode.TO_TARGET ? new ReplayReport.Held(index, backend, said == null ? "" : said) : null);
            return replaced;
        } finally {
            replaced = false;
            heldCode = null;
            heldLookup = null;
            // whatever let the test thread go, it acts again: each notification closes its whole duration from now
            letNotificationsClose();
        }
    }

    /**
     * The answer of a command that let the test thread go, once it holds before {@code index}: what that command
     * ran, and where it holds; after a failure, the failure and {@code held: true}, since the Replay goes on.
     */
    private Json heldAnswer(String index) {
        Json answer = ranAnswer();
        if (failure != null) {
            answer.with("failure", failureLine);
        }
        answer.with("heldBefore", index);
        if (failure != null) {
            answer.with("held", true);
        }
        answer.with("next", heldNext);
        if (heldCode != null) {
            answer.with("code", heldCode);
        }
        if (targetNote != null) {
            answer.with("target", targetNote);
        }
        return answer;
    }

    /** The code as {@code run} and {@code simulate} read it, spaced the same way always; null when they can't. */
    private static String readable(String code) {
        if (code == null) {
            return null;
        }
        try {
            return LookupParser.parseCode(code).toString();
        } catch (LookupParser.Unreadable e) {
            return null;
        }
    }

    @Override
    public void groupStarted(StepRecorder.Group group) {
        open.push(group);
    }

    @Override
    public void groupEnded(StepRecorder.Group group) {
        open.remove(group);
    }

    @Override
    public StepRecorder.AfterFailure failed(String index, Throwable error, boolean bypassable) {
        if (runningCode) {
            // code run in the held step's place: runCode stays held before it
            return StepRecorder.AfterFailure.FAILS_TO_THE_REPLAY;
        }
        if (insideBackendStep() || mode == Mode.ENDED) {
            return StepRecorder.AfterFailure.FAILS;
        }
        scenarioSteps.failed(index);
        failedSinceRelease = true;
        if (mode == Mode.TO_TARGET || mode == Mode.RESUMED) {
            return StepRecorder.AfterFailure.FAILS;
        }
        // held before it again (#908): the page as the failure left it; finish stops here too
        heldFailure(error, bypassable);
        mode = Mode.STEP;
        return StepRecorder.AfterFailure.HELD_BEFORE_IT;
    }

    private void heldFailure(Throwable error, boolean canBypass) {
        failure = error;
        // before the line: the console's status reads the line, then whether it can be bypassed
        bypassable = canBypass;
        failureLine = firstLine(error);
    }

    /**
     * The test has ended, passed or failed: answers a command still waiting, says so, and closes the endpoint.
     *
     * @param status {@code passed}, {@code failed} or {@code aborted}
     */
    public void testEnded(String status) {
        if (mode == Mode.TO_TARGET) {
            out.println("Replay of " + scenario + ": the test " + status + " before reaching step " + target
                    + "; nothing was held");
        } else if (mode != Mode.ENDED) {
            out.println("Replay of " + scenario + " ended: the test " + status);
        }
        answerWaiting(ranAnswer().with("ended", status));
        CompletableFuture<String> pending;
        while ((pending = pollPending()) != null) {
            pending.complete(Json.object().with("ended", status).toString());
        }
        close();
    }

    /** Closes the endpoint and deletes its files; nothing waits any more. */
    public void close() {
        if (endpoint != null) {
            endpoint.close();
            endpoint = null;
        }
    }

    private CompletableFuture<String> pollPending() {
        Command c = commands.poll();
        return c == null ? null : c.answer();
    }

    private boolean insideBackendStep() {
        return open.stream().anyMatch(StepRecorder.Group::backend);
    }

    // ---------------------------------------------------------------- holding

    /**
     * Holds the test thread, answering commands, until one lets it go.
     *
     * @param target the entry it was set to hold before, the first time it holds there; null otherwise
     */
    private void hold(String where, String heldBefore, ReplayReport.Held target) {
        try {
            ensureEndpoint();
        } catch (IOException e) {
            out.println("Replay of " + scenario + " can't hold: the Unified Console could not start (" + e
                    + "); the test runs on");
            mode = Mode.RESUMED;
            return;
        }
        if (target != null) {
            heldAtTarget = target;
        }
        // the steps first: a status read in between says where it is held only once its step is held too
        scenarioSteps.held(heldBefore);
        heldWhere = where;
        announce();
        // held once it has said where, and how to send commands
        held = true;
        // hand actions count from here: what happened while the test ran was the test's (#905)
        handActionsNow();
        try {
            long idleSince = System.nanoTime();
            while (true) {
                Command command;
                long idle = idleTimeout.toNanos() - (System.nanoTime() - idleSince);
                try {
                    command = idle <= 0 ? null
                            : commands.poll(window == null ? idle : Math.min(idle, WATCH.toNanos()), TimeUnit.NANOSECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    end("the test thread was interrupted");
                    return;
                }
                if (command != null) {
                    idleSince = System.nanoTime();
                    checkHandActions(heldBefore);
                    if (run(command, heldBefore)) {
                        return;
                    }
                    continue;
                }
                if (takenOverAt != null && explore()) {
                    // a hand action is activity: the person is there (#937)
                    idleSince = System.nanoTime();
                }
                if (System.nanoTime() - idleSince >= idleTimeout.toNanos()) {
                    // no one is there: the next failed scenarios would wait as long
                    endedAll = oneOfSeveral;
                    end("no command " + (takenOverAt != null ? "or hand action " : "") + "for " + minutes(idleTimeout)
                            + (oneOfSeveral ? "; the remaining failed scenarios are skipped" : ""));
                    return;
                } else if (watchWindows()) {
                    browserClosed = true;
                    end("the browser was closed");
                    return;
                } else if (picking != null) {
                    pollPick();
                }
            }
        } finally {
            stopPicking();
            held = false;
            heldWhere = null;
            scenarioSteps.held(null);
            clearSpotlight();
        }
    }

    /** Held: the page's open notifications stay open, however long it stays held (#890). */
    private void keepNotificationsOpen() {
        tellNotifications(Notifications::keepOpen);
    }

    /** Before the test thread acts again: each notification kept open closes its whole duration from now. */
    private void letNotificationsClose() {
        tellNotifications(Notifications::letClose);
    }

    private void tellNotifications(java.util.function.Consumer<Notifications> what) {
        if (notifications != null) {
            try {
                what.accept(notifications);
            } catch (RuntimeException e) {
                // an adapter outside this repository may throw: the Replay goes on
            }
        }
    }

    /** Says in the build's output where the Replay is held, and how to send commands. */
    private void announce() {
        out.println("Replay held " + heldWhere + (failure == null ? "" : ", which failed: " + failureLine));
        if (targetNote != null) {
            out.println("  " + (heldTarget == null ? targetNote : "The held step's target is " + targetNote));
        }
        if (heldCode != null) {
            out.println("  The held step's code: " + heldCode);
        }
        if (failure != null) {
            out.println("  The Replay is still held: run the step again (step, run ['<code>']), bypass it, or end");
        }
        out.println("  Send commands: java " + endpoint.consoleFile() + " <command>   (step, run ['<code>'], simulate "
                + "['<code>'], bypass, finish, run-to <index>, describe, find '<lookup>', status, resume, end"
                + (oneOfSeveral ? ", end all)" : ")"));
        if (window != null) {
            out.println("  Console page: " + endpoint.pageUrl() + (consolePageOpen ? "" : "   (open it in a browser)"));
        }
        out.flush();
    }

    /**
     * Looks at the person's windows while held: true when the browser was closed. A console page that was closed
     * leaves the Replay held, and the build prints its URL again.
     */
    private boolean watchWindows() {
        if (window == null) {
            return false;
        }
        try {
            if (window.browserClosed()) {
                return true;
            }
            if (consolePageOpen && !window.consolePageOpen()) {
                consolePageOpen = false;
                out.println("  The console page was closed; the Replay is still held. Reopen it: " + endpoint.pageUrl());
                out.flush();
            }
        } catch (RuntimeException e) {
            // a window that can't be asked is left alone: the idle timeout still ends the Replay
        }
        return false;
    }

    /** Runs the held step's lookup, without acting: spotlights its one match, or says what it found. */
    private void aimAt(Supplier<List<UnifiedElement>> lookup) {
        heldTarget = null;
        targetNote = null;
        if (lookup == null) {
            return;
        }
        List<UnifiedElement> found;
        try {
            found = lookup.get();
        } catch (RuntimeException e) {
            targetNote = "held step's lookup can't be run: " + firstLine(e);
            return;
        }
        if (found.size() != 1) {
            targetNote = found.isEmpty() ? "held step's lookup finds no match"
                    : "held step's lookup finds " + found.size() + " matches";
            return;
        }
        heldTarget = found.get(0);
        if (window != null) {
            try {
                spotlighted = window.spotlight(heldTarget);
            } catch (RuntimeException e) {
                spotlighted = false;
            }
        }
        targetNote = spotlighted ? "spotlighted on the page" : "marked in the Findable View (describe)";
    }

    private void clearSpotlight() {
        if (spotlighted) {
            spotlighted = false;
            try {
                window.clearSpotlight();
            } catch (RuntimeException e) {
                // the page is gone, or changed: nothing to take away
            }
        }
    }

    /**
     * Where the Replay is held, for the console page and the {@code status} command: {@code {"held": "before User
     * Step 3: …", "failure": …, "code": …, "target": …}}, what it runs on ({@code tool}, {@code browser}), and the scenario's steps
     * ({@link ScenarioSteps#json()}, #897): one row per User Step and Backend Step, with its User Task and its state,
     * and the original run's failure on the row it failed at.
     */
    String status() {
        String where = heldWhere;
        Json status = Json.object().with("held", where == null ? false : where);
        // pairing (#905), for the console page: the AI Agent drives, and how much was said, which the page reads when
        // it grows; neither while the person is alone
        if (pairing.withPerson() && pairing.driver() == Pairing.Side.AGENT) {
            status.with("driver", "agent");
        }
        if (pairing.withPerson() && pairing.size() > 0) {
            status.with("said", pairing.size());
        }
        String takenOver = takenOverAt;
        if (where != null && takenOver != null) {
            // taken over (#937): nothing is held to run, edit or bypass
            status.with("takenOver", takenOver).with("explored", moments);
            if (takenOverStep > 0) {
                status.with("takenOverStep", takenOverStep);
            }
            if (pickable) {
                status.with("pick", true);
            }
        } else if (where != null) {
            List<String> hands = handActionsBefore();
            if (!hands.isEmpty()) {
                status.with("handActions", hands);
            }
            if (noTakeOver() == null) {
                // the console page shows Take over only where a person can explore in a browser (#937)
                status.with("takeOver", true);
            }
            String failed = failureLine;
            if (failed != null) {
                // the console page shows Bypass only after a failure, and only when the step can be bypassed (#900)
                status.with("failure", failed).with("bypassable", bypassable);
            }
            String code = heldCode;
            if (code != null) {
                status.with("code", code);
            }
            String note = targetNote;
            if (note != null) {
                status.with("target", note);
            }
            if (oneOfSeveral) {
                status.with("endAll", true);
            }
            if (pickable) {
                // the console page shows Pick in browser only where there is a browser to pick in (#903)
                status.with("pick", true);
            }
        }
        if (tool != null) {
            status.with("tool", tool);
        }
        if (browser != null) {
            status.with("browser", browser);
        }
        // the Unified Report the Replay writes once the test has ended, where the live mode points when it ends (#1036)
        status.with("report", directory.resolve(com.vaadin.testing.unified.internal.report.UnifiedReport.FILE)
                .toAbsolutePath().normalize().toString());
        ViewsAfter views = viewsAfter;
        return status.withAll(views == null ? scenarioSteps.json() : scenarioSteps.json(views.has())).toString();
    }

    /** Runs one command while held; true when it lets the test thread go. */
    private boolean run(Command command, String heldBefore) {
        String[] words = command.line().strip().split("\\s+", 2);
        String verb = words[0].toLowerCase(Locale.ROOT);
        if (takenOverAt != null && !AFTER_TAKE_OVER.contains(verb)) {
            command.answer().complete(Json.object().with("error", "the Replay was taken over at step " + takenOverAt
                    + ": the test runs no more steps; describe, find, pick, status and end are left").toString());
            return false;
        }
        String refusal = pairing.refusal(command.from(), verb);
        if (refusal != null) {
            // one Driver at a time; only the person changes it (#905)
            command.answer().complete(Json.object().with("error", refusal).with("driver", pairing.driver().word())
                    .toString());
            return false;
        }
        if (picking != null && !READS_ONLY.contains(verb)) {
            // nothing runs on the page while the person picks in it
            stopPicking();
        }
        switch (verb) {
            case "describe" -> {
                command.answer().complete(describeCommand(words.length > 1 ? words[1].strip() : ""));
                return false;
            }
            case "step" -> {
                release(command, Mode.STEP, heldBefore);
                return true;
            }
            case "finish" -> {
                StepRecorder.Group task = innermostUserTask();
                if (task == null) {
                    command.answer().complete(Json.object()
                            .with("error", "the held step is in no User Task; use step or resume").toString());
                    return false;
                }
                finishing = task;
                release(command, Mode.FINISH, heldBefore);
                return true;
            }
            case "run-to" -> {
                return runTo(command, words.length > 1 ? words[1].strip() : "", heldBefore);
            }
            case "resume" -> {
                mode = Mode.RESUMED;
                clearFailure();
                command.answer().complete(Json.object().with("resumed", true).toString());
                out.println("Replay of " + scenario + " resumed: the test runs to its end");
                return true;
            }
            case "end" -> {
                boolean all = words.length > 1 && words[1].strip().equalsIgnoreCase("all");
                if (words.length > 1 && !all) {
                    command.answer().complete(Json.object().with("error", "unknown command “" + command.line().strip()
                            + "”; end ends the Replay" + (oneOfSeveral ? ", end all also skips the remaining failed scenarios" : "")).toString());
                    return false;
                }
                Json answer = Json.object().with("ended", true);
                if (all) {
                    endedAll = true;
                    answer.with("endedAll", true);
                }
                command.answer().complete(answer.toString());
                end(all ? "ended by the end all command" + (oneOfSeveral ? ": the remaining failed scenarios are skipped" : "")
                        : "ended by the end command");
                return true;
            }
            case "bypass" -> {
                return bypass(command, heldBefore);
            }
            case "find" -> {
                command.answer().complete(HeldCode.find(page, words.length > 1 ? words[1] : ""));
                return false;
            }
            case "status" -> {
                command.answer().complete(status());
                return false;
            }
            case "simulate" -> {
                command.answer().complete(simulate(words.length > 1 ? words[1].strip() : "", heldBefore));
                return false;
            }
            case "run" -> {
                return runCode(command, words.length > 1 ? words[1].strip() : "", heldBefore);
            }
            case "pick" -> {
                pick(command, words.length > 1 ? words[1].strip() : "");
                return false;
            }
            case "take-over" -> {
                takeOver(command, heldBefore);
                return false;
            }
            default -> {
                command.answer().complete(Json.object().with("error", "unknown command “" + command.line().strip()
                        + "”; the commands are step, run, simulate, bypass, finish, run-to, describe, find, status, pick, "
                        + "take-over, resume and end")
                        .toString());
                return false;
            }
        }
    }

    /**
     * {@code run-to <index>} (#904): lets every entry before the given one run, then holds before it; a failure stops
     * it held before the step that failed, as {@code finish}. Only forward: an entry that ran, or the held one, is
     * refused, since going back is a new Replay. True when it lets the test thread go.
     */
    private boolean runTo(Command command, String typed, String heldBefore) {
        String refused = null;
        // 07 is step 7, as the recorder numbers it
        String given = INDEX.matcher(typed).matches() ? normalised(typed) : typed;
        String last = scenarioSteps.lastIndex();
        if (given.isEmpty()) {
            refused = "run-to takes the index of a step still to come, such as run-to 4";
        } else if (!INDEX.matcher(given).matches()) {
            refused = "“" + given + "” is no step index: run-to takes one, such as run-to 4 or run-to 2.1";
        } else if (given.equals(heldBefore)) {
            refused = "the Replay is held before step " + given + ": step runs it";
        } else if (given.startsWith(heldBefore + ".")) {
            refused = "step " + given + " is inside Backend Step " + heldBefore + ", which runs as one unit: step runs it";
        } else if (ScenarioSteps.compareIndexes(given, heldBefore) < 0) {
            refused = "step " + given + " has run: run-to only goes forward; going back to it is a new Replay "
                    + "(-Dvaadin.testing.replay.step=" + given + ")";
        } else if (last != null && ScenarioSteps.compareIndexes(given, last) > 0 && !last.startsWith(given + ".")
                && !given.startsWith(last + ".")) {
            refused = "there is no step " + given + ": the last one is " + last + "; resume runs the rest";
        }
        if (refused != null) {
            command.answer().complete(Json.object().with("error", refused).toString());
            return false;
        }
        runToTarget = given;
        release(command, Mode.RUN_TO, heldBefore);
        return true;
    }

    /** {@code 07.1} as {@code 7.1}; an index too long to be a number is left as it is. */
    private static String normalised(String index) {
        try {
            return Stream.of(index.split("\\.")).map(part -> String.valueOf(Long.parseLong(part)))
                    .collect(Collectors.joining("."));
        } catch (NumberFormatException e) {
            return index;
        }
    }

    /**
     * Whether {@code run-to target} holds before {@code index}: it is the target, comes after it (the target was
     * not reached, such as a User Task's index), or is the Backend Step the target is in.
     */
    private static boolean reaches(String index, String target) {
        return ScenarioSteps.compareIndexes(index, target) >= 0 || target.startsWith(index + ".");
    }

    /** The commands that only read: a pick goes on while they answer (#903). */
    private static final java.util.Set<String> READS_ONLY = java.util.Set.of("describe", "find", "status", "pick");

    /**
     * {@code pick}: lets the person pick a component in the replayed page (#903), and answers once they have, with
     * its row as {@code describe rows} has it: {@code {"picked": {"kind": …, "lookup": …, …}, "row": 3}}; or
     * {@code {"pick": "cancelled"}} on Esc, {@code pick cancel}, or any command that acts. Other commands are
     * answered meanwhile. A second {@code pick} starts over. {@code pick cancel} stops it.
     */
    private void pick(Command command, String argument) {
        if (argument.equalsIgnoreCase("cancel")) {
            boolean was = picking != null;
            stopPicking();
            command.answer().complete(Json.object().with("pick", was ? "cancelled" : "nothing to cancel").toString());
            return;
        }
        if (!argument.isEmpty()) {
            command.answer().complete(Json.object().with("error", "unknown command “" + command.line().strip()
                    + "”; pick picks a component in the browser, pick cancel stops it").toString());
            return;
        }
        if (!pickable) {
            command.answer().complete(Json.object().with("error", window == null
                    ? "pick needs a person's window: this Replay has none (vaadin.testing.replay.headless)"
                    : "pick needs a browser to pick in: Browserless has none; use the Page now grid").toString());
            return;
        }
        stopPicking();
        List<UnifiedElement> elements = new java.util.ArrayList<>();
        FindableView.Rows rows;
        try {
            rows = pickTargets.apply(elements);
        } catch (RuntimeException e) {
            command.answer().complete(Json.object().with("error", "the page could not be described: " + e).toString());
            return;
        }
        if (rows == null || elements.size() != rows.rows().size()) {
            command.answer().complete(Json.object().with("error", "this page can't be picked in").toString());
            return;
        }
        List<String> labels = rows.rows().stream()
                .map(r -> r.kind() + (r.name() == null || r.name().isEmpty() ? "" : " “" + r.name() + "”")).toList();
        boolean started;
        try {
            started = window.startPick(elements, labels);
        } catch (RuntimeException e) {
            started = false;
        }
        if (!started) {
            command.answer().complete(Json.object().with("error", "the page can't be picked in now").toString());
            return;
        }
        picking = command.answer();
        pickRows = rows.rows();
        out.println("  Pick in browser: click a component in the replayed page, or press Esc there");
        out.flush();
    }

    /** Answers the pick once the person picked, or cancelled in the page. */
    private void pollPick() {
        int state;
        try {
            state = window.picked();
        } catch (RuntimeException e) {
            state = com.vaadin.testing.unified.spi.Pick.CANCELLED;
        }
        if (state == com.vaadin.testing.unified.spi.Pick.PICKING) {
            return;
        }
        List<FindableView.Row> rows = pickRows;
        if (state >= 0 && state < rows.size()) {
            FindableView.Row r = rows.get(state);
            stopPicking(Json.object().with("picked", rowJson(r)).with("row", state));
        } else {
            stopPicking();
        }
    }

    /** Stops a pick going on, if any, and answers it cancelled; the page is left as it was before it. */
    private void stopPicking() {
        stopPicking(Json.object().with("pick", "cancelled"));
    }

    /** Stops a pick going on, if any, and answers it so. */
    private void stopPicking(Json answer) {
        CompletableFuture<String> waiting = picking;
        if (waiting == null) {
            return;
        }
        picking = null;
        pickRows = List.of();
        try {
            window.stopPick();
        } catch (RuntimeException e) {
            // the page is gone, or changed: nothing left to take away
        }
        // the click that picked is not a hand action: the layer took it (#903, #905)
        handActionsNow();
        waiting.complete(answer.toString());
    }

    /** Why {@code take-over} isn't offered here; null when it is. */
    private String noTakeOver() {
        if (window == null) {
            return "take-over needs a person's window: this Replay has none (vaadin.testing.replay.headless)";
        }
        if (!pickable) {
            return "take-over needs a browser to explore in: Browserless has none";
        }
        if (oneOfSeveral) {
            return "take-over isn't offered while replaying the last run's failed scenarios: end goes on to the next one";
        }
        return null;
    }

    /**
     * {@code take-over} (#937): the test runs no more steps, and the person explores the application by hand in its
     * browser, while the Replay records evidence; {@code end} ends it. It stays on the test thread, held, so the
     * application and its browser stay as they are.
     */
    private void takeOver(Command command, String heldBefore) {
        String refused = takenOverAt != null ? "the Replay was taken over at step " + takenOverAt + " already"
                : noTakeOver();
        if (refused != null) {
            command.answer().complete(Json.object().with("error", refused).toString());
            return;
        }
        stopPicking();
        clearSpotlight();
        // the page is the person's: its notifications close as they would (#890)
        letNotificationsClose();
        clearFailure();
        heldCode = null;
        heldTarget = null;
        targetNote = null;
        takenOverStep = scenarioSteps.heldStep();
        scenarioSteps.takenOver(heldBefore);
        try {
            // the count starts now: what the console's own window did before isn't the person's exploring
            window.handActions();
        } catch (RuntimeException e) {
            // it is asked again on every look
        }
        handActions = 0;
        if (exploration != null) {
            try {
                exploration.started(heldBefore);
            } catch (RuntimeException e) {
                // the evidence is a help: the person can still explore
            }
        }
        heldWhere = "taken over before " + heldNext;
        takenOverAt = heldBefore;
        command.answer().complete(Json.object().with("takenOver", heldBefore).with("note", "the test runs no more "
                + "steps: explore the application in its browser; the Replay records the evidence, and end ends it")
                .toString());
        out.println("Replay of " + scenario + " taken over before " + heldNext + ": explore the application in its "
                + "browser. The test runs no more steps; evidence is recorded until the Replay ends (end).");
        out.flush();
    }

    /**
     * Looks at the person's hand actions while taken over, and records a moment once the page settled after some.
     * True when there was a hand action since it last looked.
     */
    private boolean explore() {
        int seen;
        try {
            seen = window.handActions();
        } catch (RuntimeException e) {
            seen = -1;
        }
        long now = System.nanoTime();
        if (seen > 0) {
            handActions += seen;
            lastHandAction = now;
        }
        if (handActions > 0 && now - lastHandAction >= SETTLE.toNanos()) {
            moment(true);
        }
        return seen > 0;
    }

    /** Records a moment of the exploration, if anything happened since the last one. */
    private void moment(boolean withPage) {
        int count = handActions;
        handActions = 0;
        if (exploration == null) {
            return;
        }
        try {
            if (exploration.moment(count, withPage)) {
                moments++;
            }
        } catch (RuntimeException e) {
            // the evidence is a help, never a reason to stop the exploration
        }
    }

    private void release(Command command, Mode next, String heldBefore) {
        mode = next;
        released = heldBefore;
        releasedOne = next == Mode.STEP;
        failedSinceRelease = false;
        editedCode = null;
        // held before a step that failed, whatever runs it now runs it again
        retrying = failure != null;
        if (retrying && heldBefore != null) {
            scenarioSteps.retried(heldBefore);
        }
        clearFailure();
        waiting = command.answer();
    }

    private void clearFailure() {
        failure = null;
        failureLine = null;
    }

    /**
     * {@code bypass}: held before a step that failed, moves past it without running it again; the recorder marks it
     * bypassed (#908). Before a failure, refused. True when it lets the test thread go.
     */
    private boolean bypass(Command command, String heldBefore) {
        if (failure == null) {
            command.answer().complete(Json.object().with("error", "bypass moves past a step only after it failed while "
                    + "held; step runs it").toString());
            return false;
        }
        if (!bypassable) {
            command.answer().complete(Json.object().with("error", "this step returns a value the test uses, so it "
                    + "can't be bypassed; run it again, or end").toString());
            return false;
        }
        release(command, Mode.STEP, null);
        retrying = false;
        bypassedStep = heldBefore;
        scenarioSteps.bypassed(heldBefore);
        replaced = true;
        return true;
    }

    // ---------------------------------------------------------------- run and simulate (#907)

    /**
     * {@code simulate [code]}: the held step's code, or the given code, run so that the page sees nothing. The
     * Replay stays held.
     */
    private String simulate(String given, String heldBefore) {
        if (heldBackend) {
            return Json.object().with("error", "a Backend Step can't be simulated: it runs as one unit").toString();
        }
        String code = given.isEmpty() ? heldCode : given;
        if (code == null) {
            return Json.object().with("error", "the held step's code can't be written as code the console reads; give "
                    + "it, such as simulate page.find(UnifiedButton.class).withText(\"Save\").click()").toString();
        }
        LookupParser.Code parsed;
        try {
            parsed = LookupParser.parseCode(code);
        } catch (LookupParser.Unreadable e) {
            return Json.object().with("error", e.getMessage()).toString();
        }
        return HeldCode.simulate(page, parsed, this::spotlightSimulated);
    }

    /** Spotlights a simulated action's target, in place of the held step's. */
    private boolean spotlightSimulated(UnifiedElement target) {
        if (window == null) {
            return false;
        }
        clearSpotlight();
        spotlighted = window.spotlight(target);
        return spotlighted;
    }

    /**
     * {@code run [code]}: the held step as the test has it, as {@code step} runs it; or the given code in its place,
     * on the test thread, recorded as the held step and marked edited when it differs from the step's own code.
     * True when it lets the test thread go.
     */
    private boolean runCode(Command command, String given, String heldBefore) {
        if (given.isEmpty()) {
            release(command, Mode.STEP, heldBefore);
            return true;
        }
        if (heldBackend) {
            command.answer().complete(Json.object().with("error", "a Backend Step runs as one unit: its code can't be "
                    + "given; run or step runs it as the test has it").toString());
            return false;
        }
        LookupParser.Code parsed;
        try {
            parsed = LookupParser.parseCode(given);
        } catch (LookupParser.Unreadable e) {
            command.answer().complete(Json.object().with("error", e.getMessage()).toString());
            return false;
        }
        if (heldCode == null) {
            // a navigation, a window, or a call the console can't write: nothing may run in its place
            command.answer().complete(Json.object().with("error", "the held step's code isn't code the console "
                    + "reads, so nothing can run in its place; run or step runs it as the test has it").toString());
            return false;
        }
        String code = parsed.toString();
        if (code.equals(heldCode)) {
            // the step's own code: the step runs as the test has it
            release(command, Mode.STEP, heldBefore);
            return true;
        }
        HeldCode.Prepared prepared;
        try {
            prepared = HeldCode.prepare(page, parsed);
        } catch (Find.NotRunnable e) {
            command.answer().complete(Json.object().with("error", "can't run this code: " + e.getMessage()).toString());
            return false;
        } catch (RuntimeException e) {
            command.answer().complete(Json.object().with("error", "can't run this code: " + Find.oneLine(e)).toString());
            return false;
        }
        release(command, Mode.STEP, heldBefore);
        editedCode = code;
        clearSpotlight();
        letNotificationsClose();
        runningCode = true;
        // running, not held: status says so until it holds again
        String where = heldWhere;
        String ownCode = heldCode;
        heldWhere = null;
        heldCode = null;
        try {
            prepared.run();
        } catch (Throwable t) {
            runningCode = false;
            markEdited(heldBefore, code);
            // the edit failed: held before the same step again (#908), its failed attempt kept by the recorder
            failedSinceRelease = true;
            heldFailure(t, true);
            heldCode = ownCode;
            keepNotificationsOpen();
            aimAt(heldLookup);
            answerWaiting(heldAnswer(heldBefore));
            heldWhere = where;
            announce();
            return false;
        } finally {
            runningCode = false;
        }
        markEdited(heldBefore, code);
        replaced = true;
        return true;
    }

    private void markEdited(String index, String code) {
        scenarioSteps.edited(index);
        if (page instanceof UnifiedPageImpl impl) {
            impl.run().steps().edited(index, code);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends Throwable> RuntimeException sneaky(Throwable t) throws T {
        throw (T) t;
    }

    /**
     * Ends the Replay before the test ends: the test thread unwinds with {@link Ended}; held before a step that
     * failed, with that step's failure, so the test is reported as it was (#908).
     */
    private void end(String why) {
        mode = Mode.ENDED;
        if (takenOverAt != null) {
            // what happened since the last moment, with the page while there still is one
            moment(!browserClosed);
        }
        out.println("Replay of " + scenario + " ended: " + why);
        answerWaiting(Json.object().with("ended", true));
        close();
        Throwable failed = failure;
        clearFailure();
        if (failed != null) {
            throw sneaky(failed);
        }
        throw new Ended("Replay ended: " + why);
    }

    private StepRecorder.Group innermostUserTask() {
        return open.stream().filter(g -> !g.backend()).findFirst().orElse(null);
    }

    /** {@code describe}, {@code describe rows} or {@code describe rows after <index>}. */
    private String describeCommand(String how) {
        String[] parts = how.split("\\s+");
        if (!parts[0].equalsIgnoreCase("rows")) {
            return describe();
        }
        if (parts.length == 1) {
            return describeRows();
        }
        if (parts.length == 3 && parts[1].equalsIgnoreCase("after")) {
            return describeRowsAfter(parts[2]);
        }
        return Json.object().with("error", "describe rows answers the page now; describe rows after <index>, such as "
                + "describe rows after 2.1, the page right after that step").toString();
    }

    private String describe() {
        if (page == null) {
            return Json.object().with("error", "no page to describe").toString();
        }
        try {
            UnifiedElement marked = heldTarget;
            String view = marked != null && page instanceof UnifiedPageImpl impl
                    ? FindableView.ofPage(impl.run(), marked) : page.describe();
            if (page instanceof UnifiedPageImpl impl && view.contains("find(UnifiedGrid.class)")) {
                view += FindableView.gridSections(impl.run());
            }
            return Json.object().with("view", view.lines().toList()).toString();
        } catch (RuntimeException e) {
            return Json.object().with("error", "the page could not be described: " + e).toString();
        }
    }

    /**
     * {@code describe rows}: the page's Findable View as rows, for the console page's grid (#898): {@code {"header":
     * …, "rows": [{"kind", "name", "state", "lookup", "depth", "interactive", "held"}, …], "notListed": […]}}, the
     * held step's target's row {@code held}. Every component, not cut as the text is.
     */
    private String describeRows() {
        if (!(page instanceof UnifiedPageImpl impl)) {
            return Json.object().with("error", page == null ? "no page to describe"
                    : "this page can't be described as rows; describe answers it as text").toString();
        }
        try {
            return rows(Json.object(), FindableView.rowsOfPage(impl.run(), heldTarget)).toString();
        } catch (RuntimeException e) {
            return Json.object().with("error", "the page could not be described: " + e).toString();
        }
    }

    /** One row of the grid, as {@code describe rows} and {@code pick} answer it. */
    private static Json rowJson(FindableView.Row r) {
        return Json.object().with("kind", r.kind()).with("name", r.name()).with("state", r.state())
                .with("lookup", r.lookup()).with("depth", r.depth()).with("interactive", r.interactive())
                .with("held", r.held());
    }

    /** The page's rows for a pick, their components into {@code elements}; null when the page can't be read so. */
    private FindableView.Rows rowsWithElements(List<UnifiedElement> elements) {
        return page instanceof UnifiedPageImpl impl ? FindableView.rowsOfPage(impl.run(), heldTarget, elements) : null;
    }

    /**
     * {@code describe rows after <index>}: the page as it was right after that step ran in this Replay, from the view
     * the Replay kept then (#902), as {@code describe rows} answers the page now, with {@code after}: {@code {"after":
     * "2.1", "header": …, "rows": […], "notListed": […]}}. No row is the held step's target: it is not the live page.
     */
    private String describeRowsAfter(String index) {
        ViewsAfter views = viewsAfter;
        FindableView.Rows rows = views == null ? null : views.after().apply(index);
        if (rows == null) {
            return Json.object().with("error", "no view of the page was kept after step " + index + ": only a User "
                    + "Step that ran in this Replay has one, not a Backend Step").toString();
        }
        return rows(Json.object().with("after", index), rows).toString();
    }

    private static Json rows(Json answer, FindableView.Rows rows) {
        return answer.with("header", rows.header())
                .with("rows", rows.rows().stream().map(Replay::rowJson).toList())
                .with("notListed", rows.notListed());
    }

    /**
     * What the entry the last command released did: passed, or failed; and for one action that passed, released by
     * {@code step}, its View Changes so far as {@code changes} (#829).
     */
    private Json ranAnswer() {
        Json answer = Json.object();
        if (bypassedStep != null) {
            answer.with("bypassed", bypassedStep);
        }
        if (released != null) {
            answer.with("ran", released).with("result", failedSinceRelease ? "failed" : "passed");
            if (editedCode != null) {
                // the line to copy into the test: an edit is never written to its source (ADR 0026)
                answer.with("edited", editedCode);
            }
            if (retrying) {
                answer.with("retried", true).with("note", "the page is as the failed attempt left it: a retry "
                        + "doesn't roll it back");
            }
            java.util.function.Function<String, List<String>> changesOf = viewChanges;
            List<String> changes = releasedOne && !failedSinceRelease && changesOf != null
                    ? changesOf.apply(released) : null;
            if (changes != null) {
                answer.with("changes", changes);
            }
        }
        return answer;
    }

    private void answerWaiting(Json answer) {
        if (waiting != null) {
            waiting.complete(answer.toString());
            waiting = null;
            released = null;
            editedCode = null;
            retrying = false;
            bypassedStep = null;
        }
    }

    /**
     * Reads the page's hand actions since the last read; -1 when it can't (no browser), and nothing after Take
     * Over, whose exploration counts them itself, or while a person picks, whose click the counter would see.
     */
    private int handActionsNow() {
        if (window == null || takenOverAt != null) {
            return -1;
        }
        try {
            return window.handActions();
        } catch (RuntimeException e) {
            return -1;
        }
    }

    /** Before a command: the page used by hand while held makes both sides warned and the step marked (#905). */
    private void checkHandActions(String heldBefore) {
        if (picking != null) {
            return;
        }
        if (handActionsNow() > 0 && heldBefore != null) {
            synchronized (handActionsBefore) {
                handActionsBefore.add(heldBefore);
            }
            pairing.handActions(heldBefore);
            if (page instanceof UnifiedPageImpl impl) {
                impl.run().steps().handActionsBefore(heldBefore);
            }
        }
    }

    /** Who drives, for the Replay's evidence (#905). */
    private void driverToSteps() {
        if (page instanceof UnifiedPageImpl impl) {
            impl.run().steps().driver(pairing.driver().word());
            impl.run().steps().conversation(pairing.said(pairing.mask()));
        }
    }

    /** Saves the conversation in the Replay's directory, masked, after every entry. */
    private void saveConversation(Pairing p) {
        try {
            java.nio.file.Files.createDirectories(directory);
            java.nio.file.Files.writeString(directory.resolve(CONVERSATION_JSON), p.json(0, p.mask()) + "\n");
        } catch (IOException e) {
            // the evidence goes without it
        }
    }

    private void ensureEndpoint() throws IOException {
        if (endpoint == null) {
            pairing.start(window != null, driverSetting);
            if (page instanceof UnifiedPageImpl impl) {
                pairing.mask(impl.run().steps()::mask);
            }
            pairing.onChange(p -> {
                saveConversation(p);
                driverToSteps();
            });
            driverToSteps();
            endpoint = ConsoleEndpoint.start(directory, scenario, commands, window == null ? null : this::status,
                    pairing);
            if (window != null) {
                try {
                    consolePageOpen = window.openConsolePage(endpoint.pageUrl());
                } catch (RuntimeException e) {
                    consolePageOpen = false;
                }
            }
        }
    }

    /** Whether the Replay ended because the person closed the browser: closing what is left of it may fail. */
    public boolean browserClosed() {
        return browserClosed;
    }

    /** Where it held before the entry it was set to hold before; null when it never held there. */
    public ReplayReport.Held heldBefore() {
        return heldAtTarget;
    }

    /** Whether the test thread is held now. */
    public boolean held() {
        return held;
    }

    /** The endpoint, while it runs; null otherwise. */
    ConsoleEndpoint endpoint() {
        return endpoint;
    }

    private static String minutes(Duration d) {
        long minutes = d.toMinutes();
        return minutes >= 1 && d.toSeconds() % 60 == 0 ? minutes + " min" : d.toSeconds() + " s";
    }

    /**
     * {@code AssertionError: first line of the message}; for a Unified failure, its summary ({@code Expected …,
     * found …}): its message's first line is the scenario.
     */
    private static String firstLine(Throwable error) {
        String message = error instanceof UnifiedAssertionError unified ? unified.getSummary() : error.getMessage();
        String first = message == null ? "" : message.lines().findFirst().orElse("");
        return error.getClass().getSimpleName() + (first.isEmpty() ? "" : ": " + first);
    }
}
