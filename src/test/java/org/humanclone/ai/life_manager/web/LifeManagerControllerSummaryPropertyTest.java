package org.humanclone.ai.life_manager.web;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;
import net.jqwik.api.lifecycle.BeforeProperty;

import org.humanclone.ai.life_manager.application.LifeManager;
import org.humanclone.ai.life_manager.summary.domain.SummarizeThoughtsPort;
import org.humanclone.ai.life_manager.summary.domain.ThoughtSummary;
import org.humanclone.ai.life_manager.summary.domain.TimePeriod;
import org.humanclone.ai.life_manager.thought.domain.SaveThoughtPort;
import org.humanclone.ai.life_manager.thought.domain.Thought;
import org.humanclone.ai.life_manager.thought.domain.ThoughtPersistencePort;
import org.humanclone.ai.life_manager.transcription.domain.TranscribeAudioPort;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Property-based tests for the GET /api/thoughts/summary endpoint
 * in LifeManagerController.
 *
 * Uses jqwik to verify input validation properties hold across
 * a wide range of generated inputs.
 */
class LifeManagerControllerSummaryPropertyTest {

    private static final Set<String> VALID_PERIODS = Set.of("today", "this_week", "this_month");

    private LifeManagerController controller;

    @BeforeProperty
    void setUp() {
        LifeManager lifeManager = new LifeManager(
                new NoOpTranscribeAudioPort(),
                new NoOpSaveThoughtPort(),
                new StubSummarizeThoughtsPort(),
                new StubThoughtPersistencePort()
        );
        controller = new LifeManagerController(lifeManager);
    }

    /**
     * **Validates: Requirements 1.4**
     *
     * Property 1: Invalid period strings are rejected (400)
     *
     * For any string that is not one of the recognized period values
     * ("today", "this_week", "this_month"), the endpoint SHALL return
     * an HTTP 400 response.
     */
    @Property(tries = 200)
    void invalidPeriodStringsAreRejectedWith400(
            @ForAll("invalidPeriodStrings") String period) {

        ResponseEntity<?> response = controller.getThoughtSummary(period, null, null);

        assertEquals(400, response.getStatusCode().value(),
                "Invalid period '" + period + "' should be rejected with 400");
    }

    @Provide
    Arbitrary<String> invalidPeriodStrings() {
        return Arbitraries.strings()
                .ofMinLength(0)
                .ofMaxLength(50)
                .filter(s -> !VALID_PERIODS.contains(s));
    }

    /**
     * **Validates: Requirements 2.1, 2.2**
     *
     * Property 2: Custom date range invariants (start after end → 400)
     *
     * For any pair of LocalDate values where start is strictly after end,
     * the endpoint SHALL return an HTTP 400 response.
     */
    @Property(tries = 200)
    void customDateRangeStartAfterEndReturns400(
            @ForAll("startAfterEndDatePairs") String[] datePair) {

        String start = datePair[0];
        String end = datePair[1];

        ResponseEntity<?> response = controller.getThoughtSummary(null, start, end);

        assertEquals(400, response.getStatusCode().value(),
                "start=" + start + " after end=" + end + " should be rejected with 400");
    }

    @Provide
    Arbitrary<String[]> startAfterEndDatePairs() {
        return Arbitraries.integers().between(2000, 2100)
                .flatMap(year -> Arbitraries.integers().between(1, 12)
                        .flatMap(month -> Arbitraries.integers().between(1, 28)
                                .flatMap(day -> Arbitraries.integers().between(1, 365)
                                        .map(offset -> {
                                            LocalDate endDate = LocalDate.of(year, month, day);
                                            LocalDate startDate = endDate.plusDays(offset);
                                            return new String[]{startDate.toString(), endDate.toString()};
                                        }))));
    }

    /**
     * **Validates: Requirements 2.3**
     *
     * Property 3: Invalid date format strings are rejected (400)
     *
     * For any string that is not a valid ISO-8601 date (yyyy-MM-dd),
     * attempting to use it as a date parameter SHALL result in a 400
     * error response.
     */
    @Property(tries = 200)
    void invalidDateFormatStringsAreRejectedWith400(
            @ForAll("invalidDateStrings") String invalidDate) {

        // Test with invalid start date (valid end date)
        ResponseEntity<?> responseInvalidStart = controller.getThoughtSummary(
                null, invalidDate, "2025-01-15");
        assertEquals(400, responseInvalidStart.getStatusCode().value(),
                "Invalid start date '" + invalidDate + "' should be rejected with 400");

        // Test with invalid end date (valid start date)
        ResponseEntity<?> responseInvalidEnd = controller.getThoughtSummary(
                null, "2025-01-01", invalidDate);
        assertEquals(400, responseInvalidEnd.getStatusCode().value(),
                "Invalid end date '" + invalidDate + "' should be rejected with 400");
    }

    @Provide
    Arbitrary<String> invalidDateStrings() {
        Arbitrary<String> randomStrings = Arbitraries.strings()
                .ofMinLength(1)
                .ofMaxLength(30)
                .filter(s -> !isValidIsoDate(s));

        Arbitrary<String> malformedDates = Arbitraries.of(
                "2025/01/15",
                "01-15-2025",
                "15-01-2025",
                "2025-13-01",
                "2025-01-32",
                "2025-00-15",
                "2025-1-5",
                "not-a-date",
                "2025",
                "2025-01",
                "20250115"
        );

        return Arbitraries.oneOf(randomStrings, malformedDates);
    }

    private static boolean isValidIsoDate(String s) {
        try {
            LocalDate.parse(s);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // --- Stubs ---

    private static class NoOpTranscribeAudioPort implements TranscribeAudioPort {
        @Override
        public String transcribe(Resource audioResource) {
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

    private static class StubSummarizeThoughtsPort implements SummarizeThoughtsPort {
        @Override
        public ThoughtSummary summarize(List<Thought> thoughts) {
            return new ThoughtSummary(List.of(), null);
        }
    }

    private static class StubThoughtPersistencePort implements ThoughtPersistencePort {
        @Override
        public Thought save(Thought thought) {
            return thought;
        }

        @Override
        public List<Thought> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end) {
            return List.of();
        }

        @Override
        public List<Thought> findThoughtsAfter(long cursor, int batchSize) {
            return List.of();
        }
    }
}
