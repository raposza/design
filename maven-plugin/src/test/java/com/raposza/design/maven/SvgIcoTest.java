// Copyright (c) 2026 bentzn
// SPDX-License-Identifier: Apache-2.0
package com.raposza.design.maven;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The controls for the ICO export. The ICO is parsed here by hand, from the
 * format SvgIco's javadoc states, so a wrong header, entry or offset goes red;
 * each image is decoded as a PNG and its size checked.
 *
 * Author Claude/bentzn
 * Generated 2026-12-09T10:44:32Z
 */
class SvgIcoTest {

    private static final Path PATH_LOGO = Path.of("..", "src", "main", "resources", "META-INF", "resources",
            "raposza", "logo", "raposza_main.svg");

    @TempDir
    Path dirTmp;


    private static int nU16(byte[] arr, int idx) {
        return (arr[idx] & 0xFF) | (arr[idx + 1] & 0xFF) << 8;
    }


    private static int nU32(byte[] arr, int idx) {
        return nU16(arr, idx) | nU16(arr, idx + 2) << 16;
    }


    private static BufferedImage imgEntry(byte[] arrIco, int idxEntry) throws Exception {
        int nPos = SvgIco.N_LEN_HEADER + SvgIco.N_LEN_ENTRY * idxEntry;
        int nLen = nU32(arrIco, nPos + 8);
        int nOffset = nU32(arrIco, nPos + 12);
        return ImageIO.read(new ByteArrayInputStream(arrIco, nOffset, nLen));
    }


    private Path pathSquare() throws Exception {
        Path pathSvg = dirTmp.resolve("square.svg");
        Files.writeString(pathSvg, "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"10\" height=\"10\">"
                + "<rect width=\"10\" height=\"10\" fill=\"#2563eb\"/></svg>");
        return pathSvg;
    }


    @Test
    void theMainLogoBecomesOneIcoWithAPngPerSizeInAscendingOrder() throws Exception {
        assertTrue(Files.isRegularFile(PATH_LOGO), PATH_LOGO.toAbsolutePath().toString());
        Path pathIco = dirTmp.resolve("favicon.ico");
        SvgIco.export(PATH_LOGO, pathIco, List.of(48, 16, 32));
        byte[] arr = Files.readAllBytes(pathIco);
        assertEquals(0, nU16(arr, 0), "reserved");
        assertEquals(1, nU16(arr, 2), "type ICO");
        assertEquals(3, nU16(arr, 4), "image count");
        int[] arrSize = {16, 32, 48};
        int nOffsetNext = SvgIco.N_LEN_HEADER + SvgIco.N_LEN_ENTRY * arrSize.length;
        for (int i = 0; i < arrSize.length; i++) {
            int nPos = SvgIco.N_LEN_HEADER + SvgIco.N_LEN_ENTRY * i;
            assertEquals(arrSize[i], arr[nPos] & 0xFF, "width of entry " + i);
            assertEquals(arrSize[i], arr[nPos + 1] & 0xFF, "height of entry " + i);
            assertEquals(1, nU16(arr, nPos + 4), "planes of entry " + i);
            assertEquals(32, nU16(arr, nPos + 6), "bits per pixel of entry " + i);
            assertEquals(nOffsetNext, nU32(arr, nPos + 12), "offset of entry " + i);
            nOffsetNext += nU32(arr, nPos + 8);
            BufferedImage img = imgEntry(arr, i);
            assertEquals(arrSize[i], img.getWidth(), "decoded width of entry " + i);
            assertEquals(arrSize[i], img.getHeight(), "decoded height of entry " + i);
            assertTrue(img.getColorModel().hasAlpha(), "RGBA");
        }
        assertEquals(arr.length, nOffsetNext, "the images fill the file to its end");
    }


    @Test
    void aSideOf256IsStoredAsZero() throws Exception {
        Path pathIco = dirTmp.resolve("big.ico");
        SvgIco.export(pathSquare(), pathIco, List.of(256));
        byte[] arr = Files.readAllBytes(pathIco);
        assertEquals(0, arr[SvgIco.N_LEN_HEADER] & 0xFF);
        assertEquals(0, arr[SvgIco.N_LEN_HEADER + 1] & 0xFF);
        assertEquals(256, imgEntry(arr, 0).getWidth());
    }


    @Test
    void badSizesAreRefusedAndNothingIsWritten() throws Exception {
        Path pathSvg = pathSquare();
        Path pathIco = dirTmp.resolve("refused.ico");
        assertThrows(ExportException.class, () -> SvgIco.export(pathSvg, pathIco, List.of()));
        assertThrows(ExportException.class, () -> SvgIco.export(pathSvg, pathIco, List.of(0)));
        assertThrows(ExportException.class, () -> SvgIco.export(pathSvg, pathIco, List.of(257)));
        assertThrows(ExportException.class, () -> SvgIco.export(pathSvg, pathIco, List.of(16, 16)));
        assertFalse(Files.exists(pathIco), "nothing is written on a refusal");
    }


    @Test
    void anUnknownFamilyFailsNamingTheFileAndTheFamilyAndNothingIsWritten() throws Exception {
        Path pathSvg = dirTmp.resolve("missing.svg");
        Files.writeString(pathSvg, "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"64\" height=\"64\">"
                + "<text x=\"0\" y=\"40\" style=\"font-family:RaposzaNoSuchFamily\">A</text></svg>");
        Path pathIco = dirTmp.resolve("missing.ico");
        ExportException e = assertThrows(ExportException.class,
                () -> SvgIco.export(pathSvg, pathIco, List.of(16, 32)));
        assertTrue(e.getMessage().contains("missing.svg"), e.getMessage());
        assertTrue(e.getMessage().contains("RaposzaNoSuchFamily"), e.getMessage());
        assertFalse(Files.exists(pathIco), "nothing is written on a failure");
    }

}
