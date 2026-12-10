package com.vaadin.testing.unified.internal.console;

import com.vaadin.testing.unified.internal.steps.Revision;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.TreeMap;

/**
 * The Replay line of a failed scenario (ADR 0026): one self-contained build command that runs the scenario again and
 * holds it before the failing step.
 *
 * @param runner the plugin that ran the test, whose form the line takes
 * @param testClass the test class's binary name, {@code demo.EditPersonIT}
 * @param testMethod the test method's name
 * @param invocation the n-th run of a parameterized or repeated test; null otherwise
 * @param step the index of the User Step or Backend Step to hold before, {@code 3} or {@code 2.1}
 * @param tool the Testing Tool, lower case
 * @param browser the browser the test ran in; null without one
 * @param viewport the run's Viewport as {@code vaadin.testing.viewport} takes it; null when the test fixes its own
 * @param commit the commit CI ran; null outside CI
 * @param junitTimeout whether a JUnit timeout applies to the test, which the line switches off
 * @param settings the {@code vaadin.testing.*} settings the run got with {@code -D}
 * @param result how the run ended: {@code failed:<index>} at a User Step, {@code failed} outside one, or
 *        {@code passed}; a line from CI carries it, with the tool and browser, as {@code vaadin.testing.replay.origin},
 *        since the Replay has no evidence of that run to read its verdict from. Null to leave it out.
 */
