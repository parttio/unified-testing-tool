package demo.v8;

import com.vaadin.navigator.View;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Upload;
import com.vaadin.ui.VerticalLayout;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/** Vaadin 8 copy of the demo's parity upload view: a file is received, and its name and content shown. */
public class UploadView extends VerticalLayout implements View {

    public UploadView() {
        Label title = new Label("Upload");
        ByteArrayOutputStream received = new ByteArrayOutputStream();
        Upload upload = new Upload("Attachment", (fileName, mimeType) -> {
            received.reset();
            return received;
        });
        upload.setId("attachment");
        upload.addSucceededListener(e -> Notification.show("Received " + e.getFilename() + ": "
                + new String(received.toByteArray(), StandardCharsets.UTF_8)));
        addComponents(title, upload);
    }
}
