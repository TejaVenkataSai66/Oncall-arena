package com.oncallarena.controller;

import com.oncallarena.dto.ChatRequest;
import com.oncallarena.service.AiTeammateService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/attempts")
public class AiChatController {

    private final AiTeammateService aiTeammateService;

    public AiChatController(AiTeammateService aiTeammateService) {
        this.aiTeammateService = aiTeammateService;
    }

    @PostMapping(value = "/{attemptId}/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> chat(
            @PathVariable Long attemptId,
            @Valid @RequestBody ChatRequest request,
            Authentication authentication) {
        Long userId = Long.parseLong(authentication.getName());

        return aiTeammateService.streamChat(attemptId, userId, request.message())
                .mapNotNull(cr -> {
                    if (cr.getResult() == null || cr.getResult().getOutput() == null) {
                        return null;
                    }
                    String chunk = cr.getResult().getOutput().getText();
                    if (chunk == null || chunk.isEmpty()) {
                        return null;
                    }
                    return ServerSentEvent.builder(chunk).build();
                });
    }
}