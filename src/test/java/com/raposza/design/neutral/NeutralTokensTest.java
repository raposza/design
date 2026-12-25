// Copyright (c) 2026 bentzn
// SPDX-License-Identifier: Apache-2.0
package com.raposza.design.neutral;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

/**
 * Holds the tokens to what GUIDELINE_NEUTRAL.md states of them.
 *
 * Author Claude/bentzn
 * Generated 2026-12-24T15:48:15Z
 */
class NeutralTokensTest {

    private static final List<String> LST_GROUND = List.of("--nd-bg", "--nd-surface", "--nd-subtle");

    private static final List<String> LST_TEXT = List.of("--nd-fg", "--nd-fg-muted", "--nd-accent", "--nd-ok",
            "--nd-warn", "--nd-bad");


    @Test
    void bothThemesAreReadFromTheCss() {
        assertEquals(new Color(0xFAFAFA), Tokens.col("--nd-bg", false));
        assertEquals(new Color(0x161616), Tokens.col("--nd-bg", true));
        assertEquals("#1C1C1C", Tokens.strCol("--nd-fg", false));
        assertEquals("#EDEDED", Tokens.strCol("--nd-fg", true));
        assertEquals(6, Tokens.px("--nd-arc"));
    }


    @Test
    void textHasItsContrastOnEveryBackground() {
        for (boolean isDark : new boolean[] { false, true }) {
            for (String strGround : LST_GROUND) {
                for (String strText : LST_TEXT) {
                    assertContrast(strText, strGround, isDark, 4.5);
                }
                assertContrast("--nd-border-control", strGround, isDark, 3.0);
            }
            assertContrast("--nd-on-ink", "--nd-ink", isDark, 4.5);
        }
    }


    @Test
    void theGreysHaveNoHue() {
        for (String strName : List.of("--nd-bg", "--nd-surface", "--nd-subtle", "--nd-border", "--nd-border-control",
                "--nd-fg", "--nd-fg-muted", "--nd-fg-disabled", "--nd-ink", "--nd-on-ink")) {
            for (boolean isDark : new boolean[] { false, true }) {
                Color col = Tokens.col(strName, isDark);
                assertTrue(col.getRed() == col.getGreen() && col.getGreen() == col.getBlue(), strName);
            }
        }
    }


    @Test
    void theBaseStylesUseOnlyDeclaredTokensAndNoColourOfTheirOwn() throws IOException {
        String strCss = strRead("/META-INF/resources/raposza/neutral/base.css").replaceAll("(?s)/\\*.*?\\*/", "");
        Set<String> setUsed = new TreeSet<>();
        Matcher matcher = Pattern.compile("var\\((--[a-z0-9-]+)").matcher(strCss);
        while (matcher.find()) {
            setUsed.add(matcher.group(1));
        }
        assertFalse(setUsed.isEmpty());
        for (String strName : setUsed) {
            assertNotNull(Tokens.str(strName));
        }
        assertFalse(Pattern.compile("#[0-9A-Fa-f]{3,8}\\b|rgba?\\(|hsla?\\(").matcher(strCss).find());
    }


    @Test
    void aWrongNameOrKindRefuses() {
        assertThrows(IllegalStateException.class, () -> Tokens.str("--nd-no-such-token"));
        assertThrows(IllegalStateException.class, () -> Tokens.col("--nd-arc", false));
        assertThrows(IllegalStateException.class, () -> Tokens.px("--nd-bg"));
        assertThrows(IllegalStateException.class, () -> Tokens.mapParse(":root { --nd-y: 1px; --nd-y: 2px; }"));
    }


    private static void assertContrast(String strFront, String strGround, boolean isDark, double nLeast) {
        double nFront = nLuminance(Tokens.col(strFront, isDark));
        double nGround = nLuminance(Tokens.col(strGround, isDark));
        double nContrast = (Math.max(nFront, nGround) + 0.05) / (Math.min(nFront, nGround) + 0.05);
        assertTrue(nContrast >= nLeast,
                strFront + " on " + strGround + (isDark ? ", dark: " : ", light: ") + nContrast);
    }


    /** The relative luminance of WCAG 2. */
    private static double nLuminance(Color col) {
        return 0.2126 * nLinear(col.getRed()) + 0.7152 * nLinear(col.getGreen()) + 0.0722 * nLinear(col.getBlue());
    }


    private static double nLinear(int nChannel) {
        double n = nChannel / 255.0;
        return n <= 0.04045 ? n / 12.92 : Math.pow((n + 0.055) / 1.055, 2.4);
    }


    private static String strRead(String strPath) throws IOException {
        try (InputStream in = NeutralTokensTest.class.getResourceAsStream(strPath)) {
            assertNotNull(in, "not on the classpath: " + strPath);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

}
