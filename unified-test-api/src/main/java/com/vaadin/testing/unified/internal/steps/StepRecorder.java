package com.vaadin.testing.unified.internal.steps;

import com.vaadin.testing.unified.UnifiedAssertionError;
import com.vaadin.testing.unified.internal.failures.FailureParts;
import com.vaadin.testing.unified.spi.AdapterSession;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * The User Steps of one test, in memory: always on, on every Testing Tool. One recorder per test, carried by
 * {@code TestRun} through {@code withTimeout}, {@code openWindow} and {@code openAsUser}.
 * <p>
 * A call into the Unified API opens a <em>frame</em> on its thread. Only the outermost frame can become a User
 * Step: Wrapper default methods calling each other, and the getters an assertion polls, run inside it. Step
 * groups ({@code page.step(..)}) are not frames: they hold the steps run inside them.
 */
public final class StepRecorder {

    public enum Status { PASSED, FAILED }

    /**
     * A line logged while the test ran: by the application ({@link #SERVER}), or an error in the browser's console
     * ({@link #CONSOLE}).
     *
     * @param source {@link #SERVER} or {@link #CONSOLE}
     * @param level {@code ERROR} or {@code WARN}; in a Replay also {@code INFO} and {@code DEBUG}
     * @param logger the logger's name; null for the console
     * @param message the message, as logged
     * @param error the logged exception, {@code IllegalStateException: no id}; null without one
     */
    public record LogLine(String source, String level, String logger, String message, String error) {
        public static final String SERVER = "server";
        public static final String CONSOLE = "console";

        public boolean isError() {
            return "ERROR".equals(level);
        }

        /** {@code server ERROR PersonService: Could not save (IllegalStateException: no id)}. */
        public String text() {
            String simple = logger == null ? null : logger.substring(logger.lastIndexOf('.') + 1);
            String what = message == null ? "" : message.strip().replaceAll("\\s*\\R\\s*", " ");
            what = what.length() > 300 ? what.substring(0, 299) + "…" : what;
            return source + " " + level + (simple == null ? "" : " " + simple) + ": " + what
                    + (error == null ? "" : " (" + error + ")");
        }
    }

    /** A recorded entry: a User Step, a step group or a gap. */
    public sealed interface Entry permits Step, Group, Gap {}

    /** One User Step. */
    public static final class Step implements Entry {
        private final String index;
        private final int number;
        private final Phrase phrase;
        private final String window;
        private final CallSite callSite;
        private Status status = Status.PASSED;
        private long durationNanos;
        private Throwable error;
        private List<CallSite> codePath = List.of();
        private String snapshot;
        private volatile String view;
        private com.vaadin.testing.unified.spi.Highlight highlight;
        private Layout layout;
        /** The Unnamed Controls first seen after it (ADR 0038), as the reports show them. */
        private final List<String> unnamed = new java.util.concurrent.CopyOnWriteArrayList<>();
        private volatile ViewDiff viewDiff;
        private volatile AssertionStatus assertionStatus;
        private volatile Step misplacedAfter;
        /** In a Replay, the code that ran in place of the test's own (#907); null when the test's ran. */
        private volatile String edited;
        /** In a Replay, whether it ran again after it failed while held (#908). */
        private volatile boolean retried;
        /** In a Replay, whether it was moved past after it failed while held, without running again (#908). */
        private volatile boolean bypassed;
        /** A failed step's Step Target, for the failure's evidence; null otherwise. */
        private transient com.vaadin.testing.unified.UnifiedElement target;
        /** Where it starts in the Video Walkthrough, in ms (ADR 0036); -1 without one. */
        private long videoStartMillis = -1;
        /** Its Step Target's box in the Video Walkthrough, read when it singled it out; null without one. */
        private com.vaadin.testing.unified.spi.Highlight videoBox;

        Step(String index, int number, Phrase phrase, String window, CallSite callSite) {
            this.index = index;
            this.number = number;
            this.phrase = phrase;
            this.window = window;
            this.callSite = callSite;
        }

        /** Its position in the tree: "2.1". */
        public String index() { return index; }
        /** Its number among all User Steps of the test, from 1, groups not counted. */
        public int number() { return number; }
        public Phrase phrase() { return phrase; }
        /** The window or user it ran in; null for the test's first window. */
        public String window() { return window; }
        public CallSite callSite() { return callSite; }
        public Status status() { return status; }
        public long durationNanos() { return durationNanos; }
        /** Why it failed; null when it passed. */
        public Throwable error() { return error; }
        /** For a failed step: the call sites of the step groups around it, outermost first, then its own. */
        public List<CallSite> codePath() { return codePath; }
        /** Its snapshot, relative to the test's evidence directory ({@code steps/003.png}); null without one. */
        public String snapshot() { return snapshot; }
        /** The Findable View right after it, relative to the test's evidence directory ({@code steps/003.view.txt}); null without one. */
        public String view() { return view; }
        /** Where its screenshot shows its Step Target; null without one. */
        public com.vaadin.testing.unified.spi.Highlight highlight() { return highlight; }
        /** Where it starts in the test's Video Walkthrough, in ms from its first frame; -1 without one. */
        public long videoStartMillis() { return videoStartMillis; }
        /**
         * Its Step Target's box in the Video Walkthrough, read before it acted (ADR 0036); null without a video, a
         * Step Target, or when it ran in another window than the recorded one.
         */
        public com.vaadin.testing.unified.spi.Highlight videoBox() { return videoBox; }
        /** What the automatic layout checks measured during the step; null when they didn't. */
        public Layout layout() { return layout; }
        /**
         * The Unnamed Controls a View Diff view first showed after this step, in the Findable View's words, {@code
         * button (no name; test id “close”)} (ADR 0038); empty without any.
         */
        public List<String> unnamed() { return List.copyOf(unnamed); }
        /**
         * An action's View Diff (ADR 0027): what it changed, from the view just before it to the view just before
         * the next action or when the test method returned. Null when it is no action, View Diffs are off, it
         * failed, or no view followed it: the test failed before the next action, or a view couldn't be read.
         */
        public ViewDiff viewDiff() { return viewDiff; }
        /**
         * An action's Assertion Status (ADR 0027, #830): how many of its View Changes a later assertion reads, and
         * which have no assertion. Null when it has no View Diff, it is a navigation, a Backend Step followed it
         * before the next action, or the test didn't pass: the statuses are judged when the test method returns.
         */
        public AssertionStatus assertionStatus() { return assertionStatus; }
        /**
         * For a Misplaced Assertion (ADR 0027, #830): the Not asserted or Changed nothing action before it, which
         * didn't change the component it asserts, so it passes whether or not that action worked. Null otherwise.
         */
        public Step misplacedAfter() { return misplacedAfter; }
        /**
         * In a Replay, the code a person or an AI Agent ran in place of the test's own, as they gave it (ADR 0026,
         * #907): the step is <em>edited</em>. Null when the test's own code ran.
         */
        public String edited() { return edited; }
        /** In a Replay, whether this is a run again of the step after it failed while held (ADR 0026, #908). */
        public boolean retried() { return retried; }
        /**
         * In a Replay, whether the step failed while held and the Replay moved past it without running it again
         * (ADR 0026, #908): it keeps its failure, which no longer fails the test.
         */
        public boolean bypassed() { return bypassed; }

        void assertionStatus(AssertionStatus status) { this.assertionStatus = status; }
        /** The views its View Diff compares, kept until the suggestions are made when the test method returns (#831). */
        private volatile ViewDiff.View viewBefore;
        private volatile ViewDiff.View viewAfter;
        void misplacedAfter(Step action) { this.misplacedAfter = action; }
    }

    /** A step group: {@code page.step("Edit Alan Turing", () -> …)}, a User Task's heading. */
    /** What a Backend Step's line starts with in the reports: {@code backend: order is stored}. */
    public static final String BACKEND_PREFIX = "backend: ";

    public static final class Group implements Entry {
        private final String index;
        private final String name;
        private final String window;
        private final CallSite callSite;
        private final boolean backend;
        private final List<Entry> children = new ArrayList<>();
        private int numbered;
        private Status status = Status.PASSED;
        private long durationNanos;
        private Throwable error;
        private volatile boolean retried;
        private volatile boolean bypassed;

        Group(String index, String name, String window, CallSite callSite, boolean backend) {
            this.index = index;
            this.name = name;
            this.window = window;
            this.callSite = callSite;
            this.backend = backend;
        }

        public String index() { return index; }
        public String name() { return name; }
        /** Whether this is a Backend Step ({@code page.backendStep(..)}) rather than a User Task. */
        public boolean backend() { return backend; }
        /** The line the reports show: the User Task's name, or {@code backend: <name>} for a Backend Step. */
        public String text() { return backend ? BACKEND_PREFIX + name : name; }
        public String window() { return window; }
        public CallSite callSite() { return callSite; }
        public List<Entry> children() { return Collections.unmodifiableList(children); }
        public Status status() { return status; }
        public long durationNanos() { return durationNanos; }
        public Throwable error() { return error; }
        /** In a Replay, whether this Backend Step ran again after it failed while held (#908). */
        public boolean retried() { return retried; }
        /** In a Replay, whether this Backend Step failed while held and the Replay moved past it (#908). */
        public boolean bypassed() { return bypassed; }

        String peekIndex() {
            return index == null ? String.valueOf(numbered + 1) : index + "." + (numbered + 1);
        }

        String nextIndex() {
            numbered++;
            return index == null ? String.valueOf(numbered) : index + "." + numbered;
        }
    }

    /** Calls the recorder can't see, one entry per consecutive run of them. */
    public static final class Gap implements Entry {
        private final String reason;
        private final String window;
        private final CallSite callSite;
        private int count;
        private Throwable error;

        Gap(String reason, String window, CallSite callSite) {
            this.reason = reason;
            this.window = window;
            this.callSite = callSite;
        }

        /** "Escape Hatch", "waitUntil", "where(..)". */
        public String reason() { return reason; }
        public String window() { return window; }
        /** Where the first call of the run was made. */
        public CallSite callSite() { return callSite; }
        /** How many calls the recorder saw enter it: an Escape Hatch counts each entry, not what follows. */
        public int count() { return count; }
        /** Set when the opaque call failed, e.g. a {@code waitUntil(..)} that timed out. */
        public Throwable error() { return error; }
        public Status status() { return error == null ? Status.PASSED : Status.FAILED; }

        /** {@code … 3 calls outside the Unified API (Escape Hatch)}. */
        public String text() {
            return "… " + count + (count == 1 ? " call" : " calls") + " outside the Unified API (" + reason + ")";
        }
    }

    /** A body that may throw anything, rethrown unchanged. */
    @FunctionalInterface
    public interface Body<T> {
        T run() throws Throwable;
    }

    private static final class Frame {
        final CallSite callSite = CallSite.here();
        final long start = System.nanoTime();
        boolean acted;
        boolean read;
        /** A User Step or a gap already: what is read inside belongs to it. */
        boolean step;
        /** The Step Target: the element the step last singled out, or null. */
        com.vaadin.testing.unified.UnifiedElement target;
        /** The Step Target's name as the user read it, when its lookup doesn't name it ({@link #nameTarget}). */
        String targetName;
        /** User Steps that follow this one when it passes, e.g. the page a link opened ({@link #followedBy}). */
        final List<Supplier<Phrase>> followUps = new ArrayList<>();
        /** The layout measured during the step by the automatic layout checks, or null. */
        Layout layout;
        /** The window the step runs in, null for the test's first: the one a Video Walkthrough records. */
        String window;
        /** The Step Target's box in the Video Walkthrough, read when it was singled out; null otherwise. */
        com.vaadin.testing.unified.spi.Highlight videoBox;
    }

