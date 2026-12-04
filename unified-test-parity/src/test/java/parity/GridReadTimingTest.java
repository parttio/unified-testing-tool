package parity;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.vaadin.testing.unified.ParityCheck;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.UnifiedUITest;
import com.vaadin.testing.unified.component.UnifiedGrid;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * How long reading a lazy grid's column takes: the users grid's 120 names, from a grid just opened, the median of three
 * reads. It writes the milliseconds to {@code target/parity-timing/grid-read-<tool>.txt}; the CI job compares the
 * vaadin8 run's against the Selenium run's (TestBench 25), which it must stay within twice of (#948).
 */
@UnifiedUITest
@ParityCheck
class GridReadTimingTest {

    private static final int ROUNDS = 3;

    @Test
    @DisplayName("The user reads the 120 names of the lazy users grid")
    void readsTheNamesOfALazyGrid(UnifiedPage page) throws IOException {
        List<Long> times = new ArrayList<>();
        for (int round = 0; round < ROUNDS; round++) {
            page.navigate("users");
            UnifiedGrid users = page.find(UnifiedGrid.class).withTestId("users");
            assertThat(users).hasRowCount(120);

            long start = System.nanoTime();
            List<String> names = users.column("Name").getCellTexts();
            times.add((System.nanoTime() - start) / 1_000_000);

            assertEquals(120, names.size());
            assertEquals("User 1", names.get(0));
            assertEquals("User 120", names.get(119));
        }
        Collections.sort(times);
        long median = times.get(ROUNDS / 2);

        String tool = System.getProperty("vaadin.testing.tool", "unknown");
        Path file = Path.of("target", "parity-timing", "grid-read-" + tool + ".txt");
        Files.createDirectories(file.getParent());
        Files.writeString(file, median + "\n");
        System.out.println("Reading the users grid's 120 names on " + tool + ": " + median + " ms (" + times + ")");
    }
}
