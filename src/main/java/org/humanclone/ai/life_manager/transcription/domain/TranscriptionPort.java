package org.humanclone.ai.life_manager.transcription.domain;

import org.springframework.core.io.Resource;

/**
 * Outbound port — what the transcription domain needs from external systems.
 */
public interface TranscriptionPort {
    String transcribe(Resource audioResource);
}
