package com.oncallarena.service;

import com.oncallarena.aspect.TrackAiCall;
import com.oncallarena.entity.*;
import org.springframework.transaction.annotation.Transactional;
import com.oncallarena.repository.AttemptActionRepository;
import com.oncallarena.repository.AttemptRepository;
import com.oncallarena.repository.FactRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class AiTeammateService {

    private static final int MAX_CHATS_PER_MINUTE = 10;

    private final ChatClient chatClient;
    private final AttemptRepository attemptRepository;
    private final AttemptActionRepository actionRepository;
    private final FactRepository factRepository;
    private final AttemptActionLogService actionLogService;
    private final ObjectMapper objectMapper;
    private final Resource teammatePromptResource;

    private final Map<Long, Deque<Instant>> rateLimitMap = new ConcurrentHashMap<>();

    public AiTeammateService(
            ChatClient.Builder chatClientBuilder,
            ChatMemory chatMemory,
            AttemptRepository attemptRepository,
            AttemptActionRepository actionRepository,
            FactRepository factRepository,
            AttemptActionLogService actionLogService,
            ObjectMapper objectMapper,
            @Value("classpath:prompts/teammate-system.st") Resource teammatePromptResource) {
        this.chatClient = chatClientBuilder
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        new SimpleLoggerAdvisor()
                )
                .build();
        this.attemptRepository = attemptRepository;
        this.actionRepository = actionRepository;
        this.factRepository = factRepository;
        this.actionLogService = actionLogService;
        this.objectMapper = objectMapper;
        this.teammatePromptResource = teammatePromptResource;
    }

    @Transactional(readOnly = true)
    @TrackAiCall(AiCall.AiCallType.TEAMMATE_CHAT)
    public Flux<ChatResponse> streamChat(Long attemptId, Long userId, String userMessage) {
        enforceRateLimit(userId);

        Attempt attempt = attemptRepository.findByIdAndUserId(attemptId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attempt not found"));
        if (attempt.getStatus() != Attempt.AttemptStatus.IN_PROGRESS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Attempt is already " + attempt.getStatus());
        }

        // Prompt guard: fetch ONLY facts linked to clues this user already opened
        String unlockedFacts = buildUnlockedFactsText(attemptId);

        // If your Incident getter is getAlertText(), replace getAlert() below
        String systemPrompt = new PromptTemplate(teammatePromptResource).render(Map.of(
                "alert", attempt.getIncident().getAlert(),
                "unlockedFacts", unlockedFacts
        ));

        logChatAction(attempt, AttemptAction.ActionType.CHAT_USER, userMessage);

        StringBuilder replyBuffer = new StringBuilder();

        return chatClient.prompt()
                .system(systemPrompt)
                .user(userMessage)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, "attempt-" + attemptId))
                .stream()
                .chatResponse()
                .doOnNext(cr -> {
                    if (cr.getResult() != null && cr.getResult().getOutput() != null) {
                        String text = cr.getResult().getOutput().getText();
                        if (text != null) {
                            replyBuffer.append(text);
                        }
                    }
                })
                .doOnComplete(() -> {
                    if (!replyBuffer.isEmpty()) {
                        logChatAction(attempt, AttemptAction.ActionType.CHAT_AI, replyBuffer.toString());
                    }
                });
    }

    private String buildUnlockedFactsText(Long attemptId) {
        List<Long> openedClueIds = actionRepository
                .findByAttemptIdAndType(attemptId, AttemptAction.ActionType.CLUE_OPENED)
                .stream()
                .map(this::extractClueId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (openedClueIds.isEmpty()) {
            return "None yet — the engineer has not opened any clues.";
        }

        List<Fact> facts = factRepository.findByClueIdIn(openedClueIds);
        if (facts.isEmpty()) {
            return "None yet — the engineer has not opened any clues.";
        }

        return facts.stream()
                .map(f -> "- " + f.getText())
                .collect(Collectors.joining("\n"));
    }

    private Long extractClueId(AttemptAction action) {
        try {
            if (action.getPayload() == null) return null;
            Object val = objectMapper.readValue(action.getPayload(), Map.class).get("clueId");
            return val instanceof Number n ? n.longValue() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private void logChatAction(Attempt attempt, AttemptAction.ActionType type, String text) {
        try {
            String json = objectMapper.writeValueAsString(Map.of("message", text));
            actionLogService.logAction(attempt, type, json);
        } catch (Exception ignored) {
        }
    }

    private void enforceRateLimit(Long userId) {
        Instant cutoff = Instant.now().minusSeconds(60);
        Deque<Instant> timestamps = rateLimitMap.computeIfAbsent(userId, k -> new ArrayDeque<>());
        synchronized (timestamps) {
            while (!timestamps.isEmpty() && timestamps.peekFirst().isBefore(cutoff)) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= MAX_CHATS_PER_MINUTE) {
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                        "Too many teammate messages. Please wait a minute.");
            }
            timestamps.addLast(Instant.now());
        }
    }
}