package com.oncallarena.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "clues")
public class Clue {

    public enum ClueType { LOGS, METRICS, CONFIG, RECENT_CHANGE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incident_id", nullable = false)
    private Incident incident;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "ENUM('LOGS','METRICS','CONFIG','RECENT_CHANGE')")
    private ClueType type;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "is_key", nullable = false)
    private boolean key;

    public Long getId() { return id; }
    public Incident getIncident() { return incident; }
    public void setIncident(Incident incident) { this.incident = incident; }
    public ClueType getType() { return type; }
    public void setType(ClueType type) { this.type = type; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public boolean isKey() { return key; }
    public void setKey(boolean key) { this.key = key; }
}