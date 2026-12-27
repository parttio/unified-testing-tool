package com.vaadin.testing.unified.browserless;

import com.vaadin.flow.dom.Element;
import java.util.regex.Pattern;
import org.jsoup.Jsoup;
import org.jsoup.nodes.DataNode;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;

/**
 * An element's text on Browserless, as a browser's {@code textContent} holds it: Flow's
 * {@link Element#getTextRecursively()}, plus the text of each {@code innerHTML} property in it (#691). Flow's
 * {@code Html} and {@code setProperty("innerHTML", ..)} put markup there, which a browser renders as text; the
 * markup is parsed with jsoup, which ships with Flow, and its text taken as {@code textContent} takes it: text inside
 * {@code <style>} and {@code <script>} counts, comments don't. Not normalized: callers collapse whitespace.
 * {@link #visible} leaves hidden text out, as {@code innerText} does.
 */
final class ElementText {
    private ElementText() {}

    static String of(Element e) {
        StringBuilder text = new StringBuilder();
        append(e, text, false, false);
        return text.toString();
    }

    /**
     * The element's text a user sees, as a browser's {@code innerText} leaves hidden text out (#842): without the
     * text of an element made invisible on the server ({@code setVisible(false)}, whose text Flow never sends to the
     * browser), nor of one hidden by the {@code hidden} attribute or an inline {@code display: none}, in the element
     * tree and in {@code innerHTML} markup. A style sheet that hides an element is not seen here. Not normalized.
     */
    static String visible(Element e) {
        StringBuilder text = new StringBuilder();
        append(e, text, true, false);
        return text.toString();
    }

    /**
     * {@link #visible}, with a space between elements, as a browser's {@code innerText} breaks the line between
     * blocks: {@code Live Card declined}, not {@code LiveCard declined}. For the View Diffs, which tell the words an
     * action added (#1162). Not normalized.
     */
    static String shown(Element e) {
        StringBuilder text = new StringBuilder();
        append(e, text, true, true);
        return text.toString();
    }

    /**
     * The {@code textContent} a browser has: {@link #of} without the elements made invisible on the server, whose text
     * Flow never sends, but with those a style hides (#1224). Not normalized.
     */
    static String sent(Element e) {
        if (e.isTextNode()) {
            return e.getText();
        }
        if (!e.isVisible()) {
            return "";
        }
        StringBuilder text = new StringBuilder();
        String html = e.getProperty("innerHTML");
        if (html != null) {
            appendMarkup(Jsoup.parseBodyFragment(html).body(), text, false, false);
        }
        e.getChildren().forEach(child -> text.append(sent(child)));
        return text.toString();
    }

    private static void append(Element e, StringBuilder text, boolean visibleOnly, boolean apart) {
        if (e.isTextNode()) {
            text.append(e.getText());
            return;
        }
        if (visibleOnly && hidden(e)) {
            return;
        }
        if (apart) {
            text.append(' ');
        }
        String html = e.getProperty("innerHTML");
        if (html != null) {
            appendMarkup(Jsoup.parseBodyFragment(html).body(), text, visibleOnly, apart);
        }
        e.getChildren().forEach(child -> append(child, text, visibleOnly, apart));
    }

    private static void appendMarkup(Node node, StringBuilder text, boolean visibleOnly, boolean apart) {
        for (Node child : node.childNodes()) {
            if (child instanceof TextNode t) {
                text.append(t.getWholeText());
            } else if (child instanceof DataNode d) {
                text.append(d.getWholeData());
            } else if (!(visibleOnly && hiddenMarkup(child))) {
                if (apart) {
                    text.append(' ');
                }
                appendMarkup(child, text, visibleOnly, apart);
            }
        }
    }

    /** An element invisible on the server, or hidden by its {@code hidden} attribute or an inline {@code display: none}. */
    private static boolean hidden(Element e) {
        return !e.isVisible() || e.hasAttribute("hidden") || "none".equals(e.getStyle().get("display"));
    }

    /** A markup element hidden by its {@code hidden} attribute or an inline {@code display: none}. */
    private static boolean hiddenMarkup(Node node) {
        return node.hasAttr("hidden") || HIDDEN_STYLE.matcher(node.attr("style")).find();
    }

    private static final Pattern HIDDEN_STYLE =
            Pattern.compile("(^|;)\\s*display\\s*:\\s*none\\s*(!important\\s*)?(;|$)",
                    Pattern.CASE_INSENSITIVE);
}
