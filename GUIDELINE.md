<!-- Copyright (c) 2026 bentzn -->
<!-- SPDX-License-Identifier: Apache-2.0 -->
# Raposza design guideline

Author Claude/bentzn
Generated 2026-09-25T09:10:00Z
Updated 2026-12-09T11:02:25Z - section 6: the favicon
Updated 2026-12-16T13:32:08Z - section 3: a web page is one centred column of limited width
Updated 2026-12-21T20:16:18Z - section 3: body text on the web, tabs, no colours of a product's own; section 6: interface icons
Updated 2026-12-24T15:47:47Z - section 2: the reset, modern-normalize; section 3: the page rule keeps its width and line height under it

The visual contract for every Raposza user interface - the Swing
applications, the standalone web components and the Raposza website. The
values live in this package; this document says how they are used.

The package holds a second design, without a brand:
`GUIDELINE_NEUTRAL.md`. An interface follows one of the two.


## 1. What is fixed and what is not

**Fixed:** the tokens (section 3), the fonts, the Swing mechanics (section 4),
the scaling rules (section 5) and the icon rules (section 6). A screen that
invents its own arc, its own accent or its own row height is wrong even if it
looks fine on the machine it was written on.

**Not fixed:** the layout. Top bars, split panes, cards, tabs and strips are
vocabulary; how a product arranges them is its own. Copy the vocabulary, not
the layout.


## 2. Taking the package

**EVERY CONSUMER CARRIES ITS OWN COPY.** A Swing application, a standalone web
component and the website each ship the fonts and the tokens inside their own
artefact. Nothing loads a font, a style sheet or the logo from a Raposza host
at run time - that host may not be reachable.

**Swing.** Depend on `com.raposza.design:raposza-design` and ship it inside the
application's jar. Before the look and feel is set up:

```java
UiFonts.install();
FlatLaf.setPreferredFontFamily(UiFonts.STR_FAMILY_UI);
```

FlatLaf then uses Inter at the size it derives from the desktop. Monospaced
text takes `UiFonts.fontMono(size)` - never `new Font(Font.MONOSPACED, ...)`.
Size and weight deltas are FlatLaf style strings - `font: bold`,
`font: bold -1`, `font: bold +2`, `font: bold +5` - never a `new Font(...)`.
Colours, arcs and spacing come from `com.raposza.design.Tokens`.

**Web.** A Java web component ships the same jar: everything under
`META-INF/resources/raposza/` is served from its own classpath as
`/raposza/...`, with no code in a Spring Boot component. A page takes:

```html
<link rel="stylesheet" href="/raposza/modern-normalize.css">
<link rel="stylesheet" href="/raposza/fonts.css">
<link rel="stylesheet" href="/raposza/tokens.css">
```

and uses the custom properties - `var(--rz-accent)`,
`font-family: var(--rz-font-sans)` - never a colour, font or radius written
as a literal. A consumer that is not Java takes the same files at BUILD time
and serves them itself.

**THE RESET IS `modern-normalize` 3.0.1, AND NO OTHER.** It is loaded first and
used unmodified. It evens out what browsers do differently - box sizing, the
body margin, the font of form fields and code - and leaves the useful defaults.
No second reset is added and none is written by hand. It names system fonts,
so a page sets its own after it:

```css
body { font-family: var(--rz-font-sans); font-size: var(--rz-font-size-web); }
code, kbd, samp, pre { font-family: var(--rz-font-mono); }
```

Swing has no reset.


## 3. Tokens

**`tokens.css` IS THE ONE SOURCE.** `Tokens` reads it at class load, so a value
changed there changes Swing and the web together. The values are in the file;
they are not repeated here.

Colour:

| Token | Java | Use |
| --- | --- | --- |
| `--rz-accent` | `COL_ACCENT` | the one accent, for every product and line |
| `--rz-accent-dark` | `COL_ACCENT_DARK` | the accent on a dark theme |
| `--rz-ok` | `COL_OK` | healthy, serving |
| `--rz-ok-dark` | `COL_OK_DARK` | healthy on a dark theme |
| `--rz-bad` | `COL_BAD` | failed, should be serving and is not |
| `--rz-busy` | `COL_BUSY` | in flight |
| `--rz-stopped` | `COL_STOPPED` | stopped - a CHIP fill, carries white text |
| `--rz-lamp-off` | `COL_LAMP_OFF` | off - a DOT with no text on it |
| `--rz-bg` | `COL_BG` | window and page background |
| `--rz-surface` | `COL_SURFACE` | cards, fields, anything raised |
| `--rz-fg` | `COL_FG` | text |
| `--rz-fg-muted` | `COL_FG_MUTED` | secondary text |
| `--rz-fg-disabled` | `COL_FG_DISABLED` | disabled text |
| `--rz-border` | `COL_BORDER` | borders and separators |
| `--rz-code-bg` | `COL_CODE_BG` | behind monospaced blocks |

