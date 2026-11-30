#!/usr/bin/env python3
"""PROTOTYPE #807, throwaway: cost and noise summary of the grid-rows prototype's CSVs.

Usage: view-diff-grid-rows-analyze.py <csv>...
The first action of each JVM (warm-up) is dropped from the cost figures.
"""
import csv
import statistics
import sys


def pct(values, p):
    if not values:
        return float("nan")
    s = sorted(values)
    k = max(0, min(len(s) - 1, int(round(p / 100 * len(s) + 0.5)) - 1))
    return s[k]


def row(label, values):
    if not values:
        return f"| {label} | – | – | – | – |"
    return (f"| {label} | {statistics.median(values):.1f} | {pct(values, 90):.1f} | {max(values):.1f} "
            f"| {len(values)} |")


for path in sys.argv[1:]:
    rows = list(csv.DictReader(open(path, encoding="utf-8")))
    if not rows:
        continue
    rows = rows[1:]  # warm-up
    with_grids = [r for r in rows if int(r["grids"]) > 0]
    print(f"\n### {path.rsplit('/', 1)[-1]}\n")
    print(f"{len(rows)} actions, {len(with_grids)} with a grid on the page, "
          f"{len({r['test'] for r in rows})} tests\n")
    print("| ms per action | median | p90 | max | n |")
    print("|---|---|---|---|---|")
    f = lambda col, rs: [float(r[col]) for r in rs if r[col] != ""]
    print(row("total (find + read + diff), all actions", f("total_ms", rows)))
    print(row("total, actions with a grid", f("total_ms", with_grids)))
    print(row("find grids (one query)", f("find_ms", with_grids)))
    print(row("read rows (scripts / in-memory)", f("read_ms", with_grids)))
    print(row("  of it inside the browser script", f("script_ms", with_grids)))
    print(row("diff", f("diff_ms", with_grids)))
    many = [r for r in with_grids if int(r["grids"]) >= 8]
    one = [r for r in with_grids if int(r["grids"]) == 1]
    print(row("total, page with 8 grids (users)", f("total_ms", many)))
    print(row("total, page with 1 grid", f("total_ms", one)))
    if any(r["fv_ms"] for r in rows):
        print(row("Findable View, same run, all actions", f("fv_ms", rows)))
        print(row("Findable View, actions with a grid", f("fv_ms", with_grids)))
        ratio = [float(r["total_ms"]) / float(r["fv_ms"]) * 100 for r in with_grids if r["fv_ms"]]
        print(row("grid rows as % of the Findable View (grid pages)", ratio))
    printed = [r for r in rows if int(r["line_count"]) > 0]
    print()
    print(f"- actions that printed grid lines: {len(printed)} of {len(with_grids)} with a grid")
    print(f"- lines printed: {sum(int(r['line_count']) for r in rows)}; capped grids: "
          f"{sum(int(r['capped_grids']) for r in rows)}")
    for col in ["added", "removed", "changed", "moved", "left_range", "entered_range", "rekeyed",
                "unreadable_cells"]:
        print(f"- {col}: {sum(int(r[col]) for r in rows)} (in {sum(1 for r in rows if int(r[col]) > 0)} actions)")
    so = [r for r in rows if r["summary_only"]]
    print(f"- actions where summary-only would print a line: {len(so)}")
    problems = [r for r in rows if r["problems"]]
    print(f"- actions with read problems: {len(problems)}")
    for r in problems[:5]:
        print(f"  - {r['test']} #{r['step']}: {r['problems'][:200]}")
