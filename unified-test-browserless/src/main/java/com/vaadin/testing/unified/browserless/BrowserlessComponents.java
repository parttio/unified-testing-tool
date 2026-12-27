package com.vaadin.testing.unified.browserless;

import com.vaadin.browserless.BrowserlessUIContext;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.browserless.ComponentTester;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.testing.unified.spi.TabSheetAccess;
import com.vaadin.testing.unified.spi.SelectionAccess;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.testing.unified.spi.GridAccess;
import com.vaadin.flow.component.notification.Notification;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The Browserless adapter's Core Set registrations: how each component type is read and found when the
 * generic Unified Element behaviour is not enough. Adding a Core Set component means one entry here.
 */
final class BrowserlessComponents {
    private BrowserlessComponents() {}

    /** How the Browserless adapter handles one component type. Every method has a generic default. */
    interface Support {
        /** Visible text, when it is not the element's text (e.g. rendered content). */
        default Optional<String> text(Component component, BrowserlessUIContext window) {
            return Optional.empty();
        }

        /** A boolean property computed from the component instead of the element. */
        default Optional<Boolean> booleanProperty(Component component, String name) {
            return Optional.empty();
        }

        /** Visibility, when it is not the component tree's visibility. */
        default Optional<Boolean> visible(Component component) {
            return Optional.empty();
        }

        /** Sets the value as a user would, when the tester has no {@code setValue}; false = not handled. */
        default boolean setValue(Component component, Object value, BrowserlessUIContext window) {
            return false;
        }

        /** Handles a key press on the component; false if this component has no key handling. */
        default boolean pressKey(Component component, String key, BrowserlessUIContext window) {
            return false;
        }

        /** A component-specific access object for the core (e.g. GridAccess), reached through unwrap. */
        default Optional<Object> unwrap(Class<?> type, Component component, BrowserlessSession session) {
            return Optional.empty();
        }

        /** Clicks the component as a user does, when its tester or a DOM click can't; false = not handled. */
        default boolean click(Component component, BrowserlessSession session) {
            return false;
        }

        /** Whether a found component counts as a match at all (e.g. only open dialogs). */
        default boolean include(Component component) {
            return true;
        }
    }

    /**
     * An overlay host (spec 04, "What a lookup sees"): a component whose content its overlay shows. It is part
     * of the page, and visible, while its overlay is open, as in a browser adapter: its {@code opened}
     * property, which Dialog, ConfirmDialog and Notification keep in sync with the browser. A closed one is not
     * part of the page. Another overlay component opts in by registering one.
     */
    static class OverlayHost implements Support {
        @Override
        public boolean include(Component component) {
            return opened(component);
        }

        @Override
        public Optional<Boolean> visible(Component component) {
            return Optional.of(opened(component));
        }

        @Override
        public Optional<Boolean> booleanProperty(Component component, String name) {
            return "opened".equals(name) ? Optional.of(opened(component)) : Optional.empty();
        }

        static boolean opened(Component component) {
            return component.getElement().getProperty("opened", false);
        }
    }

    private static final Support DEFAULT = new Support() {};
    private static final Map<Class<? extends Component>, Support> REGISTRY = new LinkedHashMap<>();

    static {
        register(Notification.class, new OverlayHost() {
            @Override
            public Optional<String> text(Component component, BrowserlessUIContext window) {
                // a text-only notification keeps its text in a property, read through the tester; one built from
                // components has none (#690): its components are child elements, read as any element's text
                ComponentTester<?> tester = window.test(component);
                try {
                    return Optional.ofNullable((String) tester.getClass().getMethod("getText").invoke(tester));
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException("NotificationTester.getText() not available", e);
                }
            }
        });
    }

    /** A LoginOverlay or a LoginForm: signs in through {@link BrowserlessCoreSetAccess.LoginAccessImpl}. */
    private static Optional<Object> loginAccess(Class<?> type, Component component, BrowserlessSession session) {
        return type == com.vaadin.testing.unified.spi.LoginAccess.class
                ? Optional.of(new BrowserlessCoreSetAccess.LoginAccessImpl(session,
                        (com.vaadin.flow.component.login.AbstractLogin) component))
                : Optional.empty();
    }

