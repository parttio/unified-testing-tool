package com.vaadin.testing.unified.internal.review;

import com.vaadin.testing.unified.internal.console.ReplayLine;
import com.vaadin.testing.unified.internal.steps.JsonReader;
import com.vaadin.testing.unified.internal.steps.ScenarioResult;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The build commands the Review Server runs (ADR 0040), each built from the run's own data: the Replay line of a
 * scenario, its {@code runAgain} lines, and the {@code ApplyDidYouMean} recipe at this version. A page sends an action,
 * a scenario and, for a Replay, a step; never a command.
 *
 * <table>
 * <caption>The actions</caption>
 * <tr><th>Action</th><th>Command</th></tr>
 * <tr><td>{@code recheck}</td><td>the scenario's Replay line without the Replay settings</td></tr>
 * <tr><td>{@code video}</td><td>its line for a Video Walkthrough, on Playwright</td></tr>
 * <tr><td>{@code replay}</td><td>its Replay line, held before the step chosen</td></tr>
 * <tr><td>{@code apply}</td><td>the {@code ApplyDidYouMean} recipe, over the chosen scenarios' failures</td></tr>
 * <tr><td>{@code recheck-all}</td><td>the run's own build line, every test of the module</td></tr>
 * <tr><td>{@code apply-patch}</td><td>{@code git apply --check}, then {@code git apply}, of a patch the review keeps in
 * {@code diagnoses/}</td></tr>
 * </table>
 *
 * A test run gets {@code -Dvaadin.testing.evidence-dir} for its job's own directory, and nothing else. A line's
 * {@code mvn} or {@code ./gradlew} runs as the project's own wrapper when it has one.
 */
public final class ReviewCommands {

    /** The actions a page can ask for. */
    public static final List<String> ACTIONS = List.of("recheck", "video", "replay", "apply", "recheck-all",
            "apply-patch");

    /** Where a job keeps the patch it applies, as it was when the person chose it. */
    static final String PATCH_FILE = "change.patch";

    static final String REWRITE_PLUGIN = "org.openrewrite.maven:rewrite-maven-plugin:6.46.1:run";
    static final String RECIPE = "org.vaadin.addons.unified.rewrite.ApplyDidYouMean";
    /** The recipe, its evidence directory set to the chosen scenarios' copies, as a declarative recipe of its own. */
    static final String CHOSEN_RECIPE = "org.vaadin.addons.unified.review.ApplyDidYouMeanChosen";

    /** One scenario of the run, as the server knows it. */
    public record Scenario(String dir, ScenarioResult result, Map<String, Object> summary) {

        /** The {@code runAgain} line of {@code summary.json} for this evidence, if it has one. */
        Optional<String> runAgain(String evidence) {
            if (summary != null && summary.get("runAgain") instanceof List<?> options) {
                for (Object o : options) {
                    if (o instanceof Map<?, ?> m && evidence.equals(m.get("evidence")) && m.get("line") instanceof String l) {
                        return Optional.of(l);
                    }
                }
            }
            return Optional.empty();
        }
    }

    /**
     * A command to run.
     *
     * @param action the action it is for
     * @param line the line as a person would type it, the evidence directory included
     * @param words the program and its arguments, run without a shell
     * @param scenarios the evidence directories of the scenarios it runs, in the run; empty for every test
     * @param test whether it runs tests, and writes evidence where {@code evidenceDir} says
     * @param check run first: when it fails, {@code words} are not run ({@code git apply --check}); empty for none
     */
    public record Command(String action, String line, List<String> words, List<String> scenarios, boolean test,
            List<String> check) {

        public Command(String action, String line, List<String> words, List<String> scenarios, boolean test) {
            this(action, line, words, scenarios, test, List.of());
        }
    }

    /** What the run left: its scenarios by evidence directory, in {@code summary.json}'s order. */
    private final Map<String, Scenario> scenarios;
    private final Path module;
    private final Path root;
    private final String version;
    private final boolean windows;

