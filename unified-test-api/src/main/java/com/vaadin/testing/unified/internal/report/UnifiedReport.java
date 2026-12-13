package com.vaadin.testing.unified.internal.report;

import com.vaadin.testing.unified.internal.steps.ScenarioResult;
import com.vaadin.testing.unified.internal.steps.UserStepsReport;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The Unified Report (ADR 0039): one page, {@code report.html}, that shows a run's evidence to a person, opened from
 * disk. The run writes it into its evidence directory with what it reads:
 * <ul>
 * <li>{@value #ASSETS_DIR}/: the page's script and stylesheet, its glossary, and the Vaadin web components and Aura
 * it is built from, a bundle committed to this jar ({@code report-bundle/README.md});</li>
 * <li>{@value #DATA_FILE}: the run's {@code summary.json} and each scenario's {@code user-steps.json}, as they are,
 * which the page reads with a {@code <script>}, since a page opened from a file can't {@code fetch()} them;</li>
 * <li>{@value #TEXTS_FILE} in each scenario's directory: the text evidence its steps and failure name (component
 * trees, Findable Views, network requests), which the page loads when the scenario is opened.</li>
 * </ul>
 * Screenshots, videos and traces stay files beside them, which the page links.
 */
public final class UnifiedReport {

    public static final String FILE = "report.html";
    public static final String DATA_FILE = "data.js";
    public static final String ASSETS_DIR = "report";
    public static final String TEXTS_FILE = "report-texts.js";

    /** The network requests a Replay on Playwright recorded, one line each, in its scenario's directory. */
    public static final String NETWORK_FILE = "network.txt";

    /**
     * Ends the line of the component a step acted on, in a Browserless component tree ({@code <name>.tree.txt}):
     * Browserless marks it, and the report shows it highlighted.
     */
    public static final String TREE_TARGET_MARK = "  ← this step";

    /** The page's files in {@value #ASSETS_DIR}/, from this package's resources. */
    static final List<String> ASSETS = List.of("vaadin-components.js", "aura.css", "glossary.js", "report.js",
            "report.css");

    /** A text evidence file larger than this is linked, not loaded into the page. */
    static final long MAX_TEXT_BYTES = 2 * 1024 * 1024;

    private UnifiedReport() {
    }

    /**
     * Writes the report into {@code evidenceDir}.
     *
     * @param summaryJson the run's {@code summary.json}, as written beside it
     * @param scenarios the run's scenarios, whose {@code user-steps.json} it holds
     */
    public static void write(Path evidenceDir, String summaryJson, List<ScenarioResult> scenarios) throws IOException {
        write(evidenceDir, summaryJson, scenarios, com.vaadin.testing.unified.internal.steps.RunSummaryJson::dirInRun,
                "");
    }

    /**
     * Writes the report into {@code evidenceDir}, each scenario's data under the key {@code dirs} gives it, as its
     * {@code evidenceDir} in {@code summaryJson}: a comparison of runs keys each by its path from the page.
     *
     * @param more more of {@code window.unifiedReport}'s fields, as JSON: {@code ,\nviewportComparisons: [...]}, or
     *        empty
     */
    public static void write(Path evidenceDir, String summaryJson, List<ScenarioResult> scenarios,
            java.util.function.Function<ScenarioResult, String> dirs, String more) throws IOException {
        Path assets = evidenceDir.resolve(ASSETS_DIR);
        Files.createDirectories(assets);
        for (String asset : ASSETS) {
            byte[] bytes = resource(asset);
            Path file = assets.resolve(asset);
            if (!Files.isRegularFile(file) || Files.size(file) != bytes.length
                    || !java.util.Arrays.equals(Files.readAllBytes(file), bytes)) {
                Files.write(file, bytes);
            }
        }
        StringBuilder data = new StringBuilder(summaryJson.length() + 64 * 1024 * scenarios.size());
        data.append("// The run's summary.json and each scenario's user-steps.json, for report.html (ADR 0039).\n")
                .append("window.unifiedReport = {summary: ").append(summaryJson.strip()).append(",\nuserSteps: {");
        boolean first = true;
        for (ScenarioResult s : scenarios) {
            Path dir = Path.of(s.evidencePath());
            Path userSteps = dir.resolve(UserStepsReport.JSON_FILE);
            if (!Files.isRegularFile(userSteps)) {
                continue;
            }
            data.append(first ? "\n" : ",\n").append(quote(dirs.apply(s))).append(": ")
                    .append(Files.readString(userSteps, StandardCharsets.UTF_8).strip());
            first = false;
            texts(dir, s);
        }
        data.append("\n}").append(conversation(evidenceDir)).append(more).append("};\n");
        Files.writeString(evidenceDir.resolve(DATA_FILE), data, StandardCharsets.UTF_8);
        Files.write(evidenceDir.resolve(FILE), resource(FILE));
    }

    /** The conversation a Replay saved in its directory, with its answers ({@value #CONVERSATION_FILE}). */
    public static final String CONVERSATION_FILE = "conversation.json";

    /**
     * A Replay's {@value #CONVERSATION_FILE}, the commands with their answers (#1085), as {@code conversation} of
     * {@code window.unifiedReport}: what was tried on the page, for its report. Empty when the directory has none, or
     * one that isn't a JSON object.
     */
    private static String conversation(Path evidenceDir) throws IOException {
        Path file = evidenceDir.resolve(CONVERSATION_FILE);
        if (!Files.isRegularFile(file)) {
            return "";
        }
        String json = Files.readString(file, StandardCharsets.UTF_8).strip();
        try {
            if (!(com.vaadin.testing.unified.internal.steps.JsonReader.parse(json) instanceof Map<?, ?>)) {
                return "";
            }
        } catch (RuntimeException e) {
            return "";
        }
        return ",\nconversation: " + json;
    }

    /** Writes the scenario's {@value #TEXTS_FILE}: each text file its steps and failure name, by its path there. */
    private static void texts(Path dir, ScenarioResult s) throws IOException {
        Set<String> names = new LinkedHashSet<>();
        visit(s.steps(), entry -> {
            for (String key : List.of("snapshot", "view")) {
                if (entry.get(key) instanceof String file && file.endsWith(".txt")) {
                    names.add(file);
                }
            }
        });
        if (s.failure() != null && s.failure().get("evidence") instanceof List<?> evidence) {
            evidence.stream().filter(String.class::isInstance).map(String.class::cast).filter(f -> f.endsWith(".txt"))
                    .forEach(names::add);
        }
        if (s.replayEvidence() != null) {
            names.add(NETWORK_FILE);
        }
        Map<String, String> texts = new LinkedHashMap<>();
        for (String name : names) {
            Path file = dir.resolve(name).normalize();
            if (file.startsWith(dir) && Files.isRegularFile(file) && Files.size(file) <= MAX_TEXT_BYTES) {
                texts.put(name, Files.readString(file, StandardCharsets.UTF_8));
            }
        }
        // keyed by the page that loads it, since a run's report and a comparison of runs key a scenario differently
        StringBuilder js = new StringBuilder("unifiedReport.texts(document.currentScript")
                .append(", {");
        boolean first = true;
        for (Map.Entry<String, String> e : texts.entrySet()) {
            js.append(first ? "\n" : ",\n").append(quote(e.getKey())).append(": ").append(quote(e.getValue()));
            first = false;
        }
        Files.writeString(dir.resolve(TEXTS_FILE), js.append("\n});\n"), StandardCharsets.UTF_8);
    }

    private static void visit(List<Map<String, Object>> entries, java.util.function.Consumer<Map<String, Object>> f) {
        for (Map<String, Object> entry : entries) {
            f.accept(entry);
            visit(ScenarioResult.entries(entry.get("steps")), f);
        }
    }

    /** A JavaScript string literal, safe in a script file: JSON's quoting, with line and paragraph separators. */
    static String quote(String text) {
        StringBuilder sb = new StringBuilder(text.length() + 2).append('"');
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20 || c == ' ' || c == ' ') {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }

    private static byte[] resource(String name) {
        try (InputStream in = UnifiedReport.class.getResourceAsStream(name)) {
            if (in == null) {
                throw new IllegalStateException("not in the jar: " + name);
            }
            return in.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * After a run that recorded Video Walkthroughs (ADR 0036): the line that says where to watch them, the report's
     * list of them, which plays each video from disk; empty when no test of the run kept a video.
     */
    public static java.util.Optional<String> videoLine(Path evidenceDir) {
        Path page = evidenceDir.resolve(FILE).toAbsolutePath().normalize();
        if (!Files.isRegularFile(page)) {
            return java.util.Optional.empty();
        }
        try (java.util.stream.Stream<Path> files = Files.walk(evidenceDir, 3)) {
            boolean recorded = files.anyMatch(f -> f.getFileName().toString()
                    .equals(com.vaadin.testing.unified.spi.AdapterSession.VIDEO_FILE)
                    && !evidenceDir.relativize(f).startsWith("replay"));
            return recorded ? java.util.Optional.of("Videos: " + page.toUri() + "#view=video"
                    + "   (open it in a browser)") : java.util.Optional.empty();
        } catch (IOException | RuntimeException e) {
            return java.util.Optional.empty();
        }
    }
}
