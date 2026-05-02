package org.humanclone.ai.life_manager.thought.adapter.out;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for ThoughtEntity.
 * Provides standard CRUD operations plus a date-range query ordered by createdAt ascending.
 */
public interface ThoughtJpaRepository extends JpaRepository<ThoughtEntity, Long> {

    List<ThoughtEntity> findByCreatedAtBetweenOrderByCreatedAtAsc(
        LocalDateTime start, LocalDateTime end);
}
