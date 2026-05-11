package org.humanclone.ai.life_manager.telegram.domain;

/**
 * Domain-specific runtime exception for Telegram-related failures
 * (API errors, download failures, ingestion issues).
 */
public class TelegramIngestionException extends RuntimeException {

    public TelegramIngestionException(String message) {
        super(message);
    }

    public TelegramIngestionException(String message, Throwable cause) {
        super(message, cause);
    }
}
