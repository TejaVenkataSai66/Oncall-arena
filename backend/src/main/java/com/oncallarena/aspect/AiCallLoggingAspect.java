package com.oncallarena.aspect;

import com.oncallarena.entity.AiCall;
import com.oncallarena.entity.Attempt;
import com.oncallarena.repository.AiCallRepository;
import com.oncallarena.repository.AttemptRepository;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.concurrent.atomic.AtomicReference;

@Aspect
@Component
public class AiCallLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(AiCallLoggingAspect.class);

    private final AiCallRepository aiCallRepository;
    private final AttemptRepository attemptRepository;

    public AiCallLoggingAspect(AiCallRepository aiCallRepository,
                               AttemptRepository attemptRepository) {
        this.aiCallRepository = aiCallRepository;
        this.attemptRepository = attemptRepository;
    }

    @Around("@annotation(trackAiCall)")
    public Object logAiCall(ProceedingJoinPoint joinPoint, TrackAiCall trackAiCall) throws Throwable {
        long startMs = System.currentTimeMillis();
        Long attemptId = extractAttemptId(joinPoint.getArgs());
        Object result = joinPoint.proceed();

        if (result instanceof Flux<?> flux) {
            AtomicReference<ChatResponse> lastChunk = new AtomicReference<>();
            return flux
                    .doOnNext(item -> {
                        if (item instanceof ChatResponse cr) {
                            lastChunk.set(cr);
                        }
                    })
                    .doOnComplete(() -> saveAiCall(
                            trackAiCall.value(),
                            attemptId,
                            lastChunk.get(),
                            System.currentTimeMillis() - startMs
                    ));
        }

        ChatResponse chatResponse = unwrapChatResponse(result);
        saveAiCall(
                trackAiCall.value(),
                attemptId,
                chatResponse,
                System.currentTimeMillis() - startMs
        );
        return result;
    }

    private ChatResponse unwrapChatResponse(Object result) {
        if (result instanceof ChatResponse cr) {
            return cr;
        }
        if (result instanceof ResponseEntity<?, ?> re && re.getResponse() instanceof ChatResponse cr) {
            return cr;
        }
        return null;
    }

    private Long extractAttemptId(Object[] args) {
        for (Object arg : args) {
            if (arg instanceof Attempt attempt) {
                return attempt.getId();
            }
            if (arg instanceof Long id) {
                return id;
            }
        }
        return null;
    }

    private void saveAiCall(AiCall.AiCallType callType, Long attemptId, ChatResponse response, long latencyMs) {
        try {
            AiCall call = new AiCall();
            call.setCallType(callType);
            call.setLatencyMs(latencyMs);

            if (attemptId != null) {
                attemptRepository.findById(attemptId).ifPresent(call::setAttempt);
            }

            String model = "unknown";
            int promptTokens = 0;
            int completionTokens = 0;
            int totalTokens = 0;

            if (response != null && response.getMetadata() != null) {
                ChatResponseMetadata metadata = response.getMetadata();
                if (metadata.getModel() != null && !metadata.getModel().isBlank()) {
                    model = metadata.getModel();
                }
                Usage usage = metadata.getUsage();
                if (usage != null) {
                    promptTokens = usage.getPromptTokens() != null ? usage.getPromptTokens() : 0;
                    completionTokens = usage.getCompletionTokens() != null ? usage.getCompletionTokens() : 0;
                    totalTokens = usage.getTotalTokens() != null ? usage.getTotalTokens() : 0;
                }
            }

            call.setModel(model);
            call.setPromptTokens(promptTokens);
            call.setCompletionTokens(completionTokens);
            call.setTotalTokens(totalTokens);

            aiCallRepository.save(call);
        } catch (Exception ex) {
            log.warn("Failed to save AiCall audit row: {}", ex.getMessage());
        }
    }
}