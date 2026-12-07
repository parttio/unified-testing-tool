package com.vaadin.testing.unified.internal.junit;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.internal.steps.FindingFailure;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.testkit.engine.EngineTestKit;
import org.junit.platform.testkit.engine.Events;

/**
 * A Finding set to {@code fail} fails a test that passed, as JUnit reports it (ADR 0037). Runs on the fake
 * {@code playwright} of {@link ViewportSkipTest}, at the default Viewport.
 */
class FindingFailTest {

    @UnifiedUITest
    @Tag("launched-only")
    static class Samples {
        @Test
        void navigatesWithoutACheck(UnifiedPage page) {
            page.navigate("profile");
        }
    }

    private static Events run(String noCheck) {
        return EngineTestKit.engine("junit-jupiter").selectors(selectClass(Samples.class))
                .configurationParameter("vaadin.testing.tool", "playwright")
                .configurationParameter("vaadin.testing.findings.no-check", noCheck)
                .configurationParameter("vaadin.testing.view-diffs", "off")
                .configurationParameter("vaadin.testing.user-steps.log", "none")
                .configurationParameter("vaadin.testing.evidence-dir", "target/finding-fail-test")
                .execute().testEvents();
    }

    @Test
    void aTestWithoutACheckPassesByDefault() {
        run("report").assertStatistics(stats -> stats.succeeded(1).failed(0));
    }

    @Test
    void aTestWithoutACheckFailsWhenTheSettingSaysFail() {
        Events events = run("fail");

        events.assertStatistics(stats -> stats.succeeded(0).failed(1));
        Throwable failure = events.failed().stream()
                .map(e -> e.getRequiredPayload(TestExecutionResult.class).getThrowable().orElseThrow())
                .findFirst().orElseThrow();
        assertTrue(failure instanceof FindingFailure, String.valueOf(failure));
        assertTrue(failure.getMessage().contains("(vaadin.testing.findings.no-check=fail)"), failure.getMessage());
    }
}