    /**
     * What the automatic layout checks measured during a User Step (ADR 0011).
     *
     * @param point the measurement's number in the test, from 1
     * @param findings the Layout Findings
     * @param screenshot its screenshot, relative to the test's evidence directory; null without one
     * @param components the page's components then, with their Reach: what a Viewport Comparison compares
     */
    public record Layout(int point, List<LayoutFinding> findings, String screenshot, List<LayoutComponent> components) {
        public Layout(int point, List<LayoutFinding> findings, String screenshot) {
            this(point, findings, screenshot, List.of());
        }
    }

    /**
     * One component of a measured page, as its Findable View line names it.
     *
     * @param line its kind and name: {@code button “Save”}
     * @param reach {@code visible}, {@code after scroll}, {@code clipped}, {@code behind} or {@code hidden}
     * @param by what clips, covers or hides it; null otherwise
     */
    public record LayoutComponent(String line, String reach, String by) {}

    /**
     * One Layout Finding, as the reports show it.
     *
     * @param kind {@code scroll}, {@code clipped} or {@code overlap}
     * @param text what it says
     * @param box where it is, in CSS pixels of the Viewport: x, y, width, height; empty when unknown
     */
    public record LayoutFinding(String kind, String text, List<Double> box) {}

    private boolean layoutChecks;
    private boolean layoutChecksFail;
    private java.nio.file.Path layoutScreenshots;
    private int layoutPoints;

    /**
     * Turns the automatic layout checks on for this test, in a browser (ADR 0011).
     *
     * @param screenshots where each measurement keeps a screenshot of the Viewport; null for none
     */
    public void layoutChecks(boolean fail, java.nio.file.Path screenshots) {
        this.layoutChecks = true;
        this.layoutChecksFail = fail;
        this.layoutScreenshots = screenshots;
    }

    public boolean layoutChecks() {
        return layoutChecks;
    }

    /** Whether a Layout Finding fails its User Step. */
    public boolean layoutChecksFail() {
        return layoutChecksFail;
    }

    /** Where each measurement keeps a screenshot; null for none. */
    public java.nio.file.Path layoutScreenshots() {
        return layoutScreenshots;
    }

    /** The next measurement's number. */
    public synchronized int nextLayoutPoint() {
        return ++layoutPoints;
    }

    /** The running User Step measured this layout; outside a step, nothing. */
    public void layout(Layout layout) {
        Frame f = frame.get();
        if (f != null) {
            f.layout = layout;
        }
    }

    /**
     * The running User Step singled out this element (to act on it or check it): it is the step's Step Target,
     * which its snapshot marks. Outside a step, nothing.
     */
    public void singledOut(com.vaadin.testing.unified.UnifiedElement element) {
        Frame f = frame.get();
        if (f != null) {
            f.target = element;
            if (videoStartNanos != null && f.window == null) {
                AdapterSession session = sessions.get("");
                try {
                    f.videoBox = session == null ? null : session.videoBox(element);
                } catch (RuntimeException e) {
                    f.videoBox = null; // the video shows the step without its box; the test goes on
                }
            }
        }
    }

    /**
     * The running User Step's target reads as {@code name} when its lookup gave it none: what the user read on the
     * component before the step changed it, such as the header of a dialog the step closes. Outside a step, nothing.
     */
    public void nameTarget(String name) {
        Frame f = frame.get();
        if (f != null && name != null) {
            f.targetName = name;
        }
    }

    private final ThreadLocal<Frame> frame = new ThreadLocal<>();
    private final Group root = new Group(null, "", null, null, false);
    private final Deque<Group> open = new ArrayDeque<>();
    private final Set<String> secrets = new LinkedHashSet<>();
    /** The Wrapper types the test has looked up, in order: the custom ones show in its Findable View. */
    private final Set<Class<?>> wrapperTypes = java.util.Collections.synchronizedSet(new LinkedHashSet<>());
    private final Set<Class<?>> templateTypes = java.util.Collections.synchronizedSet(new LinkedHashSet<>());
    private final Set<String> applicationPackages = java.util.Collections.synchronizedSet(new LinkedHashSet<>());
    private final Instant startedAt = Instant.now();
    private final long start = System.nanoTime();
    private int steps;
    /** The entry recorded last, where the reads that follow it are counted; null before the first one. */
    private Entry last;
    private final Map<Entry, Integer> readsAfter = new java.util.IdentityHashMap<>();
    private int readsBeforeFirstEntry;
    /** The lines logged during or after each entry, until the next one starts. */
    private final Map<Entry, List<LogLine>> logsOf = new java.util.IdentityHashMap<>();
    private final List<LogLine> logsBeforeFirstEntry = new ArrayList<>();
    /** The lines logged while a frame runs: its entry's, once it is known. */
    private final List<LogLine> logsOfRunning = new ArrayList<>();
    /** The error lines {@code hasNoErrors()} doesn't count; null: none. */
    private java.util.regex.Pattern ignoredErrors;
    private Frame running;
    private int logLines;

    /** The most log lines one test keeps: an application that logs in a loop doesn't fill the reports. */
    public static final int MAX_LOG_LINES = 100;
    /** The most log lines a Replay keeps: its DEBUG lines and every console message ({@link #recordEverything}). */
    public static final int MAX_REPLAY_LOG_LINES = 5_000;
    private int maxLogLines = MAX_LOG_LINES;
    /** Whether the consoles' every message is kept, not only their errors. */
    private volatile boolean everyConsoleMessage;

    /**
     * For the scenario a Replay replays (ADR 0026): keeps every console message, with its level, instead of the
     * errors only, and up to {@value #MAX_REPLAY_LOG_LINES} log lines.
     */
    public synchronized void recordEverything() {
        everyConsoleMessage = true;
        maxLogLines = MAX_REPLAY_LOG_LINES;
    }

    /**
     * What a Replay recorded of its scenario beyond the usual evidence, for its report: the application's packages
     * whose DEBUG lines it keeps, and the kinds of evidence the Testing Tool left out, with why.
     */
    public record ReplayEvidence(List<String> debugPackages,
            Map<com.vaadin.testing.unified.spi.ReplayEvidence, String> leftOut) {
    }

    private volatile ReplayEvidence replayEvidence;

    public void replayEvidence(ReplayEvidence evidence) {
        this.replayEvidence = evidence;
    }

    /** What the Replay recorded of this scenario; null when it is no Replay's scenario. */
    public ReplayEvidence replayEvidence() {
        return replayEvidence;
    }
    private int windows = 1;
    private int newSessions = 1;
    private volatile String scenario;
    private volatile boolean scenarioAuthored;
    private volatile String evidenceDir;
    private long durationNanos = -1;
    /** The session of each window, by window name ("" for the first): snapshots and trace groups. */
    private final Map<String, AdapterSession> sessions = new ConcurrentHashMap<>();
    private volatile Path snapshotDir;
    private int snapshots;

    /** The most snapshots one test keeps: a long test doesn't fill the disk. */
    public static final int MAX_SNAPSHOTS = 200;
    /** Where snapshots go, inside the test's evidence directory. */
    public static final String SNAPSHOT_DIR = "steps";

    // ---------------------------------------------------------------- Replay

    /**
     * Where a Replay holds the test thread (ADR 0026): told before each User Step or Backend Step starts, around
     * each User Task and Backend Step, and after an entry failed. Called on the test thread, outside any frame and
     * outside the recorder's lock, so it may block and may run Unified API calls such as {@code describe()}.
     */
    public interface Holds {
        /**
         * A User Step or Backend Step is about to start.
         *
         * @param index the index it will get, {@code "3"} or {@code "2.1"}
         * @param text what it will do, as far as it is known before it runs
         * @param backend whether it is a Backend Step
         * @param target what the step's lookup finds right now, without acting and without waiting; null when the
         *        step singles out nothing, such as a navigation or a Backend Step
         * @param code the step's own call as Java the Unified Console reads ({@code
         *        page.find(UnifiedButton.class).withText("Save").click()}); null, or a supplier of null, when it
         *        can't be written so
         * @return true when other code already ran in the step's place, recorded as this step: the step's own
         *         call then returns without running (#907); false to run it
         */
        boolean before(String index, Supplier<String> text, boolean backend,
                Supplier<List<com.vaadin.testing.unified.UnifiedElement>> target, Supplier<String> code);

        /** A User Task or Backend Step has started; the entries recorded until it ends are inside it. */
        void groupStarted(Group group);

        /** A User Task or Backend Step has ended, passed or failed. */
        void groupEnded(Group group);

        /**
         * A User Step or Backend Step failed.
         *
         * @param bypassable whether the step can be moved past without running it: a step that returns a value the
         *        test needs (a Wrapper getter) can't
         * @return what the recorder does next
         */
        AfterFailure failed(String index, Throwable error, boolean bypassable);
    }

    /** What the recorder does after a step failed, as a Replay answers it (ADR 0026, #908). */
    public enum AfterFailure {
        /** The failure goes on. */
        FAILS,
        /**
         * The Replay holds before the same step: the recorder keeps the failed entry and asks {@link Holds#before}
         * again at its index. When it runs again, its new entry takes the failed one's place, marked retried; when
         * {@code before} answers that it doesn't run, the failed entry stays, marked bypassed.
         */
        HELD_BEFORE_IT,
        /**
         * Code the Replay ran in the held step's place failed: the recorder keeps the failed entry as the held
         * step's, as {@link #HELD_BEFORE_IT} does, and the failure goes on to the Replay, which stays held.
         */
        FAILS_TO_THE_REPLAY
    }

    private volatile Holds holds;

    /**
     * In a Replay, the entry of the step that failed while held and that the Replay holds before (#908): the last
     * entry of its container until the step runs again, whose entry takes its place, or is bypassed. Null otherwise.
     */
    private Entry heldFailed;

    /** Lets a Replay hold the test thread between entries; null: no Replay. */
    public void holds(Holds holds) {
        this.holds = holds;
    }

    /** The lookup of the User Step about to start, for a Replay to spotlight: {@link #aim}. */
    private final ThreadLocal<Supplier<List<com.vaadin.testing.unified.UnifiedElement>>> aimed = new ThreadLocal<>();

    /**
     * The User Step about to start on this thread acts on or checks what {@code lookup} finds: a Replay held before
     * it runs the lookup, without acting, to spotlight its target (#763). Called just before the step's outermost
     * call; inside a running step, nothing.
     */
    public void aim(Supplier<List<com.vaadin.testing.unified.UnifiedElement>> lookup) {
        aim(lookup, null);
    }

    /**
     * {@link #aim(Supplier)}, with the step's own call as Java the Unified Console reads (#907), for a Replay to
     * show, simulate and compare with an edit. {@code code} is only asked for while the step's call is on the
     * stack, so it may walk the stack.
     */
    public void aim(Supplier<List<com.vaadin.testing.unified.UnifiedElement>> lookup, Supplier<String> code) {
        if (frame.get() == null && holds != null) {
            aimed.set(lookup);
            coded.set(code);
        }
    }

