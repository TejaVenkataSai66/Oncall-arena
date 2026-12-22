package com.oncallarena.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "facts")
public class Fact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incident_id", nullable = false)
    private Incident incident;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "clue_id", nullable = false, unique = true)
    private Clue clue;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String text;

    public Long getId() { return id; }
    public Incident getIncident() { return incident; }
    public void setIncident(Incident incident) { this.incident = incident; }
    public Clue getClue() { return clue; }
    public void setClue(Clue clue) { this.clue = clue; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}