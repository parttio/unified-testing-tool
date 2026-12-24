package com.vaadin.testing.unified.internal;

import java.text.Normalizer;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Names a test that has no class or method, from the free text its Test Runner knows it by: the reports show the text,
 * and their directories are named after it.
 */
public final class ScenarioNames {
    private ScenarioNames() {}

    /** Longer names would reach the path length some file systems allow. */
    private static final int MAX_LENGTH = 80;

    /** How many tests of this JVM opened with each directory. */
    private static final Map<String, Integer> OPENED = new ConcurrentHashMap<>();

    /** The test's id: the n-th test of the same directory, from the second on, is its n-th invocation. */
    public static TestLifecycle.TestId id(String group, String name) {
        String groupDir = fileName(group);
        String nameDir = fileName(name);
        int n = OPENED.merge(groupDir + "/" + nameDir, 1, Integer::sum);
        return new TestLifecycle.TestId(groupDir, nameDir, name, n == 1 ? null : n, false, false);
    }

    /**
     * The text as a file name of ASCII letters, digits and {@code -}: accents are dropped, and a text that loses
     * letters or is cut short ends with its hash, to stay apart from others.
     */
    static String fileName(String text) {
        String plain = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String name = plain.replaceAll("[^A-Za-z0-9]+", "-").replaceAll("^-|-$", "");
        boolean lostLetters = plain.codePoints().anyMatch(c -> c > 127 && Character.isLetterOrDigit(c));
        if (name.isEmpty() || lostLetters || name.length() > MAX_LENGTH) {
            String start = name.substring(0, Math.min(name.length(), MAX_LENGTH));
            return (start.isEmpty() ? "test" : start) + "-" + Integer.toHexString(text.hashCode());
        }
        return name;
    }
}
