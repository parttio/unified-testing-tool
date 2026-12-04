package com.vaadin.testing.unified.vaadin8;

import com.vaadin.testing.unified.spi.LoginAccess;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

/**
 * A Vaadin 8 {@code LoginForm}: its username and password fields and its login button, in a form it posts to a
 * frame, so that a browser offers to save the password, before the server fires its {@code LoginEvent}. It has no
 * "Forgot password" button.
 */
final class Vaadin8Login implements LoginAccess {

    private final Vaadin8Element form;

    Vaadin8Login(Vaadin8Element form) {
        this.form = form;
    }

    @Override
    public boolean postsForms() {
        return true;
    }

    private WebElement input(String css, String what) {
        List<WebElement> found = form.element().findElements(By.cssSelector(css));
        if (found.isEmpty()) {
            throw new IllegalStateException("The login form has no " + what + " field");
        }
        return found.get(0);
    }

    @Override
    public void login(String username, String password) {
        WebElement user = input("input[name=username], input[type=text]", "username");
        WebElement secret = input("input[name=password], input[type=password]", "password");
        List<WebElement> buttons = form.element().findElements(By.cssSelector(".v-button, button"));
        form.acting(() -> {
            type(user, username);
            type(secret, password);
            if (buttons.isEmpty()) {
                secret.sendKeys(Keys.ENTER);
            } else {
                buttons.get(0).click();
            }
        });
        // the form posts to a frame first, and only then does the server hear of it: wait for that round trip too
        pause(300);
        form.session().waitForVaadin();
    }

    private static void type(WebElement input, String text) {
        input.click();
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        input.sendKeys(text);
    }

    @Override
    public void forgotPassword() {
        throw new NotSupportedOnVaadin8("\"Forgot password\" on a login form", "a Vaadin 8 LoginForm has no"
                + " \"Forgot password\" button");
    }

    private static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
