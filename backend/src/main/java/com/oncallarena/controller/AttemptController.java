package com.oncallarena.controller;

import com.oncallarena.dto.*;
import com.oncallarena.service.AiFeedbackService;
import com.oncallarena.service.AttemptService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AttemptController {

    private static final Logger log = LoggerFactory.getLogger(AttemptController.class);

    private final AttemptService attemptService;
    private final AiFeedbackService aiFeedbackService;
    private final ObjectMapper objectMapper;

    public AttemptController(
            AttemptService attemptService,
            AiFeedbackService aiFeedbackService,
            ObjectMapper objectMapper) {
        this.attemptService = attemptService;
        this.aiFeedbackService = aiFeedbackService;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/incidents/{id}/attempts")
    @ResponseStatus(HttpStatus.CREATED)
    public StartAttemptResponse start(@PathVariable Long id, Authentication auth) {
        return attemptService.start(Long.parseLong(auth.getName()), id);
    }

    @PostMapping("/attempts/{id}/clues/{clueId}")
    public ClueContentResponse openClue(@PathVariable Long id, @PathVariable Long clueId, Authentication auth) {
        return attemptService.openClue(Long.parseLong(auth.getName()), id, clueId);
    }

    @PostMapping("/attempts/{id}/hints")
    public HintResponse takeHint(@PathVariable Long id, Authentication auth) {
        return attemptService.takeHint(Long.parseLong(auth.getName()), id);
    }

    @PostMapping("/attempts/{id}/submission")
    public ScorecardResponse submit(
            @PathVariable Long id,
            @Valid @RequestBody SubmitAttemptRequest req,
            Authentication auth) {
        ScorecardResponse scorecard = attemptService.submit(Long.parseLong(auth.getName()), id, req);

        try {
            String title = attemptService.getIncidentTitleForAttempt(id);
            AiFeedbackDto feedback = aiFeedbackService.generateFeedback(
                    id,
                    title,
                    scorecard.correctCause(),
                    scorecard.correctFix(),
                    req.explanation()
            ).getEntity();

            if (feedback != null) {
                attemptService.saveAiFeedback(id, objectMapper.writeValueAsString(feedback));
                return scorecard.withAiFeedback(feedback);
            }
        } catch (Exception ex) {
            log.warn("AI feedback generation failed for attempt {}: {}", id, ex.getMessage());
        }

        return scorecard;
    }

    @GetMapping("/attempts")
    public List<AttemptSummaryDto> history(Authentication auth) {
        return attemptService.listHistory(Long.parseLong(auth.getName()));
    }

    @GetMapping("/attempts/{id}")
    public AttemptReplayDto replay(@PathVariable Long id, Authentication auth) {
        return attemptService.getReplay(Long.parseLong(auth.getName()), id);
    }
}