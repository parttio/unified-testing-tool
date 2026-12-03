package com.vaadin.testing.unified.internal.console;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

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
 * The console page's bundled components (ADR 0029) are the Vaadin version the project's BOM names, so that the
 * console looks and behaves like the applications its users test, and bumping {@code vaadin.version} can't leave
 * them behind.
 */
class ConsoleComponentsTest {

    private static final Path FRONTEND = Path.of("src/main/frontend");

    @Test
    void everyBundledVaadinPackageIsTheVersionTheBomNames() throws IOException {
        Map<String, String> bom = bomVersions();
        Map<String, String> locked = lockedVaadinPackages();
        assertFalse(locked.isEmpty(), "no @vaadin package in package-lock.json");

        Map<String, String> differ = new TreeMap<>();
        locked.forEach((name, version) -> {
            String expected = bom.get(name);
            if (expected != null && !expected.equals(version)) {
                differ.put(name, version + ", the BOM has " + expected);
            }
        });
        assertEquals(Map.of(), differ, "change the @vaadin versions and overrides in src/main/frontend/package.json"
                + " to the BOM's and run `npm install` there");
    }

    @Test
    void theBundleIsInTheJarBesideThePage() {
        assertNotNull(ConsoleComponents.file("/console-components.js"), "build the module with Maven");
        assertNotNull(ConsoleComponents.file("/console-components.css"), "build the module with Maven");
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

    /** Every {@code @vaadin} package the lockfile installs, and its version. */
    private static Map<String, String> lockedVaadinPackages() throws IOException {
        String lock = Files.readString(FRONTEND.resolve("package-lock.json"));
        Map<String, String> packages = new TreeMap<>();
        Matcher m = Pattern.compile("\"node_modules/(@vaadin/[^\"]+)\"\\s*:\\s*\\{\\s*\"version\"\\s*:\\s*\"([^\"]+)\"")
                .matcher(lock);
        while (m.find()) {
            packages.put(m.group(1), m.group(2));
        }
        return packages;
    }
}
