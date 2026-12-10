package com.dmart.dmart.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class CompactPasswordEncoderTest {
    private final CompactPasswordEncoder encoder = new CompactPasswordEncoder();

    @Test
    void storesNewPasswordHashWithinAccountsColumnLimit() {
        String encoded = encoder.encode("a-strong-password");

        assertEquals(48, encoded.length());
        assertTrue(encoder.matches("a-strong-password", encoded));
        assertFalse(encoder.matches("a-different-password", encoded));
    }

    @Test
    void continuesToAuthenticatePlaintextSeedAccounts() {
        assertTrue(encoder.matches("123456", "123456"));
        assertFalse(encoder.matches("wrong", "123456"));
    }
}
