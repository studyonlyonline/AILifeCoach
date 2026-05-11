package org.humanclone.ai.life_manager.config.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for AppConfigEntity.
 * Provides standard CRUD operations for the app_config key-value table.
 */
public interface AppConfigJpaRepository extends JpaRepository<AppConfigEntity, String> {
}
