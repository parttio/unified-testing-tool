package com.vaadin.testing.unified.vaadin8;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The Name Map (ADR 0034): the last stand-in name of a Vaadin 8 control that renders no name, has no image icon with
 * an alt and no tooltip. A test resource of the Vaadin 8 Testing Tool, one entry a line, the name the migrated
 * application gives the control (its {@code aria-label}), {@code =}, and a lookup in the old application:
 * <pre>
 * # a CSS selector: the control it matches, or the control it is inside
 * Share = css: .v-button.share
 * # a container's id and a position: the control at that position, from 1, among the controls of the asked type
 * # inside the component with that id
 * Settings = in: actions 2
 * </pre>
 * Blank lines and lines starting with {@code #} are left out; a name runs to the first {@code =}. It is read from
 * the test classpath, {@value #DEFAULT} unless the setting {@value #SETTING} names another resource or a file.
 */
final class NameMap {

    /** The setting naming the Name Map: a classpath resource, else a file. */
    static final String SETTING = "vaadin.testing.vaadin8.name-map";
    /** The Name Map's resource when the setting doesn't name one. */
    static final String DEFAULT = "vaadin8-name-map.txt";

    /** One entry: the name, and the lookup it stands for. */
    record Entry(String name, String kind, String target, int position) {

        /** The entry as the page's script takes it: {@code [name, "css", selector]} or {@code [name, "in", id, n]}. */
        List<Object> forScript() {
            return "css".equals(kind) ? List.of(name, kind, target) : List.of(name, kind, target, position);
        }

        @Override
        public String toString() {
            return name + " = " + ("css".equals(kind) ? "css: " + target : "in: " + target + " " + position);
        }
    }

    private static final Pattern IN = Pattern.compile("(\\S+)\\s+(\\d+)");

    private final String source;
    private final Map<String, Entry> entries;

    NameMap(String source, Map<String, Entry> entries) {
        this.source = source;
        this.entries = java.util.Collections.unmodifiableMap(new LinkedHashMap<>(entries)); // in the file's order
    }

    /** No entries: no Name Map on the classpath. */
    static NameMap empty(String source) {
        return new NameMap(source, Map.of());
    }

    /** Where it was read from, as a failure names it: {@code the Name Map (vaadin8-name-map.txt)}. */
    String describe() {
        return "the Name Map (" + source + ")";
    }

    boolean has(String name) {
        return entries.containsKey(name);
    }

    boolean isEmpty() {
        return entries.isEmpty();
    }

    /** The entries, as the page's script takes them. */
    List<List<Object>> forScript() {
        List<List<Object>> all = new ArrayList<>();
        entries.values().forEach(e -> all.add(e.forScript()));
        return all;
    }

    /**
     * The Name Map the setting names, or {@value #DEFAULT} on the classpath; empty when there is none. A Name Map
     * the setting names that can't be found, or a line that can't be read, fails, naming it.
     */
    static NameMap load(String setting, ClassLoader loader) {
        String name = setting == null || setting.isBlank() ? DEFAULT : setting.strip();
        String resource = name.startsWith("/") ? name.substring(1) : name;
        try (InputStream in = loader.getResourceAsStream(resource)) {
            if (in != null) {
                return parse(name, in);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Can't read the Name Map " + name, e);
        }
        Path file = Path.of(name);
        if (setting != null && !setting.isBlank()) {
            if (!Files.isRegularFile(file)) {
                throw new IllegalStateException("The Name Map " + name + " (" + SETTING + ") is neither on the"
                        + " test classpath nor a file");
            }
            try (InputStream in = Files.newInputStream(file)) {
                return parse(name, in);
            } catch (IOException e) {
                throw new UncheckedIOException("Can't read the Name Map " + name, e);
            }
        }
        return empty(name);
    }

    static NameMap parse(String source, InputStream in) throws IOException {
        Map<String, Entry> entries = new LinkedHashMap<>();
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        String line;
        int number = 0;
        while ((line = reader.readLine()) != null) {
            number++;
            String text = line.strip();
            if (text.isEmpty() || text.startsWith("#")) {
                continue;
            }
            Entry entry = entry(text);
            if (entry == null) {
                throw new IllegalStateException("The Name Map " + source + ", line " + number + ": \"" + text
                        + "\" is not <name> = css: <selector>, nor <name> = in: <container id> <position>");
            }
            entries.putIfAbsent(entry.name(), entry);
        }
        return new NameMap(source, entries);
    }

    /** One line's entry, or null when it is neither form. */
    static Entry entry(String line) {
        int eq = line.indexOf('=');
        if (eq <= 0) {
            return null;
        }
        String name = line.substring(0, eq).strip();
        String lookup = line.substring(eq + 1).strip();
        if (name.isEmpty()) {
            return null;
        }
        if (lookup.startsWith("css:")) {
            String selector = lookup.substring(4).strip();
            return selector.isEmpty() ? null : new Entry(name, "css", selector, 0);
        }
        if (lookup.startsWith("in:")) {
            Matcher m = IN.matcher(lookup.substring(3).strip());
            if (m.matches() && Integer.parseInt(m.group(2)) > 0) {
                return new Entry(name, "in", m.group(1), Integer.parseInt(m.group(2)));
            }
        }
        return null;
    }

    /**
     * The failure of a lookup by a name nothing of its kind has, while some of its kind have no name at all (no
     * rendered name, image alt or tooltip) and the Name Map has no entry for it: an
     * {@link UnsupportedOperationException}, which the Unified API fails on at once, since waiting can't name them.
     */
    static final class MissingEntry extends UnsupportedOperationException {
        MissingEntry(String message) {
            super(message);
        }
    }

    MissingEntry missing(String wanted, String kind, int nameless) {
        return new MissingEntry("No " + kind + " named “" + wanted + "” on Vaadin 8: " + nameless + " "
                + kind + (nameless == 1 ? " renders" : "s render") + " no name, no image alt and no tooltip, and "
                + describe() + " has no entry “" + wanted + "”. Add one to it: \"" + wanted
                + " = css: <CSS selector>\", or \"" + wanted + " = in: <container id> <position>\".");
    }
}
