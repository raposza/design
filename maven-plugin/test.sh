#!/usr/bin/env bash
# Copyright (c) 2026 bentzn
# SPDX-License-Identifier: Apache-2.0
# Author Claude/bentzn
# Generated 2026-09-25T09:00:00Z
# Updated 2026-12-09T10:44:32Z - the consumer build also writes an ICO of two images
#
# The plugin's all-green check, and its install. Called by ../test.sh.
#
# Three things, each able to fail:
#   1. the unit tests, and the EXECUTED count must be non-zero;
#   2. a real consumer build, in a temporary directory, renders the main logo
#      through the INSTALLED plugin - bound to generate-resources, no manual
#      step - and the files it writes are a PNG and an ICO of two images;
#   3. the same consumer given a text in a family that does not exist must
#      FAIL, and the failure must name the file and the family.
set -eu
cd "$(dirname "$0")"

rm -rf target/surefire-reports
mvn -B install

dir=target/surefire-reports
if [ ! -d "$dir" ]; then
    echo "FAIL: no surefire reports - the plugin tests did not run"
    exit 1
fi
cnt_total=$(grep -ho 'tests="[0-9]*"' "$dir"/TEST-*.xml 2>/dev/null |
            sed 's/[^0-9]//g' | awk '{s+=$1} END {print s+0}')
cnt_skip=$(grep -ho 'skipped="[0-9]*"' "$dir"/TEST-*.xml 2>/dev/null |
           sed 's/[^0-9]//g' | awk '{s+=$1} END {print s+0}')
cnt_run=$((cnt_total - cnt_skip))
if [ "$cnt_run" -eq 0 ]; then
    echo "FAIL: $cnt_total plugin tests reported, NONE executed"
    exit 1
fi

ver=$(sed -n 's:^    <version>\(.*\)</version>$:\1:p' pom.xml | head -1)
dir_it=$(mktemp -d)
trap 'rm -rf "$dir_it"' EXIT
cp src/it/consumer/pom.xml "$dir_it/pom.xml"

mvn -B -q -f "$dir_it/pom.xml" generate-resources -Draposza.plugin.version="$ver" \
    -Dsvg="$(pwd)/../src/main/resources/META-INF/resources/raposza/logo/raposza_main.svg"
png="$dir_it/target/classes/logo.png"
if [ ! -s "$png" ]; then
    echo "FAIL: the consumer build wrote no $png"
    exit 1
fi
sig=$(head -c 8 "$png" | od -An -tx1 | tr -d ' \n')
if [ "$sig" != "89504e470d0a1a0a" ]; then
    echo "FAIL: $png is not a PNG - signature $sig"
    exit 1
fi
ico="$dir_it/target/classes/favicon.ico"
if [ ! -s "$ico" ]; then
    echo "FAIL: the consumer build wrote no $ico"
    exit 1
fi
head_ico=$(head -c 6 "$ico" | od -An -tx1 | tr -d ' \n')
if [ "$head_ico" != "000001000200" ]; then
    echo "FAIL: $ico is not an ICO of two images - header $head_ico"
    exit 1
fi

printf '%s' '<svg xmlns="http://www.w3.org/2000/svg" width="64" height="64"><text x="0" y="40" style="font-family:RaposzaNoSuchFamily">A</text></svg>' > "$dir_it/nofont.svg"
set +e
out=$(mvn -B -f "$dir_it/pom.xml" generate-resources -Draposza.plugin.version="$ver" -Dsvg="$dir_it/nofont.svg" 2>&1)
rc=$?
set -e
if [ "$rc" -eq 0 ]; then
    echo "FAIL: a family that does not exist did NOT fail the consumer build"
    exit 1
fi
if ! printf '%s' "$out" | grep -q 'nofont.svg.*RaposzaNoSuchFamily'; then
    echo "FAIL: the consumer build failed, but not naming the file and the family:"
    printf '%s\n' "$out" | grep -E 'ERROR|BUILD' | head -20
    exit 1
fi

echo "ran: raposza-design-maven-plugin $ver - $cnt_run executed, $cnt_skip skipped;" \
     "consumer build wrote a PNG and an ICO; a missing family failed it by name"
