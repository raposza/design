<!-- Copyright (c) 2026 bentzn -->
<!-- SPDX-License-Identifier: Apache-2.0 -->
# Neutral design guideline

Author Claude/bentzn
Generated 2026-12-24T15:50:48Z
Updated 2026-12-25T06:39:21Z - part of raposza-design: the paths and the package

A plain, modern look for any interface that should carry no brand: web pages
and Swing applications. `preview_neutral.html` shows it, light and dark.


## 1. Principles

1. **Grey does the work.** Hierarchy comes from space, size and weight. The
   greys have no hue.
2. **Colour means something, or it is not there.** One quiet blue for links and
   keyboard focus; green, amber and red for status. Nothing is coloured to
   decorate.
3. **Colour is never the only signal.** A status has its word beside the dot;
   an error has its message under the field.
4. **Minimal, not bare.** Fields and buttons have visible outlines, cards have
   a border, corners are slightly round. What helps the reader stays.
5. **Flat.** No gradients. No shadows, except under what floats: a menu, a
   dialog.
6. **One primary button per view.** It is filled with ink. Every other button
   is outlined or quiet.
7. **No brand.** No logo, no product name, no brand colour. A product that has
   a brand puts its logo in the top bar and changes nothing else.


## 2. Taking it on the web

Load order, always these and always in this order:

| # | File | What |
| --- | --- | --- |
| 1 | `/raposza/modern-normalize.css` | the reset - section 3 |
| 2 | `/raposza/neutral/fonts.css` | Bitstream Vera Sans Mono |
| 3 | `/raposza/neutral/tokens.css` | every value, as `--nd-*` |
| 4 | `/raposza/neutral/base.css` | the elements: text, buttons, fields, tables, tabs, cards |
| 5 | the page's own | layout only |

They are in `raposza-design`: a Java web component serves them from the jar, any
other site takes the web jar at build time. Every application carries its own
copy and loads nothing from another host. A page's own style sheet uses the tokens and never writes a
colour, font or radius as a literal.


## 3. The reset

**`modern-normalize` 3.0.1, AND NO OTHER.** Browsers disagree on box sizing,
body margin, form fonts and monospace size; without a reset each page corrects
that again, differently.

* It is used unmodified, with its licence (MIT) beside it. sha256
  `b4ad31da9b1b17de182a08e4c39159496574d90a82464c6d5afeda7133f0e110`.
* It evens out the differences and leaves the useful defaults, so a list still
  looks like a list. A reset that removes everything has to be built up again.
* What it leaves - heading and paragraph margins, line height - `base.css`
  sets. No second reset is added, and none is written by hand.
* Swing needs none.


## 4. Tokens

`tokens.css` is the one source; the values are not repeated here.

| Token | Use |
| --- | --- |
| `--nd-bg` | page and window background |
| `--nd-surface` | cards, fields, tables |
| `--nd-subtle` | hover, selected row, behind code |
| `--nd-border` | cards and separators |
| `--nd-border-control` | fields and buttons; the dot of a status with no colour |
| `--nd-fg`, `--nd-fg-muted`, `--nd-fg-disabled` | text, secondary text, disabled text |
| `--nd-ink`, `--nd-on-ink` | primary button, line under the selected tab, ticked box; the text on it |
| `--nd-accent` | links and keyboard focus, nothing else |
| `--nd-ok`, `--nd-warn`, `--nd-bad` | status; `--nd-bad` also for errors and destructive actions |

**Contrast.** Text, muted text, links and status colours have at least 4.5:1
on all three backgrounds in both themes; the outline of a control has at least
3:1. `NeutralTokensTest` measures it. Disabled text is exempt.

**Themes.** Light and dark are equal. Each colour token holds both; the theme
follows the system, and `color-scheme` on an element fixes it.

**Type.** Arial for text, Bitstream Vera Sans Mono for code. Arial is the
system's own and no file of it is carried; Liberation Sans, which has the same
widths, stands in on a Linux machine without it. Vera Sans Mono is carried. It
runs wide, so code is set at 0.9 of the text around it. 14 px on the web, 13 px
in Swing, line height 1.5. Two weights: 400 and 700. Text is set at most `--nd-text-width`
wide. No all-capitals labels.

**Space.** Steps of 4 px: 4, 8, 12, 16, 24, 40. When in doubt, the larger one.


## 5. Elements

| Element | Rule |
| --- | --- |
| Page | one centred column, at most `--nd-page-width` wide |
| Button | primary (ink), ordinary (outlined), quiet (text only); a destructive one is quiet, in `--nd-bad`, apart from the others |
| Field | label above, message below; placeholder text never replaces the label |
| Table | horizontal lines only, numbers right-aligned in tabular figures, small muted headers; too wide, it scrolls inside its card |
| Tabs | underlined, 2 px of ink under the selected one, no separators |
| Card | border, no shadow; no card inside a card |
| Status | an 8 px dot and a word |
| Notice | a bordered box; what it means is in its text |
| Icons | 24 x 24 grid, 2 px round stroke, no fill, `currentColor`; used where they help, not beside every word |
| Motion | none, or under 150 ms; none when the system asks for reduced motion |


## 6. Swing

FlatLaf, light and dark. Before the look and feel is set up:

```java
UiFonts.install();
FlatLaf.setPreferredFontFamily(UiFonts.strFamilyUi());
```

`Tokens` and `UiFonts` are those of `com.raposza.design.neutral`; the Raposza
design has two of the same names in `com.raposza.design`. Monospaced text takes
`UiFonts.fontMono(size)`. Colours come from `Tokens.col(name, isDark)`, or as
text for FlatLaf from `Tokens.strCol(name, isDark)`, lengths from
`Tokens.px(name)`. The colours are given as FlatLaf's variables before
the look and feel is created:

| FlatLaf | Token |
| --- | --- |
| `@background` | `--nd-bg` |
| `@componentBackground` | `--nd-surface` |
| `@foreground` | `--nd-fg` |
| `@disabledForeground` | `--nd-fg-disabled` |
| `@accentColor` | `--nd-accent` |
| `Component.borderColor` | `--nd-border-control` |
| `TabbedPane.underlineColor` | `--nd-ink` |
| `Component.arc`, `Button.arc`, `TextComponent.arc` | `--nd-arc` |
| `CheckBox.arc` | `--nd-arc-check` |

The Swing mechanics and the scaling rules are those of `GUIDELINE.md`,
sections 4 and 5: they are about FlatLaf, not about a look.
