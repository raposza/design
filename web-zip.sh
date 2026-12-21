#!/usr/bin/env bash
# Copyright (c) 2026 bentzn
# SPDX-License-Identifier: Apache-2.0
# Author Claude/bentzn
# Generated 2026-12-21T20:17:20Z
#
# The web half of the package as a zip, for a site that takes no jar:
# target/raposza-design-<version>-web.zip, holding raposza/ with tokens.css,
# fonts.css, fonts/, logo/ and favicon/. Called by build.sh and test.sh after
# the package is built, because the ICO and the touch icon are rendered then.
#
# THE TTF FILES ARE LEFT OUT: only Swing reads them; fonts.css names the WOFF2.
# Made with the JDK's own jar tool, so the build takes no further plugin.
set -eu
cd "$(dirname "$0")"

ver=$(sed -n 's:^    <version>\(.*\)</version>$:\1:p' pom.xml | head -1)
if [ -z "$ver" ]; then
    echo "FAIL: no version in pom.xml" >&2
    exit 1
fi
dir_src=target/classes/META-INF/resources/raposza
if [ ! -f "$dir_src/favicon/favicon.ico" ]; then
    echo "FAIL: $dir_src holds no rendered favicon - build the package first" >&2
    exit 1
fi

zip="target/raposza-design-$ver-web.zip"
rm -rf target/web "$zip"
mkdir -p target/web
cp -R "$dir_src" target/web/raposza
rm -f target/web/raposza/fonts/*.ttf
jar --create --no-manifest --file "$zip" -C target/web raposza
echo "web zip: $zip"
