package com.vaadin.testing.unified.internal;

import com.vaadin.testing.unified.spi.Filter;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * A User Step's own call written as Java the Unified Console reads (ADR 0026, #907): its lookup as the Findable View
 * prints lookups, then the action or the assertion. {@code page.find(UnifiedButton.class).withText("Save").click()},
 * {@code assertThat(page.find(UnifiedTextField.class).withLabel("Name")).hasValue("Alan")}.
 * <p>
 * Null wherever the call can't be written so: a {@code where(..)} condition, a Wrapper from {@code all()}, an
 * argument that is no string, number or boolean. A Replay shows the code so it can be edited, and compares an edit
 * with it.
 */
public final class StepCode {
    private StepCode() {}

    /** The lookup that made {@code element}, from {@code page.} on; null when it can't be written. */
    public static String lookup(LazyElement element) {
        if (element == null || element.index() >= 0 || !(element.source() instanceof ElementSource source)) {
            return null;
        }
        String scope = source.parent() == null ? "page" : lookup(source.parent());
        if (scope == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder(scope).append('.');
        if (source.wrapperType() != null) {
            sb.append("find(").append(source.wrapperType().getSimpleName()).append(".class)");
        } else {
            sb.append(source.wrapperName().replace(")", ".class)"));
        }
        for (Filter filter : source.filters().subList(source.selectorFilters(), source.filters().size())) {
            // a pattern's backslashes, written as Java writes them (#1149)
            if (filter.kind() == Filter.Kind.TEXT_MATCHING) {
                sb.append(".withTextMatching(").append(javaString(filter.value())).append(')');
                continue;
            }
            String code = filter.toString();
            if (filter.value() != null && hasSpecial(filter.value()) || filter.name() != null && hasSpecial(filter.name())) {
                return null;
            }
            sb.append('.').append(code);
        }
        for (ElementSource.FilterLabel label : source.coreFilterNames()) {
            if (label.isOpaque()) {
                return null;
            }
            sb.append('.').append(label.display());
        }
        return sb.toString();
    }

    /** A Wrapper method called on {@code element}: {@code <lookup>.click()}; null when it can't be written. */
    public static String call(LazyElement element, Method method, Object[] args) {
        String lookup = lookup(element);
        String arguments = arguments(args);
        return lookup == null || arguments == null ? null : lookup + "." + method.getName() + "(" + arguments + ")";
    }

    /**
     * The assertion being checked on {@code element}, read from the stack of the thread that checks it: the public
     * method of a {@code UnifiedAssertions} assert the test called, with {@code expected} as its one argument, or
     * none. Null when that method isn't on the stack, or its arguments can't be told from {@code expected}.
     */
    public static String assertion(LazyElement element, Object expected) {
        String lookup = lookup(element);
        if (lookup == null) {
            return null;
        }
        Optional<StackWalker.StackFrame> called = calledAssertion();
        if (called.isEmpty()) {
            return null;
        }
        Class<?> type = called.get().getDeclaringClass();
        String name = called.get().getMethodName();
        List<Method> overloads = Arrays.stream(type.getMethods())
                .filter(m -> m.getName().equals(name) && !Modifier.isStatic(m.getModifiers()) && !m.isBridge()).toList();
        String arguments = null;
        if (expected == null && overloads.stream().anyMatch(m -> m.getParameterCount() == 0)) {
            arguments = "";
        } else if (expected != null && overloads.size() == 1 && overloads.get(0).getParameterCount() == 1
                && fits(overloads.get(0).getParameterTypes()[0], expected)) {
            arguments = arguments(new Object[] { expected });
        }
        return arguments == null ? null : "assertThat(" + lookup + ")." + name + "(" + arguments + ")";
    }

    /** The frame of the assertion method the test called: the outermost one of the assertion package's classes. */
    private static Optional<StackWalker.StackFrame> calledAssertion() {
        String assertions = "com.vaadin.testing.unified.assertion.";
        return StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).walk(frames -> {
            StackWalker.StackFrame outermost = null;
            boolean inside = false;
            for (StackWalker.StackFrame f : (Iterable<StackWalker.StackFrame>) frames::iterator) {
                // a lambda of theirs, such as the one asking for this code, is no call of the assertions
                boolean assertion = f.getClassName().startsWith(assertions) && !f.getMethodName().startsWith("lambda$");
                if (assertion) {
                    inside = true;
                    if (isPublicMethod(f)) {
                        outermost = f;
                    }
                } else if (inside) {
                    // the caller of the assertions: the test, its User Task or its page object
                    return Optional.ofNullable(outermost);
                }
            }
            return Optional.empty();
        });
    }

    private static boolean isPublicMethod(StackWalker.StackFrame f) {
        try {
            return Arrays.stream(f.getDeclaringClass().getMethods()).anyMatch(m -> m.getName().equals(f.getMethodName()));
        } catch (SecurityException e) {
            return false;
        }
    }

    private static boolean fits(Class<?> parameter, Object value) {
        if (value instanceof String) {
            return parameter == String.class || parameter == CharSequence.class || parameter == Object.class;
        }
        if (value instanceof Boolean) {
            return parameter == boolean.class || parameter == Boolean.class;
        }
        if (value instanceof Integer || value instanceof Long) {
            return parameter == int.class || parameter == Integer.class || parameter == long.class
                    || parameter == Long.class;
        }
        if (value instanceof Double) {
            return parameter == double.class || parameter == Double.class;
        }
        return false;
    }

    /** Arguments as Java: strings, numbers and booleans; null when there is another kind of argument. */
    static String arguments(Object[] args) {
        if (args == null) {
            return "";
        }
        List<String> code = new ArrayList<>();
        for (Object arg : args) {
            if (arg instanceof String s) {
                code.add(javaString(s));
            } else if (arg instanceof Boolean || arg instanceof Integer || arg instanceof Long) {
                code.add(String.valueOf(arg));
            } else if (arg instanceof Double d && !d.isNaN() && !d.isInfinite()) {
                code.add(BigDecimal.valueOf(d).toPlainString());
            } else if (arg instanceof String[] strings) {
                for (String s : strings) {
                    code.add(javaString(s));
                }
            } else {
                return null;
            }
        }
        return String.join(", ", code);
    }

    private static boolean hasSpecial(String text) {
        return text.indexOf('"') >= 0 || text.indexOf('\\') >= 0 || text.indexOf('\n') >= 0;
    }

    /** A string as a Java literal. */
    public static String javaString(String value) {
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\t", "\\t")
                + "\"";
    }
}
