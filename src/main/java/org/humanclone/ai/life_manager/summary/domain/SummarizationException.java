package org.humanclone.ai.life_manager.summary.domain;

public class SummarizationException extends RuntimeException {

    public SummarizationException(String message, Throwable cause) {
        super(message, cause);
    }

    public SummarizationException(String message) {
        super(message);
    }
}
