package com.vaadin.testing.unified.productvideo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A Product Video's narration lines as WebVTT (#1102). */
class CaptionsTest {

    @Test
    void eachLineIsACueFromItsStartToTheNextLine() {
        Captions captions = new Captions();
        captions.start("Open a person", 1200);
        captions.start("Save keeps your changes", 3500);
        captions.end(5000);
        captions.end(6000); // no line shown: nothing
        assertEquals(List.of(new Captions.Cue(1200, 3500, "Open a person"),
                new Captions.Cue(3500, 5000, "Save keeps your changes")), captions.cues());
    }

    @Test
    void aTitleCardCoversTheLineThenItShowsAgain() {
        Captions captions = new Captions();
        captions.start("Under the card", 1000);
        captions.cover(2000);
        captions.uncover(4000);
        captions.end(5000);
        captions.cover(6000); // nothing shown: nothing comes back
        captions.uncover(7000);
        assertEquals(List.of(new Captions.Cue(1000, 2000, "Under the card"),
                new Captions.Cue(4000, 5000, "Under the card")), captions.cues());
    }

    @Test
    void theFileIsWebVtt() {
        String vtt = Captions.webVtt(List.of(new Captions.Cue(1200, 3500, "Open a person"),
                new Captions.Cue(3_723_004, 3_725_000, "Prices <b> & --> things")));
        assertEquals("""
                WEBVTT

                1
                00:00:01.200 --> 00:00:03.500
                Open a person

                2
                01:02:03.004 --> 01:02:05.000
                Prices &lt;b&gt; &amp; --&gt; things
                """, vtt);
    }

    @Test
    void aBlankLineInsideALineWouldEndItsCue() {
        assertEquals("one\ntwo", Captions.escape("one\n\n  \ntwo"));
    }

    @Test
    void theCaptionsGoBesideTheVideo() {
        assertEquals(Path.of("a/video.vtt"), Captions.beside(Path.of("a/video.webm")));
        assertEquals(Path.of("a/profile.v2.vtt"), Captions.beside(Path.of("a/profile.v2.webm")));
        assertEquals(Path.of("a/clip.vtt"), Captions.beside(Path.of("a/clip")));
    }

    @Test
    void withoutALineNothingIsWritten(@TempDir Path dir) throws Exception {
        new Captions().write(dir.resolve("video.vtt"), 1000);
        assertFalse(Files.exists(dir.resolve("video.vtt")));
    }
}
