package com.vaadin.testing.unified.internal.console;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;

/**
 * A test that renders the console page needs the CDN (ADR 0030): without it, it is skipped quickly, with a reason
 * naming the host, instead of timing out (#993); where it is required, as on CI, it fails instead (#1015).
 */
class NeedsConsoleCdnTest {

    @Test
    void aCdnThatCantBeReachedSkipsQuicklyWithAReasonNamingTheHost() {
        long start = System.nanoTime();
        ConditionEvaluationResult result = NeedsConsoleCdn.Condition.evaluate(URI.create("https://cdn.invalid"), false);
        Duration took = Duration.ofNanos(System.nanoTime() - start);

        assertTrue(result.isDisabled(), "skipped");
        String reason = result.getReason().orElse("");
        assertTrue(reason.contains("cdn.invalid"), reason);
        assertTrue(took.compareTo(Duration.ofSeconds(10)) < 0, "took " + took);
    }

    @Test
    void aRequiredCdnThatCantBeReachedFailsTheTestNamingTheHostAndWhy() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> NeedsConsoleCdn.Condition.evaluate(URI.create("https://cdn2.invalid"), true));

        assertTrue(e.getMessage().contains("cdn2.invalid"), e.getMessage());
        assertTrue(e.getMessage().contains("required here (CI, or -DrequireConsoleCdn=true)"), e.getMessage());
    }
}
