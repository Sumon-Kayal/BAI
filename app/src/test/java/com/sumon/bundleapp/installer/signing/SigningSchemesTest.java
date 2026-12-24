package com.sumon.bundleapp.installer.signing;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SigningSchemesTest {
    @Test
    public void v3IsOfferedStartingWithAndroidPie() {
        assertTrue(SigningSchemes.isSupportedOnSdk(SigningSchemes.SCHEME_V2, 23));
        assertFalse(SigningSchemes.isSupportedOnSdk(SigningSchemes.SCHEME_V3, 27));
        assertTrue(SigningSchemes.isSupportedOnSdk(SigningSchemes.SCHEME_V3, 28));
    }

    @Test
    public void androidSixAlwaysHasV1() {
        for (int selection = 0; selection < 8; selection++)
            assertTrue(new SigningSchemes(selection).resolveForSdk(23).has(SigningSchemes.SCHEME_V1));
    }

    @Test
    public void prePieV3OnlySelectionGetsV2() {
        SigningSchemes resolved = new SigningSchemes(SigningSchemes.SCHEME_V3).resolveForSdk(24);
        assertTrue(resolved.has(SigningSchemes.SCHEME_V2));
        assertFalse(resolved.has(SigningSchemes.SCHEME_V1));
    }

    @Test
    public void modernDefaultAndV1OnlySelectionAreVerifiable() {
        SigningSchemes defaults = new SigningSchemes(0).resolveForSdk(35);
        assertTrue(defaults.has(SigningSchemes.SCHEME_V2));
        assertTrue(defaults.has(SigningSchemes.SCHEME_V3));
        assertTrue(new SigningSchemes(SigningSchemes.SCHEME_V1).resolveForSdk(35).has(SigningSchemes.SCHEME_V2));
    }
}
