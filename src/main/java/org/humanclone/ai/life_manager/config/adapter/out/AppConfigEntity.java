package org.humanclone.ai.life_manager.config.adapter.out;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA entity mapping to the "app_config" key-value configuration table.
 * Resides in the outbound adapter layer — the domain layer has no knowledge of this class.
 */
@Entity
@Table(name = "app_config")
public class AppConfigEntity {

    @Id
    @Column(name = "config_key")
    private String configKey;

    @Column(name = "config_value", columnDefinition = "TEXT")
    private String configValue;

    public AppConfigEntity() {
    }

    public String getConfigKey() {
        return configKey;
    }

    public void setConfigKey(String configKey) {
        this.configKey = configKey;
    }

    public String getConfigValue() {
        return configValue;
    }

    public void setConfigValue(String configValue) {
        this.configValue = configValue;
    }
}
