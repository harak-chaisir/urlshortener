package com.urlshort.urlshort.application.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for UrlShortCodeGenerator
 */
class UrlShortCodeGeneratorTest {

    private final UrlShortCodeGenerator generator = new UrlShortCodeGenerator();

    @Test
    void testEncodeToBase62_SmallNumber() {
        // ID 1 should encode to "aaaaaab" (7 chars, padded with 'a')
        String result = generator.encodeToBase62(1);
        assertEquals(7, result.length(), "Short code should be 7 characters");
        assertEquals("aaaaaab", result);
    }

    @Test
    void testEncodeToBase62_LargerNumber() {
        // Test with a larger ID
        String result = generator.encodeToBase62(1000000);
        assertEquals(7, result.length(), "Short code should be 7 characters");
        assertNotNull(result);
    }

    @Test
    void testEncodeToBase62_MaxLong() {
        // Test with very large ID (near Long.MAX_VALUE)
        // Should still produce a valid Base62 string
        String result = generator.encodeToBase62(Long.MAX_VALUE);
        assertNotNull(result);
        assertTrue(result.length() >= 7, "Large numbers may exceed 7 chars");
    }

    @Test
    void testEncodeToBase62_SequentialIds() {
        // Sequential IDs should produce different codes
        String code1 = generator.encodeToBase62(1);
        String code2 = generator.encodeToBase62(2);
        String code3 = generator.encodeToBase62(3);

        assertNotEquals(code1, code2);
        assertNotEquals(code2, code3);
        assertNotEquals(code1, code3);
    }

    @Test
    void testEncodeToBase62_InvalidInput_Zero() {
        assertThrows(IllegalArgumentException.class, () -> {
            generator.encodeToBase62(0);
        }, "Should throw exception for zero");
    }

    @Test
    void testEncodeToBase62_InvalidInput_Negative() {
        assertThrows(IllegalArgumentException.class, () -> {
            generator.encodeToBase62(-1);
        }, "Should throw exception for negative number");
    }

    @Test
    void testDecodeFromBase62_ValidCode() {
        long originalId = 12345;
        String encoded = generator.encodeToBase62(originalId);
        long decoded = generator.decodeFromBase62(encoded);
        assertEquals(originalId, decoded, "Decoded ID should match original");
    }

    @Test
    void testDecodeFromBase62_RoundTrip() {
        // Test round-trip encoding/decoding for various IDs
        long[] testIds = {1, 10, 100, 1000, 10000, 100000, 1000000};

        for (long id : testIds) {
            String encoded = generator.encodeToBase62(id);
            long decoded = generator.decodeFromBase62(encoded);
            assertEquals(id, decoded, "Round-trip should preserve ID: " + id);
        }
    }

    @Test
    void testDecodeFromBase62_InvalidCharacter() {
        assertThrows(IllegalArgumentException.class, () -> {
            generator.decodeFromBase62("abc-xyz");  // Contains invalid character '-'
        }, "Should throw exception for invalid character");
    }

    @Test
    void testDecodeFromBase62_NullInput() {
        assertThrows(IllegalArgumentException.class, () -> {
            generator.decodeFromBase62(null);
        }, "Should throw exception for null input");
    }

    @Test
    void testDecodeFromBase62_EmptyString() {
        assertThrows(IllegalArgumentException.class, () -> {
            generator.decodeFromBase62("");
        }, "Should throw exception for empty string");
    }

    @Test
    void testBase62Alphabet_OnlyUrlSafeCharacters() {
        // Generate codes for 100 IDs and verify they only contain URL-safe chars
        for (int i = 1; i <= 100; i++) {
            String code = generator.encodeToBase62(i);
            assertTrue(code.matches("^[a-zA-Z0-9]+$"),
                "Code should only contain alphanumeric characters: " + code);
        }
    }

    @Test
    void testUniqueness_LargeSet() {
        // Generate 10,000 codes and verify they're all unique
        java.util.Set<String> codes = new java.util.HashSet<>();
        for (long i = 1; i <= 10000; i++) {
            String code = generator.encodeToBase62(i);
            assertTrue(codes.add(code), "Code should be unique: " + code);
        }
        assertEquals(10000, codes.size(), "Should have 10,000 unique codes");
    }
}
