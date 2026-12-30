package com.vaadin.testing.unified.browserless;

import com.vaadin.flow.dom.Element;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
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
 * {@link #visible} leaves hidden text out, as {@code innerText} does, and {@link #lines} breaks lines as it does too.
 */
final class ElementText {
    private ElementText() {}

    static String of(Element e) {
        StringBuilder text = new StringBuilder();
        append(e, text, false, Apart.NOTHING, false);
        return text.toString();
    }

    /**
     * The element's text a user sees, as a browser's {@code innerText} leaves hidden text out (#842): without the
     * text of an element made invisible on the server ({@code setVisible(false)}, whose text Flow never sends to the
     * browser), nor of one hidden by the {@code hidden} attribute or an inline {@code display: none}, in the element
     * tree and in {@code innerHTML} markup, nor of the content of a closed {@code Details} or accordion panel (#864).
     * A style sheet that hides an element is not seen here. Not normalized.
     */
    static String visible(Element e) {
        StringBuilder text = new StringBuilder();
        append(e, text, true, Apart.NOTHING, false);
        return text.toString();
    }

    /**
     * {@link #visible}, with a space between elements, as a browser's {@code innerText} breaks the line between
     * blocks: {@code Live Card declined}, not {@code LiveCard declined}. For the View Diffs, which tell the words an
     * action added (#1162). Not normalized.
     */
    static String shown(Element e) {
        StringBuilder text = new StringBuilder();
        append(e, text, true, Apart.ELEMENTS, false);
        return text.toString();
    }

    /**
     * {@link #visible}, with a space around each block, where a browser's {@code innerText} breaks the line: two
     * {@code Div}s read {@code 1 Turku}, two {@code Span}s {@code 1Turku}. A block is an element whose tag, inline
     * {@code display} or flex container makes it one; a style sheet's {@code display}, a
     * {@code float} and an absolute position are not seen here. For grid cells
     * and headers, which a browser reads as {@code innerText}. Not normalized.
     */
    static String lines(Element e) {
        StringBuilder text = new StringBuilder();
        append(e, text, true, Apart.BLOCKS, false);
        return text.toString();
    }

    /** What is set apart from the text around it by a space. */
    private enum Apart { NOTHING, ELEMENTS, BLOCKS }

    /** @param inFlex whether {@code e}'s parent lays its children out as blocks of their own */
    private static void append(Element e, StringBuilder text, boolean visibleOnly, Apart apart, boolean inFlex) {
        if (e.isTextNode()) {
            text.append(e.getText());
            return;
        }
        if (visibleOnly && hidden(e)) {
            return;
        }
        String display = e.getStyle().get("display");
        boolean block = apart == Apart.BLOCKS && (inFlex || block(e.getTag(), display));
        if (block || apart == Apart.ELEMENTS) {
            text.append(' ');
        }
        boolean flex = flex(e.getTag(), display);
        String html = e.getProperty("innerHTML");
        if (html != null) {
            appendMarkup(Jsoup.parseBodyFragment(html).body(), text, visibleOnly, apart, flex);
        }
        e.getChildren().forEach(child -> append(child, text, visibleOnly, apart, flex));
        if (block) {
            text.append(' ');
        }
    }

    private static void appendMarkup(Node node, StringBuilder text, boolean visibleOnly, Apart apart,
            boolean inFlex) {
        for (Node child : node.childNodes()) {
            if (child instanceof TextNode t) {
                text.append(t.getWholeText());
            } else if (child instanceof DataNode d) {
                text.append(d.getWholeData());
            } else if (!(visibleOnly && hiddenMarkup(child))) {
                Matcher style = DISPLAY_STYLE.matcher(child.attr("style"));
                String display = style.find() ? style.group(1).toLowerCase(Locale.ROOT) : null;
                boolean block = apart == Apart.BLOCKS && (inFlex || block(child.nodeName(), display));
                if (block || apart == Apart.ELEMENTS) {
                    text.append(' ');
                }
                appendMarkup(child, text, visibleOnly, apart, flex(child.nodeName(), display));
                if (block) {
                    text.append(' ');
                }
            }
        }
    }

    /** Whether a browser sets the element apart on lines of its own: by its inline {@code display}, else its tag. */
    private static boolean block(String tag, String display) {
        return display == null ? BLOCK_TAGS.contains(tag)
                : !display.startsWith("inline") && !display.equals("contents");
    }

    /** Whether the element lays its children out as flex or grid items, each a block. */
    private static boolean flex(String tag, String display) {
        return display == null ? FLEX_TAGS.contains(tag) : display.endsWith("flex") || display.endsWith("grid");
    }

    /** Vaadin's layouts, and a tab, whose children are items of a flex or grid container, by their own style sheet. */
    private static final Set<String> FLEX_TAGS = Set.of("vaadin-form-layout", "vaadin-form-row",
            "vaadin-horizontal-layout", "vaadin-split-layout", "vaadin-tab", "vaadin-vertical-layout");

    /** The tags a browser shows as a block, or in a table's cell, or as a line break. */
    private static final Set<String> BLOCK_TAGS = Set.of("address", "article", "aside", "blockquote", "br",
            "caption", "dd", "details", "div", "dl", "dt", "fieldset", "figcaption", "figure", "footer",
            "form", "h1", "h2", "h3", "h4", "h5", "h6", "header", "hr", "legend", "li", "main", "menu",
            "nav", "ol", "p", "pre", "section", "summary", "table", "td", "th", "tr", "ul",
            "vaadin-accordion-panel", "vaadin-card", "vaadin-details", "vaadin-form-layout",
            "vaadin-horizontal-layout", "vaadin-item", "vaadin-scroller", "vaadin-split-layout",
            "vaadin-tab", "vaadin-vertical-layout");

    private static final Pattern DISPLAY_STYLE =
            Pattern.compile("(?:^|;)\\s*display\\s*:\\s*([a-z-]+)", Pattern.CASE_INSENSITIVE);

    /**
     * An element invisible on the server, hidden by its {@code hidden} attribute or an inline {@code display: none}, or
     * the content of a closed {@code Details} or accordion panel.
     */
    private static boolean hidden(Element e) {
        return !e.isVisible() || e.hasAttribute("hidden") || "none".equals(e.getStyle().get("display"))
                || BrowserlessCoreSetAccess.DetailsAccessImpl.inClosedContent(e);
    }

    /** A markup element hidden by its {@code hidden} attribute or an inline {@code display: none}. */
    private static boolean hiddenMarkup(Node node) {
        return node.hasAttr("hidden") || HIDDEN_STYLE.matcher(node.attr("style")).find();
    }

    private static final Pattern HIDDEN_STYLE =
            Pattern.compile("(^|;)\\s*display\\s*:\\s*none\\s*(!important\\s*)?(;|$)",
                    Pattern.CASE_INSENSITIVE);
}
