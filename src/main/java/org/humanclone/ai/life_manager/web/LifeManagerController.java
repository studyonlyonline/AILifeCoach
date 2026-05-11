package org.humanclone.ai.life_manager.web;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import org.humanclone.ai.life_manager.application.LifeManager;
import org.humanclone.ai.life_manager.application.dto.ErrorResponse;
import org.humanclone.ai.life_manager.application.dto.RecordThoughtResponse;
import org.humanclone.ai.life_manager.summary.domain.SummarizationException;
import org.humanclone.ai.life_manager.summary.domain.ThoughtSummary;
import org.humanclone.ai.life_manager.summary.domain.TimePeriod;
import org.humanclone.ai.life_manager.transcription.domain.TranscriptionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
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

    @GetMapping("/thoughts/summary")
    public ResponseEntity<?> getThoughtSummary(
            @RequestParam(value = "period", required = false) String period,
            @RequestParam(value = "start", required = false) String start,
            @RequestParam(value = "end", required = false) String end) {

        TimePeriod timePeriod;

        if (period != null) {
            try {
                timePeriod = TimePeriod.fromPeriodString(period);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse(e.getMessage()));
            }
        } else if (start != null && end != null) {
            LocalDate startDate;
            LocalDate endDate;
            try {
                startDate = LocalDate.parse(start);
                endDate = LocalDate.parse(end);
            } catch (DateTimeParseException e) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Invalid date format. Expected ISO-8601 format: yyyy-MM-dd"));
            }
            try {
                timePeriod = TimePeriod.custom(startDate, endDate);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse(e.getMessage()));
            }
        } else {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Either a period or a custom date range (start and end) is required"));
        }

        try {
            ThoughtSummary summary = lifeManager.summarizeThoughts(timePeriod);
            return ResponseEntity.ok(summary);
        } catch (SummarizationException e) {
            return ResponseEntity.internalServerError()
                    .body(new ErrorResponse(e.getMessage()));
        }
    }
}
