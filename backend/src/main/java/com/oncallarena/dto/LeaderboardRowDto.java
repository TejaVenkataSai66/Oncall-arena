package com.oncallarena.dto;

import java.time.Instant;

public record LeaderboardRowDto(
        int rank,
        Long userId,
        String name,
        int totalBestScore,
        int incidentsSolved,
        Instant updatedAt
) {}