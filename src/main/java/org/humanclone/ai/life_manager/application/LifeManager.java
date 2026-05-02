package org.humanclone.ai.life_manager.application;

import org.humanclone.ai.life_manager.application.dto.RecordThoughtResponse;
import org.humanclone.ai.life_manager.thought.domain.SaveThoughtPort;
import org.humanclone.ai.life_manager.thought.domain.Thought;
import org.humanclone.ai.life_manager.transcription.domain.TranscribeAudioPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

@Service
public class LifeManager {

    private static final Logger logger = LoggerFactory.getLogger(LifeManager.class);

    private final TranscribeAudioPort transcribeAudioPort;
    private final SaveThoughtPort saveThoughtPort;

    public LifeManager(TranscribeAudioPort transcribeAudioPort, SaveThoughtPort saveThoughtPort) {
        this.transcribeAudioPort = transcribeAudioPort;
        this.saveThoughtPort = saveThoughtPort;
    }

    public RecordThoughtResponse recordThoughtFromAudio(Resource audioResource) {
        // 1. Transcribe audio (let TranscriptionException propagate)
        String transcription = transcribeAudioPort.transcribe(audioResource);

        // 2. Try to save thought, handle failure gracefully
        try {
            Thought saved = saveThoughtPort.save(transcription);
            return new RecordThoughtResponse(transcription, saved.getId(), null);
        } catch (Exception e) {
            logger.error("Failed to persist thought", e);
            return new RecordThoughtResponse(transcription, null, "Failed to save thought: " + e.getMessage());
        }
    }
}
