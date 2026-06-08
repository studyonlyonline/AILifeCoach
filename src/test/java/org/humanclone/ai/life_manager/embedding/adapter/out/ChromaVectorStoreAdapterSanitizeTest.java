package org.humanclone.ai.life_manager.embedding.adapter.out;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Example-based tests for {@link ChromaVectorStoreAdapter#sanitize(String)}.
 *
 * <p>Lives in the same package as {@code ChromaVectorStoreAdapter} so that the
 * package-private {@code sanitize} helper is reachable without changing its
 * visibility.
 *
 * <p>Validates Requirement 7.4: the sanitized model name is a non-empty
 * {@code [a-z0-9._-]+} string produced by replacing every {@code ':'} with
 * {@code '-'} and then replacing every character outside the allowed set with
 * {@code '-'}, with empty/blank input mapped to the literal {@code "unknown"}.
 */
class ChromaVectorStoreAdapterSanitizeTest {

    /** The character class required by Requirement 7.4 for the sanitized suffix. */
    private static final Pattern ALLOWED_CHARSET = Pattern.compile("^[a-z0-9._-]+$");

    /**
     * Asserts the invariants every {@code sanitize} result must satisfy:
     * non-null, non-empty, and entirely within the {@code [a-z0-9._-]} alphabet.
     */
    private static void assertValidCollectionSuffix(String result) {
        assertNotNull(result, "sanitize result must not be null");
        assertFalse(result.isEmpty(), "sanitize result must not be empty");
        assertTrue(ALLOWED_CHARSET.matcher(result).matches(),
                "sanitize result '" + result + "' must match " + ALLOWED_CHARSET.pattern());
    }

    /**
     * Representative inputs paired with their expected sanitized output. Covers
     * typical model names (with and without dotted version suffixes), uppercase
     * input, embedded slashes, and unicode characters.
     */
    @ParameterizedTest(name = "[{index}] sanitize(\"{0}\") -> \"{1}\"")
    @CsvSource(textBlock = """
            'mxbai-embed-large:latest', 'mxbai-embed-large-latest'
            'nomic-embed-text:v1.5',    'nomic-embed-text-v1.5'
            'MXBAI',                    'mxbai'
            'org/foo:bar',              'org-foo-bar'
            """)
    void representativeInputs_produceExpectedSanitizedOutput(String input, String expected) {
        String result = ChromaVectorStoreAdapter.sanitize(input);

        assertEquals(expected, result);
        assertValidCollectionSuffix(result);
    }

    @Test
    void uppercaseInput_isLowercased() {
        // Belt-and-braces beyond the parameterized row: confirm a mixed-case
        // multi-segment string is fully lowercased.
        String result = ChromaVectorStoreAdapter.sanitize("MXBAI-EMBED-LARGE");

        assertEquals("mxbai-embed-large", result);
        assertValidCollectionSuffix(result);
    }

    @Test
    void unicodeCharacters_areReplacedWithDash() {
        // Non-ASCII and emoji code points are outside [a-z0-9._-] so the regex
        // step replaces them with '-'. The result must still be non-empty and
        // match the allowed charset; we don't pin its exact value because the
        // emoji code point spans two UTF-16 units.
        String result = ChromaVectorStoreAdapter.sanitize("m\u00f6del:\uD83D\uDE80");

        assertValidCollectionSuffix(result);
        assertFalse(result.contains("\u00f6"),
                "non-ASCII characters must not survive sanitize");
        assertFalse(result.contains("\uD83D"),
                "emoji code points must not survive sanitize");
    }

    @Test
    void emptyString_mapsToUnknown() {
        String result = ChromaVectorStoreAdapter.sanitize("");

        assertEquals("unknown", result);
        assertValidCollectionSuffix(result);
    }

    @Test
    void allWhitespace_mapsToUnknown() {
        // Per task 12.1: all-whitespace input must collapse to the literal
        // "unknown" sentinel, not to a string of dashes. This guarantees that
        // a misconfigured model property never produces a meaningless
        // collection name like "thoughts_---".
        String result = ChromaVectorStoreAdapter.sanitize("   ");

        assertEquals("unknown", result);
        assertValidCollectionSuffix(result);
    }

    @Test
    void nullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> ChromaVectorStoreAdapter.sanitize(null));
    }
}
