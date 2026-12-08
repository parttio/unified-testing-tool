#!/usr/bin/env python3
"""PROTOTYPE (issue #1030), throwaway: bundles evidence directories into the Unified Report prototype.

    python3 prototype-unified-report/bundle.py <evidence dir> [<other evidence dir> ...]

Writes <first evidence dir>/unified-report.html and unified-report-data.js. The first directory is the run the
report is about; the others are runs it is compared with (another Testing Tool, a Base Run, a Vaadin 8 run,
other Viewports). Text evidence (.tree.txt, .view.txt, network.txt) goes into the data inline; images and videos
stay files, linked relative to the first directory, so the page opens from disk with no server.
"""
import json
import os
import shutil
import sys

TEXT_SUFFIXES = (".tree.txt", ".view.txt", "network.txt", "user-steps.txt")


def read_run(evidence_dir, base_dir):
    evidence_dir = os.path.abspath(evidence_dir)
    with open(os.path.join(evidence_dir, "summary.json"), encoding="utf-8") as f:
        summary = json.load(f)
    scenarios, files = {}, {}
    for scenario in summary.get("scenarios", []):
        path = os.path.join(evidence_dir, scenario["userSteps"])
        if os.path.exists(path):
            with open(path, encoding="utf-8") as f:
                scenarios[scenario["evidenceDir"]] = json.load(f)
        test_dir = os.path.join(evidence_dir, scenario["evidenceDir"])
        for root, _, names in os.walk(test_dir):
            for name in names:
                if name.endswith(TEXT_SUFFIXES):
                    full = os.path.join(root, name)
                    rel = os.path.relpath(full, evidence_dir).replace(os.sep, "/")
                    with open(full, encoding="utf-8", errors="replace") as f:
                        files[rel] = f.read()
    md = os.path.join(evidence_dir, "summary.md")
    return {
        "dir": os.path.relpath(evidence_dir, base_dir).replace(os.sep, "/"),
        "label": label(summary, scenarios),
        "summary": summary,
        "summaryMd": open(md, encoding="utf-8").read() if os.path.exists(md) else None,
        "scenarios": scenarios,
        "files": files,
    }


def label(summary, scenarios):
    tool = summary.get("tool", "?")
    viewports = {json.dumps(s.get("viewport", {}).get("name") or s.get("viewport", {}).get("width"))
                 for s in scenarios.values() if s.get("viewport")}
    if len(viewports) == 1:
        v = next(iter(scenarios.values()))["viewport"]
        return f"{tool} @ {v.get('name') or ''} {v['width']}×{v['height']}".replace("  ", " ")
    return tool


def main(dirs):
    base = os.path.abspath(dirs[0])
    runs = [read_run(d, base) for d in dirs]
    with open(os.path.join(base, "unified-report-data.js"), "w", encoding="utf-8") as f:
        f.write("// PROTOTYPE (issue #1030): written by prototype-unified-report/bundle.py\n")
        f.write("window.UNIFIED_REPORT = ")
        json.dump({"runs": runs}, f, ensure_ascii=False)
        f.write(";\n")
    here = os.path.dirname(os.path.abspath(__file__))
    shutil.copy(os.path.join(here, "unified-report.html"), os.path.join(base, "unified-report.html"))
    print("file://" + os.path.join(base, "unified-report.html"))


if __name__ == "__main__":
    if len(sys.argv) < 2:
        sys.exit(__doc__)
    main(sys.argv[1:])
