<!-- Copyright (c) 2026 bentzn -->
<!-- SPDX-License-Identifier: Apache-2.0 -->
# Raposza Design

Author Claude/bentzn
Generated 2026-09-24T08:00:00Z

The one design package for Raposza Tech, Raposza Net and Raposza Business:
the design tokens, the Inter and Hack fonts, and the main Raposza logo.
Product logos and icons stay with their products.

`com.raposza.design:raposza-design`

**THE GUIDELINE IS `GUIDELINE.md`** - how the tokens, the fonts and the icons
are used, in Swing and on the web.

## What is in the jar

| path | what |
| --- | --- |
| `META-INF/resources/raposza/tokens.css` | the tokens - THE ONE SOURCE - as CSS custom properties, `--rz-*` |
| `META-INF/resources/raposza/fonts.css` | `@font-face` for Inter and Hack |
| `META-INF/resources/raposza/fonts/` | Inter 4.1 and Hack v3.003: TTF for Swing, WOFF2 for the web, and their licences |
| `META-INF/resources/raposza/logo/raposza_main.svg` | the main logo, SVG |
| `com.raposza.design.Tokens` | the tokens for Java, READ from `tokens.css` at class load |
| `com.raposza.design.UiFonts` | registers the TTF faces with the JVM; `fontMono(size)` |

A Spring Boot component serves everything under `META-INF/resources/` from any
jar on its classpath, so a page takes:

```html
<link rel="stylesheet" href="/raposza/fonts.css">
<link rel="stylesheet" href="/raposza/tokens.css">
```

A Swing application, before its look and feel is set up:

```java
UiFonts.install();
FlatLaf.setPreferredFontFamily(UiFonts.STR_FAMILY_UI);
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

## Build

```
./test.sh                                  # install, and prove the tests ran
```

## Licences

The package's own work: Apache License 2.0, `LICENSE`. The fonts are NOT under
it; they are the upstream release files, unmodified, each under its own licence:

* Inter 4.1: SIL Open Font License 1.1, `fonts/LICENSE-Inter.txt`.
* Hack v3.003: MIT License, with the Bitstream Vera License for the glyphs
  derived from Bitstream Vera Sans Mono, `fonts/LICENSE-Hack.md`.
