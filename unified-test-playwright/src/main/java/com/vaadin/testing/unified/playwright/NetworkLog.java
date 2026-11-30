package com.vaadin.testing.unified.playwright;

import com.microsoft.playwright.Request;
import com.microsoft.playwright.Response;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The network requests of a replayed scenario's browser context (ADR 0026), kept as {@code network.txt}: one line
 * per request, in the order they started, with when it started, its method, status, path, kind and duration, and the
 * User Step it started during. A request still going when the test ended is written as {@code pending}. Playwright's trace has each request in full (headers, bodies, timings) for its trace
 * viewer; this file is the overview a person scans and an AI Agent reads or greps without tools:
 * <pre>
 * +0.412s  POST   200     /?v-r=uidl&amp;v-uiId=0  (fetch, 31 ms)  during “click button “Save””
 * +0.951s  GET    FAILED  /api/people  (fetch, net::ERR_CONNECTION_REFUSED)  during “open “People””
 * </pre>
 * Playwright calls it on the thread that drives the test, while that thread waits on the browser.
 */
final class NetworkLog {

    /** A request, from its start: its status and how it ended once known. */
    private static final class Entry {
        final double startedAt;
        final String step;
        String status = "—";
        /** {@code 31 ms}, the failure, or null while it hasn't ended. */
        String ended;

        Entry(double startedAt, String step) {
            this.startedAt = startedAt;
            this.step = step;
        }
    }

    /** The longest path a line shows, so that a data URL doesn't fill the file. */
    private static final int MAX_PATH = 200;
    /** The most lines kept: a page that polls doesn't fill the disk. */
    static final int MAX_LINES = 10_000;

    private final String baseUrl;
    private final double start = System.currentTimeMillis();
    /** Every request since the test started, in the order they started. */
    private final Map<Request, Entry> requests = new IdentityHashMap<>();
    private final List<Request> order = new ArrayList<>();
    private final Deque<String> steps = new ArrayDeque<>();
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
        entry(request);
    }

    synchronized void responded(Response response) {
        Entry entry = entry(response.request());
        if (entry != null) {
            entry.status = String.valueOf(response.status());
        }
    }

    synchronized void finished(Request request) {
        Entry entry = entry(request);
        if (entry != null) {
            double took = request.timing() == null ? -1 : request.timing().responseEnd;
            entry.ended = took < 0 ? "" : Math.round(took) + " ms";
        }
    }

    synchronized void failed(Request request) {
        Entry entry = entry(request);
        if (entry != null) {
            entry.status = "FAILED";
            entry.ended = request.failure();
        }
    }

    /** The request's entry, made when it is first heard of; null beyond {@value #MAX_LINES}. */
    private Entry entry(Request request) {
        Entry entry = requests.get(request);
        if (entry == null) {
            if (order.size() >= MAX_LINES) {
                leftOut++;
                return null;
            }
            entry = new Entry(System.currentTimeMillis(), steps.peek());
            requests.put(request, entry);
            order.add(request);
        }
        return entry;
    }

    private String line(Request request, Entry entry) {
        double startedAt = request.timing() != null && request.timing().startTime > 0 ? request.timing().startTime
                : entry.startedAt;
        double offset = Math.max(0, startedAt - start) / 1000;
        String path = request.url().startsWith(baseUrl + "/") ? request.url().substring(baseUrl.length())
                : request.url();
        if (path.length() > MAX_PATH) {
            path = path.substring(0, MAX_PATH - 1) + "…";
        }
        // a request still going when the test ended is written too: its events may not have come yet
        String detail = entry.ended == null ? "pending" : entry.ended.isEmpty() ? null : entry.ended;
        String kind = request.resourceType() + (detail == null ? "" : ", " + detail);
        return String.format(Locale.ROOT, "+%.3fs  %-6s %-6s  %s  (%s)%s", offset, request.method(), entry.status,
                path, kind, entry.step == null ? "" : "  during “" + entry.step + "”");
    }

    /** Writes {@code network.txt} into the test's evidence directory. */
    synchronized Path write(Path directory) throws IOException {
        Files.createDirectories(directory);
        Path file = directory.resolve("network.txt");
        StringBuilder text = new StringBuilder();
        for (Request request : order) {
            text.append(line(request, requests.get(request))).append('\n');
        }
        if (leftOut > 0) {
            text.append("… ").append(leftOut).append(" more requests left out\n");
        }
        Files.writeString(file, text, StandardCharsets.UTF_8);
        return file;
    }
}
