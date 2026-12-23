package com.vaadin.testing.unified.internal.report;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * The Unified Report's Vaadin web components are a prebuilt bundle, committed (ADR 0039): built from
 * {@code report-bundle/package-lock.json} by a maintainer, at the version the project's BOM names, so that bumping
 * {@code vaadin.version} can't leave them behind, and with nothing in it that reaches the network.
 */
class ReportComponentsTest {

    private static final Path LOCK = Path.of("report-bundle", "package-lock.json");

    @Test
    void everyVaadinPackageInTheLockIsTheVersionTheBomNames() throws IOException {
        Map<String, String> locked = lockedVaadinPackages();
        assertTrue(locked.containsKey("@vaadin/grid") && locked.containsKey("@vaadin/aura"), locked.toString());

        String bom = vaadinVersion();
        Map<String, String> mismatched = new TreeMap<>();
        locked.forEach((name, version) -> {
            if (!version.equals(bom)) {
                mismatched.put(name, version + ", the BOM has " + bom);
            }
        });
        assertEquals(Map.of(), mismatched, "bump them and rebuild the bundle, as report-bundle/README.md says");
    }

    @Test
    void theBundleWasBuiltFromThatVersion() throws IOException {
        assertTrue(resource("vaadin-components.js").startsWith("/* Vaadin web components " + vaadinVersion() + " "),
                "rebuild the bundle: report-bundle/README.md");
        assertTrue(resource("aura.css").startsWith("/* Aura " + vaadinVersion() + " "),
                "rebuild the bundle: report-bundle/README.md");
        // the live mode's (#1036), which a Replay's console serves
        assertTrue(resource("live-components.js").startsWith("/* Vaadin web components " + vaadinVersion() + " "),
                "rebuild the bundle: report-bundle/README.md");
    }

    @Test
    void theLiveModesBundleDefinesTheLitItsModulesImport() throws IOException {
        assertTrue(resource("live-components.js").contains("window.UnifiedLit"), "lit.js reads it");
        assertTrue(resource("lit.js").contains("window.UnifiedLit"));
        assertFalse(resource("live-components.js").contains("usage-stats/submit"));
        assertFalse(resource("vaadin-components.js").contains("UnifiedLit"), "a run's report has no live mode");
    }

    @Test
    void theBundleIsAClassicScriptThatAFileCanLoad() throws IOException {
        // Chromium refuses a module script from a page opened as a file://, which is how a downloaded report opens
        String bundle = resource("vaadin-components.js");
        assertFalse(Pattern.compile("(?m)^\\s*(import|export)\\s").matcher(bundle).find(), "not an ES module");
    }

    @Test
    void usageStatisticsAreTheOptOutAndTheThemeLoadsNoFont() throws IOException {
        // opened from disk the components take the page for development mode, where the collector would send
        assertFalse(resource("vaadin-components.js").contains("usage-stats/submit"));
        Matcher url = Pattern.compile("url\\(\\s*['\"]?(?!data:)([^)'\"]+)").matcher(resource("aura.css"));
        assertFalse(url.find(), () -> "the stylesheet loads " + url.group(1) + ": inline it");
    }

    /** Each {@code @vaadin} component package the lock resolves, and its version. */
    private static Map<String, String> lockedVaadinPackages() throws IOException {
        assertTrue(Files.isRegularFile(LOCK), LOCK.toAbsolutePath() + " (the test runs from unified-test-api)");
        Matcher entry = Pattern.compile("\"node_modules/(@vaadin/[^\"]+)\"\\s*:\\s*\\{[^{}]*?\"version\"\\s*:\\s*\"([^\"]+)\"")
                .matcher(Files.readString(LOCK));
        Map<String, String> packages = new TreeMap<>();
        while (entry.find()) {
            // released on their own, at their own versions
            if (!entry.group(1).equals("@vaadin/vaadin-usage-statistics")
                    && !entry.group(1).equals("@vaadin/vaadin-development-mode-detector")) {
                packages.put(entry.group(1), entry.group(2));
            }
        }
        return packages;
    }

    /** The web components' version of the BOM's Vaadin, as Flow's Grid lists it (in {@code vaadin-core} before 25.4). */
    private static String vaadinVersion() throws IOException {
        String json;
        try (InputStream in = ReportComponentsTest.class.getClassLoader()
                .getResourceAsStream("META-INF/VAADIN/versions/vaadin-grid-flow-versions.json")) {
            assertNotNull(in, "vaadin-grid-flow-versions.json is not on the test classpath");
            json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        Matcher entry = Pattern.compile("\\{[^{}]*}").matcher(json);
        while (entry.find()) {
            Matcher version = Pattern.compile("\"jsVersion\"\\s*:\\s*\"([^\"]+)\"").matcher(entry.group());
            if (entry.group().matches("(?s).*\"npmName\"\\s*:\\s*\"@vaadin/grid\".*") && version.find()) {
                return version.group(1);
            }
        }
        throw new AssertionError("no @vaadin/grid in vaadin-grid-flow-versions.json");
    }

    private static String resource(String name) throws IOException {
        try (InputStream in = ReportComponentsTest.class.getResourceAsStream(name)) {
            assertNotNull(in, name);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
