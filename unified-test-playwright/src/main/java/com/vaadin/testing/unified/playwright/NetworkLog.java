package com.vaadin.testing.unified.playwright;

import com.microsoft.playwright.Request;
import com.microsoft.playwright.Response;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The network requests of a replayed scenario's browser context (ADR 0026), kept as {@code network.txt}: one line
 * per request, in the order they started, with when it started, its method, status, path, kind and duration, and the
 * User Step it started during. Playwright's trace has each request in full (headers, bodies, timings) for its trace
 * viewer; this file is the overview a person scans and an AI Agent reads or greps without tools:
 * <pre>
 * +0.412s  POST   200     /?v-r=uidl&amp;v-uiId=0  (fetch, 31 ms)  during “click button “Save””
 * +0.951s  GET    FAILED  /api/people  (fetch, net::ERR_CONNECTION_REFUSED)  during “open “People””
 * </pre>
 * Playwright calls it on the thread that drives the test, while that thread waits on the browser.
 */
final class NetworkLog {

    /** A request's line, once it has ended. */
    private record Line(double startedAt, String text) {}

    /** The longest path a line shows, so that a data URL doesn't fill the file. */
    private static final int MAX_PATH = 200;
    /** The most lines kept: a page that polls doesn't fill the disk. */
    static final int MAX_LINES = 10_000;

    private final String baseUrl;
    private final double start = System.currentTimeMillis();
    private final Map<Request, String> stepOf = new IdentityHashMap<>();
    private final Map<Request, Integer> statusOf = new IdentityHashMap<>();
    private final Deque<String> steps = new ArrayDeque<>();
    private final List<Line> lines = new ArrayList<>();
    private int leftOut;

    NetworkLog(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    synchronized void stepStarted(String text) {
        steps.push(text);
    }

    synchronized void stepEnded() {
        steps.poll();
    }

    synchronized void started(Request request) {
        String step = steps.peek();
        if (step != null) {
            stepOf.put(request, step);
        }
    }

    synchronized void responded(Response response) {
        statusOf.put(response.request(), response.status());
    }

    synchronized void finished(Request request) {
        Integer status = statusOf.remove(request);
        double took = request.timing() == null ? -1 : request.timing().responseEnd;
        add(request, status == null ? "—" : String.valueOf(status), took < 0 ? null : Math.round(took) + " ms");
    }

    synchronized void failed(Request request) {
        statusOf.remove(request);
        add(request, "FAILED", request.failure());
    }

    private void add(Request request, String status, String detail) {
        String step = stepOf.remove(request);
        if (lines.size() >= MAX_LINES) {
            leftOut++;
            return;
        }
        double startedAt = request.timing() != null && request.timing().startTime > 0 ? request.timing().startTime
                : System.currentTimeMillis();
        double offset = Math.max(0, startedAt - start) / 1000;
        String path = request.url().startsWith(baseUrl + "/") ? request.url().substring(baseUrl.length())
                : request.url();
        if (path.length() > MAX_PATH) {
            path = path.substring(0, MAX_PATH - 1) + "…";
        }
        String kind = request.resourceType() + (detail == null ? "" : ", " + detail);
        lines.add(new Line(startedAt, String.format(Locale.ROOT, "+%.3fs  %-6s %-6s  %s  (%s)%s", offset,
                request.method(), status, path, kind, step == null ? "" : "  during “" + step + "”")));
    }

    /** Writes {@code network.txt} into the test's evidence directory. */
    synchronized Path write(Path directory) throws IOException {
        Files.createDirectories(directory);
        Path file = directory.resolve("network.txt");
        StringBuilder text = new StringBuilder();
        lines.stream().sorted(Comparator.comparingDouble(Line::startedAt))
                .forEach(line -> text.append(line.text()).append('\n'));
        if (leftOut > 0) {
            text.append("… ").append(leftOut).append(" more requests left out\n");
        }
        Files.writeString(file, text, StandardCharsets.UTF_8);
        return file;
    }
}
