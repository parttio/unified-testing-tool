package demo.perf.bench;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

/** The View Diffs' time per view in the time benchmark (#833): the Unified UI Test with View Diffs on and off. */
class TimeBenchmarkTest {

    private static final TimeBenchmark.Scenario SMALL_FORM = new TimeBenchmark.Scenario("smallForm", 3);

    @Test
    void theViewsTimeIsTheMedianOfTheRoundsDifferencesPerView() {
        // before the navigation, before each of the 3 user actions and when the test returns: 5 views;
        // differences 5, 10 and 7.5 ms, median 7.5 ms
        TimeBenchmark.ViewCost cost = TimeBenchmark.ViewCost.of(SMALL_FORM,
                new double[] { 15, 20, 18.5 }, new double[] { 10, 10, 11 });

        assertThat(cost.onMedian()).isEqualTo(18.5);
        assertThat(cost.offMedian()).isEqualTo(10);
        assertThat(cost.perView()).isEqualTo(1.5);
    }

    @Test
    void theTableSaysItIsInformationalAndGivesTheTimePerView() {
        TimeBenchmark.ViewCost cost = TimeBenchmark.ViewCost.of(SMALL_FORM,
                new double[] { 15, 20, 18.5 }, new double[] { 10, 10, 11 });

        String table = TimeBenchmark.viewTable("playwright", 3, List.of(cost));

        assertThat(table)
                .contains("View Diffs")
                .contains("no budget")
                .contains("| Scenario | Views | View Diffs on (median) | View Diffs off (median) | Per view | 95 % interval |")
                .contains("| smallForm | 5 | 18.5 ms | 10.0 ms | 1.5 ms | 1.0 to 2.0 ms |");
    }
}
