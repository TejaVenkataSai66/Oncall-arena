package com.oncallarena.dto;

import java.time.Instant;

public record StartAttemptResponse(Long attemptId, Long incidentId, String status, Instant startedAt, int timeLimitMinutes) {}