package com.vaadin.testing.unified.selenium;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.datepicker.testbench.DatePickerElement;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.textfield.testbench.NumberFieldElement;
import com.vaadin.flow.component.textfield.testbench.TextFieldElement;
import com.vaadin.testing.unified.internal.BrowserQueries;
import com.vaadin.testing.unified.spi.GridAccess;
import com.vaadin.testing.unified.spi.SelectionAccess;
import com.vaadin.testing.unified.spi.TabSheetAccess;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.openqa.selenium.WebElement;

/**
 * The Selenium adapter's Core Set registrations: which tag stands for a component on the page, and how it
 * is read and acted on when the generic Unified Element behaviour is not enough. Actions go through
 * TestBench's own element classes where TestBench has one. Adding a Core Set component means one entry here.
 */
final class SeleniumComponents {
    private SeleniumComponents() {}

    /** How the Selenium adapter handles one component type. Every method has a generic default. */
    interface Support {
        /** CSS selector for the component on the page; by default its web component tag. */
        default String selector(String componentTag) {
            return componentTag;
        }

        /**
         * Which found elements count as matches at all (e.g. only open dialogs): what {@link #include} checks, and
         * the batched view's script checks in the page (#872).
         */
        default BrowserQueries.Inclusion inclusion() {
            return BrowserQueries.Inclusion.ALL;
        }

        /** Whether a found element counts as a match at all, as {@link #inclusion()} says. */
        default boolean include(WebElement element, SeleniumSession session) {
            return switch (inclusion()) {
                case ALL -> true;
                case OPENED -> OverlayHost.opened(element, session);
                case FORM_OR_OPENED -> OverlayHost.isForm(element) || OverlayHost.opened(element, session);
            };
        }

        default Optional<String> text(WebElement element, SeleniumSession session) {
            return Optional.empty();
        }

        default Optional<Boolean> visible(WebElement element, SeleniumSession session) {
            return Optional.empty();
        }

        default Optional<Boolean> booleanProperty(WebElement element, String name, SeleniumSession session) {
            return Optional.empty();
        }

        /** Sets the value as a user would; false = not handled (the generic input + change events). */
        default boolean setValue(WebElement element, Object value, SeleniumSession session) {
            return false;
        }

        /**
         * The element that holds what the user sees, when it isn't the component's own element (e.g. a
         * notification's card): text filters, the text and child queries go there.
         */
        default WebElement content(WebElement element, SeleniumSession session) {
            String property = contentProperty();
            return property == null ? element
                    : SeleniumSession.stale(() -> session.testBench(element).getPropertyElement(property));
        }

        /**
         * The property of the component's element that holds the element {@link #content} is ({@code _card}), which
         * the batched view's script reads too (#872); null when it is the component's own element.
         */
        default String contentProperty() {
            return null;
        }

        /** A component-specific access object for the core (e.g. GridAccess), reached through unwrap. */
        default Optional<Object> unwrap(Class<?> type, WebElement element, SeleniumSession session) {
            return Optional.empty();
        }

        /**
         * The tag of the overlay host this support registers for {@code registered}, whose content is not part of
         * the page while it is closed (spec 04, "What a lookup sees"); null when it registers none.
         */
        default String overlayHostTag(Class<? extends Component> registered) {
            return null;
        }
    }

    /**
     * An overlay host (spec 04, "What a lookup sees"): an element with no box of its own, whose content its
     * overlay shows. It is part of the page, and visible, while its overlay is open: its {@code opened}
     * property, as TestBench's DialogElement and NotificationElement read it. Closed ones (the app's or the dev
     * tools') are not part of the page. Another overlay component opts in by registering one.
     */
    static class OverlayHost implements Support {
        @Override
        public BrowserQueries.Inclusion inclusion() {
            return BrowserQueries.Inclusion.OPENED;
        }

        @Override
        public String overlayHostTag(Class<? extends Component> registered) {
            com.vaadin.flow.component.Tag tag = registered.getAnnotation(com.vaadin.flow.component.Tag.class);
            return tag == null ? null : tag.value();
        }

        @Override
        public Optional<Boolean> visible(WebElement element, SeleniumSession session) {
            return Optional.of(opened(element, session));
        }

        @Override
        public Optional<Boolean> booleanProperty(WebElement element, String name, SeleniumSession session) {
            return "opened".equals(name) ? Optional.of(opened(element, session)) : Optional.empty();
        }

