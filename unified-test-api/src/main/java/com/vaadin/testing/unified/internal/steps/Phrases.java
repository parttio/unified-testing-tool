package com.vaadin.testing.unified.internal.steps;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.UserStepVerb;
import com.vaadin.testing.unified.component.UnifiedConfirmDialog;
import com.vaadin.testing.unified.component.UnifiedLogin;
import com.vaadin.testing.unified.internal.LazyElement;
import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/** The verb table of spec chapter 12 ("User Steps"): Wrapper calls and assertions in user words. */
public final class Phrases {
    private Phrases() {}

    // ---------------------------------------------------------------- Wrapper actions

    /**
     * A Wrapper method call: the verb from {@link UserStepVerb}, else from the table, else the method name in
     * words.
     */
    public static Phrase forWrapperCall(Class<?> wrapperType, LazyElement element, Method method, Object[] args) {
        return forWrapperCall(wrapperType, StepTarget.of(element), method, args);
    }

    /** {@link #forWrapperCall(Class, LazyElement, Method, Object[])} on a given target, e.g. for the API reference. */
    public static Phrase forWrapperCall(Class<?> wrapperType, StepTarget target, Method method, Object[] args) {
        String name = method.getName();
        UserStepVerb annotation = verbAnnotation(wrapperType, method);
        if (annotation != null) {
            return custom(annotation.value(), target, values(args));
        }
        return switch (name) {
            case "click" -> Phrase.of("click", target);
            case "doubleClick" -> Phrase.of("double-click", target);
            case "hover" -> Phrase.of("hover", target);
            case "focus" -> Phrase.of("focus", target);
            case "setValue", "typeText" -> Phrase.of("fill", target, values(args));
            case "typeFilter" -> Phrase.template("type", "type filter {value} in", target, values(args));
            case "clear" -> Phrase.of("clear", target);
            case "selectItem" -> Phrase.template("choose", "choose {value} in", target, values(args));
            case "selectItems" -> Phrase.template("select", "select {value} in", target, values(args));
            case "deselectItems" -> Phrase.template("deselect", "deselect {value} in", target, values(args));
            case "check" -> Phrase.of("check", target);
            case "uncheck" -> Phrase.of("uncheck", target);
            case "setChecked" -> Phrase.of(Boolean.TRUE.equals(args[0]) ? "check" : "uncheck", target);
            case "selectTab" -> Phrase.template("select", "select tab {value} in", target, values(args));
            case "clickItem" -> Phrase.template("click", "click {value} in", target,
                    List.of(String.join(" › ", values(args))));
            case "selectAll" -> Phrase.template("select", "select all rows in", target, List.of());
            case "deselectAll" -> Phrase.template("deselect", "deselect all rows in", target, List.of());
            case "open" -> Phrase.of(target.kind().equals("details") ? "expand" : "open", target);
            case "close" -> Phrase.of(target.kind().equals("details") ? "collapse" : "close", target);
            case "upload" -> Phrase.template("upload", "upload {value} to", target, uploadName(args));
            case "send" -> Phrase.template("send", "send {value} in", target, values(args));
            case "pressKey" -> namedKey(args)
                    ? Phrase.templateOfShownText("press", "press {value} on", target, values(args))
                    : Phrase.template("press", "press {value} on", target, values(args));
            // a confirm dialog's answer reads as the user gives it: confirm “Delete order?”
            case "confirm", "reject", "cancel" -> UnifiedConfirmDialog.class.isAssignableFrom(wrapperType)
                    ? Phrase.of(name, target).byNameOnly() : Phrase.of(name, target);
            // signing in names the user, never the password: sign in as “barista@vaadin.com” in login
            case "login" -> UnifiedLogin.class.isAssignableFrom(wrapperType)
                    ? Phrase.template("sign in", "sign in as {value} in", target,
                            values(args == null || args.length == 0 ? null : new Object[] { args[0] }))
                    : inWords(name, target, args);
            case "forgotPassword" -> UnifiedLogin.class.isAssignableFrom(wrapperType)
                    ? Phrase.template("press", "press “Forgot password” in", target, List.of())
                    : inWords(name, target, args);
            default -> inWords(name, target, args);
        };
    }

