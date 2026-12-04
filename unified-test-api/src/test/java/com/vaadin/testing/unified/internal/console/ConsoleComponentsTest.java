package com.vaadin.testing.unified.internal.console;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * The console page loads its Vaadin components from the CDN (ADR 0030) at the version the project's BOM names, so
 * that the console looks and behaves like the applications its users test, and bumping {@code vaadin.version} can't
 * leave them behind.
 */
class ConsoleComponentsTest {

    /** A package the page loads, and its version: {@code https://cdn.jsdelivr.net/npm/<package>@<version>/…}. */
    private static final Pattern CDN_PACKAGE = Pattern.compile(
            Pattern.quote(ConsoleEndpoint.CDN) + "/npm/((?:@[^/@\"']+/)?[^/@\"']+)@([^/\"']+)/");

    @Test
    void everyVaadinPackageThePageLoadsIsTheVersionTheBomNames() throws IOException {
        Map<String, String> bom = bomVersions();
        Map<String, Set<String>> loaded = cdnPackages(page());
        assertTrue(loaded.containsKey("@vaadin/button") && loaded.containsKey("@vaadin/aura"), loaded.toString());

        Map<String, String> mismatched = new TreeMap<>();
        loaded.forEach((name, versions) -> {
            // the components' own dependencies (component-base, a11y-base, …) are released with them; usage
            // statistics are a package of their own, at its own version
            String expected = name.equals("@vaadin/vaadin-usage-statistics") || !name.startsWith("@vaadin/") ? null
                    : bom.getOrDefault(name, bom.get("@vaadin/button"));
            if (expected != null && !versions.equals(Set.of(expected))) {
                mismatched.put(name, versions + ", the BOM has " + expected);
            }
        });
        assertEquals(Map.of(), mismatched, "bump them as CONTRIBUTING.md says, under “Build and run”");
    }

    @Test
    void aVersionThatDiffersFromTheBomsIsFound() throws IOException {
        String bumped = page().replace("@vaadin/component-base@" + bomVersions().get("@vaadin/button") + "/",
                "@vaadin/component-base@25.0.0/");

        assertEquals(Set.of("25.0.0"), cdnPackages(bumped).get("@vaadin/component-base"));
    }

    @Test
    void everyPackageIsLoadedAtOneVersionOnly() throws IOException {
        Map<String, Set<String>> twice = new TreeMap<>();
        cdnPackages(page()).forEach((name, versions) -> {
            if (versions.size() > 1) {
                twice.put(name, versions);
            }
        });
        assertEquals(Map.of(), twice, "a package under two URLs defines its custom elements twice");
    }

    @Test
    void thePageLoadsNothingFromAnotherSite() throws IOException {
        Matcher url = Pattern.compile("(?:https?:)?//[\\w.-]+").matcher(page());
        Set<String> sites = new TreeSet<>();
        while (url.find()) {
            sites.add(url.group());
        }
        assertEquals(Set.of(ConsoleEndpoint.CDN), sites);
    }

    @Test
    void usageStatisticsAreTheOptOut() throws IOException {
        assertTrue(page().contains("\"@vaadin/vaadin-usage-statistics/vaadin-usage-statistics.js\": \""
                + ConsoleEndpoint.CDN + "/npm/@vaadin/vaadin-usage-statistics@"), "mapped to its opt-out");
        assertTrue(page().contains("/vaadin-usage-statistics-optout.js\""), "mapped to its opt-out");
    }

    private static String page() throws IOException {
        try (InputStream in = ConsoleComponentsTest.class.getResourceAsStream("console-page.html")) {
            assertNotNull(in);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static Map<String, Set<String>> cdnPackages(String page) {
        Map<String, Set<String>> packages = new TreeMap<>();
        Matcher m = CDN_PACKAGE.matcher(page);
        while (m.find()) {
            packages.computeIfAbsent(m.group(1), k -> new TreeSet<>()).add(m.group(2));
        }
        assertFalse(packages.isEmpty(), "the page loads no package from " + ConsoleEndpoint.CDN);
        return packages;
    }

    /** The npm packages of the BOM's Vaadin version, and their versions, as {@code vaadin-core} lists them. */
    private static Map<String, String> bomVersions() throws IOException {
        String json;
        try (InputStream in = ConsoleComponentsTest.class.getClassLoader()
                .getResourceAsStream("META-INF/VAADIN/versions/vaadin-core-versions.json")) {
            assertNotNull(in, "vaadin-core-versions.json is not on the test classpath");
            json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        Map<String, String> versions = new TreeMap<>();
        Matcher entry = Pattern.compile("\\{[^{}]*}").matcher(json);
        while (entry.find()) {
            Matcher name = Pattern.compile("\"npmName\"\\s*:\\s*\"([^\"]+)\"").matcher(entry.group());
            Matcher version = Pattern.compile("\"jsVersion\"\\s*:\\s*\"([^\"]+)\"").matcher(entry.group());
            if (name.find() && version.find()) {
                versions.put(name.group(1), version.group(1));
            }
        }
        assertFalse(versions.isEmpty(), "no npm package in vaadin-core-versions.json");
        return versions;
    }
}
