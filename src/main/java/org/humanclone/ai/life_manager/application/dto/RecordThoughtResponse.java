package org.humanclone.ai.life_manager.application.dto;

public record RecordThoughtResponse(
    String transcription,
    Long thoughtId,      // null if persistence failed
    String warning        // null if persistence succeeded
) {}
