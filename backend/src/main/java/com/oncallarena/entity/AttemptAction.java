package com.oncallarena.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "attempt_actions")
public class AttemptAction {

    public enum ActionType { CLUE_OPENED, HINT_TAKEN, CHAT_USER, CHAT_AI, SUBMITTED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attempt_id", nullable = false)
    private Attempt attempt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "ENUM('CLUE_OPENED','HINT_TAKEN','CHAT_USER','CHAT_AI','SUBMITTED')")
    private ActionType type;

    @Column(columnDefinition = "JSON")
    private String payload;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public Attempt getAttempt() { return attempt; }
    public void setAttempt(Attempt attempt) { this.attempt = attempt; }
    public ActionType getType() { return type; }
    public void setType(ActionType type) { this.type = type; }
    public String getPayload() { return payload; }
    public void setPayload(String payload) { this.payload = payload; }
    public Instant getCreatedAt() { return createdAt; }
}