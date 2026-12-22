package com.oncallarena.dto;

import java.time.Instant;

public record AttemptSummaryDto(
        Long attemptId,
        Long incidentId,
        String incidentTitle,
        String topic,
        String difficulty,
        String status,
        Integer score,
        Instant startedAt,
        Instant submittedAt,
        long durationSeconds
) {}