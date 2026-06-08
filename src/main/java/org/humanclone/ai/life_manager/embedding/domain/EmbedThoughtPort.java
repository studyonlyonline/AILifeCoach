package org.humanclone.ai.life_manager.embedding.domain;

import org.humanclone.ai.life_manager.thought.domain.Thought;

/**
 * Inbound port — what the embedding domain offers.
 *
 * <p>Generates an embedding vector for the given thought and persists the
 * resulting {@link ThoughtEmbedding} into the configured vector store. The
 * scheduler (inbound adapter) calls this port once per thought, in id-ascending
 * order, after fetching a batch of thoughts to embed.
 *
 * <p>May throw {@code ThoughtEmbeddingException} on any embedding-model or
 * vector-store failure. Implementations are expected to preserve the underlying
 * cause when wrapping infrastructure errors so callers can stop the current
 * tick without advancing the embedding cursor past the failing thought.
 */
public interface EmbedThoughtPort {

    void embedAndPersist(Thought thought);
}
