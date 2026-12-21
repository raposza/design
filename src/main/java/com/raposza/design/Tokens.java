// Copyright (c) 2026 bentzn
// SPDX-License-Identifier: Apache-2.0
package com.raposza.design;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The design tokens, READ from {@link #STR_RESOURCE_TOKENS} - the one source -
 * at class load. Nothing here is a second copy of a value: change
 * `tokens.css` and both the web and Swing change.
 *
 * Lengths are unscaled pixels. A Swing consumer scales them the way it scales
 * every other length.
 *
 * A token the file does not declare fails the class load, so a renamed or
 * deleted token breaks the build of this package rather than a consumer's
 * window.
 *
 * Author Claude/bentzn
 * Generated 2026-09-24T08:00:00Z
 * Updated 2026-12-09T13:15:46Z - four lines: Skills added
 * Updated 2026-12-16T13:31:27Z - N_PAGE_WIDTH
 * Updated 2026-12-21T20:16:18Z - N_FONT_SIZE_WEB, N_TAB_HEIGHT, N_TAB_UNDERLINE
 */
public final class Tokens {

    /** Classpath location of the one source. */
    public static final String STR_RESOURCE_TOKENS = "/META-INF/resources/raposza/tokens.css";

    private static final Pattern PAT_DECL = Pattern.compile("(--rz-[a-z0-9-]+)\\s*:\\s*([^;]+);");

    private static final Map<String, String> MAP_TOKEN = mapLoad();

    /** The one accent, every product and line. */
    public static final Color COL_ACCENT = col("--rz-accent");

    /** The accent on a dark theme. */
    public static final Color COL_ACCENT_DARK = col("--rz-accent-dark");

    /** OK / healthy. */
    public static final Color COL_OK = col("--rz-ok");

    /** OK on a dark theme. */
    public static final Color COL_OK_DARK = col("--rz-ok-dark");

    /** A failed start, an error. */
    public static final Color COL_BAD = col("--rz-bad");

    /** In flight - starting or stopping. */
    public static final Color COL_BUSY = col("--rz-busy");

    /** Stopped - a CHIP fill, carries white text. */
    public static final Color COL_STOPPED = col("--rz-stopped");

    /** A lamp that is off - a DOT, carries no text. */
    public static final Color COL_LAMP_OFF = col("--rz-lamp-off");

    /** The page and window background. */
    public static final Color COL_BG = col("--rz-bg");

    /** A card, a field, a table - what sits on the background. */
    public static final Color COL_SURFACE = col("--rz-surface");

    /** Text. */
    public static final Color COL_FG = col("--rz-fg");

    /** Secondary text - present, readable, not the point. */
    public static final Color COL_FG_MUTED = col("--rz-fg-muted");

    /** Text of a control that cannot be used right now. */
    public static final Color COL_FG_DISABLED = col("--rz-fg-disabled");

    /** Borders and separators. */
    public static final Color COL_BORDER = col("--rz-border");

    /** Behind code and other monospaced blocks. */
    public static final Color COL_CODE_BG = col("--rz-code-bg");

    /** Body text in Swing. */
    public static final int N_FONT_SIZE = px("--rz-font-size");

    /** Body text on a web page. */
    public static final int N_FONT_SIZE_WEB = px("--rz-font-size-web");

    public static final int N_FONT_SIZE_SMALL = px("--rz-font-size-small");

    public static final int N_FONT_SIZE_LARGE = px("--rz-font-size-large");

    public static final int N_FONT_SIZE_TITLE = px("--rz-font-size-title");

    public static final int N_GAP_SMALL = px("--rz-gap-small");

    public static final int N_GAP = px("--rz-gap");

    public static final int N_PAD_CARD = px("--rz-pad-card");

    public static final int N_PAD_PAGE = px("--rz-pad-page");

    public static final int N_ROW_HEIGHT = px("--rz-row-height");

    public static final int N_ROW_HEIGHT_COMPACT = px("--rz-row-height-compact");

    /** The height of a tab. */
    public static final int N_TAB_HEIGHT = px("--rz-tab-height");

    /** The thickness of the accent line under the selected tab. */
    public static final int N_TAB_UNDERLINE = px("--rz-tab-underline");

    /** The most a web page's centred column of content is wide. */
    public static final int N_PAGE_WIDTH = px("--rz-page-width");

    public static final int N_ARC = px("--rz-arc");

    public static final int N_ARC_TEXT = px("--rz-arc-text");

    public static final int N_ARC_CARD = px("--rz-arc-card");

    public static final int N_ARC_CHECK = px("--rz-arc-check");

    public static final int N_ARC_PROGRESS = px("--rz-arc-progress");


    private Tokens() {
    }


    /**
     * @return every token, name to raw value, in file order
     */
    public static Map<String, String> mapAll() {
        return Collections.unmodifiableMap(MAP_TOKEN);
    }


    /**
     * @param strName a token name, `--rz-...`
     * @return its raw value
     * @throws IllegalStateException if the file does not declare it
     */
    public static String str(String strName) {
        String strValue = MAP_TOKEN.get(strName);
        if (strValue == null)
            throw new IllegalStateException(STR_RESOURCE_TOKENS + " declares no " + strName);
        return strValue;
    }


    /**
     * @param strName a colour token
     * @return the colour
     */
    public static Color col(String strName) {
        String strValue = str(strName);
        if (!strValue.matches("#[0-9A-Fa-f]{6}"))
            throw new IllegalStateException(strName + " is not #RRGGBB: " + strValue);
        return new Color(Integer.parseInt(strValue.substring(1), 16));
    }


    /**
     * @param strName a length token
     * @return its unscaled pixel count
     */
    public static int px(String strName) {
        String strValue = str(strName);
        if (!strValue.matches("[0-9]+px"))
            throw new IllegalStateException(strName + " is not <n>px: " + strValue);
        return Integer.parseInt(strValue.substring(0, strValue.length() - 2));
    }


    /**
     * @param strCss the stylesheet
     * @return every `--rz-` declaration, name to trimmed value, in file order
     */
    static Map<String, String> mapParse(String strCss) {
        String strNoComment = strCss.replaceAll("(?s)/\\*.*?\\*/", "");
        Map<String, String> map = new LinkedHashMap<>();
        Matcher matcher = PAT_DECL.matcher(strNoComment);
        while (matcher.find()) {
            String strName = matcher.group(1);
            if (map.put(strName, matcher.group(2).trim()) != null)
                throw new IllegalStateException(STR_RESOURCE_TOKENS + " declares " + strName + " twice");
        }
        return map;
    }


    private static Map<String, String> mapLoad() {
        try (InputStream in = Tokens.class.getResourceAsStream(STR_RESOURCE_TOKENS)) {
            if (in == null)
                throw new IllegalStateException("not on the classpath: " + STR_RESOURCE_TOKENS);
            return mapParse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
        catch (IOException ex) {
            throw new IllegalStateException("cannot read " + STR_RESOURCE_TOKENS, ex);
        }
    }

}
