package com.vaadin.testing.unified.reportit;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.UnifiedComponent;
import com.vaadin.testing.unified.UnifiedWrapper;
import com.vaadin.testing.unified.query.CommonFilters;
import java.time.Duration;

/**
 * A plain {@code <img>}, such as a step's screenshot in the report. A stopgap: the Unified API has no Wrapper for a
 * native image yet (#1128, #1115). Replace it with the library's once that lands.
 */
@UnifiedComponent(value = Component.class, tag = "img", kind = "image")
public interface NativeImage extends UnifiedWrapper, CommonFilters<NativeImage> {

    @Override
    NativeImage withTimeout(Duration timeout);

    /** The address it shows, as the page gave it: its {@code src} attribute. */
    default String getSource() {
        return element().getAttribute("src");
    }

    /** Whether the browser has read it: {@code complete}, with a width. */
    default boolean isLoaded() {
        Integer width = element().getPropertyInteger("naturalWidth");
        return Boolean.TRUE.equals(element().getPropertyBoolean("complete")) && width != null && width > 0;
    }

    /** Its width in pixels, as the file has it, once loaded. */
    default int getNaturalWidth() {
        Integer width = element().getPropertyInteger("naturalWidth");
        return width == null ? 0 : width;
    }
}
