#!/usr/bin/env python3
"""Spike, throwaway. Merges the walks' recorded User Steps, the sweep and the static inventory into a draft
Behaviour Spec (ADR 0028), one file per view, with markers for the reviewer:
  [observed: confirm]  a check taken from what the application did: is it right?
  [source only]        the source says it, no walk saw it
  [seen only]          the running application shows it, the source doesn't explain it
Usage: draft_spec.py <app> <map.tsv>   map.tsv: method<TAB>file<TAB>id<TAB>sentence (lines starting with
'+' after a scenario: an extra line with its marker, appended to that scenario; 'note<TAB>file<TAB>text': a file note)."""
import pathlib, re, sys

app, mapfile = pathlib.Path(sys.argv[1]), pathlib.Path(sys.argv[2])
evid = app / "target/surefire-reports/unified-evidence"
files, order = {}, []

def recorded(method):
    hits = [p for p in evid.rglob("user-steps.txt") if f"/{method}/" in str(p) or str(p).endswith(f"/{method}/user-steps.txt")]
    if not hits:
        sys.exit(f"no evidence for {method}")
    lines = hits[0].read_text().splitlines()[1:]
    opens, steps = None, []
    for l in lines:
        m = re.match(r"^\s+(\d+(?:\.\d+)*)\s{2}(.*?)(\s+✘)?$", l)
        d = re.match(r"^\s+([~+-] .*)$", l)
        if m:
            text = m.group(2)
            if opens is None and text.startswith("open "):
                opens = text[5:].strip("“”"); continue
            if text == "(changed nothing)":
                steps.append(("diff", text)); continue
            steps.append(("step", text))
        elif d and steps:
            steps.append(("diff", d.group(1)))
    return opens, steps

current = None
for raw in mapfile.read_text().splitlines():
    if not raw.strip() or raw.startswith("#"):
        continue
    parts = raw.split("\t")
    if parts[0] == "note":
        files.setdefault(parts[1], {"notes": [], "scenarios": []})["notes"].append(parts[2]); continue
    if parts[0] == "+":
        current["extra"].append(parts[1]); continue
    method, file, sid, sentence = parts[:4]
    actor = parts[4] if len(parts) > 4 else "anonymous"
    opens, steps = recorded(method)
    f = files.setdefault(file, {"notes": [], "scenarios": []})
    current = {"id": sid, "sentence": sentence, "opens": "/" + opens.lstrip("/"), "steps": steps, "extra": [], "actor": actor}
    f["scenarios"].append(current)
    if file not in order: order.append(file)

lines_total = 0
for file, f in files.items():
    out = [f"# {file.replace('-', ' ').title()}", "",
           "<!-- DRAFT from discovery (spike #859). Sign-off: resolve every marker, then merge. -->", ""]
    for n in f["notes"]:
        out.append(f"> {n}")
    if f["notes"]: out.append("")
    for s in f["scenarios"]:
        out += [f"## {s['sentence']} {{#{s['id']}}}", f"Actor: {s['actor']} · Opens: {s['opens']}", ""]
        for kind, text in s["steps"]:
            if kind == "diff":
                out.append(f"  <!-- {text} -->"); continue
            status = None
            m2 = re.match(r"^(.*?)\s{3,}([✔✗⚠].*)$", text)
            if m2:
                text, status = m2.group(1), m2.group(2)
            mark = "   [observed: confirm]" if text.startswith("see ") else ""
            out.append(f"- {text}{mark}"); lines_total += 1
            if status:
                out.append(f"  <!-- {status} -->")
        for e in s["extra"]:
            out.append(f"- {e}"); lines_total += 1
        out.append("")
    dest = app / "src/test/spec" / f"{file}.md"; dest.parent.mkdir(parents=True, exist_ok=True)
    dest.write_text("\n".join(out)); print("wrote", dest)
print(f"{sum(len(f['scenarios']) for f in files.values())} scenarios, {lines_total} step lines")