    /** The code of the User Step about to start, for a Replay: {@link #aim(Supplier, Supplier)}. */
    private final ThreadLocal<Supplier<String>> coded = new ThreadLocal<>();

    /** The aim of the step starting now, which no later step inherits. */
    private Supplier<List<com.vaadin.testing.unified.UnifiedElement>> takeAim() {
        Supplier<List<com.vaadin.testing.unified.UnifiedElement>> lookup = aimed.get();
        aimed.remove();
        if (lookup == null) {
            return null;
        }
        return () -> unrecorded(lookup);
    }

    /** The code of the step starting now, which no later step inherits; never throws. */
    private Supplier<String> takeCode() {
        Supplier<String> code = coded.get();
        coded.remove();
        if (code == null) {
            return null;
        }
        return () -> {
            try {
                return code.get();
            } catch (RuntimeException e) {
                return null;
            }
        };
    }

    /**
     * In a Replay, marks the step at {@code index} as edited: {@code code} ran in place of the test's own (ADR 0026,
     * #907). Its {@code user-steps.json} entry says so.
     */
    public synchronized void edited(String index, String code) {
        Step step = stepAt(root.children, index);
        if (step != null) {
            step.edited = code;
        }
    }

    /** The index the next entry recorded at this level gets. */
    private synchronized String nextIndexHere() {
        Group container = current();
        return isLastOf(container, heldFailed) ? index(heldFailed) : container.peekIndex();
    }

    private static boolean isLastOf(Group container, Entry entry) {
        return entry != null && !container.children.isEmpty()
                && container.children.get(container.children.size() - 1) == entry;
    }

    private static String index(Entry entry) {
        return switch (entry) {
            case Step step -> step.index;
            case Group group -> group.index;
            case Gap gap -> null;
        };
    }

    /**
     * Before an entry is added to {@code container}: a step that failed while held and runs again takes its failed
     * entry's place, with the same index and number. True when it did: the new entry is a retry.
     */
    private boolean replaceHeldFailed(Group container) {
        Entry failed = heldFailed;
        heldFailed = null;
        if (!isLastOf(container, failed)) {
            return false;
        }
        container.children.remove(container.children.size() - 1);
        container.numbered--;
        steps -= stepsIn(failed);
        logsOf.remove(failed);
        readsAfter.remove(failed);
        if (last == failed) {
            last = container.children.isEmpty() ? null : container.children.get(container.children.size() - 1);
        }
        return true;
    }

    private static int stepsIn(Entry entry) {
        return switch (entry) {
            case Step step -> 1;
            case Group group -> group.children.stream().mapToInt(StepRecorder::stepsIn).sum();
            case Gap gap -> 0;
        };
    }

    /** True when a Replay already ran other code in the step's place: the step's own call then doesn't run. */
    private boolean holdBefore(Supplier<Phrase> phrase, boolean backend, String name) {
        return holdBefore(phrase, backend, name, takeAim(), takeCode());
    }

    /**
     * {@link #holdBefore(Supplier, boolean, String)} with the step's aim and code taken already: a step held before
     * again after it failed keeps those of its first attempt (#908).
     */
    private boolean holdBefore(Supplier<Phrase> phrase, boolean backend, String name,
            Supplier<List<com.vaadin.testing.unified.UnifiedElement>> target, Supplier<String> code) {
        Holds h = holds;
        if (h == null) {
            return false;
        }
        boolean replaced;
        try {
            replaced = h.before(nextIndexHere(), backend ? () -> BACKEND_PREFIX + name : () -> {
                try {
                    return mask(phrase.get().render());
                } catch (RuntimeException e) {
                    return "";
                }
            }, backend, backend ? null : target, backend ? null : code);
        } catch (Throwable t) {
            // ended while held: a failed entry stays as it is
            synchronized (this) {
                heldFailed = null;
            }
            throw t;
        }
        if (replaced) {
            synchronized (this) {
                // nothing ran in the failed step's place: it was bypassed
                switch (heldFailed) {
                    case Step step -> step.bypassed = true;
                    case Group group -> group.bypassed = true;
                    case null, default -> { }
                }
                heldFailed = null;
            }
        }
        return replaced;
    }

    /**
     * A step failed: true when a Replay holds before it again, to run it again or bypass it (#908); false when its
     * failure goes on.
     */
    private boolean heldBeforeAgain(Entry failed, Throwable error, boolean bypassable) {
        Holds h = holds;
        String index = failed == null ? null : index(failed);
        if (h == null || index == null) {
            return false;
        }
        AfterFailure next = h.failed(index, error, bypassable);
        if (next != AfterFailure.FAILS) {
            synchronized (this) {
                heldFailed = failed;
            }
        }
        return next == AfterFailure.HELD_BEFORE_IT;
    }

    @SuppressWarnings("unchecked")
    private static <E extends Throwable> RuntimeException rethrow(Throwable t) throws E {
        throw (E) t;
    }

    // ---------------------------------------------------------------- recording

    /**
     * A Wrapper default method called through its proxy. It becomes a User Step when it is the outermost call
     * and acted through Auto-Wait ({@link #action}) or is a void non-getter; a call that only read becomes a
     * "read" step when it fails, and is counted as a read otherwise ({@link #read()}).
     */
    public Object wrapperCall(Supplier<Phrase> action, Supplier<Phrase> read, boolean voidAction, String window,
            Body<Object> body) throws Throwable {
        return wrapperCall(action, read, voidAction, false, window, body);
    }

    /**
     * {@code filter}: the call is a custom filter, returning a Wrapper. One that rejects its argument before it read
     * the page, such as a pattern a browser would read otherwise (#1166), is no User Step: it fails as a plain call.
     */
    public Object wrapperCall(Supplier<Phrase> action, Supplier<Phrase> read, boolean voidAction, boolean filter,
            String window, Body<Object> body) throws Throwable {
        if (frame.get() != null) {
            return body.run();
        }
        // a Replay can hold before a void Wrapper method only: a getter is known to be a User Step at its end, and
        // is held before only once it failed (#908)
        Supplier<Phrase> heldPhrase = null;
        Supplier<List<com.vaadin.testing.unified.UnifiedElement>> target = voidAction ? takeAim() : null;
        Supplier<String> code = voidAction ? takeCode() : null;
        aimed.remove();
        coded.remove();
        while (true) {
            ViewDiff.View before = null;
            if (voidAction || heldPhrase != null) {
                if (holdBefore(heldPhrase == null ? action : heldPhrase, false, null, target, code)) {
                    return null;
                }
                before = voidAction ? viewBeforeAction(window, false) : null;
            }
            Frame f = new Frame();
            f.window = window;
            frame.set(f);
            started(f);
            // a void Wrapper method is a User Step whatever it does; a getter is known to be one only at the end
            AdapterSession traced = voidAction ? traceStart(window, () -> action.get().render()) : null;
            Object result = null;
            Step added = null;
            Step failed = null;
            Throwable failure = null;
            try {
                result = body.run();
                if (f.acted || voidAction) {
                    added = add(f, action.get(), window, null);
                } else if (f.read) {
                    countRead();
                    readTarget(window, null, () -> read.get().target());
                }
            } catch (Throwable t) {
                failure = t;
                if (!(filter && t instanceof IllegalArgumentException && !f.acted && !f.read)) {
                    failed = add(f, f.acted || voidAction ? action.get() : read.get(), window, t);
                    added = failed;
                }
            } finally {
                ended(f);
                frame.remove();
                traceEnd(traced);
                view(added);
                if (voidAction) {
                    actionEnded(window, failed == null ? added : null, before);
                }
            }
            if (failure != null) {
                // a getter's value is the test's: it can be run again, never bypassed
                if (heldBeforeAgain(failed, failure, voidAction)) {
                    heldPhrase = f.acted || voidAction ? action : read;
                    continue;
                }
                throw failure;
            }
            recordFollowUps(f, window);
            return result;
        }
    }

    /**
     * A User Step that follows the running one once it passes, such as {@code open “users”} after a click on a link
     * that navigated: what the user saw happen, recorded as {@code navigate(..)} records it. Outside a User Step, it
     * is recorded at once.
     */
    public void followedBy(Supplier<Phrase> phrase, String window) {
        Frame current = frame.get();
        if (current != null) {
            current.followUps.add(phrase);
        } else {
            step(phrase, window, false, () -> null);
        }
    }

    private void recordFollowUps(Frame f, String window) {
        for (Supplier<Phrase> phrase : f.followUps) {
            step(phrase, window, false, () -> null);
        }
    }

    // ---------------------------------------------------------------- log lines

    /**
     * A line was logged. It belongs to the User Step that is running; between steps, to the entry before, whose
     * late effect it most likely is. Lines are attributed by time: a background thread's line shows under the step
     * during which it was logged, whatever caused it.
     */
    public synchronized void logged(LogLine line) {
        if (++logLines > maxLogLines) {
            return;
        }
        if (takenOverAt != null) {
            // a Replay taken over (#937): the person's exploring caused it, not the step that ran last
            logsWhileExploring.add(line);
            return;
        }
        if (running != null) {
            logsOfRunning.add(line);
        } else {
            attach(line);
        }
    }

    private void attach(LogLine line) {
        if (last == null) {
            logsBeforeFirstEntry.add(line);
        } else {
            logsOf.computeIfAbsent(last, e -> new ArrayList<>()).add(line);
        }
    }

    private synchronized void started(Frame f) {
        running = f;
    }

    /** The frame's lines go to the entry it recorded, which is the last one; a frame that only read, to the one before. */
    private synchronized void ended(Frame f) {
        if (running == f) {
            running = null;
            logsOfRunning.forEach(this::attach);
            logsOfRunning.clear();
        }
    }

    // ---------------------------------------------------------------- a Replay taken over (#937)

    /**
     * One moment of a Replay taken over (ADR 0026, #937): the page settled after the person's hand actions, or the
     * Replay ended.
     *
     * @param at when it was recorded
     * @param handActions the hand actions since the moment before; 0 when there were none (lines logged meanwhile)
     * @param screenshot the page then, relative to the evidence directory ({@code steps/taken-over-1.png}); null
     *        without one
     * @param changes what changed on the page since the moment before, as View Changes; null when not read
     * @param logs the log lines and console messages since the moment before
     */
    public record Moment(java.time.Instant at, int handActions, String screenshot, List<String> changes,
            List<LogLine> logs) {
    }

    /** In a Replay, the steps before which the page was used by hand while held, in order (#905). */
    private final java.util.Set<String> handActionsBefore = new java.util.LinkedHashSet<>();
    /** In a Replay, who drove it last: {@code person} or {@code agent} (#905); null outside a Replay. */
    private volatile String driver;

    /** In a Replay, the page was used by hand while held before the step at {@code index} (#905). */
    public synchronized void handActionsBefore(String index) {
        handActionsBefore.add(index);
    }

    /** The steps before which the page was used by hand while held, in order. */
    public synchronized List<String> handActionsBefore() {
        return List.copyOf(handActionsBefore);
    }

    /** In a Replay, who drives now (#905). */
    public void driver(String side) {
        driver = side;
    }

    /** Who drove the Replay last; null outside a Replay. */
    public String driver() {
        return driver;
    }

    private volatile List<java.util.Map<String, String>> conversation = List.of();

    /** The Replay's conversation (#905), each entry's at, from, kind and text, for its report. */
    public void conversation(List<java.util.Map<String, String>> entries) {
        conversation = List.copyOf(entries);
    }

