// Copyright (c) 2026 bentzn
// SPDX-License-Identifier: Apache-2.0
package com.raposza.design;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

/**
 * The favicon as the jar carries it under
 * {@code META-INF/resources/raposza/favicon/}: the SVG as committed, the ICO
 * and the Apple touch icon as the exporter rendered them in this build. Each
 * goes red when its file is missing; the ICO when it does not hold 16, 32 and
 * 48 px; the touch icon when it is not 180 px or a corner is not opaque - iOS
 * shows a transparent corner black.
 *
 * Author Claude/bentzn
 * Generated 2026-12-09T10:51:09Z
 */
class FaviconTest {

    private static final String STR_DIR = "META-INF/resources/raposza/favicon/";


    private static byte[] arrResource(String strName) throws Exception {
        try (InputStream in = FaviconTest.class.getClassLoader().getResourceAsStream(STR_DIR + strName)) {
            assertNotNull(in, STR_DIR + strName + " is not on the classpath");
            return in.readAllBytes();
        }
    }


    private static int nU16(byte[] arr, int idx) {
        return (arr[idx] & 0xFF) | (arr[idx + 1] & 0xFF) << 8;
    }


    @Test
    void theSvgIsCarried() throws Exception {
        String strSvg = new String(arrResource("favicon.svg"), StandardCharsets.UTF_8);
        assertTrue(strSvg.contains("<svg"), "favicon.svg is not an SVG");
    }


    @Test
    void theIcoHolds16And32And48Pixels() throws Exception {
        byte[] arr = arrResource("favicon.ico");
        assertEquals(0, nU16(arr, 0), "reserved");
        assertEquals(1, nU16(arr, 2), "type ICO");
        assertEquals(3, nU16(arr, 4), "image count");
        int[] arrSize = {16, 32, 48};
        for (int i = 0; i < arrSize.length; i++) {
            assertEquals(arrSize[i], arr[6 + 16 * i] & 0xFF, "width of entry " + i);
        }
    }


    @Test
    void theAppleTouchIconIs180PixelsAndOpaqueToItsCorners() throws Exception {
        BufferedImage img = ImageIO.read(new ByteArrayInputStream(arrResource("apple-touch-icon.png")));
        assertEquals(180, img.getWidth());
        assertEquals(180, img.getHeight());
        int[][] arrCorner = {{0, 0}, {179, 0}, {0, 179}, {179, 179}};
        for (int[] arrXy : arrCorner) {
            int nAlpha = img.getRGB(arrXy[0], arrXy[1]) >>> 24;
            assertEquals(255, nAlpha, "alpha at " + arrXy[0] + "," + arrXy[1]);
        }
    }

}
