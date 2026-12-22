package com.oncallarena.service;

import com.oncallarena.entity.*;
import com.oncallarena.repository.AttemptActionRepository;
import com.oncallarena.repository.AttemptRepository;
import com.oncallarena.repository.FactRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiTeammateServiceTest {

    @Mock private ChatClient.Builder chatClientBuilder;
    @Mock private ChatClient chatClient;
    @Mock private ChatClient.ChatClientRequestSpec requestSpec;
    @Mock private ChatClient.StreamResponseSpec streamSpec;
    @Mock private ChatMemory chatMemory;
    @Mock private AttemptRepository attemptRepository;
    @Mock private AttemptActionRepository actionRepository;
    @Mock private FactRepository factRepository;
    @Mock private AttemptActionLogService actionLogService;

    private AiTeammateService service;
    private Attempt activeAttempt;

    @BeforeEach
    void setUp() {
        when(chatClientBuilder.defaultAdvisors(any(), any())).thenReturn(chatClientBuilder);
        when(chatClientBuilder.build()).thenReturn(chatClient);

        Resource prompt = new ByteArrayResource(
                "Alert: {alert}\nFacts:\n{unlockedFacts}".getBytes(StandardCharsets.UTF_8)
        );

        service = new AiTeammateService(
                chatClientBuilder,
                chatMemory,
                attemptRepository,
                actionRepository,
                factRepository,
                actionLogService,
                new ObjectMapper(),
                prompt
        );

        Incident incident = new Incident();
        incident.setAlert("Checkout API p99 > 5s");

        activeAttempt = new Attempt();
        activeAttempt.setIncident(incident);
        activeAttempt.setStatus(Attempt.AttemptStatus.IN_PROGRESS);
    }

    @Test
    void streamChat_injectsOnlyUnlockedFactsIntoSystemPrompt() {
        when(attemptRepository.findByIdAndUserId(1L, 42L)).thenReturn(Optional.of(activeAttempt));

        AttemptAction openedClue = new AttemptAction();
        openedClue.setPayload("{\"clueId\":10,\"type\":\"METRICS\"}");
        when(actionRepository.findByAttemptIdAndType(1L, AttemptAction.ActionType.CLUE_OPENED))
                .thenReturn(List.of(openedClue));

        Fact unlockedFact = new Fact();
        unlockedFact.setText("DB connection pool at 100%");
        when(factRepository.findByClueIdIn(List.of(10L))).thenReturn(List.of(unlockedFact));

        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.system(anyString())).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.advisors(any(Consumer.class))).thenReturn(requestSpec);
        when(requestSpec.stream()).thenReturn(streamSpec);
        when(streamSpec.chatResponse()).thenReturn(Flux.<ChatResponse>empty());

        service.streamChat(1L, 42L, "What should I check?").collectList().block();

        ArgumentCaptor<String> systemPromptCaptor = ArgumentCaptor.forClass(String.class);
        verify(requestSpec).system(systemPromptCaptor.capture());

        String promptSent = systemPromptCaptor.getValue();
        assertThat(promptSent).contains("Checkout API p99 > 5s");
        assertThat(promptSent).contains("DB connection pool at 100%");
        verify(factRepository).findByClueIdIn(List.of(10L));
    }

    @Test
    void streamChat_enforcesRateLimitAfterTenMessagesPerMinute() {
        when(attemptRepository.findByIdAndUserId(1L, 99L)).thenReturn(Optional.of(activeAttempt));
        when(actionRepository.findByAttemptIdAndType(1L, AttemptAction.ActionType.CLUE_OPENED))
                .thenReturn(List.of());
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.system(anyString())).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.advisors(any(Consumer.class))).thenReturn(requestSpec);
        when(requestSpec.stream()).thenReturn(streamSpec);
        when(streamSpec.chatResponse()).thenReturn(Flux.<ChatResponse>empty());

        for (int i = 0; i < 10; i++) {
            service.streamChat(1L, 99L, "msg " + i).collectList().block();
        }

        assertThatThrownBy(() -> service.streamChat(1L, 99L, "msg 11"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.TOO_MANY_REQUESTS);

        verify(factRepository, never()).findByClueIdIn(anyList());
    }
}