    public List<java.util.Map<String, String>> conversation() {
        return conversation;
    }

    /** The index of the entry a Replay was taken over before; null when it wasn't. */
    private volatile String takenOverAt;
    private java.time.Instant takenOverSince;
    private final List<Moment> moments = new ArrayList<>();
    private final List<LogLine> logsWhileExploring = new ArrayList<>();
    /** The page at the last moment, which the next one's changes start from; test thread only. */
    private ViewDiff.View exploredView;

    /** The most moments one Replay taken over keeps: an exploration left open doesn't fill the disk. */
    public static final int MAX_MOMENTS = 500;

    /**
     * The Replay was taken over before the entry at {@code index} (#937): what is logged from now on goes to the
     * exploration's moments. On the test thread.
     */
    public void takenOver(String index) {
        // what the consoles got so far belongs to the steps that ran
        sessions.forEach((window, session) -> console(session));
        ViewDiff.View view = viewer == null ? null : take(null);
        synchronized (this) {
            takenOverSince = java.time.Instant.now();
            takenOverAt = index;
        }
        exploredView = view;
    }

    /**
     * Records one moment of the exploration (#937): the log lines and console messages since the last one, and,
     * when {@code withPage}, the page's screenshot and View Changes once the person acted or the page changed.
     * Nothing when nothing happened since the last moment. On the test thread.
     *
     * @return whether a moment was recorded
     */
    public boolean explored(int handActions, boolean withPage) {
        if (takenOverAt == null) {
            return false;
        }
        sessions.forEach((window, session) -> console(session));
        List<String> changes = null;
        String screenshot = null;
        AdapterSession page = sessions.get("");
        if (withPage && page != null) {
            ViewDiff.View now = viewer == null ? null : take(null);
            if (now != null && exploredView != null) {
                ViewDiff diff = ViewDiff.between(exploredView, now, null, this::mask);
                changes = diff.changes().isEmpty() && diff.notRead().isEmpty() ? List.of()
                        : diff.listed().stream().map(this::mask).toList();
            }
            if (now != null) {
                exploredView = now;
            }
            boolean changed = changes == null || !changes.isEmpty();
            if (handActions > 0 || changed) {
                screenshot = screenshot(page);
            }
        }
        synchronized (this) {
            boolean nothing = handActions <= 0 && logsWhileExploring.isEmpty() && (changes == null || changes.isEmpty());
            if (nothing || moments.size() >= MAX_MOMENTS) {
                return false;
            }
            moments.add(new Moment(java.time.Instant.now(), Math.max(handActions, 0), screenshot,
                    changes == null ? null : List.copyOf(changes), List.copyOf(logsWhileExploring)));
            logsWhileExploring.clear();
            return true;
        }
    }

    /** The page as a screenshot into the snapshots' directory, named for the next moment; null when it can't be. */
    private String screenshot(AdapterSession page) {
        Path dir = snapshotDir;
        if (dir == null) {
            return null;
        }
        String name;
        synchronized (this) {
            name = "taken-over-" + (moments.size() + 1) + ".png";
        }
        try {
            java.nio.file.Files.createDirectories(dir);
            page.screenshot(dir.resolve(name));
            return SNAPSHOT_DIR + "/" + name;
        } catch (java.io.IOException | RuntimeException | LinkageError e) {
            return null; // the screenshot is a help, never a reason to stop the exploration
        }
    }

    /** The index of the entry the Replay was taken over before (#937); null when it wasn't. */
    public String takenOverAt() {
        return takenOverAt;
    }

    /** When the Replay was taken over; null when it wasn't. */
    public synchronized java.time.Instant takenOverSince() {
        return takenOverSince;
    }

    /** The exploration's moments, in the order they happened (#937); empty when the Replay wasn't taken over. */
    public synchronized List<Moment> moments() {
        return List.copyOf(moments);
    }

    /** The lines logged since the last moment: none once the Replay ended, which records a last moment. */
    public synchronized List<LogLine> logsWhileExploring() {
        return List.copyOf(logsWhileExploring);
    }

    /** The lines logged during or after an entry, before the next one. */
    public synchronized List<LogLine> logs(Entry entry) {
        return List.copyOf(logsOf.getOrDefault(entry, List.of()));
    }

    /** The lines logged before the test's first entry. */
    public synchronized List<LogLine> logsBeforeFirstEntry() {
        return List.copyOf(logsBeforeFirstEntry);
    }

    /** How many lines were logged beyond {@link #MAX_LOG_LINES} and left out. */
    public synchronized int logLinesLeftOut() {
        return Math.max(0, logLines - maxLogLines);
    }

    /**
     * {@code hasNoErrors()} doesn't count an error line whose text this finds; the line still shows under its
     * entry ({@code vaadin.testing.user-steps.ignored-errors}, ADR 0023).
     */
    public synchronized void ignoreErrors(java.util.regex.Pattern ignored) {
        this.ignoredErrors = ignored;
    }

    /**
     * Every error logged so far that counts, in order: the application's ERROR lines and the browsers' console
     * errors, without the ignored ones ({@link #ignoreErrors}). The windows' consoles are read first.
     */
    public List<LogLine> errors() {
        sessions.forEach((window, session) -> console(session));
        synchronized (this) {
            List<LogLine> errors = new ArrayList<>();
            logsBeforeFirstEntry.stream().filter(this::counts).forEach(errors::add);
            collectErrors(root.children, errors);
            logsOfRunning.stream().filter(this::counts).forEach(errors::add);
            return errors;
        }
    }

    private boolean counts(LogLine line) {
        return line.isError() && (ignoredErrors == null || !ignoredErrors.matcher(line.text()).find());
    }

    private void collectErrors(List<Entry> entries, List<LogLine> errors) {
        for (Entry entry : entries) {
            logsOf.getOrDefault(entry, List.of()).stream().filter(this::counts).forEach(errors::add);
            if (entry instanceof Group group) {
                collectErrors(group.children, errors);
            }
        }
    }

    /** The errors the session's browser console got since they were last read; in a Replay, every message. */
    private void console(AdapterSession session) {
        try {
            if (everyConsoleMessage) {
                for (com.vaadin.testing.unified.spi.ConsoleMessage message : session.consoleMessages()) {
                    logged(new LogLine(LogLine.CONSOLE, message.level(), null, message.text(), null));
                }
                return;
            }
            for (String error : session.consoleErrors()) {
                logged(new LogLine(LogLine.CONSOLE, "ERROR", null, error, null));
            }
        } catch (RuntimeException | LinkageError e) {
            // the console is a help, never a reason to fail the test
        }
    }

    /**
     * The test read a value from a component: a Unified Element's getter, or a Wrapper getter built on a Testing
     * Tool's access. A read is no User Step and is listed nowhere; the recorder only counts the reads that
     * follow each entry ({@link #readsAfter}), so the reports can tell a scenario that reads a value after its
     * last action, to assert on it in plain Java, from one that checks nothing. Reads inside a User Step, such
     * as the getters an assertion polls, are part of that step and not counted.
     */
    public void read() {
        read(null, null);
    }

    /**
     * {@link #read()} of a component: outside any User Step, the read's Step Target is recorded too, as an
     * assertion's, for the Assertion Statuses (ADR 0027, #830).
     *
     * @param target the component read; null when it is none
     * @param window the window it was read in
     */
    public void read(Supplier<StepTarget> target, String window) {
        Frame current = frame.get();
        if (current == null) {
            countRead();
            if (target != null) {
                readTarget(window, null, target);
            }
        } else if (!current.step) {
            current.read = true;
        }
    }

    private synchronized void countRead() {
        if (last == null) {
            readsBeforeFirstEntry++;
        } else {
            readsAfter.merge(last, 1, Integer::sum);
        }
    }

    /** How many values the test read after this entry and before the next one, outside any User Step. */
    public synchronized int readsAfter(Entry entry) {
        return readsAfter.getOrDefault(entry, 0);
    }

    /** How many values the test read before its first entry. */
    public synchronized int readsBeforeFirstEntry() {
        return readsBeforeFirstEntry;
    }

    /**
     * A user action. Inside an open frame, it marks the frame as having acted; otherwise it is a User Step of
     * its own (a Unified Element action, a grid row action, navigation).
     */
    public <T> T action(Supplier<Phrase> phrase, String window, Body<T> body) {
        Frame current = frame.get();
        if (current != null) {
            current.acted = true;
            return sneaky(body);
        }
        return step(phrase, window, true, body);
    }

    public void action(Supplier<Phrase> phrase, String window, Runnable body) {
        action(phrase, window, () -> {
            body.run();
            return null;
        });
    }

    /** A retrying assertion: always its own User Step, unless it runs inside another frame. */
    public <T> T check(Supplier<Phrase> phrase, String window, Supplier<T> body) {
        if (frame.get() != null) {
            return body.get();
        }
        return step(phrase, window, false, true, body::get);
    }

    private <T> T step(Supplier<Phrase> phrase, String window, boolean action, Body<T> body) {
        return step(phrase, window, action, false, body);
    }

    /**
     * A User Step of its own; an action's takes the view before it, for the View Diffs, and a check that passed reads
     * its Step Target, for the Assertion Statuses.
     */
    private <T> T step(Supplier<Phrase> phrase, String window, boolean action, boolean check, Body<T> body) {
        Supplier<List<com.vaadin.testing.unified.UnifiedElement>> target = takeAim();
        Supplier<String> code = takeCode();
        while (true) {
            if (holdBefore(phrase, false, null, target, code)) {
                return null;
            }
            ViewDiff.View before = action ? viewBeforeAction(window, opensFirstPage(phrase, window)) : null;
            Frame f = new Frame();
            f.step = true;
            f.window = window;
            frame.set(f);
            started(f);
            AdapterSession traced = traceStart(window, () -> phrase.get().render());
            T result = null;
            Step added = null;
            Step failed = null;
            Throwable failure = null;
            try {
                result = sneaky(body);
                added = add(f, phrase.get(), window, null);
            } catch (Throwable t) {
                failure = t;
                failed = add(f, phrase.get(), window, t);
                added = failed;
            } finally {
                ended(f);
                frame.remove();
                traceEnd(traced);
                view(added);
                if (action) {
                    actionEnded(window, failed == null ? added : null, before);
                }
                if (check && failed == null && added != null) {
                    Step passed = added;
                    readTarget(window, passed, () -> passed.phrase().target());
                }
            }
            if (failure != null) {
                if (heldBeforeAgain(failed, failure, true)) {
                    continue;
                }
                throw rethrow(failure);
            }
            recordFollowUps(f, window);
            return result;
        }
    }

    // ---------------------------------------------------------------- View Diffs (ADR 0027)

    /** Takes the view of a window's page for the View Diffs. */
    public interface Viewer {
        /**
         * The view of the page in {@code window} (null for the test's first), whose session is {@code session}.
         * Called on the test thread, outside any User Step and outside the recorder's lock; reads only.
         */
        ViewDiff.View take(String window, AdapterSession session);
    }

    /**
     * The action of a window whose View Diff ends at the next view of that window, with the view before it, and the
     * reads since, which that next view resolves.
     */
    private static final class Pending {
        final Step step;
        final ViewDiff.View before;
        final AssertionReads.Act act;
        final List<AssertionReads.Unresolved> reads = new ArrayList<>();

        Pending(Step step, ViewDiff.View before, AssertionReads.Act act) {
            this.step = step;
            this.before = before;
            this.act = act;
        }
    }

