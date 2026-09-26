// Copyright (c) 2026 bentzn
// SPDX-License-Identifier: Apache-2.0
package com.raposza.design;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Reads the faces from the jar's own resources, so it holds whether or not the
 * machine running it has Inter or Hack installed.
 *
 * Author Claude/bentzn
 * Generated 2026-09-24T08:00:00Z
 */
class UiFontsTest {

    @Test
    void everyFaceIsInTheJarAndReadable() {
        List<Font> lst = UiFonts.install();
        assertEquals(UiFonts.LST_FACE.size(), lst.size());
    }


    @Test
    void theRegularFacesCarryTheFamilyNamesTheConsumersUse() {
        assertEquals(UiFonts.STR_FAMILY_UI, UiFonts.fontRead("Inter-Regular.ttf").getFamily());
        assertEquals(UiFonts.STR_FAMILY_MONO, UiFonts.fontRead("Hack-Regular.ttf").getFamily());
    }


    @Test
    void hackIsMonospaced() {
        Font font = UiFonts.fontRead("Hack-Regular.ttf").deriveFont(24f);
        BufferedImage img = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        try {
            FontMetrics fm = g2.getFontMetrics(font);
            int nWidth = fm.charWidth('i');
            assertTrue(nWidth > 0);
            assertEquals(nWidth, fm.charWidth('m'));
            assertEquals(nWidth, fm.charWidth('W'));
        }
        finally {
            g2.dispose();
        }
    }


    @Test
    void afterInstallTheFamiliesResolve() {
        UiFonts.install();
        assertEquals(UiFonts.STR_FAMILY_MONO, UiFonts.fontMono(13).getFamily());
        assertEquals(UiFonts.STR_FAMILY_UI, new Font(UiFonts.STR_FAMILY_UI, Font.PLAIN, 13).getFamily());
    }

}
