package com.vaadin.testing.unified.browserless;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.testing.unified.spi.ConfirmDialogAccess.Role;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

/**
 * An open ConfirmDialog's own buttons on Browserless (#761). The web component makes its confirm, reject and cancel
 * buttons in the browser, so they are not Flow components; a browser finds them as buttons all the same. Here
 * each one the dialog shows is a {@link BuiltInButton}, outside the component tree, which lookups add after the
 * dialog's content and which a click presses as {@code UnifiedConfirmDialog.confirm()} does. A button the
 * application put in a role's slot ({@code setConfirmButton(..)}) is a real component, found as any other, so it
 * has no built-in button.
 */
final class BrowserlessConfirmDialogButtons {

    /** The same button for the same dialog and role on every lookup, so a found button stays the same element. */
    private final Map<ConfirmDialog, Map<Role, BuiltInButton>> buttons = new WeakHashMap<>();

    /** One of the web component's own buttons of an open ConfirmDialog, with the text the user sees on it. */
    static final class BuiltInButton extends Button {
        private final ConfirmDialog dialog;
        private final Role role;

        private BuiltInButton(ConfirmDialog dialog, Role role) {
            this.dialog = dialog;
            this.role = role;
        }

        ConfirmDialog dialog() {
            return dialog;
        }
    }

    /** The built-in buttons {@code dialog} shows while it is open, in the order of {@link Role}. */
    List<Component> of(ConfirmDialog dialog) {
        if (!BrowserlessComponents.OverlayHost.opened(dialog)) {
            return List.of();
        }
        Map<Role, BuiltInButton> own = buttons.computeIfAbsent(dialog, d -> new EnumMap<>(Role.class));
        List<Component> shown = new ArrayList<>();
        for (Role role : BrowserlessCoreSetAccess.ConfirmDialogAccessImpl.builtIn(dialog)) {
            BuiltInButton button = own.computeIfAbsent(role, r -> new BuiltInButton(dialog, r));
            String text = BrowserlessCoreSetAccess.ConfirmDialogAccessImpl.builtInText(dialog, role);
            if (!text.equals(button.getText())) {
                button.setText(text);
            }
            shown.add(button);
        }
        return shown;
    }

    /** Visible while its dialog is open; a click presses it as a user's click does. */
    static final BrowserlessComponents.Support SUPPORT = new BrowserlessComponents.Support() {
        @Override
        public Optional<Boolean> visible(Component component) {
            return Optional.of(BrowserlessComponents.OverlayHost.opened(((BuiltInButton) component).dialog));
        }

        @Override
        public boolean click(Component component, BrowserlessSession session) {
            BuiltInButton button = (BuiltInButton) component;
            new BrowserlessCoreSetAccess.ConfirmDialogAccessImpl(session, button.dialog).press(button.role);
            return true;
        }
    };
}
