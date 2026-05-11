package org.humanclone.ai.life_manager.telegram.domain;

import java.util.List;

import org.humanclone.ai.life_manager.thought.domain.SaveThoughtPort;
import org.humanclone.ai.life_manager.transcription.domain.TranscribeAudioPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

/**
 * Domain service that processes a list of Telegram updates.
 * Routes each update by message type: text messages are saved directly,
 * voice/audio messages are downloaded, transcribed, then saved.
 */
@Service
public class TelegramMessageProcessor {

    private static final Logger logger = LoggerFactory.getLogger(TelegramMessageProcessor.class);

    private final TelegramBotApiPort telegramBotApiPort;
    private final SaveThoughtPort saveThoughtPort;
    private final TranscribeAudioPort transcribeAudioPort;

    public TelegramMessageProcessor(TelegramBotApiPort telegramBotApiPort,
                                    SaveThoughtPort saveThoughtPort,
                                    TranscribeAudioPort transcribeAudioPort) {
        this.telegramBotApiPort = telegramBotApiPort;
        this.saveThoughtPort = saveThoughtPort;
        this.transcribeAudioPort = transcribeAudioPort;
    }

    public void processUpdates(List<TelegramUpdate> updates) {
        for (TelegramUpdate update : updates) {
            try {
                processUpdate(update);
            } catch (Exception e) {
                logger.error("Failed to process update {}: {}", update.getUpdateId(), e.getMessage(), e);
            }
        }
    }

    private void processUpdate(TelegramUpdate update) {
        switch (update.getMessageType()) {
            case TEXT -> processTextMessage(update);
            case VOICE, AUDIO -> processAudioMessage(update);
            case UNSUPPORTED -> logger.debug("Skipping unsupported message type for update {}", update.getUpdateId());
        }
    }

    private void processTextMessage(TelegramUpdate update) {
        saveThoughtPort.save(update.getTextContent(), update.getMessageTimestamp());
    }

    private void processAudioMessage(TelegramUpdate update) {
        Resource resource = telegramBotApiPort.downloadFile(update.getFileId());
        String transcription = transcribeWithRetry(resource, update.getUpdateId());
        if (transcription != null) {
            saveThoughtPort.save(transcription, update.getMessageTimestamp());
        }
    }

    private String transcribeWithRetry(Resource resource, long updateId) {
        try {
            return transcribeAudioPort.transcribe(resource);
        } catch (Exception firstAttempt) {
            logger.warn("Transcription failed for update {}, retrying once: {}", updateId, firstAttempt.getMessage());
            try {
                return transcribeAudioPort.transcribe(resource);
            } catch (Exception retryAttempt) {
                logger.error("Transcription retry failed for update {}: {}", updateId, retryAttempt.getMessage(), retryAttempt);
                return null;
            }
        }
    }
}
