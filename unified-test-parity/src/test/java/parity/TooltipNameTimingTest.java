package parity;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedNotification;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * How long finding an icon-only button by its tooltip takes on Vaadin 8 (#966): the last of the stand-ins view's five
 * formatting buttons, which render no name, the median of three lookups. Reading the tooltips without hovering keeps it
 * under 500 ms; hovering each nameless button took about 2.5 s a button. It writes the milliseconds to
 * {@code target/parity-timing/tooltip-name-vaadin8.txt}.
 */
@UnifiedUITest
@ParityCheck
@RequiresTestingTool(TestingTool.VAADIN_8)
class TooltipNameTimingTest {

    private static final int ROUNDS = 3;
    private static final long LIMIT_MILLIS = 500;

    @Test
    @DisplayName("The user finds an icon-only button among five by its tooltip in under 500 ms")
    void findsAnIconButtonByItsTooltipQuickly(UnifiedPage page) throws IOException {
        List<Long> times = new ArrayList<>();
        for (int round = 0; round < ROUNDS; round++) {
            page.navigate("stand-ins");
            assertThat(page.find(UnifiedButton.class).withText("Refresh")).hasCount(2);

            long start = System.nanoTime();
            assertThat(page.find(UnifiedButton.class).withAccessibleName("Center text")).hasCount(1);
            times.add((System.nanoTime() - start) / 1_000_000);
        }
        page.find(UnifiedButton.class).withAccessibleName("Center text").click();
        assertThat(page.find(UnifiedNotification.class).withText("Center text applied")).isOpen();

        Collections.sort(times);
        long median = times.get(ROUNDS / 2);
        Path file = Path.of("target", "parity-timing", "tooltip-name-vaadin8.txt");
        Files.createDirectories(file.getParent());
        Files.writeString(file, median + "\n");
        System.out.println("Finding a button by its tooltip among five on Vaadin 8: " + median + " ms (" + times + ")");
        assertTrue(median < LIMIT_MILLIS, "Finding a button by its tooltip took " + median + " ms " + times
                + ", more than " + LIMIT_MILLIS + " ms");
    }
}