        static boolean opened(WebElement element, SeleniumSession session) {
            return Boolean.TRUE.equals(session.testBench(element).getPropertyBoolean("opened"));
        }

        /** A login form, which is no overlay host. */
        static boolean isForm(WebElement element) {
            return "vaadin-login-form".equalsIgnoreCase(SeleniumSession.stale(element::getTagName));
        }
    }

    static final Support DEFAULT = new Support() {};
    private static final Map<Class<? extends Component>, Support> REGISTRY = new LinkedHashMap<>();

    /**
     * A script function that clicks a checkbox's or radio button's input as a user does (#1178): focus, as the press
     * moves it, then a {@code click} with a single click's {@code detail}, bubbling, which toggles the input and ends
     * with {@code change}. {@code HTMLElement.click()} would send a {@code detail} of 0 and leave focus where it was.
     * A disabled input hears no click, as in a browser: the function returns {@code 'disabled'} then.
     */
    static final String CLICK_INPUT = "(t => { const i = t.querySelector(':scope > [slot=\"input\"]');"
            + " if (i.disabled) { return 'disabled'; } i.focus(); i.dispatchEvent(new MouseEvent('click',"
            + " { bubbles: true, cancelable: true, composed: true, detail: 1 })); return 'clicked'; })";

    static {
        register(TextField.class, new Support() {
            @Override
            public boolean setValue(WebElement element, Object value, SeleniumSession session) {
                session.testBench(element).wrap(TextFieldElement.class).setValue(value == null ? "" : value.toString());
                return true;
            }
        });
        register(NumberField.class, new Support() {
            @Override
            public boolean setValue(WebElement element, Object value, SeleniumSession session) {
                String text = value == null ? ""
                        : new BigDecimal(value.toString()).stripTrailingZeros().toPlainString();
                session.testBench(element).wrap(NumberFieldElement.class).setValue(text);
                return true;
            }
        });
        register(DatePicker.class, new Support() {
            @Override
            public boolean setValue(WebElement element, Object value, SeleniumSession session) {
                DatePickerElement picker = session.testBench(element).wrap(DatePickerElement.class);
                if (value instanceof String text) { // UnifiedDatePicker.typeText: as it is, unparsed
                    picker.setInputValue(text); // replaces the input's text, then Enter
                    return true;
                }
                // as TestBench's setDate(..) and clear(), the value property, then the change a user's pick ends
                // with, which an enclosing CustomField takes its value from (#693); one script, as setDate's
                picker.getCommandExecutor().executeScript("arguments[0].value = arguments[1];"
                        + " arguments[0].dispatchEvent(new Event('change', { bubbles: true, composed: true }));",
                        picker, value == null ? "" : value.toString());
                return true;
            }
        });
        register(Checkbox.class, new Support() {
            @Override
            public boolean setValue(WebElement element, Object value, SeleniumSession session) {
                // a user checks a checkbox with a click (#1178), which its own and its ancestors' click listeners
                // hear, and which toggles it and ends with change: dispatched on its input, with a click's detail,
                // in one script. Not TestBench's setChecked, which sets the property and fires no click. Not a
                // WebDriver click, which lands in the middle of a checkbox wider than its box and label (#328).
                session.js("if (arguments[0].checked !== arguments[1]) { " + CLICK_INPUT + "(arguments[0]); }",
                        element, Boolean.TRUE.equals(value));
                return true;
            }
        });
    }

    static {
        register(Notification.class, new OverlayHost() {
            /**
             * The card the notification shows its content in. Not NotificationElement.getContext(), which waits
             * for the card to show its content, polling every 500 ms.
             */
            @Override
            public String contentProperty() {
                return "_card";
            }

            /**
             * The card's DOM text, as the Playwright adapter reads it: not NotificationElement.getText(), the
             * visible text, which is empty while the card's open animation runs, and which TestBench waits for
             * in 500 ms polls (#447). getVisibleText() still reads what is shown.
             */
            @Override
            public Optional<String> text(WebElement element, SeleniumSession session) {
                return Optional.of((String) session.js("const card = arguments[0]._card;"
                        + " return card ? (" + com.vaadin.testing.unified.internal.BrowserQueries.TEXT + ")(card) : '';",
                        element));
            }
        });
        register(Dialog.class, new OverlayHost());
        register(ConfirmDialog.class, new OverlayHost() {
            @Override
            public Optional<Object> unwrap(Class<?> type, WebElement element, SeleniumSession session) {
                return type == com.vaadin.testing.unified.spi.ConfirmDialogAccess.class
                        ? Optional.of(new SeleniumCoreSetAccess.ConfirmDialogAccessImpl(session, element))
                        : Optional.empty();
            }
        });
    }