    static {
        // UnifiedLogin's lookup, over both: an overlay counts while it is open, a form always
        register(com.vaadin.flow.component.login.AbstractLogin.class, new Support() {
            @Override
            public boolean include(Component component) {
                return !(component instanceof com.vaadin.flow.component.login.LoginOverlay) || OverlayHost.opened(component);
            }

            @Override
            public Optional<Object> unwrap(Class<?> type, Component component, BrowserlessSession session) {
                return loginAccess(type, component, session);
            }
        });
        register(com.vaadin.flow.component.login.LoginOverlay.class, new OverlayHost() {
            @Override
            public Optional<Object> unwrap(Class<?> type, Component component, BrowserlessSession session) {
                return loginAccess(type, component, session);
            }
        });
    }

    static {
        register(ConfirmDialog.class, new OverlayHost() {
            @Override
            public Optional<Object> unwrap(Class<?> type, Component component, BrowserlessSession session) {
                return type == com.vaadin.testing.unified.spi.ConfirmDialogAccess.class
                        ? Optional.of(new BrowserlessCoreSetAccess.ConfirmDialogAccessImpl(session, (ConfirmDialog) component))
                        : Optional.empty();
            }

            /** Escape cancels, as the web component does: the cancel event, then the dialog closes. */
            @Override
            public boolean pressKey(Component component, String key, BrowserlessUIContext window) {
                if (!"Escape".equals(key)) {
                    return false;
                }
                BrowserlessCoreSetAccess.ConfirmDialogAccessImpl.escape((ConfirmDialog) component);
                return true;
            }
        });
        register(BrowserlessConfirmDialogButtons.BuiltInButton.class, BrowserlessConfirmDialogButtons.SUPPORT);
        register(Dialog.class, new OverlayHost() {
            @Override
            public boolean pressKey(Component component, String key, BrowserlessUIContext window) {
                if (!"Escape".equals(key)) {
                    return false;
                }
                invoke(window.test(component), "pressEscape");
                return true;
            }
        });
    }

    static {
        // a value the user enters arrives as the field's client update, setModelValue(.., true) included (#689)
        Support typed = new Support() {
            @Override
            public boolean setValue(Component component, Object value, BrowserlessUIContext window) {
                if (!(value instanceof String text)) {
                    return false;
                }
                BrowserlessClientValues.typeText(component, text, window);
                return true;
            }
        };
        register(com.vaadin.flow.component.textfield.TextField.class, typed);
        register(com.vaadin.flow.component.textfield.TextArea.class, typed);
        register(com.vaadin.flow.component.textfield.EmailField.class, typed);
        register(com.vaadin.flow.component.textfield.PasswordField.class, typed);
        register(com.vaadin.flow.component.textfield.AbstractNumberField.class, new Support() {
            @Override
            public boolean setValue(Component component, Object value, BrowserlessUIContext window) {
                if (value != null && !(value instanceof Number)) {
                    return false;
                }
                BrowserlessClientValues.enterNumber(component, (Number) value, window);
                return true;
            }
        });
    }

    static {
        register(Checkbox.class, new Support() {
            @Override
            public boolean setValue(Component component, Object value, BrowserlessUIContext window) {
                // a user checks a checkbox with a click, which bubbles (#1178); one in that state already: no click
                if (((Checkbox) component).getValue() != Boolean.TRUE.equals(value)) {
                    BrowserlessClientValues.clickToggle(component, window);
                }
                return true;
            }
        });
    }

    static {
        Support selection = new Support() {
            @Override
            public Optional<Object> unwrap(Class<?> type, Component component, BrowserlessSession session) {
                return type == SelectionAccess.class
                        ? Optional.of(new BrowserlessSelectionAccess(session, component))
                        : Optional.empty();
            }
        };
        register(ComboBox.class, selection);
        register(MultiSelectComboBox.class, selection);
        register(RadioButtonGroup.class, selection);
        register(com.vaadin.flow.component.select.Select.class, new Support() {
            @Override
            public Optional<Object> unwrap(Class<?> type, Component component, BrowserlessSession session) {
                return type == SelectionAccess.class
                        ? Optional.of(new BrowserlessSelectAccess(session,
                                (com.vaadin.flow.component.select.Select<?>) component))
                        : Optional.empty();
            }
        });
    }