public record ReplayLine(Runner runner, String testClass, String testMethod, Integer invocation, String step,
        String tool, String browser, String viewport, String commit, boolean junitTimeout,
        Map<String, String> settings, String result) {

    /** Without the run's result: no {@code vaadin.testing.replay.origin}. */
    public ReplayLine(Runner runner, String testClass, String testMethod, Integer invocation, String step,
            String tool, String browser, String viewport, String commit, boolean junitTimeout,
            Map<String, String> settings) {
        this(runner, testClass, testMethod, invocation, step, tool, browser, viewport, commit, junitTimeout, settings,
                null);
    }

    /** The plugin that ran the test. */
    public enum Runner {
        SUREFIRE, FAILSAFE, GRADLE;

        /**
         * Which plugin runs the tests of this JVM, from its system properties: a Gradle test worker, else a Surefire
         * or Failsafe fork, told apart by where its booter sends the reports ({@code failsafe-reports}). Without a
         * fork to ask (an IDE, {@code forkCount=0}), Failsafe's naming convention for the test class decides.
         */
        public static Runner of(Properties system, String testClass) {
            if (system.getProperty("org.gradle.test.worker") != null) {
                return GRADLE;
            }
            Optional<String> reports = booterReportsDirectory(system.getProperty("sun.java.command", ""));
            if (reports.isPresent()) {
                return Path.of(reports.get()).getFileName().toString().contains("failsafe") ? FAILSAFE : SUREFIRE;
            }
            String simple = testClass.substring(testClass.lastIndexOf('.') + 1);
            return simple.startsWith("IT") || simple.endsWith("IT") || simple.endsWith("ITCase") ? FAILSAFE : SUREFIRE;
        }

        /**
         * The {@code reportsDirectory} in a Surefire booter's properties: its command is {@code surefirebooter.jar
         * <dir> <id> <properties files…>}, the files in {@code <dir>}.
         */
        private static Optional<String> booterReportsDirectory(String command) {
            String[] words = command.split(" ");
            if (words.length < 4 || !words[0].contains("surefirebooter")) {
                return Optional.empty();
            }
            for (int i = 3; i < words.length; i++) {
                Path file = Path.of(words[1], words[i]);
                if (!Files.isRegularFile(file)) {
                    continue;
                }
                Properties booter = new Properties();
                try (Reader in = Files.newBufferedReader(file, StandardCharsets.ISO_8859_1)) {
                    booter.load(in);
                } catch (IOException | RuntimeException e) {
                    continue;
                }
                String reports = booter.getProperty("reportsDirectory");
                if (reports != null && !reports.isBlank()) {
                    return Optional.of(reports);
                }
            }
            return Optional.empty();
        }
    }

    /** The build command, in one line. */
    public String command() {
        String simpleClass = testClass.substring(testClass.lastIndexOf('.') + 1);
        StringBuilder line = new StringBuilder(switch (runner) {
            case SUREFIRE -> "mvn test -Dtest=" + quoted(simpleClass + "#" + testMethod);
            // -Dtest=None: no Surefire test runs before it, since each would be held by the Replay settings too
            case FAILSAFE -> "mvn verify -Dit.test=" + quoted(simpleClass + "#" + testMethod)
                    + " -Dtest=None -Dsurefire.failIfNoSpecifiedTests=false";
            case GRADLE -> "./gradlew test --tests " + quoted(testClass + "." + testMethod);
        });
        set(line, REPLAY_STEP, step);
        set(line, "vaadin.testing.replay.invocation", invocation == null ? null : invocation.toString());
        set(line, "vaadin.testing.replay.commit", commit);
        set(line, REPLAY_ORIGIN, commit == null || result == null ? null
                : tool + (browser == null ? "" : "/" + browser) + "," + result);
        set(line, TOOL, tool);
        String browserKey = "vaadin.testing." + tool + ".browser";
        set(line, browserKey, browser);
        set(line, VIEWPORT, viewport);
        set(line, "junit.jupiter.execution.timeout.mode", junitTimeout ? "disabled" : null);
        new TreeMap<>(settings).forEach((key, value) -> {
            if (!key.startsWith(REPLAY_SETTINGS) && !key.equals(TOOL) && !key.equals(VIEWPORT)
                    && !key.equals(browserKey) && MACHINE_PATHS.stream().noneMatch(key::endsWith)) {
                set(line, key, value);
            }
        });
        return line.toString();
    }

    /**
     * The same Replay line, holding before another User Step or Backend Step of its scenario (#781): each step's copy
     * button in {@code report.html} takes the scenario's line this way. The step setting comes right after the test's
     * name, before any carried setting, so only its first occurrence is the line's own.
     *
     * @param line a line {@link #command()} built
     * @param step the index to hold before, {@code 3} or {@code 2.1}
     */
    public static String atStep(String line, String step) {
        return line.replaceFirst(" -D" + java.util.regex.Pattern.quote(REPLAY_STEP) + "=\\S+",
                java.util.regex.Matcher.quoteReplacement(" -D" + REPLAY_STEP + "=" + shell(step)));
    }

    /**
     * The step a Replay line holds before: the first {@code vaadin.testing.replay.step} in it, the line's own (#782).
     * Empty when it names none.
     */
    public static Optional<String> step(String line) {
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile(" -D" + java.util.regex.Pattern.quote(REPLAY_STEP) + "=('?)([0-9.]+)\\1(?:\\s|$)")
                .matcher(line);
        return m.find() ? Optional.of(m.group(2)) : Optional.empty();
    }

    // ---------------------------------------------------------------- running a scenario again with more evidence

    /** The evidence a scenario can be run again with, from {@code report.html} (#1028). */
    public enum Evidence {
        /** A Video Walkthrough (ADR 0036): {@code vaadin.testing.video=on}, on Playwright. */
        VIDEO("vaadin.testing.video", "on", true),
        /** A snapshot after every User Step: {@code vaadin.testing.user-steps.snapshots=true}, on the same tool. */
        SNAPSHOTS("vaadin.testing.user-steps.snapshots", "true", false),
        /** Playwright's trace: {@code vaadin.testing.playwright.trace=on}, on Playwright. */
        TRACE("vaadin.testing.playwright.trace", "on", true);

        private final String key;
        private final String value;
        private final boolean playwright;

        Evidence(String key, String value, boolean playwright) {
            this.key = key;
            this.value = value;
            this.playwright = playwright;
        }

        /** Whether it is recorded on Playwright only, so the line switches the Testing Tool to it. */
        public boolean needsPlaywright() {
            return playwright;
        }
    }

    /**
     * A scenario's Replay line made into a plain run of that scenario with {@code evidence} on (#1028): no Replay
     * setting and no JUnit timeout switched off, since nothing is held; the evidence's setting, in place of any value
     * the line carried; and for evidence Playwright alone records, the Testing Tool switched to Playwright, without
     * the other tool's browser, so Playwright's default browser runs it. The test filter, the Viewport and the
     * carried settings stay. A parameterized test runs every invocation: only a Replay picks one.
     *
     * @param line a line {@link #command()} built, held before any step
     */
    public static String withEvidence(String line, Evidence evidence) {
        String plain = plain(line);
        if (evidence.needsPlaywright()) {
            Optional<String> tool = tool(plain);
            if (tool.isPresent() && !tool.get().equals("playwright")) {
                plain = remove(plain, java.util.regex.Pattern.quote("vaadin.testing." + tool.get() + ".browser"));
            }
            plain = replace(plain, TOOL, "playwright");
        }
        return replace(plain, evidence.key, evidence.value);
    }

    /**
     * A scenario's Replay line made into a plain run of that scenario: no Replay setting, and no JUnit timeout
     * switched off, since nothing is held. The Review Server's Recheck (ADR 0040).
     *
     * @param line a line {@link #command()} built
     */
    public static String plain(String line) {
        String plain = remove(line, java.util.regex.Pattern.quote(REPLAY_SETTINGS) + "[A-Za-z.-]+");
        return remove(plain, java.util.regex.Pattern.quote("junit.jupiter.execution.timeout.mode"));
    }

    /**
     * A scenario's Replay line made into a run of every test its plugin runs, with the run's settings: {@link #plain}
     * without the test filter, and without the Viewport when {@code viewport} is false (the scenarios of the run
     * differ in it). The Review Server's Recheck everything (ADR 0040).
     *
     * @param line a line {@link #command()} built
     */
    public static String wholeRun(String line, boolean viewport) {
        String run = plain(line);
        run = remove(run, java.util.regex.Pattern.quote("it.test"));
        run = run.replace(" -Dtest=None -Dsurefire.failIfNoSpecifiedTests=false", "");
        run = remove(run, "test");
        run = run.replaceFirst(" --tests (?:" + WORD + ")(?=\\s|$)", "");
        return viewport ? run : remove(run, java.util.regex.Pattern.quote(VIEWPORT));
    }

    // ---------------------------------------------------------------- rechecking runs compared (#1057)

    /**
     * The line that runs scenarios again on two Testing Tools and compares the runs, from disk (#1057): {@code first}
     * as a plain run into its own evidence directory, then {@code second} into another, compared with the first's
     * through {@code vaadin.testing.user-steps.compare-dir}, so that the second run's report holds the comparison.
     * The two are joined by {@code ;}: the second runs when a test of the first fails.
     *
     * @param first the reference's line, a line {@link #command()} built (Vaadin 8 in a Parity Check)
     * @param second the line of the Testing Tool compared with it
     */
    public static String onBoth(String first, String second) {
        String a = plain(first);
        String b = plain(second);
        String dirA = recheckDir(a, tool(a).orElse("first"));
        String dirB = recheckDir(b, tool(b).orElse("second"));
        if (dirA.equals(dirB)) {
            dirB = dirB + "-compared";
        }
        return replace(a, EVIDENCE_DIR, dirA) + "; " + replace(replace(b, EVIDENCE_DIR, dirB), COMPARE_DIR, dirA);
    }

    /**
     * The line that runs scenarios again at each Viewport of a Viewport Comparison and compares the runs with
     * {@code CompareRuns}, from disk (#1057): the line once per size, each into its own evidence directory, then
     * {@code CompareRuns} over them into {@code unified-recheck/viewports}, whose {@code report.html} opens on them.
     *
     * @param line a line {@link #command()} built
     * @param sizes the Viewports, the widest first
     */
    public static String atViewports(String line, List<com.vaadin.testing.unified.ViewportSize> sizes) {
        String plain = plain(line);
        List<String> runs = new java.util.ArrayList<>();
        List<String> dirs = new java.util.ArrayList<>();
        for (com.vaadin.testing.unified.ViewportSize size : sizes) {
            String value = (size.name().isEmpty() ? "" : size.name() + ":") + size.width() + "x" + size.height();
            String dir = recheckDir(plain, "viewport-" + (size.name().isEmpty() ? size.width() + "x" + size.height()
                    : size.name()));
            dirs.add(dir);
            runs.add(replace(replace(plain, VIEWPORT, value), EVIDENCE_DIR, dir));
        }
        String out = recheckDir(plain, "viewports");
        String args = "--out " + out + " " + String.join(" ", dirs);
        runs.add(plain.startsWith("./gradlew ")
                ? "java -cp '<the unified-test-api jar>' " + COMPARE_RUNS + " " + args
                : "mvn exec:java -Dexec.mainClass=" + COMPARE_RUNS + " -Dexec.classpathScope=test -Dexec.args="
                        + shell(args));
        return String.join("; ", runs);
    }

    /** Where a recheck of runs compared writes a run's evidence: under the build's own output directory. */
    static String recheckDir(String line, String name) {
        return (line.startsWith("./gradlew ") ? "build" : "target") + "/unified-recheck/" + name;
    }

    private static final String EVIDENCE_DIR = "vaadin.testing.evidence-dir";
    private static final String COMPARE_DIR = "vaadin.testing.user-steps.compare-dir";
    private static final String COMPARE_RUNS = "com.vaadin.testing.unified.report.CompareRuns";

    /**
     * The words of a line as {@link #command()} writes them, for a program to run without a shell: split at spaces,
     * each single-quoted part taken as it is, with {@code '\''} for a quote.
     *
     * @throws IllegalArgumentException for a quote left open
     */
    public static List<String> words(String line) {
        List<String> words = new java.util.ArrayList<>();
        StringBuilder word = new StringBuilder();
        boolean quoted = false, any = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (quoted) {
                if (c == '\'') {
                    quoted = false;
                } else {
                    word.append(c);
                }
            } else if (c == '\'') {
                quoted = true;
                any = true;
            } else if (c == '\\' && i + 1 < line.length() && line.charAt(i + 1) == '\'') {
                word.append('\'');
                i++;
                any = true;
            } else if (c == ' ') {
                if (any || word.length() > 0) {
                    words.add(word.toString());
                }
                word.setLength(0);
                any = false;
            } else {
                word.append(c);
                any = true;
            }
        }
        if (quoted) {
            throw new IllegalArgumentException("a quote left open: " + line);
        }
        if (any || word.length() > 0) {
            words.add(word.toString());
        }
        return words;
    }

    /**
     * The Testing Tool a line runs on, {@code selenium}; empty when it names none.
     *
     * @param line a line {@link #command()} built
     */
    public static Optional<String> tool(String line) {
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile(" -D" + java.util.regex.Pattern.quote(TOOL) + "=(" + WORD + ")").matcher(line);
        return m.find() ? Optional.of(m.group(1)) : Optional.empty();
    }

    /** One shell word as {@link #shell} writes it: single-quoted, with {@code '\''} for a quote, or bare. */
    private static final String WORD = "'[^']*'(?:\\\\''[^']*')*|\\S+";

    /** The line without each {@code -D<key>=<word>} whose key matches {@code keyPattern}. */
    private static String remove(String line, String keyPattern) {
        return line.replaceAll(" -D" + keyPattern + "=(?:" + WORD + ")(?=\\s|$)", "");
    }

    /** The line with {@code -D<key>=<value>} where the key was, or at its end. */
    private static String replace(String line, String key, String value) {
        String setting = " -D" + key + "=" + shell(value);
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile(" -D" + java.util.regex.Pattern.quote(key) + "=(?:" + WORD + ")(?=\\s|$)").matcher(line);
        if (!m.find()) {
            return line + setting;
        }
        String first = line.substring(0, m.start()) + setting;
        return first + remove(line.substring(m.end()), java.util.regex.Pattern.quote(key));
    }

    private static final String REPLAY_STEP = "vaadin.testing.replay.step";
    private static final String REPLAY_ORIGIN = "vaadin.testing.replay.origin";
    /** What every Replay setting's name starts with: {@code vaadin.testing.replay.}. */
    private static final String REPLAY_SETTINGS = REPLAY_STEP.substring(0, REPLAY_STEP.lastIndexOf('.') + 1);
    private static final String TOOL = "vaadin.testing.tool";
    /**
     * The endings of the settings that are paths on the machine that ran, which the Replay's machine has elsewhere or
     * not at all: the evidence directory (often the POM's own), the Base Run's and the compared run's directories,
     * and a browser's executable.
     */
    private static final List<String> MACHINE_PATHS = List.of(".evidence-dir", ".baseline-dir", ".compare-dir",
            ".executable");
    private static final String VIEWPORT = "vaadin.testing.viewport";

    private static void set(StringBuilder line, String key, String value) {
        if (value != null) {
            line.append(" -D").append(key).append('=').append(shell(value));
        }
    }

    /** The value as one shell word: as it is when nothing in it is special to the shell, else single-quoted. */
    private static String shell(String value) {
        return value.matches("[A-Za-z0-9_.,:/=@%+-]+") ? value : quoted(value);
    }

    private static String quoted(String value) {
        return "'" + value.replace("'", "'\\''") + "'";
    }

    // ---------------------------------------------------------------- the commit CI ran

    /**
     * What a Replay of a CI failure says when this checkout isn't the commit CI ran, or has uncommitted changes: it
     * warns and carries on, never refuses. Empty when the checkout is that commit, unchanged.
     *
     * @param ranOnCi the {@code vaadin.testing.replay.commit} of the line, a commit or its first digits
     * @param here this checkout; empty when git doesn't say
     */
    public static Optional<String> commitWarning(String ranOnCi, Optional<Revision> here) {
        String ci = ranOnCi.trim().toLowerCase(Locale.ROOT);
        if (here.isEmpty()) {
            return Optional.of("Replay: CI ran " + ci + "; which commit you are on is not known. " + MAY_DIFFER);
        }
        Revision checkout = here.get();
        boolean sameCommit = checkout.commit().startsWith(ci) || ci.startsWith(checkout.commit());
        if (sameCommit && checkout.uncommitted() == null) {
            return Optional.empty();
        }
        return Optional.of("Replay: CI ran " + ci + "; you are on " + checkout.shortCommit()
                + (checkout.uncommitted() == null ? "" : " with uncommitted changes") + ". " + MAY_DIFFER);
    }

    private static final String MAY_DIFFER = "It may stop at another step.";

    // ---------------------------------------------------------------- Gradle doesn't forward -D

    /** Where the CI guide shows the {@code build.gradle} snippet a Gradle Replay line needs. */
    public static final String GRADLE_SNIPPET_URL =
            "https://parttio.github.io/unified-testing-tool/guide/ci-setup/#replaying-a-ci-failure";

    /** What a Gradle Replay line needs, before the link to it. */
    public static final String GRADLE_NOTE = "needs the build.gradle snippet that forwards -D to the tests";

    /**
     * What to know before running a Replay line, shown under it: a Gradle line needs the {@code build.gradle} snippet
     * that forwards {@code -D} to the tests, since Gradle sets them in its own JVM only, and without it the Replay
     * never holds. Empty for a Maven line.
     */
    public static Optional<String> note(String command) {
        return command != null && command.startsWith("./gradlew ")
                ? Optional.of(GRADLE_NOTE + ": " + GRADLE_SNIPPET_URL)
                : Optional.empty();
    }
}
