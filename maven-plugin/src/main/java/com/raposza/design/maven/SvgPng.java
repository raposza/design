// Copyright (c) 2026 bentzn
// SPDX-License-Identifier: Apache-2.0
package com.raposza.design.maven;

import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.apache.batik.bridge.DefaultFontFamilyResolver;
import org.apache.batik.transcoder.ErrorHandler;
import org.apache.batik.transcoder.SVGAbstractTranscoder;
import org.apache.batik.transcoder.TranscoderException;
import org.apache.batik.transcoder.TranscoderInput;
import org.apache.batik.transcoder.TranscoderOutput;
import org.apache.batik.transcoder.image.PNGTranscoder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/**
 * SVG to PNG at build time, through Apache Batik. Independent of Maven so it
 * can be tested without a Maven runtime; {@link ExportPngMojo} is the thin
 * wrapper a consumer's build calls.
 * <p>
 * TWO HAZARDS ARE HANDLED BEFORE BATIK SEES THE FILE:
 * <ul>
 * <li>VENDOR-PREFIXED CSS - Inkscape writes declarations such as
 * {@code -inkscape-font-specification} into {@code style}. An earlier Batik
 * was measured discarding every declaration that follows one, which cost a
 * letter its fill; Batik 1.19 was measured KEEPING the fill on the same shape
 * - {@code SvgPngTest}, 2026-09-25. The stripping stays so the result does
 * not depend on the Batik version: every declaration whose property starts
 * with {@code -} is removed from {@code style} attributes and
 * {@code <style>} elements; Batik renders none of them anyway.</li>
 * <li>AN UNRESOLVABLE FONT FAMILY - Batik falls back to another family
 * silently. Every run of text is checked BEFORE rendering: the first family
 * of its effective {@code font-family} - or Batik's own default when none is
 * declared - must resolve through Batik's own
 * {@link DefaultFontFamilyResolver}, or the export fails naming the file and
 * the family. Fonts passed to {@link #registerFonts(List)} count, provided
 * they are registered before Batik's resolver is first used in this JVM - it
 * reads the font list once, at class load.</li>
 * </ul>
 * The result is RGBA with a transparent ground, {@code nSize} x {@code nSize}
 * px; an SVG that is not square is fitted, not stretched.
 *
 * Author Claude/bentzn
 * Generated 2026-09-25T09:00:00Z
 */
public final class SvgPng {

    /** the SVG namespace */
    static final String STR_NS_SVG = "http://www.w3.org/2000/svg";

    /** the elements whose character data Batik lays out as text */
    static final Set<String> SET_TEXT = Set.of("text", "tspan", "textPath", "tref", "flowRoot", "flowPara",
            "flowSpan", "flowDiv", "flowLine");

    /** a vendor-prefixed declaration inside a style sheet */
    private static final Pattern PAT_VENDOR_RULE = Pattern.compile("(?<=[{;\\s])-[A-Za-z][\\w-]*\\s*:[^;}]*;?");


    /**
     * what an export did besides writing the file
     *
     * @param cntStripped vendor-prefixed declarations removed before rendering
     * @param lstWarning Batik's warnings, in the order it gave them
     */
    public record Result(int cntStripped, List<String> lstWarning) {

        public Result {
            lstWarning = List.copyOf(lstWarning);
        }

    }


    private SvgPng() {
    }


    /**
     * registers font files with the JVM, so a {@code font-family} naming them
     * resolves
     *
     * @param lstFont TrueType or OpenType files
     * @throws IOException when a file cannot be read
     * @throws FontFormatException when a file is not a font
     */
    public static void registerFonts(List<Path> lstFont) throws IOException, FontFormatException {
        GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
        for (Path pathFont : lstFont) {
            try (InputStream in = Files.newInputStream(pathFont)) {
                env.registerFont(Font.createFont(Font.TRUETYPE_FONT, in));
            }
        }
    }


