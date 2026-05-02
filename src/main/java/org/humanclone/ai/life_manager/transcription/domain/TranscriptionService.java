package org.humanclone.ai.life_manager.transcription.domain;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

@Service
public class TranscriptionService implements TranscribeAudioPort {

    private static final Logger logger = LoggerFactory.getLogger(TranscriptionService.class);

    private final TranscriptionPort transcriptionPort;

    public TranscriptionService(TranscriptionPort transcriptionPort) {
        this.transcriptionPort = transcriptionPort;
    }

    @Override
    public String transcribe(Resource audioResource) {
        try {
            return transcriptionPort.transcribe(audioResource);
        } catch (ResourceAccessException e) {
            logger.error("Failed to connect to the transcription server", e);
            throw new TranscriptionException(
                    "Transcription service is currently unavailable. Please ensure the Whisper server is running.",
                    e);
        } catch (Exception e) {
            logger.error("Transcription failed", e);
            throw new TranscriptionException("Transcription failed: " + e.getMessage(), e);
        }
    }
}