    /**
     * @param module the module the tests ran in, where the commands run
     * @param root the project's root, where its wrapper is
     * @param version this Unified API's version, the recipe's
     */
    ReviewCommands(Map<String, Scenario> scenarios, Path module, Path root, String version, boolean windows) {
        this.scenarios = scenarios;
        this.module = module;
        this.root = root;
        this.version = version;
        this.windows = windows;
    }

    /** Reads a run's evidence directory: its {@code summary.json}, and each scenario's {@code user-steps.json}. */
    public static ReviewCommands read(Path evidence, Path module, Path root, String version) throws IOException {
        Object summary = JsonReader.parse(Files.readString(evidence.resolve("summary.json"), StandardCharsets.UTF_8));
        Map<String, Scenario> scenarios = new LinkedHashMap<>();
        if (summary instanceof Map<?, ?> s && s.get("scenarios") instanceof List<?> list) {
            for (Object o : list) {
                if (!(o instanceof Map<?, ?> m) || !(m.get("evidenceDir") instanceof String dir)) {
                    continue;
                }
                Path file = evidence.resolve(dir).normalize().resolve("user-steps.json");
                if (!file.startsWith(evidence.normalize()) || !Files.isRegularFile(file)) {
                    continue;
                }
                try {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> row = (Map<String, Object>) m;
                    scenarios.put(dir, new Scenario(dir,
                            ScenarioResult.parse(Files.readString(file, StandardCharsets.UTF_8), file.getParent().toString()), row));
                } catch (RuntimeException e) {
                    // not a readable user-steps.json: nothing to run for it
                }
            }
        }
        return new ReviewCommands(scenarios, module, root, version,
                System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows"));
    }

    Map<String, Scenario> scenarios() {
        return scenarios;
    }

    /**
     * The command for an action.
     *
     * @param scenario the scenario's evidence directory in the run, as {@code summary.json} has it; for
     *        {@code apply}, one or more, comma-separated; none for {@code recheck-all}
     * @param step for {@code replay}: the index of the step to hold before, one the scenario has
     * @param evidenceDir where a test run writes its evidence
     * @throws IllegalArgumentException when the run has no such scenario, step or line, or the action is unknown
     */
    public Command command(String action, String scenario, String step, Path evidenceDir) {
        return switch (action == null ? "" : action) {
            case "recheck" -> test(action, ReplayLine.plain(replay(scenario(scenario))), List.of(scenario), evidenceDir);
            case "video" -> {
                Scenario s = scenario(scenario);
                if (s.result().videoFile() != null) {
                    throw new IllegalArgumentException("it has a video already: " + scenario);
                }
                String line = s.runAgain("video")
                        .orElseGet(() -> ReplayLine.withEvidence(replay(s), ReplayLine.Evidence.VIDEO));
                yield test(action, line, List.of(scenario), evidenceDir);
            }
            case "replay" -> {
                Scenario s = scenario(scenario);
                if (step == null || !step.matches("[0-9]+(\\.[0-9]+)*") || !steps(s.result().steps()).contains(step)) {
                    throw new IllegalArgumentException("no step " + step + " in " + scenario);
                }
                yield test(action, ReplayLine.atStep(replay(s), step), List.of(scenario), evidenceDir);
            }
            case "apply" -> apply(scenario, evidenceDir);
            case "apply-patch" -> throw new IllegalArgumentException("apply-patch names its patch: {\"action\": \"apply-patch\", \"patch\": …}");
            case "recheck-all" -> {
                List<String> lines = scenarios.values().stream().map(s -> s.result().replay())
                        .filter(l -> l != null).toList();
                if (lines.isEmpty()) {
                    throw new IllegalArgumentException("no scenario of this run has a Replay line to build the run's from");
                }
                boolean sameViewport = scenarios.values().stream().map(s -> String.valueOf(s.result().viewport()))
                        .distinct().count() <= 1;
                yield test(action, ReplayLine.wholeRun(lines.get(0), sameViewport), List.of(), evidenceDir);
            }
            default -> throw new IllegalArgumentException("no action " + action + "; the actions: " + ACTIONS);
        };
    }

    private Scenario scenario(String dir) {
        Scenario s = dir == null ? null : scenarios.get(dir);
        if (s == null) {
            throw new IllegalArgumentException("no scenario " + dir + " in this run");
        }
        return s;
    }

    private static String replay(Scenario s) {
        if (s.result().replay() == null) {
            throw new IllegalArgumentException("no Replay line for " + s.dir() + ": the run didn't know how it was run");
        }
        return s.result().replay();
    }

    private static Set<String> steps(List<Map<String, Object>> entries) {
        Set<String> out = new LinkedHashSet<>();
        for (Map<String, Object> e : entries) {
            if (e.get("index") instanceof String i) {
                out.add(i);
            }
            out.addAll(steps(ScenarioResult.entries(e.get("steps"))));
        }
        return out;
    }

    private Command test(String action, String line, List<String> runs, Path evidenceDir) {
        String full = line + " -Dvaadin.testing.evidence-dir=" + shell(evidenceDir.toAbsolutePath().toString());
        return new Command(action, full, program(ReplayLine.words(full)), runs, true);
    }

    /**
     * The recipe over the chosen scenarios' failures: their {@code user-steps.json} copied into the job's directory,
     * and a declarative recipe that points {@code ApplyDidYouMean} there, so no other failure of the run is applied.
     */
    private Command apply(String chosen, Path jobDir) {
        if (chosen == null || chosen.isBlank()) {
            throw new IllegalArgumentException("no scenario chosen to apply the suggested change to");
        }
        List<String> dirs = List.of(chosen.split(","));
        for (String dir : dirs) {
            Scenario s = scenario(dir);
            if (s.result().failure() == null || !(s.result().failure().get("suggestion") instanceof String)) {
                throw new IllegalArgumentException("no suggested change for " + dir);
            }
            if (s.result().replay() != null && s.result().replay().startsWith("./gradlew ")) {
                throw new IllegalArgumentException("the recipe runs with Maven; this run's tests run with Gradle");
            }
        }
        Path config = jobDir.toAbsolutePath().resolve("rewrite.yml");
        String line = "mvn -U " + REWRITE_PLUGIN + " -Drewrite.recipeArtifactCoordinates=org.vaadin.addons:unified-test-rewrite:"
                + version + " -Drewrite.configLocation=" + shell(config.toString()) + " -Drewrite.activeRecipes=" + CHOSEN_RECIPE;
        return new Command("apply", line, program(ReplayLine.words(line)), dirs, false);
    }

    /**
     * A patch applied to the working tree, on the person's click: {@code git apply --check} first, and only when it
     * passes, {@code git apply}, at the checkout's root. Nothing is committed, stashed, reset or switched. The patch
     * is the job's own copy, {@value #PATCH_FILE}, so what was applied stays with the job.
     *
     * @param patch the patch's text, as the job will keep it
     * @param scenario the scenario it is for, or null
     * @param jobDir the job's directory
     * @throws IllegalArgumentException for a patch that names a file outside the checkout, or no checkout
     */
    public Command applyPatch(String patch, String scenario, Path jobDir) {
        List<String> files = patchedFiles(patch);
        if (files.isEmpty()) {
            throw new IllegalArgumentException("not a patch: it names no file to change");
        }
        Path top = checkout().orElseThrow(() -> new IllegalArgumentException(
                "the project is not a git checkout: a patch is applied with git apply --check, then git apply"));
        List<String> scenarios = scenario == null || scenario.isBlank() ? List.of() : List.of(scenario(scenario).dir());
        String file = jobDir.toAbsolutePath().resolve(PATCH_FILE).toString();
        List<String> apply = List.of("git", "-C", top.toString(), "apply", file);
        List<String> check = List.of("git", "-C", top.toString(), "apply", "--check", file);
        String line = String.join(" ", check.stream().map(ReviewCommands::shell).toList()) + " && "
                + String.join(" ", apply.stream().map(ReviewCommands::shell).toList());
        return new Command("apply-patch", line, apply, scenarios, false, check);
    }

    /**
     * The files a patch changes, as {@code git diff} names them; refused when one is outside the checkout: an
     * absolute path, a {@code ..}, or git's own directory.
     */
    static List<String> patchedFiles(String patch) {
        List<String> out = new ArrayList<>();
        for (String raw : patch.split("\\r?\\n")) {
            String path = null;
            if (raw.startsWith("--- ") || raw.startsWith("+++ ")) {
                path = raw.substring(4).split("\\t", 2)[0].strip();
                if (path.equals("/dev/null")) {
                    continue;
                }
                path = path.replaceFirst("^[ab]/", "");
            } else if (raw.startsWith("diff --git ")) {
                for (String part : raw.substring("diff --git ".length()).split(" ")) {
                    checkPatchPath(part.replaceFirst("^\"?[ab]/", "").replace("\"", ""));
                }
                continue;
            } else {
                for (String header : List.of("rename from ", "rename to ", "copy from ", "copy to ")) {
                    if (raw.startsWith(header)) {
                        path = raw.substring(header.length()).strip();
                    }
                }
            }
            if (path != null) {
                checkPatchPath(path);
                if (!out.contains(path)) {
                    out.add(path);
                }
            }
        }
        return out;
    }

    private static void checkPatchPath(String path) {
        String p = path.replace('\\', '/');
        if (p.isEmpty() || p.startsWith("/") || p.startsWith("~") || p.matches("^[A-Za-z]:.*")
                || List.of(p.split("/")).contains("..") || p.equals(".git") || p.startsWith(".git/")
                || p.contains("/.git/")) {
            throw new IllegalArgumentException("the patch changes a file outside the checkout: " + path);
        }
    }

    /** The git checkout the project is in: the root, or the first directory above it with a {@code .git}. */
    Optional<Path> checkout() {
        for (Path dir = root.toAbsolutePath().normalize(); dir != null; dir = dir.getParent()) {
            if (Files.exists(dir.resolve(".git"))) {
                return Optional.of(dir);
            }
        }
        return Optional.empty();
    }

    /** Writes what {@code apply} reads into the job's directory: the chosen failures, and the recipe that reads them. */
    void prepare(Command command, Path jobDir, Path evidence) throws IOException {
        if (!command.action().equals("apply")) {
            return;
        }
        Path failures = jobDir.toAbsolutePath().resolve("failures");
        for (String dir : command.scenarios()) {
            Path target = failures.resolve(dir).normalize();
            if (!target.startsWith(failures)) {
                continue;
            }
            Files.createDirectories(target);
            Files.copy(evidence.resolve(dir).resolve("user-steps.json"), target.resolve("user-steps.json"),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        Files.writeString(jobDir.resolve("rewrite.yml"), """
                type: specs.openrewrite.org/v1beta/recipe
                name: %s
                displayName: Apply Did you mean, for the scenarios chosen in the Review Server
                recipeList:
                  - %s:
                      evidenceDir: "%s"
                """.formatted(CHOSEN_RECIPE, RECIPE, failures.toString().replace("\\", "/").replace("\"", "\\\"")),
                StandardCharsets.UTF_8);
    }

    /** The line's program made the project's own: its Maven or Gradle wrapper when it has one. */
    private List<String> program(List<String> words) {
        List<String> out = new ArrayList<>(words);
        String first = out.get(0);
        if (first.equals("mvn")) {
            Optional<Path> wrapper = wrapper(windows ? "mvnw.cmd" : "mvnw");
            out.set(0, wrapper.map(Path::toString).orElse(windows ? "mvn.cmd" : "mvn"));
        } else if (first.equals("./gradlew")) {
            Optional<Path> wrapper = wrapper(windows ? "gradlew.bat" : "gradlew");
            out.set(0, wrapper.map(Path::toString).orElse(windows ? "gradle.bat" : "gradle"));
        } else {
            throw new IllegalArgumentException("not a build line of this run: " + first);
        }
        return List.copyOf(out);
    }

    /** The wrapper in the module, else in the project's root. */
    private Optional<Path> wrapper(String name) {
        for (Path dir : new LinkedHashSet<>(List.of(module, root))) {
            Path file = dir.resolve(name);
            if (Files.isRegularFile(file)) {
                return Optional.of(file.toAbsolutePath());
            }
        }
        return Optional.empty();
    }

    private static String shell(String value) {
        return value.matches("[A-Za-z0-9_.,:/=@%+-]+") ? value : "'" + value.replace("'", "'\\''") + "'";
    }
}
