package com.oncallarena.service;

import com.oncallarena.dto.AnalyticsResponse;
import com.oncallarena.dto.AnalyticsResponse.ScoreTrendPoint;
import com.oncallarena.dto.AnalyticsResponse.TopicStat;
import com.oncallarena.dto.LeaderboardRowDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

@Service
public class AnalyticsService {

    private final JdbcTemplate jdbcTemplate;

    public AnalyticsService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public AnalyticsResponse getMyAnalytics(Long userId) {
        // 1. Overall summary for this user
        var summary = jdbcTemplate.queryForMap("""
                SELECT
                    COUNT(*) AS total_attempts,
                    SUM(CASE WHEN status = 'SUBMITTED' THEN 1 ELSE 0 END) AS solved_count,
                    COALESCE(AVG(CASE WHEN status = 'SUBMITTED' THEN score END), 0) AS avg_score,
                    COALESCE(AVG(CASE WHEN status = 'SUBMITTED' AND submitted_at IS NOT NULL
                        THEN TIMESTAMPDIFF(SECOND, started_at, submitted_at) END), 0) AS avg_time_sec
                FROM attempts
                WHERE user_id = ?
                """, userId);

        int totalAttempts = toInt(summary.get("total_attempts"));
        int solvedCount = toInt(summary.get("solved_count"));
        double avgScore = round1(toDouble(summary.get("avg_score")));
        double avgTimeSeconds = round1(toDouble(summary.get("avg_time_sec")));

        // 2. Score trend over time (submitted attempts oldest -> newest)
        List<ScoreTrendPoint> scoreTrend = jdbcTemplate.query("""
                SELECT a.id, i.title, a.score, a.submitted_at
                FROM attempts a
                JOIN incidents i ON i.id = a.incident_id
                WHERE a.user_id = ? AND a.status = 'SUBMITTED'
                ORDER BY a.submitted_at ASC
                """,
                (rs, rowNum) -> {
                    Timestamp ts = rs.getTimestamp("submitted_at");
                    return new ScoreTrendPoint(
                            rs.getLong("id"),
                            rs.getString("title"),
                            rs.getInt("score"),
                            ts != null ? ts.toInstant() : null
                    );
                },
                userId
        );

        // 3. Per-topic breakdown (sorted weakest average score first)
        List<TopicStat> topicStats = jdbcTemplate.query("""
                SELECT
                    i.topic,
                    COUNT(*) AS attempts_count,
                    COALESCE(AVG(a.score), 0) AS avg_score
                FROM attempts a
                JOIN incidents i ON i.id = a.incident_id
                WHERE a.user_id = ? AND a.status = 'SUBMITTED'
                GROUP BY i.topic
                ORDER BY avg_score ASC
                """,
                (rs, rowNum) -> new TopicStat(
                        rs.getString("topic"),
                        rs.getInt("attempts_count"),
                        round1(rs.getDouble("avg_score"))
                ),
                userId
        );

        return new AnalyticsResponse(
                totalAttempts,
                solvedCount,
                avgScore,
                avgTimeSeconds,
                scoreTrend,
                topicStats
        );
    }

    public List<LeaderboardRowDto> getLeaderboard(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 100));

        return jdbcTemplate.query("""
                SELECT
                    l.user_id,
                    u.name,
                    l.total_best_score,
                    l.incidents_solved,
                    l.updated_at
                FROM leaderboard l
                JOIN users u ON u.id = l.user_id
                ORDER BY l.total_best_score DESC, l.incidents_solved DESC, l.updated_at ASC
                LIMIT ?
                """,
                (rs, rowNum) -> {
                    Timestamp ts = rs.getTimestamp("updated_at");
                    return new LeaderboardRowDto(
                            rowNum + 1,
                            rs.getLong("user_id"),
                            rs.getString("name"),
                            rs.getInt("total_best_score"),
                            rs.getInt("incidents_solved"),
                            ts != null ? ts.toInstant() : Instant.now()
                    );
                },
                safeLimit
        );
    }

    private int toInt(Object val) {
        return val instanceof Number n ? n.intValue() : 0;
    }

    private double toDouble(Object val) {
        return val instanceof Number n ? n.doubleValue() : 0.0;
    }

    private double round1(double val) {
        return Math.round(val * 10.0) / 10.0;
    }
}