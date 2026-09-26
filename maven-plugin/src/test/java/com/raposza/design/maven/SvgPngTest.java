// Copyright (c) 2026 bentzn
// SPDX-License-Identifier: Apache-2.0
package com.raposza.design.maven;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javax.imageio.ImageIO;

import org.apache.batik.transcoder.SVGAbstractTranscoder;
import org.apache.batik.transcoder.TranscoderInput;
import org.apache.batik.transcoder.TranscoderOutput;
import org.apache.batik.transcoder.image.PNGTranscoder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The controls for the exporter. Each can fail: the fill tests go red if the
 * vendor CSS survives into Batik and Batik drops what follows it, the font
 * test goes red if an unknown family renders anyway, the logo test goes red
 * on a blank or non-square render. No colour of the logo is pinned.
 *
 * Author Claude/bentzn
 * Generated 2026-09-25T09:00:00Z
 */
class SvgPngTest {

    /** the green of the Tech icon masters' letter */
    private static final int N_ARGB_GREEN = 0xFF66FF00;

    private static final String STR_HEAD = "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"256\" height=\"256\""
            + " viewBox=\"0 0 256 256\">";

    /** the shape of the Tech icon masters' text: a vendor declaration BEFORE the fill */
    private static final String STR_TEXT_VENDOR = "<text x=\"8\" y=\"230\" style=\"font-size:240px;"
            + "font-family:sans-serif;-inkscape-font-specification:'Sans, Bold';fill:#66ff00\">M</text>";

    private static final Path PATH_LOGO = Path.of("..", "src", "main", "resources", "META-INF", "resources",
            "raposza", "logo", "raposza_main.svg");

    @TempDir
    Path dirTmp;


    private Path pathWrite(String strName, String strBody) throws Exception {
        Path pathSvg = dirTmp.resolve(strName);
        Files.writeString(pathSvg, STR_HEAD + strBody + "</svg>");
        return pathSvg;
    }


    private BufferedImage imgExport(Path pathSvg, int nSize) throws Exception {
        Path pathPng = dirTmp.resolve(pathSvg.getFileName() + ".png");
        SvgPng.export(pathSvg, pathPng, nSize);
        return ImageIO.read(pathPng.toFile());
    }


