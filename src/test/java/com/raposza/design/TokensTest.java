// Copyright (c) 2026 bentzn
// SPDX-License-Identifier: Apache-2.0
package com.raposza.design;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Author Claude/bentzn
 * Generated 2026-09-24T08:00:00Z
 */
class TokensTest {

    @Test
    void theAccentIsReadFromTheCss() {
        assertEquals(new Color(0x2563EB), Tokens.COL_ACCENT);
        assertEquals("#2563EB", Tokens.str("--rz-accent"));
    }


    @Test
    void theStatusColoursAreTheOnesGuiThemeCarried() {
        assertEquals(new Color(0x16A34A), Tokens.COL_OK);
        assertEquals(new Color(0xDC2626), Tokens.COL_BAD);
        assertEquals(new Color(0xD97706), Tokens.COL_BUSY);
        assertEquals(new Color(0x6B7280), Tokens.COL_STOPPED);
        assertEquals(new Color(0xC7CBD1), Tokens.COL_LAMP_OFF);
    }


    @Test
    void lengthsAreUnscaledPixels() {
        assertEquals(13, Tokens.N_FONT_SIZE);
        assertEquals(14, Tokens.N_FONT_SIZE_WEB);
        assertEquals(12, Tokens.N_GAP);
        assertEquals(16, Tokens.N_PAD_CARD);
        assertEquals(22, Tokens.N_PAD_PAGE);
        assertEquals(34, Tokens.N_ROW_HEIGHT);
        assertEquals(1120, Tokens.N_PAGE_WIDTH);
        assertEquals(34, Tokens.N_TAB_HEIGHT);
        assertEquals(2, Tokens.N_TAB_UNDERLINE);
    }


    @Test
    void theFontTokensNameInterAndHack() {
        assertTrue(Tokens.str("--rz-font-sans").startsWith("\"Inter\""));
        assertTrue(Tokens.str("--rz-font-mono").startsWith("\"Hack\""));
    }


    @Test
    void commentsAreNotDeclarations() {
        Map<String, String> map = Tokens.mapParse("/* --rz-x: #000000; */ :root { --rz-y: 1px; }");
        assertEquals(Map.of("--rz-y", "1px"), map);
    }


    @Test
    void aDuplicateDeclarationRefuses() {
        assertThrows(IllegalStateException.class,
                () -> Tokens.mapParse(":root { --rz-y: 1px; --rz-y: 2px; }"));
    }


    @Test
    void anUndeclaredTokenRefuses() {
        assertThrows(IllegalStateException.class, () -> Tokens.str("--rz-no-such-token"));
    }


    @Test
    void theNeutralsAreOneSetForSwingAndTheWeb() {
        assertEquals(new Color(0xF5F6F8), Tokens.COL_BG);
        assertEquals(new Color(0xFFFFFF), Tokens.COL_SURFACE);
        assertEquals(new Color(0x1F2328), Tokens.COL_FG);
        assertEquals(new Color(0x57606A), Tokens.COL_FG_MUTED);
        assertEquals(new Color(0x8C959F), Tokens.COL_FG_DISABLED);
        assertEquals(new Color(0xD0D7DE), Tokens.COL_BORDER);
        assertEquals(new Color(0xF6F8FA), Tokens.COL_CODE_BG);
    }

}
