package com.oncallarena.service;

import com.oncallarena.dto.AdminIncidentRequest;
import com.oncallarena.dto.AiUsageSummaryDto;
import com.oncallarena.dto.AiUsageSummaryDto.UsageByType;
import com.oncallarena.entity.Incident;
import com.oncallarena.repository.IncidentRepository;
import com.oncallarena.dto.AdminIncidentDto;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AdminService {

    // Rough estimate for Gemini Flash / cloud usage ($0.30 per 1M tokens blended)
    // Local Ollama models cost $0.00
    private static final double CLOUD_COST_PER_1M_TOKENS = 0.30;

    private final IncidentRepository incidentRepository;
    private final JdbcTemplate jdbcTemplate;

    public AdminService(IncidentRepository incidentRepository, JdbcTemplate jdbcTemplate) {
        this.incidentRepository = incidentRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public List<AdminIncidentDto> listAllIncidents() {
        return incidentRepository.findAll().stream()
                .map(AdminIncidentDto::from)
                .toList();
    }

    @Transactional
    public AdminIncidentDto createIncident(AdminIncidentRequest req) {
        Incident incident = new Incident();
        applyFields(incident, req);
        return AdminIncidentDto.from(incidentRepository.save(incident));
    }

    @Transactional
    public AdminIncidentDto updateIncident(Long id, AdminIncidentRequest req) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Incident not found"));
        applyFields(incident, req);
        return AdminIncidentDto.from(incidentRepository.save(incident));
    }

    @Transactional
    public void deleteIncident(Long id) {
        if (!incidentRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Incident not found");
        }
        incidentRepository.deleteById(id);
    }

    public AiUsageSummaryDto getAiUsage() {
        var totals = jdbcTemplate.queryForMap("""
                SELECT
                    COUNT(*) AS total_calls,
                    COALESCE(SUM(prompt_tokens), 0) AS total_prompt,
                    COALESCE(SUM(completion_tokens), 0) AS total_completion,
                    COALESCE(SUM(total_tokens), 0) AS total_tokens,
                    COALESCE(AVG(latency_ms), 0) AS avg_latency
                FROM ai_calls
                """);

        long totalCalls = toLong(totals.get("total_calls"));
        long totalPrompt = toLong(totals.get("total_prompt"));
        long totalCompletion = toLong(totals.get("total_completion"));
        long totalTokens = toLong(totals.get("total_tokens"));
        double avgLatency = round1(toDouble(totals.get("avg_latency")));

        List<UsageByType> byType = jdbcTemplate.query("""
                SELECT
                    call_type,
                    model,
                    COUNT(*) AS calls,
                    COALESCE(SUM(total_tokens), 0) AS tokens,
                    COALESCE(AVG(latency_ms), 0) AS avg_latency
                FROM ai_calls
                GROUP BY call_type, model
                ORDER BY calls DESC
                """,
                (rs, rowNum) -> new UsageByType(
                        rs.getString("call_type"),
                        rs.getString("model"),
                        rs.getLong("calls"),
                        rs.getLong("tokens"),
                        round1(rs.getDouble("avg_latency"))
                )
        );

        double estimatedCost = Math.round(((totalTokens / 1_000_000.0) * CLOUD_COST_PER_1M_TOKENS) * 10000.0) / 10000.0;

        return new AiUsageSummaryDto(
                totalCalls,
                totalPrompt,
                totalCompletion,
                totalTokens,
                avgLatency,
                estimatedCost,
                byType
        );
    }

    private void applyFields(Incident incident, AdminIncidentRequest req) {
        incident.setSlug(req.slug().trim());
        incident.setTitle(req.title().trim());
        incident.setTopic(req.topic().trim());
        incident.setDifficulty(parseDifficulty(req.difficulty()));
        incident.setAlert(req.alert().trim());
        incident.setExplanation(req.explanation().trim());
        incident.setPublished(req.published());
    }

    private Incident.Difficulty parseDifficulty(String value) {
        try {
            return Incident.Difficulty.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid difficulty: " + value);
        }
    }

    private long toLong(Object val) {
        return val instanceof Number n ? n.longValue() : 0L;
    }

    private double toDouble(Object val) {
        return val instanceof Number n ? n.doubleValue() : 0.0;
    }

    private double round1(double val) {
        return Math.round(val * 10.0) / 10.0;
    }
}