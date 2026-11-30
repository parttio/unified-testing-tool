package com.vaadin.testing.unified.internal;

import com.vaadin.testing.unified.internal.steps.StepRecorder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Throwaway research harness for #797: after each passing action User Step, takes the page's Findable View and
 * records how long it took, split by phase, into the CSV file named by the system property {@code fv.profile}.
 * Off unless that property is set. Single-threaded on purpose: the demo runs its tests sequentially.
 */
public final class FvProfile {
    private FvProfile() {}

    public enum Phase { EMPTY_QUERY, FOUND_QUERY, FACTS, READS, CLICKABLE, LOOKUPS, REACH, APART, TEMPLATES, HEADER }

    static final long[] NS = new long[Phase.values().length];
    static final int[] COUNT = new int[Phase.values().length];
    static int elements;
    /** When true, the view skips Reach (the layout script), as a cheaper view would. */
    static boolean noReach;

    static long start() {
        return System.nanoTime();
    }

    static void add(Phase phase, long since) {
        NS[phase.ordinal()] += System.nanoTime() - since;
        COUNT[phase.ordinal()]++;
    }

    private static void reset() {
        java.util.Arrays.fill(NS, 0);
        java.util.Arrays.fill(COUNT, 0);
        elements = 0;
    }

    static void install(TestRun run, StepRecorder steps, TestLifecycle.TestId test) {
        String out = System.getProperty("fv.profile");
        if (out == null || out.isBlank()) {
            return;
        }
        String id = test == null ? "?" : test.className() + "#" + test.methodName();
        int[] step = {0};
        steps.afterAction = () -> {
            step[0]++;
            try {
                reset();
                long t0 = System.nanoTime();
                String view = FindableView.ofPage(run);
                long full = System.nanoTime() - t0;
                long[] ns = NS.clone();
                int[] count = COUNT.clone();
                int els = elements;
                int lines = (int) view.lines().count() - 1;
                reset();
                noReach = true;
                long t1 = System.nanoTime();
                try {
                    FindableView.ofPage(run);
                } finally {
                    noReach = false;
                }
                long lean = System.nanoTime() - t1;
                long[] leanNs = NS.clone();
                StringBuilder sb = new StringBuilder();
                sb.append(run.toolName()).append(',').append(id).append(',').append(step[0]).append(',')
                        .append(lines).append(',').append(els).append(',').append(full).append(',').append(lean);
                for (int i = 0; i < ns.length; i++) {
                    sb.append(',').append(count[i]).append(',').append(ns[i]);
                }
                sb.append(',').append(leanNs[Phase.EMPTY_QUERY.ordinal()]).append('\n');
                Files.writeString(Path.of(out), sb, StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND);
            } catch (IOException | RuntimeException e) {
                System.err.println("fv.profile: " + e);
            }
        };
    }
}