**NO PRODUCT KEEPS COLOURS OF ITS OWN.** Every colour an application or a page
paints is one of these tokens. The Workbench's own colours are retired in
favour of them. A colour that is missing is added here, for every product, not
in the product.

**The stopped grey and the lamp grey are not interchangeable.** A chip carries
white text and needs a fill dark enough to read it; a lamp is a filled dot with
no text, and at the chip's value it reads as merely dark rather than off. Chips
take `--rz-stopped`, dots take `--rz-lamp-off`.

**Swing takes the neutrals through FlatLaf**, as `@background`,
`@componentBackground`, `@foreground`, `@disabledForeground` and
`Component.borderColor`, so every component FlatLaf paints uses them without
a per-component colour.

Type: `--rz-font-sans` (Inter) for applications and web pages,
`--rz-font-mono` (Hack) for monospace; sizes `--rz-font-size`,
`--rz-font-size-web`, `--rz-font-size-small`, `--rz-font-size-large`,
`--rz-font-size-title`.

**BODY TEXT IS 14 PX ON THE WEB AND 13 PX IN SWING.** A web page sets
`font-size: var(--rz-font-size-web)` on its `body`. `--rz-font-size` is
Swing's, before FlatLaf's scale; a web page does not use it for body text.

Spacing - the rhythm is `--rz-gap-small`, `--rz-gap`, `--rz-pad-card`,
`--rz-pad-page`; rows `--rz-row-height`, `--rz-row-height-compact`; tabs
`--rz-tab-height`, `--rz-tab-underline`.

Layout: `--rz-page-width`, the most a web page's column of content is wide.

Shape: `--rz-arc`, `--rz-arc-text`, `--rz-arc-card`, `--rz-arc-check`,
`--rz-arc-progress`.

### Swing UI defaults

Set before the look and feel instance exists:

| Key | Value |
| --- | --- |
| `Component.arc` | `Tokens.N_ARC` |
| `Button.arc` | `Tokens.N_ARC` |
| `TextComponent.arc` | `Tokens.N_ARC_TEXT` |
| `CheckBox.arc` | `Tokens.N_ARC_CHECK` |
| `ProgressBar.arc` | `Tokens.N_ARC_PROGRESS` |
| `Component.focusWidth` | 1 |
| `Component.innerFocusWidth` | 0 |
| `Component.arrowType` | `chevron` |
| `ScrollBar.width` | 12 |
| `ScrollBar.thumbArc` | 999 |
| `TabbedPane.tabType` | `underlined` |
| `TabbedPane.tabHeight` | `Tokens.N_TAB_HEIGHT` |
| `TabbedPane.tabSelectionHeight` | `Tokens.N_TAB_UNDERLINE` |
| `TabbedPane.underlineColor` | `Tokens.COL_ACCENT` |
| `TabbedPane.contentSeparatorHeight` | 1 |
| `TabbedPane.showTabSeparators` | `false` |

### Geometry

In unscaled pixels:

| Element | Value |
| --- | --- |
| Page padding | `--rz-pad-page` on all four sides |
| Web page | one column, centred, at most `--rz-page-width` wide, the page padding around it |
| Card | padding `--rz-pad-card`, arc `--rz-arc-card`, 1 px border in `--rz-border` |
| Chip - pill | arc 999, padding 3 vertical, 10 horizontal |
| Chip - square mark | arc `--rz-arc`, padding 8, fixed 34 x 34 |
| Search field | `arc: 12`, 22 columns, placeholder text |
| Table row height | `--rz-row-height`, compact `--rz-row-height-compact` |
| Tree row height | 28, compact 22 |
| Table selection | `selectionArc: 6` |
| Status bar padding | 7, 14, 7, 14 |

Tables: no vertical lines, zero intercell spacing, sorter on, header
reordering off.

**A WEB PAGE IS ONE CENTRED COLUMN OF LIMITED WIDTH.** Its content is never
wider than `--rz-page-width` and sits in the middle of the window, the page
padding around it; the background fills the window. A page takes:

