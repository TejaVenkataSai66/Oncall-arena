package com.oncallarena.dto;

import java.util.List;

public record IncidentDetailDto(
        Long id,
        String slug,
        String title,
        String alert,
        String topic,
        String difficulty,
        List<ClueTabDto> clues,
        List<OptionDto> causes,
        List<OptionDto> fixes
) {
    public record ClueTabDto(Long id, String type) {}
    public record OptionDto(Long id, String text) {}
}