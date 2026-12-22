package com.oncallarena.dto;

import java.time.Instant;
import java.util.List;

public record AttemptReplayDto(
        Long attemptId,
        String incidentTitle,
        String status,
        Integer score,
        Instant startedAt,
        Instant submittedAt,
        String explanation,
        String aiFeedback,
        List<ActionItemDto> actions
) {
    public record ActionItemDto(Long id, String type, String payload, Instant createdAt) {}
}