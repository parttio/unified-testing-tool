package com.vaadin.testing.unified.internal;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Where the Unified API prints on its own behalf: the User Steps in the CI log, the Replay's lines, the Viewport
 * Comparison's Markdown. Always UTF-8, whatever the test JVM's {@code stdout.encoding}: since JDK 18 that comes from
 * the locale, and a POSIX locale would print “”, ✔ and ✘ as {@code ?} (#789).
 * <p>
 * It writes the encoded bytes to whatever {@link System#out} is at the time, never to {@link java.io.FileDescriptor#out}:
 * Surefire and Failsafe replace {@code System.out} to capture a test's output into their reports, and writing past
 * them would corrupt their channel. Each flush hands {@code System.out} whole characters in one write, and an
 * application's or a test's own {@code System.out} is left as it is.
 */
public final class BuildOutput {
    private BuildOutput() {}

    private static final PrintStream OUT = new PrintStream(new OutputStream() {
        private final ByteArrayOutputStream pending = new ByteArrayOutputStream();

        @Override
        public synchronized void write(int b) {
            pending.write(b);
        }

        @Override
        public synchronized void write(byte[] b, int off, int len) {
            pending.write(b, off, len);
        }

        @Override
        public synchronized void flush() {
            PrintStream out = System.out;
            out.write(pending.toByteArray(), 0, pending.size());
            out.flush();
            pending.reset();
        }
    }, true, StandardCharsets.UTF_8);

    /** The build's standard output, in UTF-8; a line is written when it ends. */
    public static PrintStream stdout() {
        return OUT;
    }
}
