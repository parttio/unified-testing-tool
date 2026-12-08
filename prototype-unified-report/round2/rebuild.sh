#!/bin/sh
# PROTOTYPE (#1030): regenerate the data and build the three pages and the compare page
set -e
cd "$(dirname "$0")"
python3 make_data.py "${1:?playwright evidence dir}" "${2:?browserless evidence dir}"
cd build
python3 "${SKILL_DIR:?path to the vaadin-aura-prototyping skill}/scripts/build.py" 1-dialog.src.html 2-storyboard.src.html 3-focus.src.html \
  -o dist --compare unified-report-variants.html --title "Unified Report, round 2"
