#!/usr/bin/env python3
"""Checks that main is ready to be released as VERSION, for the "Cut a release" workflow (cut-release.yml).

  scripts/check_release.py VERSION              fail, listing every reason not to release
  scripts/check_release.py VERSION --dry-run    list them as warnings: a dry run publishes nothing

A malformed version fails either way. The release is refused when it isn't cut from main, the version is tagged
already, the release notes aren't ready (CONTRIBUTING.md, "Cutting a release") or the commit's last Tests run on main
isn't green. Prints `tag=` and `development-version=` lines for $GITHUB_OUTPUT; everything else goes to stderr.

Reads GITHUB_REF and GITHUB_REPOSITORY, and asks GitHub for the Tests runs with gh (GH_TOKEN).
"""
import json
import os
import re
import subprocess
import sys
from pathlib import Path

sys.dont_write_bytecode = True  # no __pycache__ in scripts/
sys.path.insert(0, str(Path(__file__).resolve().parent))
from doc_version import PAGES, VERSION, order  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent
WELL_FORMED = re.compile(r"[0-9]+\.[0-9]+\.[0-9]+(-(alpha|beta|rc)[0-9]+)?")


def well_formed(version):
    return WELL_FORMED.fullmatch(version) is not None


def tag_of(version):
    return f"unified-test-{version}"  # tagNameFormat in pom.xml


def development_version(root):
    """The version main has now, and keeps after the release."""
    pom = (root / "pom.xml").read_text(encoding="utf-8")
    return re.search(r"<artifactId>unified-test-parent</artifactId>\s*<version>(.+?)</version>", pom).group(1)


def tests_state(runs):
    """What the newest Tests run of a commit on main says: its conclusion, its status while it runs, or None."""
    for run in runs:
        if run["event"] != "pull_request":
            return run["conclusion"] or run["status"]
    return None


def problems(root, version, ref, tags, tests):
    found = []
    if ref != "refs/heads/main":
        found.append(f"This run is not from main but from {ref}: choose the branch main.")
    if tag_of(version) in tags:
        found.append(f"The tag {tag_of(version)} exists already: {version} is released, or its release was started.")
    found += notes_problems(root, version)
    if tests != "success":
        state = f"is {tests}" if tests else "hasn't run"
        found.append(f"The Tests workflow {state} on this commit of main: wait for it, or fix it, until it is green.")
    return found


def notes_problems(root, version):
    releases = root / "docs/releases"
    if not (releases / f"{version}.md").exists():
        return [f"docs/releases/{version}.md is missing: write the release notes first."]
    found = []
    latest = max((f.stem for f in releases.glob("*.md") if order(f.stem)), key=order)
    named = {name for pattern in PAGES for page in root.glob(pattern)
             for name in VERSION.findall(page.read_text(encoding="utf-8"))}
    if latest != version:
        found.append(f"The newest release notes are for {latest}, not {version}.")
    elif named - {version}:
        found.append(f"The documentation names {', '.join(sorted(named - {version}))}: "
                     "run scripts/doc_version.py --update.")
    left = sorted(f.name for f in (releases / "unreleased").glob("*.md") if f.name != "README.md")
    if left:
        found.append(f"docs/releases/unreleased/ still has {', '.join(left)}: move them to {version}.md.")
    return found


def output(*command):
    return subprocess.run(command, cwd=ROOT, check=True, stdout=subprocess.PIPE, text=True).stdout


def main():
    version, *options = sys.argv[1:] or [""]
    if options not in ([], ["--dry-run"]):
        sys.exit(__doc__)
    if not well_formed(version):
        sys.exit(f"::error::{version!r} is not a version such as 0.1.0-alpha9")
    commit = output("git", "rev-parse", "HEAD").strip()
    tags = re.findall(r"refs/tags/(\S+)", output("git", "ls-remote", "--tags", "--refs", "origin"))
    runs = json.loads(output("gh", "api", "--method", "GET",
                             f"repos/{os.environ['GITHUB_REPOSITORY']}/actions/workflows/tests.yml/runs",
                             "-f", f"head_sha={commit}"))["workflow_runs"]
    found = problems(ROOT, version, os.environ["GITHUB_REF"], tags, tests_state(runs))
    for problem in found:
        print(f"::{'warning' if options else 'error'}::{problem}", file=sys.stderr)
    if found and not options:
        sys.exit(1)
    print(f"tag={tag_of(version)}")
    print(f"development-version={development_version(ROOT)}")


if __name__ == "__main__":
    main()
