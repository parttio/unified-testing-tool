package com.vaadin.testing.unified.playwright;

import com.microsoft.playwright.Locator;
import com.vaadin.testing.unified.internal.selection.SelectItems;
import com.vaadin.testing.unified.spi.SelectionAccess;
import com.vaadin.testing.unified.spi.StaleElementException;
import java.util.List;
import org.vaadin.addons.dramafinder.AutoWait;

/**
 * A Select on Playwright (#1224), picked with a user's clicks: on the select, then on the item. Dramafinder's
 * SelectElement doesn't list the items, and waits out its timeout on one a user can't pick.
 */
final class PlaywrightSelectAccess implements SelectionAccess {

    private final PlaywrightSession session;
    private final Locator locator;

    PlaywrightSelectAccess(PlaywrightSession session, Locator locator) {
        this.session = session;
        this.locator = locator;
    }

    /** Read in one call that doesn't wait: a select the app replaced as it took a value is stale at once (#377). */
    private SelectItems read() {
        List<?> read = (List<?>) locator.evaluateAll("els => els.slice(0, 1).map(" + SelectItems.READ + ")");
        if (read.isEmpty()) {
            throw new StaleElementException("The field is gone (replaced by the app?)", null);
        }
        return SelectItems.of(read.get(0));
    }

    @Override
    public List<String> selectedItems() {
        return read().selected();
    }

    @Override
    public List<String> items() {
        return read().labels();
    }

    @Override
    public void select(String label) {
        pick(read().toPick(label));
    }

    @Override
    public void clear() {
        pick(read().toClear());
    }

    private void pick(SelectItems.Item item) {
        if (!Boolean.TRUE.equals(locator.evaluate("el => !!el.opened"))) {
            locator.locator("vaadin-select-value-button").first().click();
        }
        locator.locator(SelectItems.ITEMS).nth(item.index()).click();
        AutoWait.waitForVaadinIdle(session.page());
    }

    @Override
    public void deselect(String label) {
        throw new UnsupportedOperationException("A select has one selected item: use clear()");
    }
}
