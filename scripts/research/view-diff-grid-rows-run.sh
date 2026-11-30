#!/bin/bash
# PROTOTYPE #807, throwaway: runs the demo's grid tests with the row-by-row grid View Diff prototype on, one tool and
# configuration at a time, never in parallel. Outputs land in docs/research/view-diff-grid-rows-prototype/.
# Usage: scripts/research/view-diff-grid-rows-run.sh [chrome executable]
W=$(cd "$(dirname "$0")/../.." && pwd)
D=$W/docs/research/view-diff-grid-rows-prototype
CHROME=${1:-/usr/bin/google-chrome}
T=GridTest,GridInteractionTest,EditPersonUnifiedTest,EditPersonMigratedTest,EditPersonBrowserlessMigratedTest,EditPersonDramafinderMigratedTest,EditPersonDramafinder1MigratedTest,ItemsViewTest,ItemsEvidenceTest,PerfViewsTest,UserStepsTest,UserStepsFilesTest,FailureMessagesTest
PW="-Dvaadin.testing.tool=playwright -Dvaadin.testing.playwright.executable=$CHROME"
mkdir -p "$D"
cd "$W/unified-test-demo" || exit 1
run() {
  name=$1; shift; tool=$1; shift
  rm -f "$D/$name".csv "$D/$name".txt
  start=$(date +%s)
  mvn -o test -Dtest=$T -Dsurefire.failIfNoSpecifiedTests=false $tool "-DargLine=-Dgridrows.out=$D/$name $*" \
    > "$D/$name.mvn.log" 2>&1
  echo "$name $(( $(date +%s) - start ))s $(grep -E '^\[(INFO|WARNING|ERROR)\] Tests run:' "$D/$name.mvn.log" | tail -1)" >> "$D/runs.txt"
}
run browserless-fv "" -Dgridrows.fv=true
run browserless ""
run playwright-pergrid-rawkeys "$PW" -Dgridrows.fv=true -Dgridrows.rekey=false
run playwright-page "$PW" -Dgridrows.fv=true -Dgridrows.batch=page
run playwright-page-nofv "$PW" -Dgridrows.batch=page
echo done >> "$D/runs.txt"
