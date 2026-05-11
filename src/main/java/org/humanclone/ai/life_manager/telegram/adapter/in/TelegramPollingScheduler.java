package org.humanclone.ai.life_manager.telegram.adapter.in;

import java.util.List;

import org.humanclone.ai.life_manager.config.domain.AppConfigPort;
import org.humanclone.ai.life_manager.telegram.domain.TelegramBotApiPort;
import org.humanclone.ai.life_manager.telegram.domain.TelegramMessageProcessor;
import org.humanclone.ai.life_manager.telegram.domain.TelegramUpdate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Inbound adapter that drives the Telegram polling loop on a configurable schedule.
 * Reads new updates from the Telegram Bot API, delegates processing to the domain service,
 * and persists the last processed update_id so polling resumes correctly after restarts.
 */
@Component
public class TelegramPollingScheduler {

    private static final Logger logger = LoggerFactory.getLogger(TelegramPollingScheduler.class);
    private static final String LAST_UPDATE_ID_KEY = "telegram.last_update_id";

    private final TelegramMessageProcessor messageProcessor;
    private final TelegramBotApiPort telegramBotApiPort;
    private final AppConfigPort appConfigPort;
    private final String botToken;

    public TelegramPollingScheduler(TelegramMessageProcessor messageProcessor,
                                    TelegramBotApiPort telegramBotApiPort,
                                    AppConfigPort appConfigPort,
                                    @Value("${telegram.bot.token}") String botToken) {
        this.messageProcessor = messageProcessor;
        this.telegramBotApiPort = telegramBotApiPort;
        this.appConfigPort = appConfigPort;
        this.botToken = botToken;
    }

    @Scheduled(fixedDelayString = "${telegram.polling.interval-ms:1800000}")
    public void poll() {
        logger.info("Telegram polling started");
        try {
            if (botToken == null || botToken.isBlank()) {
                logger.warn("Telegram integration disabled: bot token not configured");
                return;
            }

            Long offset = readOffset();

            List<TelegramUpdate> updates = telegramBotApiPort.getUpdates(offset);
            if (updates.isEmpty()) {
                logger.info("Telegram polling completed: no new updates");
                return;
            }

            messageProcessor.processUpdates(updates);

            long maxUpdateId = updates.stream()
                    .mapToLong(TelegramUpdate::getUpdateId)
                    .max()
                    .orElseThrow();
            appConfigPort.setValue(LAST_UPDATE_ID_KEY, String.valueOf(maxUpdateId));
            logger.info("Telegram polling completed: processed {} update(s), last update_id={}", updates.size(), maxUpdateId);
        } catch (Exception e) {
            logger.error("Telegram polling failed: {}", e.getMessage(), e);
        }
    }

    private Long readOffset() {
        return appConfigPort.getValue(LAST_UPDATE_ID_KEY)
                .map(stored -> Long.parseLong(stored) + 1)
                .orElse(null);
    }
}
