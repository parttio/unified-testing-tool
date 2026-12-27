package com.vaadin.testing.unified.browserless;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.browserless.ComponentTester;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.checkbox.Switch;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.data.binder.HasItemComponents;
import com.vaadin.flow.dom.Element;
import com.vaadin.flow.internal.JacksonUtils;
import com.vaadin.flow.internal.nodefeature.ElementPropertyMap;
import com.vaadin.flow.internal.nodefeature.PropertyChangeDeniedException;
import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Objects;
import java.util.Optional;
import tools.jackson.databind.node.ArrayNode;

/**
 * Sets a field's value the way a browser does (#689): as the element's property update from the client, so
 * the field's {@code setModelValue(.., fromClient)}, which an application may override, runs. Browserless
 * Test's testers set it through {@code AbstractFieldSupport} instead, which skips that override.
 *
 * <p>The tester's checks still come first (usable, the text it can take) and its focus tracking around the
 * update, through Browserless Test's package-private helpers; if those move, only the public usability check
 * is kept. Whether the update reaches the server is Flow's call, as for a browser: a field that doesn't
 * synchronize its value (no {@code ValueChangeMode}) only shows it.
 */
final class BrowserlessClientValues {
    private static final String PROPERTY = "value";
    private static final String CHECKED = "checked";

    private BrowserlessClientValues() {}

    /** Text typed into a text input; {@code text} is what the browser sends. */
    static void typeText(Component field, String text, BrowserlessUIContext window) {
        ComponentTester<?> tester = (ComponentTester<?>) window.test(field);
        tester.ensureComponentIsUsable();
        ensureCanBeTyped(field, text);
        update(field, text);
    }

    /** A number entered in a number field, or {@code null} cleared: sent as the browser's text of it. */
    static void enterNumber(Component field, Number value, BrowserlessUIContext window) {
        ((ComponentTester<?>) window.test(field)).ensureComponentIsUsable();
        update(field, numberText(value));
    }

    /** A date picked in a date picker, or {@code null} cleared: sent as its ISO value, as the browser does. */
    static void enterDate(Component field, java.time.LocalDate date, BrowserlessUIContext window) {
        ((ComponentTester<?>) window.test(field)).ensureComponentIsUsable();
        update(field, date == null ? "" : date.toString());
    }

    /** {@code 42}, not {@code 42.0}, as a number input holds it; a BigDecimal keeps its scale. */
    private static String numberText(Number value) {
        if (value == null) {
            return "";
        }
        if (value instanceof java.math.BigDecimal decimal) {
            return decimal.toPlainString();
        }
        if (value instanceof Double || value instanceof Float) {
            return java.math.BigDecimal.valueOf(value.doubleValue()).stripTrailingZeros().toPlainString();
        }
        return value.toString();
    }

    /** The presentation value as the browser sends it, focus moved to the field first and flushed after. */
    private static void update(Component field, Serializable presentation) {
        UI ui = BrowserlessKeys.moveFocusTo(field);
        fromClient(field.getElement(), PROPERTY, presentation);
        BrowserlessKeys.flushFocus(ui);
    }

    /**
     * A checkbox, a switch or a radio button of a radio button group: what its tester clicks to toggle.
     */
    static boolean isToggle(Component component) {
        return component instanceof Checkbox || component instanceof Switch || radioGroup(component).isPresent();
    }

    /**
     * A user's click on a checkbox, a switch or a radio button (#1178): the click, bubbling to its ancestors' click
     * listeners, then the value it toggles, as the browser sends them. The tester's own click fires a
     * {@code ClickEvent} on the component only, past Flow's click-count filters (#1155). Its usability checks come
     * first, and focus moves to it, as for any click. A read-only one hears the click and keeps its value, as the
     * web component ignores it; a checked radio button stays checked. An option of a checkbox group changes the
     * group's value with its own, unless the group is read-only, and one disabled in the group is refused (#1199).
     */
    static void clickToggle(Component toggle, BrowserlessUIContext window) {
        ((ComponentTester<?>) window.test(toggle)).ensureComponentIsUsable();
        if (isDisabledOption(toggle)) {
            throw new IllegalStateException("The option is disabled in its group: a user can't click it");
        }
        UI ui = BrowserlessKeys.moveFocusTo(toggle);
        BrowserlessPointer.click(toggle);
        Optional<CheckboxGroup<?>> checkboxGroup = checkboxGroup(toggle);
        Optional<RadioButtonGroup<?>> group = radioGroup(toggle);
        if (group.isPresent()) {
            // the radio group takes the value of the radio button checked, and sends it
            String key = toggle.getElement().getProperty(PROPERTY);
            Element groupElement = group.get().getElement();
            if (!group.get().isReadOnly() && !Objects.equals(key, groupElement.getProperty(PROPERTY))) {
                fromClient(groupElement, PROPERTY, key);
            }
        } else if (!((HasValue<?, ?>) toggle).isReadOnly()
                && checkboxGroup.filter(CheckboxGroup::isReadOnly).isEmpty()) {
            if (toggle instanceof Checkbox checkbox && checkbox.isIndeterminate()) {
                checkbox.setIndeterminate(false); // as the web component does when a user clicks it
            }
            boolean checked = !Boolean.TRUE.equals(((HasValue<?, ?>) toggle).getValue());
            fromClient(toggle.getElement(), CHECKED, checked);
            checkboxGroup.ifPresent(g -> toggleOption(g.getElement(), toggle.getElement().getProperty(PROPERTY),
                    checked));
        }
        BrowserlessKeys.flushFocus(ui);
    }