    /** Each window's actions and the reads after them, in order, for the Assertion Statuses ("" for the first). */
    private final Map<String, List<Object>> timelines = new ConcurrentHashMap<>();

    private volatile Viewer viewer;
    private final Map<String, Pending> pending = new ConcurrentHashMap<>();

    /**
     * Turns View Diffs on (ADR 0027): a view just before each action User Step, and when the test method returns
     * ({@link #testReturned}), each action's View Diff from the view before it to the next. Null turns them off: no
     * view at all.
     */
    public void viewDiffs(Viewer viewer) {
        this.viewer = viewer;
    }

    /** Whether View Diffs are on. */
    public boolean viewDiffs() {
        return viewer != null;
    }

    /** At most this many Templates no User Step acted in are read in one view, with {@link #allTemplates}. */
    public static final int MAX_OTHER_TEMPLATES = 10;

    private volatile boolean allTemplates;

    /**
     * {@code vaadin.testing.view-diffs.templates=all} (#1000): the View Diffs also read inside the page's Templates
     * no User Step acted in, at most {@value #MAX_OTHER_TEMPLATES}, so a change only inside one is seen.
     */
    public void allTemplates(boolean all) {
        this.allTemplates = all;
    }

    /** Whether the View Diffs read inside every Template on the page, not only those a User Step acted in. */
    public boolean allTemplates() {
        return allTemplates;
    }

    /**
     * Just before an action User Step in {@code window}: the view, which ends the window's last action's View Diff
     * and begins this one's. Null when View Diffs are off or the view can't be read.
     *
     * @param opensFirstPage whether the action opens the window's first page ({@link #opensFirstPage}): the view is
     *        then of no page the test saw, and its Unnamed Controls are not reported
     */
    private ViewDiff.View viewBeforeAction(String window, boolean opensFirstPage) {
        if (viewer == null || frame.get() != null) {
            return null;
        }
        ViewDiff.View view = take(window);
        if (!opensFirstPage) {
            unnamed(view);
        }
        end(window, view);
        return view;
    }

    /**
     * Whether an action is the first in its window and opens a page: what the Testing Tool shows before it is not the
     * test's, Browserless the root view, a browser a blank page (#1204).
     */
    private boolean opensFirstPage(Supplier<Phrase> phrase, String window) {
        if (viewer == null || frame.get() != null || acted.contains(window == null ? "" : window)) {
            return false;
        }
        Phrase action = phrase.get();
        return "open".equals(action.verb()) && action.target() == null;
    }

    /** Each Unnamed Control already reported in this test: its Flow node, else its kind and what it says. */
    private final Set<Object> unnamedSeen = ConcurrentHashMap.newKeySet();
    /** The Unnamed Controls of a view taken before any User Step, for the first one. */
    private final List<String> unnamedBeforeFirstStep = new ArrayList<>();

    /**
     * The Unnamed Controls of a View Diff view not reported yet in this test, under the step that view follows: the
     * last action, else the last step, else the first step to come (ADR 0038).
     */
    private void unnamed(ViewDiff.View view) {
        if (view == null) {
            return;
        }
        for (com.vaadin.testing.unified.internal.FindableView.ViewComponent c : view.whole().components()) {
            String line = c.unnamedLine();
            if (line == null || !unnamedSeen.add(c.key() != null ? c.key() : line)) {
                continue;
            }
            LastAction action = lastAction;
            Step after = action != null ? action.step() : lastStep(entries());
            if (after != null) {
                after.unnamed.add(mask(line));
            } else {
                synchronized (unnamedBeforeFirstStep) {
                    unnamedBeforeFirstStep.add(mask(line));
                }
            }
        }
    }

    /** The last User Step in these entries, groups entered; null for none. */
    private static Step lastStep(List<Entry> entries) {
        for (int i = entries.size() - 1; i >= 0; i--) {
            Step step = entries.get(i) instanceof Step s ? s
                    : entries.get(i) instanceof Group g ? lastStep(g.children()) : null;
            if (step != null) {
                return step;
            }
        }
        return null;
    }

    /** Every Unnamed Control the test reported, in the order first seen (ADR 0038). */
    public List<String> unnamed() {
        List<String> all = new ArrayList<>();
        collectUnnamed(entries(), all);
        return all;
    }

    private static void collectUnnamed(List<Entry> entries, List<String> all) {
        for (Entry entry : entries) {
            if (entry instanceof Step step) {
                all.addAll(step.unnamed);
            } else if (entry instanceof Group group) {
                collectUnnamed(group.children(), all);
            }
        }
    }

    /** The view of the window's page; null when there is none or it can't be read. */
    private ViewDiff.View take(String window) {
        Viewer v = viewer;
        AdapterSession session = sessions.get(window == null ? "" : window);
        if (v == null || session == null) {
            return null;
        }
        try {
            return unrecorded(() -> v.take(window, session));
        } catch (RuntimeException | LinkageError e) {
            return null; // the View Diff is a help, never a reason to fail the test
        }
    }

    /** Ends the window's last action's View Diff at {@code view}; without a view, that action gets none. */
    private void end(String window, ViewDiff.View view) {
        Pending last = pending.remove(window == null ? "" : window);
        if (last != null && view != null) {
            // what is inside a Template is compared when both views read it (#943)
            List<ViewDiff.View> both = ViewDiff.View.comparable(last.before, view);
            last.step.viewDiff = ViewDiff.between(both.get(0), both.get(1), last.step.phrase(), this::mask);
            last.step.viewBefore = both.get(0);
            last.step.viewAfter = both.get(1);
            List<Object> timeline = timeline(window);
            synchronized (last) {
                ViewDiff.View before = both.get(0).masked(this::mask);
                ViewDiff.View after = both.get(1).masked(this::mask);
                for (AssertionReads.Unresolved read : last.reads) {
                    timeline.add(AssertionReads.resolve(read.check(), read.target(), before, after, this::mask));
                }
            }
        }
    }

    private List<Object> timeline(String window) {
        return timelines.computeIfAbsent(window == null ? "" : window,
                w -> java.util.Collections.synchronizedList(new ArrayList<>()));
    }

    /** The last action of the test that passed, in any window, with the view before it; null for none yet. */
    private volatile LastAction lastAction;

    /** @param first whether it was the first action in its window, whose view before it the test never saw */
    private record LastAction(Step step, String window, ViewDiff.View before, boolean first) {}

    /** The windows an action has ended in ("" for the first window). */
    private final Set<String> acted = ConcurrentHashMap.newKeySet();

    /**
     * An action ended: when it passed, its View Diff waits for the next view of its window, and its Step Target,
     * found in the view before it, reads a component's appearance.
     */
    private void actionEnded(String window, Step passed, ViewDiff.View before) {
        boolean first = acted.add(window == null ? "" : window);
        if (passed != null) {
            lastAction = new LastAction(passed, window, before, first);
        }
        if (passed != null && before != null) {
            StepTarget target = passed.phrase().target();
            AssertionReads.Act act = new AssertionReads.Act(passed, target == null ? null
                    : AssertionReads.resolve(null, target, null, before.whole().masked(this::mask), this::mask));
            timeline(window).add(act);
            pending.put(window == null ? "" : window, new Pending(passed, before, act));
        } else {
            pending.remove(window == null ? "" : window);
        }
    }

    /**
     * A check that passed, or a getter read outside any User Step, read this Step Target: the next view of the
     * window resolves it. Without an action waiting for its View Diff, nothing.
     */
    private void readTarget(String window, Step check, Supplier<StepTarget> target) {
        Pending last = pending.get(window == null ? "" : window);
        if (last == null) {
            return;
        }
        StepTarget read;
        try {
            read = target.get();
        } catch (RuntimeException e) {
            return; // the Assertion Status is a help, never a reason to fail the test
        }
        if (read != null) {
            synchronized (last) {
                last.reads.add(new AssertionReads.Unresolved(check, read));
            }
        }
    }

    /** A Backend Step starts in the window: the action waiting for its View Diff gets no Assertion Status. */
    private void backendStarted(String window) {
        Pending last = pending.get(window == null ? "" : window);
        if (last != null) {
            last.act.backendAfter = true;
        }
    }

    /**
     * The test method returned: one view of each window whose last action waits for its View Diff. A failed test
     * doesn't call this, so a failure takes no view.
     */
    public void testReturned() {
        if (viewer == null) {
            return;
        }
        for (String window : List.copyOf(pending.keySet())) {
            ViewDiff.View view = take(window.isEmpty() ? null : window);
            unnamed(view);
            end(window.isEmpty() ? null : window, view);
        }
        timelines.values().forEach(timeline -> {
            synchronized (timeline) {
                AssertionReads.judge(timeline);
                timeline.stream().filter(AssertionReads.Act.class::isInstance)
                        .forEach(act -> suggest(((AssertionReads.Act) act).step));
            }
        });
        timelines.clear();
    }

    /**
     * The assertion suggested for each of the action's View Changes no assertion reads (#831), on the Findable
     * View's lookups, computed from the views its View Diff compares, which are then let go. No round trip.
     */
    private void suggest(Step step) {
        ViewDiff.View before = step.viewBefore;
        ViewDiff.View after = step.viewAfter;
        step.viewBefore = null;
        step.viewAfter = null;
        AssertionStatus status = step.assertionStatus;
        if (status == null || status.noAssertion().isEmpty() || before == null || after == null) {
            return;
        }
        ViewDiff.View maskedBefore = before.masked(this::mask);
        ViewDiff.View maskedAfter = after.masked(this::mask);
        List<String> suggestions = new ArrayList<>();
        for (ViewDiff.ViewChange change : status.noAssertion()) {
            String suggestion;
            try {
                suggestion = SuggestedAssertions.of(change, maskedBefore, maskedAfter, this::mask);
            } catch (RuntimeException e) {
                suggestion = null; // a suggestion is a help, never a reason to fail the test
            }
            suggestions.add(suggestion);
        }
        step.assertionStatus = status.withSuggestions(suggestions);
    }

    /**
     * The findings of the Assertion Statuses (ADR 0027, #830), in the order of their User Steps: each action that is
     * Partly asserted, Not asserted or Changed nothing, and each Misplaced Assertion. Reported, never failing the
     * test; empty until the test method returned, and for a test that didn't pass.
     */
    public synchronized List<AssertionStatus.Finding> assertionFindings() {
        List<AssertionStatus.Finding> findings = new ArrayList<>();
        visit(root.children, entry -> {
            if (!(entry instanceof Step step)) {
                return;
            }
            AssertionStatus status = step.assertionStatus;
            if (status != null && status.status().findingKind() != null) {
                findings.add(new AssertionStatus.Finding(status.status().findingKind(), step,
                        mask(step.phrase.render()) + ": " + status.text()));
            }
            if (step.misplacedAfter != null) {
                findings.add(new AssertionStatus.Finding(AssertionStatus.MISPLACED_ASSERTION, step,
                        mask(step.phrase.render()) + ": "
                                + AssertionStatus.misplaced(mask(step.misplacedAfter.phrase.render()))));
            }
        });
        return findings;
    }

    /**
     * The view taken just before the window's last action that passed, while its View Diff waits for the next view;
     * null when there is none: what a failure compares its own view with (#832).
     */
    public ViewDiff.View viewBeforeLastAction(String window) {
        Pending last = pending.get(window == null ? "" : window);
        return last == null ? null : last.before;
    }

