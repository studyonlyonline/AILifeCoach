package org.humanclone.ai.life_manager.summary.domain;

import java.util.List;

import org.humanclone.ai.life_manager.thought.domain.Thought;

/**
 * Inbound port — what the summary domain offers.
 * The LifeManager orchestrator uses this to summarize thoughts.
 */
public interface SummarizeThoughtsPort {

    ThoughtSummary summarize(List<Thought> thoughts);
}
