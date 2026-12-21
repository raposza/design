#!/usr/bin/env bash
# Copyright (c) 2026 bentzn
# SPDX-License-Identifier: Apache-2.0
# Author Claude/bentzn
# Generated 2026-09-24T08:00:00Z
# Updated 2026-12-09T10:44:32Z - the exporter first: the package's own build calls it
# Updated 2026-12-21T20:17:20Z - the entries of the web zip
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

# the web zip: what a page takes is in it, every font fonts.css names, both
# licences, and no TTF
bash web-zip.sh
ver=$(sed -n 's:^    <version>\(.*\)</version>$:\1:p' pom.xml | head -1)
lst_entry=$(jar --list --file "target/raposza-design-$ver-web.zip")
lst_font=$(sed -n 's/.*url("\(fonts\/[^"]*\)").*/\1/p' target/classes/META-INF/resources/raposza/fonts.css)
if [ -z "$lst_font" ]; then
    echo "FAIL: fonts.css names no font"
    exit 1
fi
for name in tokens.css fonts.css logo/raposza_main.svg favicon/favicon.svg favicon/favicon.ico \
        favicon/apple-touch-icon.png fonts/LICENSE-Inter.txt fonts/LICENSE-Hack.md $lst_font; do
    if ! printf '%s\n' "$lst_entry" | grep -qxF "raposza/$name"; then
        echo "FAIL: the web zip holds no raposza/$name"
        exit 1
    fi
done
if printf '%s\n' "$lst_entry" | grep -q '\.ttf$'; then
    echo "FAIL: the web zip holds a TTF"
    exit 1
fi
echo "web zip: $(printf '%s\n' "$lst_entry" | grep -vc '/$') files checked"
echo "test: OK"
