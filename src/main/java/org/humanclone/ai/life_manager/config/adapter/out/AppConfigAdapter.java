package org.humanclone.ai.life_manager.config.adapter.out;

import java.util.Optional;

import org.humanclone.ai.life_manager.config.domain.AppConfigPort;
import org.springframework.stereotype.Component;

/**
 * Outbound adapter that implements AppConfigPort using Spring Data JPA.
 * Reads and writes key-value configuration entries in the app_config table.
 */
@Component
public class AppConfigAdapter implements AppConfigPort {

    private final AppConfigJpaRepository repository;

    public AppConfigAdapter(AppConfigJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<String> getValue(String key) {
        return repository.findById(key).map(AppConfigEntity::getConfigValue);
    }

    @Override
    public void setValue(String key, String value) {
        AppConfigEntity entity = new AppConfigEntity();
        entity.setConfigKey(key);
        entity.setConfigValue(value);
        repository.save(entity);
    }
}
