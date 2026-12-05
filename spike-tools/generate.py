#!/usr/bin/env python3
"""Spike, throwaway (#861). Writer + spec checker: a signed-off Behaviour Spec (ADR 0028) → Unified UI Tests.
Lookups are copied from the route sweep's Findable Views (target/spike/sweep/*.txt); a name the sweep doesn't list,
or lists as not unique, falls back to the kind's default filter and is reported.
Usage: generate.py <app> <java package> <evidence dir of recorded walks, for checker suggestions>"""
import difflib, pathlib, re, sys

app, pkg = pathlib.Path(sys.argv[1]), sys.argv[2]
walks = pathlib.Path(sys.argv[3]) if len(sys.argv) > 3 else None
out_dir = app / "src/test/java" / pkg.replace(".", "/")

KINDS = {  # kind words → (Wrapper, default filter)
    "text field": ("UnifiedTextField", "withLabel"), "button": ("UnifiedButton", "withText"),
    "combo box": ("UnifiedComboBox", "withLabel"), "date picker": ("UnifiedDatePicker", "withLabel"),
    "notification": ("UnifiedNotification", "withText"), "grid": ("UnifiedGrid", None),
    "link": ("UnifiedLink", "withText"), "password field": ("UnifiedPasswordField", "withLabel"),
    "email field": ("UnifiedEmailField", "withLabel"), "confirm dialog": ("UnifiedConfirmDialog", None),
}
Q = r"“([^”]*)”"
T = r"((?:text|password|email) field|button|link|combo box|date picker|notification) (?:“([^”]*)”|\(id “([^”]*)”\))"
RULES = [  # (name, regex) over the printed User Step text, after any template scope is taken off the end
    ("fill_date", rf"^fill date picker {Q} with {Q}$"),
    ("fill", rf"^fill {T} with {Q}$"),
    ("choose", rf"^choose {Q} in (combo box) {Q}$"),
    ("click", rf"^click {T}$"),
    ("enabled", rf"^see {T} (enabled|disabled)$"),
    ("dialog_open", r"^see (confirm dialog) open$"),
    ("grid_count", rf"^see grid with row count {Q}$"),
    ("grid_empty", r"^see grid empty$"),
    ("grid_row", rf"^see row where (.+?) is {Q} in grid$"),
    ("path_re", rf"^see path matching {Q}$"),
    ("path", rf"^see path {Q}$"),
    ("invalid", rf"^see {T} invalid$"),
    ("error", rf"^see {T} with error message {Q}$"),
    ("value", rf"^see {T} with value {Q}$"),
    ("count", rf"^see (\d+) (text field)s {Q}$"),
    ("see_no", rf"^see no {T}$"),
    ("see", rf"^see {T}$"),
]

def sweep_lookups():
    table, ambiguous = {}, set()
    for f in (app / "target/spike/sweep").glob("*.txt"):
        for line in f.read_text().splitlines():
            m = re.match(r"^([a-z][a-z -]*?) “([^”]*)”.*?\s{2,}(page\.find\(.*\))\s*$", line)
            if m:
                table[(m.group(1), m.group(2))] = m.group(3)
            elif (n := re.match(r"^([a-z][a-z -]*?) “([^”]*)”.*not unique", line)):
                ambiguous.add((n.group(1), n.group(2)))
    return table, ambiguous

TABLE, AMBIGUOUS = sweep_lookups()
fallbacks = []

def j(s): return '"' + s.replace("\\", "\\\\").replace('"', '\\"') + '"'

SCOPE = ""  # set per step: the findTemplate(..) chain the step runs in

def target(kind, name, tid, imports, where):
    if tid is not None:
        cls = KINDS[kind][0]; imports.add(f"com.vaadin.testing.unified.component.{cls}")
        return (SCOPE or "page.") + f"find({cls}.class).withId({j(tid)})"
    return lookup(kind, name, imports, where)

def lookup(kind, name, imports, where):
    cls, flt = KINDS[kind]
    imports.add(f"com.vaadin.testing.unified.component.{cls}")
    if SCOPE:
        return SCOPE + (f"find({cls}.class).{flt}({j(name)})" if flt else f"find({cls}.class)")
    if (kind, name) in TABLE and (kind, name) not in AMBIGUOUS:
        return TABLE[(kind, name)]
    why = "not unique in the sweep" if (kind, name) in AMBIGUOUS else "not in the sweep"
    fallbacks.append(f"{where}: {kind} “{name}” {why}: default filter {flt}")
    return f"page.find({cls}.class).{flt}({j(name)})" if flt else f"page.find({cls}.class)"

