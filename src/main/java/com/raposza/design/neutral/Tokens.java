// Copyright (c) 2026 bentzn
// SPDX-License-Identifier: Apache-2.0
package com.raposza.design.neutral;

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
 * The neutral design tokens for Swing, READ from {@link #STR_RESOURCE_TOKENS} -
 * the one source - at class load. Nothing here is a second copy of a value.
 *
 * A colour has a light and a dark value; {@link #col(String, boolean)} takes
 * the theme. Lengths are unscaled pixels: a Swing consumer scales them the way
 * it scales every other length.
 *
 * Author Claude/bentzn
 * Generated 2026-12-24T15:48:15Z
 */
public final class Tokens {

    /** Classpath location of the one source. */
    public static final String STR_RESOURCE_TOKENS = "/META-INF/resources/raposza/neutral/tokens.css";

    private static final Pattern PAT_DECL = Pattern.compile("(--nd-[a-z0-9-]+)\\s*:\\s*([^;]+);");

    private static final Pattern PAT_COLOUR = Pattern
            .compile("light-dark\\(\\s*#([0-9A-Fa-f]{6})\\s*,\\s*#([0-9A-Fa-f]{6})\\s*\\)");

    private static final Map<String, String> MAP_TOKEN = mapLoad();


    private Tokens() {
    }


    /**
     * @return every token, name to raw value, in file order
     */
    public static Map<String, String> mapAll() {
        return Collections.unmodifiableMap(MAP_TOKEN);
    }


    /**
     * @param strName a token name, `--nd-...`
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
     * @param isDark true for the dark theme
     * @return the colour in that theme
     * @throws IllegalStateException if the token is no pair of colours
     */
    public static Color col(String strName, boolean isDark) {
        Matcher matcher = PAT_COLOUR.matcher(str(strName));
        if (!matcher.matches())
            throw new IllegalStateException(strName + " is not light-dark(#RRGGBB, #RRGGBB): " + str(strName));
        return new Color(Integer.parseInt(matcher.group(isDark ? 2 : 1), 16));
    }


    /**
     * @param strName a colour token
     * @param isDark true for the dark theme
     * @return the colour in that theme as `#RRGGBB`, as FlatLaf's defaults take it
     */
    public static String strCol(String strName, boolean isDark) {
        return String.format("#%06X", col(strName, isDark).getRGB() & 0xFFFFFF);
    }


    /**
     * @param strName a length token
     * @return its unscaled pixel count
     * @throws IllegalStateException if the token is no length in px
     */
    public static int px(String strName) {
        String strValue = str(strName);
        if (!strValue.matches("[0-9]+px"))
            throw new IllegalStateException(strName + " is not <n>px: " + strValue);
        return Integer.parseInt(strValue.substring(0, strValue.length() - 2));
    }


    /**
     * @param strCss the stylesheet
     * @return every `--nd-` declaration, name to trimmed value, in file order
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
