package demo.perf.bench;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The time benchmark's budget, and the View Diffs' time per view in it (#833): the Unified UI Test with View Diffs on
 * and off.
 */
class TimeBenchmarkTest {

    private static final TimeBenchmark.Scenario SMALL_FORM = new TimeBenchmark.Scenario("smallForm", 3);

    /** Every round the same: the ratio's interval is the ratio itself. */
    private static TimeBenchmark.Result result(TimeBenchmark.Scenario scenario, double unified, double direct) {
        return TimeBenchmark.Result.of(scenario, new double[] { unified, unified, unified },
                new double[] { direct, direct, direct });
    }

    @Test
    void theBudgetGivesEachUserActionTwoMsAndEachViewSixTenths() {
        // 1 user action and 3 views on a 2 ms Direct Test: 2 + 1.8 ms more, 5.8 ms in all
        TimeBenchmark.Scenario comboBox = new TimeBenchmark.Scenario("comboBox", 1);

        assertThat(result(comboBox, 5, 2).budget()).isCloseTo(2.9, within(1e-9));
        assertThat(result(comboBox, 5.7, 2).verdict()).isEqualTo(TimeBenchmark.Verdict.PASS);
        assertThat(result(comboBox, 5.9, 2).verdict()).isEqualTo(TimeBenchmark.Verdict.FAIL);
    }

    @Test
    void aSlowTestGetsTenPercentWhenThatIsMore() {
        assertThat(result(SMALL_FORM, 1000, 1000).budget()).isEqualTo(1.10);
    }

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
    void theTableSaysTheViewsShareOfTheBudgetAndGivesTheTimePerView() {
        TimeBenchmark.ViewCost cost = TimeBenchmark.ViewCost.of(SMALL_FORM,
                new double[] { 15, 20, 18.5 }, new double[] { 10, 10, 11 });

        String table = TimeBenchmark.viewTable("playwright", 3, List.of(cost));

        assertThat(table)
                .contains("View Diffs")
                .contains("0.6 ms per view")
                .contains("| Scenario | Views | View Diffs on (median) | View Diffs off (median) | Per view | 95 % interval |")
                .contains("| smallForm | 5 | 18.5 ms | 10.0 ms | 1.5 ms | 1.0 to 2.0 ms |");
    }
}
