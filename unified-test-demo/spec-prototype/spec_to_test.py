#!/usr/bin/env python3
"""PROTOTYPE, throwaway. Reads spec/*.md (a Behaviour Spec, ADR 0028) and writes one Unified UI Test class per file."""
import pathlib, re, sys

HERE = pathlib.Path(__file__).parent
MAIN = HERE.parent / "src/main/java/demo"
OUT = HERE.parent / "src/test/java/demo/specprototype"

# kind words -> (Wrapper class, main filter). One default filter per kind: the spec's “name” doesn't say which filter it is.
KINDS = {
    "text field": ("UnifiedTextField", "withLabel"),
    "button": ("UnifiedButton", "withText"),
    "notification": ("UnifiedNotification", "withText"),
    "dialog": ("UnifiedDialog", "withHeaderTitle"),
}
# findComponent(X.class): the report prints the Flow class's simple name as the kind
GENERIC = {"H2": "com.vaadin.flow.component.html.H2", "Span": "com.vaadin.flow.component.html.Span"}

Q = r"“([^”]*)”"
KIND = r"([A-Za-z][A-Za-z0-9 -]*?)"
SCOPE = rf"(?: in dialog {Q})?"
GRAMMAR = [
    ("fill", re.compile(rf"^fill {KIND} {Q} with {Q}{SCOPE}$")),
    ("click", re.compile(rf"^click {KIND} {Q}{SCOPE}$")),
    ("see_value", re.compile(rf"^see {KIND} {Q} with value {Q}{SCOPE}$")),
    ("see_invalid", re.compile(rf"^see {KIND} {Q} invalid{SCOPE}$")),
    ("see_error", re.compile(rf"^see {KIND} {Q} with error message {Q}{SCOPE}$")),
    ("see_open", re.compile(rf"^see {KIND} {Q} open{SCOPE}$")),
    ("see_no", re.compile(rf"^see no {KIND} {Q}{SCOPE}$")),
    ("see", re.compile(rf"^see {KIND} {Q}{SCOPE}$")),
]

def routes():
    found = {}
    for f in MAIN.glob("*.java"):
        m = re.search(r'@Route\("([^"]*)"', f.read_text())
        if m:
            found["/" + m.group(1)] = f.stem
    return found

class Unreadable(Exception):
    pass

def lookup(kind, name, scope, imports):
    if kind in KINDS:
        cls, flt = KINDS[kind]
        imports.add(f"com.vaadin.testing.unified.component.{cls}")
        expr = f'find({cls}.class).{flt}({java(name)})'
    elif kind in GENERIC:
        imports.add(GENERIC[kind])
        expr = f'findComponent({GENERIC[kind].rsplit(".",1)[1]}.class).withText({java(name)})'
    else:
        raise Unreadable(f"unknown component kind “{kind}”")
    if scope:
        imports.add("com.vaadin.testing.unified.component.UnifiedDialog")
        return f'page.find(UnifiedDialog.class).withHeaderTitle({java(scope)}).{expr}'
    return "page." + expr

def java(s):
    return '"' + s.replace("\\", "\\\\").replace('"', '\\"') + '"'

def statement(line, imports):
    for rule, rx in GRAMMAR:
        m = rx.match(line)
        if not m:
            continue
        g = m.groups()
        if rule == "fill":
            return f"{lookup(g[0], g[1], g[3], imports)}.setValue({java(g[2])});"
        if rule == "click":
            return f"{lookup(g[0], g[1], g[2], imports)}.click();"
        if rule == "see_value":
            return f"assertThat({lookup(g[0], g[1], g[3], imports)}).hasValue({java(g[2])});"
        if rule == "see_invalid":
            return f"assertThat({lookup(g[0], g[1], g[2], imports)}).isInvalid();"
        if rule == "see_error":
            return f"assertThat({lookup(g[0], g[1], g[3], imports)}).hasErrorMessage({java(g[2])});"
        if rule == "see_open":
            return f"assertThat({lookup(g[0], g[1], g[2], imports)}).isOpen();"
        if rule == "see_no":
            return f"assertThat({lookup(g[0], g[1], g[2], imports)}).doesNotExist();"
        if rule == "see":
            target = lookup(g[0], g[1], g[2], imports)
            return f"assertThat({target}).isOpen();" if g[0] in ("notification", "dialog") else f"assertThat({target}).isVisible();"
    raise Unreadable("no grammar rule matches")

