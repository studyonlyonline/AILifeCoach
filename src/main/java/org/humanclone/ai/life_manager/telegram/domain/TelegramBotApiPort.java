package org.humanclone.ai.life_manager.telegram.domain;

import java.util.List;

import org.springframework.core.io.Resource;

/**
 * Outbound port — what the telegram domain needs from the Telegram Bot API.
 */
public interface TelegramBotApiPort {

    List<TelegramUpdate> getUpdates(Long offset);

    Resource downloadFile(String fileId);
}
