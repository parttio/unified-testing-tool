package com.vaadin.testing.unified.internal.logs;

import com.vaadin.testing.unified.internal.steps.StepRecorder;
import com.vaadin.testing.unified.internal.steps.StepRecorder.LogLine;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Sends the application's log lines to the recorder of the test that is running, so the reports show them under
 * the User Step during which they were logged. The application runs in the test's JVM on every Testing Tool, which
 * is what makes this possible.
 * <p>
 * One hook is attached to the logging framework while any test listens: Logback when it is the SLF4J backend, else
 * {@code java.util.logging}. With one test running, every line is its own. With several running at once (parallel
 * tests in one JVM), a line belongs to the test whose thread logged it, and lines of other threads, such as a
 * server's request threads, are dropped: they can't be told apart.
 * <p>
 * A Replay also keeps the application's own lines down to DEBUG (ADR 0026): while it listens, the loggers of the
 * application's packages are set to DEBUG, and set back when it stops. A logger of the application configured
 * with a level of its own keeps it.
 */
public final class ServerLogs {
    private ServerLogs() {}

    /** Which lines are kept. */
    public enum Level { WARN, ERROR }

    /** One test listening; close it when the test ends. */
    public static final class Listening implements AutoCloseable {
        private final StepRecorder steps;
        private final Level level;
        /** The packages whose INFO and DEBUG lines are kept too: a Replay's application packages. */
        private final List<String> debugPackages;
        /** Sets the loggers of {@link #debugPackages} back to their levels. */
        private final List<Runnable> restore = new ArrayList<>();
        private final Thread thread = Thread.currentThread();

        private Listening(StepRecorder steps, Level level, Collection<String> debugPackages) {
            this.steps = steps;
            this.level = level;
            this.debugPackages = List.copyOf(debugPackages);
        }

        private boolean keeps(String lineLevel, String logger) {
            return switch (lineLevel) {
                case "ERROR" -> true;
                case "WARN" -> level == Level.WARN;
                default -> logger != null && debugPackages.stream()
                        .anyMatch(p -> logger.equals(p) || logger.startsWith(p + "."));
            };
        }

        @Override
        public void close() {
            stop(this);
        }
    }

    /** The loggers of the Unified API and the Testing Tools: their lines are about the tool, not the application. */
    private static final List<String> TOOLS = List.of("com.vaadin.testing.unified.", "com.vaadin.browserless.",
            "com.vaadin.testbench.", "com.microsoft.playwright.", "org.openqa.selenium.", "org.vaadin.addons.dramafinder.");

    private static final List<Listening> LISTENING = new CopyOnWriteArrayList<>();
    private static Hook hook;

    /** What is attached to the logging framework. */
    interface Hook {
        void detach();

        /**
         * Sets the logger of {@code packageName} to DEBUG when its level would leave DEBUG lines out, and returns
         * what sets it back. The default changes nothing.
         */
        default Runnable debug(String packageName) {
            return () -> { };
        }
    }

    /**
     * Starts sending log lines of {@code level} and above to {@code steps}, for the test of the calling thread.
     * A logging framework that can't be hooked gives a listener that hears nothing.
     */
    public static Listening start(StepRecorder steps, Level level) {
        return start(steps, level, List.of());
    }

    /**
     * {@link #start(StepRecorder, Level)}, also keeping the INFO and DEBUG lines of the loggers in
     * {@code debugPackages} (a Replay's application packages), which are set to DEBUG until it stops.
     */
    public static synchronized Listening start(StepRecorder steps, Level level, Collection<String> debugPackages) {
        Listening listening = new Listening(steps, level, debugPackages);
        LISTENING.add(listening);
        if (hook == null) {
            try {
                hook = attach();
            } catch (RuntimeException | LinkageError e) {
                hook = () -> { };
            }
        }
        for (String packageName : listening.debugPackages) {
            try {
                listening.restore.add(hook.debug(packageName));
            } catch (RuntimeException | LinkageError e) {
                // the framework won't lower it: the Replay keeps that package's warnings only
            }
        }
        return listening;
    }

    private static synchronized void stop(Listening listening) {
        if (!LISTENING.remove(listening)) {
            return;
        }
        for (Runnable restore : listening.restore.reversed()) {
            try {
                restore.run();
            } catch (RuntimeException | LinkageError e) {
                // the framework was reconfigured meanwhile: its own configuration stands
            }
        }
        if (LISTENING.isEmpty() && hook != null) {
            try {
                hook.detach();
            } catch (RuntimeException | LinkageError e) {
                // the framework was reconfigured meanwhile: nothing left to detach
            }
            hook = null;
        }
    }

    private static Hook attach() {
        try {
            if (LogbackHook.available()) {
                return LogbackHook.attach();
            }
        } catch (RuntimeException | LinkageError e) {
            // no Logback to hook, or not the one this was compiled against
        }
        return JulHook.attach();
    }

    /**
     * A line the application logged, from the thread that logged it.
     *
     * @param level {@code ERROR}, {@code WARN}, {@code INFO} or {@code DEBUG}, as the framework's level maps to them
     * @param logger the logger's name
     * @param message the formatted message
     * @param thrown the logged exception, or null
     */
    static void logged(String level, String logger, String message, Throwable thrown) {
        logged(level, logger, message, thrown == null ? null : thrown.getClass().getSimpleName(),
                thrown == null ? null : thrown.getMessage());
    }

    /**
     * Whether a line of this level may be kept, asked before formatting it: one below WARN only while a Replay
     * listens for its application's DEBUG lines.
     */
    static boolean wants(boolean belowWarn) {
        List<Listening> listening = LISTENING;
        return belowWarn ? listening.stream().anyMatch(l -> !l.debugPackages.isEmpty()) : !listening.isEmpty();
    }

    /** {@link #logged(String, String, String, Throwable)} for a framework that keeps the exception as text. */
    static void logged(String level, String logger, String message, String thrownClass, String thrownMessage) {
        List<Listening> listening = LISTENING;
        if (listening.isEmpty() || (logger != null && TOOLS.stream().anyMatch(logger::startsWith))) {
            return;
        }
        Thread thread = Thread.currentThread();
        for (Listening l : listening) {
            if ((listening.size() == 1 || l.thread == thread) && l.keeps(level, logger)) {
                String first = thrownMessage == null ? "" : thrownMessage.lines().findFirst().orElse("");
                String simple = thrownClass == null ? null : thrownClass.substring(thrownClass.lastIndexOf('.') + 1);
                l.steps.logged(new LogLine(LogLine.SERVER, level, logger, message,
                        simple == null ? null : first.isEmpty() ? simple : simple + ": " + first));
            }
        }
    }
}
