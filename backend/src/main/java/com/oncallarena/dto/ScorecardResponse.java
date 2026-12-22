package com.oncallarena.dto;

import java.util.List;

public record ScorecardResponse(
        Long attemptId,
        int score,
        int rootCausePoints,
        int fixPoints,
        int cluePoints,
        int timePoints,
        int hintPenalty,
        String correctCause,
        String correctFix,
        List<String> missedKeyClues,
        String whyFixWorks,
        long durationSeconds,
        AiFeedbackDto aiFeedback
) {
    public ScorecardResponse withAiFeedback(AiFeedbackDto feedback) {
        return new ScorecardResponse(
                attemptId, score, rootCausePoints, fixPoints, cluePoints,
                timePoints, hintPenalty, correctCause, correctFix,
                missedKeyClues, whyFixWorks, durationSeconds, feedback
        );
    }
}