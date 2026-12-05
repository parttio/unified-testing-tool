#!/usr/bin/env python3
"""Spike, throwaway (#861). Spec Coverage and Spec Drift after a run: each Spec Scenario against the tests that
carry its @SpecScenario id. A generated test must match exactly; Covered / Covered, drifting / Failing / Not covered
/ Proposed (#941): a passing test outside the generated package whose recorded User Steps contain the scenario's
steps in order (extra steps allowed). A masked value “••••” in a recorded line matches any value (#944).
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

def same(rec, exp):
    if rec == exp: return True
    if "“••••”" not in rec: return False
    return re.fullmatch(re.escape(rec).replace(re.escape("“••••”"), "“[^”]*”"), exp) is not None

def in_order(steps, exp):
    """how many of exp's steps appear in steps, in order (greedy)"""
    i = 0
    for s in steps:
        if i < len(exp) and same(s, exp[i]): i += 1
    return i

def parse(path):
    lines = path.read_text().splitlines()
    status = "failed" if lines[0].startswith("✘") else "passed"
    steps = []
    for l in lines[1:]:
        m = re.match(r"^\s+(\d+(?:\.\d+)*)\s{2}(.*?)(?:\s{3,}.*)?$", l)
        if not m: continue
        t = m.group(2)
        if t.startswith(("open ", "backend: ")): continue
        steps.append(t)
    return status, steps

def recorded(cls, method):
    hits = [p for p in evid.rglob("user-steps.txt") if f"/{cls}/" in str(p) and f"/{method}/" in str(p)]
    return parse(hits[0]) if hits else (None, None)

gen_classes = {f.stem for f in gen.glob("*.java")}
others = []  # (Class.method, status, steps) of every recorded test that isn't generated
for p in sorted(evid.rglob("user-steps.txt")):
    cls, method = p.parent.parent.name, p.parent.name
    if cls not in gen_classes: others.append((f"{cls}.{method}", *parse(p)))

S, rows, n = spec(), [], {"Covered": 0, "Covered, drifting": 0, "Failing": 0, "Not covered": 0}
linked = {}
for sid, cls, m in links(): linked.setdefault(sid, []).append((cls, m))
for sid, sc in S.items():
    exp = sc["steps"]
    if sid not in linked:
        full = [t for t, st, steps in others if st == "passed" and in_order(steps, exp) == len(exp)]
        if full: state, detail = "Proposed", "link " + ", ".join(full)
        else:
            best = max(others, key=lambda o: in_order(o[2], exp), default=None)
            k = in_order(best[2], exp) if best else 0
            state, detail = "Not covered", (f"nearest: {best[0]}, {k} of {len(exp)} steps in order" if k else "")
    else:
        cls, m = linked[sid][0]
        status, steps = recorded(cls, m)
        exp = sc["steps"]
        if status is None: state, detail = "Not covered", "not run"
        elif status == "failed":
            state = "Failing"
            drift = not all(map(same, steps, exp))
            detail = f"stopped at step {len(steps)} of {len(exp)}: {steps[-1]}" + (" · and drifts" if drift else "")
        elif len(steps) == len(exp) and all(map(same, steps, exp)): state, detail = "Covered", ""
        else:
            state = "Covered, drifting"
            missing = [e for e in exp if not any(same(r, e) for r in steps)]
            extra = [r for r in steps if not any(same(r, e) for e in exp)]
            detail = "; ".join([*(f"− {x}" for x in missing), *(f"+ {x}" for x in extra)])
    n[state] += 1; rows.append((sc["file"], sid, state, detail))
print("## Behaviour Spec\n")
print(f"**{n['Covered']} of {len(S)} approved Spec Scenarios covered by passing tests.** "
      + ", ".join(f"{v} {k.lower()}" for k, v in n.items() if v and k != "Covered") + "\n")
print("| File | Spec Scenario | State | Detail |\n|---|---|---|---|")
for r in rows: print(f"| {r[0]} | `{r[1]}` | {r[2]} | {r[3]} |")
if "--links-only" in sys.argv or "--existing" in sys.argv:
    # the existing suite alone: which scenarios it would get as proposed links if nothing were generated
    print("\n## Existing suite alone\n\n| Spec Scenario | Proposed link | Nearest |\n|---|---|---|")
    for sid, sc in S.items():
        exp = sc["steps"]
        full = [t for t, st, steps in others if st == "passed" and in_order(steps, exp) == len(exp)]
        best = max(others, key=lambda o: in_order(o[2], exp), default=None)
        k = in_order(best[2], exp) if best else 0
        print(f"| `{sid}` | {', '.join(full) or '—'} | {f'{best[0]}: {k} of {len(exp)}' if best and k and not full else ''} |")
