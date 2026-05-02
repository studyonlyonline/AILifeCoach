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
}
