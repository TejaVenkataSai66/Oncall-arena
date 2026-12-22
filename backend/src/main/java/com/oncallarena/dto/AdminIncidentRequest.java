package com.oncallarena.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdminIncidentRequest(
        @NotBlank @Size(max = 100) String slug,
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 60) String topic,
        @NotBlank String difficulty, // EASY, MEDIUM, DIFFICULT, EXPERT
        @NotBlank String alert,
        @NotBlank String explanation,
        boolean published
) {}