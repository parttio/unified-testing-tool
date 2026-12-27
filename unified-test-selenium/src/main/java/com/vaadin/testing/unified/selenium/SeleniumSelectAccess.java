package com.vaadin.testing.unified.selenium;

import com.vaadin.testing.unified.internal.selection.SelectItems;
import com.vaadin.testing.unified.spi.SelectionAccess;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** A Select on Selenium (#1224), picked with a user's clicks: on the select, then on the item. */
final class SeleniumSelectAccess implements SelectionAccess {

    private final SeleniumSession session;
    private final WebElement element;

    SeleniumSelectAccess(SeleniumSession session, WebElement element) {
        this.session = session;
        this.element = element;
    }

    private SelectItems read() {
        return SelectItems.of(session.js("return (" + SelectItems.READ + ")(arguments[0]);", element));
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
        if (!Boolean.TRUE.equals(session.js("return !!arguments[0].opened;", element))) {
            click(SeleniumSession.stale(() -> element.findElement(By.cssSelector("vaadin-select-value-button"))));
        }
        click(SeleniumSession.stale(() -> element.findElements(By.cssSelector(SelectItems.ITEMS))).get(item.index()));
        // the drop-down's closing animation covers what is below it (#983)
        SeleniumSelectionAccess.awaitDropDownClosed(session, element);
    }

    /** As every click of this adapter: scrolled to, waited for, then Vaadin's answer. */
    private void click(WebElement target) {
        new SeleniumElement(session, target, SeleniumComponents.DEFAULT).click();
    }

    @Override
    public void deselect(String label) {
        throw new UnsupportedOperationException("A select has one selected item: use clear()");
    }
}
