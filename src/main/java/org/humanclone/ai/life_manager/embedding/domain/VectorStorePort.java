package org.humanclone.ai.life_manager.embedding.domain;

import java.util.Optional;

/**
 * Outbound port that persists and retrieves {@link ThoughtEmbedding} records
 * in a vector store.
 *
 * <p>Implementations target a single collection that is dedicated to the
 * currently-configured embedding model. The collection name encodes the
 * embedding model identity, so vectors of different dimensionalities never
 * mix and a record can always be traced back to the model that produced it.
 *
 * <p>All operations are confined to the current-model collection; this port
 * never reads from or writes to collections belonging to historical
 * embedding models.
 */
public interface VectorStorePort {

    /**
     * Persists the given embedding into the current-model collection,
     * upserting by the {@code thought_id} metadata field.
     *
     * <p>Before inserting the new record, every existing record in the
     * current-model collection whose {@code thought_id} metadata equals
     * {@link ThoughtEmbedding#getThoughtId() embedding.thoughtId} is removed.
     * The result is exactly one record per {@code thoughtId} per collection,
     * so cursor resets, partial retries, and operator-driven re-embeds are
     * idempotent.
     *
     * @param embedding the embedding to persist; must not be {@code null}
     * @throws ThoughtEmbeddingException on any vector-store failure (the
     *         pre-insert delete step, the insert step, or any underlying
     *         connectivity error)
     */
    void persist(ThoughtEmbedding embedding);

    /**
     * Looks up a {@link ThoughtEmbedding} in the current-model collection by
     * thought id.
     *
     * <p>Returns {@link Optional#empty()} when no record with a matching
     * {@code thought_id} metadata field exists in the current-model
     * collection — that is, when the thought has not yet been embedded under
     * the current embedding model. Infrastructure errors are surfaced as
     * {@link ThoughtEmbeddingException} so that callers can distinguish a
     * genuine "not yet embedded" result from a connectivity or storage
     * failure.
     *
     * @param thoughtId the SQLite thought identifier to look up; must not be
     *                  {@code null}
     * @return an {@link Optional} containing the matching {@link ThoughtEmbedding}
     *         when one exists in the current-model collection, otherwise
     *         {@link Optional#empty()}
     * @throws ThoughtEmbeddingException on any vector-store failure
     */
    Optional<ThoughtEmbedding> findByThoughtId(Long thoughtId);
}