    /**
     * UnifiedLogin's lookup, over a LoginOverlay and a LoginForm: an overlay is an overlay host, part of the page
     * and visible while it is open; a form is found and seen as any other component.
     */
    static {
        register(com.vaadin.flow.component.login.AbstractLogin.class, new OverlayHost() {
            @Override
            public BrowserQueries.Inclusion inclusion() {
                return BrowserQueries.Inclusion.FORM_OR_OPENED;
            }

            /** The overlay: a form is no overlay host. */
            @Override
            public String overlayHostTag(Class<? extends Component> registered) {
                return "vaadin-login-overlay";
            }

            @Override
            public Optional<Boolean> visible(WebElement element, SeleniumSession session) {
                return isForm(element) ? Optional.empty() : Optional.of(opened(element, session));
            }

            @Override
            public Optional<Boolean> booleanProperty(WebElement element, String name, SeleniumSession session) {
                return isForm(element) ? Optional.empty() : super.booleanProperty(element, name, session);
            }

            @Override
            public Optional<Object> unwrap(Class<?> type, WebElement element, SeleniumSession session) {
                return type == com.vaadin.testing.unified.spi.LoginAccess.class
                        ? Optional.of(new SeleniumCoreSetAccess.LoginAccessImpl(session, element))
                        : Optional.empty();
            }
        });
    }

    static {
        register(com.vaadin.flow.component.textfield.TextArea.class, new Support() {
            @Override
            public boolean setValue(WebElement element, Object value, SeleniumSession session) {
                session.testBench(element).wrap(com.vaadin.flow.component.textfield.testbench.TextAreaElement.class)
                        .setValue(value == null ? "" : value.toString());
                return true;
            }
        });
        register(com.vaadin.flow.component.textfield.EmailField.class, new Support() {
            @Override
            public boolean setValue(WebElement element, Object value, SeleniumSession session) {
                session.testBench(element).wrap(com.vaadin.flow.component.textfield.testbench.EmailFieldElement.class)
                        .setValue(value == null ? "" : value.toString());
                return true;
            }
        });
        register(com.vaadin.flow.component.textfield.PasswordField.class, new Support() {
            @Override
            public boolean setValue(WebElement element, Object value, SeleniumSession session) {
                session.testBench(element).wrap(com.vaadin.flow.component.textfield.testbench.PasswordFieldElement.class)
                        .setValue(value == null ? "" : value.toString());
                return true;
            }
        });
        register(com.vaadin.flow.component.textfield.IntegerField.class, new Support() {
            @Override
            public boolean setValue(WebElement element, Object value, SeleniumSession session) {
                session.testBench(element).wrap(com.vaadin.flow.component.textfield.testbench.IntegerFieldElement.class)
                        .setValue(com.vaadin.testing.unified.internal.BrowserQueries.typedText(value));
                return true;
            }
        });
        register(com.vaadin.flow.component.textfield.BigDecimalField.class, new Support() {
            @Override
            public boolean setValue(WebElement element, Object value, SeleniumSession session) {
                session.testBench(element).wrap(com.vaadin.flow.component.textfield.testbench.BigDecimalFieldElement.class)
                        .setValue(com.vaadin.testing.unified.internal.BrowserQueries.typedText(value));
                return true;
            }
        });
        register(com.vaadin.flow.component.datetimepicker.DateTimePicker.class, new Support() {
            @Override
            public Optional<Object> unwrap(Class<?> type, WebElement element, SeleniumSession session) {
                return type == com.vaadin.testing.unified.spi.DateTimePickerAccess.class
                        ? Optional.of(new SeleniumCoreSetAccess.DateTimePickerAccessImpl(session, element))
                        : Optional.empty();
            }

            @Override
            public boolean setValue(WebElement element, Object value, SeleniumSession session) {
                session.testBench(element)
                        .wrap(com.vaadin.flow.component.datetimepicker.testbench.DateTimePickerElement.class)
                        .setDateTime((java.time.LocalDateTime) value);
                return true;
            }
        });
        register(com.vaadin.flow.component.tabs.Tabs.class, access(TabSheetAccess.class,
                (element, session) -> SeleniumTabSheetAccess.tabs(session, element)));
        register(com.vaadin.flow.component.details.Details.class, access(com.vaadin.testing.unified.spi.DetailsAccess.class,
                (element, session) -> new SeleniumCoreSetAccess.DetailsAccessImpl(session, element)));
        register(com.vaadin.flow.component.applayout.AppLayout.class, access(com.vaadin.testing.unified.spi.AppLayoutAccess.class,
                (element, session) -> new SeleniumAppLayout.Access(session, element)));
        register(com.vaadin.flow.component.menubar.MenuBar.class, access(com.vaadin.testing.unified.spi.MenuBarAccess.class,
                (element, session) -> new SeleniumCoreSetAccess.MenuBarAccessImpl(session, element)));
        register(com.vaadin.flow.component.sidenav.SideNav.class, access(com.vaadin.testing.unified.spi.SideNavAccess.class,
                (element, session) -> new SeleniumSideNav.NavAccess(session, element)));
        register(com.vaadin.flow.component.sidenav.SideNavItem.class, access(com.vaadin.testing.unified.spi.SideNavItemAccess.class,
                (element, session) -> new SeleniumSideNav.ItemAccess(session, element)));
        register(com.vaadin.flow.component.upload.Upload.class, access(com.vaadin.testing.unified.spi.UploadAccess.class,
                (element, session) -> new SeleniumCoreSetAccess.UploadAccessImpl(session, element)));
        register(com.vaadin.flow.component.messages.MessageInput.class, access(com.vaadin.testing.unified.spi.MessageInputAccess.class,
                (element, session) -> new SeleniumCoreSetAccess.MessageInputAccessImpl(session, element)));
        register(com.vaadin.flow.component.messages.MessageList.class, access(com.vaadin.testing.unified.spi.MessageListAccess.class,
                (element, session) -> new SeleniumCoreSetAccess.MessageListAccessImpl(session, element)));
    }

