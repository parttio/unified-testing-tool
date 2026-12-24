"""Tests of check_release.py: python3 -m unittest discover -s scripts -p 'test_check_release.py'"""
import sys
import tempfile
import unittest
from pathlib import Path

sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parent))
import check_release  # noqa: E402

POM = "<project>\n    <artifactId>unified-test-parent</artifactId>\n    <version>0.1.0-SNAPSHOT</version>\n</project>\n"


class CheckReleaseTest(unittest.TestCase):

    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.root = Path(folder.name)
        self.unreleased = self.root / "docs/releases/unreleased"
        self.unreleased.mkdir(parents=True)
        (self.unreleased / "README.md").write_text("How to write a note")
        (self.root / "docs/releases/0.1.0-alpha8.md").write_text("# 0.1.0-alpha8\n")
        (self.root / "docs/releases/0.1.0-alpha9.md").write_text("# 0.1.0-alpha9\n")
        (self.root / "README.md").write_text("<version>0.1.0-alpha9</version>\n")
        (self.root / "pom.xml").write_text(POM)

    def problems(self, version="0.1.0-alpha9", ref="refs/heads/main", tags=("unified-test-0.1.0-alpha8",),
                 tests="success"):
        return check_release.problems(self.root, version, ref, tags, tests)

    def assert_one_problem(self, problems, text):
        self.assertEqual(1, len(problems), problems)
        self.assertIn(text, problems[0])

    def test_ready(self):
        self.assertEqual([], self.problems())

    def test_not_main(self):
        self.assert_one_problem(self.problems(ref="refs/heads/other"), "not from main")

    def test_a_tag_named_main_is_not_main(self):
        self.assert_one_problem(self.problems(ref="refs/tags/main"), "not from main")

    def test_already_tagged(self):
        self.assert_one_problem(self.problems(tags=["unified-test-0.1.0-alpha9"]), "exists already")

    def test_no_release_notes(self):
        (self.root / "docs/releases/0.1.0-alpha9.md").unlink()
        (self.root / "README.md").write_text("0.1.0-alpha8")
        self.assert_one_problem(self.problems(), "docs/releases/0.1.0-alpha9.md is missing")

    def test_older_than_the_latest_notes(self):
        self.assert_one_problem(self.problems(version="0.1.0-alpha8", tags=[]), "newest release notes")

    def test_a_note_left_in_unreleased(self):
        (self.unreleased / "12-late.md").write_text("late")
        self.assert_one_problem(self.problems(), "12-late.md")

    def test_the_documentation_names_another_version(self):
        (self.root / "README.md").write_text("<version>0.1.0-alpha8</version>\n")
        self.assert_one_problem(self.problems(), "doc_version.py --update")

    def test_tests_not_green(self):
        self.assert_one_problem(self.problems(tests="failure"), "failure")
        self.assert_one_problem(self.problems(tests="in_progress"), "in_progress")
        self.assert_one_problem(self.problems(tests=None), "hasn't run")

    def test_every_problem_is_listed(self):
        self.assertEqual(2, len(self.problems(ref="refs/heads/other", tests="failure")))

    def test_versions(self):
        for version in ["0.1.0-alpha9", "0.1.0", "25.4.0-rc1"]:
            self.assertTrue(check_release.well_formed(version), version)
        for version in ["", "0.1", "v0.1.0", "0.1.0-SNAPSHOT", "0.1.0-alpha9\n", "0.1.0 ", "0.1.0;id", "$(id)"]:
            self.assertFalse(check_release.well_formed(version), version)

    def test_main_stays_on_its_snapshot(self):
        self.assertEqual("0.1.0-SNAPSHOT", check_release.development_version(self.root))

    def test_latest_tests_run(self):
        def run(event, status, conclusion):
            return {"event": event, "status": status, "conclusion": conclusion}
        green, red = run("push", "completed", "success"), run("schedule", "completed", "failure")
        self.assertIsNone(check_release.tests_state([]))
        self.assertEqual("success", check_release.tests_state([green, red]))
        self.assertEqual("failure", check_release.tests_state([red, green]))
        self.assertEqual("in_progress", check_release.tests_state([run("push", "in_progress", None), green]))
        # a pull request's run is not a run of main
        self.assertIsNone(check_release.tests_state([run("pull_request", "completed", "success")]))


if __name__ == "__main__":
    unittest.main()
