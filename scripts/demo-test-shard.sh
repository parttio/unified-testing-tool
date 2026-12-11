#!/usr/bin/env bash
# Prints the include patterns of one shard of the demo's test classes, one per line, for Surefire's
# -Dsurefire.includesFile: tests.yml runs the demo's tests on Playwright and on Selenium in several shards at once.
# The test classes are those Surefire runs by default (Test*, *Test, *Tests, *TestCase), sorted by name and dealt out
# in turn, so each class is in exactly one shard and a new test class lands in one without a change here. A nested
# class runs with its top-level class, as it does without shards. The demo's groups still apply.
#
#   scripts/demo-test-shard.sh <shard, from 1> <shards> [test sources dir]
set -euo pipefail

shard="${1:?usage: $0 <shard, from 1> <shards> [test sources dir]}"
shards="${2:?usage: $0 <shard, from 1> <shards> [test sources dir]}"
dir="${3:-unified-test-demo/src/test/java}"

if ! [[ "$shard" =~ ^[1-9][0-9]*$ && "$shards" =~ ^[1-9][0-9]*$ ]] || [ "$shard" -gt "$shards" ]; then
    echo "not a shard: $shard of $shards" >&2
    exit 2
fi

found=$(cd "$dir" && find . -type f \( -name 'Test*.java' -o -name '*Test.java' -o -name '*Tests.java' \
    -o -name '*TestCase.java' \) | sed 's|^\./||' | LC_ALL=C sort)
[ -n "$found" ] || { echo "no test classes in $dir" >&2; exit 1; }

awk -v shard="$shard" -v shards="$shards" '(NR - 1) % shards == shard - 1' <<<"$found"
