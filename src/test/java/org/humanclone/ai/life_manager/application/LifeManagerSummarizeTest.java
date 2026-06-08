package org.humanclone.ai.life_manager.application;

import java.time.LocalDateTime;
import java.util.List;

import org.humanclone.ai.life_manager.summary.domain.CategoryGroup;
import org.humanclone.ai.life_manager.summary.domain.SummarizeThoughtsPort;
import org.humanclone.ai.life_manager.summary.domain.ThoughtSummary;
import org.humanclone.ai.life_manager.summary.domain.TimePeriod;
import org.humanclone.ai.life_manager.thought.domain.SaveThoughtPort;
import org.humanclone.ai.life_manager.thought.domain.Thought;
import org.humanclone.ai.life_manager.thought.domain.ThoughtPersistencePort;
import org.humanclone.ai.life_manager.transcription.domain.TranscribeAudioPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for LifeManager.summarizeThoughts().
 * Validates Requirements 3.1, 3.2, 3.3.
 */
class LifeManagerSummarizeTest {

    private StubThoughtPersistencePort persistencePort;
    private StubSummarizeThoughtsPort summarizePort;
    private LifeManager lifeManager;

    @BeforeEach
    void setUp() {
        persistencePort = new StubThoughtPersistencePort();
        summarizePort = new StubSummarizeThoughtsPort();
        lifeManager = new LifeManager(
                new NoOpTranscribeAudioPort(),
                new NoOpSaveThoughtPort(),
                summarizePort,
                persistencePort
        );
    }

    @Test
    void summarizeThoughts_emptyList_returnsEmptySummaryWithMessage() {
        persistencePort.setThoughts(List.of());
        TimePeriod period = TimePeriod.today();

        ThoughtSummary result = lifeManager.summarizeThoughts(period);

        assertTrue(result.getCategories().isEmpty());
        assertEquals("No thoughts found for the requested time period.", result.getMessage());
        assertFalse(summarizePort.wasCalled(), "Should not delegate to SummarizeThoughtsPort when no thoughts found");
    }

    @Test
    void summarizeThoughts_withThoughts_delegatesToSummarizePort() {
        Thought thought = new Thought();
        thought.setContent("Test thought");
        thought.setCreatedAt(LocalDateTime.now());
        persistencePort.setThoughts(List.of(thought));

        ThoughtSummary expectedSummary = new ThoughtSummary(
                List.of(new CategoryGroup("Test", List.of("Test point"))),
                null
        );
        summarizePort.setResult(expectedSummary);

        TimePeriod period = TimePeriod.today();
        ThoughtSummary result = lifeManager.summarizeThoughts(period);

        assertTrue(summarizePort.wasCalled(), "Should delegate to SummarizeThoughtsPort");
        assertEquals(expectedSummary, result);
        assertEquals(1, summarizePort.getReceivedThoughts().size());
        assertEquals("Test thought", summarizePort.getReceivedThoughts().get(0).getContent());
    }

    @Test
    void summarizeThoughts_usesTimePeriodBoundaries() {
        persistencePort.setThoughts(List.of());
        TimePeriod period = TimePeriod.today();

        lifeManager.summarizeThoughts(period);

        assertEquals(period.getStart(), persistencePort.getLastStart());
        assertEquals(period.getEnd(), persistencePort.getLastEnd());
    }

    // --- Stubs ---

    private static class StubThoughtPersistencePort implements ThoughtPersistencePort {
        private List<Thought> thoughts = List.of();
        private LocalDateTime lastStart;
        private LocalDateTime lastEnd;

        void setThoughts(List<Thought> thoughts) { this.thoughts = thoughts; }
        LocalDateTime getLastStart() { return lastStart; }
        LocalDateTime getLastEnd() { return lastEnd; }

        @Override
        public Thought save(Thought thought) { return thought; }

        @Override
        public List<Thought> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end) {
            this.lastStart = start;
            this.lastEnd = end;
            return thoughts;
        }

        @Override
        public List<Thought> findThoughtsAfter(long cursor, int batchSize) {
            return List.of();
        }
    }

    private static class StubSummarizeThoughtsPort implements SummarizeThoughtsPort {
        private boolean called = false;
        private List<Thought> receivedThoughts;
        private ThoughtSummary result;

        void setResult(ThoughtSummary result) { this.result = result; }
        boolean wasCalled() { return called; }
        List<Thought> getReceivedThoughts() { return receivedThoughts; }

        @Override
        public ThoughtSummary summarize(List<Thought> thoughts) {
            this.called = true;
            this.receivedThoughts = thoughts;
            return result;
        }
    }

    private static class NoOpTranscribeAudioPort implements TranscribeAudioPort {
        @Override
        public String transcribe(org.springframework.core.io.Resource audioResource) {
            return "";
        }
    }

    private static class NoOpSaveThoughtPort implements SaveThoughtPort {
        @Override
        public Thought save(String content) {
            return new Thought();
        }

        @Override
        public Thought save(String content, java.time.LocalDateTime createdAt) {
            return new Thought();
        }
    }
}
