package com.vaadin.testing.unified.playwright;

import com.microsoft.playwright.Locator;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.testing.unified.spi.TabSheetAccess;
import com.vaadin.testing.unified.spi.SelectionAccess;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.testing.unified.spi.GridAccess;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import com.vaadin.testing.unified.internal.BrowserQueries;
import java.util.Optional;
import org.vaadin.addons.dramafinder.element.ButtonElement;
import org.vaadin.addons.dramafinder.element.CheckboxElement;
import org.vaadin.addons.dramafinder.element.ComboBoxElement;
import org.vaadin.addons.dramafinder.element.MultiSelectComboBoxElement;
import org.vaadin.addons.dramafinder.element.RadioButtonGroupElement;
import org.vaadin.addons.dramafinder.element.TabSheetElement;
import org.vaadin.addons.dramafinder.element.DatePickerElement;
import org.vaadin.addons.dramafinder.element.DialogElement;
import org.vaadin.addons.dramafinder.element.GridElement;
import org.vaadin.addons.dramafinder.element.NotificationElement;
import org.vaadin.addons.dramafinder.element.NumberFieldElement;
import org.vaadin.addons.dramafinder.element.TextFieldElement;
import org.vaadin.addons.dramafinder.element.VaadinElement;

/**
 * The Playwright adapter's Core Set registrations: which Dramafinder element finds a component, which tag
 * stands for it on the page, and how it is read when the generic Unified Element behaviour is not enough.
 * Adding a Core Set component means one entry here.
 */
final class PlaywrightComponents {
    private PlaywrightComponents() {}

    /** How the Playwright adapter handles one component type. Every method has a generic default. */
    interface Support {
        /** Dramafinder element whose query builder finds this component; null = plain locators on the tag. */
        default Class<? extends VaadinElement> dramafinderElement() {
            return null;
        }

        /**
         * Which found elements count as matches at all (e.g. only open dialogs): what {@link #include} checks, and
         * the batched view's script checks in the page (#872).
         */
        default BrowserQueries.Inclusion inclusion() {
            return BrowserQueries.Inclusion.ALL;
        }

        /** Whether a found element counts as a match at all, as {@link #inclusion()} says. */
        default boolean include(Locator locator) {
            return switch (inclusion()) {
                case ALL -> true;
                case OPENED -> OverlayHost.opened(locator);
                case FORM_OR_OPENED -> OverlayHost.isForm(locator) || OverlayHost.opened(locator);
            };
        }

        /** Visible text, when it is not the element's own text. */
        default Optional<String> text(Locator locator) {
            return Optional.empty();
        }

        /** Visibility, when it is not the element's own (e.g. an overlay). */
        default Optional<Boolean> visible(Locator locator) {
            return Optional.empty();
        }

        /** Sets the value as a user would, when typing its text is not enough; false = not handled. */
        default boolean setValue(Locator locator, Object value) {
            return false;
        }

        /** A component-specific access object for the core (e.g. GridAccess), reached through unwrap. */
        default Optional<Object> unwrap(Class<?> type, Locator locator, PlaywrightSession session) {
            return Optional.empty();
        }

        /** A boolean property computed in another way than reading the DOM property. */
        default Optional<Boolean> booleanProperty(Locator locator, String name) {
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
     * overlay shows, so Playwright's own visibility check never sees it. It is part of the page, and visible,
     * while its overlay is open: its {@code opened} property, as Dramafinder's DialogElement.isOpen() reads it.
     * Closed ones (the app's or the dev tools') are not part of the page. Another overlay component opts in by
     * registering one.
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
        public Optional<Boolean> visible(Locator locator) {
            return Optional.of(opened(locator));
        }

        @Override
        public Optional<Boolean> booleanProperty(Locator locator, String name) {
            return "opened".equals(name) ? Optional.of(opened(locator)) : Optional.empty();
        }

        /**
         * Without waiting: an overlay that closed and left the page since the lookup counts as closed, where
         * {@code locator.evaluate(..)} would wait Playwright's whole timeout for it to come back (#687).
         */
        static boolean opened(Locator locator) {
            return Boolean.TRUE.equals(locator.evaluateAll("els => els.length > 0 && els[0].opened === true"));
        }

        /** A login form, which is no overlay host; without waiting, as {@link #opened}: one that has gone is none. */
        static boolean isForm(Locator locator) {
            return Boolean.TRUE.equals(
                    locator.evaluateAll("els => els.length > 0 && els[0].localName === 'vaadin-login-form'"));
        }
    }

