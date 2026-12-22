package com.oncallarena.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "attempts")
public class Attempt {

    public enum AttemptStatus { IN_PROGRESS, SUBMITTED, EXPIRED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incident_id", nullable = false)
    private Incident incident;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "ENUM('IN_PROGRESS','SUBMITTED','EXPIRED')")
    private AttemptStatus status = AttemptStatus.IN_PROGRESS;

    @Column(name = "started_at", nullable = false, updatable = false)
    private Instant startedAt = Instant.now();

    @Column(name = "submitted_at")
    private Instant submittedAt;

    private Integer score;

    @Column(name = "selected_cause_id")
    private Long selectedCauseId;

    @Column(name = "selected_fix_id")
    private Long selectedFixId;

    @Column(name = "selected_clue_ids", columnDefinition = "JSON")
    private String selectedClueIds;

    @Column(columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "ai_feedback", columnDefinition = "JSON")
    private String aiFeedback;

    @Version
    @Column(nullable = false)
    private Long version = 0L;

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Incident getIncident() { return incident; }
    public void setIncident(Incident incident) { this.incident = incident; }
    public AttemptStatus getStatus() { return status; }
    public void setStatus(AttemptStatus status) { this.status = status; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(Instant submittedAt) { this.submittedAt = submittedAt; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public Long getSelectedCauseId() { return selectedCauseId; }
    public void setSelectedCauseId(Long selectedCauseId) { this.selectedCauseId = selectedCauseId; }
    public Long getSelectedFixId() { return selectedFixId; }
    public void setSelectedFixId(Long selectedFixId) { this.selectedFixId = selectedFixId; }
    public String getSelectedClueIds() { return selectedClueIds; }
    public void setSelectedClueIds(String selectedClueIds) { this.selectedClueIds = selectedClueIds; }
    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
    public String getAiFeedback() { return aiFeedback; }
    public void setAiFeedback(String aiFeedback) { this.aiFeedback = aiFeedback; }
    public Long getVersion() { return version; }
}