    static {
        register(Grid.class, access(GridAccess.class, (element, session) -> new SeleniumGridAccess(session, element)));
        register(ComboBox.class, access(SelectionAccess.class,
                (element, session) -> new SeleniumSelectionAccess(session, element, SeleniumSelectionAccess.Kind.COMBO_BOX)));
        register(MultiSelectComboBox.class, access(SelectionAccess.class, (element, session) ->
                new SeleniumSelectionAccess(session, element, SeleniumSelectionAccess.Kind.MULTI_SELECT_COMBO_BOX)));
        register(RadioButtonGroup.class, access(SelectionAccess.class, (element, session) ->
                new SeleniumSelectionAccess(session, element, SeleniumSelectionAccess.Kind.RADIO_BUTTON_GROUP)));
        register(com.vaadin.flow.component.select.Select.class, access(SelectionAccess.class,
                (element, session) -> new SeleniumSelectAccess(session, element)));
        register(TabSheet.class, access(TabSheetAccess.class,
                (element, session) -> SeleniumTabSheetAccess.tabSheet(session, element)));
    }

    private static Support access(Class<?> accessType,
            java.util.function.BiFunction<WebElement, SeleniumSession, Object> factory) {
        return new Support() {
            @Override
            public Optional<Object> unwrap(Class<?> type, WebElement element, SeleniumSession session) {
                return type == accessType ? Optional.of(factory.apply(element, session)) : Optional.empty();
            }
        };
    }

    static void register(Class<? extends Component> type, Support support) {
        REGISTRY.put(type, support);
    }

    /**
     * The tags of the registered overlay hosts: a lookup doesn't match what is inside a closed one (spec 04, "What
     * a lookup sees"; #706).
     */
    static java.util.Set<String> overlayHostTags() {
        java.util.Set<String> tags = new java.util.LinkedHashSet<>();
        REGISTRY.forEach((type, support) -> {
            String tag = support.overlayHostTag(type);
            if (tag != null) {
                tags.add(tag);
            }
        });
        return tags;
    }

    /** The support for the most specific registered supertype of {@code type}, or the generic default. */
    static Support of(Class<?> type) {
        Support found = DEFAULT;
        Class<?> best = null;
        for (Map.Entry<Class<? extends Component>, Support> e : REGISTRY.entrySet()) {
            if (e.getKey().isAssignableFrom(type) && (best == null || best.isAssignableFrom(e.getKey()))) {
                best = e.getKey();
                found = e.getValue();
            }
        }
        return found;
    }
}
