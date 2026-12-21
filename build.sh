#!/usr/bin/env bash
# Copyright (c) 2026 bentzn
# SPDX-License-Identifier: Apache-2.0
# Author Claude/bentzn
# Generated 2026-09-24T08:00:00Z
# Updated 2026-12-09T10:44:32Z - the exporter first: the package's own build calls it
# Updated 2026-12-21T20:17:20Z - the web half as a zip, web-zip.sh
#
# INSTALL, not package: the Raposza consumers resolve raposza-design from the
# local repository until it is on Central.
set -eu
cd "$(dirname "$0")"
(cd maven-plugin && mvn -B install -DskipTests)
mvn -B install -DskipTests
bash web-zip.sh
echo "build: OK"
