package com.oncallarena.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "leaderboard")
public class LeaderboardEntry {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "total_best_score", nullable = false)
    private int totalBestScore;

    @Column(name = "incidents_solved", nullable = false)
    private int incidentsSolved;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public int getTotalBestScore() { return totalBestScore; }
    public void setTotalBestScore(int totalBestScore) { this.totalBestScore = totalBestScore; }
    public int getIncidentsSolved() { return incidentsSolved; }
    public void setIncidentsSolved(int incidentsSolved) { this.incidentsSolved = incidentsSolved; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}