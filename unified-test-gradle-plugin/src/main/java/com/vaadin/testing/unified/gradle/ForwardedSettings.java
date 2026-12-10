package com.vaadin.testing.unified.gradle;

import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import org.gradle.api.tasks.Input;
import org.gradle.process.CommandLineArgumentProvider;

/**
 * The {@code vaadin.testing.*} settings of the Gradle command line, and JUnit's timeout mode, given to the test JVM.
 * Gradle keeps {@code -D} in its own JVM; without these, a Replay line ({@code ./gradlew test --tests '…'
 * -Dvaadin.testing.replay.step=3}) runs to the end, and a Review Server job's evidence goes to the run's directory
 * instead of the job's. It is the {@code build.gradle} snippet of the CI guide, applied by the plugin.
 *
 * <p>The settings are an input of the test task, so a line with other settings runs the tests again.
 */
public class ForwardedSettings implements CommandLineArgumentProvider {

    static final String PREFIX = "vaadin.testing.";
    static final String TIMEOUT_MODE = "junit.jupiter.execution.timeout.mode";

    /** The settings, read from the Gradle JVM's system properties when the tests run. */
    @Input
    public Map<String, String> getSettings() {
        return settings(System.getProperties());
    }

    @Override
    public Iterable<String> asArguments() {
        return arguments(System.getProperties());
    }

    static Map<String, String> settings(Properties properties) {
        Map<String, String> out = new TreeMap<>();
        for (String key : properties.stringPropertyNames()) {
            if (key.startsWith(PREFIX) || key.equals(TIMEOUT_MODE)) {
                out.put(key, properties.getProperty(key));
            }
        }
        return out;
    }

    /** What the test JVM gets for these system properties. */
    static List<String> arguments(Properties properties) {
        return settings(properties).entrySet().stream().map(e -> "-D" + e.getKey() + "=" + e.getValue()).toList();
    }
}
