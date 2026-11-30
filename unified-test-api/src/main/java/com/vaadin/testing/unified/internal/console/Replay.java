package com.vaadin.testing.unified.internal.console;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.internal.steps.StepRecorder;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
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
 * <li>{@code resume} runs the rest of the test without holding; {@code end} stops it at once.</li>
 * </ul>
 * After a failed entry it holds once more, so the page after the failure can be looked at. Without a command for the
 * idle timeout, it ends as {@code end} does. The endpoint and its files exist only while the Replay can be held.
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
    private boolean failedSinceRelease;
    private boolean held;
    private ConsoleEndpoint endpoint;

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

    /** The page {@code describe} and {@code find} answer about. */
    public void page(UnifiedPage page) {
        this.page = page;
    }

    // ---------------------------------------------------------------- the recorder's hooks

    @Override
    public void before(String index, Supplier<String> text, boolean backend) {
        if (insideBackendStep()) {
            return;
        }
        boolean hold = switch (mode) {
            case TO_TARGET -> index.equals(target);
            case STEP -> true;
            case FINISH -> !open.contains(finishing);
            case RESUMED, ENDED -> false;
        };
        if (!hold) {
            return;
        }
        String what = (backend ? "Backend Step " : "User Step ") + index + ": " + text.get();
        answerWaiting(ranAnswer().with("heldBefore", index).with("next", what));
        hold("before " + what, index);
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
        failedSinceRelease = true;
        if (mode == Mode.TO_TARGET || mode == Mode.RESUMED) {
            return;
        }
        // held after it: the page as the failure left it; the failure propagates once the Replay lets go
        answerWaiting(ranAnswer().with("heldAfter", index).with("failure", firstLine(error)));
        hold("after the failed step " + index + ": " + firstLine(error), null);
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

    /** Holds the test thread, answering commands, until one lets it go. */
    private void hold(String where, String heldBefore) {
        try {
            ensureEndpoint();
        } catch (IOException e) {
            out.println("Replay of " + scenario + " can't hold: the Unified Console could not start (" + e
                    + "); the test runs on");
            mode = Mode.RESUMED;
            return;
        }
        held = true;
        out.println("Replay held " + where);
        out.println("  Send commands: java " + endpoint.consoleFile() + " <command>   (step, finish, describe, find '<lookup>', resume, end)");
        out.flush();
        try {
            while (true) {
                Command command;
                try {
                    command = commands.poll(idleTimeout.toMillis(), TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    end("the test thread was interrupted", heldBefore == null);
                    return;
                }
                if (command == null) {
                    end("no command for " + minutes(idleTimeout), heldBefore == null);
                    return;
                }
                if (run(command, heldBefore)) {
                    return;
                }
            }
        } finally {
            held = false;
        }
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
                command.answer().complete(Json.object().with("ended", true).toString());
                end("ended by the end command", heldBefore == null);
                return true;
            }
            case "find" -> {
                command.answer().complete(Find.answer(page, words.length > 1 ? words[1] : ""));
                return false;
            }
            default -> {
                command.answer().complete(Json.object().with("error", "unknown command “" + command.line().strip()
                        + "”; the commands are step, finish, describe, find, resume and end").toString());
                return false;
            }
        }
    }

    private void release(Command command, Mode next, String heldBefore) {
        mode = next;
        released = heldBefore;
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
            return Json.object().with("view", page.describe().lines().toList()).toString();
        } catch (RuntimeException e) {
            return Json.object().with("error", "the page could not be described: " + e).toString();
        }
    }

    /** What the entry the last command released did: passed, or failed. */
    private Json ranAnswer() {
        Json answer = Json.object();
        if (released != null) {
            answer.with("ran", released).with("result", failedSinceRelease ? "failed" : "passed");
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
            endpoint = ConsoleEndpoint.start(directory, scenario, commands);
        }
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

    private static String firstLine(Throwable error) {
        String message = error.getMessage();
        String first = message == null ? "" : message.lines().findFirst().orElse("");
        return error.getClass().getSimpleName() + (first.isEmpty() ? "" : ": " + first);
    }
}
