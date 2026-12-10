package com.vaadin.testing.unified.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The Review Server's start (ADR 0040): a run from CI, reviewed in a checkout. */
class ReviewTest {

    @TempDir
    Path root;
    final ByteArrayOutputStream printed = new ByteArrayOutputStream();
    final PrintStream out = new PrintStream(printed, true, StandardCharsets.UTF_8);

    @Test
    void startedAtTheRootTheRunsModuleIsTheOneItsSummaryNames() throws Exception {
        Path demo = Files.createDirectories(root.resolve("unified-test-demo"));

        assertEquals(demo, Review.moduleOf(Map.of("moduleDir", "unified-test-demo"), root, root, out));
        // started in a module, the review stays there
        Path other = Files.createDirectories(root.resolve("other"));
        assertEquals(other, Review.moduleOf(Map.of("moduleDir", "unified-test-demo"), other, root, out));
        // a module this checkout doesn't have, or one outside it, is not used
        assertEquals(root, Review.moduleOf(Map.of("moduleDir", "gone"), root, root, out));
        assertEquals(root, Review.moduleOf(Map.of("moduleDir", "../elsewhere"), root, root, out));
        assertEquals(root, Review.moduleOf(Map.of(), root, root, out));
    }

    @Test
    void aRunOfAnotherCommitIsReviewedWithAWarning() throws Exception {
        git("init", "-q");
        git("-c", "user.name=t", "-c", "user.email=t@example.com", "commit", "-q", "--allow-empty", "-m", "first");
        String head = new String(new ProcessBuilder("git", "rev-parse", "HEAD").directory(root.toFile()).start()
                .getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();

        assertEquals(Optional.empty(), Review.sameCode(Map.of("commit", head), root, out));
        Optional<String> warning = Review.sameCode(Map.of("commit", "3f2a9c1" + "0".repeat(33)), root, out);

        assertEquals(Optional.of("The run tested commit 3f2a9c1; this checkout is at " + head.substring(0, 7)
                + ". Its lines run on the code here, which may not fail as it did."), warning);
        assertTrue(printed.toString(StandardCharsets.UTF_8).contains("Warning: The run tested commit 3f2a9c1"));
        assertEquals(Optional.empty(), Review.sameCode(Map.of(), root, out));
    }

    @Test
    void aGradleReviewKeepsItsFilesWhereItSaysNotInTarget() throws Exception {
        Path evidence = Files.createDirectories(root.resolve("target/surefire-reports/unified-evidence"));
        Files.writeString(evidence.resolve("summary.json"), "{\"schemaVersion\": 1, \"scenarios\": []}");

        int exit = Review.run(new String[] {"--module", root.toString(), "--review-dir", "build/unified-review",
                "--idle-minutes", "0", "--no-open"}, out);

        assertEquals(0, exit, printed.toString(StandardCharsets.UTF_8));
        assertTrue(printed.toString(StandardCharsets.UTF_8).contains("Review Server: http://127.0.0.1:"));
        assertTrue(Files.isDirectory(root.resolve("build/unified-review")));
        assertTrue(Files.notExists(root.resolve("target/unified-review")));
    }

    @Test
    void withoutARunItSaysWhereItLookedAndEndsWithTwo() throws Exception {
        assertEquals(2, Review.run(new String[] {"--module", root.toString(), "--no-open"}, out));

        assertTrue(printed.toString(StandardCharsets.UTF_8).contains("run the tests first, or name a run's evidence"),
                printed.toString(StandardCharsets.UTF_8));
    }

    private void git(String... args) throws Exception {
        String[] words = new String[args.length + 1];
        words[0] = "git";
        System.arraycopy(args, 0, words, 1, args.length);
        assertEquals(0, new ProcessBuilder(words).directory(root.toFile()).inheritIO().start().waitFor());
    }
}
