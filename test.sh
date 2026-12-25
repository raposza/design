#!/usr/bin/env bash
# Copyright (c) 2026 bentzn
# SPDX-License-Identifier: Apache-2.0
# Author Claude/bentzn
# Generated 2026-09-24T08:00:00Z
# Updated 2026-12-09T10:44:32Z - the exporter first: the package's own build calls it
# Updated 2026-12-21T21:19:46Z - the entries of the web jar
# Updated 2026-12-24T15:47:47Z - the reset among them
# Updated 2026-12-25T06:39:21Z - the neutral design's files among them
#
# The one-command all-green check, and the install. Same shape as Raposza
# OIDC's test.sh: a green build does not prove the tests ran, so the surefire
# reports are deleted first and the EXECUTED count must be non-zero.
#
# THE FONTS ARE COMMITTED to the repository, unmodified from their upstream
# releases, with their licences. Refused here if they are missing rather than
# discovered as a missing resource halfway through the tests.
set -eu
cd "$(dirname "$0")"

DIR_FONTS=src/main/resources/META-INF/resources/raposza/fonts
if [ ! -f "$DIR_FONTS/Inter-Regular.ttf" ] || [ ! -f "$DIR_FONTS/hack-regular.woff2" ]; then
    echo "FAIL: no fonts in $DIR_FONTS - they are committed to the repository; restore them from git" >&2
    exit 1
fi

# the exporter - its own artefact, its own check - first, because the
# package's build calls the installed exporter
bash maven-plugin/test.sh

rm -rf target/surefire-reports
mvn -B install

echo
dir=target/surefire-reports
if [ ! -d "$dir" ]; then
    echo "FAIL: no surefire reports - the tests did not run"
    echo "test: FAILED"
    exit 1
fi
cnt_total=$(grep -ho 'tests="[0-9]*"' "$dir"/TEST-*.xml 2>/dev/null |
            sed 's/[^0-9]//g' | awk '{s+=$1} END {print s+0}')
cnt_skip=$(grep -ho 'skipped="[0-9]*"' "$dir"/TEST-*.xml 2>/dev/null |
           sed 's/[^0-9]//g' | awk '{s+=$1} END {print s+0}')
cnt_run=$((cnt_total - cnt_skip))
if [ "$cnt_run" -eq 0 ]; then
    echo "FAIL: $cnt_total tests reported, NONE executed"
    echo "test: FAILED"
    exit 1
fi
echo "ran: raposza-design - $cnt_run executed, $cnt_skip skipped"

# the web jar: what a page takes is in it, every font fonts.css names, the
# licences, the neutral design's files, and no TTF of Inter or Hack
ver=$(sed -n 's:^    <version>\(.*\)</version>$:\1:p' pom.xml | head -1)
lst_entry=$(jar --list --file "target/raposza-design-$ver-web.jar")
lst_font=$(sed -n 's/.*url("\(fonts\/[^"]*\)").*/\1/p' target/classes/META-INF/resources/raposza/fonts.css)
lst_font_neutral=$(sed -n 's/.*url("\(fonts\/[^"]*\)").*/neutral\/\1/p' target/classes/META-INF/resources/raposza/neutral/fonts.css)
if [ -z "$lst_font" ] || [ -z "$lst_font_neutral" ]; then
    echo "FAIL: fonts.css or neutral/fonts.css names no font"
    exit 1
fi
for name in modern-normalize.css LICENSE-modern-normalize.txt tokens.css fonts.css logo/raposza_main.svg favicon/favicon.svg favicon/favicon.ico \
        favicon/apple-touch-icon.png fonts/LICENSE-Inter.txt fonts/LICENSE-Hack.md $lst_font \
        neutral/fonts.css neutral/tokens.css neutral/base.css neutral/fonts/LICENSE-BitstreamVera.txt \
        $lst_font_neutral; do
    if ! printf '%s\n' "$lst_entry" | grep -qxF "raposza/$name"; then
        echo "FAIL: the web jar holds no raposza/$name"
        exit 1
    fi
done
if printf '%s\n' "$lst_entry" | grep -q '^raposza/fonts/.*\.ttf$'; then
    echo "FAIL: the web jar holds a TTF of Inter or Hack"
    exit 1
fi
echo "web jar: $(printf '%s\n' "$lst_entry" | grep -vc '/$') files checked"
echo "test: OK"
