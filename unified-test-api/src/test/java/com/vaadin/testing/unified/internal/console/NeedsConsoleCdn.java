package com.vaadin.testing.unified.internal.console;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * A test, or a class of tests, that renders the console page in a real browser: the page loads its Vaadin components
 * from {@link ConsoleEndpoint#CDN} (ADR 0030), so where that host can't be reached (a sandbox, a proxy that blocks it,
 * no internet) the test is skipped, with a reason naming the host, after a check of a few seconds instead of the
 * page's own timeouts (#993). Where it can, as on CI, the test runs.
 *
 * <p>The same as {@code unified-test-playwright}'s, which this module's test classes don't reach: change both.
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@ExtendWith(NeedsConsoleCdn.Condition.class)
public @interface NeedsConsoleCdn {

    /** Checks the CDN once per JVM, through the proxy the JVM is set up with, as the build's browser would. */
    final class Condition implements ExecutionCondition {

        private static final Duration TIMEOUT = Duration.ofSeconds(5);
        private static final Map<URI, ConditionEvaluationResult> CHECKED = new ConcurrentHashMap<>();

        @Override
        public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext context) {
            return evaluate(URI.create(ConsoleEndpoint.CDN));
        }

        /** Whether {@code cdn} answers: any HTTP status below 400 to a request for its root. */
        static ConditionEvaluationResult evaluate(URI cdn) {
            return CHECKED.computeIfAbsent(cdn, Condition::check);
        }

        private static ConditionEvaluationResult check(URI cdn) {
            String host = cdn.getHost();
            HttpClient client = HttpClient.newBuilder()
                    .proxy(ProxySelector.getDefault())
                    .connectTimeout(TIMEOUT)
                    .followRedirects(HttpClient.Redirect.NEVER)
                    .build();
            HttpRequest request = HttpRequest.newBuilder(cdn.resolve("/"))
                    .method("HEAD", HttpRequest.BodyPublishers.noBody())
                    .timeout(TIMEOUT)
                    .build();
            String why;
            try {
                int status = client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
                if (status < 400) {
                    return ConditionEvaluationResult.enabled("the console page's CDN, " + host + ", can be reached");
                }
                why = "it answers " + status;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                why = "interrupted";
            } catch (Exception e) {
                why = e.toString();
            }
            return ConditionEvaluationResult.disabled("The console page loads its components from " + host
                    + " (ADR 0030), which can't be reached from here (" + why + "): skipped");
        }
    }
}