    /**
     * {@code Changed by} (#832): gives the failure the View Diff of the last action that passed before it, from the
     * view before that action to {@code failureView}, the view the failure takes of the test's first window for
     * {@code failure.view.txt}. None when View Diffs are off, no action passed before the failure, there is no view
     * before it, or it was in another window, whose page the failure's view is not of. None either when it was the
     * window's first action, such as the test's first {@code navigate}: the view before it is of what the Testing
     * Tool showed before the test opened a page, Browserless a root view, a browser a blank page.
     */
    public void changedBy(UnifiedAssertionError failure, ViewDiff.View failureView) {
        LastAction last = lastAction;
        if (viewer == null || failureView == null || last == null || last.before() == null || last.window() != null
                || last.first() || last.step().number >= numberOf(failure)) {
            return;
        }
        Step step = last.step();
        // the check's target gone by the failure, such as a notification that closed while it waited: the page
        // while it was there (#1072)
        ViewDiff.View shown = failure.parts().viewWhileShown();
        ViewDiff.View after = shown != null ? shown : failureView;
        failure.parts().changedBy(new FailureParts.ChangedBy(step.number, step.index(), step.phrase().render(),
                ViewDiff.between(last.before(), after, step.phrase(), this::mask)));
    }

    /**
     * The view of the test's first window, taken while a check waits on a target it found but not yet as expected:
     * {@link #changedBy}'s view if the target is gone by the failure (#1072). Null when View Diffs are off, the
     * check is in another window, or the view can't be read.
     */
    public ViewDiff.View viewWhileChecking(String window) {
        return viewer == null || window != null ? null : take(null);
    }

    /** The User Step number of the step that failed; past every step for a failure outside any. */
    private static int numberOf(UnifiedAssertionError failure) {
        Integer number = failure.parts().stepNumber();
        return number == null ? Integer.MAX_VALUE : number;
    }

    /**
     * The View Changes of the action with this index so far, as {@code user-steps.txt} lists them under it
     * ({@link ViewDiff#listed()}, masked): the Unified Console's {@code changes} (#829). An action whose View Diff
     * still waits for the next action is compared with the page as it is now, one more view, which ends nothing.
     * Null when it is no action that passed, View Diffs are off, or no view can be read.
     */
    public List<String> viewChangesSoFar(String index) {
        Step step = stepAt(entries(), index);
        if (step == null) {
            return null;
        }
        ViewDiff diff = step.viewDiff;
        if (diff == null) {
            Map.Entry<String, Pending> waiting = pending.entrySet().stream()
                    .filter(e -> e.getValue().step == step).findFirst().orElse(null);
            ViewDiff.View now = waiting == null ? null : take(waiting.getKey().isEmpty() ? null : waiting.getKey());
            diff = now == null ? null : ViewDiff.between(waiting.getValue().before, now, step.phrase(), this::mask);
        }
        // an action whose only change is the one it states lists nothing: it changed something (#830)
        return diff == null || diff.onlyStated() ? null
                : diff.listed().stream().map(this::mask).toList();
    }

    private static Step stepAt(List<Entry> entries, String index) {
        for (Entry entry : entries) {
            if (entry instanceof Step step && step.index().equals(index)) {
                return step;
            }
            if (entry instanceof Group group) {
                Step inside = stepAt(group.children(), index);
                if (inside != null) {
                    return inside;
                }
            }
        }
        return null;
    }

    /** A call the recorder can't see into, e.g. {@code waitUntil(..)}: one gap, whatever runs inside. */
    public void opaque(String reason, String window, Runnable body) {
        if (frame.get() != null) {
            body.run();
            return;
        }
        Frame f = new Frame();
        f.step = true;
        frame.set(f);
        started(f);
        Throwable failure = null;
        try {
            body.run();
        } catch (Throwable t) {
            failure = t;
            throw t;
        } finally {
            frame.remove();
            Gap gap = gap(reason, window, f.callSite, failure == null);
            if (failure != null) {
                gap.error = failure;
            }
            ended(f);
        }
    }

    /**
     * Records that the test entered the Escape Hatch, or another call the recorder can't see, outside any
     * Unified API call. Consecutive calls of the same kind add up to one gap.
     */
    public void gap(String reason, String window) {
        if (frame.get() == null) {
            gap(reason, window, CallSite.here(), true);
        }
    }

    private synchronized Gap gap(String reason, String window, CallSite callSite, boolean mergeable) {
        Group container = current();
        if (mergeable && !container.children.isEmpty()
                && container.children.get(container.children.size() - 1) instanceof Gap last
                && last.reason.equals(reason) && last.error == null && java.util.Objects.equals(last.window, window)) {
            last.count++;
            this.last = last;
            return last;
        }
        Gap gap = new Gap(reason, window, callSite);
        gap.count = 1;
        container.children.add(gap);
        this.last = gap;
        return gap;
    }

    /** {@code page.step(name, userSteps)}: a step group around what the body records. Nests without limit. */
    public void group(String name, String window, Runnable body) {
        group(name, window, body, false);
    }

    /** {@code page.backendStep(name, work)}: a Backend Step, recorded like a step group (ADR 0024). */
    public void backend(String name, String window, Runnable work) {
        group(name, window, work, true);
    }

    private void group(String name, String window, Runnable body, boolean backend) {
        CallSite callSite = CallSite.here();
        while (true) {
            if (backend) {
                if (holdBefore(null, true, name)) {
                    return;
                }
                backendStarted(window);
            }
            Group group;
            synchronized (this) {
                Group container = current();
                boolean retried = replaceHeldFailed(container);
                group = new Group(container.nextIndex(), name, window, callSite, backend);
                group.retried = retried;
                container.children.add(group);
                open.push(group);
                last = group;
            }
            long t0 = System.nanoTime();
            AdapterSession traced = traceStart(window, () -> name);
            Holds h = holds;
            if (h != null) {
                h.groupStarted(group);
            }
            try {
                body.run();
                return;
            } catch (Throwable t) {
                group.status = Status.FAILED;
                group.error = t;
            } finally {
                traceEnd(traced);
                group.durationNanos = System.nanoTime() - t0;
                synchronized (this) {
                    open.remove(group);
                }
                if (h != null) {
                    h.groupEnded(group);
                }
            }
            // a Backend Step is held before again as a whole; a User Task's failure was its failed step's
            if (backend && !(group.error instanceof ReplayEnded) && heldBeforeAgain(group, group.error, true)) {
                continue;
            }
            throw rethrow(group.error);
        }
    }

    private synchronized Step add(Frame f, Phrase given, String window, Throwable error) {
        Phrase phrase = f.targetName == null || given.target() == null || given.target().name() != null ? given
                : given.withTarget(given.target().withName(f.targetName));
        // the Vaadin 8 Testing Tool matched the Step Target by a stand-in name (ADR 0034): where it came from
        String nameFrom = phrase.target() == null ? null
                : com.vaadin.testing.unified.spi.StandInNameSource.matchedNameFrom(f.target).orElse(null);
        if (nameFrom != null) {
            phrase = phrase.withTarget(phrase.target().withNameFrom(nameFrom));
        }
        Group container = current();
        boolean retried = replaceHeldFailed(container);
        Step step = new Step(container.nextIndex(), ++steps, phrase, window, f.callSite);
        step.retried = retried;
        step.layout = f.layout;
        if (steps == 1) {
            // the Unnamed Controls of a view taken before any User Step: under the first
            synchronized (unnamedBeforeFirstStep) {
                step.unnamed.addAll(unnamedBeforeFirstStep);
                unnamedBeforeFirstStep.clear();
            }
        }
        last = step;
        step.durationNanos = System.nanoTime() - f.start;
        Long video = videoStartNanos;
        if (video != null) {
            step.videoStartMillis = Math.max(0, (f.start - video) / 1_000_000);
            step.videoBox = f.videoBox;
        }
        if (error != null) {
            step.status = Status.FAILED;
            step.error = error;
            step.target = f.target;
            List<CallSite> path = new ArrayList<>();
            for (Iterator<Group> it = open.descendingIterator(); it.hasNext();) {
                CallSite site = it.next().callSite;
                if (site != null) {
                    path.add(site);
                }
            }
            if (f.callSite != null) {
                path.add(f.callSite);
            }
            step.codePath = List.copyOf(path);
            if (error instanceof UnifiedAssertionError unified && !unified.parts().hasFailedStep()) {
                FailureParts parts = unified.parts();
                parts.failedStep(step.number, this::stepCount, phrase.render());
                List<String> chain = new ArrayList<>();
                for (Iterator<Group> it = open.descendingIterator(); it.hasNext();) {
                    chain.add(it.next().name);
                }
                parts.stepChain(chain);
                completeFailure(unified, step.codePath);
            }
        }
        container.children.add(step);
        snapshot(step, f.target);
        AdapterSession session = sessions.get(step.window == null ? "" : step.window);
        if (session != null) {
            console(session);
        }
        return step;
    }

    /**
     * Thrown on the test thread when a Replay ends before the test does ({@code end}, the idle timeout): a Backend
     * Step it unwinds through is not held again.
     */
    public interface ReplayEnded {
    }

    // ---------------------------------------------------------------- snapshots and trace groups

    /** The session the steps of this window run in: the first window's under null. */
    public void session(String window, AdapterSession session) {
        sessions.put(window == null ? "" : window, session);
    }

    /** The test's Base URL, which {@code hasNoRequestsOutside(..)} lets the pages request (#1131); null: none set. */
    private volatile String baseUrl;

    /** Sets the test's Base URL, for {@code hasNoRequestsOutside(..)} (#1131). */
    public void baseUrl(String url) {
        this.baseUrl = url;
    }

    /** The test's Base URL, as {@link #baseUrl(String)} set it; null when none was set. */
    public String baseUrl() {
        return baseUrl;
    }

    /**
     * Every URL the browsers of the test's windows requested since the test started, once each: the first window's
     * first, in the order it requested them (#1131). A Testing Tool that can't tell throws
     * {@link UnsupportedOperationException}.
     */
    public List<String> requestedUrls() {
        java.util.Set<String> urls = new java.util.LinkedHashSet<>();
        AdapterSession first = sessions.get("");
        if (first != null) {
            urls.addAll(first.requestedUrls());
        }
        sessions.forEach((window, session) -> {
            if (!window.isEmpty()) {
                urls.addAll(session.requestedUrls());
            }
        });
        return List.copyOf(urls);
    }

    /** Turns snapshots on: one per User Step, into this directory, up to {@value #MAX_SNAPSHOTS}. */
    public void snapshotsInto(Path directory) {
        this.snapshotDir = directory;
    }

    /**
     * Turns the Findable View after every User Step on, for a Replay (ADR 0026): written by {@code view} into
     * {@code directory} as {@code <number>.view.txt}, up to {@value #MAX_SNAPSHOTS}, and kept as rows for the
     * console page's snapshots ({@link #viewAfter}, #902).
     *
     * @param view the Findable View of the test's page as it is now; called on the test thread, outside any User
     *        Step and outside the recorder's lock
     */
    public void viewsInto(Path directory, Supplier<com.vaadin.testing.unified.internal.FindableView.TextAndRows> view) {
        this.viewDir = directory;
        this.view = view;
    }

