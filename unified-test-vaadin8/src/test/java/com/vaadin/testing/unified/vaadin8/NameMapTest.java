package com.vaadin.testing.unified.vaadin8;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** ADR 0034: the Name Map's format, where it is read from, and the failure that names it. */
class NameMapTest {

    private static NameMap parse(String text) throws IOException {
        return NameMap.parse("test.txt", new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void readsASelectorAndAContainerWithAPosition() throws IOException {
        NameMap map = parse("""
                # icon-only buttons of the old application
                Share = css: .v-button.share

                Delete account = in: actions 2
                Filter = css: [data-role=filter]
                """);

        assertTrue(map.has("Share") && map.has("Delete account") && map.has("Filter"));
        assertFalse(map.has("Help"));
        assertEquals(List.of(List.of("Share", "css", ".v-button.share"), List.of("Delete account", "in", "actions", 2),
                List.of("Filter", "css", "[data-role=filter]")), map.forScript());
    }

    @Test
    void aLineOfNeitherFormFailsNamingIt() {
        for (String line : List.of("Share", "Share = .share", "Share = in: actions", "Share = in: actions 0",
                " = css: .share", "Share = css:")) {
            IllegalStateException e = assertThrows(IllegalStateException.class, () -> parse("# map\n" + line));
            assertTrue(e.getMessage().startsWith("The Name Map test.txt, line 2: "), e.getMessage());
        }
    }

    @Test
    void isReadFromTheTestClasspathOrAFile(@TempDir Path dir) throws IOException {
        Files.writeString(dir.resolve(NameMap.DEFAULT), "Share = css: .share\n");
        try (URLClassLoader loader = new URLClassLoader(new URL[] {dir.toUri().toURL()}, null)) {
            NameMap map = NameMap.load(null, loader);
            assertTrue(map.has("Share"));
            assertEquals("the Name Map (vaadin8-name-map.txt)", map.describe());
        }
        Path other = dir.resolve("other-map.txt");
        Files.writeString(other, "Help = in: toolbar 1\n");
        assertTrue(NameMap.load(other.toString(), getClass().getClassLoader()).has("Help"));
        // none on the classpath: no stand-ins from it
        try (URLClassLoader empty = new URLClassLoader(new URL[0], null)) {
            assertTrue(NameMap.load(null, empty).isEmpty());
            IllegalStateException e = assertThrows(IllegalStateException.class,
                    () -> NameMap.load("missing-map.txt", empty));
            assertTrue(e.getMessage().contains(NameMap.SETTING), e.getMessage());
        }
    }

    @Test
    void aMissingEntryFailsNamingTheNameMap() throws IOException {
        NameMap map = parse("Share = css: .share");

        NameMap.MissingEntry e = map.missing("Help", "button", 2);

        assertEquals("No button named “Help” on Vaadin 8: 2 buttons render no name, no image alt and no tooltip,"
                + " and the Name Map (test.txt) has no entry “Help”. Add one to it: \"Help = css: <CSS selector>\", or"
                + " \"Help = in: <container id> <position>\".", e.getMessage());
        // the Unified API fails on it at once, without waiting
        assertTrue(e instanceof UnsupportedOperationException);
        assertNull(NameMap.entry("no equals sign"));
    }
}
