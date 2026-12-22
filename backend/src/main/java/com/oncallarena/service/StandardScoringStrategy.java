package com.oncallarena.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class StandardScoringStrategy implements ScoringStrategy {

    private final int rootCausePoints;
    private final int fixPoints;
    private final List<Integer> keyCluePoints;
    private final int timeBonusPoints;
    private final long timeLimitSeconds;

    public StandardScoringStrategy(
            @Value("${app.scoring.root-cause-points}") int rootCausePoints,
            @Value("${app.scoring.fix-points}") int fixPoints,
            @Value("${app.scoring.key-clue-points}") List<Integer> keyCluePoints,
            @Value("${app.scoring.time-bonus-points}") int timeBonusPoints,
            @Value("${app.attempt.time-limit-minutes}") long timeLimitMinutes) {
        this.rootCausePoints = rootCausePoints;
        this.fixPoints = fixPoints;
        this.keyCluePoints = keyCluePoints;
        this.timeBonusPoints = timeBonusPoints;
        this.timeLimitSeconds = timeLimitMinutes * 60;
    }

    @Override
    public ScoreResult calculate(
            boolean causeCorrect,
            boolean fixCorrect,
            int correctKeyCluesCount,
            long durationSeconds,
            List<Integer> hintCosts) {

        int causePts = causeCorrect ? rootCausePoints : 0;
        int fixPts = fixCorrect ? fixPoints : 0;

        int cluePts = 0;
        int capped = Math.min(correctKeyCluesCount, keyCluePoints.size());
        for (int i = 0; i < capped; i++) {
            cluePts += keyCluePoints.get(i);
        }

        int timePts = durationSeconds <= timeLimitSeconds ? timeBonusPoints : 0;
        int penalty = hintCosts.stream().mapToInt(Integer::intValue).sum();
        int total = Math.max(0, causePts + fixPts + cluePts + timePts - penalty);

        return new ScoreResult(total, causePts, fixPts, cluePts, timePts, penalty);
    }
}