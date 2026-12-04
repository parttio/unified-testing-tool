package com.vaadin.testing.unified.vaadin8;

import com.vaadin.testbench.TestBenchElement;
import com.vaadin.testbench.elements.GridElement;
import com.vaadin.testbench.elements.PasswordFieldElement;
import com.vaadin.testbench.elements.TextAreaElement;
import com.vaadin.testbench.elements.TextFieldElement;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.spi.ElementIdentity;
import com.vaadin.testing.unified.spi.GridAccess;
import com.vaadin.testing.unified.spi.StaleElementException;
import com.vaadin.testing.unified.spi.UsabilityCheck;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;

/**
 * One Vaadin 8 widget behind a Unified Element. The Wrappers read Flow's property names ({@code value},
 * {@code label}, {@code invalid}, {@code errorMessage}, {@code opened}); each is read from what the Vaadin 8 widget
 * has in the page. A read with no Vaadin 8 counterpart fails with {@link NotSupportedOnVaadin8}.
 */
final class Vaadin8Element implements UnifiedElement, UsabilityCheck, ElementIdentity {

    private final Vaadin8Session session;
    /** The widget's kind; null for an element found inside one ({@link #findChildren}, a grid's cell). */
    private final Kind kind;
    private final String flowTag;
    private final TestBenchElement element;

    Vaadin8Element(Vaadin8Session session, Kind kind, String flowTag, TestBenchElement element) {
        this.session = session;
        this.kind = kind;
        this.flowTag = flowTag;
        this.element = element;
    }

    TestBenchElement element() {
        return element;
    }

    private <T> T on(Supplier<T> read) {
        try {
            return read.get();
        } catch (StaleElementReferenceException e) {
            throw new StaleElementException("The Vaadin 8 widget went away: " + this, e);
        }
    }

    private void act(Runnable action) {
        on(() -> {
            action.run();
            session.waitForVaadin();
            return null;
        });
    }

    private Map<?, ?> facts() {
        return on(() -> (Map<?, ?>) ((List<?>) session.js(Scripts.FACTS, List.of(element.getWrappedElement()),
                null)).get(0));
    }

    private Object jsProperty(String name) {
        return on(() -> session.js("return arguments[0][arguments[1]];", element.getWrappedElement(), name));
    }

    private NotSupportedOnVaadin8 unsupportedRead(String read) {
        return new NotSupportedOnVaadin8(read + " of " + describe(), "the Vaadin 8 widget has no counterpart for it");
    }

    private String describe() {
        return kind == null ? "<" + flowTag + ">" : "a " + kind.name().toLowerCase(java.util.Locale.ROOT)
                .replace('_', ' ') + " (" + flowTag + ")";
    }

    // ---------------------------------------------------------------- reading

    @Override
    public boolean isSameElement(UnifiedElement other) {
        return other instanceof Vaadin8Element v8 && v8.element.getWrappedElement().equals(element.getWrappedElement());
    }

    /** The Flow tag the Wrapper asked for, so that reports and checks see the component type they know. */
    @Override
    public String getTag() {
        return flowTag;
    }

    @Override
    public String getText() {
        Object text = facts().get("text");
        return text == null ? "" : (String) text;
    }

    @Override
    public String getVisibleText() {
        return getText();
    }

    /** What Vaadin 8 renders as the name, else a stand-in: the image icon's alt, then the tooltip (ADR 0034). */
    @Override
    public String getAccessibleName() {
        return on(() -> session.name(facts(), element).name());
    }

    @Override
    public String getProperty(String name) {
        switch (name) {
            case "label":
                return (String) facts().get("label");
            case "placeholder":
                return getAttribute("placeholder");
            default:
        }
        if (kind != null && kind.isField()) {
            switch (name) {
                case "value":
                    Object value = jsProperty("value");
                    return value == null ? "" : String.valueOf(value);
                case "errorMessage":
                    return errorMessage();
                case "helperText":
                    return null; // Vaadin 8 fields have no helper text
                default:
            }
        }
        if ("text".equals(name) && (kind == Kind.BUTTON || kind == Kind.LABEL || kind == Kind.NOTIFICATION)) {
            return getText();
        }
        throw unsupportedRead("The property \"" + name + "\"");
    }

    @Override
    public Integer getPropertyInteger(String name) {
        throw unsupportedRead("The property \"" + name + "\"");
    }

    @Override
    public Boolean getPropertyBoolean(String name) {
        switch (name) {
            case "invalid":
                return "true".equals(getAttribute("aria-invalid"));
            case "required":
                return "true".equals(getAttribute("aria-required"));
            case "readonly":
                return kind != null && kind.isField() && getAttribute("readonly") != null;
            case "disabled":
                return !isEnabled();
            case "opened":
                // a Vaadin 8 notification is in the page only while it shows
                if (kind == Kind.NOTIFICATION) {
                    return on(element::isDisplayed);
                }
                break;
            default:
        }
        throw unsupportedRead("The property \"" + name + "\"");
    }

    /**
     * Vaadin 8 shows a component's error only in a tooltip, on hover: the field itself carries just
     * {@code aria-invalid}. The message is read by hovering the field.
     */
    private String errorMessage() {
        if (!Boolean.TRUE.equals(getPropertyBoolean("invalid"))) {
            return "";
        }
        return on(() -> session.tooltip(element).error());
    }

    @Override
    public String getAttribute(String name) {
        return on(() -> element.getAttribute(name));
    }

