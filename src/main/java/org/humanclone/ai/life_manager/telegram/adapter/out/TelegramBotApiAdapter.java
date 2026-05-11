package org.humanclone.ai.life_manager.telegram.adapter.out;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.humanclone.ai.life_manager.telegram.domain.TelegramBotApiPort;
import org.humanclone.ai.life_manager.telegram.domain.TelegramIngestionException;
import org.humanclone.ai.life_manager.telegram.domain.TelegramUpdate;
import org.humanclone.ai.life_manager.telegram.domain.TelegramUpdate.MessageType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Outbound adapter that communicates with the Telegram Bot API via HTTP.
 * Uses Spring's {@link RestClient} for HTTP calls and Jackson for JSON parsing.
 */
@Component
public class TelegramBotApiAdapter implements TelegramBotApiPort {

    private static final Logger logger = LoggerFactory.getLogger(TelegramBotApiAdapter.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final RestClient restClient;
    private final String botToken;

    public TelegramBotApiAdapter(
            @Value("${telegram.bot.token}") String botToken) {
        this.botToken = botToken;
        var requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(10));
        requestFactory.setReadTimeout(Duration.ofSeconds(30));
        this.restClient = RestClient.builder()
                .baseUrl("https://api.telegram.org")
                .requestFactory(requestFactory)
                .build();
    }

    @Override
    public List<TelegramUpdate> getUpdates(Long offset) {
        try {
            String response = restClient.get()
                    .uri(uriBuilder -> {
                        uriBuilder.path("/bot{token}/getUpdates")
                                .queryParam("allowed_updates", "[\"message\"]");
                        if (offset != null) {
                            uriBuilder.queryParam("offset", offset);
                        }
                        return uriBuilder.build(botToken);
                    })
                    .retrieve()
                    .body(String.class);

            JsonNode root = MAPPER.readTree(response);
            JsonNode resultArray = root.get("result");

            if (resultArray == null || !resultArray.isArray()) {
                return List.of();
            }

            List<TelegramUpdate> updates = new ArrayList<>();
            for (JsonNode updateNode : resultArray) {
                updates.add(mapToTelegramUpdate(updateNode));
            }
            return updates;

        } catch (TelegramIngestionException e) {
            throw e;
        } catch (Exception e) {
            throw new TelegramIngestionException("Failed to fetch updates from Telegram API", e);
        }
    }

    @Override
    public Resource downloadFile(String fileId) {
        try {
            // Step 1: get the file path from Telegram
            String getFileResponse = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/bot{token}/getFile")
                            .queryParam("file_id", fileId)
                            .build(botToken))
                    .retrieve()
                    .body(String.class);

            JsonNode root = MAPPER.readTree(getFileResponse);
            JsonNode resultNode = root.get("result");
            if (resultNode == null || !resultNode.has("file_path")) {
                throw new TelegramIngestionException(
                        "Telegram getFile response missing file_path for fileId: " + fileId);
            }

            String filePath = resultNode.get("file_path").asText();

            // Step 2: download the file content
            byte[] fileBytes = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/file/bot{token}/{filePath}")
                            .build(botToken, filePath))
                    .retrieve()
                    .body(byte[].class);

            // Extract the filename from the Telegram file path (e.g., "voice/file_0.oga" → "file_0.oga")
            String filename = filePath.contains("/")
                    ? filePath.substring(filePath.lastIndexOf('/') + 1)
                    : filePath;

            logger.debug("Downloaded file {} ({} bytes) for fileId {}", filename, fileBytes.length, fileId);

            // Return a ByteArrayResource that preserves the original filename.
            // This is critical because AudioTranscriptionPrompt infers content type from the filename.
            return new NamedByteArrayResource(fileBytes, filename);

        } catch (TelegramIngestionException e) {
            throw e;
        } catch (Exception e) {
            throw new TelegramIngestionException(
                    "Failed to download file from Telegram for fileId: " + fileId, e);
        }
    }

    private TelegramUpdate mapToTelegramUpdate(JsonNode updateNode) {
        long updateId = updateNode.get("update_id").asLong();
        JsonNode messageNode = updateNode.get("message");

        if (messageNode == null) {
            // Non-message update (edited_message, channel_post, etc.) → UNSUPPORTED
            return new TelegramUpdate(updateId, MessageType.UNSUPPORTED, null, null, null);
        }

        long dateEpoch = messageNode.get("date").asLong();
        LocalDateTime timestamp = LocalDateTime.ofInstant(
                Instant.ofEpochSecond(dateEpoch), ZoneOffset.UTC);

        if (messageNode.has("text")) {
            String text = messageNode.get("text").asText();
            return new TelegramUpdate(updateId, MessageType.TEXT, text, null, timestamp);
        }

        if (messageNode.has("voice")) {
            String voiceFileId = messageNode.get("voice").get("file_id").asText();
            return new TelegramUpdate(updateId, MessageType.VOICE, null, voiceFileId, timestamp);
        }

        if (messageNode.has("audio")) {
            String audioFileId = messageNode.get("audio").get("file_id").asText();
            return new TelegramUpdate(updateId, MessageType.AUDIO, null, audioFileId, timestamp);
        }

        // Message exists but has no recognized content type (photo, sticker, etc.)
        return new TelegramUpdate(updateId, MessageType.UNSUPPORTED, null, null, timestamp);
    }

    /**
     * A {@link ByteArrayResource} subclass that preserves the original filename.
     * Spring AI's {@code AudioTranscriptionPrompt} uses {@link Resource#getFilename()}
     * to infer the audio content type, so this is essential for correct transcription.
     */
    private static class NamedByteArrayResource extends ByteArrayResource {

        private final String filename;

        NamedByteArrayResource(byte[] byteArray, String filename) {
            super(byteArray);
            this.filename = filename;
        }

        @Override
        public String getFilename() {
            return filename;
        }
    }
}
