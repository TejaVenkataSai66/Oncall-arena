package com.oncallarena.service;

import java.util.List;

public interface ScoringStrategy {
    ScoreResult calculate(
            boolean causeCorrect,
            boolean fixCorrect,
            int correctKeyCluesCount,
            long durationSeconds,
            List<Integer> hintCosts
    );

    record ScoreResult(int totalScore, int rootCausePoints, int fixPoints, int cluePoints, int timePoints, int hintPenalty) {}
}