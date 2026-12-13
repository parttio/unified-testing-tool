package com.vaadin.testing.unified.productvideo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * A Product Video's narration lines with their times in the video, written as WebVTT next to it (#1102): subtitles
 * for a player, a video site or an editor, and a script with timings for a voice made later. Lines that
 * {@code captions(false)} doesn't draw are in it too.
 */
final class Captions {

    /** One line: from {@code startMs} to {@code endMs} into the video. */
    record Cue(long startMs, long endMs, String text) {}

    private final List<Cue> cues = new ArrayList<>();
    /** The line being shown, and when it began; null when none is. */
    private String open;
    private long openedMs;
    /** The line a title card covers, shown again once the card is gone; null when there's none. */
    private String covered;

    /** A line begins, ending the one before. */
    synchronized void start(String text, long atMs) {
        end(atMs);
        open = text;
        openedMs = atMs;
    }

    /** The line shown ends, if any. */
    synchronized void end(long atMs) {
        if (open != null && atMs > openedMs) {
            cues.add(new Cue(openedMs, atMs, open));
        }
        open = null;
        covered = null;
    }

    /** A title card covers the line shown: it ends, and is shown again by {@link #uncover(long)}. */
    synchronized void cover(long atMs) {
        String line = open;
        end(atMs);
        covered = line;
    }

    /** The title card is gone: the line it covered, if any, shows again. */
    synchronized void uncover(long atMs) {
        String line = covered;
        covered = null;
        if (line != null) {
            start(line, atMs);
        }
    }

    synchronized List<Cue> cues() {
        return List.copyOf(cues);
    }

    /** Ends the line shown, then writes the lines as WebVTT; nothing when there are none. */
    synchronized void write(Path file, long endMs) throws IOException {
        end(endMs);
        if (cues.isEmpty()) {
            return;
        }
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }
        Files.writeString(file, webVtt(cues), StandardCharsets.UTF_8);
    }

    /** The lines as a WebVTT file: numbered cues, each with its times and its text, escaped. */
    static String webVtt(List<Cue> cues) {
        StringBuilder out = new StringBuilder("WEBVTT\n");
        int n = 0;
        for (Cue cue : cues) {
            out.append('\n').append(++n).append('\n')
                    .append(time(cue.startMs())).append(" --> ").append(time(cue.endMs())).append('\n')
                    .append(escape(cue.text())).append('\n');
        }
        return out.toString();
    }

    /** {@code hh:mm:ss.mmm}. */
    static String time(long ms) {
        return String.format("%02d:%02d:%02d.%03d", ms / 3_600_000, ms / 60_000 % 60, ms / 1000 % 60, ms % 1000);
    }

    /** A cue's text can't hold {@code -->}, a blank line or markup characters. */
    static String escape(String text) {
        return text.strip().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replaceAll("\\R\\s*\\R", "\n");
    }

    /** The captions file of a video: the same name, with {@code .vtt}. */
    static Path beside(Path video) {
        String name = video.getFileName().toString();
        int dot = name.lastIndexOf('.');
        return video.resolveSibling((dot > 0 ? name.substring(0, dot) : name) + ".vtt");
    }
}
