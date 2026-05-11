package org.humanclone.ai.life_manager.summary.domain;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure utility class for parsing LLM JSON responses into {@link ThoughtSummary}
 * and formatting {@link ThoughtSummary} back to JSON.
 *
 * <p>This class has no instance state — all methods are static.
 */
public final class SummaryResponseFormatter {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private SummaryResponseFormatter() {
        // Utility class — no instantiation
    }

    /**
     * Parses a JSON string into a {@link ThoughtSummary}.
     *
     * @param json the JSON string to parse
     * @return the parsed ThoughtSummary
     * @throws SummarizationException if the JSON is invalid or does not conform to the expected schema
     */
    public static ThoughtSummary parse(String json) {
        if (json == null) {
            throw new SummarizationException("Cannot parse null JSON string");
        }

        // Strip markdown code fences that LLMs often wrap around JSON responses
        String cleaned = stripMarkdownCodeFences(json);

        JsonNode root;
        try {
            root = MAPPER.readTree(cleaned);
        } catch (JsonProcessingException e) {
            throw new SummarizationException("Invalid JSON: " + e.getMessage(), e);
        }

        if (root == null || !root.isObject()) {
            throw new SummarizationException("Expected a JSON object at the root level");
        }

        JsonNode categoriesNode = root.get("categories");
        if (categoriesNode == null || !categoriesNode.isArray()) {
            throw new SummarizationException("Missing or invalid 'categories' array in JSON");
        }

        List<CategoryGroup> categories = new ArrayList<>();
        for (int i = 0; i < categoriesNode.size(); i++) {
            JsonNode groupNode = categoriesNode.get(i);
            if (!groupNode.isObject()) {
                throw new SummarizationException(
                        "Expected a JSON object for category at index " + i);
            }

            JsonNode categoryNameNode = groupNode.get("category");
            if (categoryNameNode == null || !categoryNameNode.isTextual()) {
                throw new SummarizationException(
                        "Missing or invalid 'category' field at index " + i);
            }

            JsonNode pointsNode = groupNode.get("points");
            if (pointsNode == null || !pointsNode.isArray()) {
                throw new SummarizationException(
                        "Missing or invalid 'points' array at index " + i);
            }

            List<String> points = new ArrayList<>();
            for (int j = 0; j < pointsNode.size(); j++) {
                JsonNode pointNode = pointsNode.get(j);
                if (!pointNode.isTextual()) {
                    throw new SummarizationException(
                            "Expected a string for point at index " + j + " in category '" + categoryNameNode.asText() + "'");
                }
                points.add(pointNode.asText());
            }

            categories.add(new CategoryGroup(categoryNameNode.asText(), points));
        }

        JsonNode messageNode = root.get("message");
        String message = (messageNode != null && !messageNode.isNull()) ? messageNode.asText() : null;

        return new ThoughtSummary(categories, message);
    }

    /**
     * Serializes a {@link ThoughtSummary} to a JSON string matching the expected schema.
     *
     * @param summary the ThoughtSummary to format
     * @return the JSON string
     * @throws SummarizationException if serialization fails
     */
    public static String format(ThoughtSummary summary) {
        if (summary == null) {
            throw new SummarizationException("Cannot format null ThoughtSummary");
        }

        try {
            ObjectNode root = MAPPER.createObjectNode();

            ArrayNode categoriesArray = MAPPER.createArrayNode();
            for (CategoryGroup group : summary.getCategories()) {
                ObjectNode groupNode = MAPPER.createObjectNode();
                groupNode.put("category", group.getCategory());

                ArrayNode pointsArray = MAPPER.createArrayNode();
                for (String point : group.getPoints()) {
                    pointsArray.add(point);
                }
                groupNode.set("points", pointsArray);

                categoriesArray.add(groupNode);
            }
            root.set("categories", categoriesArray);

            if (summary.getMessage() != null) {
                root.put("message", summary.getMessage());
            } else {
                root.putNull("message");
            }

            return MAPPER.writeValueAsString(root);
        } catch (JsonProcessingException e) {
            throw new SummarizationException("Failed to serialize ThoughtSummary to JSON", e);
        }
    }

    /**
     * Strips markdown code fences from LLM responses.
     * LLMs often wrap JSON in ```json ... ``` or ``` ... ``` blocks.
     */
    static String stripMarkdownCodeFences(String text) {
        String trimmed = text.strip();
        if (trimmed.startsWith("```")) {
            // Remove opening fence (with optional language tag like ```json)
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline != -1) {
                trimmed = trimmed.substring(firstNewline + 1);
            }
            // Remove closing fence
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.length() - 3).strip();
            }
        }
        return trimmed;
    }
}
