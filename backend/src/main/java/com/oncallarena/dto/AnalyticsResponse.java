package com.oncallarena.dto;

import java.time.Instant;
import java.util.List;

public record AnalyticsResponse(
        int totalAttempts,
        int solvedCount,
        double averageScore,
        double averageTimeSeconds,
        List<ScoreTrendPoint> scoreTrend,
        List<TopicStat> topicStats
) {
    public record ScoreTrendPoint(
            Long attemptId,
            String incidentTitle,
            int score,
            Instant submittedAt
    ) {}

    public record TopicStat(
            String topic,
            int attempts,
            double averageScore
    ) {}
}