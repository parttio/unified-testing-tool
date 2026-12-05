#!/usr/bin/env python3
"""Summarises a scripts/eval-agent-cost.sh pilot (#906): per variant, the median and range over fixture runs of each
cost measure, and the quality next to it. Usage: agent_cost_report.py target/agent-cost/<timestamp> → Markdown"""
import json, pathlib, statistics, subprocess, sys, collections

base = pathlib.Path(sys.argv[1])
rows = collections.defaultdict(list)          # variant → [per fixture run dict]
for line in (base / "runs.tsv").read_text().splitlines():
    variant, rep, run = line.split("\t")
    run = pathlib.Path(run)
    res = json.loads((run / "result.json").read_text())["fixtures"] if (run / "result.json").exists() else {}
    for fx in sorted((run / "fixtures").iterdir()):
        log = fx / "agent.log"  # recomputed, so every run is counted by the same agent_cost.py
        cost = json.loads(subprocess.run([sys.executable, "-I", str(pathlib.Path(__file__).with_name("agent_cost.py")), str(log)],
                                         capture_output=True, text=True).stdout or "{}") if log.exists() else {}
        q = res.get(fx.name, {})
        rows[variant].append({"fixture": fx.name, "rep": rep, **cost,
                              "green": int(q.get("browserless.passed", 0) >= 1 and not q.get("browserless.failed")
                                           and q.get("playwright.passed", 0) >= 1 and not q.get("playwright.failed")
                                           and q.get("styleRules", 0) == 1),
                              "escapeHatches": q.get("escapeHatches", 0),
                              "intent": q.get("intent", 0), "plumbing": q.get("plumbing", 0)})

order = ["no-examples", "no-examples+skill", "no-skill", "with-skill"]
measures = [("input_tokens", "input tokens (incl. cache)", 1000, "K"), ("output_tokens", "output tokens", 1000, "K"),
            ("cost_usd", "cost (USD)", 1, ""), ("tool_calls", "tool calls", 1, ""), ("test_runs", "test runs", 1, ""),
            ("files_read", "files read", 1, ""), ("duration_s", "wall clock (s)", 1, "")]

def fmt(v, div, unit):
    v = v / div
    return (f"{v:.2f}" if v < 10 and unit == "" and isinstance(v, float) and v != int(v) else f"{v:.0f}") + unit

print("| Measure | " + " | ".join(v for v in order if v in rows) + " |")
print("|---|" + "---|" * len([v for v in order if v in rows]))
for key, label, div, unit in measures:
    cells = []
    for v in order:
        if v not in rows: continue
        xs = [r[key] for r in rows[v] if r.get(key) is not None]
        cells.append(f"{fmt(statistics.median(xs), div, unit)} ({fmt(min(xs), div, unit)}–{fmt(max(xs), div, unit)})" if xs else "–")
    print(f"| {label}, median (range) | " + " | ".join(cells) + " |")
def share(v, f): rs = rows[v]; return f"{sum(f(r) for r in rs)}/{len(rs)}"
print("| green: passes Browserless + Playwright + style rules | " + " | ".join(share(v, lambda r: r["green"]) for v in order if v in rows) + " |")
print("| no Escape Hatch | " + " | ".join(share(v, lambda r: r["escapeHatches"] == 0) for v in order if v in rows) + " |")
print("| intent share | " + " | ".join(
    f"{100 * sum(r['intent'] for r in rows[v]) / max(1, sum(r['intent'] + r['plumbing'] for r in rows[v])):.0f}%" for v in order if v in rows) + " |")
print("| looked for a skill (searched or read) | " + " | ".join(share(v, lambda r: r.get("read_skill", False)) for v in order if v in rows) + " |")
print("\n### Per fixture: median tool calls · test runs\n")
fixtures = sorted({r["fixture"] for v in rows for r in rows[v]})
print("| Fixture | " + " | ".join(v for v in order if v in rows) + " |\n|---|" + "---|" * len([v for v in order if v in rows]))
for f in fixtures:
    cells = []
    for v in order:
        if v not in rows: continue
        rs = [r for r in rows[v] if r["fixture"] == f and r.get("tool_calls") is not None]
        cells.append(f"{statistics.median(r['tool_calls'] for r in rs):.0f} · {statistics.median(r['test_runs'] for r in rs):.0f}"
                     + (f" ({sum(r['green'] for r in rs)}/{len(rs)} green)" if rs else "") if rs else "–")
    print(f"| {f} | " + " | ".join(cells) + " |")
