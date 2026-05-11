package org.humanclone.ai.life_manager.telegram.domain;

import java.time.LocalDateTime;

/**
 * Pure domain object representing a single update from the Telegram Bot API.
 * Immutable — all fields are set via the constructor.
 */
public class TelegramUpdate {

    private final long updateId;
    private final MessageType messageType;
    private final String textContent;
    private final String fileId;
    private final LocalDateTime messageTimestamp;

    public enum MessageType { TEXT, VOICE, AUDIO, UNSUPPORTED }

    public TelegramUpdate(long updateId, MessageType messageType, String textContent,
                          String fileId, LocalDateTime messageTimestamp) {
        this.updateId = updateId;
        this.messageType = messageType;
        this.textContent = textContent;
        this.fileId = fileId;
        this.messageTimestamp = messageTimestamp;
    }

    public long getUpdateId() {
        return updateId;
    }

    public MessageType getMessageType() {
        return messageType;
    }

    public String getTextContent() {
        return textContent;
    }

    public String getFileId() {
        return fileId;
    }

    public LocalDateTime getMessageTimestamp() {
        return messageTimestamp;
    }
}
