// Copyright (c) 2026 bentzn
// SPDX-License-Identifier: Apache-2.0
package com.raposza.design.neutral;

import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * The neutral fonts for Swing: Arial for text, from the machine, and Bitstream
 * Vera Sans Mono for code, from the TTF files in this jar.
 *
 * Call {@link #install()} once, BEFORE the look and feel is set up. FlatLaf
 * then takes {@link #strFamilyUi()} through `setPreferredFontFamily`, and a
 * monospaced component takes {@link #fontMono(int)}. This class does not
 * depend on FlatLaf.
 *
 * Author Claude/bentzn
 * Generated 2026-12-24T15:49:55Z
 */
public final class UiFonts {

    /**
     * The families for text, the first one installed wins. Liberation Sans has
     * Arial's widths and is what Linux distributions carry in its place.
     */
    public static final List<String> LST_FAMILY_UI = List.of("Arial", "Liberation Sans", "Helvetica");

    /** The monospaced family. */
    public static final String STR_FAMILY_MONO = "Bitstream Vera Sans Mono";

    /** Classpath directory holding the faces. */
    public static final String STR_RESOURCE_DIR = "/META-INF/resources/raposza/neutral/fonts/";

    /** Every TTF in the jar, by file name. */
    public static final List<String> LST_FACE = List.of(
            "VeraMono.ttf", "VeraMoBd.ttf", "VeraMoIt.ttf", "VeraMoBI.ttf");

    /** a lock of its own: nobody outside can hold it */
    private static final Object OBJ_LOCK = new Object();

    private static List<Font> lstInstalled;


    private UiFonts() {
    }


    /**
     * Registers every face of the monospaced family. Idempotent; later calls
     * return the first result.
     *
     * @return the faces read from the jar
     * @throws IllegalStateException if a face is missing or unreadable
     */
    public static List<Font> install() {
        synchronized (OBJ_LOCK) {
            if (lstInstalled != null)
                return lstInstalled;
            GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
            List<Font> lst = new ArrayList<>();
            for (String strFace : LST_FACE) {
                Font font = fontRead(strFace);
                env.registerFont(font);
                lst.add(font);
            }
            lstInstalled = Collections.unmodifiableList(lst);
            return lstInstalled;
        }
    }


    /**
     * @return the family for text on this machine: the first of
     *         {@link #LST_FAMILY_UI} that is installed, else Java's sans serif
     */
    public static String strFamilyUi() {
        return strFirst(List.of(GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames(Locale.ROOT)));
    }


    /**
     * @param nSize the size, already scaled
     * @return the monospaced font, plain, at that size; call
     *         {@link #install()} first
     */
    public static Font fontMono(int nSize) {
        return new Font(STR_FAMILY_MONO, Font.PLAIN, nSize);
    }


    /**
     * @param collInstalled the families a machine has
     * @return the one for text
     */
    static String strFirst(Collection<String> collInstalled) {
        for (String strFamily : LST_FAMILY_UI) {
            if (collInstalled.contains(strFamily))
                return strFamily;
        }
        return Font.SANS_SERIF;
    }


    private static Font fontRead(String strFace) {
        String strPath = STR_RESOURCE_DIR + strFace;
        try (InputStream in = UiFonts.class.getResourceAsStream(strPath)) {
            if (in == null)
                throw new IllegalStateException("not on the classpath: " + strPath);
            return Font.createFont(Font.TRUETYPE_FONT, in);
        }
        catch (IOException | FontFormatException ex) {
            throw new IllegalStateException("cannot read " + strPath, ex);
        }
    }

}