    /** The checkbox group's value, its options' keys, with this one added last or taken out, as the browser sends it. */
    private static void toggleOption(Element group, String key, boolean checked) {
        ArrayNode keys = JacksonUtils.createArrayNode();
        if (group.getPropertyRaw(PROPERTY) instanceof ArrayNode current) {
            current.forEach(k -> {
                if (!key.equals(k.asString())) {
                    keys.add(k);
                }
            });
        }
        if (checked) {
            keys.add(key);
        }
        fromClient(group, PROPERTY, keys);
    }

    /** The group of an option of a checkbox group, whose class is Flow's own. */
    private static Optional<CheckboxGroup<?>> checkboxGroup(Component component) {
        return component instanceof Checkbox && component instanceof HasItemComponents.ItemComponent<?>
                ? component.getParent().filter(CheckboxGroup.class::isInstance).map(p -> (CheckboxGroup<?>) p)
                : Optional.empty();
    }

    /**
     * An option its group's {@code itemEnabledProvider} disables: Flow sets the web component's {@code disabled}
     * property only, so the component itself still says it is enabled (#1199).
     */
    static boolean isDisabledOption(Component component) {
        return (checkboxGroup(component).isPresent() || radioGroup(component).isPresent())
                && component.getElement().getProperty("disabled", false);
    }

    /** The group of a radio button, whose class is Flow's own. */
    private static Optional<RadioButtonGroup<?>> radioGroup(Component component) {
        return "vaadin-radio-button".equals(component.getElement().getTag())
                ? component.getParent().filter(RadioButtonGroup.class::isInstance).map(p -> (RadioButtonGroup<?>) p)
                : Optional.empty();
    }

    /** A property's value as the browser sends it. */
    private static void fromClient(Element element, String property, Serializable value) {
        try {
            element.getNode().getFeature(ElementPropertyMap.class).deferredUpdateFromClient(property, value).run();
        } catch (PropertyChangeDeniedException e) {
            // not synchronized: the browser shows the value, the server never hears of it
            if (value instanceof Boolean b) {
                element.setProperty(property, b);
            } else {
                element.setProperty(property, value == null ? null : value.toString());
            }
        }
    }

    /** A static helper of Browserless's focus tracking, which is package-private there. */
    static Object focusTracker(String method, Class<?> type, Object arg) {
        return callHidden("com.vaadin.browserless.FocusTracker", method, new Class<?>[] {type}, arg);
    }

    /** Fails for a text the field's constraints, such as its allowed characters, keep a user from typing. */
    static void ensureCanBeTyped(Component field, String text) {
        textConstraint("ensureValueCanBeTyped", Component.class, field, text);
    }

    private static void textConstraint(String method, Class<?> type, Object field, Object value) {
        callHidden("com.vaadin.flow.component.textfield.TextInputConstraints", method,
                new Class<?>[] {type, String.class}, field, value);
    }

    /** A package-private static helper of Browserless Test; null, doing nothing, if it has moved. */
    private static Object callHidden(String className, String name, Class<?>[] types, Object... args) {
        Method method;
        try {
            method = Class.forName(className, true, BrowserlessClientValues.class.getClassLoader())
                    .getDeclaredMethod(name, types);
            method.setAccessible(true);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
        try {
            return method.invoke(null, args);
        } catch (InvocationTargetException e) {
            throw e.getCause() instanceof RuntimeException r ? r : new IllegalStateException(e.getCause());
        } catch (IllegalAccessException e) {
            return null;
        }
    }
}
