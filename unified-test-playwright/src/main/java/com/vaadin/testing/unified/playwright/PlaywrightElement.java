package com.vaadin.testing.unified.playwright;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.internal.BrowserQueries;
import java.util.List;
import java.util.Optional;
import org.vaadin.addons.dramafinder.AutoWait;
import org.vaadin.addons.dramafinder.element.GenericElement;
import org.vaadin.addons.dramafinder.element.VaadinElement;
import org.vaadin.addons.dramafinder.element.query.AccessibleNames;
import org.vaadin.addons.dramafinder.element.shared.FocusableElement;
import org.vaadin.addons.dramafinder.element.shared.HasValueElement;

/**
 * Unified Element on Playwright: a locator for one component, with its Dramafinder element when the
 * component has one. Reads and actions go through Dramafinder: the component's own element where it exists,
 * else a generic Dramafinder element on the locator. Dramafinder's actions wait for the server round-trip;
 * actions on a raw locator wait here.
 */
final class PlaywrightElement implements UnifiedElement, com.vaadin.testing.unified.spi.UsabilityCheck,
        com.vaadin.testing.unified.spi.ElementIdentity {

    private final PlaywrightSession session;
    private final Locator locator;
    private final VaadinElement dramafinder;
    /** The generic Dramafinder element on the same locator: what every component has. */
    private final GenericElement generic;
    private final PlaywrightComponents.Support support;

    /** The query's candidates this element is the {@link #index}-th of, or null: one read covers them all. */
    private final Locator candidates;
    private final int index;

    PlaywrightElement(PlaywrightSession session, Locator locator, VaadinElement dramafinder,
            PlaywrightComponents.Support support) {
        this(session, locator, dramafinder, support, null, -1);
    }

    PlaywrightElement(PlaywrightSession session, Locator locator, VaadinElement dramafinder,
            PlaywrightComponents.Support support, Locator candidates, int index) {
        this.session = session;
        this.locator = locator;
        this.dramafinder = dramafinder;
        this.generic = new GenericElement(locator);
        this.support = support;
        this.candidates = candidates;
        this.index = index;
    }

    @Override
    public boolean isSameElement(UnifiedElement other) {
        if (!(other instanceof PlaywrightElement o)) {
            return false;
        }
        com.microsoft.playwright.ElementHandle handle = o.locator.elementHandle();
        try {
            return Boolean.TRUE.equals(locator.evaluate("(a, b) => a === b", handle));
        } finally {
            handle.dispose();
        }
    }

    Locator candidates() {
        return candidates;
    }

    int index() {
        return index;
    }

    Locator locator() {
        return locator;
    }

    private Page page() {
        return session.page();
    }

    // ---------------------------------------------------------------- reading

    @Override
    public String getTag() {
        return generic.getTagName();
    }

    /**
     * The DOM text without a tooltip's, whitespace collapsed: Dramafinder's {@code getText()}, normalized as
     * {@link BrowserQueries#TEXT} reads it, which is what Browserless reads on the server.
     */
    @Override
    public String getText() {
        Optional<String> special = support.text(locator);
        return BrowserQueries.normalize(special.orElseGet(() -> (String) readNow(TEXT_WITHOUT_TOOLTIPS, null)));
    }

    @Override
    public String getVisibleText() {
        return locator.innerText().strip();
    }

    @Override
    public String getInlineStyle(String name) {
        String value = generic.getInlineStyle(BrowserQueries.cssName(name));
        return value == null ? null : value.strip();
    }

    /**
     * Dramafinder's read ({@code VaadinElement.getAccessibleName()} and the overrides of the components named by
     * their content), which {@link BrowserQueries#ACCESSIBLE_NAME}, the {@code withAccessibleName(..)} filter,
     * computes the same way. A link, a native button or a heading has no Dramafinder element: it is read as
     * Dramafinder reads a button. When that names nothing, {@link BrowserQueries#ACCESSIBLE_NAME_FALLBACK}'s: an
     * image's {@code alt} (#1200) or those of the images inside it, else the {@code title} (#1146).
     */
    @Override
    public String getAccessibleName() {
        String name = BrowserQueries.namedByContent(getTag()) ? AccessibleNames.labelledOrOwnText(locator)
                : AccessibleNames.labelled(locator);
        if (name != null && !name.isBlank()) {
            return name;
        }
        Object fallback = readNow(BrowserQueries.ACCESSIBLE_NAME_FALLBACK, null);
        return fallback == null ? name : String.valueOf(fallback);
    }

    /**
     * {@code script} on the element, without waiting: an element that has gone since its lookup, such as a dialog
     * or a notification that closed, throws {@link com.vaadin.testing.unified.spi.StaleElementException} at once, so
     * the Unified API finds it again, where {@code locator.evaluate(..)} would wait Playwright's whole timeout for it
     * to come back (#687).
     */
    private Object readNow(String script, Object arg) {
        List<?> read = (List<?>) locator.evaluateAll(
                "(els, arg) => els.length > 0 ? [(" + script + ")(els[0], arg)] : []", arg);
        if (read == null || read.isEmpty()) {
            throw new com.vaadin.testing.unified.spi.StaleElementException(
                    "The element is gone (closed or removed by the application?)", null);
        }
        return read.get(0);
    }

    /** The DOM property, read without waiting ({@link #readNow}). */
    private Object property(String name) {
        return readNow("(el, name) => el[name]", name);
    }

    /** The DOM text without a tooltip's, as Dramafinder's {@code getText()} reads it, without waiting. */
    private static final String TEXT_WITHOUT_TOOLTIPS = """
            el => {
              const walker = document.createTreeWalker(el, NodeFilter.SHOW_ELEMENT | NodeFilter.SHOW_TEXT, {
                acceptNode: node => node.nodeType === Node.TEXT_NODE ? NodeFilter.FILTER_ACCEPT
                    : node.localName === 'vaadin-tooltip' ? NodeFilter.FILTER_REJECT : NodeFilter.FILTER_SKIP
              });
              let text = '';
              while (walker.nextNode()) {
                text += walker.currentNode.data;
              }
              return text;
            }""";

    @Override
    public String getProperty(String name) {
        Object value = property(name);
        if (value == null) {
            return null;
        }
        if (value instanceof Number n && n.doubleValue() == Math.rint(n.doubleValue())) {
            return String.valueOf(n.longValue());
        }
        return String.valueOf(value);
    }

    @Override
    public Integer getPropertyInteger(String name) {
        String value = getProperty(name);
        return value == null ? null : (int) Double.parseDouble(value);
    }

    /** The property's JavaScript truthiness. */
    @Override
    public Boolean getPropertyBoolean(String name) {
        Optional<Boolean> special = support.booleanProperty(locator, name);
        if (special.isPresent()) {
            return special.get();
        }
        Object value = property(name);
        if (value == null || value instanceof Boolean b && !b) {
            return false;
        }
        if (value instanceof Number n) {
            double d = n.doubleValue();
            return d != 0 && !Double.isNaN(d);
        }
        return !(value instanceof String s && s.isEmpty());
    }

    @Override
    public String getAttribute(String name) {
        return locator.getAttribute(name);
    }

    @Override
    public String getCssValue(String property) {
        return generic.getComputedStyle(property);
    }

    @Override
    public boolean isVisible() {
        return support.visible(locator).orElseGet(locator::isVisible);
    }

    /**
     * Auto-Wait's check in one call for an element found with its query's candidates: Playwright's own
     * visibility rule (non-empty box, visibility visible, display: contents by its children) and no
     * {@code disabled} attribute, read in the page together. Otherwise, or when the component has its own
     * visibility rule, {@link #isVisible()} and {@link #isEnabled()} (#402).
     * <p>
     * Once the element is usable, the same call also waits until no Flow client is busy, at most
     * {@link PlaywrightSession#FLOW_IDLE_CAP_MS}, and then checks the element again: a round trip started before the
     * action, by an Escape Hatch click, can't overwrite what the action does (#604, ADR 0014). An idle page answers
     * at once, so the check costs no extra round trip.
     */
    @Override
    public boolean isVisibleAndEnabled() {
        java.util.Optional<Boolean> own = support.visible(locator);
        if (own.isPresent() || candidates == null) {
            if (!(own.orElseGet(locator::isVisible) && isEnabled())) {
                return false;
            }
            return switch (session.awaitFlowIdle()) {
                case IDLE -> true;
                case WAITED -> support.visible(locator).orElseGet(locator::isVisible) && isEnabled();
                case GONE -> false;
            };
        }
        try {
            return Boolean.TRUE.equals(candidates.evaluateAll(VISIBLE_AND_ENABLED,
                    List.of(index, PlaywrightSession.FLOW_IDLE_CAP_MS)));
        } catch (com.microsoft.playwright.PlaywrightException e) {
            if (e.getMessage() != null && e.getMessage().contains("Execution context was destroyed")) {
                return false; // the page navigated while Flow was busy: find the element again
            }
            throw e;
        }
    }

    /**
     * As Playwright's isVisible() and Dramafinder's isEnabled() (the disabled attribute) decide them; when both hold,
     * after Flow has been idle, or busy for {@code idleMs}.
     */
    private static final String VISIBLE_AND_ENABLED = """
            async (els, [i, idleMs]) => {
              const el = els[i];
              if (!el) return false;
              const textVisible = (node) => {
                const range = document.createRange();
                range.selectNode(node);
                const r = range.getBoundingClientRect();
                return r.width > 0 && r.height > 0;
              };
              const visible = (e) => {
                const style = getComputedStyle(e);
                if (!style) return true;
                if (style.display === 'contents') {
                  for (let c = e.firstChild; c; c = c.nextSibling) {
                    if (c.nodeType === 1 && visible(c)) return true;
                    if (c.nodeType === 3 && textVisible(c)) return true;
                  }
                  return false;
                }
                if (e.checkVisibility && !e.checkVisibility()) return false;
                if (style.visibility !== 'visible') return false;
                const r = e.getBoundingClientRect();
                return r.width > 0 && r.height > 0;
              };
              const usable = () => el.isConnected && visible(el) && !el.hasAttribute('disabled');
              if (!usable()) return false;
              const tick = (ms) => new Promise(r => setTimeout(r, ms));
              const busy = () => {
                const clients = window.Vaadin?.Flow?.clients;
                return !!clients && Object.values(clients).some(c => c.isActive && c.isActive());
              };
              if (!busy()) return true;
              for (let t = 0; t < idleMs && busy(); t += 10) {
                await tick(10);
              }
              return usable();
            }""";

    /** No {@code disabled} attribute: Vaadin components reflect the property to it. */
    @Override
    public boolean isEnabled() {
        return generic.isEnabled();
    }

    @Override
    public boolean hasFocus() {
        return Boolean.TRUE.equals(locator.evaluate(BrowserQueries.HAS_FOCUS));
    }

    @Override
    public boolean isFullScreen() {
        return Boolean.TRUE.equals(locator.evaluate(BrowserQueries.IS_FULL_SCREEN));
    }

    @Override
    public com.vaadin.testing.unified.Box getBox() {
        return BrowserQueries.box(locator.evaluate(BrowserQueries.BOX));
    }

    @Override
    public boolean isBefore(UnifiedElement other) {
        if (!(other instanceof PlaywrightElement o)) {
            throw new IllegalArgumentException("Not an element of Playwright: " + other);
        }
        com.microsoft.playwright.ElementHandle handle = o.locator.elementHandle();
        try {
            return Boolean.TRUE.equals(locator.evaluate(BrowserQueries.IS_BEFORE, handle));
        } finally {
            handle.dispose();
        }
    }

    @Override
    public List<UnifiedElement> findChildren(String tag) {
        return wrap(generic.getLightDomChildren(tag));
    }

    @Override
    public List<UnifiedElement> findDescendants(String tag) {
        return wrap(generic.getLightDomDescendants(tag));
    }

    private List<UnifiedElement> wrap(List<VaadinElement> elements) {
        return elements.stream().map(e -> (UnifiedElement) new PlaywrightElement(session, e.getLocator(), null,
                PlaywrightComponents.DEFAULT)).toList();
    }

    // ---------------------------------------------------------------- acting

    @Override
    public void setProperty(String name, Object value) {
        generic.setProperty(name, value);
    }

    @Override
    public void click() {
        session.pace().pause();
        (dramafinder != null ? dramafinder : generic).click();
    }

    /** A real pointer: Playwright scrolls the element into view and moves the mouse over its centre. */
    @Override
    public void hover() {
        session.pace().pause();
        locator.hover();
        AutoWait.afterAction(page());
    }

    /** A real double-click, a user's gesture: the page may enter full screen on it. */
    @Override
    public void doubleClick() {
        session.pace().pause();
        locator.dblclick();
        AutoWait.afterAction(page());
    }

    @Override
    public void setValueAsUser(Object value) {
        session.pace().pause();
        if (session.pace().types() && typeKeyByKey(value)) {
            return;
        }
        if (support.setValue(locator, value)) {
            return; // Dramafinder's element set it and waited
        }
        String text = BrowserQueries.typedText(value);
        if (dramafinder instanceof HasValueElement field) {
            field.setValue(text);
            return;
        }
        // the element itself when it is the native input, else the input inside it
        boolean isInput = List.of("input", "textarea").contains(generic.getTagName());
        Locator input = isInput ? locator : locator.locator("input, textarea").first();
        input.fill(text); // fires input
        input.dispatchEvent("change");
        AutoWait.afterAction(page());
    }

    @Override
    public void focus() {
        session.pace().pause();
        if (dramafinder instanceof FocusableElement focusable) {
            focusable.focus();
            return;
        }
        // as on Selenium: a Vaadin field's focus part, whatever query found it (#450)
        locator.evaluate(FOCUS);
        AutoWait.afterAction(page());
    }

    /**
     * A Product Video's slow typing (#1101): a text value typed into a plain text input or text area one key at a
     * time, then committed as a user does, by a change event. False, having done nothing, for any other field or
     * value, which is then set as usual.
     */
    private boolean typeKeyByKey(Object value) {
        if (!(value instanceof CharSequence)) {
            return false;
        }
        boolean isInput = List.of("input", "textarea").contains(generic.getTagName());
        Locator input = isInput ? locator : locator.locator("input, textarea").first();
        Object plain = input.evaluate(PLAIN_TEXT);
        if (!Boolean.TRUE.equals(plain)) {
            return false;
        }
        input.fill("");
        input.pressSequentially(value.toString(),
                new Locator.PressSequentiallyOptions().setDelay(session.pace().perKey().toMillis()));
        input.dispatchEvent("change");
        AutoWait.afterAction(page());
        return true;
    }

    /**
     * A native text input or text area, or the one inside Vaadin's text, email or password field or text area: a
     * combo box's, a date picker's or a number field's input is set as usual.
     */
    private static final String PLAIN_TEXT = """
            el => {
              if (el.readOnly || el.disabled) return false;
              const free = ['text', 'email', 'password', 'search', 'tel', 'url'];
              if (el.tagName === 'INPUT' ? !free.includes(el.type) : el.tagName !== 'TEXTAREA') return false;
              const owner = el.parentElement ? el.parentElement.localName : '';
              const fields = ['vaadin-text-field', 'vaadin-email-field', 'vaadin-password-field', 'vaadin-text-area'];
              return !owner.startsWith('vaadin-') || fields.includes(owner);
            }""";

    /** The part of a Vaadin component that takes focus: {@code focusElement}, else {@code inputElement}, else it. */
    private static final String FOCUS = "el => (el.focusElement || el.inputElement || el).focus()";

    @Override
    public void blur() {
        focusable().blur();
    }

    @Override
    public void pressKey(String key) {
        session.pace().pause();
        focusable().getFocusLocator().press(key);
        AutoWait.afterAction(page());
    }

    @Override
    public void dispatchEvent(String eventName) {
        locator.dispatchEvent(eventName);
        AutoWait.afterAction(page());
    }

    /**
     * Dramafinder's focus handling: a field's input, not its host element, which can't be focused (keys
     * pressed on it would go to the page body).
     */
    private FocusableElement focusable() {
        return dramafinder instanceof FocusableElement focusable ? focusable : generic;
    }

    // ---------------------------------------------------------------- Escape Hatch

    @Override
    public <T> T unwrap(Class<T> type) {
        return tryUnwrap(type).orElseThrow();
    }

    @Override
    public <T> Optional<T> tryUnwrap(Class<T> type) {
        Optional<Object> special = support.unwrap(type, locator, session);
        if (special.isPresent()) {
            return special.map(type::cast);
        }
        if (type.isInstance(locator)) {
            return Optional.of(type.cast(locator));
        }
        if (dramafinder != null && type.isInstance(dramafinder)) {
            return Optional.of(type.cast(dramafinder));
        }
        if (VaadinElement.class.isAssignableFrom(type)) {
            try {
                return Optional.of(type.getConstructor(Locator.class).newInstance(locator));
            } catch (ReflectiveOperationException e) {
                return Optional.empty();
            }
        }
        if (type.isInstance(page())) {
            return Optional.of(type.cast(page()));
        }
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "PlaywrightElement[" + locator + "]";
    }
}
