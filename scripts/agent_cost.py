#!/usr/bin/env python3
"""What one `claude -p --output-format stream-json --verbose` run cost (#906): tokens, turns, tool calls by tool,
Maven test runs, files read, whether the agent read the skill, wall-clock. Prints JSON."""
import json, re, sys, collections
tools, reads, mvn_tests, skill_read, result = collections.Counter(), set(), 0, False, {}
for line in open(sys.argv[1], errors="replace"):
    try: e = json.loads(line)
    except ValueError: continue
    if e.get("type") == "assistant":
        for c in e.get("message", {}).get("content", []):
            if c.get("type") != "tool_use": continue
            n, i = c.get("name"), c.get("input", {})
            tools[n] += 1
            if n == "Read": reads.add(i.get("file_path", ""))
            if n == "Bash":  # files shown with cat, head, tail, sed, less count as read
                for seg in re.split(r"[;&|]+", i.get("command", "")):
                    w = seg.split()
                    if w and w[0] in ("cat", "head", "tail", "sed", "less", "more"):
                        reads.update(x for x in w[1:] if re.search(r"\.(java|md|xml|properties|ts|html|json|txt)$", x))
            if n == "Skill" or "SKILL.md" in json.dumps(i): skill_read = True
            if n == "Bash" and "mvn" in i.get("command", "") and " test" in i.get("command", ""): mvn_tests += 1
    elif e.get("type") == "result": result = e
u = result.get("usage", {})
print(json.dumps({
    "input_tokens": u.get("input_tokens", 0) + u.get("cache_read_input_tokens", 0) + u.get("cache_creation_input_tokens", 0),
    "output_tokens": u.get("output_tokens", 0),
    "cost_usd": result.get("total_cost_usd"), "turns": result.get("num_turns"),
    "duration_s": round((result.get("duration_ms") or 0) / 1000), "tool_calls": sum(tools.values()),
    "tools": dict(tools), "test_runs": mvn_tests, "files_read": len(reads), "read_skill": skill_read,
    "models": list(result.get("modelUsage", {}).keys()), "is_error": result.get("is_error")}))
