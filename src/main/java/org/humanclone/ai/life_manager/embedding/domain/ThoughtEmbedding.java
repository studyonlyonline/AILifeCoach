package org.humanclone.ai.life_manager.embedding.domain;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Pure domain object representing a single thought's embedding record.
 *
 * <p>Carries the SQLite thought identifier, the raw thought text, the {@code createdAt}
 * timestamp, and the embedding vector produced by the configured Ollama model. The
 * embedding model itself is intentionally not stored on this object — the per-model
 * ChromaDB collection name encodes that information.</p>
 *
 * <p>This class belongs to the domain layer and carries no framework annotations.</p>
 */
public final class ThoughtEmbedding {

    private final Long thoughtId;
    private final String content;
    private final LocalDateTime createdAt;
    private final List<Float> vector;

    public ThoughtEmbedding(Long thoughtId,
                            String content,
                            LocalDateTime createdAt,
                            List<Float> vector) {
        this.thoughtId = thoughtId;
        this.content = content;
        this.createdAt = createdAt;
        // Defensive copy: List.copyOf returns an unmodifiable snapshot, isolating the
        // domain object from later mutations of the caller's list.
        this.vector = List.copyOf(vector);
    }

    public Long getThoughtId() {
        return thoughtId;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<Float> getVector() {
        return vector;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Vector equality is strict and element-wise: {@link List#equals(Object)} compares
     * elements pairwise using {@link Float#equals(Object)}, which is bit-for-bit exact.
     * Two {@code ThoughtEmbedding}s are equal only when all four fields match.</p>
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ThoughtEmbedding other)) {
            return false;
        }
        return Objects.equals(thoughtId, other.thoughtId)
                && Objects.equals(content, other.content)
                && Objects.equals(createdAt, other.createdAt)
                && Objects.equals(vector, other.vector);
    }

    @Override
    public int hashCode() {
        return Objects.hash(thoughtId, content, createdAt, vector);
    }

    /**
     * Returns a debug-friendly string that omits the per-dimension vector contents to
     * keep logs readable. Only the vector's length is reported.
     */
    @Override
    public String toString() {
        return "ThoughtEmbedding{"
                + "thoughtId=" + thoughtId
                + ", content='" + content + '\''
                + ", createdAt=" + createdAt
                + ", vectorSize=" + (vector == null ? 0 : vector.size())
                + '}';
    }
}