```css
body {
    box-sizing: content-box; max-width: var(--rz-page-width);
    margin: 0 auto; padding: var(--rz-pad-page); line-height: normal;
}
```

The reset makes every box `border-box` and sets a line height of 1.15:
`content-box` keeps the padding outside the column's width, and `normal` leaves
the line height to the font. A page may set a line height of its own.

This is a rule for the web. A Swing window is as wide as its user makes it.

### Tabs

**ONE KIND OF TAB, UNDERLINED, ON THE WEB AND IN SWING.** Segmented buttons
are not used as tabs.

* A tab is `--rz-tab-height` high.
* There are no separators between tabs.
* A 1 px line in `--rz-border` runs under the whole strip.
* The selected tab has a line of `--rz-tab-underline` in `--rz-accent` under
  it and its text in `--rz-fg`; the others have their text in
  `--rz-fg-muted`. On a dark theme the line is `--rz-accent-dark`.

Swing takes this through the `TabbedPane` keys above. A web page takes:

```css
[role="tablist"] { display: flex; border-bottom: 1px solid var(--rz-border); }
[role="tab"] {
    height: var(--rz-tab-height); padding: 0 var(--rz-gap); margin-bottom: -1px;
    border: 0; border-bottom: var(--rz-tab-underline) solid transparent;
    background: none; font: inherit; color: var(--rz-fg-muted);
}
[role="tab"][aria-selected="true"] { border-bottom-color: var(--rz-accent); color: var(--rz-fg); }
```

**A control whose ON position nobody wants is not a control.** An option that
nobody would ever switch on is removed, not defaulted to off; a value that has
exactly one right answer is shown, not edited.


## 4. Swing - the four mechanics

These are corrections, not taste.

1. **The accent reaches FlatLaf as `@accentColor` through
   `FlatLaf.setGlobalExtraDefaults()`, before the look and feel instance is
   created.** `UIManager.put("Component.accentColor", ...)` is NOT a FlatLaf
   key and does nothing.
2. **`JLabel` has no `arc` style key.** Applying one throws, and the exception
   aborts the REST of the style string - so the label silently loses its
   background and foreground as well. A rounded chip is a `JPanel` with the
   style, holding a plain `JLabel`.
3. **`TitlePane.menuBarEmbedded` and `TitlePane.unifiedBackground` require
   FlatLaf window decorations**, i.e. Windows 10/11. On Linux they are removed,
   not merely inert.
4. **A closable tab needs `JTabbedPane.tabCloseCallback`.** `tabClosable` alone
   paints a close button that does nothing.

And one that is structural rather than a key: **changing the theme rebuilds the
menu bar and the content pane.** `FlatLaf.updateUI()` alone leaves a toggle
showing the wrong label and the menu bar built against the old palette.


## 5. Swing - scaling

**THERE ARE TWO SCALES AND THEY REACH DIFFERENT THINGS.**

* the **JRE system scale**, `sun.java2d.uiScale`, is a transform over
  everything the window paints. It reaches a hardcoded pixel and a hardcoded
  point size as readily as it reaches a font from the look and feel;
* the **FlatLaf user scale** is not a transform. It enlarges the look and
  feel's own defaults and its fonts, and leaves `new Dimension(340, 400)` and
  `new Font(..., 13)` exactly where they were written.

**WHICH ONE IS IN PLAY IS THE DESKTOP'S CHOICE, NOT THE APPLICATION'S.**
Windows hands the JRE a system scale and the distinction never shows. A GTK
desktop that carries its scale as a font DPI gives the JRE a system scale of 1
and FlatLaf a user scale above 1 - so a window built out of raw pixels comes
out at 1x beside text at the desktop's scale, which reads as half size.
Setting `flatlaf.uiScale=1` there removes the only scaling present and gives a
1x window; it is not a fix.

`sun.java2d.uiScale` is read ONCE, when the graphics environment is
initialised, and later changes are ignored. Anything that touches AWT first -
`Toolkit`, `GraphicsEnvironment`, `GraphicsDevice`, `DisplayMode` - freezes the
factor. **NO APPLICATION SETS EITHER PROPERTY.** A literal is one machine's
factor written into the source; deriving one means re-implementing the
font-DPI detection FlatLaf already does correctly, before AWT exists. An
application leaves the desktop's own answer standing, and a display that
needs a factor takes one on the command line.

What is scaled where:

* **FlatLaf UI defaults stay UNSCALED.** `Component.arc` and the rest of the
  UI defaults are given raw; FlatLaf applies the user scale when it paints
  them. Same for an `arc:` inside a style string.