    static final Support DEFAULT = new Support() {};
    private static final Map<Class<? extends Component>, Support> REGISTRY = new LinkedHashMap<>();

    static {
        register(TextField.class, dramafinder(TextFieldElement.class));
        register(Button.class, dramafinder(ButtonElement.class));
        register(NumberField.class, dramafinder(NumberFieldElement.class));
        register(DatePicker.class, new Support() {
            @Override
            public Class<? extends VaadinElement> dramafinderElement() {
                return DatePickerElement.class;
            }

            @Override
            public boolean setValue(Locator locator, Object value) {
                DatePickerElement picker = new DatePickerElement(locator);
                if (value instanceof String text) { // UnifiedDatePicker.typeText: typed as it is, then Enter
                    picker.setValue(text);
                    return true;
                }
                if (value == null) {
                    picker.clear(); // empties the input and presses Enter, as a user does
                } else {
                    // as Dramafinder's setValue(LocalDate), the value property, then the change a user's pick ends
                    // with, which an enclosing CustomField takes its value from (#693); one call, as before
                    locator.evaluate("(el, v) => { el.value = v; el.dispatchEvent(new Event('change', { bubbles: true }));"
                            + " }", ((LocalDate) value).format(DateTimeFormatter.ISO_LOCAL_DATE));
                }
                return true;
            }
        });
        register(Checkbox.class, new Support() {
            @Override
            public Class<? extends VaadinElement> dramafinderElement() {
                return CheckboxElement.class;
            }

            @Override
            public boolean setValue(Locator locator, Object value) {
                new CheckboxElement(locator).setChecked(Boolean.TRUE.equals(value));
                return true;
            }
        });
        register(Notification.class, new Support() {
            /** Dramafinder's query finds the open notification cards, what the user sees. */
            @Override
            public Class<? extends VaadinElement> dramafinderElement() {
                return NotificationElement.class;
            }

            @Override
            public Optional<Boolean> booleanProperty(Locator locator, String name) {
                return "opened".equals(name) ? Optional.of(new NotificationElement(locator).isOpen()) : Optional.empty();
            }

            /** Found by its cards, but its own element is an overlay host as the others are. */
            @Override
            public String overlayHostTag(Class<? extends Component> registered) {
                return "vaadin-notification";
            }
        });
    }

