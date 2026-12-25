// Copyright (c) 2026 bentzn
// SPDX-License-Identifier: Apache-2.0
package com.raposza.design.maven;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * SVG to ICO at build time: the SVG rendered once per size through
 * {@link SvgPng}, each render stored as a PNG image inside one ICO file. PNG
 * inside ICO is read by every current browser and by Windows since Vista; no
 * BMP image is written. {@link ExportIcoMojo} is the thin wrapper a consumer's
 * build calls.
 * <p>
 * THE FORMAT: a 6-byte header (reserved 0, type 1, image count), one 16-byte
 * directory entry per image (width and height, 0 standing for 256; colour
 * count 0; reserved 0; planes 1; 32 bits per pixel; byte length; offset),
 * then the images in directory order. Every number is little-endian.
 *
 * Author Claude/bentzn
 * Generated 2026-12-09T10:44:32Z
 */
public final class SvgIco {

    /** the sizes written when a build names none */
    public static final List<Integer> LST_SIZE_DEFAULT = List.of(16, 32, 48);

    /** the largest side a directory entry can state; it is stored as 0 */
    static final int N_SIZE_MAX = 256;

    /** bytes of the header: reserved, type, count */
    static final int N_LEN_HEADER = 6;

    /** bytes of one directory entry */
    static final int N_LEN_ENTRY = 16;


    private SvgIco() {
    }


    /**
     * renders one SVG at each size and writes the renders as one ICO; nothing
     * is written unless every render succeeds
     *
     * @param pathSvg the source
     * @param pathIco the target, its directory created when missing
     * @param lstSize the sides in px, each 1 to 256, no two alike; written in
     *        ascending order
     * @return what was stripped and what Batik warned about, each warning once
     * @throws ExportException naming the file, on any failure
     */
    public static SvgPng.Result export(Path pathSvg, Path pathIco, List<Integer> lstSize) throws ExportException {
        List<Integer> lstChecked = lstSizeChecked(pathSvg, lstSize);
        Path dirTmp;
        try {
            dirTmp = Files.createTempDirectory("raposza-ico-");
        }
        catch (IOException e) {
            throw new ExportException(pathSvg + ": no temporary directory - " + e.getMessage(), e);
        }
        try {
            List<byte[]> lstPng = new ArrayList<>();
            int cntStripped = 0;
            Set<String> setWarning = new LinkedHashSet<>();
            for (Integer nSize : lstChecked) {
                Path pathPng = dirTmp.resolve(nSize + ".png");
                SvgPng.Result res = SvgPng.export(pathSvg, pathPng, nSize);
                cntStripped = res.cntStripped();
                setWarning.addAll(res.lstWarning());
                lstPng.add(Files.readAllBytes(pathPng));
            }
            write(pathIco, arrIco(lstChecked, lstPng));
            return new SvgPng.Result(cntStripped, new ArrayList<>(setWarning));
        }
        catch (IOException e) {
            throw new ExportException(pathSvg + ": ICO not written - " + e.getMessage(), e);
        }
        finally {
            deleteTree(dirTmp);
        }
    }


    /**
     * the sizes, checked and in ascending order
     *
     * @param pathSvg the source, named in a refusal
     * @param lstSize the sizes as given
     * @return a sorted copy
     * @throws ExportException on an empty list, a size outside 1 to 256, or a
     *         size given twice
     */
    static List<Integer> lstSizeChecked(Path pathSvg, List<Integer> lstSize) throws ExportException {
        if (lstSize == null || lstSize.isEmpty())
            throw new ExportException(pathSvg + ": no ICO size given");
        List<Integer> lstSorted = new ArrayList<>();
        for (Integer nSize : lstSize) {
            if (nSize == null || nSize < 1 || nSize > N_SIZE_MAX)
                throw new ExportException(pathSvg + ": an ICO size must be 1 to " + N_SIZE_MAX + " px, was "
                        + nSize);
            if (lstSorted.contains(nSize))
                throw new ExportException(pathSvg + ": ICO size " + nSize + " px given twice");
            lstSorted.add(nSize);
        }
        Collections.sort(lstSorted);
        return lstSorted;
    }


    /**
     * the bytes of an ICO holding the PNG images
     *
     * @param lstSize the side of each image, in the order of lstPng
     * @param lstPng the PNG files' bytes
     * @return the ICO file's bytes
     */
    static byte[] arrIco(List<Integer> lstSize, List<byte[]> lstPng) {
        int nLenDir = N_LEN_HEADER + N_LEN_ENTRY * lstPng.size();
        int nLen = nLenDir;
        for (byte[] arrPng : lstPng) {
            nLen += arrPng.length;
        }
        ByteBuffer buf = ByteBuffer.allocate(nLen).order(ByteOrder.LITTLE_ENDIAN);
        buf.putShort((short) 0);
        buf.putShort((short) 1);
        buf.putShort((short) lstPng.size());
        int nOffset = nLenDir;
        for (int i = 0; i < lstPng.size(); i++) {
            int nSize = lstSize.get(i);
            byte bSide = (byte) (nSize == N_SIZE_MAX ? 0 : nSize);
            buf.put(bSide);
            buf.put(bSide);
            buf.put((byte) 0);
            buf.put((byte) 0);
            buf.putShort((short) 1);
            buf.putShort((short) 32);
            buf.putInt(lstPng.get(i).length);
            buf.putInt(nOffset);
            nOffset += lstPng.get(i).length;
        }
        for (byte[] arrPng : lstPng) {
            buf.put(arrPng);
        }
        return buf.array();
    }


    private static void write(Path pathIco, byte[] arrIco) throws IOException {
        Path pathAbs = pathIco.toAbsolutePath();
        Path dirTarget = pathAbs.getParent();
        if (dirTarget == null)
            throw new IOException("the target is not a file - " + pathIco);
        Path pathTmp = pathAbs.resolveSibling(pathAbs.getFileName() + ".tmp");
        Files.createDirectories(dirTarget);
        try {
            Files.write(pathTmp, arrIco);
            Files.move(pathTmp, pathAbs, StandardCopyOption.REPLACE_EXISTING);
        }
        catch (IOException e) {
            try {
                Files.deleteIfExists(pathTmp);
            }
            catch (IOException eDelete) {
                e.addSuppressed(eDelete);
            }
            throw e;
        }
    }


    private static void deleteTree(Path dir) {
        try (Stream<Path> stream = Files.list(dir)) {
            for (Path path : (Iterable<Path>) stream::iterator) {
                Files.deleteIfExists(path);
            }
            Files.deleteIfExists(dir);
        }
        catch (IOException e) {
            // a temporary directory left behind changes nothing the build reads
        }
    }

}
