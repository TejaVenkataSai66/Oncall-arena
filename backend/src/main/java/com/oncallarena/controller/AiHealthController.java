package com.oncallarena.controller;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiHealthController {

    private final ChatModel chatModel;

    public AiHealthController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        ChatResponse response = chatModel.call(new Prompt("Reply with exactly: OK"));
        return Map.of(
                "reply", response.getResult().getOutput().getText(),
                "model", response.getMetadata().getModel(),
                "totalTokens", response.getMetadata().getUsage().getTotalTokens()
        );
    }
}