    /**
     * Whether a pressed key is named, not a character it types: {@code Enter}, {@code Tab}, {@code ArrowDown},
     * {@code Control+A}. It reads in clear on a password field; {@code a} or {@code Shift+A} could be a character of
     * the password, and reads {@value Phrase#MASK} there (#991).
     */
    static boolean namedKey(Object[] args) {
        if (args == null || args.length != 1 || !(args[0] instanceof String key) || key.isEmpty()) {
            return false;
        }
        String[] parts = key.split("\\+(?=.)");
        String last = parts[parts.length - 1];
        if (last.codePointCount(0, last.length()) > 1) {
            return true;
        }
        // a character typed with a modifier other than Shift is a shortcut, not text
        for (int i = 0; i < parts.length - 1; i++) {
            if (!parts[i].equalsIgnoreCase("Shift")) {
                return true;
            }
        }
        return false;
    }

    /**
     * A key pressed on {@code element}, as its step and its failure show it: {@value Phrase#MASK} for a character
     * typed into a password field, the key itself otherwise (#991).
     */
    public static String shownKey(LazyElement element, String key) {
        if (namedKey(new Object[] { key })) {
            return key;
        }
        try {
            return StepTarget.of(element).secret() ? Phrase.MASK : key;
        } catch (RuntimeException e) {
            return key;
        }
    }

    /** The method name in words, with its arguments as values: {@code toggleDetails} → "toggle details". */
    private static Phrase inWords(String name, StepTarget target, Object[] args) {
        String verb = String.join(" ", StepTarget.splitWords(name)).toLowerCase(Locale.ROOT);
        return Phrase.of(verb, target, values(args));
    }

    /**
     * An action of a Unified Element without a Wrapper method around it, e.g. {@code element().click()}:
     * from the words its Auto-Wait failure uses ("click", "set the value of", "press Enter on").
     */
    public static Phrase forElementAction(String action, LazyElement element, Object value) {
        StepTarget target = StepTarget.of(element);
        if (action.equals("set the value of")) {
            return Phrase.of("fill", target, value == null ? List.of() : values(new Object[] { value }));
        }
        if (action.startsWith("press ") && action.endsWith(" on") && value != null) {
            List<String> key = List.of(String.valueOf(value));
            return namedKey(new Object[] { value }) ? Phrase.templateOfShownText("press", "press {value} on", target, key)
                    : Phrase.template("press", "press {value} on", target, key);
        }
        return Phrase.of(action, target);
    }

    /** {@code @UserStepVerb("rate {value} stars on")}: the verb, with the values where {@code {value}} is. */
    static Phrase custom(String verbTemplate, StepTarget target, List<String> values) {
        if (verbTemplate.contains("{value}")) {
            String verb = verbTemplate.substring(0, verbTemplate.indexOf("{value}")).strip();
            return Phrase.template(verb.isEmpty() ? verbTemplate : verb, verbTemplate, target, values);
        }
        return Phrase.of(verbTemplate, target, values);
    }

