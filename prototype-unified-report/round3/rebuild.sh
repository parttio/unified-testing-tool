#!/bin/sh
# PROTOTYPE (#1030), round 3: B is A with tabs in place of the sections; regenerate both, build them and an index
set -e
cd "$(dirname "$0")"
sed -e "s/const MODE = 'details'/const MODE = 'tabs'/" \
    -e 's|<title>A · Evidence as sections that open together</title>|<title>B · Evidence in tabs</title>|' \
    -e 's|content="Variant 3.s shell[^"]*"|content="The same shell and side panel as A, with the selected step'"'"'s evidence in tabs, one at a time, as in round 2."|' \
    a-details.src.html > b-tabs.src.html
python3 make_data.py "${1:?playwright evidence dir}" "${2:?browserless evidence dir}"
cd build
python3 "${SKILL_DIR:?path to the vaadin-aura-prototyping skill}/scripts/build.py" a-details.src.html b-tabs.src.html -o dist
cp ../index.html dist/
