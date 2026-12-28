package com.vaadin.testing.unified.browserless;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.browserless.internal.TestingLifecycleHook;
import com.vaadin.browserless.internal.UIFactory;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.dom.Element;
import com.vaadin.flow.function.SerializableSupplier;
import com.vaadin.flow.internal.JacksonUtils;
import java.io.Serializable;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;
import tools.jackson.databind.node.ObjectNode;

/**
 * Browserless Test's internal functions the adapter calls, under the names of the version on the test's classpath.
 * Browserless Test 25.4 rewrote them from Kotlin to Java, so their classes have other names than in 25.3
 * ({@code BasicUtilsKt} is {@code BasicUtils}): a direct call links on one of the two only (#1205).
 */
final class BrowserlessInternals {

    private static final String INTERNAL = "com.vaadin.browserless.internal.";
    private static final String COMPONENT = "com.vaadin.browserless.component.";

    private static final Method LIFECYCLE_HOOK = function("getTestingLifecycleHook",
            List.of(INTERNAL + "TestingLifecycleHooks", INTERNAL + "TestingLifecycleHookKt"));
    private static final Method WALK_ALL = function("_walkAll",
            List.of(INTERNAL + "Locator", INTERNAL + "LocatorKt"), Component.class);
    private static final List<String> BASIC_UTILS = List.of(INTERNAL + "BasicUtils", INTERNAL + "BasicUtilsKt");
    private static final Method EFFECTIVELY_VISIBLE = function("isEffectivelyVisible", BASIC_UTILS, Component.class);
    private static final Method FIRE_DOM_EVENT = function("_fireDomEvent", BASIC_UTILS, Component.class,
            String.class);
    private static final Method FIRE_DOM_EVENT_WITH_DATA = function("_fireDomEvent", BASIC_UTILS, Component.class,
            String.class, ObjectNode.class);
    private static final Method FIRE_SHORTCUT = function("_fireShortcut",
            List.of(INTERNAL + "Shortcuts", INTERNAL + "ShortcutsKt"), Component.class, Key.class, Key[].class);
    private static final Method TO_PRETTY_STRING = function("toPrettyString",
            // 25.3 has a PrettyPrintTree too, without this function: its Kotlin file class comes first
            List.of(INTERNAL + "PrettyPrintTreeKt", INTERNAL + "PrettyPrintTree"), Component.class);
    /** 25.4's event, which evaluates the listeners' filters as the browser does; null in 25.3. */
    private static final Method DISPATCH = optional(INTERNAL + "ClientDomEvent", "dispatch", Element.class,
            String.class, Map.class);
    private static final Method FIRE = optional(INTERNAL + "ClientDomEvent", "fire");
    private static final Method FETCH = fetchFunction();
    /** 25.4's capture of the JavaScript a window was sent (#1226); null in 25.3, which has none. */
    private static final Method EXECUTED_JAVA_SCRIPT = optional(BrowserlessUIContext.class.getName(),
            "getExecutedJavaScript");
    private static final Method EXECUTIONS = optional("com.vaadin.browserless.ExecutedJavaScript", "getExecutions");
    private static final Method WAITING = optional("com.vaadin.browserless.ExecutedJavaScript$Execution",
            "isWaitingForResult");
    private static final Method EXPRESSION = optional("com.vaadin.browserless.ExecutedJavaScript$Execution",
            "getExpression");
    private static final Method ELEMENT = optional("com.vaadin.browserless.ExecutedJavaScript$Execution",
            "getElement");

    private BrowserlessInternals() {
    }

    /**
     * A {@code UIFactory} on both: 25.3's is a Kotlin function, whose {@code invoke} returns an Object, so a lambda
     * compiled against 25.4 has not the method 25.3 calls.
     */
    static UIFactory uiFactory(SerializableSupplier<UI> newUi) {
        return (UIFactory) Proxy.newProxyInstance(UIFactory.class.getClassLoader(), new Class<?>[] { UIFactory.class },
                (InvocationHandler & Serializable) (proxy, method, args) -> switch (method.getName()) {
                    case "invoke" -> newUi.get();
                    case "equals" -> proxy == args[0];
                    case "hashCode" -> System.identityHashCode(proxy);
                    default -> "UIFactory";
                });
    }

    static TestingLifecycleHook lifecycleHook() {
        return (TestingLifecycleHook) call(LIFECYCLE_HOOK);
    }

    /** The component and everything under it, as Browserless Test's lookups walk them. */
    @SuppressWarnings("unchecked")
    static Iterable<Component> walkAll(Component root) {
        return (Iterable<Component>) call(WALK_ALL, root);
    }

