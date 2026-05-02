package org.humanclone.ai.life_manager.thought.domain;

import java.time.LocalDateTime;

/**
 * Pure domain object representing a captured thought.
 * No framework annotations — this belongs to the domain layer.
 */
public class Thought {

    private Long id;
    private String content;
    private LocalDateTime createdAt;

    public Thought() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