    @Override
    public String getCssValue(String property) {
        return on(() -> element.getCssValue(property));
    }

    @Override
    public String getInlineStyle(String name) {
        return on(() -> (String) session.js("return arguments[0].style.getPropertyValue(arguments[1]) || null;",
                element.getWrappedElement(), name));
    }

    @Override
    public boolean isVisible() {
        return on(element::isDisplayed);
    }

    @Override
    public boolean isEnabled() {
        return on(() -> Boolean.TRUE.equals(session.js(ENABLED, element.getWrappedElement())));
    }

    /** Not disabled: no {@code v-disabled} class, {@code aria-disabled} or {@code disabled}, on it or around it. */
    private static final String ENABLED = """
            const e = arguments[0];
            if (e.disabled || e.getAttribute('aria-disabled') === 'true') return false;
            return !e.closest('.v-disabled');""";

    @Override
    public boolean isVisibleAndEnabled() {
        return isVisible() && isEnabled();
    }

    @Override
    public List<UnifiedElement> findChildren(String tag) {
        return on(() -> element.findElements(By.xpath("./*")).stream()
                .filter(e -> "*".equals(tag) || e.getTagName().equalsIgnoreCase(tag))
                .<UnifiedElement>map(e -> new Vaadin8Element(session, null, e.getTagName(), session.wrap(e)))
                .toList());
    }

    @Override
    public List<UnifiedElement> findDescendants(String tag) {
        return on(() -> element.findElements(By.cssSelector(tag)).stream()
                .<UnifiedElement>map(e -> new Vaadin8Element(session, null, e.getTagName(), session.wrap(e)))
                .toList());
    }

    // ---------------------------------------------------------------- acting, each followed by waitForVaadin

    @Override
    public void setProperty(String name, Object value) {
        throw new NotSupportedOnVaadin8("Setting the property \"" + name + "\" of " + describe(),
                "the Vaadin 8 widget has no counterpart for it");
    }

    @Override
    public void click() {
        act(element::click);
    }

    @Override
    public void setValueAsUser(Object value) {
        if (kind == null || !kind.isField()) {
            throw new NotSupportedOnVaadin8("Setting the value of " + describe(),
                    "the Vaadin 8 Testing Tool sets the values of text fields");
        }
        String text = text(value);
        act(() -> {
            switch (kind) {
                case TEXT_AREA -> element.wrap(TextAreaElement.class).setValue(text);
                case PASSWORD_FIELD -> element.wrap(PasswordFieldElement.class).setValue(text);
                default -> element.wrap(TextFieldElement.class).setValue(text);
            }
            // Vaadin 8 sends a text field's value on change: leave the field so it is sent, as a user tabbing on
            session.js("arguments[0].blur();", element.getWrappedElement());
        });
    }

    /** A typed value as a user types it into a Vaadin 8 text field: {@code 12} for {@code 12.0}. */
    static String text(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof Double d && !d.isNaN() && !d.isInfinite()) {
            return BigDecimal.valueOf(d).stripTrailingZeros().toPlainString();
        }
        if (value instanceof BigDecimal b) {
            return b.toPlainString();
        }
        return String.valueOf(value);
    }

    @Override
    public void focus() {
        act(() -> session.js("arguments[0].focus();", element.getWrappedElement()));
    }

    @Override
    public void blur() {
        act(() -> session.js("arguments[0].blur();", element.getWrappedElement()));
    }

    @Override
    public void pressKey(String key) {
        act(() -> element.sendKeys(seleniumKey(key)));
    }

    static CharSequence seleniumKey(String key) {
        return switch (key) {
            case "Enter" -> Keys.ENTER;
            case "Escape" -> Keys.ESCAPE;
            case "Tab" -> Keys.TAB;
            case "ArrowDown" -> Keys.ARROW_DOWN;
            case "ArrowUp" -> Keys.ARROW_UP;
            case "ArrowLeft" -> Keys.ARROW_LEFT;
            case "ArrowRight" -> Keys.ARROW_RIGHT;
            case "Backspace" -> Keys.BACK_SPACE;
            case "Delete" -> Keys.DELETE;
            case "Home" -> Keys.HOME;
            case "End" -> Keys.END;
            case "Space", " " -> Keys.SPACE;
            default -> key;
        };
    }

    @Override
    public void dispatchEvent(String eventName) {
        act(() -> session.js("arguments[0].dispatchEvent(new Event(arguments[1], {bubbles: true}));",
                element.getWrappedElement(), eventName));
    }

    // ---------------------------------------------------------------- the Testing Tool's accesses

    /**
     * A grid's access for the core; nothing else. There is no Escape Hatch (ADR 0033): {@code unwrap} of anything
     * else fails, naming the Parity Check, and {@code tryUnwrap} finds nothing, as on any Testing Tool that lacks the
     * type.
     */
    @Override
    public <T> T unwrap(Class<T> type) {
        return tryUnwrap(type).orElseThrow(() -> new NotSupportedOnVaadin8("unwrap(" + type.getSimpleName()
                + ".class)", "the Vaadin 8 Testing Tool has no Escape Hatch"));
    }

    @Override
    public <T> Optional<T> tryUnwrap(Class<T> type) {
        if (type == GridAccess.class && kind == Kind.GRID) {
            return Optional.of(type.cast(new Vaadin8GridAccess(session, element.wrap(GridElement.class))));
        }
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "Vaadin8Element[" + (kind == null ? flowTag : kind + " " + flowTag) + "]";
    }
}
