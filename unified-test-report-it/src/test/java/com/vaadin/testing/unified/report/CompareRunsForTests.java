package com.vaadin.testing.unified.report;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

/**
 * {@link CompareRuns} for the Unified Report's Unified UI Tests, which live in another package: it compares runs into
 * a directory as {@code CompareRuns --out <dir>} does, without the GitHub job summary.
 */
public final class CompareRunsForTests {

    private CompareRunsForTests() {
    }

    /** Compares the runs' evidence directories into {@code out}; returns the exit code, {@code 0} when it worked. */
    public static int compare(List<Path> runs, Path out) throws IOException {
        PrintStream quiet = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        return CompareRuns.run(runs, out, null, quiet, quiet);
    }
}
