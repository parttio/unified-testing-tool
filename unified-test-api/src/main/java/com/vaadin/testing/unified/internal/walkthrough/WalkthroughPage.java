package com.vaadin.testing.unified.internal.walkthrough;

import com.vaadin.testing.unified.internal.steps.ScenarioResult;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * The Video Walkthrough page beside {@code report.html} (ADR 0036): {@value #FILE}, its script and style in
 * {@code walkthrough/}, and {@value #INDEX}, the run's scenarios that asked for a video. The page plays a scenario's
 * {@code video.webm} with its {@code user-steps.json}: its User Steps as chapters, its Step Target highlighted, and
 * its View Changes with those no assertion reads marked. It is built like the Unified Console's page (ADR 0030): Lit
 * and Vaadin web components from the CDN, no build step.
 */
public final class WalkthroughPage {
    private WalkthroughPage() {}

    /** The page, in the run's evidence directory. */
    public static final String FILE = "walkthrough.html";
    /** The scenarios the page lists, beside its script. */
    static final String INDEX = "walkthrough/index.json";
    /** The page's own files, served beside it. */
    static final List<String> ASSETS = List.of("walkthrough/walkthrough.js", "walkthrough/walkthrough.css");

    /**
     * Writes the page into the run's evidence directory when a scenario asked for a Video Walkthrough, and removes
     * an earlier run's when none did.
     *
     * @return whether a scenario has a Video Walkthrough to play
     */
    public static boolean write(Path evidenceDir, List<ScenarioResult> scenarios) throws IOException {
        List<ScenarioResult> asked = scenarios.stream()
                .filter(s -> s.videoFile() != null || s.videoMissing() != null).toList();
        if (asked.isEmpty()) {
            Files.deleteIfExists(evidenceDir.resolve(FILE));
            Files.deleteIfExists(evidenceDir.resolve(INDEX));
            for (String asset : ASSETS) {
                Files.deleteIfExists(evidenceDir.resolve(asset));
            }
            return false;
        }
        Files.createDirectories(evidenceDir.resolve("walkthrough"));
        Files.writeString(evidenceDir.resolve(FILE), resource("walkthrough.html"), StandardCharsets.UTF_8);
        for (String asset : ASSETS) {
            Files.writeString(evidenceDir.resolve(asset), resource(asset.substring(asset.indexOf('/') + 1)),
                    StandardCharsets.UTF_8);
        }
        Files.writeString(evidenceDir.resolve(INDEX), index(asked), StandardCharsets.UTF_8);
        return asked.stream().anyMatch(s -> s.videoFile() != null);
    }

    /** Whether the page written in {@code evidenceDir} has a scenario with a video to play. */
    public static boolean hasVideo(Path evidenceDir) {
        Path index = evidenceDir.resolve(INDEX);
        try {
            return Files.isRegularFile(index) && Files.readString(index, StandardCharsets.UTF_8).contains("\"video\": ");
        } catch (IOException e) {
            return false;
        }
    }

    /** The scenarios, each with its directory relative to the page, and its video or why there is none. */
    static String index(List<ScenarioResult> scenarios) {
        StringBuilder json = new StringBuilder("{\"scenarios\": [");
        for (int i = 0; i < scenarios.size(); i++) {
            ScenarioResult s = scenarios.get(i);
            json.append(i == 0 ? "\n" : ",\n").append("  {\"dir\": ").append(quote(dir(s)))
                    .append(", \"displayName\": ").append(quote(s.displayName()))
                    .append(", \"testClass\": ").append(quote(s.testClass()))
                    .append(", \"testMethod\": ").append(quote(s.testMethod()))
                    .append(", \"status\": ").append(quote(s.status()))
                    .append(s.videoFile() != null ? ", \"video\": " + quote(s.videoFile())
                            : ", \"missing\": " + quote(s.videoMissing()))
                    .append('}');
        }
        return json.append("\n]}\n").toString();
    }

    /** The scenario's evidence directory relative to the page: its last two path segments, as the report links it. */
    static String dir(ScenarioResult s) {
        String[] parts = s.evidencePath().replace('\\', '/').split("/");
        int n = parts.length;
        return n >= 2 ? parts[n - 2] + "/" + parts[n - 1] + "/" : s.evidencePath();
    }

    private static String quote(String value) {
        if (value == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '<' -> sb.append("\\u003c");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }

    private static String resource(String name) {
        try (InputStream in = WalkthroughPage.class.getResourceAsStream(name)) {
            if (in == null) {
                throw new IllegalStateException("The walkthrough page's " + name + " is missing from the jar");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
