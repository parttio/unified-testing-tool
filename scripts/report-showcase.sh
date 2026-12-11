#!/usr/bin/env bash
# Builds sample data for the Unified Report from demo.ReportShowcaseTest (passes, failures, Findings) and opens it.
#
#   scripts/report-showcase.sh            # all runs + comparison
#   scripts/report-showcase.sh live       # live mode: a Replay held before the failing step, in a visible browser
#
# Output: unified-test-demo/target/showcase/{browserless,playwright,playwright-phone,comparison}/report.html
set -uo pipefail
cd "$(dirname "$0")/.."
DEMO=unified-test-demo
OUT=target/showcase
COMMON=(-q -pl "$DEMO" test -Dtest=ReportShowcaseTest -Dreport.showcase=true -Dsurefire.failIfNoSpecifiedTests=false
        -Dvaadin.testing.timeout=3s -Dvaadin.testing.user-steps.log=none)

if [[ "${1:-}" == live ]]; then
  # Holds before User Step 5 (the failing assertion); the console page opens as the Unified Report in live mode.
  exec mvn -pl "$DEMO" test -Dtest='ReportShowcaseTest#failsOnWrongText' -Dreport.showcase=true \
    -Dvaadin.testing.tool=playwright -Dvaadin.testing.replay.step=5 \
    -Dvaadin.testing.evidence-dir="$OUT/playwright"
fi

mvn -q install -DskipTests -pl "$DEMO" -am || exit 1

echo "1/4 Browserless, a snapshot (component tree) per step"
mvn "${COMMON[@]}" -Dvaadin.testing.tool=browserless -Dvaadin.testing.user-steps.snapshots=true \
  -Dvaadin.testing.evidence-dir="$OUT/browserless"

echo "2/4 Playwright: screenshots, video, trace, layout checks, compared with Browserless, Changed in this PR"
mvn "${COMMON[@]}" -Dvaadin.testing.tool=playwright -Dvaadin.testing.user-steps.snapshots=true \
  -Dvaadin.testing.video=on -Dvaadin.testing.playwright.trace=on -Dvaadin.testing.layout-checks=on \
  -Dvaadin.testing.user-steps.compare-dir="$OUT/browserless" -Dvaadin.testing.user-steps.changed-since=origin/main \
  -Dvaadin.testing.evidence-dir="$OUT/playwright"

echo "3/4 Playwright at a phone Viewport"
mvn "${COMMON[@]}" -Dvaadin.testing.tool=playwright -Dvaadin.testing.viewport=phone:375x667 \
  -Dvaadin.testing.user-steps.snapshots=true -Dvaadin.testing.layout-checks=on -Dvaadin.testing.layout-checks.screenshots=on \
  -Dvaadin.testing.evidence-dir="$OUT/playwright-phone"

echo "4/4 CompareRuns: Compare + Viewports views"
CP_FILE="$(mktemp)"
mvn -q -pl "$DEMO" dependency:build-classpath -Dmdep.outputFile="$CP_FILE" -Dmdep.includeScope=test >/dev/null
(cd "$DEMO" && java -cp "target/classes:$(cat "$CP_FILE")" com.vaadin.testing.unified.report.CompareRuns \
  --out "$OUT/comparison" "$OUT/browserless" "$OUT/playwright" "$OUT/playwright-phone" >/dev/null)
rm -f "$CP_FILE"

for r in browserless playwright playwright-phone comparison; do echo "  $PWD/$DEMO/$OUT/$r/report.html"; done
[[ -z "${NO_OPEN:-}" ]] && command -v open >/dev/null && open "$DEMO/$OUT/playwright/report.html" "$DEMO/$OUT/comparison/report.html"
