package org.humanclone.ai.life_manager.thought.domain;

/**
 * Inbound port — what the thought domain offers.
 * The LifeManager orchestrator uses this to persist thoughts.
 */
public interface SaveThoughtPort {

    Thought save(String content);
}