    private volatile Path viewDir;
    private volatile Supplier<com.vaadin.testing.unified.internal.FindableView.TextAndRows> view;
    private final java.util.concurrent.atomic.AtomicInteger views = new java.util.concurrent.atomic.AtomicInteger();
    /** The Findable View as rows after each User Step that ran, by its index; the last attempt's after a retry. */
    private final Map<String, com.vaadin.testing.unified.internal.FindableView.Rows> viewsAfter =
            new ConcurrentHashMap<>();

    /** The Findable View after the step, when they are on; one that can't be read is left out. */
    private void view(Step step) {
        Path dir = viewDir;
        Supplier<com.vaadin.testing.unified.internal.FindableView.TextAndRows> describe = view;
        if (step == null || dir == null || describe == null || views.get() >= MAX_SNAPSHOTS) {
            return;
        }
        try {
            com.vaadin.testing.unified.internal.FindableView.TextAndRows read = unrecorded(describe);
            java.nio.file.Files.createDirectories(dir);
            Path file = dir.resolve(String.format(java.util.Locale.ROOT, "%03d", step.number) + ".view.txt");
            java.nio.file.Files.writeString(file, read.text(), java.nio.charset.StandardCharsets.UTF_8);
            views.incrementAndGet();
            step.view = dir.getFileName() + "/" + file.getFileName();
            viewsAfter.put(step.index(), read.rows());
        } catch (Exception | LinkageError e) {
            // evidence is a help, never a reason to fail the test
        }
    }

    /**
     * The page as it was right after the User Step with this index ran, as the Findable View's rows (#902), with the
     * test's secrets masked as they are now; after a step that ran again, its last attempt's. Null when no view was
     * kept: the views are off ({@link #viewsInto}), it is no User Step (a Backend Step, a User Task), it hasn't run,
     * or its view couldn't be read. Safe to call from any thread.
     */
    public com.vaadin.testing.unified.internal.FindableView.Rows viewAfter(String index) {
        com.vaadin.testing.unified.internal.FindableView.Rows rows = index == null ? null : viewsAfter.get(index);
        return rows == null ? null : rows.masked(this::mask);
    }

    /** Whether {@link #viewAfter} has a view for this index; takes no lock, for the console's status. */
    public boolean hasViewAfter(String index) {
        return index != null && viewsAfter.containsKey(index);
    }

    /** The step's snapshot, from its window's session. A snapshot that can't be taken is left out. */
    private void snapshot(Step step, com.vaadin.testing.unified.UnifiedElement target) {
        Path dir = snapshotDir;
        AdapterSession session = sessions.get(step.window == null ? "" : step.window);
        if (dir == null || session == null || snapshots >= MAX_SNAPSHOTS) {
            return;
        }
        try {
            java.nio.file.Files.createDirectories(dir);
            com.vaadin.testing.unified.spi.Evidence evidence = session.writeStepSnapshot(dir,
                    String.format(java.util.Locale.ROOT, "%03d", step.number), target);
            List<Path> files = evidence.files();
            step.highlight = evidence.highlight();
            if (!files.isEmpty()) {
                snapshots++;
                step.snapshot = SNAPSHOT_DIR + "/" + files.get(0).getFileName();
                maskTextFiles(files);
            }
        } catch (Exception | LinkageError e) {
            // evidence is a help, never a reason to fail the test
        }
    }

