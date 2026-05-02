package org.humanclone.ai.life_manager.transcription.domain;

import org.springframework.core.io.Resource;

/**
 * Inbound port — what the transcription domain offers to the application layer.
 */
public interface TranscribeAudioPort {
    String transcribe(Resource audioResource);
}
