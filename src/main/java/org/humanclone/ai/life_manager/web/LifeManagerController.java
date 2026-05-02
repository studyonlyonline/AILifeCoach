package org.humanclone.ai.life_manager.web;

import org.humanclone.ai.life_manager.application.LifeManager;
import org.humanclone.ai.life_manager.application.dto.ErrorResponse;
import org.humanclone.ai.life_manager.application.dto.RecordThoughtResponse;
import org.humanclone.ai.life_manager.transcription.domain.TranscriptionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class LifeManagerController {

    private static final Logger logger = LoggerFactory.getLogger(LifeManagerController.class);

    private final LifeManager lifeManager;

    public LifeManagerController(LifeManager lifeManager) {
        this.lifeManager = lifeManager;
    }

    @PostMapping("/thoughts/record")
    public ResponseEntity<?> recordThoughtFromAudio(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Audio file is required and must not be empty"));
        }

        try {
            RecordThoughtResponse response = lifeManager.recordThoughtFromAudio(file.getResource());
            logger.info("Transcription result: {}", response.transcription());
            return ResponseEntity.ok(response);
        } catch (TranscriptionException e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse(e.getMessage()));
        }
    }
}
