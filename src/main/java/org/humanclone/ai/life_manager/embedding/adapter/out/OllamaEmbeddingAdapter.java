package org.humanclone.ai.life_manager.embedding.adapter.out;

import java.util.ArrayList;
import java.util.List;

import org.humanclone.ai.life_manager.embedding.domain.EmbeddingModelPort;
import org.humanclone.ai.life_manager.embedding.domain.ThoughtEmbeddingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Component;

/**
 * Outbound adapter that produces embeddings via Spring AI's auto-configured
 * Ollama {@link EmbeddingModel} bean.
 *
 * <p>The model name and Ollama base URL are not read by this adapter; Spring AI
 * auto-configuration (driven by {@code spring.ai.ollama.base-url} and
 * {@code spring.ai.ollama.embedding.options.model}) handles both.
 */
@Component
public class OllamaEmbeddingAdapter implements EmbeddingModelPort {

    private static final Logger logger = LoggerFactory.getLogger(OllamaEmbeddingAdapter.class);

    private final EmbeddingModel embeddingModel;

    public OllamaEmbeddingAdapter(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @Override
    public List<Float> embed(String text) {
        try {
            float[] vector = embeddingModel.embed(text);
            List<Float> boxed = new ArrayList<>(vector.length);
            for (float value : vector) {
                boxed.add(value);
            }
            return List.copyOf(boxed);
        } catch (RuntimeException cause) {
            logger.error("Embedding generation failed: {}", cause.getMessage(), cause);
            throw new ThoughtEmbeddingException("Failed to generate embedding", cause);
        }
    }
}
