package com.vaadin.testing.unified.internal.logs;

import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/** {@code java.util.logging}: a handler on the root logger, for applications that don't log through Logback. */
final class JulHook {
    private JulHook() {}

    static ServerLogs.Hook attach() {
        Logger root = Logger.getLogger("");
        SimpleFormatter formatter = new SimpleFormatter();
        Handler handler = new Handler() {
            @Override
            public void publish(LogRecord record) {
                int level = record.getLevel().intValue();
                if (level >= Level.FINE.intValue() && ServerLogs.wants(level < Level.WARNING.intValue())) {
                    ServerLogs.logged(level >= Level.SEVERE.intValue() ? "ERROR"
                            : level >= Level.WARNING.intValue() ? "WARN"
                            : level >= Level.INFO.intValue() ? "INFO" : "DEBUG", record.getLoggerName(),
                            formatter.formatMessage(record), record.getThrown());
                }
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        };
        // the lines below WARNING reach it from a Replay's application packages only, which it sets to FINE
        handler.setLevel(Level.FINE);
        root.addHandler(handler);
        return new ServerLogs.Hook() {
            @Override
            public void detach() {
                root.removeHandler(handler);
            }

            @Override
            public Runnable debug(String packageName) {
                // held here until set back: java.util.logging keeps its loggers weakly
                Logger logger = Logger.getLogger(packageName);
                Level own = logger.getLevel();
                Logger parent = logger;
                while (parent != null && parent.getLevel() == null) {
                    parent = parent.getParent();
                }
                if (parent == null || parent.getLevel().intValue() > Level.FINE.intValue()) {
                    logger.setLevel(Level.FINE);
                    return () -> logger.setLevel(own);
                }
                return () -> { };
            }
        };
    }
}