* **Values consumed by Swing core are NOT scaled by FlatLaf** when overwritten
  with a plain `Integer`. `Table.rowHeight` and `Tree.rowHeight` are therefore
  set per component with `UIScale.scale()`, never through `UIManager`.
* **Every other hardcoded pixel goes through** `scale()`, `scaledDim()` or
  `scaledBorder()` - borders, struts, layout gaps, preferred sizes, window size.
  **A hardcoded POINT SIZE counts:** `new Font(MONOSPACED, PLAIN, 13)` sits
  beside text the look and feel scaled and is measurably half its height.
* **A length already derived from a component's font does NOT go through it.**
  `getFont().getSize()` and a `FontMetrics` height come off the scaled font
  already; scaling one again applies the factor twice.
* **Window size and minimum size are clamped** to
  `getMaximumWindowBounds()`, so a forced scale on a small screen still
  produces a usable window.


## 6. Logos and icons

**SVG IS THE SOURCE. NO PNG IS COMMITTED.** Every logo and icon is created,
edited and stored as SVG, and the PNG is made at build time by
`raposza-design-maven-plugin` - see the README. The main Raposza logo is in
this package; product logos and icons stay with their product.

**Text in an SVG must resolve on the build machine or be converted to paths.**
The exporter fails the build, naming the file and the family, rather than
rendering the text in another family. Converting text to paths removes the
dependency on the build machine's fonts altogether.

**One window icon per application**, 512 x 512 with a transparent ground,
exported to the classpath as `/icon.png`. The application's own small loader
offers it at its own size plus 16, 32, 64 and 128 px, scaled in Java - so one
large PNG is all the build produces. Each application carries its own loader:
applications that share no UI module do not get one invented to hold sixty
lines.

**A missing icon is SILENT.** The window opens undecorated - an icon is not a
reason to refuse to open a window. So each application has a test that the
resource is on the classpath, square, at least 256 px, offered at more than
one size and not empty. It asserts nothing about the artwork: a test pinned to
a colour of the drawing fails on a correct redraw.

**On Linux, the window's WM_CLASS is the module name**, and a `.desktop` file
declares the same name in `StartupWMClass`. Setting it reflectively needs
`--add-opens java.desktop/sun.awt.X11=ALL-UNNAMED` on the launcher line;
without it the window is grouped under a generic Java entry, which is not an
error worth printing.

### Interface icons

The icons on buttons, menus, tabs and tables. Product icons, the main logo and
the favicon keep their own artwork and are not under these rules.

| Rule | Value |
| --- | --- |
| Grid | 24 x 24, `viewBox="0 0 24 24"` |
| Margin | 2 px on all four sides: the drawing stays within 20 x 20 |
| Stroke | 2 px, round caps, round joins |
| Fill | none |
| Colour | one, `currentColor` - the text colour of what the icon stands beside |
| Shown at | 16, 20, 24 or 32 px, no other size |
| File name | `icon_<name>.svg`, lowercase, words joined by `_`: `icon_arrow_left.svg` |

```xml
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none"
     stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
```

**The name says what is drawn, not where it is used:** `icon_trash.svg`, not
`icon_delete_user.svg`. An icon with no text beside it has a tooltip in Swing
and an `aria-label` on the web.

### The favicon

**ONE FAVICON FOR EVERY RAPOSZA SITE AND WEB COMPONENT**, the fox on the blue
tile, in the jar under `META-INF/resources/raposza/favicon/`:

| File | What | Made |
| --- | --- | --- |
| `favicon.svg` | the tab icon, rounded tile, transparent corners | committed |
| `favicon.ico` | 16, 32 and 48 px, for browsers and crawlers that ask for `/favicon.ico` | at build time, from `favicon.svg` |
| `apple-touch-icon.png` | 180 px, a full square with no transparency - iOS rounds it and shows a transparent corner black | at build time, from `src/main/svg/apple-touch-icon.svg` |

A page takes, in its `<head>`:

```html
<link rel="icon" href="/raposza/favicon/favicon.svg" type="image/svg+xml">
<link rel="icon" href="/raposza/favicon/favicon.ico" sizes="32x32">
<link rel="apple-touch-icon" href="/raposza/favicon/apple-touch-icon.png">
```

**EVERY SITE ALSO ANSWERS `/favicon.ico` AT ITS ROOT** with the same
`favicon.ico`, because a browser or crawler that has no page in front of it
asks for exactly that path. How a site does it is its own: a copy taken at
build time, or a location in its web server.
