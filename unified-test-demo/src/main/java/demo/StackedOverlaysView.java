package demo;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Overlays that close one after the other (#687). "Open two dialogs" opens the dialogs "First" and "Second", each
 * with a button that closes it; "Second" is on top, and its "Close both, one by one" closes it at once and "First"
 * 300 ms later. "Open two confirm dialogs" opens "First?" and "Second?". "Notify briefly" shows a notification for
 * 1 s, "Notify until dismissed" one that stays until its Dismiss button closes it.
 */
@AnonymousAllowed
@Route("stacked-overlays")
public class StackedOverlaysView extends VerticalLayout {

    public StackedOverlaysView() {
        Button dialogs = new Button("Open two dialogs", e -> {
            Dialog first = dialog("First");
            Dialog second = dialog("Second");
            second.add(new Button("Close both, one by one", click -> {
                second.close();
                UI ui = UI.getCurrent();
                ui.setPollInterval(100); // a browser fetches the later change without push
                CompletableFuture.runAsync(() -> ui.access(() -> {
                    first.close();
                    ui.setPollInterval(-1);
                }), CompletableFuture.delayedExecutor(300, TimeUnit.MILLISECONDS));
            }));
            first.open();
            second.open();
        });
        Button confirmDialogs = new Button("Open two confirm dialogs", e -> {
            confirmDialog("First?").open();
            confirmDialog("Second?").open();
        });
        Button brief = new Button("Notify briefly", e -> Notification.show("Saved for a moment", 1000,
                Notification.Position.BOTTOM_START));
        Button lasting = new Button("Notify until dismissed", e -> {
            Notification notification = new Notification();
            notification.add(new com.vaadin.flow.component.html.Span("Saved until dismissed"),
                    new Button("Dismiss", click -> notification.close()));
            notification.setDuration(0);
            notification.open();
        });
        add(dialogs, confirmDialogs, brief, lasting);
    }

    private static Dialog dialog(String title) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(title);
        dialog.add(new Button("Close " + title.toLowerCase(), e -> dialog.close()));
        return dialog;
    }

    private static ConfirmDialog confirmDialog(String header) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader(header);
        dialog.setText("Answer " + header.toLowerCase());
        return dialog;
    }
}
