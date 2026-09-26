#!/usr/bin/env bash
# Copyright (c) 2026 bentzn
# SPDX-License-Identifier: Apache-2.0
# Author Claude/bentzn
# Generated 2026-09-24T08:00:00Z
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

# the exporter - its own artefact, its own check
bash maven-plugin/test.sh
echo "test: OK"
