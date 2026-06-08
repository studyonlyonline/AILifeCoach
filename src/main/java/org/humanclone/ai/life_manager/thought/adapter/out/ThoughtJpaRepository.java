package org.humanclone.ai.life_manager.thought.adapter.out;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for ThoughtEntity.
 * Provides standard CRUD operations plus queries supporting time-range and
 * cursor-based traversal.
 */
public interface ThoughtJpaRepository extends JpaRepository<ThoughtEntity, Long> {

    List<ThoughtEntity> findByCreatedAtBetweenOrderByCreatedAtAsc(
        LocalDateTime start, LocalDateTime end);

    /**
     * Returns thought entities whose id is strictly greater than the given id,
     * ordered by id ascending. The {@link Pageable} is used purely to bound the
     * result size (the caller passes {@code PageRequest.of(0, batchSize)}).
     */
    List<ThoughtEntity> findByIdGreaterThanOrderByIdAsc(Long id, Pageable pageable);
}
