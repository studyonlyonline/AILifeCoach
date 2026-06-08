package org.humanclone.ai.life_manager.thought.domain;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Outbound port — what the thought domain needs from persistence infrastructure.
 * Implemented by the ThoughtRepositoryAdapter in the adapter layer.
 */
public interface ThoughtPersistencePort {

    Thought save(Thought thought);

    List<Thought> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    /**
     * Returns up to {@code batchSize} thoughts whose id is strictly greater than
     * {@code cursor}, ordered by id ascending. Returns an empty list when no
     * thoughts satisfy the predicate.
     *
     * @param cursor    the exclusive lower bound on thought id; only thoughts with
     *                  {@code id > cursor} are returned
     * @param batchSize the maximum number of thoughts to return
     * @return up to {@code batchSize} thoughts with id strictly greater than
     *         {@code cursor}, ordered by id ascending; an empty list when no
     *         thoughts satisfy the predicate
     */
    List<Thought> findThoughtsAfter(long cursor, int batchSize);
}