    /**
     * renders one SVG to one PNG; nothing is written unless the render
     * succeeds
     *
     * @param pathSvg the source
     * @param pathPng the target, its directory created when missing
     * @param nSize width and height in px
     * @return what was stripped and what Batik warned about
     * @throws ExportException naming the file, on any failure
     */
    public static Result export(Path pathSvg, Path pathPng, int nSize) throws ExportException {
        if (nSize < 1)
            throw new ExportException(pathSvg + ": size must be at least 1 px, was " + nSize);
        Document doc = docParse(pathSvg);
        int cntStripped = stripVendorCss(doc);

        Set<String> setUnresolved = setUnresolvedFamily(doc);
        if (!setUnresolved.isEmpty())
            throw new ExportException(pathSvg + ": font-family does not resolve on this machine: "
                    + String.join(", ", setUnresolved)
                    + " - convert the text to paths, or pass the font file in <fonts>");

        List<String> lstWarning = new ArrayList<>();
        PNGTranscoder trc = new PNGTranscoder();
        trc.setErrorHandler(new ErrorHandler() {

            @Override
            public void error(TranscoderException ex) throws TranscoderException {
                throw ex;
            }


            @Override
            public void fatalError(TranscoderException ex) throws TranscoderException {
                throw ex;
            }


            @Override
            public void warning(TranscoderException ex) {
                lstWarning.add(ex.getMessage());
            }
        });
        trc.addTranscodingHint(SVGAbstractTranscoder.KEY_WIDTH, Float.valueOf(nSize));
        trc.addTranscodingHint(SVGAbstractTranscoder.KEY_HEIGHT, Float.valueOf(nSize));

        TranscoderInput input = new TranscoderInput(new ByteArrayInputStream(arrSerialise(doc, pathSvg)));
        input.setURI(pathSvg.toUri().toString());

        Path pathAbs = pathPng.toAbsolutePath();
        Path dirTarget = pathAbs.getParent();
        if (dirTarget == null)
            throw new ExportException(pathSvg + ": the target is not a file - " + pathPng);
        Path pathTmp = pathAbs.resolveSibling(pathAbs.getFileName() + ".tmp");
        try {
            Files.createDirectories(dirTarget);
            try (OutputStream out = Files.newOutputStream(pathTmp)) {
                trc.transcode(input, new TranscoderOutput(out));
            }
            Files.move(pathTmp, pathAbs, StandardCopyOption.REPLACE_EXISTING);
        }
        catch (IOException | TranscoderException | RuntimeException e) {
            try {
                Files.deleteIfExists(pathTmp);
            }
            catch (IOException eDelete) {
                e.addSuppressed(eDelete);
            }
            throw new ExportException(pathSvg + ": render failed - " + e.getMessage(), e);
        }
        return new Result(cntStripped, lstWarning);
    }


    static Document docParse(Path pathSvg) throws ExportException {
        try {
            DocumentBuilderFactory fac = DocumentBuilderFactory.newInstance();
            fac.setNamespaceAware(true);
            // internal entities expand - Illustrator writes them; nothing
            // external is loaded - no DTD, no entity
            fac.setExpandEntityReferences(true);
            fac.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            fac.setFeature("http://xml.org/sax/features/external-general-entities", false);
            fac.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            DocumentBuilder bld = fac.newDocumentBuilder();
            try (InputStream in = Files.newInputStream(pathSvg)) {
                return bld.parse(in, pathSvg.toUri().toString());
            }
        }
        catch (ParserConfigurationException | SAXException | IOException e) {
            throw new ExportException(pathSvg + ": not readable as XML - " + e.getMessage(), e);
        }
    }


    static byte[] arrSerialise(Document doc, Path pathSvg) throws ExportException {
        try {
            Transformer trf = TransformerFactory.newInstance().newTransformer();
            ByteArrayOutputStream bout = new ByteArrayOutputStream();
            trf.transform(new DOMSource(doc), new StreamResult(bout));
            return bout.toByteArray();
        }
        catch (TransformerException e) {
            throw new ExportException(pathSvg + ": could not be re-serialised - " + e.getMessage(), e);
        }
    }


    /**
     * removes every vendor-prefixed declaration from the document
     *
     * @param doc the parsed SVG, changed in place
     * @return the number of declarations removed
     */
    static int stripVendorCss(Document doc) {
        int cntStripped = 0;
        NodeList lstEl = doc.getElementsByTagNameNS("*", "*");
        for (int i = 0; i < lstEl.getLength(); i++) {
            Element el = (Element) lstEl.item(i);
            if (el.hasAttribute("style")) {
                String strOld = el.getAttribute("style");
                List<String> lstOld = lstDecl(strOld);
                List<String> lstKept = new ArrayList<>();
                for (String strDecl : lstOld) {
                    if (!strDecl.startsWith("-"))
                        lstKept.add(strDecl);
                }
                if (lstKept.size() != lstOld.size()) {
                    cntStripped += lstOld.size() - lstKept.size();
                    el.setAttribute("style", String.join(";", lstKept));
                }
            }
            if ("style".equals(el.getLocalName())) {
                String strSheet = el.getTextContent();
                Matcher mat = PAT_VENDOR_RULE.matcher(strSheet);
                int cntHere = 0;
                while (mat.find()) {
                    cntHere++;
                }
                if (cntHere > 0) {
                    cntStripped += cntHere;
                    el.setTextContent(PAT_VENDOR_RULE.matcher(strSheet).replaceAll(""));
                }
            }
        }
        return cntStripped;
    }


