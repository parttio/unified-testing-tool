package demo;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.RequiresBrowser;
import com.vaadin.testing.unified.UnifiedElement;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedDialog;
import com.vaadin.testing.unified.component.UnifiedParagraph;
import com.vaadin.testing.unified.component.UnifiedTextField;
import com.vaadin.testing.unified.internal.FindableView;
import com.vaadin.testing.unified.internal.UnifiedPageImpl;
import com.vaadin.testing.unified.spi.AdapterSession;
import com.vaadin.testing.unified.spi.Pick;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import demo.perf.LongFormView;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pick in browser (#903) on the real page of each browser Testing Tool, as the Unified Console starts it while a
 * Replay holds: the person's mouse click on a component picks that component's row of the Findable View, and the
 * application never receives the click. Browserless has no page to pick in.
 */
@UnifiedSpringBootTest
@RequiresBrowser
class PickInBrowserTest {

    @Test
    @DisplayName("The user picks the Last name field in the browser and finds its text field row")
    void clickingTheLastNameFieldPicksItsTextFieldRow(UnifiedPage page) {
        page.navigate(LongFormView.class);
        List<FindableView.Row> rows = startPick(page);

        click(page, "vaadin-text-field", "Last name");

        int picked = session(page).picked();
        session(page).stopPick();
        assertTrue(picked >= 0, "picked: " + picked);
        assertEquals("text field", rows.get(picked).kind());
        assertEquals("Last name", rows.get(picked).name());
        assertEquals("page.find(UnifiedTextField.class).withLabel(\"Last name\")", rows.get(picked).lookup());
    }

    @Test
    @DisplayName("The user picks the Save button, and the application never receives the click")
    void theApplicationsClickListenersDontFireDuringAPick(UnifiedPage page) {
        page.navigate(LongFormView.class);
        List<FindableView.Row> rows = startPick(page);

        click(page, "vaadin-button", "Save");

        int picked = session(page).picked();
        session(page).stopPick();
        assertEquals("button", rows.get(picked).kind());
        assertEquals("Save", rows.get(picked).name());
        // Save's listener writes "Saved N of 30 fields": a round trip the click would have sent before this one's
        page.find(UnifiedTextField.class).withLabel("First name").setValue("Ada");
        assertEquals("", page.find(UnifiedParagraph.class).withId("result").getText(),
                "the click never reached the button");
        // once the pick stops, the page is the application's again
        assertEquals(Pick.CANCELLED, session(page).picked());
        page.find(UnifiedButton.class).withText("Save").click();
        assertThat(page.find(UnifiedParagraph.class).withId("result")).hasText("Saved 1 of 30 fields");
    }

    @Test
    @DisplayName("The user picks beside an open dialog, and the dialog stays open")
    void aClickOutsideAnOpenDialogDoesntCloseItDuringAPick(UnifiedPage page) {
        page.navigate(ProfileView.class);
        page.find(UnifiedButton.class).withText("Change email").click();
        List<FindableView.Row> rows = startPick(page);

        // the overlay's own outside-click listener, on the document, would close it
        clickAt(page, 4, 4);

        session(page).stopPick();
        assertTrue(rows.stream().anyMatch(r -> r.kind().equals("dialog")), rows.toString());
        page.find(UnifiedDialog.class).find(UnifiedTextField.class).withLabel("Email").setValue("a@b.c");
        assertThat(page.find(UnifiedDialog.class)).isOpen();
    }

    @Test
    @DisplayName("The user presses Esc to stop picking")
    void escCancelsThePick(UnifiedPage page) {
        page.navigate(LongFormView.class);
        startPick(page);

        page.pressKey("Escape");

        assertEquals(Pick.CANCELLED, session(page).picked());
        session(page).stopPick();
    }

    /** Starts a pick of the page's components, as the Replay does, and answers their rows. */
    private static List<FindableView.Row> startPick(UnifiedPage page) {
        List<UnifiedElement> elements = new ArrayList<>();
        FindableView.Rows rows = FindableView.rowsOfPage(((UnifiedPageImpl) page).run(), null, elements);
        List<String> labels = rows.rows().stream().map(r -> r.kind() + " " + r.name()).toList();
        assertTrue(session(page).startPick(elements, labels), "picking started");
        assertEquals(Pick.PICKING, session(page).picked());
        return rows.rows();
    }

    private static AdapterSession session(UnifiedPage page) {
        return ((UnifiedPageImpl) page).run().session();
    }

    /** Scrolls the component of this tag, labelled or showing this text, into view, and answers its middle. */
    private static final String MIDDLE = """
            (tag, text) => {
              const e = Array.from(document.querySelectorAll(tag))
                .find(c => c.label === text || c.textContent.trim() === text);
              e.scrollIntoView({ block: 'center' });
              const r = e.getBoundingClientRect();
              return [Math.round(r.left + r.width / 2), Math.round(r.top + r.height / 2)];
            }
            """;

    /** A person's mouse click at a point of the viewport, through the Escape Hatch of either browser tool. */
    private static void clickAt(UnifiedPage page, int x, int y) {
        page.tryUnwrap(com.microsoft.playwright.Page.class).ifPresentOrElse(playwright -> playwright.mouse().click(x, y),
                () -> new org.openqa.selenium.interactions.Actions(page.tryUnwrap(org.openqa.selenium.WebDriver.class).orElseThrow())
                        .moveToLocation(x, y).click().perform());
    }

    /** A person's mouse click at the middle of a component, through the Escape Hatch of either browser tool. */
    private static void click(UnifiedPage page, String tag, String text) {
        page.tryUnwrap(com.microsoft.playwright.Page.class).ifPresentOrElse(playwright -> {
            List<?> at = (List<?>) playwright.evaluate("([tag, text]) => (" + MIDDLE + ")(tag, text)",
                    List.of(tag, text));
            double x = ((Number) at.get(0)).doubleValue();
            double y = ((Number) at.get(1)).doubleValue();
            String screenshots = System.getProperty("console.screenshots");
            if (screenshots != null) {
                // the outline as a person sees it while hovering, for a pull request
                playwright.mouse().move(x, y);
                playwright.screenshot(new com.microsoft.playwright.Page.ScreenshotOptions()
                        .setPath(java.nio.file.Path.of(screenshots, "pick-hover-" + text + ".png")));
            }
            playwright.mouse().click(x, y);
        }, () -> {
            org.openqa.selenium.WebDriver driver = page.tryUnwrap(org.openqa.selenium.WebDriver.class).orElseThrow();
            List<?> at = (List<?>) ((org.openqa.selenium.JavascriptExecutor) driver)
                    .executeScript("return (" + MIDDLE + ")(arguments[0], arguments[1])", tag, text);
            new org.openqa.selenium.interactions.Actions(driver)
                    .moveToLocation(((Number) at.get(0)).intValue(), ((Number) at.get(1)).intValue()).click().perform();
        });
    }
}
