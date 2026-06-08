package org.humanclone.ai.life_manager.embedding.domain;

public class ThoughtEmbeddingException extends RuntimeException {

    public ThoughtEmbeddingException(String message, Throwable cause) {
        super(message, cause);
    }

    public ThoughtEmbeddingException(String message) {
        super(message);
    }
}
