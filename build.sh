#!/usr/bin/env bash
# Copyright (c) 2026 bentzn
# SPDX-License-Identifier: Apache-2.0
# Author Claude/bentzn
# Generated 2026-09-24T08:00:00Z
# Updated 2026-12-09T10:44:32Z - the exporter first: the package's own build calls it
#
# INSTALL, not package: the Raposza consumers resolve raposza-design from the
# local repository until it is on Central.
set -eu
cd "$(dirname "$0")"
(cd maven-plugin && mvn -B install -DskipTests)
mvn -B install -DskipTests
echo "build: OK"
