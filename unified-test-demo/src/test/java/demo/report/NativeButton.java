package demo.report;

import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import com.vaadin.testing.unified.query.TextFilter;
import java.time.Duration;

/**
 * PROTOTYPE (#1112): a plain {@code <button>}, which the report uses for its stages and actions. The built-in
 * UnifiedButton finds only {@code <vaadin-button>}, and the Findable View lists no plain button at all.
 */
@UnifiedComponent(value = com.vaadin.flow.component.html.NativeButton.class, kind = "button")
public interface NativeButton extends UnifiedWrapper, CommonFilters<NativeButton>, TextFilter<NativeButton> {

    @Override
    NativeButton withTimeout(Duration timeout);

    default void click() {
        element().click();
    }
}
