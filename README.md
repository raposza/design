<!-- Copyright (c) 2026 bentzn -->
<!-- SPDX-License-Identifier: Apache-2.0 -->
# Raposza Design

Author Claude/bentzn
Generated 2026-09-24T08:00:00Z
Updated 2026-12-09T11:02:25Z - the favicon; the exporter's goal export-ico
Updated 2026-12-09T13:15:46Z - four lines: Skills added
Updated 2026-12-21T21:19:46Z - Raposza Verify added; where each version is found; the web jar
Updated 2026-12-24T15:47:47Z - the reset, modern-normalize
Updated 2026-12-25T06:39:21Z - the neutral design

The one design package for Raposza Tech, Raposza Net, Raposza Business,
Raposza Skills and Raposza Verify:
the design tokens, the Inter and Hack fonts, the main Raposza logo and the
favicon.
Product logos and icons stay with their products.

`com.raposza.design:raposza-design`

**THE GUIDELINE IS `GUIDELINE.md`** - how the tokens, the fonts and the icons
are used, in Swing and on the web.

**THERE IS A SECOND, NEUTRAL DESIGN IN THE PACKAGE**, for what is not to look
like Raposza: greys without a hue, one quiet blue, light and dark. Its
guideline is `GUIDELINE_NEUTRAL.md`, and `preview_neutral.html` shows it - open
it from a checkout of the repository.

## Where to get it

Maven Central, group `com.raposza.design`: `raposza-design`, the jar, and
`raposza-design-maven-plugin`, the exporter, always at the same version.
Central has 0.4.0 and every version from 0.6.1 on; 0.5.0 and 0.6.0 are not
there. To build one yourself, `./build.sh` installs both into the local Maven
repository. It needs a JDK 21 or later and Maven 3.9.

## What is in the jar

| path | what |
| --- | --- |
| `META-INF/resources/raposza/tokens.css` | the tokens - THE ONE SOURCE - as CSS custom properties, `--rz-*` |
| `META-INF/resources/raposza/fonts.css` | `@font-face` for Inter and Hack |
| `META-INF/resources/raposza/modern-normalize.css` | the reset, modern-normalize 3.0.1, unmodified, with its licence `LICENSE-modern-normalize.txt` |
| `META-INF/resources/raposza/fonts/` | Inter 4.1 and Hack v3.003: TTF for Swing, WOFF2 for the web, and their licences |
| `META-INF/resources/raposza/logo/raposza_main.svg` | the main logo, SVG |
| `META-INF/resources/raposza/favicon/` | the favicon: `favicon.svg`, and `favicon.ico` and `apple-touch-icon.png` rendered from SVG at build time - `GUIDELINE.md` section 6 |
| `com.raposza.design.Tokens` | the tokens for Java, READ from `tokens.css` at class load |
| `com.raposza.design.UiFonts` | registers the TTF faces with the JVM; `fontMono(size)` |
| `META-INF/resources/raposza/neutral/` | the neutral design, from 0.7.0: `tokens.css` (`--nd-*`), `base.css`, `fonts.css`, and `fonts/` with Bitstream Vera Sans Mono 1.10 and its licence |
| `com.raposza.design.neutral` | `Tokens` and `UiFonts` of the neutral design |

A Spring Boot component serves everything under `META-INF/resources/` from any
jar on its classpath, so a page takes:

```html
<link rel="stylesheet" href="/raposza/modern-normalize.css">
<link rel="stylesheet" href="/raposza/fonts.css">
<link rel="stylesheet" href="/raposza/tokens.css">
```

and a page in the neutral design:

```html
<link rel="stylesheet" href="/raposza/modern-normalize.css">
<link rel="stylesheet" href="/raposza/neutral/fonts.css">
<link rel="stylesheet" href="/raposza/neutral/tokens.css">
<link rel="stylesheet" href="/raposza/neutral/base.css">
```

A Swing application, before its look and feel is set up:

```java
UiFonts.install();
FlatLaf.setPreferredFontFamily(UiFonts.STR_FAMILY_UI);
```

## The web jar

`raposza-design-<version>-web.jar`, beside the jar under the classifier `web`,
is the web half alone, for a site that is not Java - a jar is a zip, and
`unzip` opens it: one directory `raposza/`
with `modern-normalize.css`, `tokens.css`, `fonts.css`, `fonts/` (the WOFF2 files and the licences, no
TTF), `logo/`, `favicon/` and `neutral/`. A site takes it at BUILD time, pinned by version
and checksum, and serves its own copy.

```xml
<dependency>
    <groupId>com.raposza.design</groupId>
    <artifactId>raposza-design</artifactId>
    <version>0.7.0</version>
    <classifier>web</classifier>
</dependency>
```

## The exporter - `raposza-design-maven-plugin`

SVG is the source of every logo and icon; the PNG is made at build time and
never committed. The exporter is a Maven plugin released beside the jar,
`com.raposza.design:raposza-design-maven-plugin`, so its renderer - Apache
Batik - never enters a consumer's dependencies, runtime or shaded jar. One
execution per image, bound to `generate-resources`:

```xml
<plugin>
    <groupId>com.raposza.design</groupId>
    <artifactId>raposza-design-maven-plugin</artifactId>
    <version>0.4.0</version>
    <executions>
        <execution>
            <id>icon</id>
            <goals><goal>export-png</goal></goals>
            <configuration>
                <source>${project.basedir}/src/main/svg/icon.svg</source>
                <target>${project.build.outputDirectory}/icon.png</target>
                <size>512</size>
            </configuration>
        </execution>
    </executions>
</plugin>
```

`source`, `target` and `size` are required. `fonts`, a list of font files, is
registered before rendering. The PNG is RGBA with a transparent ground,
`size` x `size` px.

* **A FONT THAT DOES NOT RESOLVE FAILS THE BUILD**, naming the file and the
  family, instead of falling back to another family silently. The first
  family of every run of text is checked - Batik's default,
  `Arial, Helvetica, sans-serif`, where none is declared. Convert the text
  to paths, or pass the font in `fonts`.
* **VENDOR-PREFIXED CSS IS STRIPPED** before rendering -
  `-inkscape-font-specification` and the like. Batik renders none of it.

**`export-ico`**, from 0.5.0, writes one ICO from one SVG - a favicon. Each
size is rendered as above and stored as a PNG image inside the ICO:

```xml
<execution>
    <id>favicon</id>
    <goals><goal>export-ico</goal></goals>
    <configuration>
        <source>${project.basedir}/src/main/svg/favicon.svg</source>
        <target>${project.build.outputDirectory}/favicon.ico</target>
        <sizes><size>16</size><size>32</size><size>48</size></sizes>
    </configuration>
</execution>
```

`source` and `target` are required. `sizes`, each 1 to 256 px, defaults to
16, 32 and 48; `fonts` is as for `export-png`.

## Build

```
./test.sh                                  # install, prove the tests ran, check the web jar
```

## Licences

The package's own work: Apache License 2.0, `LICENSE`. The fonts and the reset
are NOT under it; they are the upstream release files, unmodified, each under
its own licence:

* Inter 4.1: SIL Open Font License 1.1, `fonts/LICENSE-Inter.txt`.
* Hack v3.003: MIT License, with the Bitstream Vera License for the glyphs
  derived from Bitstream Vera Sans Mono, `fonts/LICENSE-Hack.md`.
* Bitstream Vera Sans Mono 1.10: Bitstream Vera License,
  `neutral/fonts/LICENSE-BitstreamVera.txt`.
* modern-normalize 3.0.1: MIT License, `LICENSE-modern-normalize.txt`.
