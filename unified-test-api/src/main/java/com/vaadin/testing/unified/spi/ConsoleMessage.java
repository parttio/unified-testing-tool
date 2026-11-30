package com.vaadin.testing.unified.spi;

/**
 * One message of the browser's console, as {@link AdapterSession#consoleMessages()} gives it.
 *
 * @param level {@code ERROR} ({@code console.error} and the exceptions no script caught), {@code WARN},
 *        {@code INFO} ({@code console.log} and {@code console.info}) or {@code DEBUG}
 * @param text the message, with where it came from when the message doesn't say
 */
public record ConsoleMessage(String level, String text) {
}
