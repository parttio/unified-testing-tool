package demo.parity;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.server.streams.UploadHandler;
import java.nio.charset.StandardCharsets;

/**
 * The migrated twin of unified-test-vaadin8-app's upload view, for the Parity Check (#949): a file is received, and
 * its name and content shown.
 */
@AnonymousAllowed
@Route("parity-upload")
public class ParityUploadView extends VerticalLayout {

    public ParityUploadView() {
        Span title = new Span("Upload");
        title.addClassName("v-label");
        UI ui = UI.getCurrent();
        Upload upload = new Upload(UploadHandler.inMemory((metadata, bytes) -> ui.access(() -> Notification.show(
                "Received " + metadata.fileName() + ": " + new String(bytes, StandardCharsets.UTF_8)))));
        upload.setId("attachment");
        add(title, upload);
    }
}
