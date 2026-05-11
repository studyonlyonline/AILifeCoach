package org.humanclone.ai.life_manager.summary.domain;

import org.humanclone.ai.life_manager.thought.domain.Thought;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link SummarizationService}.
 */
class SummarizationServiceTest {

    private SummarizationService service;
    private String lastPrompt;

    @BeforeEach
    void setUp() {
        // Simple stub that captures the prompt and returns valid JSON
        SummarizationPort stubPort = prompt -> {
            lastPrompt = prompt;
            return "{\"categories\":[{\"category\":\"General\",\"points\":[\"Point 1\"]}]}";
        };
        service = new SummarizationService(stubPort);
    }

    @Test
    void summarize_validThoughts_returnsThoughtSummary() {
        List<Thought> thoughts = List.of(
                createThought(1L, "Need to finish the report"),
                createThought(2L, "Call mom tomorrow")
        );

        ThoughtSummary result = service.summarize(thoughts);

        assertNotNull(result);
        assertEquals(1, result.getCategories().size());
        assertEquals("General", result.getCategories().get(0).getCategory());
    }

    @Test
    void summarize_promptContainsAllThoughtContents() {
        List<Thought> thoughts = List.of(
                createThought(1L, "First thought content"),
                createThought(2L, "Second thought content"),
                createThought(3L, "Third thought content")
        );

        service.summarize(thoughts);

        assertNotNull(lastPrompt);
        assertTrue(lastPrompt.contains("First thought content"));
        assertTrue(lastPrompt.contains("Second thought content"));
        assertTrue(lastPrompt.contains("Third thought content"));
    }

    @Test
    void summarize_promptNumbersThoughtsSequentially() {
        List<Thought> thoughts = List.of(
                createThought(1L, "Alpha"),
                createThought(2L, "Beta"),
                createThought(3L, "Gamma")
        );

        service.summarize(thoughts);

        assertTrue(lastPrompt.contains("1. Alpha"));
        assertTrue(lastPrompt.contains("2. Beta"));
        assertTrue(lastPrompt.contains("3. Gamma"));
    }

    @Test
    void summarize_promptContainsInstructionStructure() {
        List<Thought> thoughts = List.of(createThought(1L, "Some thought"));

        service.summarize(thoughts);

        assertTrue(lastPrompt.contains("You are a thought organizer"));
        assertTrue(lastPrompt.contains("Thoughts:"));
        assertTrue(lastPrompt.contains("Respond ONLY with valid JSON"));
        assertTrue(lastPrompt.contains("\"categories\""));
        assertTrue(lastPrompt.contains("Rules:"));
    }

    @Test
    void summarize_invalidJsonResponse_throwsSummarizationException() {
        SummarizationPort badPort = prompt -> "not valid json";
        SummarizationService badService = new SummarizationService(badPort);

        List<Thought> thoughts = List.of(createThought(1L, "A thought"));

        assertThrows(SummarizationException.class, () -> badService.summarize(thoughts));
    }

    @Test
    void summarize_singleThought_works() {
        List<Thought> thoughts = List.of(createThought(1L, "Only thought"));

        ThoughtSummary result = service.summarize(thoughts);

        assertNotNull(result);
        assertTrue(lastPrompt.contains("1. Only thought"));
    }

    @Test
    void buildPrompt_containsJsonFormatExample() {
        List<Thought> thoughts = List.of(createThought(1L, "Test"));

        String prompt = service.buildPrompt(thoughts);

        assertTrue(prompt.contains("\"category\": \"Category Name\""));
        assertTrue(prompt.contains("\"points\": [\"Summarized point 1\", \"Summarized point 2\"]"));
    }

    private Thought createThought(Long id, String content) {
        Thought thought = new Thought();
        thought.setId(id);
        thought.setContent(content);
        thought.setCreatedAt(LocalDateTime.now());
        return thought;
    }
}
