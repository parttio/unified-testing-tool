package com.vaadin.testing.unified.vaadin8;

import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.spi.TabSheetAccess;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/**
 * A Vaadin 8 {@code TabSheet}: its tabs by their captions, and the selected tab's content, the only one Vaadin 8 has
 * in the page. A tab holds no link, so a click selects it.
 */
final class Vaadin8TabSheet implements TabSheetAccess {

    private record Tab(WebElement cell, String name, boolean selected, boolean enabled) {}

    private final Vaadin8Element sheet;

    Vaadin8TabSheet(Vaadin8Element sheet) {
        this.sheet = sheet;
    }

    private List<Tab> read() {
        List<Tab> tabs = new ArrayList<>();
        for (Object o : (List<?>) sheet.script(Scripts.TABS)) {
            Map<?, ?> t = (Map<?, ?>) o;
            tabs.add(new Tab((WebElement) t.get("cell"), (String) t.get("name"),
                    Boolean.TRUE.equals(t.get("selected")), Boolean.TRUE.equals(t.get("enabled"))));
        }
        return tabs;
    }

    private Tab tab(String label) {
        List<Tab> tabs = read();
        return tabs.stream().filter(t -> label.equals(t.name())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No tab \"" + label + "\": the tab sheet has "
                        + tabs.stream().map(Tab::name).toList()));
    }

    @Override
    public List<String> tabs() {
        return read().stream().map(Tab::name).toList();
    }

    @Override
    public String selectedTab() {
        return read().stream().filter(Tab::selected).map(Tab::name).findFirst().orElse(null);
    }

    @Override
    public boolean isEnabled(String label) {
        return tab(label).enabled();
    }

    @Override
    public void select(String label) {
        WebElement cell = tab(label).cell();
        List<WebElement> item = cell.findElements(By.className("v-tabsheet-tabitem"));
        sheet.acting((item.isEmpty() ? cell : item.get(0))::click);
    }

    @Override
    public UnifiedElement content() {
        Object content = sheet.script("return [...arguments[0].children]"
                + ".find(c => c.classList.contains('v-tabsheet-content')) || null;");
        if (!(content instanceof WebElement part)) {
            throw new IllegalStateException("The tab sheet shows no content");
        }
        return sheet.part(part);
    }
}
