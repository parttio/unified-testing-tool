package com.vaadin.testing.unified.vaadin8;

import com.vaadin.testing.unified.spi.MenuBarAccess;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

/**
 * A Vaadin 8 {@code MenuBar}: its top-level items on the bar, each submenu in a popup at the page's end once a user
 * opens it. A path is opened as a user does, a click on each item along it; reading a submenu closes the menus again.
 */
final class Vaadin8MenuBar implements MenuBarAccess {

    /** One item as read: its element, its Item Name, whether it is enabled and whether it opens a submenu. */
    private record Item(WebElement element, String name, boolean enabled, boolean popup) {}

    private final Vaadin8Element bar;

    Vaadin8MenuBar(Vaadin8Element bar) {
        this.bar = bar;
    }

    private List<Item> items(WebElement menu) {
        List<Item> items = new ArrayList<>();
        for (Object o : (List<?>) bar.session().js(Scripts.MENU_ITEMS, menu)) {
            Map<?, ?> i = (Map<?, ?>) o;
            items.add(new Item((WebElement) i.get("item"), (String) i.get("name"),
                    Boolean.TRUE.equals(i.get("enabled")), Boolean.TRUE.equals(i.get("popup"))));
        }
        return items;
    }

    private List<WebElement> openSubmenus() {
        List<WebElement> menus = new ArrayList<>();
        for (Object o : (List<?>) bar.session().js(Scripts.OPEN_SUBMENUS)) {
            menus.add((WebElement) o);
        }
        return menus;
    }

    private Item item(WebElement menu, String name, List<String> path) {
        List<Item> items = items(menu);
        return items.stream().filter(i -> name.equals(i.name())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No menu item \"" + name + "\" in " + path
                        + ": the menu has " + items.stream().map(Item::name).toList()));
    }

    /**
     * Opens the submenus of the path's items, a click on each, and gives the menu that holds the item after them:
     * the bar itself for an empty path.
     */
    private WebElement open(List<String> path) {
        WebElement menu = bar.element().getWrappedElement();
        for (int depth = 0; depth < path.size(); depth++) {
            Item item = item(menu, path.get(depth), path);
            if (!item.popup()) {
                throw new IllegalArgumentException("The menu item \"" + item.name() + "\" in " + path
                        + " opens no submenu");
            }
            if (openSubmenus().size() > depth) {
                closeFrom(depth); // another item's submenu is open there: a user moving on closes it
            }
            bar.acting(item.element()::click);
            List<WebElement> menus = submenusOpened(depth);
            if (menus.size() <= depth) {
                // a click on a top-level item whose menu was open closes it: a second click opens it
                bar.acting(item.element()::click);
                menus = submenusOpened(depth);
            }
            if (menus.size() <= depth) {
                throw new IllegalStateException("The submenu of \"" + item.name() + "\" in " + path
                        + " didn't open");
            }
            menu = menus.get(depth);
        }
        return menu;
    }

    /** The open submenus, once there are more than {@code depth} of them, or after a second. */
    private List<WebElement> submenusOpened(int depth) {
        long deadline = System.nanoTime() + 1_000_000_000L;
        List<WebElement> menus = openSubmenus();
        while (menus.size() <= depth && System.nanoTime() < deadline) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            menus = openSubmenus();
        }
        return menus;
    }

    /** Closes the open submenus from this depth on, as Escape does, one level a key. */
    private void closeFrom(int depth) {
        for (int i = 0; i < 6 && openSubmenus().size() > depth; i++) {
            bar.acting(() -> new Actions(bar.session().driver()).sendKeys(Keys.ESCAPE).perform());
        }
    }

    private void closeAll() {
        closeFrom(0);
    }

    @Override
    public List<String> items(List<String> path) {
        if (path.isEmpty()) {
            return items(bar.element().getWrappedElement()).stream().map(Item::name).toList();
        }
        try {
            return items(open(path)).stream().map(Item::name).toList();
        } finally {
            closeAll();
        }
    }

    @Override
    public void click(List<String> path, boolean throughOverflow) {
        WebElement menu;
        try {
            menu = open(path.subList(0, path.size() - 1));
        } catch (RuntimeException e) {
            closeAll();
            throw e;
        }
        Item item = item(menu, path.get(path.size() - 1), path);
        if (!item.enabled()) {
            closeAll();
            throw new IllegalStateException("The menu item \"" + item.name() + "\" in " + path + " is disabled");
        }
        bar.acting(item.element()::click);
    }

    @Override
    public boolean isEnabled(List<String> path, boolean throughOverflow) {
        try {
            WebElement menu = open(path.subList(0, path.size() - 1));
            return item(menu, path.get(path.size() - 1), path).enabled();
        } finally {
            closeAll();
        }
    }

    @Override
    public List<String> overflowItems() {
        throw new NotSupportedOnVaadin8("A menu bar's overflow items",
                "a Vaadin 8 MenuBar folds items into its overflow menu differently from a Flow MenuBar");
    }
}
