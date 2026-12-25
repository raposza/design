// Copyright (c) 2026 bentzn
// SPDX-License-Identifier: Apache-2.0
package com.raposza.design;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import org.junit.jupiter.api.Test;

/**
 * The reset is the upstream file, unmodified: a correction made in it would be
 * lost, unseen, at its next version.
 *
 * Author Claude/bentzn
 * Generated 2026-12-24T15:47:30Z
 */
class ResetTest {

    private static final String STR_DIR = "/META-INF/resources/raposza/";

    /** modern-normalize 3.0.1, as npm carries it. */
    private static final String STR_SHA256 = "b4ad31da9b1b17de182a08e4c39159496574d90a82464c6d5afeda7133f0e110";


    @Test
    void theResetIsTheUpstreamFile() throws IOException, NoSuchAlgorithmException {
        byte[] arrDigest = MessageDigest.getInstance("SHA-256").digest(arrRead("modern-normalize.css"));
        assertEquals(STR_SHA256, HexFormat.of().formatHex(arrDigest));
    }


    @Test
    void itsLicenceIsBesideIt() throws IOException {
        String strLicence = new String(arrRead("LICENSE-modern-normalize.txt"), StandardCharsets.UTF_8);
        assertTrue(strLicence.startsWith("MIT License"));
        assertTrue(strLicence.contains("Sindre Sorhus"));
    }


    private static byte[] arrRead(String strName) throws IOException {
        try (InputStream in = ResetTest.class.getResourceAsStream(STR_DIR + strName)) {
            assertNotNull(in, "not on the classpath: " + STR_DIR + strName);
            return in.readAllBytes();
        }
    }

}
