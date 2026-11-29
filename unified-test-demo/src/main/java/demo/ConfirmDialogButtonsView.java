package demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * ConfirmDialogs whose buttons a test finds as buttons (#761), each recording the answer the user gave: "Close
 * editor" asks with the web component's own Save, Discard and Keep editing buttons; "Publish" with its Publish
 * button only; "Send invoice" with the application's own confirm button "Go".
 */
@AnonymousAllowed
@Route("confirm-dialog-buttons")
public class ConfirmDialogButtonsView extends VerticalLayout {

    private final Span answer = new Span("No answer");

    public ConfirmDialogButtonsView() {
        answer.setId("answer");
        Button close = new Button("Close editor", e -> {
            ConfirmDialog dialog = new ConfirmDialog();
            dialog.setHeader("Unsaved changes");
            dialog.setText("Save your changes before closing?");
            dialog.setConfirmText("Save");
            dialog.setRejectable(true);
            dialog.setRejectText("Discard");
            dialog.setCancelable(true);
            dialog.setCancelText("Keep editing");
            record(dialog);
            dialog.open();
        });
        Button publish = new Button("Publish", e -> {
            ConfirmDialog dialog = new ConfirmDialog();
            dialog.setHeader("Publish the post?");
            dialog.setConfirmText("Publish now");
            record(dialog);
            dialog.open();
        });
        Button send = new Button("Send invoice", e -> {
            ConfirmDialog dialog = new ConfirmDialog();
            dialog.setHeader("Send the invoice?");
            dialog.setConfirmButton(new Button("Go"));
            record(dialog);
            dialog.open();
        });
        add(answer, close, publish, send);
    }

    private void record(ConfirmDialog dialog) {
        dialog.addConfirmListener(e -> answer.setText("Confirmed"));
        dialog.addRejectListener(e -> answer.setText("Rejected"));
        dialog.addCancelListener(e -> answer.setText("Cancelled"));
    }
}
