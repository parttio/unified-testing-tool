package com.vaadin.testing.unified.internal.console;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Reads the Java lookup the Findable View prints and a test contains (ADR 0026):
 * {@code page.find(UnifiedTextField.class).withLabel("Email")}. That is: an optional {@code page.}, then calls
 * separated by dots, each with arguments that are strings, numbers, {@code true}, {@code false} or class literals
 * ({@code UnifiedButton.class}). Nothing else of Java: no variables, no expressions, no lambdas.
 */
final class LookupParser {

    /** A class literal as written: {@code UnifiedButton} of {@code UnifiedButton.class}, or a qualified name. */
    record ClassName(String name) {
        @Override
        public String toString() {
            return name + ".class";
        }
    }

    /**
     * One call: {@code withLabel("Email")}.
     *
     * @param args {@link String}, {@link BigDecimal}, {@link Boolean} or {@link ClassName}
     */
    record Call(String method, List<Object> args) {
        @Override
        public String toString() {
            return method + "(" + args.stream().map(LookupParser::code).collect(Collectors.joining(", ")) + ")";
        }
    }

    /** The lookup could not be read: what was expected, at which character (1-based). */
    static final class Unreadable extends Exception {
        Unreadable(String message) {
            super(message, null, false, false);
        }
    }

    private final String text;
    private int at;

    private LookupParser(String text) {
        this.text = text;
    }

    /** The calls of the lookup, {@code page.} left out; at least one. */
    static List<Call> parse(String lookup) throws Unreadable {
        return new LookupParser(lookup).lookup();
    }

    /** The calls as Java again: {@code find(UnifiedTextField.class).withLabel("Email")}. */
    static String code(List<Call> calls) {
        return calls.stream().map(Call::toString).collect(Collectors.joining("."));
    }

    private List<Call> lookup() throws Unreadable {
        skipSpace();
        if (at == text.length()) {
            throw new Unreadable("give a lookup, as the Findable View prints it, such as "
                    + "page.find(UnifiedTextField.class).withLabel(\"Email\")");
        }
        int start = at;
        String first = identifier("a lookup that starts with page.find(");
        skipSpace();
        List<Call> calls = new ArrayList<>();
        if (peek() == '.') {
            if (!first.equals("page")) {
                at = start;
                throw unreadable("only lookups on page can be run here; “" + first + "” is a variable of the test");
            }
            at++;
            calls.add(call(identifier("a call after “page.”")));
        } else {
            calls.add(call(first));
        }
        skipSpace();
        while (peek() == '.') {
            at++;
            calls.add(call(identifier("a call after “.”")));
            skipSpace();
        }
        if (peek() == ';') {
            at++;
            skipSpace();
        }
        if (at < text.length()) {
            throw unreadable("expected “.” and a call, or the end of the lookup");
        }
        return calls;
    }

    private Call call(String method) throws Unreadable {
        skipSpace();
        expect('(', "“(” after " + method);
        List<Object> args = new ArrayList<>();
        skipSpace();
        if (peek() != ')') {
            args.add(argument(method));
            skipSpace();
            while (peek() == ',') {
                at++;
                args.add(argument(method));
                skipSpace();
            }
        }
        expect(')', "“,” or “)” in the arguments of " + method);
        return new Call(method, List.copyOf(args));
    }

    private Object argument(String method) throws Unreadable {
        skipSpace();
        char c = peek();
        if (c == '"') {
            return string();
        }
        if (c == '-' || Character.isDigit(c)) {
            return number();
        }
        if (Character.isJavaIdentifierStart(c)) {
            int start = at;
            StringBuilder name = new StringBuilder(identifier(""));
            skipSpace();
            while (peek() == '.') {
                at++;
                skipSpace();
                String part = identifier("a class name");
                if (part.equals("class")) {
                    return new ClassName(name.toString());
                }
                name.append('.').append(part);
                skipSpace();
            }
            String word = name.toString();
            if (word.equals("true") || word.equals("false")) {
                return Boolean.valueOf(word);
            }
            at = start;
            throw unreadable("“" + word + "” in the arguments of " + method + " is Java the console can't run: "
                    + "give strings in quotes, numbers, true, false or X.class");
        }
        throw unreadable("expected an argument of " + method + ": a string in quotes, a number, true, false or "
                + "X.class");
    }

