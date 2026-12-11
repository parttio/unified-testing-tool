#!/usr/bin/env bash
# Prints which of tests.yml's browser jobs a run needs, as `playwright=`, `selenium=` and `parity=` lines (true or
# false), for its `changes` job. Browserless runs on every change; the browser jobs take longer, so a pull request
# runs only those its change can break:
#
#   - Playwright: a change to unified-test-playwright
#   - Selenium (on Chrome and on Firefox): a change to unified-test-selenium
#   - the Parity Checks: a change to unified-test-vaadin8, unified-test-vaadin8-app or unified-test-parity
#   - all of them: a change to the build (the root pom.xml, unified-test-bom), to this workflow or to its scripts,
#     or a pull request labelled "full-ci"
#
# Every other run (a push to main, the nightly run, a manual run, a merge queue) runs all of them, and so does a run
# that can't tell what changed. Documentation only (code=false from changes-beyond-docs.sh): none.
#
#   scripts/browser-jobs.sh <event name> <base commit> <code: true|false> <full-ci label: true|false>
set -uo pipefail

event="$1"
base="${2:-}"
code="${3:-true}"
full_label="${4:-false}"

say() {
    echo "playwright=$1"
    echo "selenium=$2"
    echo "parity=$3"
}

if [[ "$code" != "true" ]]; then
    say false false false
    exit 0
fi
if [[ "$event" != "pull_request" || "$full_label" == "true" ]] || [[ -z "$base" || "$base" =~ ^0+$ ]] \
    || ! files=$(git diff --name-only "$base" HEAD 2>/dev/null); then
    say true true true
    exit 0
fi

touches() {
    grep -qE "$1" <<<"$files"
}

if touches '^(pom\.xml|unified-test-bom/|\.github/workflows/tests\.yml|scripts/(browser-jobs|changes-beyond-docs|demo-test-shard|download-base-user-steps|failed-test-classes)\.sh)'; then
    say true true true
    exit 0
fi

playwright=false
selenium=false
parity=false
touches '^unified-test-playwright/' && playwright=true
touches '^unified-test-selenium/' && selenium=true
touches '^unified-test-(vaadin8|vaadin8-app|parity)/' && parity=true
# the Parity Checks run the migrated side on Playwright and on Selenium
[[ "$playwright" == "true" || "$selenium" == "true" ]] && parity=true
say "$playwright" "$selenium" "$parity"