def parse(path):
    scenarios, cur, task = [], None, None
    for n, raw in enumerate(path.read_text().splitlines(), 1):
        line = raw.strip()
        if m := re.match(r"^## (.+?) \{#([\w.-]+)\}$", line):
            cur = {"title": m.group(1), "id": m.group(2), "header": {}, "items": []}
            scenarios.append(cur); task = None
        elif cur and re.match(r"^(Actor|Opens|Data):", line):
            for part in line.split("·"):
                k, _, v = part.strip().partition(":")
                cur["header"][k.strip()] = v.strip()
        elif cur and line.startswith("### "):
            task = line[4:]; cur["items"].append(("task", task, n))
        elif cur and line.startswith("- "):
            cur["items"].append(("step", line[2:], n))
    return scenarios

def method_name(sid):
    parts = re.split(r"[.-]", sid)[1:]
    return parts[0] + "".join(p.title() for p in parts[1:])

def write(path, problems):
    view = path.stem
    imports = {"com.vaadin.testing.unified.UnifiedPage", "com.vaadin.testing.unified.spring.UnifiedSpringBootTest",
               "org.junit.jupiter.api.DisplayName", "org.junit.jupiter.api.Test"}
    rts = routes()
    methods = []
    for sc in parse(path):
        body, ann = [], [f'@Test', f'@SpecScenario("{sc["id"]}")', f'@DisplayName({java(sc["title"])})']
        actor = sc["header"].get("Actor", "anonymous")
        if m := re.match(r"(\w+) \((\w+)\)", actor):
            imports.add("org.springframework.security.test.context.support.WithMockUser")
            ann.append(f'@WithMockUser(username = {java(m.group(1))}, roles = {java(m.group(2))})')
        if data := sc["header"].get("Data"):
            body.append(f'page.backendStep({java(data)}, () -> {{ /* TODO: set up the data once, by hand */ }});')
        opens = sc["header"].get("Opens", "")
        if opens not in rts:
            problems.append(f"{path.name}: {sc['id']}: Opens “{opens}” is no route"); continue
        body.append(f"page.navigate({rts[opens]}.class);")
        open_task, tasks = None, []
        for kind, text, n in sc["items"]:
            if kind == "task":
                if open_task: body.append("});")
                body.append(f"page.step({java(text)}, () -> {{"); open_task = text
                continue
            try:
                stmt = statement(text, imports)
                body.append(("    " if open_task else "") + stmt)
            except Unreadable as e:
                problems.append(f"{path.name}:{n}: {sc['id']}: “{text}”: {e}")
                body.append(("    " if open_task else "") + f"// UNREADABLE: {text}")
        if open_task: body.append("});")
        methods.append("    " + "\n    ".join(ann) + f"\n    void {method_name(sc['id'])}(UnifiedPage page) {{\n"
                       + "".join(f"        {b}\n" for b in body) + "    }\n")
    if any("assertThat(" in m for m in methods):
        imports.add("static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat")
    cls = view.title().replace("-", "") + "SpecTest"
    imps = "\n".join(f"import {i};" for i in sorted(imports))
    src = (f"// PROTOTYPE, generated by unified-test-demo/spec-prototype/spec_to_test.py from spec/{path.name}. Do not edit.\n"
           f"package demo.specprototype;\n\nimport demo.*;\n{imps}\n\n@UnifiedSpringBootTest\nclass {cls} {{\n\n"
           + "\n".join(methods) + "}\n")
    OUT.mkdir(parents=True, exist_ok=True)
    (OUT / f"{cls}.java").write_text(src)
    return cls

def main():
    problems = []
    OUT.mkdir(parents=True, exist_ok=True)
    (OUT / "SpecScenario.java").write_text(
        "// PROTOTYPE\npackage demo.specprototype;\n\nimport java.lang.annotation.*;\n\n"
        "/** The id of the Spec Scenario a generated test comes from (ADR 0028). */\n"
        "@Retention(RetentionPolicy.RUNTIME)\n@Target(ElementType.METHOD)\n@interface SpecScenario {\n    String value();\n}\n")
    for f in sorted((HERE / "spec").glob("*.md")):
        print("wrote", write(f, problems))
    print("\nspec checker:", "no problems" if not problems else "")
    for p in problems:
        print("  ✘", p)

main()