    private String string() throws Unreadable {
        int start = at;
        at++;
        StringBuilder sb = new StringBuilder();
        while (at < text.length()) {
            char c = text.charAt(at++);
            if (c == '"') {
                return sb.toString();
            }
            if (c != '\\') {
                sb.append(c);
                continue;
            }
            if (at == text.length()) {
                break;
            }
            char e = text.charAt(at++);
            switch (e) {
                case 'n' -> sb.append('\n');
                case 't' -> sb.append('\t');
                case 'r' -> sb.append('\r');
                case 'b' -> sb.append('\b');
                case 'f' -> sb.append('\f');
                case 's' -> sb.append(' ');
                case '"', '\'', '\\' -> sb.append(e);
                case 'u' -> {
                    if (at + 4 > text.length()) {
                        at -= 2;
                        throw unreadable("expected four hex digits after \\u");
                    }
                    try {
                        sb.append((char) Integer.parseInt(text.substring(at, at + 4), 16));
                    } catch (NumberFormatException ex) {
                        at -= 2;
                        throw unreadable("expected four hex digits after \\u");
                    }
                    at += 4;
                }
                default -> {
                    at -= 2;
                    throw unreadable("“\\" + e + "” is no escape Java knows");
                }
            }
        }
        at = start;
        throw unreadable("the string is not closed: expected a closing \"");
    }

    private BigDecimal number() throws Unreadable {
        int start = at;
        if (peek() == '-') {
            at++;
        }
        while (at < text.length() && (Character.isDigit(text.charAt(at)) || text.charAt(at) == '.'
                || text.charAt(at) == '_')) {
            at++;
        }
        String digits = text.substring(start, at).replace("_", "");
        if (at < text.length() && "lLdDfF".indexOf(text.charAt(at)) >= 0) {
            at++;
        }
        try {
            return new BigDecimal(digits);
        } catch (NumberFormatException e) {
            at = start;
            throw unreadable("expected a number");
        }
    }

    private String identifier(String expected) throws Unreadable {
        skipSpace();
        int start = at;
        if (at < text.length() && Character.isJavaIdentifierStart(text.charAt(at))) {
            at++;
            while (at < text.length() && Character.isJavaIdentifierPart(text.charAt(at))) {
                at++;
            }
        }
        if (start == at) {
            throw unreadable("expected " + expected);
        }
        return text.substring(start, at);
    }

    private void expect(char c, String expected) throws Unreadable {
        if (peek() != c) {
            throw unreadable("expected " + expected);
        }
        at++;
    }

    private char peek() {
        return at < text.length() ? text.charAt(at) : '\0';
    }

    private void skipSpace() {
        while (at < text.length() && Character.isWhitespace(text.charAt(at))) {
            at++;
        }
    }

    /** {@code at character 27, “.withLable("Email")”: expected …}: where, and what is there. */
    private Unreadable unreadable(String what) {
        String rest = text.substring(at);
        String shown = rest.isEmpty() ? "the end" : "“" + (rest.length() > 40 ? rest.substring(0, 40) + "…" : rest)
                + "”";
        return new Unreadable("the lookup can't be read at character " + (at + 1) + ", " + shown + ": " + what);
    }

    static String code(Object arg) {
        if (arg instanceof String s) {
            return javaString(s);
        }
        if (arg instanceof BigDecimal n) {
            return n.toPlainString();
        }
        return String.valueOf(arg);
    }

    static String javaString(String value) {
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\t", "\\t")
                + "\"";
    }
}
