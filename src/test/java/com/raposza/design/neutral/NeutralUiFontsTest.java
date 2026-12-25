// Copyright (c) 2026 bentzn
// SPDX-License-Identifier: Apache-2.0
package com.raposza.design.neutral;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Font;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Author Claude/bentzn
 * Generated 2026-12-24T15:49:55Z
 */
class NeutralUiFontsTest {

    @Test
    void everyMonospacedFaceIsInTheJarAndTheFamilyResolves() {
        assertEquals(UiFonts.LST_FACE.size(), UiFonts.install().size());
        assertEquals(UiFonts.STR_FAMILY_MONO, UiFonts.fontMono(13).getFamily());
    }


    @Test
    void textIsArialAndItsStandInWhereThereIsNone() {
        assertEquals("Arial", UiFonts.strFirst(List.of("Helvetica", "Liberation Sans", "Arial")));
        assertEquals("Liberation Sans", UiFonts.strFirst(List.of("DejaVu Sans", "Liberation Sans")));
        assertEquals(Font.SANS_SERIF, UiFonts.strFirst(List.of("DejaVu Sans")));
    }

}
