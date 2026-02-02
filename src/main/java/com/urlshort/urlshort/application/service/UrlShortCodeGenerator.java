package com.urlshort.urlshort.application.service;

/**
 * Generates unique short codes for a URL shortener service using Base62 encoding.
 *
 * DESIGN RATIONALE:
 * -----------------
 * At the scale of 1,160 writes/sec and 365 billion total records over 10 years,
 * the strategy must satisfy two hard constraints:
 *   1. Zero collision-check round-trips to the database on every write.
 *   2. A keyspace large enough to cover 365 billion unique codes without exhaustion.
 *
 * APPROACH: Unique ID → Base62 Encoding
 * --------------------------------------
 * Instead of hashing the URL (which requires collision detection), we generate a
 * globally unique numeric ID first, then encode it into a Base62 string.
 *
 * - Base62 alphabet: [a-z, A-Z, 0-9] — 62 characters, all URL-safe, no special chars.
 * - A 7-character Base62 string supports 62^7 = ~3.5 trillion unique codes,
 *   which comfortably exceeds the 365 billion record requirement.
 * - The unique ID can come from any collision-free source:
 *     • A database auto-increment sequence (simple, reliable)
 *     • A Snowflake-style distributed ID generator (high-throughput, no DB dependency)
 *     • A distributed counter (e.g., Redis INCR)
 *
 * WHY NOT HASH THE URL?
 * ---------------------
 * Hashing (MD5, SHA, etc.) maps an input to a fixed-size output. When you truncate
 * that hash to 6–8 characters, the effective keyspace shrinks dramatically, and
 * collisions become statistically likely at scale. Detecting collisions then requires
 * a database query per write, which adds latency and doesn't scale well under load.
 * A pre-generated unique ID sidesteps this entirely.
 */
public class UrlShortCodeGenerator {

    // Base62 alphabet: lowercase, uppercase, digits — all URL-safe characters.
    private static final String BASE62_ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int BASE = BASE62_ALPHABET.length(); // 62

    // Target length of the generated short code.
    // 7 chars → 62^7 ≈ 3.5 trillion unique codes (covers 365B records with headroom).
    private static final int SHORT_CODE_LENGTH = 7;

    /**
     * Converts a unique numeric ID into a Base62-encoded short code.
     *
     * This is the core encoding method. It works like converting a number
     * from base-10 to base-62, picking one character from the alphabet per digit.
     *
     * @param uniqueId A globally unique, positive numeric identifier.
     *                 This should come from a collision-free source such as
     *                 a database sequence, Snowflake ID, or distributed counter.
     * @return A Base62-encoded string of exactly SHORT_CODE_LENGTH characters.
     * @throws IllegalArgumentException if uniqueId is negative or zero.
     */
    public String encodeToBase62(long uniqueId) {
        if (uniqueId <= 0) {
            throw new IllegalArgumentException("uniqueId must be a positive number, received: " + uniqueId);
        }

        StringBuilder shortCode = new StringBuilder();
        long remaining = uniqueId;

        // Repeatedly divide by 62, collecting the remainder as the next character.
        // This is equivalent to base conversion from base-10 to base-62.
        while (remaining > 0) {
            int remainderIndex = (int) (remaining % BASE);
            shortCode.append(BASE62_ALPHABET.charAt(remainderIndex));
            remaining /= BASE;
        }

        // Pad with the first alphabet character ('a') if the result is shorter
        // than the target length. This ensures all codes are the same length,
        // which simplifies routing and URL parsing.
        while (shortCode.length() < SHORT_CODE_LENGTH) {
            shortCode.append(BASE62_ALPHABET.charAt(0));
        }

        // Reverse because we built the string from least-significant to most-significant digit.
        return shortCode.reverse().toString();
    }

    /**
     * Decodes a Base62-encoded short code back to its numeric ID.
     * Useful for debugging and analytics.
     *
     * @param shortCode The Base62-encoded short code
     * @return The original numeric ID
     * @throws IllegalArgumentException if shortCode contains invalid characters
     */
    public long decodeFromBase62(String shortCode) {
        if (shortCode == null || shortCode.isEmpty()) {
            throw new IllegalArgumentException("shortCode cannot be null or empty");
        }

        long id = 0;
        for (int i = 0; i < shortCode.length(); i++) {
            char c = shortCode.charAt(i);
            int value = BASE62_ALPHABET.indexOf(c);
            if (value == -1) {
                throw new IllegalArgumentException("Invalid character in shortCode: " + c);
            }
            id = id * BASE + value;
        }

        return id;
    }
}