    static {
        register(TabSheet.class, new Support() {
            @Override
            public Optional<Object> unwrap(Class<?> type, Component component, BrowserlessSession session) {
                return type == TabSheetAccess.class
                        ? Optional.of(new BrowserlessTabSheetAccess(session, (TabSheet) component))
                        : Optional.empty();
            }
        });
    }

    static {
        register(com.vaadin.flow.component.tabs.Tabs.class, access(TabSheetAccess.class, (session, c) ->
                new BrowserlessCoreSetAccess.TabsAccess(session, (com.vaadin.flow.component.tabs.Tabs) c)));
        register(com.vaadin.flow.component.details.Details.class, access(com.vaadin.testing.unified.spi.DetailsAccess.class,
                (session, c) -> new BrowserlessCoreSetAccess.DetailsAccessImpl(session,
                        (com.vaadin.flow.component.details.Details) c)));
        // an accordion's panel: open as its accordion says, as a browser shows it (#838)
        register(com.vaadin.flow.component.accordion.AccordionPanel.class, new Support() {
            @Override
            public Optional<Boolean> booleanProperty(Component component, String name) {
                return "opened".equals(name) ? Optional.of(BrowserlessCoreSetAccess.AccordionPanelAccessImpl.isOpen(
                        (com.vaadin.flow.component.accordion.AccordionPanel) component)) : Optional.empty();
            }

            @Override
            public Optional<Object> unwrap(Class<?> type, Component component, BrowserlessSession session) {
                return type == com.vaadin.testing.unified.spi.DetailsAccess.class
                        ? Optional.of(new BrowserlessCoreSetAccess.AccordionPanelAccessImpl(session,
                                (com.vaadin.flow.component.accordion.AccordionPanel) component))
                        : Optional.empty();
            }
        });
        register(com.vaadin.flow.component.applayout.AppLayout.class, access(com.vaadin.testing.unified.spi.AppLayoutAccess.class,
                (session, c) -> new BrowserlessAppLayout.Access(session, (com.vaadin.flow.component.applayout.AppLayout) c)));
        register(com.vaadin.flow.component.menubar.MenuBar.class, access(com.vaadin.testing.unified.spi.MenuBarAccess.class,
                (session, c) -> new BrowserlessCoreSetAccess.MenuBarAccessImpl(session,
                        (com.vaadin.flow.component.menubar.MenuBar) c)));
        register(com.vaadin.flow.component.datetimepicker.DateTimePicker.class, new Support() {
            @Override
            public Optional<Object> unwrap(Class<?> type, Component component, BrowserlessSession session) {
                return type == com.vaadin.testing.unified.spi.DateTimePickerAccess.class
                        ? Optional.of(new BrowserlessCoreSetAccess.DateTimePickerAccessImpl(session,
                                (com.vaadin.flow.component.datetimepicker.DateTimePicker) component))
                        : Optional.empty();
            }

            /** Both halves and the field, as a user entering the value does. */
            @Override
            public boolean setValue(Component component, Object value, BrowserlessUIContext window) {
                BrowserlessCoreSetAccess.DateTimePickerAccessImpl.setValueAsUser(window,
                        (com.vaadin.flow.component.datetimepicker.DateTimePicker) component,
                        (java.time.LocalDateTime) value);
                return true;
            }
        });
        register(com.vaadin.flow.component.upload.Upload.class, access(com.vaadin.testing.unified.spi.UploadAccess.class,
                (session, c) -> new BrowserlessCoreSetAccess.UploadAccessImpl(session,
                        (com.vaadin.flow.component.upload.Upload) c)));
        register(com.vaadin.flow.component.messages.MessageInput.class, access(com.vaadin.testing.unified.spi.MessageInputAccess.class,
                (session, c) -> new BrowserlessCoreSetAccess.MessageInputAccessImpl(session,
                        (com.vaadin.flow.component.messages.MessageInput) c)));
        register(com.vaadin.flow.component.messages.MessageList.class, access(com.vaadin.testing.unified.spi.MessageListAccess.class,
                (session, c) -> new BrowserlessCoreSetAccess.MessageListAccessImpl(
                        (com.vaadin.flow.component.messages.MessageList) c)));
        register(com.vaadin.flow.component.datepicker.DatePicker.class, new Support() {
            /**
             * A LocalDate or null (UnifiedDatePicker.setValue, clear), or a String: text typed as it is
             * (UnifiedDatePicker.typeText), ISO dates parsed. A date reaches the picker as the client's update
             * of its ISO value (#689).
             */
            @Override
            public boolean setValue(Component component, Object value, BrowserlessUIContext window) {
                java.time.LocalDate date;
                if (value == null || value instanceof java.time.LocalDate) {
                    date = (java.time.LocalDate) value;
                } else if (value instanceof String text) {
                    try {
                        date = text.isBlank() ? null : java.time.LocalDate.parse(text.strip());
                    } catch (java.time.format.DateTimeParseException e) {
                        // not a date: what a browser does with text it can't parse, it reports an unparsable change
                        component.getElement().setProperty("_inputElementValue", text);
                        BrowserlessInternals.fireDomEvent(component, "unparsable-change");
                        return true;
                    }
                } else {
                    return false;
                }
                BrowserlessClientValues.enterDate(component, date, window);
                return true;
            }
        });
        // a link: navigates as a user's click does, or says why Browserless can't (BrowserlessLinks)
        Support link = access(com.vaadin.testing.unified.spi.LinkAccess.class, BrowserlessLinks::new);
        register(com.vaadin.flow.router.RouterLink.class, link);
        register(com.vaadin.flow.component.html.Anchor.class, link);
        // SideNav (#658): an item is hidden in a collapsed item, and follows its path as a link does
        register(com.vaadin.flow.component.sidenav.SideNav.class, access(com.vaadin.testing.unified.spi.SideNavAccess.class,
                (session, c) -> new BrowserlessSideNav.NavAccess((com.vaadin.flow.component.sidenav.SideNav) c)));
        register(com.vaadin.flow.component.sidenav.SideNavItem.class, new Support() {
            @Override
            public Optional<Boolean> visible(Component component) {
                return BrowserlessSideNav.hiddenByParent(component) ? Optional.of(false) : Optional.empty();
            }

            @Override
            public boolean click(Component component, BrowserlessSession session) {
                return BrowserlessSideNav.clickToToggle((com.vaadin.flow.component.sidenav.SideNavItem) component,
                        session);
            }

            @Override
            public Optional<Object> unwrap(Class<?> type, Component component, BrowserlessSession session) {
                var item = (com.vaadin.flow.component.sidenav.SideNavItem) component;
                if (type == com.vaadin.testing.unified.spi.SideNavItemAccess.class) {
                    return Optional.of(new BrowserlessSideNav.ItemAccess(session, item));
                }
                return type == com.vaadin.testing.unified.spi.LinkAccess.class
                        ? Optional.of(new BrowserlessLinks(session, item)) : Optional.empty();
            }
        });
        // a DrawerToggle opens or closes the drawer of the AppLayout it is in, as in a browser (#1140)
        register(DrawerToggle.class, BrowserlessAppLayout.TOGGLE);
        register(Grid.class, new Support() {
            @Override
            public Optional<Object> unwrap(Class<?> type, Component component, BrowserlessSession session) {
                return type == GridAccess.class
                        ? Optional.of(new BrowserlessGridAccess(session, (Grid<?>) component))
                        : Optional.empty();
            }
        });
    }

    /** A support whose only job is giving the core an access object of this type. */
    private static Support access(Class<?> accessType,
            java.util.function.BiFunction<BrowserlessSession, Component, Object> factory) {
        return new Support() {
            @Override
            public Optional<Object> unwrap(Class<?> type, Component component, BrowserlessSession session) {
                return type == accessType ? Optional.of(factory.apply(session, component)) : Optional.empty();
            }
        };
    }

    static Object invoke(Object target, String method) {
        try {
            return target.getClass().getMethod(method).invoke(target);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw e.getCause() instanceof RuntimeException r ? r : new IllegalStateException(e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(target.getClass().getSimpleName() + "." + method + "() not available", e);
        }
    }

    static void register(Class<? extends Component> type, Support support) {
        REGISTRY.put(type, support);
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
