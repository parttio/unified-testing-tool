#!/usr/bin/env python3
"""PROTOTYPE, throwaway. Spec Drift: each generated test's recorded user-steps.txt against its Spec Scenario."""
import difflib, pathlib, re, sys
sys.path.insert(0, str(pathlib.Path(__file__).parent))
HERE = pathlib.Path(__file__).parent
GEN = HERE.parent / "src/test/java/demo/specprototype"
EVID = HERE.parent / "target/surefire-reports/unified-evidence"

def spec_steps():
    out = {}
    for f in sorted((HERE / "spec").glob("*.md")):
        sid = None
        for line in f.read_text().splitlines():
            if m := re.match(r"^## .+ \{#([\w.-]+)\}$", line.strip()):
                sid = m.group(1); out[sid] = []
            elif sid and line.strip().startswith("- "):
                out[sid].append(line.strip()[2:])
    return out

def generated():
    for f in GEN.glob("*SpecTest.java"):
        src = f.read_text()
        for sid, method in re.findall(r'@SpecScenario\("([^"]+)"\)[\s\S]*?void (\w+)\(', src):
            yield sid, f.stem, method

def recorded(cls, method):
    hits = [p for p in EVID.rglob("user-steps.txt") if cls in str(p) and f"/{method}" in str(p)]
    if not hits:
        return None, None
    lines = hits[0].read_text().splitlines()
    status = "failed" if lines and lines[0].startswith("✘") else "passed"
    steps = []
    for l in lines[1:]:
        m = re.match(r"^\s+(\d+(?:\.\d+)*)\s{2}(.*?)(\s+✘)?$", l)
        if not m:
            continue
        text = m.group(2)
        if text.startswith(("open ", "backend: ")):
            continue  # from the header (Opens:, Data:)
        if "." not in m.group(1) and not re.match(r"^(see|see no|fill|click|choose|check|uncheck|select|clear|sign in|press|confirm|reject|cancel|sort|expand|upload) ", text):
            continue  # a User Task heading (### in the spec)
        steps.append(text)
    return status, steps

spec = spec_steps()
drift = 0
for sid, cls, method in sorted(generated()):
    status, steps = recorded(cls, method)
    if steps is None:
        print(f"? {sid}: no evidence (not run)"); continue
    expected = spec[sid]
    if status == "failed":
        # a failed test stops early: compare only what ran, and say so
        expected_cut = expected[:len(steps)]
    else:
        expected_cut = expected
    if steps == expected_cut and status == "passed":
        print(f"✔ {sid}: no drift"); continue
    drift += 1
    print(f"✘ {sid}: {'failed, ' if status == 'failed' else ''}Spec Drift")
    for d in difflib.unified_diff(expected_cut, steps, "spec", "recorded", lineterm="", n=0):
        if not d.startswith(("---", "+++", "@@")):
            print("    " + d)
print(f"\n{drift} of {len(spec)} Spec Scenarios drift")