    static {
        register(Dialog.class, new OverlayHost() {
            @Override
            public Class<? extends VaadinElement> dramafinderElement() {
                return DialogElement.class;
            }
        });
        register(ConfirmDialog.class, new OverlayHost() {
            @Override
            public Optional<Object> unwrap(Class<?> type, Locator locator, PlaywrightSession session) {
                return type == com.vaadin.testing.unified.spi.ConfirmDialogAccess.class
                        ? Optional.of(new PlaywrightCoreSetAccess.ConfirmDialogAccessImpl(session, locator))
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
            public Optional<Boolean> visible(Locator locator) {
                return isForm(locator) ? Optional.empty() : Optional.of(opened(locator));
            }

            @Override
            public Optional<Boolean> booleanProperty(Locator locator, String name) {
                return isForm(locator) ? Optional.empty() : super.booleanProperty(locator, name);
            }

            @Override
            public Optional<Object> unwrap(Class<?> type, Locator locator, PlaywrightSession session) {
                return type == com.vaadin.testing.unified.spi.LoginAccess.class
                        ? Optional.of(new PlaywrightCoreSetAccess.LoginAccessImpl(session, locator))
                        : Optional.empty();
            }
        });
    }

    static {
        register(ComboBox.class, selection(ComboBoxElement.class, PlaywrightSelectionAccess.Kind.COMBO_BOX));
        register(MultiSelectComboBox.class, selection(MultiSelectComboBoxElement.class,
                PlaywrightSelectionAccess.Kind.MULTI_SELECT_COMBO_BOX));
        register(RadioButtonGroup.class, selection(RadioButtonGroupElement.class,
                PlaywrightSelectionAccess.Kind.RADIO_BUTTON_GROUP));
        register(com.vaadin.flow.component.select.Select.class, new Support() {
            @Override
            public Class<? extends VaadinElement> dramafinderElement() {
                return org.vaadin.addons.dramafinder.element.SelectElement.class;
            }

            @Override
            public Optional<Object> unwrap(Class<?> type, Locator locator, PlaywrightSession session) {
                return type == SelectionAccess.class ? Optional.of(new PlaywrightSelectAccess(session, locator))
                        : Optional.empty();
            }
        });
    }

    private static Support selection(Class<? extends VaadinElement> element, PlaywrightSelectionAccess.Kind kind) {
        return new Support() {
            @Override
            public Class<? extends VaadinElement> dramafinderElement() {
                return element;
            }

            @Override
            public Optional<Object> unwrap(Class<?> type, Locator locator, PlaywrightSession session) {
                return type == SelectionAccess.class
                        ? Optional.of(new PlaywrightSelectionAccess(session, locator, kind))
                        : Optional.empty();
            }
        };
    }

    static {
        register(TabSheet.class, new Support() {
            @Override
            public Class<? extends VaadinElement> dramafinderElement() {
                return TabSheetElement.class;
            }

            @Override
            public Optional<Object> unwrap(Class<?> type, Locator locator, PlaywrightSession session) {
                return type == TabSheetAccess.class
                        ? Optional.of(new PlaywrightTabSheetAccess(session, locator))
                        : Optional.empty();
            }
        });
    }

    static {
        register(Grid.class, new Support() {
            @Override
            public Class<? extends VaadinElement> dramafinderElement() {
                return GridElement.class;
            }

            @Override
            public Optional<Object> unwrap(Class<?> type, Locator locator, PlaywrightSession session) {
                return type == GridAccess.class
                        ? Optional.of(new PlaywrightGridAccess(session, locator))
                        : Optional.empty();
            }
        });
    }

    static {
        register(com.vaadin.flow.component.textfield.TextArea.class,
                dramafinder(org.vaadin.addons.dramafinder.element.TextAreaElement.class));
        register(com.vaadin.flow.component.textfield.EmailField.class,
                dramafinder(org.vaadin.addons.dramafinder.element.EmailFieldElement.class));
        register(com.vaadin.flow.component.textfield.PasswordField.class,
                dramafinder(org.vaadin.addons.dramafinder.element.PasswordFieldElement.class));
        register(com.vaadin.flow.component.textfield.IntegerField.class,
                dramafinder(org.vaadin.addons.dramafinder.element.IntegerFieldElement.class));
        register(com.vaadin.flow.component.textfield.BigDecimalField.class,
                dramafinder(org.vaadin.addons.dramafinder.element.BigDecimalFieldElement.class));
        register(com.vaadin.flow.component.datetimepicker.DateTimePicker.class, new Support() {
            @Override
            public Optional<Object> unwrap(Class<?> type, Locator locator, PlaywrightSession session) {
                return type == com.vaadin.testing.unified.spi.DateTimePickerAccess.class
                        ? Optional.of(new PlaywrightCoreSetAccess.DateTimePickerAccessImpl(session, locator))
                        : Optional.empty();
            }

            @Override
            public Class<? extends VaadinElement> dramafinderElement() {
                return org.vaadin.addons.dramafinder.element.DateTimePickerElement.class;
            }

            @Override
            public boolean setValue(Locator locator, Object value) {
                org.vaadin.addons.dramafinder.element.DateTimePickerElement picker =
                        new org.vaadin.addons.dramafinder.element.DateTimePickerElement(locator);
                if (value == null) {
                    picker.clear(); // both halves
                } else {
                    picker.setValue((java.time.LocalDateTime) value);
                }
                return true;
            }
        });
        register(com.vaadin.flow.component.tabs.Tabs.class, access(TabSheetAccess.class,
                PlaywrightCoreSetAccess.TabsAccess::new));
        register(com.vaadin.flow.component.details.Details.class, access(com.vaadin.testing.unified.spi.DetailsAccess.class,
                PlaywrightCoreSetAccess.DetailsAccessImpl::new));
        register(com.vaadin.flow.component.accordion.AccordionPanel.class, access(
                com.vaadin.testing.unified.spi.DetailsAccess.class, PlaywrightCoreSetAccess.AccordionPanelAccessImpl::new));
        register(com.vaadin.flow.component.applayout.AppLayout.class, access(com.vaadin.testing.unified.spi.AppLayoutAccess.class,
                PlaywrightAppLayout.Access::new));
        register(com.vaadin.flow.component.menubar.MenuBar.class, access(com.vaadin.testing.unified.spi.MenuBarAccess.class,
                PlaywrightCoreSetAccess.MenuBarAccessImpl::new));
        register(com.vaadin.flow.component.sidenav.SideNav.class, access(com.vaadin.testing.unified.spi.SideNavAccess.class,
                PlaywrightSideNav.NavAccess::new));
        register(com.vaadin.flow.component.sidenav.SideNavItem.class, access(com.vaadin.testing.unified.spi.SideNavItemAccess.class,
                PlaywrightSideNav.ItemAccess::new));
        register(com.vaadin.flow.component.upload.Upload.class, access(com.vaadin.testing.unified.spi.UploadAccess.class,
                PlaywrightCoreSetAccess.UploadAccessImpl::new));
        register(com.vaadin.flow.component.messages.MessageInput.class, access(com.vaadin.testing.unified.spi.MessageInputAccess.class,
                PlaywrightCoreSetAccess.MessageInputAccessImpl::new));
        register(com.vaadin.flow.component.messages.MessageList.class, access(com.vaadin.testing.unified.spi.MessageListAccess.class,
                PlaywrightCoreSetAccess.MessageListAccessImpl::new));
    }

    /** A support on plain locators whose job is giving the core an access object of this type. */
    private static Support access(Class<?> accessType,
            java.util.function.BiFunction<PlaywrightSession, Locator, Object> factory) {
        return new Support() {
            @Override
            public Optional<Object> unwrap(Class<?> type, Locator locator, PlaywrightSession session) {
                return type == accessType ? Optional.of(factory.apply(session, locator)) : Optional.empty();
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

    static Support dramafinder(Class<? extends VaadinElement> element) {
        return new Support() {
            @Override
            public Class<? extends VaadinElement> dramafinderElement() {
                return element;
            }
        };
    }

    /** The support for the most specific registered supertype of {@code type}, or the generic default. */
    static Support of(Class<?> type) {
        Support found = DEFAULT;
        Class<?> best = null;
        for (Map.Entry<Class<? extends Component>, Support> e : REGISTRY.entrySet()) {
            if (e.getKey().isAssignableFrom(type) && sameTag(e.getKey(), type)
                    && (best == null || best.isAssignableFrom(e.getKey()))) {
                best = e.getKey();
                found = e.getValue();
            }
        }
        return found;
    }

    /**
     * Whether a subclass renders its superclass's element: {@code DrawerToggle} extends {@code Button} but is a
     * {@code <vaadin-drawer-toggle>}, which Button's support, and its Dramafinder element, would not find (#656).
     */
    private static boolean sameTag(Class<?> registered, Class<?> type) {
        com.vaadin.flow.component.Tag own = type.getAnnotation(com.vaadin.flow.component.Tag.class);
        com.vaadin.flow.component.Tag theirs = registered.getAnnotation(com.vaadin.flow.component.Tag.class);
        return own == null || theirs == null || own.value().equals(theirs.value());
    }
}
