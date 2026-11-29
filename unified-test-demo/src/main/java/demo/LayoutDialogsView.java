package demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Dialogs added to the view's layout, which keeps them in the page after they close, content and all (#706). "Edit
 * 1" and "Edit 2" open the dialogs "Edit 1" and "Edit 2", each with a "Save" button that closes it; "Delete 1" and
 * "Delete 2" open the confirm dialogs "Delete 1?" and "Delete 2?", each with a "Delete" confirm button that closes it.
 * The status line says which dialog saved, or which item was deleted, last. "Hide me" hides itself.
 */
@AnonymousAllowed
@Route("layout-dialogs")
public class LayoutDialogsView extends VerticalLayout {

    private final Span status = new Span();

    public LayoutDialogsView() {
        status.setId("status");
        Button hideMe = new Button("Hide me");
        hideMe.addClickListener(e -> hideMe.setVisible(false));
        add(status, hideMe);
        for (int i = 1; i <= 2; i++) {
            Dialog edit = dialog("Edit " + i);
            ConfirmDialog delete = confirmDialog(i);
            add(edit, delete, new Button("Edit " + i, e -> edit.open()), new Button("Delete " + i, e -> delete.open()));
        }
    }

    private Dialog dialog(String title) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(title);
        dialog.add(new Button("Save", e -> {
            status.setText("Saved " + title);
            dialog.close();
        }));
        return dialog;
    }

    private ConfirmDialog confirmDialog(int i) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Delete " + i + "?");
        dialog.setText("Delete item " + i + "?");
        dialog.setConfirmButton(new Button("Delete", e -> {
            status.setText("Deleted item " + i);
            dialog.close();
        }));
        return dialog;
    }
}
