package org.humanclone.ai.life_manager.summary.domain;

/**
 * Outbound port — what the summary domain needs from external systems.
 * The domain service uses this to communicate with an LLM provider.
 */
public interface SummarizationPort {

    String chat(String prompt);
}
