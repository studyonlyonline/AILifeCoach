package org.humanclone.ai.life_manager.summary.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link SummaryResponseFormatter}.
 */
class SummaryResponseFormatterTest {

    @Test
    void parse_validJsonWithCategories_returnsThoughtSummary() {
        String json = """
                {
                  "categories": [
                    {
                      "category": "Work",
                      "points": ["Finish report", "Schedule meeting"]
                    }
                  ],
                  "message": null
                }
                """;

        ThoughtSummary result = SummaryResponseFormatter.parse(json);

        assertEquals(1, result.getCategories().size());
        assertEquals("Work", result.getCategories().get(0).getCategory());
        assertEquals(List.of("Finish report", "Schedule meeting"), result.getCategories().get(0).getPoints());
        assertNull(result.getMessage());
    }

    @Test
    void parse_validJsonWithMessage_returnsThoughtSummaryWithMessage() {
        String json = """
                {
                  "categories": [],
                  "message": "No thoughts found for the requested time period."
                }
                """;

        ThoughtSummary result = SummaryResponseFormatter.parse(json);

        assertTrue(result.getCategories().isEmpty());
        assertEquals("No thoughts found for the requested time period.", result.getMessage());
    }

    @Test
    void parse_validJsonWithMultipleCategories_returnsAllCategories() {
        String json = """
                {
                  "categories": [
                    { "category": "Work", "points": ["Task A"] },
                    { "category": "Personal", "points": ["Task B", "Task C"] }
                  ],
                  "message": null
                }
                """;

        ThoughtSummary result = SummaryResponseFormatter.parse(json);

        assertEquals(2, result.getCategories().size());
        assertEquals("Work", result.getCategories().get(0).getCategory());
        assertEquals("Personal", result.getCategories().get(1).getCategory());
    }

    @Test
    void parse_nullJson_throwsSummarizationException() {
        assertThrows(SummarizationException.class, () -> SummaryResponseFormatter.parse(null));
    }

    @Test
    void parse_invalidJson_throwsSummarizationException() {
        assertThrows(SummarizationException.class, () -> SummaryResponseFormatter.parse("not json"));
    }

    @Test
    void parse_missingCategoriesArray_throwsSummarizationException() {
        assertThrows(SummarizationException.class, () -> SummaryResponseFormatter.parse("{}"));
    }

    @Test
    void parse_categoriesNotArray_throwsSummarizationException() {
        assertThrows(SummarizationException.class,
                () -> SummaryResponseFormatter.parse("{\"categories\": \"not an array\"}"));
    }

    @Test
    void parse_categoryMissingCategoryField_throwsSummarizationException() {
        String json = "{\"categories\": [{\"points\": [\"a\"]}]}";
        assertThrows(SummarizationException.class, () -> SummaryResponseFormatter.parse(json));
    }

    @Test
    void parse_categoryMissingPointsField_throwsSummarizationException() {
        String json = "{\"categories\": [{\"category\": \"Work\"}]}";
        assertThrows(SummarizationException.class, () -> SummaryResponseFormatter.parse(json));
    }

    @Test
    void parse_pointsContainsNonString_throwsSummarizationException() {
        String json = "{\"categories\": [{\"category\": \"Work\", \"points\": [123]}]}";
        assertThrows(SummarizationException.class, () -> SummaryResponseFormatter.parse(json));
    }

    @Test
    void parse_categoryFieldNotString_throwsSummarizationException() {
        String json = "{\"categories\": [{\"category\": 42, \"points\": [\"a\"]}]}";
        assertThrows(SummarizationException.class, () -> SummaryResponseFormatter.parse(json));
    }

    @Test
    void format_validThoughtSummary_producesExpectedJson() {
        ThoughtSummary summary = new ThoughtSummary(
                List.of(new CategoryGroup("Work", List.of("Finish report"))),
                null
        );

        String json = SummaryResponseFormatter.format(summary);

        assertTrue(json.contains("\"categories\""));
        assertTrue(json.contains("\"Work\""));
        assertTrue(json.contains("\"Finish report\""));
        assertTrue(json.contains("\"message\":null"));
    }

    @Test
    void format_summaryWithMessage_includesMessage() {
        ThoughtSummary summary = new ThoughtSummary(List.of(), "No thoughts found.");

        String json = SummaryResponseFormatter.format(summary);

        assertTrue(json.contains("\"message\":\"No thoughts found.\""));
    }

    @Test
    void format_nullSummary_throwsSummarizationException() {
        assertThrows(SummarizationException.class, () -> SummaryResponseFormatter.format(null));
    }

    @Test
    void roundTrip_formatThenParse_producesEquivalentSummary() {
        ThoughtSummary original = new ThoughtSummary(
                List.of(
                        new CategoryGroup("Work", List.of("Task A", "Task B")),
                        new CategoryGroup("Personal", List.of("Call mom"))
                ),
                null
        );

        String json = SummaryResponseFormatter.format(original);
        ThoughtSummary parsed = SummaryResponseFormatter.parse(json);

        assertEquals(original, parsed);
    }

    @Test
    void roundTrip_withMessage_producesEquivalentSummary() {
        ThoughtSummary original = new ThoughtSummary(List.of(), "Some message");

        String json = SummaryResponseFormatter.format(original);
        ThoughtSummary parsed = SummaryResponseFormatter.parse(json);

        assertEquals(original, parsed);
    }
}
