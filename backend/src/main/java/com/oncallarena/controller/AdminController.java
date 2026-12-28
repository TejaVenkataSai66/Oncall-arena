package com.oncallarena.controller;

import com.oncallarena.dto.AdminIncidentRequest;
import com.oncallarena.dto.AiUsageSummaryDto;
import com.oncallarena.entity.Incident;
import com.oncallarena.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.oncallarena.dto.AdminIncidentDto;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/incidents")
    public List<AdminIncidentDto> listIncidents() {
        return adminService.listAllIncidents();
    }

    @PostMapping("/incidents")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminIncidentDto createIncident(@Valid @RequestBody AdminIncidentRequest req) {
        return adminService.createIncident(req);
    }

    @PutMapping("/incidents/{id}")
    public AdminIncidentDto updateIncident(@PathVariable Long id, @Valid @RequestBody AdminIncidentRequest req) {
        return adminService.updateIncident(id, req);
    }

    @DeleteMapping("/incidents/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteIncident(@PathVariable Long id) {
        adminService.deleteIncident(id);
    }

    @GetMapping("/ai-usage")
    public AiUsageSummaryDto aiUsage() {
        return adminService.getAiUsage();
    }
}