package com.oncallarena.service;

import com.oncallarena.aspect.TrackAiCall;
import com.oncallarena.dto.AiFeedbackDto;
import com.oncallarena.entity.AiCall;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AiFeedbackService {

    private final ChatClient chatClient;
    private final Resource feedbackPromptResource;

    public AiFeedbackService(
            ChatClient.Builder chatClientBuilder,
            @Value("classpath:prompts/feedback-system.st") Resource feedbackPromptResource) {
        this.chatClient = chatClientBuilder.build();
        this.feedbackPromptResource = feedbackPromptResource;
    }

    @TrackAiCall(AiCall.AiCallType.FEEDBACK)
    public ResponseEntity<ChatResponse, AiFeedbackDto> generateFeedback(
            Long attemptId,
            String title,
            String correctCause,
            String correctFix,
            String explanation) {

        String userExplanation = (explanation == null || explanation.isBlank())
                ? "No written explanation provided."
                : explanation;

        String systemPrompt = new PromptTemplate(feedbackPromptResource).render(Map.of(
                "title", title,
                "correctCause", correctCause,
                "correctFix", correctFix,
                "explanation", userExplanation
        ));

        return chatClient.prompt()
                .system(systemPrompt)
                .user("Review my post-incident explanation and return structured feedback.")
                .options(ChatOptions.builder().temperature(0.2))
                .call()
                .responseEntity(AiFeedbackDto.class);
    }
}