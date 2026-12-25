// Copyright (c) 2026 bentzn
// SPDX-License-Identifier: Apache-2.0
package com.raposza.design;

import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Inter and Hack for Swing, from the TTF files in this jar - so a window looks
 * the same on a machine that has neither installed.
 *
 * {@link #install()} registers every face with the JVM's graphics environment.
 * Call it once, BEFORE the look and feel is set up, and then name the families:
 * FlatLaf takes {@link #STR_FAMILY_UI} through `setPreferredFontFamily`, and a
 * monospaced component takes {@link #fontMono(int)}. This class does not
 * depend on FlatLaf.
 *
 * A face already installed on the machine under the same name is left as it
 * is: {@link GraphicsEnvironment#registerFont} returns false for it, and the
 * installed one is what Java resolves.
 *
 * Inter's static TTFs name their Medium and SemiBold faces as families of their
 * own - `Inter Medium`, `Inter SemiBold` - which is how Java lists them.
 *
 * Author Claude/bentzn
 * Generated 2026-09-24T08:00:00Z
 */
public final class UiFonts {

    /** The family for applications and web pages. */
    public static final String STR_FAMILY_UI = "Inter";

    /** The monospaced family. */
    public static final String STR_FAMILY_MONO = "Hack";

    /** Classpath directory holding the faces. */
    public static final String STR_RESOURCE_DIR = "/META-INF/resources/raposza/fonts/";

    /** Every TTF in the jar, by file name. */
    public static final List<String> LST_FACE = List.of(
            "Inter-Regular.ttf", "Inter-Italic.ttf", "Inter-Medium.ttf", "Inter-SemiBold.ttf",
            "Inter-Bold.ttf", "Inter-BoldItalic.ttf",
            "Hack-Regular.ttf", "Hack-Italic.ttf", "Hack-Bold.ttf", "Hack-BoldItalic.ttf");

    /** a lock of its own: nobody outside can hold it */
    private static final Object OBJ_LOCK = new Object();

    private static List<Font> lstInstalled;


    private UiFonts() {
    }


    /**
     * Registers every face. Idempotent; later calls return the first result.
     *
     * @return the faces read from the jar
     * @throws IllegalStateException if a face is missing or unreadable - the
     *         jar is broken, which is not a condition to paper over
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
     * @param nSize the size, already scaled
     * @return Hack, plain, at that size; call {@link #install()} first
     */
    public static Font fontMono(int nSize) {
        return new Font(STR_FAMILY_MONO, Font.PLAIN, nSize);
    }


    /**
     * @param strFace a file name from {@link #LST_FACE}
     * @return the face at size 1
     */
    static Font fontRead(String strFace) {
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
