package com.oncallarena.controller;

import com.oncallarena.dto.AnalyticsResponse;
import com.oncallarena.dto.LeaderboardRowDto;
import com.oncallarena.service.AnalyticsService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/analytics/me")
    public AnalyticsResponse myAnalytics(Authentication auth) {
        Long userId = Long.parseLong(auth.getName());
        return analyticsService.getMyAnalytics(userId);
    }

    @GetMapping("/leaderboard")
    public List<LeaderboardRowDto> leaderboard(@RequestParam(defaultValue = "20") int limit) {
        return analyticsService.getLeaderboard(limit);
    }
}