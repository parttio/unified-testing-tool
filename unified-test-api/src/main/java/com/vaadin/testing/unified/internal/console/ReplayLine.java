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
import java.util.stream.Stream;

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
 */
public record ReplayLine(Runner runner, String testClass, String testMethod, Integer invocation, String step,
        String tool, String browser, String viewport, String commit, boolean junitTimeout,
        Map<String, String> settings) {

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

    private static final String REPLAY_STEP = "vaadin.testing.replay.step";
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

    /** The {@code build.gradle} snippet that forwards the Replay line's settings to the tests. */
    public static final String GRADLE_SNIPPET = """
            tasks.withType(Test).configureEach {
                // forwards -Dvaadin.testing.* (and JUnit's timeout mode) from the Gradle command line to the tests
                systemProperties System.properties.findAll { key, value ->
                    key.toString().startsWith('vaadin.testing.') || key == 'junit.jupiter.execution.timeout.mode'
                }
            }
            """;

    /**
     * In a Gradle test worker: the error for a Replay setting given to Gradle with {@code -D} that didn't reach this
     * JVM, since Gradle sets them in its own JVM only; empty when there is none, or when it was forwarded.
     *
     * @param here the {@code vaadin.testing.*} settings this JVM has
     * @param commandLines the command lines of the machine's processes, the Gradle client among them
     */
    public static Optional<String> missingFromGradle(Map<String, String> here, Stream<List<String>> commandLines) {
        return commandLines
                .filter(words -> words.stream().anyMatch(w -> w.toLowerCase(Locale.ROOT).contains("gradle")))
                .flatMap(List::stream)
                .filter(word -> word.startsWith("-D" + REPLAY_SETTINGS) && word.contains("="))
                .filter(word -> !here.containsKey(word.substring(2, word.indexOf('='))))
                .findFirst()
                .map(word -> "Replay: " + word + " was given to Gradle but doesn't reach the test JVM, since Gradle"
                        + " doesn't forward -D to tests. Add this to build.gradle:\n" + GRADLE_SNIPPET);
    }
}