    private static UserStepVerb verbAnnotation(Class<?> wrapperType, Method method) {
        UserStepVerb own = method.getAnnotation(UserStepVerb.class);
        if (own != null) {
            return own;
        }
        try {
            return wrapperType.getMethod(method.getName(), method.getParameterTypes()).getAnnotation(UserStepVerb.class);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    /** A Wrapper call that only read and failed, e.g. {@code getValue()} on a field that is not there. */
    public static Phrase read(LazyElement element) {
        return Phrase.of("read", StepTarget.of(element));
    }

    /** Named like a getter: {@code get…}, {@code is…}, {@code has…}. */
    public static boolean isGetterName(String name) {
        return name.startsWith("get") || name.startsWith("is") || name.startsWith("has");
    }

    private static List<String> uploadName(Object[] args) {
        if (args != null && args.length > 0) {
            if (args[0] instanceof Path path) {
                return List.of(path.getFileName().toString());
            }
            if (args[0] instanceof String fileName) {
                return List.of(fileName);
            }
        }
        return List.of();
    }

    /** Arguments as values: arrays and collections expanded, byte arrays and nulls left out. */
    public static List<String> values(Object[] args) {
        List<String> values = new ArrayList<>();
        if (args != null) {
            for (Object arg : args) {
                addValue(values, arg);
            }
        }
        return values;
    }

    private static void addValue(List<String> values, Object arg) {
        if (arg == null || arg instanceof byte[]) {
            return;
        }
        if (arg.getClass().isArray()) {
            for (int i = 0; i < Array.getLength(arg); i++) {
                addValue(values, Array.get(arg, i));
            }
        } else if (arg instanceof Collection<?> collection) {
            collection.forEach(v -> addValue(values, v));
        } else if (arg instanceof Path path) {
            values.add(String.valueOf(path.getFileName()));
        } else if (arg instanceof Enum<?> e) {
            values.add(e.name().toLowerCase(Locale.ROOT).replace('_', ' '));
        } else {
            values.add(String.valueOf(arg));
        }
    }

    // ---------------------------------------------------------------- page

    /** {@code open People}: the view's simple name in words, without "View". */
    public static Phrase open(Class<? extends Component> view, Object parameter) {
        Phrase open = Phrase.template("open", "open " + viewName(view), null, List.of());
        return parameter == null ? open : Phrase.template("open", "open " + viewName(view) + " with {value}", null,
                List.of(String.valueOf(parameter)));
    }

    /**
     * {@code open “users”}: the path as given, except the root route, which reads {@code open “/”} whether it was
     * spelled {@code ""} or {@code "/"}.
     */
    public static Phrase open(String path) {
        return Phrase.template("open", "open {value}", null, List.of(path.isEmpty() ? "/" : path));
    }

    /** {@code PeopleView} → "People", {@code EditPersonView} → "Edit Person". */
    public static String viewName(Class<?> view) {
        String simple = view.getSimpleName();
        if (simple.endsWith("View") && simple.length() > 4) {
            simple = simple.substring(0, simple.length() - 4);
        }
        return String.join(" ", StepTarget.splitWords(simple));
    }

    public static Phrase pressKey(String key) {
        return Phrase.template("press", "press {value}", null, List.of(key));
    }

    public static Phrase page(String verb, String words) {
        return Phrase.template(verb, words, null, List.of());
    }

    // ---------------------------------------------------------------- assertions

    /**
     * A retrying assertion: "see …", or "see no …" for absence. {@code expectation} is the assertion's own
     * wording ("to have value", "to be checked"); {@code expected} its expected value, or null.
     */
    public static Phrase forCheck(StepTarget target, String expectation, Object expected) {
        List<String> values = expectedValues(expected);
        switch (expectation) {
            case "to exist", "to be visible":
                return Phrase.of("see", target);
            case "not to exist", "to be hidden":
                return Phrase.of("see no", target);
            case "to have count": {
                int n = expected instanceof Number number ? number.intValue() : -1;
                Phrase see = Phrase.template("see", "see " + expected, target, List.of());
                return n == 1 ? see : see.inPlural();
            }
            case "to have text":
                if (target.name() == null && values.size() == 1) {
                    return Phrase.of("see", target.withName(values.get(0)));
                }
                return Phrase.ofShownText("see", target, values).withValueLabel("with text");
            // where it is next to another component: see div “Filter” before list “To-dos”
            case "to be before", "to be at":
                return Phrase.of("see", target).withTrailing(expectation.substring("to be ".length()) + " " + expected);
            case "to be sorted":
                return Phrase.of("see", target).withTrailing("sorted " + String.join(" ", values).toLowerCase(Locale.ROOT));
            default:
                break;
        }
        if (expectation.startsWith("to have ")) {
            String what = expectation.substring("to have ".length());
            if (values.isEmpty()) {
                return Phrase.of("see", target).withTrailing("with " + what);
            }
            return (shownText(what) ? Phrase.ofShownText("see", target, values)
                    : Phrase.of("see", target, values)).withValueLabel("with " + what);
        }
        if (expectation.startsWith("not to have ")) {
            return Phrase.of("see", target, values).withValueLabel("without " + expectation.substring("not to have ".length()));
        }
        if (expectation.startsWith("to be ")) {
            return Phrase.of("see", target, values).withTrailing(expectation.substring("to be ".length()));
        }
        if (expectation.startsWith("not to be ")) {
            return Phrase.of("see", target, values).withTrailing("not " + expectation.substring("not to be ".length()));
        }
        return Phrase.of("see", target, values).withTrailing(expectation);
    }

    /**
     * What a check expects that is text the component shows, not what a user typed into it: it reads in clear even
     * on a password field (#944): its label, error message and helper text, its element text, which never holds the
     * typed value (#991), and a CSS value, which is the application's styling (#1016). Anything else on a password
     * field, its value or a property, reads {@value Phrase#MASK}.
     */
    private static final java.util.Set<String> SHOWN_TEXT = java.util.Set.of("label", "error message", "helper text",
            "text containing", "text matching");

    private static boolean shownText(String what) {
        return SHOWN_TEXT.contains(what) || what.startsWith("CSS ");
    }

    private static List<String> expectedValues(Object expected) {
        List<String> values = new ArrayList<>();
        addValue(values, expected);
        return values;
    }
}
