package com.oncallarena.controller;

import com.oncallarena.dto.IncidentDetailDto;
import com.oncallarena.dto.IncidentSummaryDto;
import com.oncallarena.service.IncidentService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @GetMapping
    public List<IncidentSummaryDto> list(
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String q) {
        return incidentService.listPublished(topic, difficulty, q);
    }

    @GetMapping("/{id}")
    public IncidentDetailDto detail(@PathVariable Long id) {
        return incidentService.getDetail(id);
    }
}