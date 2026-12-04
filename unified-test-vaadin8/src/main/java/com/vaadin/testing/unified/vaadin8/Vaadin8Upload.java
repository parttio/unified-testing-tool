package com.vaadin.testing.unified.vaadin8;

import com.vaadin.testing.unified.spi.UploadAccess;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/**
 * A Vaadin 8 {@code Upload}: the file goes into its file input, as a user picking it does, under its own name. In
 * immediate mode, Vaadin 8's default, picking it starts the upload; otherwise the upload's button sends it. The
 * upload posts its form to a frame, which waiting for Vaadin doesn't see: it has finished when the upload has
 * replaced its file input with an empty one and enabled its button again.
 */
final class Vaadin8Upload implements UploadAccess {

    /** Whether the upload is still sending: its file input holds the file, or its button is disabled. */
    private static final String BUSY = """
            const u = arguments[0];
            const input = u.querySelector('input[type=file]');
            const button = u.querySelector('.v-button');
            return !!(input && input.value) || !!(button && button.classList.contains('v-disabled'));""";

    private final Vaadin8Element upload;

    Vaadin8Upload(Vaadin8Element upload) {
        this.upload = upload;
    }

    @Override
    public void upload(String fileName, String mimeType, byte[] content) {
        Path file;
        try {
            Path directory = Files.createTempDirectory("unified-vaadin8-upload");
            file = directory.resolve(Path.of(fileName).getFileName().toString());
            Files.write(file, content);
            file.toFile().deleteOnExit();
            directory.toFile().deleteOnExit();
        } catch (IOException e) {
            throw new UncheckedIOException("Can't write the file to upload, " + fileName, e);
        }
        WebElement input = upload.element().findElement(By.cssSelector("input[type=file]"));
        boolean immediate = String.valueOf(upload.element().getAttribute("class")).contains("v-upload-immediate");
        input.sendKeys(file.toAbsolutePath().toString());
        if (!immediate) {
            List<WebElement> button = upload.element().findElements(By.className("v-button"));
            if (!button.isEmpty()) {
                button.get(0).click();
            }
        }
        long deadline = System.nanoTime() + upload.session().timeout().toNanos();
        while (Boolean.TRUE.equals(upload.script(BUSY))) {
            if (System.nanoTime() > deadline) {
                throw new IllegalStateException("The upload of " + fileName + " didn't finish within "
                        + upload.session().timeout());
            }
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while uploading " + fileName, e);
            }
        }
        upload.session().waitForVaadin();
    }
}