    /** Opens a trace group for a User Step or Task on a session that traces its steps; the session, or null. */
    private AdapterSession traceStart(String window, Supplier<String> text) {
        AdapterSession session = sessions.get(window == null ? "" : window);
        if (session == null) {
            return null;
        }
        try {
            if (!session.tracesSteps()) {
                return null;
            }
            session.stepStarted(mask(text.get()));
            return session;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static void traceEnd(AdapterSession session) {
        if (session != null) {
            try {
                session.stepEnded();
            } catch (RuntimeException e) {
                // the trace misses a group end; the test goes on
            }
        }
    }

    // ---------------------------------------------------------------- failures

    /**
     * Names the test the recorder belongs to, for the failures it completes: the scenario, and the test's evidence
     * directory as the failure shows it.
     */
    private com.vaadin.testing.unified.ViewportSize viewport;
    private boolean viewportFixed;

    /**
     * The Viewport the test ran at, for its reports: {@code fixed} when the test declares it with {@code @Viewport},
     * so a Viewport Comparison leaves it out. Not called without a browser.
     */
    public void viewport(com.vaadin.testing.unified.ViewportSize size, boolean fixed) {
        this.viewport = size;
        this.viewportFixed = fixed;
        viewportChanged(null, size);
    }

    /** Each window's Viewport now ("" for the first window). */
    private final Map<String, com.vaadin.testing.unified.ViewportSize> currentViewports =
            new java.util.concurrent.ConcurrentHashMap<>();

    /** A window's Viewport changed, or a window opened at one. */
    public void viewportChanged(String window, com.vaadin.testing.unified.ViewportSize size) {
        currentViewports.put(window == null ? "" : window, size);
    }

    /** The window's Viewport now; null without a browser. */
    public com.vaadin.testing.unified.ViewportSize currentViewport(String window) {
        return currentViewports.get(window == null ? "" : window);
    }

    /** The Viewport the test ran at; null without a browser. */
    public com.vaadin.testing.unified.ViewportSize viewport() {
        return viewport;
    }

    /** Whether the test declares its Viewport. */
    public boolean viewportFixed() {
        return viewportFixed;
    }

    private String browser;
    /** When the Video Walkthrough began, on {@link System#nanoTime()}'s clock; null without one (ADR 0036). */
    private volatile Long videoStartNanos;
    /** Why no Video Walkthrough was recorded though it was asked for; null otherwise. */
    private String videoMissing;
    private Integer invocation;
    private Revision revision;
    private boolean parityCheck;

    /** The test records a Video Walkthrough, whose first frame showed at {@code startNanos} (ADR 0036). */
    public void video(long startNanos) {
        this.videoStartNanos = startNanos;
        this.videoMissing = null;
    }

    /** A Video Walkthrough was asked for and is not recorded, for this reason. */
    public void videoMissing(String reason) {
        this.videoStartNanos = null;
        this.videoMissing = reason;
    }

    /** Whether the test records a Video Walkthrough. */
    public boolean videoRecorded() {
        return videoStartNanos != null;
    }

    /** Why a Video Walkthrough asked for is not recorded; null when it is, or none was asked for. */
    public String videoMissing() {
        return videoMissing;
    }

    /** The browser the test ran in, as a failure message names it ({@code chromium}); not called without one. */
    public void browser(String name) {
        this.browser = name == null || name.isBlank() ? null : name;
    }

    /** The browser the test ran in; null without one. */
    public String browser() {
        return browser;
    }

    /** The n-th run of a parameterized or repeated test, the {@code [n]} of its evidence directory; null otherwise. */
    public void invocation(Integer n) {
        this.invocation = n;
    }

    /** The n-th run of a parameterized or repeated test; null otherwise. */
    public Integer invocation() {
        return invocation;
    }

    /** Whether the test is marked {@code @ParityCheck}, on its method or a class it is in (ADR 0035). */
    public void parityCheck(boolean marked) {
        this.parityCheck = marked;
    }

    /** Whether the test is marked {@code @ParityCheck}. */
    public boolean parityCheck() {
        return parityCheck;
    }

    /** The code the test ran, as git names it; not called without git. */
    public void revision(Revision revision) {
        this.revision = revision;
    }

    /** The code the test ran; null without git. */
    public Revision revision() {
        return revision;
    }

    public void describeTest(String scenario, String evidenceDir) {
        describeTest(scenario, false, evidenceDir);
    }

    /**
     * {@link #describeTest(String, String)}, saying whether the test's author wrote the scenario's name
     * ({@code @DisplayName}, the method's name), which the reports then show unmasked (ADR 0014). A parameterized
     * or repeated invocation's name, built from the test's arguments, is masked like the rest.
     */
    public void describeTest(String scenario, boolean authored, String evidenceDir) {
        this.scenario = scenario;
        this.scenarioAuthored = authored;
        this.evidenceDir = evidenceDir;
    }

    /** The scenario's name as the reports show it: as written when its author wrote it, else masked. */
    public String maskScenario(String name) {
        return scenarioAuthored ? name : mask(name);
    }

    /**
     * Adds what the recording knows to a Unified failure that lacks it: the scenario, the evidence directory, the
     * code path, and the masking of secret values. Called when its User Step fails, and when the test ends for a
     * failure outside any User Step.
     */
    public void completeFailure(UnifiedAssertionError failure, List<CallSite> codePath) {
        FailureParts parts = failure.parts();
        parts.mask(this::mask);
        if (parts.scenario() == null && scenario != null) {
            parts.scenario(scenario, scenarioAuthored);
        }
        if (parts.evidenceDir() == null && evidenceDir != null) {
            parts.evidenceDir(evidenceDir);
        }
        if (parts.codePath().isEmpty() && codePath != null) {
            parts.codePath(codePath.stream().map(String::valueOf).toList());
        }
    }

    private Group current() {
        Group innermost = open.peek();
        return innermost == null ? root : innermost;
    }

    /** Whether a Unified API call is running on this thread. */
    public boolean inFrame() {
        return frame.get() != null;
    }

    // ---------------------------------------------------------------- Wrapper types

    /**
     * Runs reads that are not the test's own, such as the Findable View's: no User Step, and not counted as the
     * test's reads, even when they call a Wrapper's getters.
     */
    public <T> T unrecorded(Supplier<T> reads) {
        if (frame.get() != null) {
            return reads.get();
        }
        Frame f = new Frame();
        f.step = true;
        frame.set(f);
        try {
            return reads.get();
        } finally {
            frame.remove();
        }
    }

    /** A lookup of this Wrapper type started, in any window of the test. */
    public void wrapperUsed(Class<?> wrapperType) {
        wrapperTypes.add(wrapperType);
    }

    /**
     * The Templates a User Step acted in, per window ("" for the first), each by its lookup's description, outermost
     * first: the View Diffs read inside them from the view before that step on (#943).
     */
    private final Map<String, Map<String, com.vaadin.testing.unified.internal.LazyElement>> actedIn =
            new ConcurrentHashMap<>();

    /**
     * A User Step is about to act in these Templates, outermost first, in {@code window}: from the view before it on,
     * the View Diffs read inside them as well (#943). Only when View Diffs are on.
     */
    public void actedIn(String window, List<com.vaadin.testing.unified.internal.LazyElement> templates) {
        if (viewer == null || frame.get() != null) {
            return;
        }
        Map<String, com.vaadin.testing.unified.internal.LazyElement> own = actedIn.computeIfAbsent(
                window == null ? "" : window, w -> java.util.Collections.synchronizedMap(new LinkedHashMap<>()));
        templates.forEach(t -> own.putIfAbsent(t.describe(), t));
    }

    /**
     * At most this many plain containers a User Step named are read in one view (#1162), the ones named last: each
     * costs a few round trips in a browser.
     */
    public static final int MAX_CONTAINERS = 5;

    /**
     * The plain containers a User Step named, per window ("" for the first), each by its Step Target with its scope,
     * the one named last last: the View Diffs read their text from the view before the next action on (#1162).
     */
    private final Map<String, LinkedHashMap<String, com.vaadin.testing.unified.internal.LazyElement>> named =
            new ConcurrentHashMap<>();

    /**
     * The User Step about to start names this plain container, a {@code div}, {@code p} or other plain HTML element
     * the Findable View doesn't list, as its Step Target or its scope, in {@code window}: from the next view on, the View Diffs read the text
     * a user sees in it (#1162). At most {@value #MAX_CONTAINERS}, those named last. Only when View Diffs are on.
     *
     * @param words its Step Target with its scope, {@code container (class name “g-live”)}
     */
    public void named(String window, String words, com.vaadin.testing.unified.internal.LazyElement container) {
        if (viewer == null || frame.get() != null) {
            return;
        }
        LinkedHashMap<String, com.vaadin.testing.unified.internal.LazyElement> own = named.computeIfAbsent(
                window == null ? "" : window, w -> new LinkedHashMap<>());
        synchronized (own) {
            own.remove(words);
            own.put(words, container);
            while (own.size() > MAX_CONTAINERS) {
                own.remove(own.keySet().iterator().next());
            }
        }
    }

    /** The plain containers a User Step named in {@code window}, by their Step Targets, the one named last last. */
    public Map<String, com.vaadin.testing.unified.internal.LazyElement> namedContainers(String window) {
        LinkedHashMap<String, com.vaadin.testing.unified.internal.LazyElement> own = named.get(
                window == null ? "" : window);
        if (own == null) {
            return Map.of();
        }
        synchronized (own) {
            return new LinkedHashMap<>(own);
        }
    }

    /** The Templates a User Step acted in so far in {@code window}, by their lookups' descriptions, in order. */
    public Map<String, com.vaadin.testing.unified.internal.LazyElement> templatesActedIn(String window) {
        Map<String, com.vaadin.testing.unified.internal.LazyElement> own = actedIn.get(window == null ? "" : window);
        if (own == null) {
            return Map.of();
        }
        synchronized (own) {
            return new LinkedHashMap<>(own);
        }
    }

    /**
     * The element each Template lookup a User Step acted in last singled out, per window, by the lookup's
     * description: where the View Diffs read when the lookup matches several (#1014).
     */
    private final Map<String, Map<String, com.vaadin.testing.unified.spi.ElementFacts.Node>> pins = new ConcurrentHashMap<>();

    /**
     * The Flow state node of the element {@code template}'s lookup last singled out in {@code window}, which
     * names it on every Testing Tool as the page changes; null when it never did.
     */
    public com.vaadin.testing.unified.spi.ElementFacts.Node pinned(String window, String template) {
        Map<String, com.vaadin.testing.unified.spi.ElementFacts.Node> own = pins.get(window == null ? "" : window);
        return own == null ? null : own.get(template);
    }

    /** {@code template}'s lookup singled out the element of {@code node} in {@code window}: the View Diffs' pin. */
    public void pin(String window, String template, com.vaadin.testing.unified.spi.ElementFacts.Node node) {
        pins.computeIfAbsent(window == null ? "" : window, w -> new ConcurrentHashMap<>()).put(template, node);
    }

    /** A {@code findTemplate(..)} of this component type started, in any window of the test. */
    public void templateUsed(Class<?> templateType) {
        templateTypes.add(templateType);
    }

    /** The application's own packages, where a Template's class is looked up by its tag (ADR 0018). */
    public void applicationPackages(java.util.Collection<String> packages) {
        applicationPackages.addAll(packages);
    }

    /** The test opened this route: its package is one of the application's. */
    public void routeUsed(Class<?> route) {
        if (!route.getPackageName().isEmpty()) {
            applicationPackages.add(route.getPackageName());
        }
    }

    /** The application's own packages known so far: from the test, and the routes it opened. */
    public List<String> applicationPackages() {
        synchronized (applicationPackages) {
            return List.copyOf(applicationPackages);
        }
    }

    /** The Template classes the test has looked up with {@code findTemplate(..)} so far, first lookup first. */
    public List<Class<?>> templateTypes() {
        synchronized (templateTypes) {
            return List.copyOf(templateTypes);
        }
    }

    /** The Wrapper types the test has looked up so far, in the order of their first lookup. */
    public List<Class<?>> wrapperTypes() {
        synchronized (wrapperTypes) {
            return List.copyOf(wrapperTypes);
        }
    }

    // ---------------------------------------------------------------- secrets and windows

    /** Hides this value wherever it appears in the reports from now on, as {@value Phrase#MASK}. */
    public synchronized String secret(String value) {
        if (value != null && !value.isEmpty()) {
            secrets.add(value);
        }
        return value;
    }

    /**
     * The text with every secret value replaced by {@value Phrase#MASK}, even inside a longer word. At each position
     * the longest matching secret wins.
     */
    public synchronized String mask(String text) {
        if (text == null || secrets.isEmpty()) {
            return text;
        }
        StringBuilder masked = new StringBuilder(text.length());
        int i = 0;
        while (i < text.length()) {
            String secret = longestAt(text, i, secrets);
            if (secret != null) {
                masked.append(Phrase.MASK);
                i += secret.length();
            } else {
                masked.append(text.charAt(i++));
            }
        }
        return masked.toString();
    }

    /**
     * Masks the secrets in a Testing Tool's text evidence, in place: a {@code .txt} file, such as Browserless's
     * component tree, which starts with the page's location, hides them as the reports do. Other files are left as
     * they are.
     */
    public void maskTextFiles(List<Path> files) throws java.io.IOException {
        for (Path file : files) {
            if (file.getFileName().toString().endsWith(".txt")) {
                java.nio.file.Files.writeString(file, mask(java.nio.file.Files.readString(file)));
            }
        }
    }

    private static String longestAt(String text, int index, Set<String> candidates) {
        String longest = null;
        for (String candidate : candidates) {
            if (text.startsWith(candidate, index) && (longest == null || candidate.length() > longest.length())) {
                longest = candidate;
            }
        }
        return longest;
    }

    /** A name for another window of the test's user: "window 2". */
    public synchronized String nextWindow() {
        return "window " + (++windows);
    }

    /** A name for a window in a new session of its own: "session 2", the test's own being the first. */
    public synchronized String nextSession() {
        return "session " + (++newSessions);
    }

    // ---------------------------------------------------------------- results

    /** Ends the recording: the test's duration stops here. */
    public synchronized void finish() {
        if (durationNanos < 0) {
            durationNanos = System.nanoTime() - start;
        }
    }

    public synchronized List<Entry> entries() {
        return List.copyOf(root.children);
    }

    public Instant startedAt() {
        return startedAt;
    }

    /** From the recorder's creation to {@link #finish()}, or until now. */
    public synchronized long durationNanos() {
        return durationNanos < 0 ? System.nanoTime() - start : durationNanos;
    }

    /** How many User Steps were recorded. */
    public synchronized int stepCount() {
        return steps;
    }

    /** The User Step that threw this failure (or a failure it caused), if any. */
    /** The Step Target of the step that threw this failure, for its evidence; null when there is none. */
    public com.vaadin.testing.unified.UnifiedElement targetOf(Throwable failure) {
        Step step = stepThatThrew(failure);
        return step == null ? null : step.target;
    }

    private volatile com.vaadin.testing.unified.spi.Highlight failureHighlight;

    /** Where the failure's screenshot shows the failed step's Step Target; null without one. */
    public com.vaadin.testing.unified.spi.Highlight failureHighlight() {
        return failureHighlight;
    }

    public void failureHighlight(com.vaadin.testing.unified.spi.Highlight highlight) {
        this.failureHighlight = highlight;
    }

    private volatile List<String> failureEvidence = List.of();

    /** The failure evidence files in the test's evidence directory, by name; empty without any. */
    public List<String> failureEvidence() {
        return failureEvidence;
    }

    public void failureEvidence(List<String> names) {
        this.failureEvidence = List.copyOf(names);
    }

    /**
     * What the recording's last entry threw, for a Test Runner that doesn't pass a test's failure on; null when the last
     * entry passed, so that a failure the test caught before is never taken for the test's own.
     */
    public synchronized Throwable lastFailure() {
        if (root.children.isEmpty()) {
            return null;
        }
        return switch (root.children.get(root.children.size() - 1)) {
            case Step step -> step.error;
            case Group group -> group.error;
            case Gap gap -> gap.error;
        };
    }

    public synchronized Step stepThatThrew(Throwable failure) {
        Step[] found = { null };
        visit(root.children, entry -> {
            if (found[0] == null && entry instanceof Step step && step.error != null && causes(step.error, failure)) {
                found[0] = step;
            }
        });
        return found[0];
    }

    /**
     * The index of the entry a Replay of this failure holds before: the outermost Backend Step it passed through,
     * which a Replay runs as one unit, else the User Step that threw it, else the last entry a Replay can hold
     * before. Null when the test recorded none.
     */
    public synchronized String replayIndex(Throwable failure) {
        for (Group group : groupsThatThrew(failure)) {
            if (group.backend) {
                return group.index;
            }
        }
        Step failed = stepThatThrew(failure);
        return failed != null ? failed.index : lastHoldable(root.children);
    }

    /**
     * The index of the first entry a Replay can hold before: the first User Step or Backend Step, not counting the
     * entries inside a Backend Step. Null when the test recorded none.
     */
    public synchronized String firstHoldable() {
        return firstHoldable(root.children);
    }

    private static String firstHoldable(List<Entry> entries) {
        for (Entry entry : entries) {
            if (entry instanceof Step step) {
                return step.index;
            } else if (entry instanceof Group group) {
                String inside = group.backend ? group.index : firstHoldable(group.children);
                if (inside != null) {
                    return inside;
                }
            }
        }
        return null;
    }

    /** The index of the last User Step or Backend Step, not counting the entries inside a Backend Step. */
    private static String lastHoldable(List<Entry> entries) {
        String last = null;
        for (Entry entry : entries) {
            if (entry instanceof Step step) {
                last = step.index;
            } else if (entry instanceof Group group) {
                String inside = group.backend ? group.index : lastHoldable(group.children);
                last = inside != null ? inside : last;
            }
        }
        return last;
    }

    private volatile String replayLine;
    private volatile String scenarioReplayLine;

    /**
     * The scenario's Replay line, passed or failed, held before its first User Step or Backend Step: what each step's
     * copy button in {@code report.html} re-aims at itself (#781). Null without one.
     */
    public String scenarioReplayLine() {
        return scenarioReplayLine;
    }

    public void scenarioReplayLine(String line) {
        this.scenarioReplayLine = line;
    }

    /** The Replay line of the failed test, for {@code user-steps.json}; null without one. */
    public String replayLine() {
        return replayLine;
    }

    public void replayLine(String line) {
        this.replayLine = line;
    }

    /** The step groups the failure passed through, outermost first. */
    public synchronized List<Group> groupsThatThrew(Throwable failure) {
        List<Group> groups = new ArrayList<>();
        visit(root.children, entry -> {
            if (entry instanceof Group group && group.error != null && causes(group.error, failure)) {
                groups.add(group);
            }
        });
        return groups;
    }

    private static boolean causes(Throwable error, Throwable failure) {
        for (Throwable t = failure; t != null; t = t.getCause() == t ? null : t.getCause()) {
            if (t == error) {
                return true;
            }
        }
        return false;
    }

    private static void visit(List<Entry> entries, java.util.function.Consumer<Entry> visitor) {
        for (Entry entry : entries) {
            visitor.accept(entry);
            if (entry instanceof Group group) {
                visit(group.children, visitor);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static <T, E extends Throwable> T sneaky(Body<T> body) throws E {
        try {
            return body.run();
        } catch (Throwable t) {
            throw (E) t;
        }
    }
}
