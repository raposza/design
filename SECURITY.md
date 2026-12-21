<!-- Copyright (c) 2026 bentzn -->
<!-- SPDX-License-Identifier: Apache-2.0 -->
# Security

Author Claude/bentzn
Generated 2026-09-25T09:20:00Z

Reviewed 2026-12-21 for 0.6.1

Release class: D - see [Publishing security classes](https://github.com/raposza/raposza#publishing-security-classes)

Reviewed 2026-12-21 for 0.6.0

Reviewed 2026-12-09 for 0.5.0

Reviewed 2026-09-26 for 0.4.0

## What is published

Two artefacts under `com.raposza.design`:

* **`raposza-design`** - a jar of static resources and two classes. It opens
  no socket, listens on no port and reads nothing outside its
  own jar. `Tokens` parses `tokens.css` from its own classpath at class load.
  `UiFonts` reads the font files from its own classpath and registers them
  with the JVM's graphics environment; the JDK's `Font.createFont` may copy
  each one to a temporary file while reading it. No runtime dependencies.
  From 0.5.0 it also carries the favicon - `favicon.svg`, and
  `favicon.ico` and `apple-touch-icon.png` rendered from SVG when the jar is
  built - as static files under `META-INF/resources/raposza/favicon/`.
  From 0.6.1 the same version also has `raposza-design-<version>-web.jar`,
  classifier `web`: the static web files alone, without the classes and the
  TTF fonts. It holds nothing that executes.
* **`raposza-design-maven-plugin`** - runs at BUILD time, inside the
  consumer's Maven. It reads the SVG and any font files the consumer's POM
  names, and writes the one file each execution names - a PNG with
  `export-png`, an ICO with `export-ico` - through a temporary file beside
  it. `export-ico` first renders each size as a PNG into a temporary
  directory of the JVM's temporary-file location, and removes it afterwards.
  It is not part of any consumer's runtime or shipped artefact.

## The web files

`tokens.css`, `fonts.css`, the fonts and the logo are static files. A
component that ships the jar serves them from its own classpath under
`/raposza/`; what serves them, and with what access control, is the
component's. Nothing in them loads from another host.

The fonts are the upstream releases, unmodified: Inter 4.1 and Hack v3.003.

## The exporter's trust boundary

**THE SVG IS TRUSTED INPUT.** It is the consumer's own source file, rendered
by Apache Batik 1.19. Do not point the exporter at an SVG from a source you
would not run code from.

What is limited:

* the XML parser loads no external DTD and resolves no external entity;
* Batik's transcoder does not run `onload` scripts - its default, not
  changed here;
* a reference from the SVG to another resource - an image, a font - is
  subject to Batik's default external-resource policy, not a policy of this
  plugin.

## How a release is built

Before a release every dependency and plugin, the signing plugin included, is
listed with its hash, checked against advisories and approved. The release on
`github.com/raposza/design` starts `.github/workflows/deploy.yml`: every action
pinned by commit, one Maven checked against Apache's SHA-512, the tag held
equal to the version of both POMs, the tests, then a signed upload of both
artefacts to the Maven Central portal. The job waits for the maintainer's
approval before it sees a secret, and the uploads wait in the portal until he
publishes them.

## Reporting a vulnerability

Privately, through the repository's security advisories:
https://github.com/raposza/design/security/advisories/new
