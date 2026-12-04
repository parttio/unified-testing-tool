#!/usr/bin/env python3
"""Spike, throwaway (#862). What the spec leaves out, in user terms (a stand-in for #292): routes no generated test
reaches, and findable components (from the route sweep) that no generated test's User Step names.
Usage: untouched.py <app> <generated test class name suffix, e.g. SpecTest>"""
import pathlib, re, sys
app, suffix = pathlib.Path(sys.argv[1]), sys.argv[2]
evid = app / "target/surefire-reports/unified-evidence"
reached, touched = set(), set()
for p in evid.rglob("user-steps.txt"):
    if suffix not in str(p): continue
    for l in p.read_text().splitlines():
        if m := re.search(r"open “([^”]*)”", l): reached.add("/" + m.group(1).lstrip("/"))
        if m := re.search(r"~ path “[^”]*” → “([^”]*)”", l): reached.add(m.group(1))
        for k, n in re.findall(r"([a-z][a-z -]*?) “([^”]*)”", l): touched.add((k.strip().split()[-2:] and " ".join(k.strip().split()[-2:]), n))
        for col in re.findall(r"row where (\w[\w ]*?) is", l): touched.add(("grid column", col))
routes, comps = [], {}
for f in sorted((app / "target/spike/sweep").glob("*.txt")):
    lines = f.read_text().splitlines(); route = lines[0]
    norm = re.sub(r"\d+", "N", route); routes.append((route, norm))
    for l in lines[2:]:
        if m := re.match(r"^([a-z][a-z -]*?) “([^”]*)”", l): comps.setdefault((m.group(1), m.group(2)), set()).add(route)
reached_norm = {re.sub(r"\d+", "N", r) for r in reached}
print("**Routes no generated test reaches:** " + (", ".join(f"`{r}`" for r, n in routes if n not in reached_norm) or "none"))
def is_touched(k, n):
    return any(n == tn and (tk.endswith(k.split()[-1])) for tk, tn in touched)
missing = sorted((k, n, sorted(r)) for (k, n), r in comps.items() if not is_touched(k, n))
print(f"\n**Findable components no generated test names** ({len(missing)} of {len(comps)}):\n")
for k, n, r in missing: print(f"- {k} “{n}” on {', '.join(r)}")
