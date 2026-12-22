package com.oncallarena.dto;

import java.util.List;

public record IncidentJsonDto(
        String slug,
        String title,
        String alert,
        String topic,
        String difficulty,
        boolean published,
        String explanation,
        List<ClueJson> clues,
        List<HintJson> hints,
        List<OptionJson> causes,
        List<OptionJson> fixes
) {
    public record ClueJson(String type, String content, boolean key, String fact) {}
    public record HintJson(int level, int cost, String text) {}
    public record OptionJson(String text, boolean correct) {}
}