package org.humanclone.ai.life_manager.embedding.domain;

import java.util.List;

/**
 * Outbound port that produces an embedding vector for a piece of text.
 *
 * <p>Implementations are responsible for calling the underlying embedding
 * model (for example, an Ollama-hosted model) and returning the resulting
 * vector to the embedding domain.
 */
public interface EmbeddingModelPort {

    /**
     * Produces an embedding vector for the given non-empty text.
     *
     * @param text the input text to embed; expected to be non-null and non-empty
     * @return the embedding vector produced by the underlying model
     * @throws ThoughtEmbeddingException if embedding generation fails
     */
    List<Float> embed(String text);
}
