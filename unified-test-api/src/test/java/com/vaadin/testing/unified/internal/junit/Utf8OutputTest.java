package com.vaadin.testing.unified.internal.junit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.platform.testkit.engine.EngineTestKit;

/**
 * The Unified API's own output is UTF-8 whatever the test JVM's {@code stdout.encoding} (#789): a JVM started in a
 * POSIX locale prints “”, ✔ and ✘, not {@code ?}.
 */
class Utf8OutputTest {

    @UnifiedUITest
    @Tag("launched-only")
    static class Samples {
        @Test
        void passes(UnifiedPage page) {}

        @Test
        void clicksAButtonThatIsNotThere(UnifiedPage page) {
            page.find(UnifiedButton.class).withText("Save").click();
        }
    }

    /** Runs {@link Samples} in the JVM it was started in, as a Test Runner that doesn't capture stdout. */
    public static final class Run {
        public static void main(String[] args) {
            EngineTestKit.engine("junit-jupiter").selectors(selectClass(Samples.class))
                    .configurationParameter("vaadin.testing.tool", "playwright")
                    .configurationParameter("vaadin.testing.user-steps.log", "all")
                    .configurationParameter("vaadin.testing.timeout", "100ms")
                    .configurationParameter("vaadin.testing.evidence-dir", args[0])
                    .execute();
        }
    }

    @TempDir
    Path evidence;

    @Test
    void aTestJvmWhoseStdoutIsAsciiPrintsTheUserStepsInUtf8() throws Exception {
        Path java = Path.of(System.getProperty("java.home"), "bin", "java");
        Process process = new ProcessBuilder(List.of(java.toString(), "-Dstdout.encoding=US-ASCII",
                "-cp", System.getProperty("java.class.path"), Run.class.getName(), evidence.toString()))
                .redirectError(ProcessBuilder.Redirect.DISCARD).start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

        assertTrue(process.waitFor(60, TimeUnit.SECONDS));
        assertEquals(0, process.exitValue(), output);
        assertTrue(output.contains("✔ Utf8OutputTest.Samples › passes"), output);
        assertTrue(output.contains("✘ Utf8OutputTest.Samples › clicksAButtonThatIsNotThere"), output);
        assertTrue(output.contains("click button “Save”"), output);
        assertTrue(output.contains("not at 1280 × 720"), output);
        assertFalse(output.contains("?"), output);
    }
}
