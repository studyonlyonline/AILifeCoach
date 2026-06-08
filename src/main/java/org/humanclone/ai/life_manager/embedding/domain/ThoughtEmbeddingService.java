package org.humanclone.ai.life_manager.embedding.domain;

import java.util.List;

import org.humanclone.ai.life_manager.thought.domain.Thought;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Domain service that orchestrates per-thought embedding.
 *
 * <p>For a given {@link Thought}, this service generates an embedding vector via
 * {@link EmbeddingModelPort}, builds a {@link ThoughtEmbedding}, and persists it
 * via {@link VectorStorePort}. It is the only domain-layer collaborator the
 * embedding scheduler interacts with for embedding work, and it is intentionally
 * narrow: it depends on exactly two outbound ports and nothing else.</p>
 *
 * <p>Failure handling follows the stop-on-first-error contract of the embedding
 * pipeline. Any infrastructure error from {@link EmbeddingModelPort#embed(String)}
 * or {@link VectorStorePort#persist(ThoughtEmbedding)} is wrapped in a
 * {@link ThoughtEmbeddingException} (preserving the original cause) and logged at
 * ERROR level so the scheduler can stop the current tick without advancing the
 * cursor past the failing thought.</p>
 */
@Service
public class ThoughtEmbeddingService implements EmbedThoughtPort {

    private static final Logger logger = LoggerFactory.getLogger(ThoughtEmbeddingService.class);

    private final EmbeddingModelPort embeddingModelPort;
    private final VectorStorePort vectorStorePort;

    public ThoughtEmbeddingService(EmbeddingModelPort embeddingModelPort,
                                   VectorStorePort vectorStorePort) {
        this.embeddingModelPort = embeddingModelPort;
        this.vectorStorePort = vectorStorePort;
    }

    @Override
    public void embedAndPersist(Thought thought) {
        Long thoughtId = thought.getId();
        String content = thought.getContent();

        if (content == null || content.isBlank()) {
            // Per Requirement 6.5: skip the thought, but treat it as successfully
            // processed so the scheduler advances the cursor past it on this tick.
            logger.warn("Skipping embedding for thought id={}: content is null or blank", thoughtId);
            return;
        }

        List<Float> vector;
        try {
            vector = embeddingModelPort.embed(content);
        } catch (ThoughtEmbeddingException e) {
            // The model adapter already wrapped its infrastructure failure; do
            // not double-wrap. Still log at ERROR with the failing thought id so
            // operators can correlate the failure to a specific thought.
            logger.error("Embedding generation failed for thought id={}: {}",
                    thoughtId, e.getMessage(), e);
            throw e;
        } catch (RuntimeException e) {
            // Per Requirement 12.1: wrap any other exception thrown by the
            // embedding model in ThoughtEmbeddingException, preserving the cause.
            logger.error("Embedding generation failed for thought id={}: {}",
                    thoughtId, e.getMessage(), e);
            throw new ThoughtEmbeddingException(
                    "Failed to generate embedding for thought id=" + thoughtId, e);
        }

        ThoughtEmbedding embedding = new ThoughtEmbedding(
                thoughtId,
                content,
                thought.getCreatedAt(),
                vector);

        try {
            vectorStorePort.persist(embedding);
        } catch (ThoughtEmbeddingException e) {
            // Vector store adapter already wrapped its infrastructure failure;
            // do not double-wrap. Log at ERROR before propagating.
            logger.error("Vector store persist failed for thought id={}: {}",
                    thoughtId, e.getMessage(), e);
            throw e;
        } catch (RuntimeException e) {
            // Per Requirement 12.2: wrap any other exception thrown by the
            // vector store in ThoughtEmbeddingException, preserving the cause.
            logger.error("Vector store persist failed for thought id={}: {}",
                    thoughtId, e.getMessage(), e);
            throw new ThoughtEmbeddingException(
                    "Failed to persist embedding for thought id=" + thoughtId, e);
        }

        // Per Requirement 15.3: INFO log the success with thought id and vector length.
        logger.info("Embedded and persisted thought id={} (vector length={})",
                thoughtId, vector.size());
    }
}
