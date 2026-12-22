package com.oncallarena.dto;

import java.util.List;

public record AiUsageSummaryDto(
        long totalCalls,
        long totalPromptTokens,
        long totalCompletionTokens,
        long totalTokens,
        double averageLatencyMs,
        double estimatedCostUsd,
        List<UsageByType> byType
) {
    public record UsageByType(
            String callType,
            String model,
            long calls,
            long totalTokens,
            double averageLatencyMs
    ) {}
}