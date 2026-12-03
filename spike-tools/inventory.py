#!/usr/bin/env python3
"""Spike, throwaway. Static inventory of a Flow application's source: routes, labels (through translations),
Binder rules, navigation, notifications. Lists what it can't resolve instead of guessing."""
import pathlib, re, sys

app = pathlib.Path(sys.argv[1])
src = app / "src/main/java"
msgs = {}
for f in (app / "src/main/resources").rglob("messages.properties"):
    for line in f.read_text().splitlines():
        if "=" in line and not line.startswith("#"):
            k, v = line.split("=", 1); msgs[k.strip()] = v.strip()

def tr(text):
    return re.sub(r'getTranslation\(\(?"([^"]+)"\)?\)', lambda m: f'“{msgs.get(m.group(1), "?" + m.group(1))}”', text)

out, unresolved = ["# Static inventory", ""], []
for f in sorted(src.rglob("*.java")):
    t = f.read_text(); rel = f.relative_to(src)
    route = re.search(r'@Route\((?:value\s*=\s*)?"([^"]*)"', t)
    facts = []
    for m in re.finditer(r"forField\((\w+)\)([^;]*?)\.bind", t, re.S):
        rule = []
        if ".asRequired()" in m.group(2): rule.append("required")
        for v in re.finditer(r"withValidator\(new (\w+)\(([^,]+),\s*\"([^\"]+)\"", m.group(2)):
            rule.append(f"{v.group(1)} {tr(v.group(2))} pattern {v.group(3)}")
        if rule: facts.append(f"- Binder `{m.group(1)}`: {', '.join(rule)}")
    for m in re.finditer(r"navigate\((\w+)\.class", t): facts.append(f"- navigates to `{m.group(1)}`")
    for m in re.finditer(r"new RouterLink\(", t): facts.append("- a `RouterLink` (in a renderer if inside addColumn)")
    for m in re.finditer(r"Notification\.show\(([^;]+)\);", t):
        arg = m.group(1)
        facts.append(f"- notification {tr(arg)}" if "getTranslation(\"" in arg else f"- notification with a text the source doesn't fix: `{arg}`")
    for m in re.finditer(r"getTranslation\((\w+)\)", t):
        unresolved.append(f"`{rel}`: a translation key from a variable (`{m.group(1)}`)")
    labels = sorted(set(re.findall(r'getTranslation\(\(?"([^"]+)"\)?\)', t)))
    if route or facts:
        out.append(f"## `{rel}`" + (f" route `/{route.group(1)}`" if route else ""))
        if labels: out.append("- labels: " + ", ".join(f"“{msgs.get(k, '?' + k)}”" for k in labels))
        out += facts; out.append("")
out += ["## Can't resolve from the source", ""] + [f"- {u}" for u in unresolved]
dest = app / "target/spike/inventory.md"; dest.parent.mkdir(parents=True, exist_ok=True)
dest.write_text("\n".join(out) + "\n"); print("wrote", dest)
