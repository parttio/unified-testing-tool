package com.vaadin.testing.unified;

import java.util.List;

/**
 * Portable, low-level handle to one component. Every Testing Tool supports these operations:
 * Browserless on the server-side element and component, browser Testing Tools on the DOM.
 * On Browserless a property is the server-side value; it equals the browser's only for properties Flow
 * synchronises.
 * <p>
 * Actions wait until the component is visible and enabled, then for the server round-trip (Auto-Wait).
 */
public interface UnifiedElement extends HasEscapeHatch {
    String getTag();

    /**
     * The element's text as in the DOM ({@code textContent}), whitespace collapsed and trimmed. The same on
     * every Testing Tool: CSS doesn't change it ({@code text-transform}, hidden descendants, line breaks
     * between flex items). A tooltip ({@code setTooltipText}) is not part of it. For the text as rendered, see
     * {@link #getVisibleText()}.
     */
    String getText();

    /**
     * The text as the browser renders it ({@code innerText}): CSS applied, hidden parts left out, line breaks
     * between blocks. Needs a real browser ({@code @RequiresBrowser}).
     */
    String getVisibleText();

    /**
     * What a screen reader announces, approximated the same on every Testing Tool, in this order: the
     * {@code aria-label} attribute, the {@code accessibleName} property ({@code setAriaLabel} on a field), the text
     * of the {@code aria-labelledby} target, the {@code label} property, the text. What
     * {@code withAccessibleName(..)} matches. The default skips {@code aria-labelledby}; the Testing Tools' own
     * elements don't.
     */
    default String getAccessibleName() {
        for (String value : new String[] { getAttribute("aria-label"), getProperty("accessibleName"),
                getProperty("label") }) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return getText();
    }

    String getProperty(String name);
    Integer getPropertyInteger(String name);
    Boolean getPropertyBoolean(String name);
    void setProperty(String name, Object value);

    String getAttribute(String name);

    /** Computed CSS value. Needs a real browser ({@code @RequiresBrowser}). */
    String getCssValue(String property);

    /**
     * The value the element's inline style declares for a property, as written ({@code var(--gap)}, not the
     * computed value), or null. The same on every Testing Tool. {@code name} is dash-separated or camelCase.
     */
    String getInlineStyle(String name);

    boolean isVisible();
    boolean isEnabled();

    /**
     * Whether focus is on the element, where the keyboard types: it is the focused element, or a web component whose
     * own part has it, such as a text field's input or a grid's cell. Not an element focus is merely inside, such as
     * a dialog or a layout around a focused button. In a browser, the page's {@code activeElement}, through shadow
     * roots. Browserless has no browser focus: it reads what its own focus tracking last focused, by
     * {@link #focus()}, a click or typing, or by the application's {@code focus()} on a component.
     */
    boolean hasFocus();

    /**
     * Whether the element is the page's full screen ({@code document.fullscreenElement}, through shadow roots): it
     * fills the screen, as after {@code requestFullscreen()}. Not an element inside the one in full screen. Needs a
     * real browser ({@code @RequiresBrowser}).
     */
    boolean isFullScreen();

    /**
     * Where the element is drawn: its border box, in CSS pixels from the top left of the Viewport, as the browser
     * lays it out ({@code getBoundingClientRect()}). Read once, not retried. Needs a real browser
     * ({@code @RequiresBrowser}): Browserless lays nothing out.
     */
    Box getBox();

    /**
     * Whether the element comes before {@code other} in the page's document order: it starts earlier, and neither
     * is inside the other. A web component's own parts are inside it. In a browser, elements in different shadow
     * trees compare as the hosts they lie in. Browserless reads the order of the server-side elements, which is the
     * browser's for components added as children; a virtual child ({@code appendVirtualChild}), which a browser
     * places where its client-side code puts it, comes after its parent's children there.
     *
     * @param other an element of the same Testing Tool
     */
    boolean isBefore(UnifiedElement other);

    // user actions, with Auto-Wait
    void click();

    /**
     * Moves the pointer over the element, as a user rests the mouse on it: what shows on hover (a definition, a
     * menu) shows, and the element the pointer was on before hears it leave. A browser moves a real pointer
     * ({@code :hover} applies). Browserless has no pointer: it fires the events a pointer's move would
     * ({@code mouseover} and {@code mouseenter} here, {@code mouseout} and {@code mouseleave} on the component
     * hovered before), so the application's own listeners run; CSS {@code :hover} and a web component's own
     * client-side hover, such as a Tooltip's, don't. Its other actions don't move this pointer.
     */
    void hover();

    /**
     * Double-clicks the element as a user does: a browser makes a real double-click, so a page may react with what
     * only a user's gesture may do, such as entering full screen. Browserless fires the events a double-click makes,
     * two {@code click}s and a {@code dblclick}, so {@code addClickListener}, {@code addDoubleClickListener} and a
     * {@code dblclick} listener run.
     */
    void doubleClick();
    void setValueAsUser(Object value);
    void focus();
    void blur();
    /** Simulated on Browserless. */
    void pressKey(String key);
    void dispatchEvent(String eventName);

    /**
     * The element's direct children with this tag ({@code *}: any), in order. Light DOM only: what the app put
     * there, never a web component's shadow DOM. Text nodes don't count. The same on every Testing Tool.
     */
    List<UnifiedElement> findChildren(String tag);

    /** The element's direct children, in order: {@code findChildren("*")}. */
    default List<UnifiedElement> children() {
        return findChildren("*");
    }

    /**
     * Every element below this one with this tag ({@code *}: any), in document order. Light DOM only, as
     * {@link #findChildren}. Note that web components add light DOM of their own in a browser (a text field's
     * input and label), which Browserless doesn't have.
     * <p>
     * On a Template's element ({@code findTemplate(X.class).element()}, its host) this doesn't enter the Template's
     * shadow root either, on any Testing Tool: plain HTML written in the template, with no {@code @Id}, can't be
     * found this way or by a lookup. Give it an {@code @Id} and find it inside the Template with
     * {@code withId(..)} (spec 04, "Templates"). No Unified call enters the shadow root (#617); a test for one
     * browser can reach such HTML through the Escape Hatch.
     */
    List<UnifiedElement> findDescendants(String tag);
}
