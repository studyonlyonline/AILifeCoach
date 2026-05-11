package org.humanclone.ai.life_manager.summary.domain;

import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.NotBlank;
import net.jqwik.api.constraints.Size;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Property-based tests for {@link SummaryResponseFormatter}.
 *
 * Feature: thought-summarization
 */
class SummaryResponseFormatterPropertyTest {

    /**
     * Property 5: ThoughtSummary serialization round-trip
     *
     * For any valid ThoughtSummary object (with non-empty category names and non-empty points lists),
     * parse(format(summary)) produces a ThoughtSummary equivalent to the original.
     *
     * **Validates: Requirements 8.1, 8.2, 8.3**
     */
    @Property(tries = 200)
    @Tag("Feature: thought-summarization, Property 5: ThoughtSummary serialization round-trip")
    void roundTrip_parseFormatProducesEquivalentSummary(
            @ForAll("validThoughtSummaries") ThoughtSummary original) {

        String json = SummaryResponseFormatter.format(original);
        ThoughtSummary parsed = SummaryResponseFormatter.parse(json);

        assertEquals(original, parsed,
                "Round-trip failed: parse(format(summary)) should produce an equivalent ThoughtSummary");
    }

    /**
     * Property 6: Invalid JSON throws SummarizationException
     *
     * For any string that is not valid JSON or does not conform to the expected ThoughtSummary schema,
     * parse() throws a SummarizationException.
     *
     * **Validates: Requirements 5.4, 8.4**
     */
    @Property(tries = 200)
    @Tag("Feature: thought-summarization, Property 6: Invalid JSON throws SummarizationException")
    void invalidJson_throwsSummarizationException(
            @ForAll("invalidJsonStrings") String invalidJson) {

        assertThrows(SummarizationException.class,
                () -> SummaryResponseFormatter.parse(invalidJson),
                "parse() should throw SummarizationException for invalid/non-conforming JSON: " + invalidJson);
    }

    // --- Generators ---

    @Provide
    Arbitrary<ThoughtSummary> validThoughtSummaries() {
        Arbitrary<String> categoryNames = Arbitraries.strings()
                .alpha()
                .ofMinLength(1)
                .ofMaxLength(30);

        Arbitrary<String> pointStrings = Arbitraries.strings()
                .alpha()
                .ofMinLength(1)
                .ofMaxLength(50);

        Arbitrary<List<String>> pointsLists = pointStrings.list().ofMinSize(1).ofMaxSize(5);

        Arbitrary<CategoryGroup> categoryGroups = Combinators.combine(categoryNames, pointsLists)
                .as(CategoryGroup::new);

        Arbitrary<List<CategoryGroup>> categoriesLists = categoryGroups.list().ofMinSize(1).ofMaxSize(5);

        Arbitrary<String> messages = Arbitraries.oneOf(
                Arbitraries.just(null),
                Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(50)
        );

        return Combinators.combine(categoriesLists, messages)
                .as(ThoughtSummary::new);
    }

    @Provide
    Arbitrary<String> invalidJsonStrings() {
        // Mix of different kinds of invalid inputs
        return Arbitraries.oneOf(
                // Not valid JSON at all
                nonJsonStrings(),
                // Valid JSON but missing "categories" array
                jsonMissingCategories(),
                // Valid JSON with "categories" not being an array
                jsonCategoriesWrongType(),
                // Valid JSON with category entries missing "category" field
                jsonMissingCategoryField(),
                // Valid JSON with category entries missing "points" field
                jsonMissingPointsField(),
                // Valid JSON with "points" not being an array
                jsonPointsWrongType(),
                // Valid JSON with non-string values in "points"
                jsonPointsContainNonStrings(),
                // Valid JSON with "category" not being a string
                jsonCategoryFieldWrongType()
        );
    }

    private Arbitrary<String> nonJsonStrings() {
        return Arbitraries.oneOf(
                Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(20),
                Arbitraries.of("", "{invalid", "[1,2,3", "null", "true", "42", "{{}")
        );
    }

    private Arbitrary<String> jsonMissingCategories() {
        return Arbitraries.of(
                "{}",
                "{\"message\": \"hello\"}",
                "{\"data\": []}",
                "{\"cats\": []}"
        );
    }

    private Arbitrary<String> jsonCategoriesWrongType() {
        return Arbitraries.of(
                "{\"categories\": \"not an array\"}",
                "{\"categories\": 42}",
                "{\"categories\": true}",
                "{\"categories\": null}"
        );
    }

    private Arbitrary<String> jsonMissingCategoryField() {
        return Arbitraries.of(
                "{\"categories\": [{\"points\": [\"a\"]}]}",
                "{\"categories\": [{\"name\": \"Work\", \"points\": [\"a\"]}]}"
        );
    }

    private Arbitrary<String> jsonMissingPointsField() {
        return Arbitraries.of(
                "{\"categories\": [{\"category\": \"Work\"}]}",
                "{\"categories\": [{\"category\": \"Work\", \"items\": [\"a\"]}]}"
        );
    }

    private Arbitrary<String> jsonPointsWrongType() {
        return Arbitraries.of(
                "{\"categories\": [{\"category\": \"Work\", \"points\": \"not array\"}]}",
                "{\"categories\": [{\"category\": \"Work\", \"points\": 42}]}",
                "{\"categories\": [{\"category\": \"Work\", \"points\": null}]}"
        );
    }

    private Arbitrary<String> jsonPointsContainNonStrings() {
        return Arbitraries.of(
                "{\"categories\": [{\"category\": \"Work\", \"points\": [123]}]}",
                "{\"categories\": [{\"category\": \"Work\", \"points\": [true]}]}",
                "{\"categories\": [{\"category\": \"Work\", \"points\": [null]}]}",
                "{\"categories\": [{\"category\": \"Work\", \"points\": [{\"a\":1}]}]}"
        );
    }

    private Arbitrary<String> jsonCategoryFieldWrongType() {
        return Arbitraries.of(
                "{\"categories\": [{\"category\": 42, \"points\": [\"a\"]}]}",
                "{\"categories\": [{\"category\": true, \"points\": [\"a\"]}]}",
                "{\"categories\": [{\"category\": null, \"points\": [\"a\"]}]}",
                "{\"categories\": [{\"category\": [\"Work\"], \"points\": [\"a\"]}]}"
        );
    }
}
