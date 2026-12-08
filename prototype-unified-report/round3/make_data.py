#!/usr/bin/env python3
"""PROTOTYPE (issue #1030), round 2, throwaway: turns two real evidence directories into the sample data the
Vaadin prototypes embed, then fills it into each *.src.html (the /*DATA*/ and /*COMMON*/ markers) as *.page.html.

    python3 make_data.py <playwright evidence dir> <browserless evidence dir>

Screenshots of a chosen subset of scenarios are downscaled to JPEG and inlined, plus a few videos, so each
prototype is one self-contained file.
"""
import base64
import glob
import io
import json
import os
import sys

from PIL import Image

WITH_PICTURES = [
    "FailureMessagesTest$Failing/", "AssertionStatusesTest/eachActionHasItsAssertionStatus/",
    "AssertionStatusesTest/anAssertionOnAGridRowReadsTheRowsChange/", "EditPersonUnifiedTest/editsAPersonFromTheGrid/",
    "SignUpTest/signsUp/", "SignUpTest/clearsTheFields/", "ProfileViewTest/savesName/", "GridTest/waitsForAColumnToComeAndGo/",
]
WITH_VIDEO = ["FailureMessagesTest$Failing/changedBySave/", "FailureMessagesTest$Failing/ambiguous/",
              "AssertionStatusesTest/eachActionHasItsAssertionStatus/", "EditPersonUnifiedTest/editsAPersonFromTheGrid/"]


def jpeg(path):
    im = Image.open(path).convert("RGB")
    im.thumbnail((880, 880))
    buf = io.BytesIO()
    im.save(buf, "JPEG", quality=70, optimize=True)
    return "data:image/jpeg;base64," + base64.b64encode(buf.getvalue()).decode()


def read(path):
    return open(path, encoding="utf-8").read() if os.path.exists(path) else None


def main(pw_dir, bl_dir):
    pw = json.load(open(os.path.join(pw_dir, "summary.json"), encoding="utf-8"))
    bl = json.load(open(os.path.join(bl_dir, "summary.json"), encoding="utf-8"))
    bl_by_key = {s["testClass"] + "#" + s["testMethod"]: s for s in bl["scenarios"]}
    pictures, scenarios = {}, []
    for s in pw["scenarios"]:
        d = s["evidenceDir"]
        us = json.load(open(os.path.join(pw_dir, s["userSteps"]), encoding="utf-8"))
        rich = any(d.startswith(p) for p in WITH_PICTURES)
        if rich:
            for png in glob.glob(os.path.join(pw_dir, d, "**", "*.png"), recursive=True):
                pictures[os.path.relpath(png, pw_dir)] = jpeg(png)
        view = None
        if us.get("failure"):
            for ev in us["failure"].get("evidence", []):
                if ev.endswith(".view.txt"):
                    view = read(os.path.join(pw_dir, d, ev))
        video = None
        if d in WITH_VIDEO and us.get("video", {}).get("file"):
            video = "data:video/webm;base64," + base64.b64encode(open(os.path.join(pw_dir, d, us["video"]["file"]), "rb").read()).decode()
        twin = bl_by_key.get(s["testClass"] + "#" + s["testMethod"])
        other = None
        if twin:
            tus = json.load(open(os.path.join(bl_dir, twin["userSteps"]), encoding="utf-8"))
            trees = {}
            for t in glob.glob(os.path.join(bl_dir, twin["evidenceDir"], "steps", "*.tree.txt")):
                trees[os.path.basename(t)[:3]] = read(t)
            other = {"tool": "browserless", "status": twin["status"], "steps": tus["steps"], "trees": trees if rich else {}}
        scenarios.append({**{k: s.get(k) for k in ("testClass", "testMethod", "displayName", "status", "durationMs", "evidenceDir",
                                                   "findings", "unchecked", "uncheckedSteps", "failedStep")},
                          "viewport": us.get("viewport"), "failure": us.get("failure"), "steps": us["steps"], "rich": rich,
                          "failureView": view, "video": video, "other": other})
    data = {"run": {k: pw.get(k) for k in ("tool", "browser", "status", "passed", "failed", "skipped", "durationMs", "commit", "startedAt", "comparedWith")},
            "scenarios": scenarios, "pictures": pictures}
    blob = json.dumps(data, ensure_ascii=False).replace("</", "<\\/")
    here = os.path.dirname(os.path.abspath(__file__))
    common = open(os.path.join(here, "common.js"), encoding="utf-8").read()
    css = open(os.path.join(here, "common.css"), encoding="utf-8").read()
    os.makedirs(os.path.join(here, "build"), exist_ok=True)
    for src in glob.glob(os.path.join(here, "*.src.html")):
        page = open(src, encoding="utf-8").read().replace("/*DATA*/", "const DATA = " + blob + ";").replace("/*COMMON*/", common).replace("/*CSS*/", css)
        open(os.path.join(here, "build", os.path.basename(src)), "w", encoding="utf-8").write(page)
    print(f"{len(scenarios)} scenarios, {len(pictures)} pictures, {len(blob) / 1e6:.1f} MB of data")


if __name__ == "__main__":
    main(*sys.argv[1:3])
