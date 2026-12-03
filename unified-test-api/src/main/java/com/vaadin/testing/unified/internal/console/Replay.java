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

/**
 * One test's Replay (ADR 0026): runs it until the chosen User Step or Backend Step, then holds the test thread there
 * and answers the Unified Console's commands, one at a time, on that thread.
 * <ul>
 * <li>{@code step} runs the held entry and holds again before the next one; a Backend Step runs as one unit.</li>
 * <li>{@code finish} runs to the end of the innermost User Task the held entry is in.</li>
 * <li>{@code describe} answers the Findable View of the page.</li>
 * <li>{@code find <lookup>} runs a lookup as the Findable View prints it on the page as it is now ({@link Find}).</li>
 * <li>{@code steps} answers the scenario's steps: which ran, which is held, which are still to come (#897).</li>
 * <li>{@code resume} runs the rest of the test without holding; {@code end} stops it at once.</li>
 * <li>{@code end all}, in a Replay of one of the last run's failed scenarios (#782), stops it and skips the rest.</li>
 * </ul>
 * After a failed entry it holds once more, so the page after the failure can be looked at. Without a command for the
 * idle timeout, it ends as {@code end} does. The endpoint and its files exist only while the Replay can be held.
 * <p>
 * Held before a User Step, it runs the step's lookup without acting (#763): one match is spotlighted on the live
 * page, or marked in the Findable View where there is no page to draw on (Browserless); otherwise the console says
 * that the lookup finds no match or several.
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
    }

    /** How often a held Replay looks whether the person closed a window. */
    private static final Duration WATCH = Duration.ofMillis(250);

    /** A command from the Unified Console, answered on the test thread. */
    record Command(String line, CompletableFuture<String> answer) {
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
    /** The entry the last {@code step} or {@code finish} released, and the command waiting for what it did. */
    private String released;
    private CompletableFuture<String> waiting;
    /** Whether {@code step} released it, one entry; {@code finish} runs several, and says none's changes. */
    private boolean releasedOne;
    private volatile java.util.function.Function<String, List<String>> viewChanges;
    private boolean failedSinceRelease;
    private boolean held;
    private ConsoleEndpoint endpoint;
    private Window window;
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
    /** The Testing Tool and browser it runs on, as the console names them; null when not known. */
    private volatile String tool;
    private volatile String browser;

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

    /** A person's window: the console page and the spotlight. Without one, the Replay is an AI Agent's. */
    public void window(Window window) {
        this.window = window;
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
     * The Testing Tool and browser it runs on, as the console's top bar names them.
     *
     * @param browser null without one
     */
    public void ranOn(String tool, String browser) {
        this.tool = tool;
        this.browser = browser;
    }

    /** The page {@code describe} and {@code find} answer about. */
    public void page(UnifiedPage page) {
        this.page = page;
    }

    // ---------------------------------------------------------------- the recorder's hooks

    @Override
    public void before(String index, Supplier<String> text, boolean backend,
            Supplier<List<UnifiedElement>> lookup) {
        if (insideBackendStep()) {
            return;
        }
        String said = text.get();
        StepRecorder.Group task = innermostUserTask();
        scenarioSteps.before(index, said, backend, task == null ? null : task.index(), task == null ? null : task.name());
        boolean hold = switch (mode) {
            case TO_TARGET -> index.equals(target);
            case STEP -> true;
            case FINISH -> !open.contains(finishing);
            case RESUMED, ENDED -> false;
        };
        if (!hold) {
            return;
        }
        String what = (backend ? "Backend Step " : "User Step ") + index + ": " + said;
        aimAt(lookup);
        Json answer = ranAnswer().with("heldBefore", index).with("next", what);
        if (targetNote != null) {
            answer.with("target", targetNote);
        }
        answerWaiting(answer);
        hold("before " + what, index,
                mode == Mode.TO_TARGET ? new ReplayReport.Held(index, backend, said == null ? "" : said) : null);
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
    public void failed(String index, Throwable error) {
        if (insideBackendStep() || mode == Mode.ENDED) {
            return;
        }
        scenarioSteps.failed(index);
        failedSinceRelease = true;
        if (mode == Mode.TO_TARGET || mode == Mode.RESUMED) {
            return;
        }
        // held after it: the page as the failure left it; the failure propagates once the Replay lets go
        heldTarget = null;
        targetNote = null;
        answerWaiting(ranAnswer().with("heldAfter", index).with("failure", firstLine(error)));
        hold("after the failed step " + index + ": " + firstLine(error), null, null);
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
        heldWhere = where;
        scenarioSteps.held(heldBefore);
        out.println("Replay held " + where);
        if (targetNote != null) {
            out.println("  " + (heldTarget == null ? targetNote : "The held step's target is " + targetNote));
        }
        out.println("  Send commands: java " + endpoint.consoleFile() + " <command>   (step, finish, describe, find '<lookup>', steps, resume, end"
                + (oneOfSeveral ? ", end all)" : ")"));
        if (window != null) {
            out.println("  Console page: " + endpoint.pageUrl() + (consolePageOpen ? "" : "   (open it in a browser)"));
        }
        out.flush();
        // held once it has said where, and how to send commands
        held = true;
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
                    end("the test thread was interrupted", heldBefore == null);
                    return;
                }
                if (command != null) {
                    idleSince = System.nanoTime();
                    if (run(command, heldBefore)) {
                        return;
                    }
                } else if (System.nanoTime() - idleSince >= idleTimeout.toNanos()) {
                    // no one is there: the next failed scenarios would wait as long
                    endedAll = oneOfSeveral;
                    end("no command for " + minutes(idleTimeout)
                            + (oneOfSeveral ? "; the remaining failed scenarios are skipped" : ""), heldBefore == null);
                    return;
                } else if (watchWindows()) {
                    browserClosed = true;
                    end("the browser was closed", heldBefore == null);
                    return;
                }
            }
        } finally {
            held = false;
            heldWhere = null;
            scenarioSteps.held(null);
            clearSpotlight();
        }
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
     * Where the Replay is held, for the console page: {@code {"held": "before User Step 3: …", "target": …}}, what it
     * runs on ({@code tool}, {@code browser}), and the scenario's steps ({@link #steps()}).
     */
    String status() {
        String where = heldWhere;
        Json status = Json.object().with("held", where == null ? false : where);
        if (where != null) {
            String note = targetNote;
            if (note != null) {
                status.with("target", note);
            }
            if (oneOfSeveral) {
                status.with("endAll", true);
            }
        }
        if (tool != null) {
            status.with("tool", tool);
        }
        if (browser != null) {
            status.with("browser", browser);
        }
        return status.withAll(scenarioSteps.json()).toString();
    }

    /**
     * The scenario's steps, as the {@code steps} command answers them to an AI Agent and the console page reads
     * them in the status: one row per User Step and Backend Step, with its User Task and its state, and the original
     * run's failure on the row it failed at ({@link ScenarioSteps#json()}).
     */
    private String steps() {
        String where = heldWhere;
        return Json.object().with("held", where == null ? false : where).withAll(scenarioSteps.json()).toString();
    }

    /** Runs one command while held; true when it lets the test thread go. */
    private boolean run(Command command, String heldBefore) {
        String[] words = command.line().strip().split("\\s+", 2);
        String verb = words[0].toLowerCase(Locale.ROOT);
        switch (verb) {
            case "describe" -> {
                command.answer().complete(describe());
                return false;
            }
            case "steps" -> {
                command.answer().complete(steps());
                return false;
            }
            case "step" -> {
                release(command, Mode.STEP, heldBefore);
                return true;
            }
            case "finish" -> {
                StepRecorder.Group task = innermostUserTask();
                if (heldBefore == null) {
                    // held after a failure: nothing is left to run but the failure itself
                    release(command, Mode.STEP, null);
                    return true;
                }
                if (task == null) {
                    command.answer().complete(Json.object()
                            .with("error", "the held step is in no User Task; use step or resume").toString());
                    return false;
                }
                finishing = task;
                release(command, Mode.FINISH, heldBefore);
                return true;
            }
            case "resume" -> {
                mode = Mode.RESUMED;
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
                        : "ended by the end command", heldBefore == null);
                return true;
            }
            case "find" -> {
                command.answer().complete(Find.answer(page, words.length > 1 ? words[1] : ""));
                return false;
            }
            default -> {
                command.answer().complete(Json.object().with("error", "unknown command “" + command.line().strip()
                        + "”; the commands are step, finish, describe, find, steps, resume and end").toString());
                return false;
            }
        }
    }

    private void release(Command command, Mode next, String heldBefore) {
        mode = next;
        released = heldBefore;
        releasedOne = next == Mode.STEP;
        failedSinceRelease = false;
        waiting = command.answer();
    }

    /**
     * Ends the Replay before the test ends. Held before an entry, the test thread unwinds with {@link Ended}; held
     * after a failure, the failure itself goes on.
     */
    private void end(String why, boolean afterFailure) {
        mode = Mode.ENDED;
        out.println("Replay of " + scenario + " ended: " + why);
        answerWaiting(Json.object().with("ended", true));
        close();
        if (!afterFailure) {
            throw new Ended("Replay ended: " + why);
        }
    }

    private StepRecorder.Group innermostUserTask() {
        return open.stream().filter(g -> !g.backend()).findFirst().orElse(null);
    }

    private String describe() {
        if (page == null) {
            return Json.object().with("error", "no page to describe").toString();
        }
        try {
            UnifiedElement marked = heldTarget;
            String view = marked != null && page instanceof UnifiedPageImpl impl
                    ? FindableView.ofPage(impl.run(), marked) : page.describe();
            return Json.object().with("view", view.lines().toList()).toString();
        } catch (RuntimeException e) {
            return Json.object().with("error", "the page could not be described: " + e).toString();
        }
    }

    /**
     * What the entry the last command released did: passed, or failed; and for one action that passed, released by
     * {@code step}, its View Changes so far as {@code changes} (#829).
     */
    private Json ranAnswer() {
        Json answer = Json.object();
        if (released != null) {
            answer.with("ran", released).with("result", failedSinceRelease ? "failed" : "passed");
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
        }
    }

    private void ensureEndpoint() throws IOException {
        if (endpoint == null) {
            endpoint = ConsoleEndpoint.start(directory, scenario, commands, window == null ? null : this::status);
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