    /**
     * The JavaScript sent to the window whose result the application still waits for, in order; none on 25.3. A call
     * on an element no longer in the page, such as one of a view the user left, doesn't count.
     */
    static List<String> waitingJavaScript(BrowserlessUIContext window) {
        if (EXECUTED_JAVA_SCRIPT == null) {
            return List.of();
        }
        List<?> executions = (List<?>) callOn(callOn(window, EXECUTED_JAVA_SCRIPT), EXECUTIONS);
        return executions.stream().filter(e -> (boolean) callOn(e, WAITING))
                .filter(e -> ((Element) callOn(e, ELEMENT)).getNode().isAttached())
                .map(e -> (String) callOn(e, EXPRESSION))
                .toList();
    }

    static boolean isEffectivelyVisible(Component component) {
        return (boolean) call(EFFECTIVELY_VISIBLE, component);
    }

    static void fireDomEvent(Component component, String eventName) {
        call(FIRE_DOM_EVENT, component, eventName);
    }

    /**
     * Fires a mouse event with a click count, {@code event.detail}, which Flow's click-count filters
     * ({@code addSingleClickListener}, {@code addDoubleClickListener}) read. Flow 25.3's filters are expressions, sent
     * with their results. 25.4's are functions of the client's bundle, which only Browserless Test's own event runs.
     */
    static void fireClick(Component component, String eventName, int detail) {
        if (DISPATCH != null) {
            Object event = call(DISPATCH, component.getElement(), eventName, Map.of("detail", detail));
            callOn(event, FIRE);
            return;
        }
        ObjectNode data = JacksonUtils.createObjectNode();
        data.put("event.detail", detail);
        data.put("event.detail <= 1", detail <= 1);
        data.put("event.detail == 2", detail == 2);
        call(FIRE_DOM_EVENT_WITH_DATA, component, eventName, data);
    }

    /** Fires a combo box's {@code custom-value-set}, whose {@code event.detail} is the text (#1225). */
    static void fireCustomValueSet(Component component, String text) {
        if (DISPATCH != null) {
            callOn(call(DISPATCH, component.getElement(), "custom-value-set", Map.of("detail", text)), FIRE);
            return;
        }
        ObjectNode data = JacksonUtils.createObjectNode();
        data.put("event.detail", text);
        call(FIRE_DOM_EVENT_WITH_DATA, component, "custom-value-set", data);
    }

    static void fireShortcut(Component component, Key key, Key... modifiers) {
        call(FIRE_SHORTCUT, component, key, modifiers);
    }

    /** The component's line in Browserless Test's component tree. */
    static String toPrettyString(Component component) {
        return (String) call(TO_PRETTY_STRING, component);
    }

    /** The grid's items in one fetch, or null when this Browserless Test can't: the caller reads row by row. */
    static List<?> fetch(Grid<?> grid, int offset, int limit) {
        return FETCH == null ? null : (List<?>) call(FETCH, grid, offset, limit);
    }

    /** {@code _fetch} in 25.3; 25.4 made it private, as {@code fetch}. Only a faster way: null without either. */
    private static Method fetchFunction() {
        for (String[] candidate : new String[][] { { "GridKt", "_fetch" }, { "GridUtils", "fetch" } }) {
            try {
                Method method = load(COMPONENT + candidate[0])
                        .getDeclaredMethod(candidate[1], Grid.class, int.class, int.class);
                method.setAccessible(true);
                return method;
            } catch (ReflectiveOperationException e) {
                // the other version's name
            }
        }
        return null;
    }

    private static Method function(String name, List<String> classNames, Class<?>... parameters) {
        for (String className : classNames) {
            Method method = optional(className, name, parameters);
            if (method != null) {
                return method;
            }
        }
        throw new IllegalStateException("This version of Browserless Test isn't supported by the Unified API: it has"
                + " no " + name + " in " + String.join(" or ", classNames) + ". The Unified API may need an update for"
                + " the application's Vaadin version.");
    }

    /** The function, or null in a version without it. */
    private static Method optional(String className, String name, Class<?>... parameters) {
        try {
            return load(className).getMethod(name, parameters);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private static Class<?> load(String className) throws ClassNotFoundException {
        return Class.forName(className, true, BrowserlessInternals.class.getClassLoader());
    }

    /** Calls the function; what it throws, such as an application's listener's exception, comes through as it is. */
    private static Object call(Method function, Object... arguments) {
        return callOn(null, function, arguments);
    }

    private static Object callOn(Object target, Method function, Object... arguments) {
        try {
            return function.invoke(target, arguments);
        } catch (InvocationTargetException e) {
            throw BrowserlessInternals.<RuntimeException>sneaky(e.getCause());
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends Throwable> T sneaky(Throwable t) throws T {
        throw (T) t;
    }
}
