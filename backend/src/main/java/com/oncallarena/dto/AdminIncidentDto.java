package com.oncallarena.dto;

import com.oncallarena.entity.Incident;

public record AdminIncidentDto(
        Long id,
        String slug,
        String title,
        String topic,
        String difficulty,
        String alert,
        String explanation,
        boolean published
) {
    public static AdminIncidentDto from(Incident i) {
        return new AdminIncidentDto(
                i.getId(),
                i.getSlug(),
                i.getTitle(),
                i.getTopic(),
                i.getDifficulty().name(),
                i.getAlert(),
                i.getExplanation(),
                i.isPublished()
        );
    }
}