    /**
     * the declarations of a style attribute, trimmed, empty ones dropped; a
     * {@code ;} inside quotes does not split
     *
     * @param strStyle the attribute value
     * @return the declarations in order
     */
    static List<String> lstDecl(String strStyle) {
        List<String> lstDecl = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        char chQuote = 0;
        for (int i = 0; i < strStyle.length(); i++) {
            char ch = strStyle.charAt(i);
            if (chQuote != 0) {
                if (ch == chQuote)
                    chQuote = 0;
            }
            else if (ch == '\'' || ch == '"') {
                chQuote = ch;
            }
            else if (ch == ';') {
                addDecl(lstDecl, sb);
                continue;
            }
            sb.append(ch);
        }
        addDecl(lstDecl, sb);
        return lstDecl;
    }


    private static void addDecl(List<String> lstDecl, StringBuilder sb) {
        String strDecl = sb.toString().trim();
        if (!strDecl.isEmpty())
            lstDecl.add(strDecl);
        sb.setLength(0);
    }


    /**
     * the value of one property in a style attribute, the last one winning
     *
     * @param strStyle the attribute value, possibly empty
     * @param strName the property
     * @return the value, or null when the property is absent
     */
    static String strProp(String strStyle, String strName) {
        String strValue = null;
        for (String strDecl : lstDecl(strStyle)) {
            int idx = strDecl.indexOf(':');
            if (idx > 0 && strDecl.substring(0, idx).trim().equalsIgnoreCase(strName))
                strValue = strDecl.substring(idx + 1).trim();
        }
        return strValue;
    }


    /**
     * the families that do not resolve, one entry per family, with where the
     * first use of it is
     *
     * @param doc the parsed SVG
     * @return empty when every run of text resolves
     */
    static Set<String> setUnresolvedFamily(Document doc) {
        Set<String> setUnresolved = new LinkedHashSet<>();
        collectUnresolved(doc.getDocumentElement(), setUnresolved);
        return setUnresolved;
    }


    private static void collectUnresolved(Element el, Set<String> setUnresolved) {
        boolean bText = STR_NS_SVG.equals(el.getNamespaceURI()) && SET_TEXT.contains(el.getLocalName());
        NodeList lstChild = el.getChildNodes();
        for (int i = 0; i < lstChild.getLength(); i++) {
            Node node = lstChild.item(i);
            short nType = node.getNodeType();
            if (nType == Node.ELEMENT_NODE) {
                collectUnresolved((Element) node, setUnresolved);
            }
            else if (bText && (nType == Node.TEXT_NODE || nType == Node.CDATA_SECTION_NODE)
                    && !node.getNodeValue().isBlank()) {
                String strDeclared = strFamilyOf(el);
                String strList = strDeclared != null ? strDeclared
                        : SVGAbstractTranscoder.DEFAULT_DEFAULT_FONT_FAMILY;
                String strFirst = strFirstFamily(strList);
                if (DefaultFontFamilyResolver.SINGLETON.resolve(strFirst) == null) {
                    String strWhere = el.hasAttribute("id") ? " <" + el.getLocalName() + " id=\""
                            + el.getAttribute("id") + "\">" : " <" + el.getLocalName() + ">";
                    setUnresolved.add("'" + strFirst + "'"
                            + (strDeclared == null ? " (none declared - Batik's default)" : "") + " at"
                            + strWhere);
                }
            }
        }
    }


    /**
     * the font-family in effect on an element: its own style, then its own
     * attribute, then the same on each ancestor
     *
     * @param el the element holding the text
     * @return the declared list, or null when nothing declares one
     */
    static String strFamilyOf(Element el) {
        Node node = el;
        while (node instanceof Element elCur) {
            String strStyle = strProp(elCur.getAttribute("style"), "font-family");
            if (strStyle != null)
                return strStyle;
            if (elCur.hasAttribute("font-family"))
                return elCur.getAttribute("font-family");
            node = elCur.getParentNode();
        }
        return null;
    }


    /**
     * the first family of a CSS font-family list, unquoted
     *
     * @param strList the list
     * @return the first family
     */
    static String strFirstFamily(String strList) {
        String strFirst = strList;
        char chQuote = 0;
        for (int i = 0; i < strList.length(); i++) {
            char ch = strList.charAt(i);
            if (chQuote != 0) {
                if (ch == chQuote)
                    chQuote = 0;
            }
            else if (ch == '\'' || ch == '"') {
                chQuote = ch;
            }
            else if (ch == ',') {
                strFirst = strList.substring(0, i);
                break;
            }
        }
        strFirst = strFirst.replace("!important", "").trim();
        if (strFirst.length() >= 2 && (strFirst.charAt(0) == '\'' || strFirst.charAt(0) == '"')
                && strFirst.charAt(strFirst.length() - 1) == strFirst.charAt(0))
            strFirst = strFirst.substring(1, strFirst.length() - 1).trim();
        return strFirst;
    }

}
