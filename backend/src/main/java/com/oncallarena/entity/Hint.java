package com.oncallarena.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "hints")
public class Hint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "incident_id", nullable = false)
    private Incident incident;

    @Column(nullable = false, columnDefinition = "TINYINT")
    private int level;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String text;

    @Column(nullable = false)
    private int cost;

    public Long getId() { return id; }
    public Incident getIncident() { return incident; }
    public void setIncident(Incident incident) { this.incident = incident; }
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public int getCost() { return cost; }
    public void setCost(int cost) { this.cost = cost; }
}