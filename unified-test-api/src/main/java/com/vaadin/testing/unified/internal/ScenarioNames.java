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

    /** Words with one space between them: the only texts whose file name can't be another text's. */
    private static final String PLAIN = "\\w+( \\w+)*";

    /** A group named after a file, {@code user-profile} for {@code user-profile.feature}. */
    private static final String PLAIN_FILE = "\\w+(-\\w+)*";

    /** The test's id: the n-th test of the same group and name, from the second on, is its n-th invocation. */
    public static TestLifecycle.TestId id(String group, String name) {
        String groupDir = group.length() <= MAX_LENGTH && group.matches(PLAIN_FILE) ? group : fileName(group);
        String nameDir = fileName(name);
        int n = OPENED.merge(groupDir + "/" + nameDir, 1, Integer::sum);
        return new TestLifecycle.TestId(groupDir, nameDir, name, n == 1 ? null : n, false, false);
    }

    /**
     * The text as a file name of ASCII letters, digits, {@code _} and {@code -}. A plain text keeps its words; any
     * other, such as {@code Price < 100}, ends with its hash, to stay apart from one that differs only in what the
     * file name leaves out, such as {@code Price > 100}.
     */
    static String fileName(String text) {
        String withoutAccents = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String name = withoutAccents.replaceAll("\\W+", "-").replaceAll("^-|-$", "");
        if (text.length() <= MAX_LENGTH && text.matches(PLAIN)) {
            return name;
        }
        String start = name.substring(0, Math.min(name.length(), MAX_LENGTH));
        return (start.isEmpty() ? "test" : start) + "-" + Integer.toHexString(text.hashCode());
    }
}
