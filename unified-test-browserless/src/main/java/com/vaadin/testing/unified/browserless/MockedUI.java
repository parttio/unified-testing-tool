package com.vaadin.testing.unified.browserless;

import com.vaadin.flow.router.QueryParameters;
import java.util.function.Supplier;

/**
 * The UI of each window. Browserless Test shows the home view, the route {@code ""}, in every UI it creates; a browser
 * that opens an address loads that page alone. So while a window opens an address, its new UI stays empty until the
 * address is navigated to, and the application's home view isn't built for nothing.
 *
 * <p>Named as Browserless Test's own, whose name the component tree of a failure prints.
 */
final class MockedUI extends com.vaadin.browserless.mocks.MockedUI {

    /** Whether this thread creates a window that opens an address. */
    private static final ThreadLocal<Boolean> OPENING_ADDRESS = ThreadLocal.withInitial(() -> false);

    /** Creates a window that opens an address next: its UI shows no home view first. */
    static <T> T forAddress(Supplier<T> newWindow) {
        OPENING_ADDRESS.set(true);
        try {
            return newWindow.get();
        } finally {
            OPENING_ADDRESS.remove();
        }
    }

    @Override
    public void navigate(String location, QueryParameters queryParameters) {
        if (location.isEmpty() && OPENING_ADDRESS.get()) {
            return;
        }
        super.navigate(location, queryParameters);
    }
}