def grid(imports):
    imports.add("com.vaadin.testing.unified.component.UnifiedGrid")
    return "page.find(UnifiedGrid.class)"

TEMPLATES = {}  # display words → (simple class, fully qualified), from the sweep and the source
def templates():
    for f in (app / "target/spike/sweep").glob("*.txt"):
        for line in f.read_text().splitlines():
            if m := re.match(r"^Template <([\w-]+)>\s+.*findTemplate\((\w+)\.class\)", line):
                TEMPLATES[m.group(1).replace("-", " ")] = m.group(2)
            for tag, cls in re.findall(r"Template <([\w-]+)>\s+findTemplate\((\w+)\.class\)", line):
                TEMPLATES[tag.replace("-", " ")] = cls
    fq = {p.stem: ".".join(p.relative_to(app / "src/main/java").with_suffix("").parts) for p in (app / "src/main/java").rglob("*.java")}
    # Templates the sweep never saw open (in a closed dialog): a LitTemplate class's @Tag in the source
    for p in (app / "src/main/java").rglob("*.java"):
        src = p.read_text()
        if "extends LitTemplate" in src and (m := re.search(r'@Tag\("([\w-]+)"\)', src)):
            TEMPLATES.setdefault(m.group(1).replace("-", " "), p.stem)
    return {k: (v, fq.get(v)) for k, v in TEMPLATES.items()}
TEMPLATES = templates()

def split_scope(text, imports):
    """'… in order editor in storefront view' → ('…', 'page.findTemplate(StorefrontView.class).findTemplate(OrderEditor.class).')"""
    chain = []
    while True:
        m = re.match(r"^(.*) in ([a-z][a-z ]*?)$", text)
        if not m or m.group(2) not in TEMPLATES: break
        chain.append(TEMPLATES[m.group(2)]); text = m.group(1)  # stripped from the end: outermost first
    prefix = "page."
    for simple, fq in chain:
        if fq: imports.add(fq)
        prefix += f"findTemplate({simple}.class)."
    return text, (prefix if chain else "")

def statement(text, imports, where):
    global SCOPE
    text, SCOPE = split_scope(text, imports)
    for name, rx in RULES:
        m = re.match(rx, text)
        if not m: continue
        g = m.groups()
        if name == "fill_date":
            imports.add("java.time.LocalDate")
            return f"{lookup('date picker', g[0], imports, where)}.setValue(LocalDate.parse({j(g[1])}));"
        if name == "fill": return f"{target(g[0], g[1], g[2], imports, where)}.setValue({j(g[3])});"
        if name == "choose": return f"{lookup(g[1], g[2], imports, where)}.selectItem({j(g[0])});"
        if name == "click": return f"{target(g[0], g[1], g[2], imports, where)}.click();"
        if name == "enabled": return f"assertThat({target(g[0], g[1], g[2], imports, where)}).{'isEnabled' if g[3] == 'enabled' else 'isDisabled'}();"
        if name == "dialog_open": return f"assertThat({lookup(g[0], None, imports, where)}).isOpen();"
        if name == "grid_count": return f"assertThat({grid(imports)}).hasRowCount({int(g[0])});"
        if name == "grid_empty": return f"assertThat({grid(imports)}).isEmpty();"
        if name == "grid_row": return f"assertThat({grid(imports)}.row().withCellText({j(g[0])}, {j(g[1])})).exists();"
        if name == "path_re": return f"assertThat(page).hasPathMatching({j(g[0])});"
        if name == "path": return f"assertThat(page).hasPath({j(g[0])});"
        if name == "invalid": return f"assertThat({target(g[0], g[1], g[2], imports, where)}).isInvalid();"
        if name == "error": return f"assertThat({target(g[0], g[1], g[2], imports, where)}).hasErrorMessage({j(g[3])});"
        if name == "value": return f"assertThat({target(g[0], g[1], g[2], imports, where)}).hasValue({j(g[3])});"
        if name == "count": return f"assertThat({lookup(g[1], g[2], imports, where)}).hasCount({int(g[0])});"
        if name == "see_no": return f"assertThat({target(g[0], g[1], g[2], imports, where)}).doesNotExist();"
        if name == "see": return f"assertThat({target(g[0], g[1], g[2], imports, where)}).exists();"
    return None

