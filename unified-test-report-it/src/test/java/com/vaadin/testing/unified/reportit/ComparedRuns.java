package com.vaadin.testing.unified.reportit;

import com.vaadin.testing.unified.BaseUrlProvider;
import com.vaadin.testing.unified.report.CompareRunsForTests;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

/**
 * Runs compared by {@code CompareRuns} (#1035), as a person opens them: each test writes its runs' evidence, as their
 * CI jobs uploaded it, compares them, and opens the Unified Report written into {@code compared/}, from a file. Each
 * test's evidence is read from its own run's directory. The test declares {@code @ExtendWith(ComparedRuns.class)} and
 * {@code @BaseUrl(provider = ComparedRuns.class)}, and takes a {@link Runs} parameter.
 */
public final class ComparedRuns implements BaseUrlProvider, BeforeEachCallback, AfterEachCallback, ParameterResolver {

    private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(ComparedRuns.class);

    /** The running test's runs: its session opens after {@code beforeEach}, at the Base URL this gives. */
    private static volatile Runs current;

    @Override
    public void beforeEach(ExtensionContext context) throws Exception {
        current = new Runs(Files.createTempDirectory("unified-runs-compared"));
        context.getStore(NAMESPACE).put(Runs.class, current);
    }

    @Override
    public void afterEach(ExtensionContext context) {
        Runs runs = context.getStore(NAMESPACE).remove(Runs.class, Runs.class);
        current = null;
        if (runs != null) {
            RunEvidence.delete(runs.dir);
        }
    }

    /** The comparison's directory as a {@code file:} address: {@code page.navigate("report.html")} opens its report. */
    @Override
    public String baseUrl(Class<?> testClass) {
        Runs runs = current;
        if (runs == null) {
            throw new IllegalStateException("declare @ExtendWith(ComparedRuns.class) with @BaseUrl(provider = ComparedRuns.class)");
        }
        return runs.out.toUri().toString();
    }

    @Override
    public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
        return parameter.getParameter().getType() == Runs.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parameter, ExtensionContext context) {
        return context.getStore(NAMESPACE).get(Runs.class, Runs.class);
    }

    /** One test's runs, each a Testing Tool's evidence artifact, and their comparison. */
    public static final class Runs {

        static final String COMMIT = "1f5fbf0000000000000000000000000000000abc";

        /** A first step that opens the People view. */
        static final String OPEN = """
                {"type": "step", "index": "1", "number": 1, "text": "open People", "verb": "open", "status": "passed"}""";

        private final Path dir;
        private final Path out;

        Runs(Path dir) throws IOException {
            this.dir = dir;
            this.out = Files.createDirectories(dir.resolve("compared"));
        }

        /** One Testing Tool's evidence artifact with {@code EditPersonTest.edits}, as its CI job uploaded it. */
        public Path run(String name, String tool, String json) {
            try {
                Path evidence = dir.resolve("unified-evidence-" + name).resolve("unified-evidence");
                Path test = evidence.resolve("EditPersonTest/edits");
                Files.createDirectories(test.resolve("steps"));
                Files.createDirectories(test.resolve("layout"));
                Files.writeString(test.resolve("user-steps.json"), json);
                Files.writeString(evidence.resolve("summary.json"), "{\"schemaVersion\": 1, \"tool\": \"" + tool
                        + "\", \"commit\": \"" + COMMIT + "\", \"scenarios\": []}");
                return dir.resolve("unified-evidence-" + name);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        /** Another test of a run, in its own directory of the run's evidence. */
        public void test(Path run, String testDir, String json) {
            write(run, testDir + "/user-steps.json", json);
        }

        /** A file of a run's evidence, such as a step's tree. */
        public void write(Path run, String file, String text) {
            try {
                Path path = run.resolve("unified-evidence").resolve(file);
                Files.createDirectories(path.getParent());
                Files.writeString(path, text);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        /** A screenshot of a run's evidence, of that size. */
        public void png(Path run, String file, int width, int height) {
            try {
                Path path = run.resolve("unified-evidence").resolve(file);
                Files.createDirectories(path.getParent());
                ImageIO.write(new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB), "png", path.toFile());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        /** Compares the runs, the reference first, into the Base URL's directory; returns the exit code. */
        public int compare(Path... runs) {
            try {
                return CompareRunsForTests.compare(List.of(runs), out);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        /** {@code EditPersonTest.edits}, in a Parity Check, on {@code tool}. */
        public static String scenario(String tool, String status, String viewport, String failure, String steps) {
            return scenario("EditPersonTest", "edits", "Editing a person", tool, status, viewport, failure, steps);
        }

        /** A test's {@code user-steps.json}, in a Parity Check. */
        public static String scenario(String testClass, String method, String name, String tool, String status,
                String viewport, String failure, String steps) {
            return """
                    {"schemaVersion": 1, "testClass": "demo.%s", "testMethod": "%s",
                     "displayName": "%s", "tool": "%s", "status": "%s", "parityCheck": true,%s%s
                     "startedAt": "2026-11-16T10:00:05Z", "durationMs": 1,
                     "steps": [%s]}
                    """.formatted(testClass, method, name, tool, status, viewport, failure, steps);
        }
    }
}
