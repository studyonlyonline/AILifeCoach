package org.humanclone.ai.life_manager.config.domain;

import java.util.Optional;

/**
 * Outbound port for reading and writing application-level key-value configuration entries.
 */
public interface AppConfigPort {

    Optional<String> getValue(String key);

    void setValue(String key, String value);
}
