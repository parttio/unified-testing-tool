package com.vaadin.testing.unified.internal.junit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import com.vaadin.testing.unified.UnifiedUITest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.platform.testkit.engine.EngineTestKit;

/**
 * {@code vaadin.testing.replay.failed} (#782) runs only the last run's failed scenarios, decided inside the JUnit
 * run: the same under Surefire, Failsafe and Gradle, with no test filter in the build command.
 */
class ReplayFailedSelectionTest {

    static final List<String> RAN = new CopyOnWriteArrayList<>();

    @TempDir
    Path evidenceDir;

    @UnifiedUITest
    @Tag("launched-only")
    static class Samples {
        @Test
        void failed() {
            RAN.add("failed");
        }

        @Test
        void passed() {
            RAN.add("passed");
        }

        @ParameterizedTest
        @ValueSource(ints = { 1, 2, 3 })
        void parameterized(int n) {
            RAN.add("parameterized[" + n + "]");
        }

        @Nested
        class Inner {
            @Test
            void failedToo() {
                RAN.add("Inner.failedToo");
            }
        }
    }

    @UnifiedUITest
    @Tag("launched-only")
    static class AllPassed {
        @Test
        void passed() {
            RAN.add("AllPassed.passed");
        }
    }

    @Test
    void runsTheFailedScenariosOnlyAndSkipsEveryOtherTest() throws Exception {
        String samples = Samples.class.getName();
        Files.writeString(evidenceDir.resolve("summary.json"), """
                {"schemaVersion": 1, "scenarios": [
                  {"testClass": "%1$s", "testMethod": "failed", "status": "failed",
                   "failure": {"replay": "mvn test -Dtest='Samples#failed' -Dvaadin.testing.replay.step=9"}},
                  {"testClass": "%1$s", "testMethod": "parameterized", "invocation": 2, "status": "failed",
                   "failure": {"replay": "mvn test -Dtest='Samples#parameterized' -Dvaadin.testing.replay.step=9"}},
                  {"testClass": "%1$s$Inner", "testMethod": "failedToo", "status": "failed",
                   "failure": {"replay": "mvn test -Dtest='Samples$Inner#failedToo' -Dvaadin.testing.replay.step=9"}},
                  {"testClass": "%1$s", "testMethod": "passed", "status": "passed"}]}
                """.formatted(samples));
        RAN.clear();

        EngineTestKit.engine("junit-jupiter").selectors(selectClass(Samples.class), selectClass(AllPassed.class))
                .configurationParameter("vaadin.testing.replay.failed", "true")
                .configurationParameter("vaadin.testing.user-steps.log", "none")
                .configurationParameter("vaadin.testing.evidence-dir", evidenceDir.toString())
                .execute();

        assertEquals(List.of("Inner.failedToo", "failed", "parameterized[2]"), RAN.stream().sorted().toList());
    }
}