    private static int cntArgb(BufferedImage img, int nArgb) {
        int cnt = 0;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                if (img.getRGB(x, y) == nArgb)
                    cnt++;
            }
        }
        return cnt;
    }


    @Test
    void aVendorDeclarationBeforeTheFillDoesNotCostAShapeItsFill() throws Exception {
        Path pathSvg = pathWrite("rect.svg", "<rect x=\"0\" y=\"0\" width=\"256\" height=\"256\""
                + " style=\"-inkscape-stroke:none;fill:#66ff00;fill-opacity:1\"/>");
        BufferedImage img = imgExport(pathSvg, 256);
        assertEquals(N_ARGB_GREEN, img.getRGB(128, 128));
    }


    @Test
    void aVendorDeclarationBeforeTheFillDoesNotCostALetterItsFill() throws Exception {
        BufferedImage img = imgExport(pathWrite("letter.svg", STR_TEXT_VENDOR), 256);
        int cnt = cntArgb(img, N_ARGB_GREEN);
        assertTrue(cnt > 500, "pixels in the letter's fill: " + cnt);
    }


    @Test
    void reportWhetherRawBatikHasTheHazard() throws Exception {
        // A MEASUREMENT, NOT A CONTROL: the same letter through Batik with no
        // stripping. It asserts nothing, because the answer is Batik's; it
        // says whether the stripping is load-bearing on this Batik version.
        Path pathSvg = pathWrite("raw.svg", STR_TEXT_VENDOR);
        Path pathPng = dirTmp.resolve("raw.png");
        PNGTranscoder trc = new PNGTranscoder();
        trc.addTranscodingHint(SVGAbstractTranscoder.KEY_WIDTH, Float.valueOf(256));
        trc.addTranscodingHint(SVGAbstractTranscoder.KEY_HEIGHT, Float.valueOf(256));
        try (OutputStream out = Files.newOutputStream(pathPng)) {
            trc.transcode(new TranscoderInput(pathSvg.toUri().toString()), new TranscoderOutput(out));
        }
        int cnt = cntArgb(ImageIO.read(pathPng.toFile()), N_ARGB_GREEN);
        System.out.println("MEASURED raw Batik, vendor declaration before fill: fill "
                + (cnt > 500 ? "KEPT" : "LOST") + " (" + cnt + " px of #66ff00)");
    }


    @Test
    void anUnknownFamilyFailsNamingTheFileAndTheFamily() throws Exception {
        Path pathSvg = pathWrite("missing.svg", "<text id=\"t1\" x=\"0\" y=\"100\""
                + " style=\"font-family:RaposzaNoSuchFamily,sans-serif;font-size:40px\">A</text>");
        Path pathPng = dirTmp.resolve("missing.png");
        ExportException e = assertThrows(ExportException.class, () -> SvgPng.export(pathSvg, pathPng, 64));
        assertTrue(e.getMessage().contains("missing.svg"), e.getMessage());
        assertTrue(e.getMessage().contains("RaposzaNoSuchFamily"), e.getMessage());
        assertTrue(e.getMessage().contains("t1"), e.getMessage());
        assertFalse(Files.exists(pathPng), "nothing is written on a failure");
    }


    @Test
    void aGenericFamilyResolves() throws Exception {
        BufferedImage img = imgExport(pathWrite("generic.svg", "<text x=\"0\" y=\"100\""
                + " style=\"font-family:'sans-serif';font-size:40px;fill:#66ff00\">A</text>"), 128);
        assertTrue(cntArgb(img, N_ARGB_GREEN) > 0);
    }


    @Test
    void theMainLogoRendersSquareRgbaAndNotBlank() throws Exception {
        assertTrue(Files.isRegularFile(PATH_LOGO), PATH_LOGO.toAbsolutePath().toString());
        BufferedImage img = imgExport(PATH_LOGO, 512);
        assertEquals(512, img.getWidth());
        assertEquals(512, img.getHeight());
        assertTrue(img.getColorModel().hasAlpha(), "RGBA");
        int cntOpaque = 0;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                if ((img.getRGB(x, y) >>> 24) > 0)
                    cntOpaque++;
            }
        }
        assertTrue(cntOpaque > 512 * 512 / 100, "painted pixels: " + cntOpaque);
    }


    @Test
    void aSizeBelowOnePixelIsRefused() throws Exception {
        Path pathSvg = pathWrite("zero.svg", "<rect width=\"10\" height=\"10\"/>");
        assertThrows(ExportException.class, () -> SvgPng.export(pathSvg, dirTmp.resolve("zero.png"), 0));
    }


    @Test
    void anInternalEntityHoldingMarkupIsExpanded() throws Exception {
        Path pathSvg = dirTmp.resolve("entity.svg");
        Files.writeString(pathSvg, "<?xml version=\"1.0\"?><!DOCTYPE svg [<!ENTITY r"
                + " \"<rect width='256' height='256' fill='#66ff00'/>\">]>" + STR_HEAD + "&r;</svg>");
        BufferedImage img = imgExport(pathSvg, 256);
        assertEquals(N_ARGB_GREEN, img.getRGB(128, 128));
    }


    @Test
    void anExternalEntityIsNotResolved() throws Exception {
        Path pathLeak = dirTmp.resolve("leak.txt");
        Files.writeString(pathLeak, "RAPOSZA-LEAK");
        Path pathSvg = dirTmp.resolve("external.svg");
        Files.writeString(pathSvg, "<?xml version=\"1.0\"?><!DOCTYPE svg [<!ENTITY ext SYSTEM \""
                + pathLeak.toUri() + "\">]>" + STR_HEAD + "<desc>&ext;</desc></svg>");
        String strText = SvgPng.docParse(pathSvg).getDocumentElement().getTextContent();
        assertFalse(strText.contains("RAPOSZA-LEAK"), strText);
    }


    @Test
    void aQuotedSemicolonDoesNotSplitADeclaration() {
        assertEquals(List.of("a:1", "-x-y:'p;q'", "fill:red"), SvgPng.lstDecl("a:1; -x-y:'p;q' ;fill:red;"));
    }


    @Test
    void theFirstFamilyIsUnquoted() {
        assertEquals("Montserrat Heavy", SvgPng.strFirstFamily("'Montserrat Heavy', sans-serif"));
        assertEquals("Montserrat", SvgPng.strFirstFamily("Montserrat"));
    }

}
