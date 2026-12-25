<!-- Copyright (c) 2026 bentzn -->
<!-- SPDX-License-Identifier: Apache-2.0 -->
# Changelog

Author Claude/bentzn
Generated 2026-12-21T20:17:45Z

`raposza-design` and `raposza-design-maven-plugin` are released together, at
the same version.

## 0.7.0 - 2026-12-25

* A second, unbranded design in `raposza-design`, for the web and Swing: tokens
  for light and dark, base styles and Bitstream Vera Sans Mono under
  `/raposza/neutral/`, `Tokens` and `UiFonts` in `com.raposza.design.neutral`.
  Its guideline is `GUIDELINE_NEUTRAL.md`.
* The web files carry one reset, modern-normalize 3.0.1, which a page loads
  first: `/raposza/modern-normalize.css`. `GUIDELINE.md` sections 2 and 3 say
  what a page sets after it, so that its column keeps its width and its text
  its line height.
* The exporter refuses a target that is not a file by name, where it ended in a
  NullPointerException.
* The Raposza design's tokens, fonts, logo and favicon are those of 0.6.1.

## 0.6.1 - 2026-12-21

* On Maven Central, as is every version from here on, with sources, javadoc
  and signatures.
* The web half is a jar, `raposza-design-0.6.1-web.jar`, classifier `web`, in
  place of 0.6.0's zip. It holds the same files.
* The tokens, the fonts, the guideline and the exporter are those of 0.6.0.

## 0.6.0 - 2026-12-21

* New token `--rz-page-width` (1120px), `Tokens.N_PAGE_WIDTH`: a web page is
  one centred column of limited width.
* New token `--rz-font-size-web` (14px), `Tokens.N_FONT_SIZE_WEB`: the body
  text of a web page. Swing keeps 13 px.
* Tabs are underlined everywhere, on the web and in Swing: new tokens
  `--rz-tab-height` (34px) and `--rz-tab-underline` (2px),
  `Tokens.N_TAB_HEIGHT` and `Tokens.N_TAB_UNDERLINE`.
* `GUIDELINE.md` sets the interface icon rules: 24 px grid, 2 px round stroke,
  one colour, shown at 16, 20, 24 or 32 px, `icon_<name>.svg`.
* No product keeps colours of its own: the Workbench's are retired in favour
  of the tokens.
* New artefact `raposza-design-0.6.0-web.zip`, classifier `web`: the web half
  alone, for a site that takes no jar.
* The source is on GitHub again: https://github.com/raposza/design.
* The exporter renders as before; its build takes a fixed `plexus-utils`.

## 0.5.0 - 2026-12-09

* The favicon for every site: `favicon.svg`, with `favicon.ico` and
  `apple-touch-icon.png` rendered at build time.
* The exporter's goal `export-ico`: one ICO from one SVG.

## 0.4.0 - 2026-09-26

* First release: the tokens, the Inter and Hack fonts, the main logo, the
  guideline, and the exporter with the goal `export-png`.
