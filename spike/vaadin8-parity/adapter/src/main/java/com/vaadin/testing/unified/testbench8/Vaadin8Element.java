package com.vaadin.testing.unified.testbench8;

import com.vaadin.testbench.TestBenchElement;
import com.vaadin.testbench.elements.GridElement;
import com.vaadin.testbench.elements.TextFieldElement;
import com.vaadin.testbench.elementsbase.AbstractElement;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.spi.ElementIdentity;
import com.vaadin.testing.unified.spi.GridAccess;
import com.vaadin.testing.unified.spi.StaleElementException;
import com.vaadin.testing.unified.spi.UsabilityCheck;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Throwaway (spike #927): one Vaadin 8 widget behind the Unified Element. The Wrappers read Flow property names
 * ({@code value}, {@code label}, {@code invalid}, {@code errorMessage}, {@code opened}); this maps each onto what
 * the Vaadin 8 widget has in the DOM.
 */
final class Vaadin8Element implements UnifiedElement, UsabilityCheck, ElementIdentity {

    private final Vaadin8Session session;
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
            session.executor().waitForVaadin();
            return null;
        });
    }

    private Map<?, ?> facts() {
        return on(() -> (Map<?, ?>) ((List<?>) session.js(Vaadin8Session.FACTS, List.of(element.getWrappedElement())))
                .get(0));
    }

    private Object jsProperty(String name) {
        return on(() -> session.js("return arguments[0][arguments[1]];", element.getWrappedElement(), name));
    }

    // ---------------------------------------------------------------- reading

    @Override
    public boolean isSameElement(UnifiedElement other) {
        return other instanceof Vaadin8Element v8 && v8.element.getWrappedElement().equals(element.getWrappedElement());
    }

    /** The Flow tag the Wrapper asked for, so reports and checks see the component type they know. */
    @Override
    public String getTag() {
        return flowTag;
    }

    @Override
    public String getText() {
        return (String) facts().get("text");
    }

    @Override
    public String getVisibleText() {
        return getText();
    }

    @Override
    public String getAccessibleName() {
        return (String) facts().get("name");
    }

    @Override
    public String getProperty(String name) {
        if (kind == Kind.TEXT_FIELD) {
            switch (name) {
                case "value":
                    return String.valueOf(jsProperty("value"));
                case "label":
                    return (String) facts().get("label");
                case "placeholder":
                    return getAttribute("placeholder");
                case "errorMessage":
                    return errorMessage();
                case "helperText":
                    return null; // Vaadin 8 fields have no helper text
                default:
            }
        }
        if (kind == Kind.BUTTON && "text".equals(name)) {
            return getText();
        }
        Object value = jsProperty(name);
        return value == null ? null : String.valueOf(value);
    }

    @Override
    public Integer getPropertyInteger(String name) {
        Object value = jsProperty(name);
        return value instanceof Number n ? n.intValue() : null;
    }

    @Override
    public Boolean getPropertyBoolean(String name) {
        switch (name) {
            case "invalid":
                return "true".equals(getAttribute("aria-invalid"));
            case "required":
                return "true".equals(getAttribute("aria-required"));
            case "opened":
                // a Vaadin 8 notification is in the DOM only while it shows
                return kind == Kind.NOTIFICATION ? on(element::isDisplayed) : Boolean.FALSE;
            case "disabled":
                return !isEnabled();
            default:
        }
        Object value = jsProperty(name);
        return value instanceof Boolean b ? b : null;
    }

    /**
     * Vaadin 8 shows a component error only in a tooltip, on hover: the field itself carries just
     * {@code aria-invalid}. The message is read by showing the tooltip.
     */
    private String errorMessage() {
        if (!Boolean.TRUE.equals(getPropertyBoolean("invalid"))) {
            return "";
        }
        return on(() -> {
            element.showTooltip();
            Object text = session.js("const t = document.querySelector('.v-tooltip .v-errormessage');"
                    + " return t ? t.textContent.replace(/\\s+/g, ' ').trim() : null;");
            return text == null ? "" : (String) text;
        });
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
        return on(() -> {
            String cls = element.getAttribute("class");
            return (cls == null || !cls.contains("v-disabled")) && !"true".equals(element.getAttribute("aria-disabled"))
                    && element.getAttribute("disabled") == null;
        });
    }

    @Override
    public boolean isVisibleAndEnabled() {
        return isVisible() && isEnabled();
    }

    @Override
    public List<UnifiedElement> findChildren(String tag) {
        return on(() -> element.findElements(By.xpath("./*")).stream()
                .filter(e -> "*".equals(tag) || e.getTagName().equalsIgnoreCase(tag))
                .<UnifiedElement>map(e -> new Vaadin8Element(session, null, e.getTagName(), com.vaadin.testbench.TestBench.createElement(e, session.executor())))
                .toList());
    }

    @Override
    public List<UnifiedElement> findDescendants(String tag) {
        return on(() -> element.findElements(By.cssSelector(tag)).stream()
                .<UnifiedElement>map(e -> new Vaadin8Element(session, null, e.getTagName(), com.vaadin.testbench.TestBench.createElement(e, session.executor())))
                .toList());
    }

    // ---------------------------------------------------------------- acting, each followed by waitForVaadin

    @Override
    public void setProperty(String name, Object value) {
        act(() -> session.js("arguments[0][arguments[1]] = arguments[2];", element.getWrappedElement(), name, value));
    }

    @Override
    public void click() {
        act(element::click);
    }

    @Override
    public void setValueAsUser(Object value) {
        if (kind != Kind.TEXT_FIELD) {
            throw new UnsupportedOperationException("The Vaadin 8 spike sets values only on text fields: " + this);
        }
        act(() -> {
            element.wrap(TextFieldElement.class).setValue(String.valueOf(value));
            // Vaadin 8 sends a text field's value on change: leave the field so it is sent, as a user tabbing on
            session.js("arguments[0].blur();", element.getWrappedElement());
        });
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
            default -> key;
        };
    }

    @Override
    public void dispatchEvent(String eventName) {
        act(() -> session.js("arguments[0].dispatchEvent(new Event(arguments[1], {bubbles: true}));",
                element.getWrappedElement(), eventName));
    }

    // ---------------------------------------------------------------- Escape Hatch

    @Override
    public <T> T unwrap(Class<T> type) {
        return tryUnwrap(type).orElseThrow(() -> new UnsupportedOperationException(
                "The Vaadin 8 Testing Tool can't provide " + type.getName() + " for " + this));
    }

    @Override
    public <T> Optional<T> tryUnwrap(Class<T> type) {
        if (type == GridAccess.class && kind == Kind.GRID) {
            return Optional.of(type.cast(new Vaadin8GridAccess(session, element.wrap(GridElement.class))));
        }
        if (AbstractElement.class.isAssignableFrom(type)) {
            @SuppressWarnings("unchecked")
            Class<? extends AbstractElement> tb = (Class<? extends AbstractElement>) type;
            return Optional.of(type.cast(element.wrap(tb)));
        }
        if (type.isInstance(element)) {
            return Optional.of(type.cast(element));
        }
        if (WebDriver.class.isAssignableFrom(type) && type.isInstance(session.driver())) {
            return Optional.of(type.cast(session.driver()));
        }
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "Vaadin8Element[" + (kind == null ? flowTag : kind) + "]";
    }
}
