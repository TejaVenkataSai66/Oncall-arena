package com.oncallarena.service;

import com.oncallarena.dto.IncidentDetailDto;
import com.oncallarena.dto.IncidentSummaryDto;
import com.oncallarena.entity.Incident;
import com.oncallarena.entity.IncidentOption;
import com.oncallarena.repository.IncidentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;

    public IncidentService(IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }

    @Transactional(readOnly = true)
    public List<IncidentSummaryDto> listPublished(String topic, String difficulty, String q) {
        Incident.Difficulty diff = (difficulty == null || difficulty.isBlank())
                ? null : Incident.Difficulty.valueOf(difficulty.toUpperCase());
        String cleanTopic = (topic == null || topic.isBlank()) ? null : topic.trim();
        String cleanQ = (q == null || q.isBlank()) ? null : q.trim();

        return incidentRepository.searchPublished(cleanTopic, diff, cleanQ).stream()
                .map(i -> new IncidentSummaryDto(
                        i.getId(), i.getSlug(), i.getTitle(), i.getAlert(), i.getTopic(), i.getDifficulty().name()))
                .toList();
    }

    @Transactional(readOnly = true)
    public IncidentDetailDto getDetail(Long id) {
        Incident incident = incidentRepository.findById(id)
                .filter(Incident::isPublished)
                .orElseThrow(() -> new IllegalArgumentException("Incident not found"));

        var clues = incident.getClues().stream()
                .map(c -> new IncidentDetailDto.ClueTabDto(c.getId(), c.getType().name()))
                .toList();

        var causes = new ArrayList<>(incident.getOptions().stream()
                .filter(o -> o.getKind() == IncidentOption.OptionKind.CAUSE)
                .map(o -> new IncidentDetailDto.OptionDto(o.getId(), o.getText()))
                .toList());
        var fixes = new ArrayList<>(incident.getOptions().stream()
                .filter(o -> o.getKind() == IncidentOption.OptionKind.FIX)
                .map(o -> new IncidentDetailDto.OptionDto(o.getId(), o.getText()))
                .toList());

        Collections.shuffle(causes);
        Collections.shuffle(fixes);

        return new IncidentDetailDto(
                incident.getId(), incident.getSlug(), incident.getTitle(),
                incident.getAlert(), incident.getTopic(), incident.getDifficulty().name(),
                clues, causes, fixes);
    }
}