package com.oncallarena.dto;

import java.util.List;

public record AiFeedbackDto(
        String summary,
        List<String> whatWentWell,
        List<String> whatToImprove,
        String keyLesson
) {
}