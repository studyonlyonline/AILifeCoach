package org.humanclone.ai.life_manager.embedding.adapter.out;

import java.util.Locale;
import java.util.Objects;

/**
 * Outbound adapter that will persist
 * {@link org.humanclone.ai.life_manager.embedding.domain.ThoughtEmbedding} records into a
 * per-model ChromaDB collection.
 *
 * <p>This skeleton currently exposes only the static {@link #sanitize(String)} helper used
 * to derive the per-model collection name. Subsequent tasks (8.2 through 8.5) will add the
 * {@code @Component} wiring, fields, the constructor that injects the Spring AI Chroma
 * client and the {@code chroma.collection-prefix} / {@code spring.ai.ollama.embedding.options.model}
 * properties, and the {@code VectorStorePort} implementation.
 */
public class ChromaVectorStoreAdapter {

    /**
     * Sanitizes an Ollama embedding model identifier into a string safe to use as the
     * suffix of a ChromaDB collection name.
     *
     * <p>The transformation, in order:
     * <ol>
     *   <li>If the input is blank or empty, return the literal {@code "unknown"}
     *       (this guard runs against the raw input so that all-whitespace strings
     *       collapse to the sentinel rather than to a meaningless string of dashes).</li>
     *   <li>Replace every {@code ':'} with {@code '-'}.</li>
     *   <li>Lowercase using {@link Locale#ROOT} and replace every character outside the
     *       set {@code [a-z0-9._-]} with {@code '-'}.</li>
     *   <li>If the resulting string is somehow still blank, return the literal
     *       {@code "unknown"} (defensive belt-and-braces).</li>
     * </ol>
     *
     * @param model the embedding model identifier (e.g. {@code "mxbai-embed-large:latest"});
     *              must not be {@code null}
     * @return a non-empty string matching {@code ^[a-z0-9._-]+$}
     * @throws NullPointerException if {@code model} is {@code null}
     */
    static String sanitize(String model) {
        Objects.requireNonNull(model, "model must not be null");
        if (model.isBlank()) {
            return "unknown";
        }
        String colonReplaced = model.replace(':', '-');
        String sanitized = colonReplaced.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9._-]", "-");
        return sanitized.isBlank() ? "unknown" : sanitized;
    }
}
