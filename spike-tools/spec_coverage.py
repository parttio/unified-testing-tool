#!/usr/bin/env python3
"""Spike, throwaway (#861). Spec Coverage and Spec Drift after a run: each Spec Scenario against the tests that
carry its @SpecScenario id. A generated test must match exactly; Covered / Covered, drifting / Failing / Not covered
(Proposed links for existing tests are not built in this spike).
Usage: spec_coverage.py <app> <generated test package dir> → prints Markdown"""
import pathlib, re, sys

app, gen = pathlib.Path(sys.argv[1]), pathlib.Path(sys.argv[2])
evid = app / "target/surefire-reports/unified-evidence"

def spec():
    out = {}
    for f in sorted((app / "src/test/spec").glob("*.md")):
        sid = None
        for raw in f.read_text().splitlines():
            s = raw.strip()
            if m := re.match(r"^## .+ \{#([\w.-]+)\}$", s): sid = m.group(1); out[sid] = {"file": f.name, "steps": []}
            elif sid and s.startswith("- "): out[sid]["steps"].append(s[2:])
    return out

def links():
    for f in gen.glob("*.java"):
        for sid, m in re.findall(r'@SpecScenario\("([^"]+)"\)[\s\S]*?void (\w+)\(', f.read_text()):
            yield sid, f.stem, m

def recorded(cls, method):
    hits = [p for p in evid.rglob("user-steps.txt") if f"/{cls}/" in str(p) and f"/{method}/" in str(p)]
    if not hits: return None, None
    lines = hits[0].read_text().splitlines()
    status = "failed" if lines[0].startswith("✘") else "passed"
    steps = []
    for l in lines[1:]:
        m = re.match(r"^\s+(\d+(?:\.\d+)*)\s{2}(.*?)(?:\s{3,}.*)?$", l)
        if not m: continue
        t = m.group(2)
        if t.startswith(("open ", "backend: ")): continue
        steps.append(t)
    return status, steps

S, rows, n = spec(), [], {"Covered": 0, "Covered, drifting": 0, "Failing": 0, "Not covered": 0}
linked = {}
for sid, cls, m in links(): linked.setdefault(sid, []).append((cls, m))
for sid, sc in S.items():
    if sid not in linked:
        state, detail = "Not covered", ""
    else:
        cls, m = linked[sid][0]
        status, steps = recorded(cls, m)
        exp = sc["steps"]
        if status is None: state, detail = "Not covered", "not run"
        elif status == "failed":
            state = "Failing"
            drift = steps != exp[:len(steps)]
            detail = f"stopped at step {len(steps)} of {len(exp)}: {steps[-1]}" + (" · and drifts" if drift else "")
        elif steps == exp: state, detail = "Covered", ""
        else:
            state = "Covered, drifting"
            missing = [s for s in exp if s not in steps]; extra = [s for s in steps if s not in exp]
            detail = "; ".join([*(f"− {x}" for x in missing), *(f"+ {x}" for x in extra)])
    n[state] += 1; rows.append((sc["file"], sid, state, detail))
print("## Behaviour Spec\n")
print(f"**{n['Covered']} of {len(S)} approved Spec Scenarios covered by passing tests.** "
      + ", ".join(f"{v} {k.lower()}" for k, v in n.items() if v and k != "Covered") + "\n")
print("| File | Spec Scenario | State | Detail |\n|---|---|---|---|")
for r in rows: print(f"| {r[0]} | `{r[1]}` | {r[2]} | {r[3]} |")
