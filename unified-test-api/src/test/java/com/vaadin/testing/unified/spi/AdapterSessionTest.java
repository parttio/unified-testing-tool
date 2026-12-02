package com.vaadin.testing.unified.spi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.UnifiedElement;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The defaults of the adapter SPI that an adapter outside this repository gets without overriding them. */
class AdapterSessionTest {

    private final List<String> calls = new ArrayList<>();
    /** What the session's {@code currentPath} gives, or throws when it is an exception. */
    private Object path = "people";

    /** A session whose page has a button "Save" and a text field "Name": it answers findEach and facts. */
    private final AdapterSession session = (AdapterSession) Proxy.newProxyInstance(getClass().getClassLoader(),
            new Class<?>[] { AdapterSession.class }, (proxy, method, args) -> switch (method.getName()) {
                case "findEach" -> {
                    calls.add("findEach " + ((List<?>) args[0]).size());
                    yield ((List<?>) args[0]).stream().map(spec -> switch (((QuerySpec) spec).tag()) {
                        case "vaadin-button" -> List.of(element("Save"));
                        case "vaadin-text-field" -> List.of(element("Name"), element("Email"));
                        default -> List.of();
                    }).toList();
                }
                case "facts" -> {
                    List<?> elements = (List<?>) args[0];
                    calls.add("facts " + elements.size());
                    yield elements.stream().map(e -> new ElementFacts(null, ((UnifiedElement) e).getText(), null,
                            null, null, null, null)).toList();
                }
                case "currentPath" -> {
                    calls.add("currentPath");
                    if (path instanceof RuntimeException e) {
                        throw e;
                    }
                    yield path;
                }
                default -> method.isDefault() ? InvocationHandler.invokeDefault(proxy, method, args) : null;
            });

    @Test
    void theViewsFactsAreThePathThenEachQuerysMatchesFoundAtOnceAndReadWithOneFactsCallPerQueryThatFindsAny() {
        ViewFacts view = session.viewFacts(List.of(spec("vaadin-text-field"), spec("vaadin-dialog"),
                spec("vaadin-button")));

        assertEquals("people", view.path());
        assertEquals(List.of(List.of("Name", "Email"), List.of(), List.of("Save")),
                view.facts().stream().map(f -> f.stream().map(ElementFacts::text).toList()).toList());
        assertEquals(List.of("currentPath", "findEach 3", "facts 2", "facts 1"), calls);
    }

    @Test
    void aPathThatCantBeReadIsNoneAndTheFactsAreStillRead() {
        path = new IllegalStateException("no page");

        ViewFacts view = session.viewFacts(List.of(spec("vaadin-button")));

        assertNull(view.path());
        assertEquals(List.of(List.of("Save")),
                view.facts().stream().map(f -> f.stream().map(ElementFacts::text).toList()).toList());
    }

    private static QuerySpec spec(String tag) {
        return new QuerySpec(Component.class, tag, List.of(), null, false);
    }

    private static UnifiedElement element(String text) {
        return (UnifiedElement) Proxy.newProxyInstance(AdapterSessionTest.class.getClassLoader(),
                new Class<?>[] { UnifiedElement.class }, (proxy, method, args) -> switch (method.getName()) {
                    case "getText" -> text;
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> null;
                });
    }
}
