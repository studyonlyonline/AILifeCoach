package org.humanclone.ai.life_manager.summary.domain;

import net.jqwik.api.*;

import org.humanclone.ai.life_manager.thought.domain.Thought;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Property-based tests for {@link SummarizationService}.
 *
 * Feature: thought-summarization
 */
class SummarizationServicePropertyTest {

    /**
     * Property 4: Prompt contains all thought contents
     *
     * For any non-empty list of Thought objects with arbitrary content strings,
     * the prompt constructed by SummarizationService SHALL contain every thought's
     * content string as a substring.
     *
     * **Validates: Requirements 4.1**
     */
    @Property(tries = 200)
    @Tag("Feature: thought-summarization, Property 4: Prompt contains all thought contents")
    void promptContainsAllThoughtContents(
            @ForAll("nonEmptyThoughtLists") List<Thought> thoughts) {

        // Use a no-op port since we only need to test prompt construction
        SummarizationPort noOpPort = prompt -> "{\"categories\":[]}";
        SummarizationService service = new SummarizationService(noOpPort);

        String prompt = service.buildPrompt(thoughts);

        for (Thought thought : thoughts) {
            assertTrue(prompt.contains(thought.getContent()),
                    "Prompt should contain thought content: '" + thought.getContent()
                            + "' but prompt was: " + prompt);
        }
    }

    // --- Generators ---

    @Provide
    Arbitrary<List<Thought>> nonEmptyThoughtLists() {
        Arbitrary<Thought> thoughtArbitrary = Arbitraries.strings()
                .ofMinLength(1)
                .ofMaxLength(200)
                .map(content -> {
                    Thought thought = new Thought();
                    thought.setId((long) (Math.random() * 10000));
                    thought.setContent(content);
                    thought.setCreatedAt(LocalDateTime.now());
                    return thought;
                });

        return thoughtArbitrary.list().ofMinSize(1).ofMaxSize(20);
    }
}