def known_lines():
    lines = set()
    if walks:
        for p in walks.rglob("user-steps.txt"):
            for l in p.read_text().splitlines():
                if (m := re.match(r"^\s+\d+(?:\.\d+)*\s{2}(.*?)(?:\s{3,}.*)?$", l)): lines.add(m.group(1))
    return sorted(lines)

def parse(path):
    scs, cur = [], None
    for n, raw in enumerate(path.read_text().splitlines(), 1):
        s = raw.strip()
        if s.startswith(">"): continue  # Findings
        if m := re.match(r"^## (.+?) \{#([\w.-]+)\}$", s):
            cur = {"title": m.group(1), "id": m.group(2), "head": {}, "items": []}; scs.append(cur)
        elif cur and re.match(r"^(Actor|Opens|Data):", s):
            for part in s.split("·"):
                k, _, v = part.strip().partition(":"); cur["head"][k.strip()] = v.strip()
        elif cur and s.startswith("### "): cur["items"].append(("task", s[4:], n))
        elif cur and s.startswith("- "): cur["items"].append(("step", s[2:], n))
    return scs

def method(sid):
    p = re.split(r"[.-]", sid); return p[0] + "".join(x.title() for x in p[1:])

problems, known = [], known_lines()
out_dir.mkdir(parents=True, exist_ok=True)
(out_dir / "SpecScenario.java").write_text(
    f"// Generated by spike-tools/generate.py (spike #861). The id of the Spec Scenario a test comes from (ADR 0028).\n"
    f"package {pkg};\n\nimport java.lang.annotation.*;\n\n@Retention(RetentionPolicy.RUNTIME)\n@Target(ElementType.METHOD)\n"
    f"@interface SpecScenario {{\n    String value();\n}}\n")
total = 0
for spec in sorted((app / "src/test/spec").glob("*.md")):
    imports = {"com.vaadin.testing.unified.UnifiedPage", "com.vaadin.testing.unified.spring.UnifiedSpringBootTest",
               "org.junit.jupiter.api.DisplayName", "org.junit.jupiter.api.Test",
               "org.springframework.test.annotation.DirtiesContext"}
    methods = []
    for sc in parse(spec):
        total += 1
        body = [f"page.navigate({j(sc['head'].get('Opens', '/').lstrip('/'))});"]
        ann = ""
        if m := re.match(r".*\(([^)]+@[^)]+)\)", sc["head"].get("Actor", "")):
            imports.add("org.springframework.security.test.context.support.WithUserDetails")
            ann = f"    @WithUserDetails({j(m.group(1))})\n"
        if d := sc["head"].get("Data"): body.insert(0, f"page.backendStep({j(d)}, () -> {{ /* set up by hand */ }});")
        task = None
        for kind, text, n in sc["items"]:
            if kind == "task":
                if task: body.append("});")
                body.append(f"page.step({j(text)}, () -> {{"); task = text; continue
            st = statement(text, imports, f"{spec.name}:{n}")
            if st is None:
                sugg = difflib.get_close_matches(text, known, n=1, cutoff=0.6)
                problems.append(f"{spec.name}:{n}: “{text}”: can't read it" + (f"; did you mean: {sugg[0]}" if sugg else ""))
                st = f"// UNREADABLE: {text}"
            body.append(("    " if task else "") + st)
        if task: body.append("});")
        methods.append(f"    @Test\n    @SpecScenario({j(sc['id'])})\n{ann}    @DisplayName({j(sc['title'])})\n"
                       f"    void {method(sc['id'])}(UnifiedPage page) {{\n" + "".join(f"        {b}\n" for b in body) + "    }\n")
    if any("assertThat(" in m for m in methods):
        imports.add("static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat")
    cls = "".join(p.title() for p in spec.stem.split("-")) + "SpecTest"
    src = (f"// Generated by spike-tools/generate.py from src/test/spec/{spec.name} (spike #861). Do not edit: change the spec.\n"
           f"package {pkg};\n\n" + "\n".join(f"import {i};" for i in sorted(imports)) +
           f"\n\n/** Each test starts from a fresh application context: the spec's scenarios change the sample data. */\n"
           f"@UnifiedSpringBootTest\n@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)\nclass {cls} {{\n\n"
           + "\n".join(methods) + "}\n")
    (out_dir / f"{cls}.java").write_text(src); print("wrote", cls)
print(f"\n{total} Spec Scenarios")
print("spec checker:", "every line readable" if not problems else ""); [print("  ✘", p) for p in problems]
print("lookups not taken from the Findable View:", len(fallbacks)); [print("  ·", f) for f in fallbacks]
