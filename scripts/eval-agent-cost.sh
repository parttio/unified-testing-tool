#!/usr/bin/env bash
# Pilot for #906: runs scripts/eval-writing-skill.sh in each variant RUNS times and lists the run directories in
# target/agent-cost/<timestamp>/runs.tsv (variant, repeat, run dir); scripts/agent_cost_report.py summarises them.
#   with-skill        the skill installed, the repository's Unified UI Tests in reach (the harness as it was)
#   no-skill          no skill, examples in reach
#   no-examples+skill the skill, but no Unified UI Test anywhere in the worktree (an application adopting the API)
#   no-examples       neither
set -uo pipefail
cd "$(dirname "$0")/.."
runs=${RUNS:-2}
out="target/agent-cost/$(date +%Y%m%d-%H%M%S)"; mkdir -p "$out"
declare -A flags=([with-skill]="" [no-skill]="--no-skill" [no-examples+skill]="--no-examples" [no-examples]="--no-examples --no-skill")
for r in $(seq 1 "$runs"); do
  for v in no-examples no-examples+skill no-skill with-skill; do
    echo "== run $r, $v"
    scripts/eval-writing-skill.sh ${flags[$v]} --playwright-executable "${PLAYWRIGHT_EXECUTABLE:-/opt/pw-browsers/chromium}" >"$out/$v-$r.log" 2>&1
    printf '%s\t%s\t%s\n' "$v" "$r" "$(ls -td target/skill-eval-writing/*/ | head -1)" >>"$out/runs.tsv"
  done
done
echo "$out"
