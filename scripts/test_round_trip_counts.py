"""Tests of scripts/round_trip_counts.py: python3 -m unittest discover -s scripts -p 'test_*.py'"""
import contextlib
import io
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

SCRIPT = Path(__file__).with_name("round_trip_counts.py")


class RoundTripCountsTest(unittest.TestCase):

    def setUp(self):
        self.dir = Path(tempfile.mkdtemp())
        sources = self.dir / "sources"
        sources.mkdir()
        (sources / "UnifiedPerfTest.java").write_text(
            "\n" * 30 + 'page.find(UnifiedTextField.class).withLabel("Name").setValue(NAME);\n', encoding="utf-8")
        self.sources = sources

    def file(self, name, text):
        path = self.dir / name
        path.write_text(text, encoding="utf-8")
        return path

    def run_script(self, *args):
        return subprocess.run([sys.executable, str(SCRIPT), *map(str, args)], capture_output=True, text=True)

    def split(self, on, off):
        out = self.dir / "measured.txt"
        result = self.run_script("split", "--on", self.file("on.txt", on), "--off", self.file("off.txt", off),
                                 "--out", out)
        self.assertEqual(result.returncode, 0, result.stderr)
        return out.read_text(encoding="utf-8").splitlines()

    # --- split: the view's share of each action, from a run with View Diffs on and one with them off ---

    def test_an_actions_round_trips_are_split_into_its_own_and_the_views(self):
        lines = self.split("UnifiedPerfTest.smallForm:31 calls 12\n", "UnifiedPerfTest.smallForm:31 calls 6\n")
        self.assertEqual(lines, ["UnifiedPerfTest.smallForm:31 calls 6", "UnifiedPerfTest.smallForm:31 viewCalls 6"])

    def test_a_direct_test_that_did_not_run_with_view_diffs_off_keeps_its_counts_and_has_no_view(self):
        lines = self.split("DramafinderPerfTest.smallForm:51 calls 3\nUnifiedPerfTest.smallForm:31 calls 12\n",
                           "UnifiedPerfTest.smallForm:31 calls 6\n")
        self.assertEqual(lines, ["DramafinderPerfTest.smallForm:51 calls 3", "UnifiedPerfTest.smallForm:31 calls 6",
                                 "UnifiedPerfTest.smallForm:31 viewCalls 6"])

    def test_a_counter_only_the_view_uses_is_all_view(self):
        lines = self.split("UnifiedPerfTest.smallForm:31 lookups 2\nUnifiedPerfTest.smallForm:31 walks 1\n",
                           "UnifiedPerfTest.smallForm:31 lookups 1\n")
        self.assertEqual(lines, ["UnifiedPerfTest.smallForm:31 lookups 1", "UnifiedPerfTest.smallForm:31 viewLookups 1",
                                 "UnifiedPerfTest.smallForm:31 viewWalks 1"])

    def test_an_action_the_view_adds_nothing_to_has_no_view_count(self):
        lines = self.split("UnifiedPerfTest.smallForm:35 calls 2\n", "UnifiedPerfTest.smallForm:35 calls 2\n")
        self.assertEqual(lines, ["UnifiedPerfTest.smallForm:35 calls 2"])

    def test_waits_are_split_too(self):
        lines = self.split("UnifiedPerfTest.comboBox:76 waitPolls 9\n", "UnifiedPerfTest.comboBox:76 waitPolls 7\n")
        self.assertEqual(lines, ["UnifiedPerfTest.comboBox:76 waitPolls 7",
                                 "UnifiedPerfTest.comboBox:76 viewWaitPolls 2"])

    # --- compare: the view's counts are checked like any other, and their share is reported ---

    def compare(self, committed, measured):
        return self.run_script("compare", "--tool", "playwright", "--committed", self.file("committed.txt", committed),
                               "--sources", self.sources, self.file("measured.txt", measured))

    def test_a_view_that_costs_more_than_committed_fails_and_says_it_is_the_view(self):
        result = self.compare("UnifiedPerfTest.smallForm:31 calls 6\nUnifiedPerfTest.smallForm:31 viewCalls 6\n",
                              "UnifiedPerfTest.smallForm:31 calls 6\nUnifiedPerfTest.smallForm:31 viewCalls 8\n")
        self.assertEqual(result.returncode, 1)
        self.assertIn("| viewCalls | 6 | 8 | **more** (+2) |", result.stdout)
        self.assertIn("View Diffs", result.stderr)

    def test_the_views_share_is_reported_per_scenario(self):
        counts = ("DramafinderPerfTest.smallForm:51 calls 3\n"
                  "UnifiedPerfTest.longForm:44 calls 144\nUnifiedPerfTest.longForm:44 viewCalls 288\n"
                  "UnifiedPerfTest.smallForm:31 calls 6\nUnifiedPerfTest.smallForm:31 viewCalls 6\n"
                  "UnifiedPerfTest.smallForm:32 calls 6\nUnifiedPerfTest.smallForm:32 viewCalls 6\n")
        result = self.compare(counts, counts)
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertIn("| Scenario | Counter | Without View Diffs | View Diffs' view | View's share |", result.stdout)
        self.assertIn("| longForm | calls | 144 | 288 | 67 % |", result.stdout)
        self.assertIn("| smallForm | calls | 12 | 12 | 50 % |", result.stdout)

    def test_update_writes_each_view_count_after_its_own_and_says_what_it_is(self):
        committed = self.dir / "committed.txt"
        result = self.run_script("update", "--tool", "browserless", "--committed", committed, "--sources", self.sources,
                                 self.file("measured.txt", "UnifiedPerfTest.smallForm:31 lookups 1\n"
                                                           "UnifiedPerfTest.smallForm:31 roundTrips 2\n"
                                                           "UnifiedPerfTest.smallForm:31 viewLookups 1\n"
                                                           "UnifiedPerfTest.smallForm:31 viewRoundTrips 1\n"))
        self.assertEqual(result.returncode, 0, result.stderr)
        text = committed.read_text(encoding="utf-8")
        self.assertIn("view-diffs", text)
        self.assertEqual([line for line in text.splitlines() if not line.startswith("#")],
                         ["UnifiedPerfTest.smallForm:31 lookups 1", "UnifiedPerfTest.smallForm:31 viewLookups 1",
                          "UnifiedPerfTest.smallForm:31 roundTrips 2", "UnifiedPerfTest.smallForm:31 viewRoundTrips 1"])

    def test_counts_without_a_view_report_no_share(self):
        counts = "DramafinderPerfTest.smallForm:51 calls 3\n"
        result = self.compare(counts, counts)
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertNotIn("View's share", result.stdout)


if __name__ == "__main__":
    unittest.main()
