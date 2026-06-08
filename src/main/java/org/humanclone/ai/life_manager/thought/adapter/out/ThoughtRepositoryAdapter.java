package org.humanclone.ai.life_manager.thought.adapter.out;

import java.time.LocalDateTime;
import java.util.List;

import org.humanclone.ai.life_manager.thought.domain.Thought;
import org.humanclone.ai.life_manager.thought.domain.ThoughtPersistencePort;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

/**
 * Outbound adapter that implements ThoughtPersistencePort using Spring Data JPA.
 * Converts between the Thought domain model and the ThoughtEntity JPA entity.
 */
@Component
public class ThoughtRepositoryAdapter implements ThoughtPersistencePort {

    private final ThoughtJpaRepository jpaRepository;

    public ThoughtRepositoryAdapter(ThoughtJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Thought save(Thought thought) {
        ThoughtEntity entity = toEntity(thought);
        ThoughtEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Thought> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end) {
        return jpaRepository.findByCreatedAtBetweenOrderByCreatedAtAsc(start, end)
            .stream()
            .map(this::toDomain)
            .toList();
    }

    @Override
    public List<Thought> findThoughtsAfter(long cursor, int batchSize) {
        return jpaRepository
            .findByIdGreaterThanOrderByIdAsc(cursor, PageRequest.of(0, batchSize))
            .stream()
            .map(this::toDomain)
            .toList();
    }

    private ThoughtEntity toEntity(Thought thought) {
        ThoughtEntity entity = new ThoughtEntity();
        entity.setId(thought.getId());
        entity.setContent(thought.getContent());
        entity.setCreatedAt(thought.getCreatedAt());
        return entity;
    }

    private Thought toDomain(ThoughtEntity entity) {
        Thought thought = new Thought();
        thought.setId(entity.getId());
        thought.setContent(entity.getContent());
        thought.setCreatedAt(entity.getCreatedAt());
        return thought;
    }
}
